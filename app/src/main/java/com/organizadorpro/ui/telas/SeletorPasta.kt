package com.organizadorpro.ui.telas

// Seletor de pastas próprio: navega pelo armazenamento e devolve a pasta escolhida (com Nova pasta no destino).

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
import com.organizadorpro.ui.OrganizadorViewModel
import com.organizadorpro.ui.caminhoCurto
import com.organizadorpro.ui.theme.Espaco
import androidx.compose.material.icons.outlined.CreateNewFolder
import java.io.File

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
                            leadingContent = { Icon(Icons.Outlined.CreateNewFolder, contentDescription = null, tint = com.organizadorpro.ui.theme.textoDestaque()) },
                            headlineContent = { Text("Nova pasta", color = com.organizadorpro.ui.theme.textoDestaque()) },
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
