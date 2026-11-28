package com.organizadorpro.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material.icons.outlined.FolderZip
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.ClosedCaption
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.offset
import java.util.Locale

/** Ícones que a pessoa pode escolher para uma categoria. */
val ICONES: Map<String, ImageVector> = linkedMapOf(
    "imagem" to Icons.Outlined.Image,
    "documento" to Icons.Outlined.Description,
    "video" to Icons.Outlined.Movie,
    "musica" to Icons.Outlined.MusicNote,
    "aplicativo" to Icons.Outlined.Android,
    "compactado" to Icons.Outlined.FolderZip,
    "legenda" to Icons.Outlined.ClosedCaption,
    "torrent" to Icons.Outlined.SwapVert,
    "planilha" to Icons.Outlined.TableChart,
    "livro" to Icons.Outlined.Book,
    "pasta" to Icons.Outlined.Folder,
)

fun icone(chave: String): ImageVector = ICONES[chave] ?: Icons.Outlined.Folder
val ICONE_OUTROS = Icons.Outlined.MoreHoriz

fun tamanho(bytes: Long): String {
    val l = Locale.forLanguageTag("pt-BR")
    return when {
        bytes >= 1L shl 30 -> String.format(l, "%.1f GB", bytes / (1L shl 30).toDouble())
        bytes >= 1L shl 20 -> String.format(l, "%.0f MB", bytes / (1L shl 20).toDouble())
        bytes >= 1L shl 10 -> String.format(l, "%.0f KB", bytes / (1L shl 10).toDouble())
        else -> "$bytes B"
    }
}

/** "/storage/emulated/0/Download/Fotos" vira "Download/Fotos". */
fun caminhoCurto(caminho: String): String =
    caminho.removePrefix(android.os.Environment.getExternalStorageDirectory().absolutePath).trimStart('/').ifEmpty { "Armazenamento" }

/** Ícone da categoria; o torrent é uma bolinha com o "µ" (o Material não tem esse símbolo). */
@androidx.compose.runtime.Composable
fun IconeCategoria(chave: String, tint: androidx.compose.ui.graphics.Color, modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier, fundo: androidx.compose.ui.graphics.Color = androidx.compose.ui.graphics.Color.White) {
    if (chave == "torrent") {
        androidx.compose.foundation.layout.Box(
            modifier.size(24.dp).border(2.dp, tint, androidx.compose.foundation.shape.CircleShape),
            contentAlignment = androidx.compose.ui.Alignment.Center,
        ) {
            androidx.compose.material3.Text(
                "µ", color = tint, fontSize = 15.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                modifier = androidx.compose.ui.Modifier.offset(y = (-2).dp),
                style = androidx.compose.ui.text.TextStyle(platformStyle = androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = false)),
            )
        }
    } else {
        androidx.compose.material3.Icon(icone(chave), contentDescription = null, tint = tint, modifier = modifier)
    }
}
