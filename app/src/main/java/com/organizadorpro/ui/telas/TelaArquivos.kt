package com.organizadorpro.ui.telas

import com.wenes.tema.relevoCartao
import androidx.activity.compose.BackHandler
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.organizadorpro.data.ArquivoMovido
import com.organizadorpro.data.Configuracao
import com.organizadorpro.data.ItemResultado
import com.organizadorpro.data.OrigemOrganizada
import com.organizadorpro.data.arquivosDaPasta
import com.organizadorpro.data.origensOrganizadas
import com.organizadorpro.ui.IconeCategoria
import com.organizadorpro.ui.OrganizadorViewModel
import com.organizadorpro.ui.tamanho
import com.organizadorpro.ui.theme.Espaco
import com.organizadorpro.ui.theme.corCategoria
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Tudo o que está nas pastas organizadas, hoje: origem, depois a pasta de cada tipo, depois os arquivos
 * (com selecionar, renomear e excluir). O que foi movido agora fica no Início.
 */
@Composable
fun TelaArquivos(c: Configuracao, ativa: Boolean, vm: OrganizadorViewModel, bloquearDeslize: (Boolean) -> Unit, aoBarra: ((@Composable () -> Unit)?) -> Unit = {}, abrirConfig: () -> Unit = {}) {
    var origemSel by rememberSaveable { mutableStateOf<String?>(null) }
    var pastaSel by rememberSaveable { mutableStateOf<String?>(null) }
    var selecionando by remember { mutableStateOf(false) }
    val alteracoes by vm.alteracoes.collectAsStateWithLifecycle()
    val origens by produceState(emptyList<OrigemOrganizada>(), c, alteracoes) {
        value = withContext(Dispatchers.IO) { origensOrganizadas(c) }
    }
    val origem = origens.firstOrNull { it.caminho == origemSel }
    val pasta = origem?.pastas?.firstOrNull { it.caminho == pastaSel }

    // Dentro de uma pasta, o deslize de abas é desligado: um toque com movimento para o lado levava para outra aba.
    LaunchedEffect(ativa, pasta != null) { bloquearDeslize(ativa && pasta != null) }
    DisposableEffect(Unit) { onDispose { bloquearDeslize(false); aoBarra(null) } }

    BackHandler(enabled = ativa && origemSel != null) {
        if (pastaSel != null) pastaSel = null else origemSel = null
    }

    // A tela nova entra deslizando pela direita, com fade (300 ms); ao voltar, ela sai para a direita e a de baixo fica parada.
    androidx.compose.animation.AnimatedContent(
        targetState = origemSel to pastaSel,
        transitionSpec = {
            fun nivel(p: Pair<String?, String?>) = if (p.second != null) 2 else if (p.first != null) 1 else 0
            val avancando = nivel(targetState) > nivel(initialState)
            if (avancando) {
                (androidx.compose.animation.slideInHorizontally(androidx.compose.animation.core.tween(300)) { it } +
                    androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(300))) togetherWith
                    androidx.compose.animation.ExitTransition.KeepUntilTransitionsFinished
            } else {
                (androidx.compose.animation.EnterTransition.None togetherWith
                    (androidx.compose.animation.slideOutHorizontally(androidx.compose.animation.core.tween(300)) { it } +
                        androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(300)))).apply { targetContentZIndex = -1f }
            }
        },
        label = "nivel",
    ) { (oSel, pSel) ->
    val origem = origens.firstOrNull { it.caminho == oSel }
    val pasta = origem?.pastas?.firstOrNull { it.caminho == pSel }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        val titulo = when {
            pasta != null -> pasta.nome
            origem != null -> origem.titulo
            else -> "Arquivos"
        }
        // O cabeçalho é um bloco: dentro da pasta, a lista o troca pela barra de seleção NO MESMO QUADRO (sem pular).
        val cabecalho: @Composable () -> Unit = {
            // Dentro da pasta o cabeçalho tem altura fixa (80 dp), a mesma da barra de seleção: a grade não pula ao marcar.
            Row(
                (if (pasta != null) Modifier.fillMaxWidth().height(80.dp).padding(horizontal = Espaco.m)
                else Modifier.fillMaxWidth().padding(horizontal = Espaco.gg, vertical = Espaco.gg)),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (origem != null) IconButton(onClick = { if (pasta != null) pastaSel = null else origemSel = null }) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Voltar")
                }
                Column(Modifier.weight(1f).padding(vertical = if (pasta == null) Espaco.m else 0.dp)) {
                    Text(titulo, style = MaterialTheme.typography.headlineMedium)
                    if (pasta != null && origem != null) {
                        Text(
                            origem.titulo + " · ${pasta.quantidade} · " + tamanho(pasta.bytes),
                            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                IconButton(onClick = abrirConfig) { Icon(Icons.Outlined.Settings, contentDescription = "Configurações") }
            }

        }
        if (pasta == null) cabecalho()
        val transparente = ListItemDefaults.colors(containerColor = Color.Transparent)
        when {
            pasta != null -> {
                val arquivos by produceState(emptyList<ArquivoMovido>(), pasta.caminho, alteracoes) {
                    value = withContext(Dispatchers.IO) { arquivosDaPasta(pasta.caminho) }
                }
                ListaOrganizados(
                    item = ItemResultado(pasta.nome, arquivos.size, arquivos.sumOf { File(it.pasta, it.nome).length() }, arquivos),
                    excluir = { a -> vm.excluirArquivos(pasta.nome, a) },
                    renomear = { a, n -> vm.renomearArquivo(pasta.nome, a, n) },
                    copiar = vm::copiarArquivos,
                    mover = { a, d -> vm.moverArquivos(pasta.nome, a, d) },
                    fechar = null,
                    cabecalhoDaAba = cabecalho,
                    aoBarraInferior = if (ativa) aoBarra else ({ _ -> }),
                )
            }
            origem != null -> LazyColumn(contentPadding = PaddingValues(Espaco.gg)) {
                item {
                    Card(shape = MaterialTheme.shapes.large, elevation = androidx.compose.material3.CardDefaults.cardElevation(0.dp), colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh), modifier = Modifier.relevoCartao(MaterialTheme.shapes.large)) {
                        origem.pastas.forEachIndexed { i, p ->
                            if (i > 0) HorizontalDivider()
                            val destaque = corCategoria(p.cor).second
                            ListItem(
                                modifier = Modifier.clickable { pastaSel = p.caminho },
                                leadingContent = {
                                    if (p.icone != null) IconeCategoria(p.icone, destaque)
                                    else Icon(Icons.Outlined.Folder, contentDescription = null, tint = destaque)
                                },
                                headlineContent = { Text(p.nome) },
                                supportingContent = { Text("${p.quantidade} · ${tamanho(p.bytes)}") },
                                colors = transparente,
                            )
                        }
                    }
                }
            }
            else -> LazyColumn(contentPadding = PaddingValues(Espaco.gg), verticalArrangement = Arrangement.spacedBy(Espaco.m)) {
                if (origens.isEmpty()) item {
                    Text(
                        "Nada organizado ainda",
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else item {
                    Card(shape = MaterialTheme.shapes.large, elevation = androidx.compose.material3.CardDefaults.cardElevation(0.dp), colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh), modifier = Modifier.relevoCartao(MaterialTheme.shapes.large)) {
                        origens.forEachIndexed { i, o ->
                            if (i > 0) HorizontalDivider()
                            ListItem(
                                modifier = Modifier.clickable { origemSel = o.caminho },
                                leadingContent = { Icon(Icons.Outlined.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                                headlineContent = { Text(o.titulo) },
                                supportingContent = { Text(if (o.quantidade == 1) "1 arquivo" else "${o.quantidade} arquivos") },
                                colors = transparente,
                            )
                        }
                    }
                }
            }
        }
    }
    }
}
