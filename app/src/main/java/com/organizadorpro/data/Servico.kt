// Tudo que mexe nos arquivos da pessoa passa por aqui, um de cada vez, e atualiza o histórico junto.
package com.organizadorpro.data

import android.content.Context
import android.media.MediaScannerConnection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File

/** Uma trava só no app inteiro: o botão, o automático e as ações da lista nunca rodam juntos. */
private val trava = Mutex()

class Servico(private val contexto: Context) {
    private val config = Repositorio(contexto)
    private val historico = RepositorioHistorico(contexto)

    /** Sem cancelamento no meio: o que foi movido precisa entrar no histórico para dar para desfazer. */
    private suspend fun <T> comTrava(acao: suspend () -> T): T =
        withContext(NonCancellable) { trava.withLock { withContext(Dispatchers.IO) { acao() } } }

    suspend fun organizar(): Organizacao = comTrava {
        val o = organizar(config.config(), System.currentTimeMillis())
        historico.alterar { it.registrar(o) }
        avisarMidia(o.itens.flatMap { i -> i.arquivos.flatMap { listOf(it.origem, it.caminho) } })
        o
    }

    /** Devolve os arquivos da organização [id]. Retorna quantos voltaram e quantos não puderam voltar. */
    suspend fun desfazer(id: String): Pair<Int, Int> = comTrava {
        val h = historico.atual()
        val o = h.organizacoes.firstOrNull { it.id == id && id == h.idDesfazer } ?: return@comTrava 0 to 0
        val d = devolver(o, config.config())
        historico.alterar { it.desfeita(id, d.faltam) { a -> File(a.caminho).length() } }
        avisarMidia(d.tocados)
        d.voltaram.size to d.faltam.size
    }

    suspend fun excluir(arquivos: List<ArquivoMovido>): Int = comTrava {
        val apagados = arquivos.filter { a -> File(a.caminho).let { !it.exists() || it.delete() } }
        avisarMidia(apagados.map { it.caminho })
        apagados.size
    }

    /** Copia para outra pasta; nome repetido vira "nome (1)". */
    suspend fun copiar(arquivos: List<ArquivoMovido>, destino: String): Int = comTrava {
        val pasta = File(destino).apply { mkdirs() }
        val novos = arquivos.mapNotNull { a ->
            val alvo = nomeLivre(File(pasta, a.nome))
            runCatching { File(a.caminho).copyTo(alvo).absolutePath }.onFailure { if (it !is FileAlreadyExistsException) alvo.delete() }.getOrNull()
        }
        avisarMidia(novos)
        novos.size
    }

    suspend fun mover(arquivos: List<ArquivoMovido>, destino: String): Int = comTrava {
        val pasta = File(destino).apply { mkdirs() }
        val novos = arquivos.filter { File(it.pasta).absolutePath != pasta.absolutePath }.mapNotNull { a ->
            val alvo = nomeLivre(File(pasta, a.nome))
            if (moverArquivo(File(a.caminho), alvo)) a.caminho to alvo.absolutePath else null
        }.toMap()
        trocarCaminhos(novos)
        novos.size
    }

    suspend fun renomear(a: ArquivoMovido, novoNome: String): Boolean = comTrava {
        val para = File(a.pasta, novoNome)
        // O armazenamento não diferencia maiúsculas: trocar só isso encontra o próprio arquivo.
        val ocupado = para.exists() && !novoNome.equals(a.nome, ignoreCase = true)
        val ok = !ocupado && File(a.caminho).renameTo(para)
        if (ok) trocarCaminhos(mapOf(a.caminho to para.absolutePath))
        ok
    }

    private suspend fun trocarCaminhos(novos: Map<String, String>) {
        if (novos.isEmpty()) return
        historico.alterar { it.comCaminhos(novos) }
        avisarMidia(novos.keys + novos.values)
    }

    private fun avisarMidia(caminhos: Collection<String>) {
        if (caminhos.isNotEmpty()) MediaScannerConnection.scanFile(contexto, caminhos.toTypedArray(), null, null)
    }
}
