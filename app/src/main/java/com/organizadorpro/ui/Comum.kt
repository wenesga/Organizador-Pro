package com.organizadorpro.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Subtitles
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.ui.graphics.vector.ImageVector
import java.util.Locale

/** Ícones que a pessoa pode escolher para uma categoria. */
val ICONES: Map<String, ImageVector> = linkedMapOf(
    "imagem" to Icons.Outlined.Image,
    "documento" to Icons.Outlined.Description,
    "video" to Icons.Outlined.Movie,
    "musica" to Icons.Outlined.MusicNote,
    "aplicativo" to Icons.Outlined.Android,
    "compactado" to Icons.Outlined.Archive,
    "legenda" to Icons.Outlined.Subtitles,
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
