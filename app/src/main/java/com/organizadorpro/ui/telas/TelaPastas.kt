package com.organizadorpro.ui.telas

import android.os.Environment
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material3.AlertDialog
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
import com.organizadorpro.data.PASTA_DOWNLOAD
import com.organizadorpro.ui.OrganizadorViewModel
import com.organizadorpro.ui.caminhoCurto
import com.organizadorpro.ui.theme.Espaco
import java.io.File

private enum class Escolha { ORIGEM, DESTINO }

@Composable
fun TelaPastas(c: Configuracao, permissao: Boolean, vm: OrganizadorViewModel) {
    var escolha by rememberSaveable { mutableStateOf<Escolha?>(null) }
    var removerPasta by remember { mutableStateOf<String?>(null) }
    val transparente = ListItemDefaults.colors(containerColor = Color.Transparent)
    removerPasta?.let { p ->
        AlertDialog(
            onDismissRequest = { removerPasta = null },
            title = { Text("Remover pasta?") },
            text = { Text("${File(p).name} deixa de ser organizada. Os arquivos dela não são apagados.") },
            confirmButton = { TextButton(onClick = { vm.removerOrigem(p); removerPasta = null }) { Text("Remover") } },
            dismissButton = { TextButton(onClick = { removerPasta = null }) { Text("Cancelar") } },
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(Espaco.gg),
        verticalArrangement = Arrangement.spacedBy(Espaco.m),
    ) {
        item { Text("Pastas", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(vertical = Espaco.m)) }
        if (!permissao) item { CartaoPermissao() }

        item { Titulo("Origem") }
        item {
            Card(shape = MaterialTheme.shapes.large, elevation = androidx.compose.material3.CardDefaults.cardElevation(3.dp)) {
                c.origens.forEachIndexed { i, p ->
                    if (i > 0) HorizontalDivider()
                    ListItem(
                        leadingContent = { Icon(if (p == PASTA_DOWNLOAD) Icons.Outlined.Download else Icons.Outlined.Folder, contentDescription = null) },
                        headlineContent = { Text(File(p).name) },
                        supportingContent = { Text(caminhoCurto(p)) },
                        trailingContent = {
                            if (c.origens.size > 1) IconButton(onClick = { removerPasta = p }) {
                                Icon(Icons.Outlined.Close, contentDescription = "Remover")
                            }
                        },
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
            Card(shape = MaterialTheme.shapes.large, elevation = androidx.compose.material3.CardDefaults.cardElevation(3.dp)) {
                ListItem(
                    modifier = Modifier.clickable(enabled = permissao) { escolha = Escolha.DESTINO },
                    leadingContent = { Icon(Icons.Outlined.FolderOpen, contentDescription = null) },
                    headlineContent = { Text(if (c.destino.isBlank()) "Mesma pasta" else File(c.destino).name) },
                    supportingContent = {
                        Text(if (c.destino.isBlank()) "As subpastas ficam dentro da origem" else caminhoCurto(c.destino))
                    },
                    trailingContent = {
                        if (c.destino.isNotBlank()) IconButton(onClick = { vm.definirDestino("") }) {
                            Icon(Icons.Outlined.Close, contentDescription = "Usar a mesma pasta")
                        }
                    },
                    colors = transparente,
                )
            }
        }

        item { Titulo("Opções") }
        item {
            Card(shape = MaterialTheme.shapes.large, elevation = androidx.compose.material3.CardDefaults.cardElevation(3.dp)) {
                ListItem(
                    modifier = Modifier.clickable { vm.definirIncluirSubpastas(!c.incluirSubpastas) },
                    leadingContent = { Icon(Icons.Outlined.AccountTree, contentDescription = null) },
                    headlineContent = { Text("Incluir subpastas") },
                    supportingContent = { Text("Instagram, Telegram e outras") },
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
        ) { p ->
            if (e == Escolha.ORIGEM) vm.adicionarOrigem(p) else vm.definirDestino(p)
            escolha = null
        }
    }
}

@Composable
private fun Titulo(texto: String) {
    Text(
        texto,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = Espaco.p, top = Espaco.m),
    )
}

/** Navega pelas pastas do armazenamento e devolve a escolhida. */
@Composable
private fun SeletorPasta(titulo: String, fechar: () -> Unit, escolher: (String) -> Unit) {
    val raiz = remember { Environment.getExternalStorageDirectory().absolutePath }
    var atual by rememberSaveable { mutableStateOf(raiz) }
    val sub = remember(atual) {
        File(atual).listFiles()?.filter { it.isDirectory && !it.name.startsWith(".") }
            ?.sortedBy { it.name.lowercase() }.orEmpty()
    }
    AlertDialog(
        onDismissRequest = fechar,
        title = { Text(titulo) },
        text = {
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
        },
        confirmButton = { TextButton(onClick = { escolher(atual) }) { Text("Escolher") } },
        dismissButton = { TextButton(onClick = fechar) { Text("Cancelar") } },
    )
}
