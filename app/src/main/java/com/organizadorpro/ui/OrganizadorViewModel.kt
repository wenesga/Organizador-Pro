// Estado do app para as telas e as ações que elas pedem.
package com.organizadorpro.ui

import android.app.Application
import android.os.Environment
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.organizadorpro.data.Categoria
import com.organizadorpro.data.Configuracao
import com.organizadorpro.data.ArquivoMovido
import com.organizadorpro.data.EstadoDoDisco
import com.organizadorpro.data.Historico
import com.organizadorpro.data.Repositorio
import com.organizadorpro.data.RepositorioHistorico
import com.organizadorpro.data.Servico
import com.organizadorpro.data.lerDisco
import com.organizadorpro.data.configuracaoPadrao
import com.organizadorpro.work.Agendador
import com.organizadorpro.work.notificar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class OrganizadorViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = Repositorio(app)
    private val servico = Servico(app)

    val config: StateFlow<Configuracao?> = repo.configuracao.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val historico: StateFlow<Historico> =
        RepositorioHistorico(app).historico.stateIn(viewModelScope, SharingStarted.Eagerly, Historico())

    private val _permissao = MutableStateFlow(Environment.isExternalStorageManager())
    val permissao = _permissao.asStateFlow()

    /** Sobe a cada pedido para ler o disco de novo. */
    private val leituras = MutableStateFlow(0L)

    /** O que está no disco agora; nulo até a primeira leitura. Lê de novo quando muda o que se organiza, o histórico ou o próprio disco. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val disco: StateFlow<EstadoDoDisco?> = combine(
        repo.configuracao.distinctUntilChangedBy {
            listOf(it.categorias, it.origens, it.destinosDasOrigens, it.tiposDasOrigens, it.incluirSubpastas)
        },
        historico, leituras,
    ) { c, _, _ -> c }
        .mapLatest { c -> lerDisco(c, SystemClock.elapsedRealtimeNanos()) }
        .flowOn(Dispatchers.IO)
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /** Pasta de origem que a aba Arquivos deve abrir (pedida pelo Início); a aba zera depois de abrir. */
    val abrirOrigem = MutableStateFlow<String?>(null)

    private val _organizando = MutableStateFlow(false)
    val organizando = _organizando.asStateFlow()

    /** Aviso na parte de baixo; com [desfazer] (a organização que ele devolve), mostra o botão Desfazer. */
    data class Aviso(val texto: String, val desfazer: String? = null)

    private val _avisos = Channel<Aviso>(Channel.BUFFERED)
    val avisos = _avisos.receiveAsFlow()

    init {
        viewModelScope.launch { Agendador.garantir(app, repo.config()) }
    }

    fun lerDeNovo() { leituras.value++ }

    fun conferirPermissao() {
        _permissao.value = Environment.isExternalStorageManager()
        lerDeNovo()
    }

    /** Roda [acao] nos arquivos, mostra o aviso que ela devolver e lê o disco de novo. */
    private fun mexer(acao: suspend () -> Aviso) {
        viewModelScope.launch {
            val aviso = runCatching { acao() }.getOrElse { Aviso("Não foi possível concluir") }
            lerDeNovo()
            _avisos.send(aviso)
        }
    }

    private fun organizando(acao: suspend () -> Aviso) {
        if (_organizando.value || !_permissao.value) return
        _organizando.value = true
        mexer { try { acao() } finally { _organizando.value = false } }
    }

    fun organizar() = organizando {
        val o = servico.organizar()
        if (o.total > 0 && repo.config().notificar) notificar(getApplication(), o.total)
        if (o.total == 0) Aviso("Nada para organizar") else Aviso(contar(o.total, "organizado"), desfazer = o.id)
    }

    fun desfazer(id: String) = organizando {
        val (voltaram, faltam) = servico.desfazer(id)
        when {
            faltam > 0 -> Aviso(if (faltam == 1) "1 arquivo não voltou" else "$faltam arquivos não voltaram", desfazer = id)
            voltaram == 0 -> Aviso("Nenhum arquivo voltou")
            else -> Aviso(if (voltaram == 1) "1 arquivo voltou" else "$voltaram arquivos voltaram")
        }
    }

    private fun contar(n: Int, feito: String) = if (n == 1) "1 arquivo $feito" else "$n arquivos ${feito}s"

    fun excluirArquivos(l: List<ArquivoMovido>) = mexer { Aviso(contar(servico.excluir(l), "excluído")) }
    fun copiarArquivos(l: List<ArquivoMovido>, destino: String) = mexer { Aviso(contar(servico.copiar(l, destino), "copiado")) }
    fun moverArquivos(l: List<ArquivoMovido>, destino: String) = mexer { Aviso(contar(servico.mover(l, destino), "movido")) }
    fun renomearArquivo(a: ArquivoMovido, novoNome: String) =
        mexer { Aviso(if (servico.renomear(a, novoNome)) "Arquivo renomeado" else "Não foi possível renomear") }

    private fun alterar(aviso: String? = null, mudanca: (Configuracao) -> Configuracao) {
        viewModelScope.launch {
            val (antes, depois) = repo.alterar(mudanca)
            fun horario(c: Configuracao) = Triple(c.automatico, c.hora, c.minuto)
            if (horario(antes) != horario(depois)) Agendador.atualizar(getApplication(), depois)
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
