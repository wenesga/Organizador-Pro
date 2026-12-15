package com.organizadorpro.ui.telas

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
import com.organizadorpro.ui.OrganizadorViewModel
import com.organizadorpro.ui.caminhoCurto
import com.organizadorpro.ui.theme.Espaco
import androidx.compose.material.icons.outlined.CreateNewFolder
import java.io.File

private enum class Escolha { ORIGEM, DESTINO }

@Composable
fun TelaPastas(c: Configuracao, permissao: Boolean, vm: OrganizadorViewModel, abrirConfig: () -> Unit = {}) {
    var escolha by rememberSaveable { mutableStateOf<Escolha?>(null) }
    var removerPasta by remember { mutableStateOf<String?>(null) }
    // Origem cujo destino próprio está sendo escolhido.
    var origemDoDestino by rememberSaveable { mutableStateOf<String?>(null) }
    // Destino a remover: "" é o destino geral; um caminho é o destino próprio daquela origem.
    var removerDestino by remember { mutableStateOf<String?>(null) }
    val transparente = ListItemDefaults.colors(containerColor = Color.Transparent)
    removerDestino?.let { o ->
        CaixaDialogo(
            titulo = "Remover destino?",
            aoFechar = { removerDestino = null },
            textoAcao = "Remover",
            destrutivo = true,
            aoConfirmar = {
                if (o.isEmpty()) vm.definirDestino("") else vm.definirDestinoDaOrigem(o, "")
                removerDestino = null
            },
        ) { TextoDaCaixa(if (o.isEmpty()) "Usar a mesma pasta?" else "Usar o destino geral em ${File(o).name}?") }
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

        item { Titulo("Origem") }
        item {
            Card(shape = MaterialTheme.shapes.large, elevation = androidx.compose.material3.CardDefaults.cardElevation(3.dp), colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                c.origens.forEachIndexed { i, p ->
                    if (i > 0) HorizontalDivider()
                    // Tocar na origem escolhe um destino só dela; com destino próprio, a linha mostra para onde vai.
                    val proprio = c.destinosDasOrigens[p]
                    ListItem(
                        modifier = Modifier.clickable(enabled = permissao) { origemDoDestino = p },
                        leadingContent = { Icon(if (p == PASTA_DOWNLOAD) Icons.Outlined.Download else Icons.Outlined.Folder, contentDescription = null) },
                        headlineContent = { Text(File(p).name) },
                        supportingContent = when {
                            proprio != null -> { { Text("Para ${caminhoCurto(proprio)}", color = MaterialTheme.colorScheme.primary) } }
                            caminhoCurto(p) == File(p).name -> null
                            else -> { { Text(caminhoCurto(p)) } }
                        },
                        // Lixeira cinza e discreta; abre a confirmação "Remover?". Com uma origem só, não dá para remover.
                        trailingContent = if (proprio != null || c.origens.size > 1) {
                            { Row {
                                if (proprio != null) IconButton(onClick = { removerDestino = p }) {
                                    Icon(Icons.Outlined.Close, contentDescription = "Remover destino", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (c.origens.size > 1) IconButton(onClick = { removerPasta = p }) {
                                    Icon(androidx.compose.material.icons.Icons.Outlined.Delete, contentDescription = "Remover", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            } }
                        } else null,
                        colors = transparente,
                    )
                }
                HorizontalDivider()
                ListItem(
                    modifier = Modifier.clickable(enabled = permissao) { escolha = Escolha.ORIGEM },
                    leadingContent = { Icon(Icons.Outlined.CreateNewFolder, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                    headlineContent = { Text("Adicionar", color = MaterialTheme.colorScheme.primary) },
                    colors = transparente,
                )
            }
        }

        item { Titulo("Destino") }
        item {
            Card(shape = MaterialTheme.shapes.large, elevation = androidx.compose.material3.CardDefaults.cardElevation(3.dp), colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                ListItem(
                    modifier = Modifier.clickable(enabled = permissao) { escolha = Escolha.DESTINO },
                    leadingContent = { Icon(Icons.Outlined.FolderOpen, contentDescription = null) },
                    headlineContent = { Text(if (c.destino.isBlank()) "Mesma pasta" else File(c.destino).name) },
                    supportingContent = if (c.destino.isBlank()) null else { { Text(caminhoCurto(c.destino)) } },
                    trailingContent = {
                        if (c.destino.isNotBlank()) IconButton(onClick = { removerDestino = "" }) {
                            Icon(Icons.Outlined.Delete, contentDescription = "Remover destino", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    },
                    colors = transparente,
                )
            }
        }

        item { Titulo("Opções") }
        item {
            Card(shape = MaterialTheme.shapes.large, elevation = androidx.compose.material3.CardDefaults.cardElevation(3.dp), colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                ListItem(
                    modifier = Modifier.clickable { vm.definirIncluirSubpastas(!c.incluirSubpastas) },
                    leadingContent = { Icon(Icons.Outlined.AccountTree, contentDescription = null) },
                    headlineContent = { Text("Incluir subpastas") },
                    trailingContent = { Switch(checked = c.incluirSubpastas, onCheckedChange = vm::definirIncluirSubpastas) },
                    colors = transparente,
                )
                HorizontalDivider()
                ListItem(
                    modifier = Modifier.clickable { vm.definirApagarVazias(!c.apagarVazias) },
                    leadingContent = { Icon(Icons.Outlined.DeleteSweep, contentDescription = null) },
                    headlineContent = { Text("Apagar pastas vazias") },
                    trailingContent = { Switch(checked = c.apagarVazias, onCheckedChange = vm::definirApagarVazias) },
                    colors = transparente,
                )
                HorizontalDivider()
                ListItem(
                    modifier = Modifier.clickable { vm.definirNotificar(!c.notificar) },
                    leadingContent = { Icon(Icons.Outlined.Notifications, contentDescription = null) },
                    headlineContent = { Text("Notificar ao terminar") },
                    trailingContent = { Switch(checked = c.notificar, onCheckedChange = vm::definirNotificar) },
                    colors = transparente,
                )
            }
        }
    }

    escolha?.let { e ->
        SeletorPasta(
            titulo = if (e == Escolha.ORIGEM) "Pasta de origem" else "Pasta de destino",
            fechar = { escolha = null },
            criar = e == Escolha.DESTINO,
        ) { p ->
            if (e == Escolha.ORIGEM) vm.adicionarOrigem(p) else vm.definirDestino(p)
            escolha = null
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

/** Navega pelas pastas do armazenamento e devolve a escolhida. */
@Composable
internal fun SeletorPasta(titulo: String, fechar: () -> Unit, criar: Boolean = false, escolher: (String) -> Unit) {
    val raiz = remember { Environment.getExternalStorageDirectory().absolutePath }
    var atual by rememberSaveable { mutableStateOf(raiz) }
    var versao by remember { mutableStateOf(0) }
    var nova by remember { mutableStateOf(false) }
    val sub = remember(atual, versao) {
        File(atual).listFiles()?.filter { it.isDirectory && !it.name.startsWith(".") }
            ?.sortedBy { it.name.lowercase() }.orEmpty()
    }
    CaixaDialogo(
        titulo = titulo,
        aoFechar = fechar,
        textoAcao = "Escolher",
        aoConfirmar = { escolher(atual) },
    ) {
        run {
            Column {
                ListItem(
                    leadingContent = {
                        if (atual != raiz) IconButton(onClick = { atual = File(atual).parent ?: raiz }) {
                            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Voltar")
                        }
                    },
                    headlineContent = { Text(caminhoCurto(atual), style = MaterialTheme.typography.titleSmall) },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                )
                HorizontalDivider()
                LazyColumn(Modifier.fillMaxWidth().heightIn(max = 360.dp)) {
                    if (criar) item {
                        ListItem(
                            modifier = Modifier.clickable { nova = true },
                            leadingContent = { Icon(Icons.Outlined.CreateNewFolder, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                            headlineContent = { Text("Nova pasta", color = MaterialTheme.colorScheme.primary) },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        )
                    }
                    if (sub.isEmpty()) item {
                        Text("Sem subpastas", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(Espaco.gg))
                    }
                    items(sub, key = { it.absolutePath }) { f ->
                        ListItem(
                            modifier = Modifier.clickable { atual = f.absolutePath },
                            leadingContent = { Icon(Icons.Outlined.Folder, contentDescription = null) },
                            headlineContent = { Text(f.name) },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        )
                    }
                }
                Spacer(Modifier.height(Espaco.p))
            }
        }
    }
    if (nova) {
        var nome by remember { mutableStateOf("") }
        val limpo = nome.trim()
        val erro = when {
            limpo.isEmpty() -> "Digite um nome"
            '/' in limpo -> "Sem / no nome"
            File(atual, limpo).exists() -> "Nome já existe"
            else -> null
        }
        CaixaDialogo(
            titulo = "Nova pasta",
            aoFechar = { nova = false },
            textoAcao = "Criar",
            aoConfirmar = {
                if (erro == null) {
                    val p = File(atual, limpo)
                    if (p.mkdirs()) { atual = p.absolutePath; versao++ }
                    nova = false
                }
            },
        ) {
            com.organizadorpro.ui.TextoDaCaixa("Nome da pasta")
            Spacer(Modifier.height(Espaco.g))
            com.organizadorpro.ui.CampoNativo(texto = "", aoMudar = { nome = it }, comErro = erro != null && limpo.isNotEmpty())
            if (erro != null && limpo.isNotEmpty()) Text(
                erro, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = Espaco.g, top = Espaco.p),
            )
        }
    }
}
