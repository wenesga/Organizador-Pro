package com.organizadorpro.ui

import android.app.Application
import android.os.Environment
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.organizadorpro.data.Categoria
import com.organizadorpro.data.Configuracao
import com.organizadorpro.data.NOME_OUTROS
import com.organizadorpro.data.Organizador
import com.organizadorpro.data.Repositorio
import com.organizadorpro.data.Resultado
import com.organizadorpro.data.configuracaoPadrao
import com.organizadorpro.work.Agendador
import com.organizadorpro.work.notificar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class OrganizadorViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = Repositorio(app)

    val config: StateFlow<Configuracao?> = repo.configuracao.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val resultado: StateFlow<Resultado?> = repo.resultado.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _permissao = MutableStateFlow(Environment.isExternalStorageManager())
    val permissao = _permissao.asStateFlow()

    /** Sobe a cada mudança no disco feita pelo app, para a aba Arquivos recarregar. */
    private val _alteracoes = MutableStateFlow(0)
    val alteracoes = _alteracoes.asStateFlow()

    /** Pasta de origem que a aba Arquivos deve abrir (pedida pelo Início); a aba zera depois de abrir. */
    val abrirOrigem = MutableStateFlow<String?>(null)

    private val _organizando = MutableStateFlow(false)
    val organizando = _organizando.asStateFlow()

    /** Espaço ocupado hoje por cada categoria, nas pastas de destino. */
    private val _espaco = MutableStateFlow<Map<String, Long>>(emptyMap())
    val espaco = _espaco.asStateFlow()

    /** Aviso na parte de baixo; com [desfazer], mostra o botão Desfazer. */
    data class Aviso(val texto: String, val desfazer: Boolean = false)

    private val _avisos = Channel<Aviso>(Channel.BUFFERED)
    val avisos = _avisos.receiveAsFlow()

    /** Há uma organização que dá para desfazer? Confere de novo sempre que o resultado muda. */
    val podeDesfazer: StateFlow<Boolean> = repo.resultado
        .map { Organizador(app).temDesfazer() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun conferirPermissao() {
        _permissao.value = Environment.isExternalStorageManager()
        medirEspaco()
    }

    fun organizar() {
        if (_organizando.value) return
        viewModelScope.launch {
            _organizando.value = true
            val c = repo.config()
            val r = withContext(Dispatchers.IO) { Organizador(getApplication()).organizar(c) }
            repo.salvarResultado(r)
            _alteracoes.value++
            _organizando.value = false
            _avisos.send(
                when (r.total) {
                    0 -> Aviso("Nada para organizar")
                    1 -> Aviso("1 arquivo organizado", desfazer = true)
                    else -> Aviso("${r.total} arquivos organizados", desfazer = true)
                },
            )
            if (c.notificar && r.total > 0) notificar(getApplication(), r.total)
            medirEspaco()
        }
    }

    fun desfazer() {
        if (_organizando.value) return
        viewModelScope.launch {
            _organizando.value = true
            val c = repo.config()
            val n = withContext(Dispatchers.IO) { Organizador(getApplication()).desfazer(c) }
            repo.limparResultado()
            _alteracoes.value++
            _organizando.value = false
            _avisos.send(Aviso(if (n == 1) "1 arquivo voltou" else "$n arquivos voltaram"))
            medirEspaco()
        }
    }

    /** Apaga os arquivos escolhidos na lista do resultado e tira eles da contagem. */
    fun excluirArquivos(categoria: String, arquivos: List<com.organizadorpro.data.ArquivoMovido>) {
        if (arquivos.isEmpty()) return
        viewModelScope.launch {
            val r = repo.resultado.first()
            val apagados = withContext(Dispatchers.IO) {
                arquivos.mapNotNull { a ->
                    val f = File(a.pasta, a.nome)
                    val t = f.length()
                    if (!f.exists() || f.delete()) a to t else null
                }.also { l ->
                    android.media.MediaScannerConnection.scanFile(
                        getApplication(), l.map { File(it.first.pasta, it.first.nome).absolutePath }.toTypedArray(), null, null,
                    )
                }
            }
            val nomes = apagados.map { it.first }.toSet()
            val bytes = apagados.sumOf { it.second }
            if (r != null) {
            val itens = r.itens.map {
                if (it.categoria != categoria) it
                else it.copy(quantidade = it.quantidade - nomes.size, bytes = it.bytes - bytes, arquivos = it.arquivos.filter { a -> a !in nomes })
            }.filter { it.quantidade > 0 }
            if (itens.isEmpty()) repo.limparResultado() else repo.salvarResultado(r.copy(itens = itens))
            }
            _alteracoes.value++
            val n = apagados.size
            _avisos.send(Aviso(if (n == 1) "1 arquivo excluído" else "$n arquivos excluídos"))
            medirEspaco()
        }
    }

    /** Copia os arquivos para outra pasta; nome repetido vira "nome (1)". */
    fun copiarArquivos(arquivos: List<com.organizadorpro.data.ArquivoMovido>, destino: String) {
        if (arquivos.isEmpty()) return
        viewModelScope.launch {
            val n = withContext(Dispatchers.IO) {
                val d = File(destino).apply { mkdirs() }
                val novos = mutableListOf<String>()
                val feitos = arquivos.count { a ->
                    runCatching {
                        val alvo = com.organizadorpro.data.nomeLivre(File(d, a.nome))
                        File(a.pasta, a.nome).copyTo(alvo)
                        novos += alvo.absolutePath
                    }.isSuccess
                }
                android.media.MediaScannerConnection.scanFile(getApplication(), novos.toTypedArray(), null, null)
                feitos
            }
            _alteracoes.value++
            _avisos.send(Aviso(if (n == 1) "1 arquivo copiado" else "$n arquivos copiados"))
        }
    }

    /** Move os arquivos para outra pasta e tira eles da contagem do resultado. */
    fun moverArquivos(categoria: String, arquivos: List<com.organizadorpro.data.ArquivoMovido>, destino: String) {
        if (arquivos.isEmpty()) return
        viewModelScope.launch {
            val r = repo.resultado.first()
            val movidos = withContext(Dispatchers.IO) {
                val d = File(destino).apply { mkdirs() }
                val tocados = mutableListOf<String>()
                arquivos.mapNotNull { a ->
                    val de = File(a.pasta, a.nome)
                    if (de.parentFile?.absolutePath == d.absolutePath) return@mapNotNull null
                    val alvo = com.organizadorpro.data.nomeLivre(File(d, a.nome))
                    val t = de.length()
                    val ok = de.renameTo(alvo) || runCatching { de.copyTo(alvo); de.delete() }.getOrDefault(false)
                    if (ok) { tocados += de.absolutePath; tocados += alvo.absolutePath; a to t } else null
                }.also { android.media.MediaScannerConnection.scanFile(getApplication(), tocados.toTypedArray(), null, null) }
            }
            val nomes = movidos.map { it.first }.toSet()
            val bytes = movidos.sumOf { it.second }
            if (r != null) {
                val itens = r.itens.map {
                    if (it.categoria != categoria) it
                    else it.copy(quantidade = it.quantidade - nomes.size, bytes = it.bytes - bytes, arquivos = it.arquivos.filter { a -> a !in nomes })
                }.filter { it.quantidade > 0 }
                if (itens.isEmpty()) repo.limparResultado() else repo.salvarResultado(r.copy(itens = itens))
            }
            _alteracoes.value++
            val n = movidos.size
            _avisos.send(Aviso(if (n == 1) "1 arquivo movido" else "$n arquivos movidos"))
            medirEspaco()
        }
    }

    /** Renomeia um arquivo da lista do resultado, no disco e no registro. */
    fun renomearArquivo(categoria: String, antigo: com.organizadorpro.data.ArquivoMovido, novoNome: String) {
        viewModelScope.launch {
            val r = repo.resultado.first()
            val de = File(antigo.pasta, antigo.nome)
            val para = File(antigo.pasta, novoNome)
            val ok = withContext(Dispatchers.IO) {
                if (para.exists() || !de.renameTo(para)) false else {
                    Organizador(getApplication()).renomearNoRegistro(de.absolutePath, para.absolutePath)
                    android.media.MediaScannerConnection.scanFile(getApplication(), arrayOf(de.absolutePath, para.absolutePath), null, null)
                    true
                }
            }
            if (!ok) { _avisos.send(Aviso("Não foi possível renomear")); return@launch }
            if (r != null) {
                val itens = r.itens.map {
                    if (it.categoria != categoria) it
                    else it.copy(arquivos = it.arquivos.map { a -> if (a == antigo) a.copy(nome = novoNome) else a })
                }
                repo.salvarResultado(r.copy(itens = itens))
            }
            _alteracoes.value++
            _avisos.send(Aviso("Arquivo renomeado"))
        }
    }

    fun medirEspaco() {
        viewModelScope.launch {
            val c = repo.config()
            _espaco.value = withContext(Dispatchers.IO) {
                val destinos = c.origens.map { c.destinoDe(it).absolutePath }.distinct()
                (c.categorias.map { it.nome } + NOME_OUTROS).associateWith { nome ->
                    destinos.sumOf { d -> File(d, nome).listFiles()?.filter { it.isFile }?.sumOf { it.length() } ?: 0L }
                }
            }
        }
    }

    private fun alterar(aviso: String? = null, mudanca: (Configuracao) -> Configuracao) {
        viewModelScope.launch {
            repo.alterar(mudanca)
            Agendador.atualizar(getApplication(), repo.config())
            aviso?.let { _avisos.send(Aviso(it)) }
        }
    }

    fun definirAutomatico(ligado: Boolean) = alterar { it.copy(automatico = ligado) }
    fun definirHorario(h: Int, m: Int) = alterar { it.copy(hora = h, minuto = m) }
    fun definirApagarVazias(v: Boolean) = alterar { it.copy(apagarVazias = v) }
    fun definirNotificar(v: Boolean) = alterar { it.copy(notificar = v) }
    fun definirIncluirSubpastas(v: Boolean) = alterar { it.copy(incluirSubpastas = v) }
    fun definirCorCheia(v: Boolean) = alterar { it.copy(corCheia = v) }
    fun definirModoTema(m: com.organizadorpro.data.ModoTema) = alterar { it.copy(modoTema = m) }
    fun definirFundoEscuro(f: com.organizadorpro.data.FundoEscuro) = alterar { it.copy(fundoEscuro = f) }
    fun definirCorDestaque(c: com.organizadorpro.data.CorDestaque) = alterar { it.copy(corDestaque = c) }

    fun adicionarOrigem(caminho: String) = alterar("Pasta adicionada") {
        if (caminho in it.origens) it else it.copy(origens = it.origens + caminho)
    }
    fun removerOrigem(caminho: String) = alterar("Pasta removida") {
        it.copy(origens = it.origens - caminho, destinosDasOrigens = it.destinosDasOrigens - caminho, tiposDasOrigens = it.tiposDasOrigens - caminho)
    }
    /** Tipos que uma origem organiza; todos marcados (ou nenhum) voltam para "Todos". */
    fun definirTiposDaOrigem(origem: String, tipos: Set<String>) = alterar {
        val todos = it.categorias.map { k -> k.id }.toSet() + com.organizadorpro.data.ID_OUTROS
        it.copy(tiposDasOrigens = if (tipos.isEmpty() || tipos.containsAll(todos)) it.tiposDasOrigens - origem else it.tiposDasOrigens + (origem to tipos.toList()))
    }
    /** Destino de uma origem; vazio volta para a mesma pasta. */
    fun definirDestinoDaOrigem(origem: String, caminho: String) = alterar {
        it.copy(destinosDasOrigens = if (caminho.isBlank()) it.destinosDasOrigens - origem else it.destinosDasOrigens + (origem to caminho))
    }

    fun salvarCategoria(c: Categoria) = alterar("Categoria salva") { conf ->
        val lista = conf.categorias
        conf.copy(categorias = if (lista.any { it.id == c.id }) lista.map { if (it.id == c.id) c else it } else lista + c)
    }
    fun removerCategoria(c: Categoria) = alterar("Categoria removida") { it.copy(categorias = it.categorias.filter { k -> k.id != c.id }) }
    fun restaurarCategorias() = alterar("Categorias restauradas") { it.copy(categorias = configuracaoPadrao().categorias) }

    fun exportar(destino: android.net.Uri) {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val ok = runCatching {
                getApplication<android.app.Application>().contentResolver.openOutputStream(destino, "wt")!!
                    .use { it.write(repo.exportar().toByteArray()) }
            }.isSuccess
            _avisos.send(Aviso(if (ok) "Backup feito" else "Não foi possível fazer o backup"))
        }
    }

    fun importar(origem: android.net.Uri) {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val texto = runCatching {
                getApplication<android.app.Application>().contentResolver.openInputStream(origem)!!
                    .use { it.readBytes().decodeToString() }
            }.getOrNull()
            val ok = texto != null && repo.importar(texto)
            if (ok) Agendador.atualizar(getApplication(), repo.config())
            _avisos.send(Aviso(if (ok) "Backup restaurado" else "Arquivo inválido"))
        }
    }

    fun novoId(): String = UUID.randomUUID().toString()
}
