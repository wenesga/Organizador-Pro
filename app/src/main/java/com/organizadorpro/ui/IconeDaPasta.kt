package com.organizadorpro.ui

// Ícone de cada pasta de origem: Download, imagens, vídeos, músicas e documentos têm o seu; a do WhatsApp usa o ícone do próprio app.

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import java.io.File

/** Pacote do app dono da pasta (WhatsApp e WhatsApp Business), pelo caminho ou pelo nome. */
private fun appDaPasta(caminho: String): String? {
    val c = caminho.lowercase()
    return when {
        "com.whatsapp.w4b" in c || "whatsapp business" in c -> "com.whatsapp.w4b"
        "com.whatsapp" in c || "whatsapp" in File(caminho).name.lowercase() -> "com.whatsapp"
        else -> null
    }
}

/** Ícone pelo nome das pastas de sempre do Android. */
private fun iconeDaPasta(caminho: String): ImageVector = when (File(caminho).name.lowercase()) {
    "download" -> Icons.Outlined.Download
    "dcim" -> Icons.Outlined.PhotoLibrary
    "pictures" -> Icons.Outlined.Image
    "movies" -> Icons.Outlined.VideoLibrary
    "music" -> Icons.Outlined.LibraryMusic
    "documents" -> Icons.Outlined.Description
    else -> Icons.Outlined.Folder
}

@Composable
fun IconeDaPasta(caminho: String) {
    val contexto = LocalContext.current
    // Ícone do app instalado; sem o app, fica o ícone de pasta.
    val icone = remember(caminho) {
        appDaPasta(caminho)?.let { pacote ->
            runCatching { contexto.packageManager.getApplicationIcon(pacote).toBitmap(96, 96).asImageBitmap() }.getOrNull()
        }
    }
    if (icone != null) Image(icone, contentDescription = null, modifier = Modifier.size(24.dp))
    else Icon(iconeDaPasta(caminho), contentDescription = null)
}
