package com.organizadorpro.ui.telas

// Tela Pastas: uma linha por pasta de origem (a setinha abre Destino e Tipos) e as opções da organização.

import com.wenes.tema.relevoCartao
import androidx.compose.ui.graphics.luminance
import android.os.Environment
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DriveFileMove
import androidx.compose.ui.Alignment
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.organizadorpro.data.Configuracao
import com.organizadorpro.ui.CaixaDialogo
import com.organizadorpro.ui.TextoDaCaixa
import com.organizadorpro.data.PASTA_DOWNLOAD
import com.organizadorpro.data.ID_OUTROS
import com.organizadorpro.data.NOME_OUTROS
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.ui.graphics.graphicsLayer
import com.organizadorpro.ui.OrganizadorViewModel
import com.organizadorpro.ui.caminhoCurto
import com.organizadorpro.ui.theme.Espaco
import androidx.compose.material.icons.outlined.CreateNewFolder
import java.io.File

/** Ids e nomes dos tipos que uma origem pode organizar: as categorias e Outros. */
private fun opcoesDeTipo(c: Configuracao) = c.categorias.map { it.id to it.nome } + (ID_OUTROS to NOME_OUTROS)

/** "Imagens, Vídeos", na ordem das categorias. */
private fun nomesDosTipos(c: Configuracao, tipos: Set<String>) =
    opcoesDeTipo(c).filter { it.first in tipos }.joinToString { it.second }

/** Caixa com uma linha marcável por tipo; Salvar só com pelo menos um marcado. */
@Composable
private fun CaixaTipos(c: Configuracao, origem: String, fechar: () -> Unit, salvar: (Set<String>) -> Unit) {
    val opcoes = opcoesDeTipo(c)
    var marcados by remember { mutableStateOf(c.tiposDe(origem) ?: opcoes.map { it.first }.toSet()) }
    CaixaDialogo(
        titulo = "Tipos de ${File(origem).name}",
        aoFechar = fechar,
        textoAcao = "Salvar",
        aoConfirmar = { if (marcados.isNotEmpty()) salvar(marcados) },
    ) {
        androidx.compose.foundation.lazy.LazyColumn(Modifier.fillMaxWidth().heightIn(max = 380.dp)) {
            items(opcoes, key = { it.first }) { (id, nome) ->
                val marcado = id in marcados
                ListItem(
                    modifier = Modifier.clickable { marcados = if (marcado) marcados - id else marcados + id },
                    headlineContent = { Text(nome) },
                    trailingContent = { androidx.compose.material3.Checkbox(checked = marcado, onCheckedChange = null) },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                )
            }
        }
        if (marcados.isEmpty()) Text(
            "Marque um tipo", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(start = Espaco.g, top = Espaco.p),
        )
    }
}

@Composable
fun TelaPastas(c: Configuracao, permissao: Boolean, vm: OrganizadorViewModel, abrirConfig: () -> Unit = {}) {
    var escolhendoOrigem by rememberSaveable { mutableStateOf(false) }
    var removerPasta by remember { mutableStateOf<String?>(null) }
    // Origem cujo destino está sendo escolhido.
    var origemDoDestino by rememberSaveable { mutableStateOf<String?>(null) }
    // Origem cujo destino vai voltar para a mesma pasta.
    var removerDestino by remember { mutableStateOf<String?>(null) }
    // Origem cujos tipos estão sendo escolhidos.
    var tiposDaOrigem by rememberSaveable { mutableStateOf<String?>(null) }
    // Pastas abertas (com Destino e Tipos à mostra).
    var abertas by remember { mutableStateOf(setOf<String>()) }
    val transparente = ListItemDefaults.colors(containerColor = Color.Transparent)
    tiposDaOrigem?.let { o -> CaixaTipos(c, o, fechar = { tiposDaOrigem = null }) { vm.definirTiposDaOrigem(o, it); tiposDaOrigem = null } }
    removerDestino?.let { o ->
        CaixaDialogo(
            titulo = "Remover destino?",
            aoFechar = { removerDestino = null },
            textoAcao = "Remover",
            destrutivo = true,
            aoConfirmar = { vm.definirDestinoDaOrigem(o, ""); removerDestino = null },
        ) { TextoDaCaixa("Usar a mesma pasta?") }
    }
    removerPasta?.let { p ->
        CaixaDialogo(
            titulo = "Remover?",
            aoFechar = { removerPasta = null },
            textoAcao = "Remover",
            destrutivo = true,
            aoConfirmar = { vm.removerOrigem(p); removerPasta = null },
        ) { TextoDaCaixa("Remover a pasta ${File(p).name}?") }
    }

    LazyColumn(
        contentPadding = PaddingValues(Espaco.gg),
        verticalArrangement = Arrangement.spacedBy(Espaco.m),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Pastas", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f).padding(vertical = Espaco.m))
                androidx.compose.material3.IconButton(onClick = abrirConfig) {
                        Icon(androidx.compose.material.icons.Icons.Outlined.Settings, contentDescription = "Configurações")
                    }
            }
        }
        if (!permissao) item { CartaoPermissao() }

        item { Titulo("Pastas para organizar") }
        // Um cartão com uma linha por pasta; a setinha abre Destino e Tipos, que são para quem quer algo além do padrão.
        item {
            Card(shape = MaterialTheme.shapes.large, elevation = androidx.compose.material3.CardDefaults.cardElevation(0.dp), colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh), modifier = Modifier.relevoCartao(MaterialTheme.shapes.large)) {
                c.origens.forEach { p ->
                    val proprio = c.destinosDasOrigens[p]
                    val tipos = c.tiposDe(p)
                    val aberta = p in abertas
                    // Fechada, a linha mostra só o destino diferente, curto, para não cortar com reticências.
                    val resumo = proprio?.let { "Para ${File(it).name}" }.orEmpty()
                    val giro by androidx.compose.animation.core.animateFloatAsState(if (aberta) 180f else 0f, androidx.compose.animation.core.tween(320), label = "seta")
                    ListItem(
                        modifier = Modifier.clickable { abertas = if (aberta) abertas - p else abertas + p },
                        leadingContent = { com.organizadorpro.ui.IconeDaPasta(p) },
                        headlineContent = { Text(File(p).name) },
                        supportingContent = when {
                            resumo.isNotEmpty() -> { { Text(resumo, color = com.wenes.tema.textoDestaque(), maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) } }
                            caminhoCurto(p) == File(p).name -> null
                            else -> { { Text(caminhoCurto(p)) } }
                        },
                        trailingContent = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // Com uma pasta só, não dá para remover.
                                if (c.origens.size > 1) IconButton(onClick = { removerPasta = p }) {
                                    Icon(Icons.Outlined.Delete, contentDescription = "Remover pasta", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Icon(
                                    Icons.Outlined.ExpandMore, contentDescription = if (aberta) "Fechar" else "Mais opções",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.graphicsLayer { rotationZ = giro },
                                )
                            }
                        },
                        colors = transparente,
                    )
                    androidx.compose.animation.AnimatedVisibility(
                        visible = aberta,
                        enter = androidx.compose.animation.expandVertically(androidx.compose.animation.core.tween(320)) + androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(320)),
                        exit = androidx.compose.animation.shrinkVertically(androidx.compose.animation.core.tween(320)) + androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(220)),
                    ) {
                        // Destino e Tipos num bloco um tom diferente, recuado, para ficar claro que são desta pasta.
                        Column(
                            Modifier.padding(start = Espaco.g, end = Espaco.g, bottom = Espaco.g)
                                .background(if (MaterialTheme.colorScheme.surface.luminance() > 0.5f) MaterialTheme.colorScheme.surfaceContainerLowest else MaterialTheme.colorScheme.surfaceContainerHighest, androidx.compose.foundation.shape.RoundedCornerShape(12.dp)),
                        ) {
                            ListItem(
                                modifier = Modifier.clickable(enabled = permissao) { origemDoDestino = p },
                                overlineContent = { Text("Destino") },
                                leadingContent = { Icon(Icons.Outlined.DriveFileMove, contentDescription = null) },
                                headlineContent = {
                                    Text(if (proprio == null) "Mesma pasta" else caminhoCurto(proprio), color = if (proprio == null) MaterialTheme.colorScheme.onSurface else com.wenes.tema.textoDestaque())
                                },
                                // A lixeira do destino só aparece quando ele é outra pasta; remover volta para a mesma pasta.
                                trailingContent = if (proprio != null) {
                                    { IconButton(onClick = { removerDestino = p }) {
                                        Icon(Icons.Outlined.Delete, contentDescription = "Remover destino", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    } }
                                } else null,
                                colors = transparente,
                            )
                            HorizontalDivider()
                            // Tipos que esta pasta organiza; o resto fica onde está.
                            ListItem(
                                modifier = Modifier.clickable { tiposDaOrigem = p },
                                overlineContent = { Text("Tipos") },
                                leadingContent = { Icon(Icons.Outlined.Category, contentDescription = null) },
                                headlineContent = {
                                    Text(
                                        if (tipos == null) "Todos" else nomesDosTipos(c, tipos),
                                        color = if (tipos == null) MaterialTheme.colorScheme.onSurface else com.wenes.tema.textoDestaque(),
                                    )
                                },
                                colors = transparente,
                            )
                        }
                    }
                    HorizontalDivider()
                }
                ListItem(
                    modifier = Modifier.clickable(enabled = permissao) { escolhendoOrigem = true },
                    leadingContent = { Icon(Icons.Outlined.CreateNewFolder, contentDescription = null, tint = com.wenes.tema.textoDestaque()) },
                    headlineContent = { Text("Adicionar pasta", color = com.wenes.tema.textoDestaque()) },
                    colors = transparente,
                )
            }
        }

        item { Titulo("Opções") }
        item {
            Card(shape = MaterialTheme.shapes.large, elevation = androidx.compose.material3.CardDefaults.cardElevation(0.dp), colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh), modifier = Modifier.relevoCartao(MaterialTheme.shapes.large)) {
                ListItem(
                    modifier = Modifier.clickable { vm.definirIncluirSubpastas(!c.incluirSubpastas) },
                    leadingContent = { Icon(Icons.Outlined.AccountTree, contentDescription = null) },
                    headlineContent = { Text("Incluir subpastas") },
                    trailingContent = { Switch(checked = c.incluirSubpastas, onCheckedChange = vm::definirIncluirSubpastas, colors = com.wenes.tema.corInterruptor()) },
                    colors = transparente,
                )
                HorizontalDivider()
                ListItem(
                    modifier = Modifier.clickable { vm.definirApagarVazias(!c.apagarVazias) },
                    leadingContent = { Icon(Icons.Outlined.DeleteSweep, contentDescription = null) },
                    headlineContent = { Text("Apagar pastas vazias") },
                    trailingContent = { Switch(checked = c.apagarVazias, onCheckedChange = vm::definirApagarVazias, colors = com.wenes.tema.corInterruptor()) },
                    colors = transparente,
                )
                HorizontalDivider()
                ListItem(
                    modifier = Modifier.clickable { vm.definirNotificar(!c.notificar) },
                    leadingContent = { Icon(Icons.Outlined.Notifications, contentDescription = null) },
                    headlineContent = { Text("Notificar ao terminar") },
                    trailingContent = { Switch(checked = c.notificar, onCheckedChange = vm::definirNotificar, colors = com.wenes.tema.corInterruptor()) },
                    colors = transparente,
                )
            }
        }
    }

    if (escolhendoOrigem) {
        SeletorPasta(titulo = "Pasta de origem", fechar = { escolhendoOrigem = false }) { p ->
            vm.adicionarOrigem(p)
            escolhendoOrigem = false
        }
    }
    origemDoDestino?.let { o ->
        SeletorPasta(
            titulo = "Destino de ${File(o).name}",
            fechar = { origemDoDestino = null },
            criar = true,
        ) { p ->
            vm.definirDestinoDaOrigem(o, if (p == o) "" else p)
            origemDoDestino = null
        }
    }
}

@Composable
private fun Titulo(texto: String) {
    Text(
        texto,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(start = Espaco.p, top = Espaco.m),
    )
}
