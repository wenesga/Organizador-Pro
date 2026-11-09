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
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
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

    private val _organizando = MutableStateFlow(false)
    val organizando = _organizando.asStateFlow()

    /** Espaço ocupado hoje por cada categoria, nas pastas de destino. */
    private val _espaco = MutableStateFlow<Map<String, Long>>(emptyMap())
    val espaco = _espaco.asStateFlow()

    private val _avisos = Channel<String>(Channel.BUFFERED)
    val avisos = _avisos.receiveAsFlow()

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
            _organizando.value = false
            _avisos.send(
                when (r.total) {
                    0 -> "Nada para organizar"
                    1 -> "1 arquivo organizado"
                    else -> "${r.total} arquivos organizados"
                },
            )
            if (c.notificar && r.total > 0) notificar(getApplication(), r.total)
            medirEspaco()
        }
    }

    fun medirEspaco() {
        viewModelScope.launch {
            val c = repo.config()
            _espaco.value = withContext(Dispatchers.IO) {
                val destinos = if (c.destino.isBlank()) c.origens else listOf(c.destino)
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
            aviso?.let { _avisos.send(it) }
        }
    }

    fun definirAutomatico(ligado: Boolean) = alterar { it.copy(automatico = ligado) }
    fun definirHorario(h: Int, m: Int) = alterar { it.copy(hora = h, minuto = m) }
    fun definirApagarVazias(v: Boolean) = alterar { it.copy(apagarVazias = v) }
    fun definirNotificar(v: Boolean) = alterar { it.copy(notificar = v) }
    fun definirIncluirSubpastas(v: Boolean) = alterar { it.copy(incluirSubpastas = v) }
    fun definirModoTema(m: com.organizadorpro.data.ModoTema) = alterar { it.copy(modoTema = m) }
    fun definirCorDestaque(c: com.organizadorpro.data.CorDestaque) = alterar { it.copy(corDestaque = c) }

    fun adicionarOrigem(caminho: String) = alterar("Pasta adicionada") {
        if (caminho in it.origens) it else it.copy(origens = it.origens + caminho)
    }
    fun removerOrigem(caminho: String) = alterar("Pasta removida") { it.copy(origens = it.origens - caminho) }
    fun definirDestino(caminho: String) = alterar { it.copy(destino = caminho) }

    fun salvarCategoria(c: Categoria) = alterar("Categoria salva") { conf ->
        val lista = conf.categorias
        conf.copy(categorias = if (lista.any { it.id == c.id }) lista.map { if (it.id == c.id) c else it } else lista + c)
    }
    fun removerCategoria(c: Categoria) = alterar("Categoria removida") { it.copy(categorias = it.categorias.filter { k -> k.id != c.id }) }
    fun restaurarCategorias() = alterar("Categorias restauradas") { it.copy(categorias = configuracaoPadrao().categorias) }

    fun novoId(): String = UUID.randomUUID().toString()
}
