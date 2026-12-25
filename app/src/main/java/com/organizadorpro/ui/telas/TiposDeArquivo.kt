package com.organizadorpro.ui.telas

// Tipos de arquivo (pela extensão), miniaturas, ícones por tipo, abrir arquivo e instalar APK.

import android.content.Intent
import androidx.core.graphics.drawable.toBitmap
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.outlined.InsertDriveFile
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.webkit.MimeTypeMap
import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material3.Icon
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import com.organizadorpro.data.ArquivoMovido
import java.io.File
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal val EXT_IMAGEM = setOf("jpg", "jpeg", "png", "gif", "webp", "bmp", "heic", "heif", "avif")
internal val EXT_AUDIO = setOf("mp3", "m4a", "flac", "wav", "ogg", "opus", "aac", "wma")
internal val EXT_VIDEO = setOf("mp4", "mkv", "avi", "mov", "webm", "3gp", "m4v", "ts")

internal fun ehImagem(nome: String) = nome.substringAfterLast('.', "").lowercase() in EXT_IMAGEM
internal fun ehVideo(nome: String) = nome.substringAfterLast('.', "").lowercase() in EXT_VIDEO
internal fun ehAudio(nome: String) = nome.substringAfterLast('.', "").lowercase() in EXT_AUDIO
internal val EXT_COMPACTADO = setOf("zip", "rar", "7z", "gz", "bz2", "tar", "xz", "tgz")

internal val EXT_LEGENDA = setOf("srt", "sub", "sbv", "smi", "ssa", "ass", "vtt")
internal val EXT_DOCUMENTO = setOf("pdf", "doc", "docx", "odt", "rtf", "txt", "xls", "xlsx", "ods", "csv", "ppt", "pptx", "pps", "ppsx", "epub")

/** Ícone na frente de cada nome da lista: o mesmo que a categoria do tipo usa nos cartões. */
internal fun iconeDoTipo(nome: String): androidx.compose.ui.graphics.vector.ImageVector {
    val ext = nome.substringAfterLast('.', "").lowercase()
    return when {
        ext in EXT_COMPACTADO -> com.organizadorpro.ui.icone("compactado")
        ext in setOf("apk", "apks", "xapk") -> com.organizadorpro.ui.icone("aplicativo")
        ext in EXT_LEGENDA -> com.organizadorpro.ui.icone("legenda")
        ext in EXT_DOCUMENTO -> com.organizadorpro.ui.icone("documento")
        ehImagem(nome) || ehSvg(nome) -> com.organizadorpro.ui.icone("imagem")
        ehVideo(nome) -> com.organizadorpro.ui.icone("video")
        ehAudio(nome) -> com.organizadorpro.ui.icone("musica")
        else -> Icons.Outlined.InsertDriveFile
    }
}

internal fun ehPdf(nome: String) = nome.substringAfterLast('.', "").lowercase() == "pdf"
internal fun temMiniatura(nome: String) = ehImagem(nome) || ehVideo(nome) || ehAudio(nome) || ehPdf(nome) || ehSvg(nome)

internal val cacheMiniaturas = object : android.util.LruCache<String, android.graphics.Bitmap>(80) {}

/** Miniatura do arquivo, carregada fora da tela principal; sem miniatura, mostra um ícone de arquivo. */
@Composable
internal fun Miniatura(a: ArquivoMovido, margemDoIcone: Dp = 28.dp) {
    val caminho = a.pasta + "/" + a.nome
    val bmp by produceState<android.graphics.Bitmap?>(cacheMiniaturas.get(caminho), caminho) {
        if (value == null) value = withContext(Dispatchers.IO) {
            runCatching {
                val f = File(caminho)
                val t = android.util.Size(320, 320)
                when {
                    ehImagem(a.nome) -> android.media.ThumbnailUtils.createImageThumbnail(f, t, null)
                    ehVideo(a.nome) -> android.media.ThumbnailUtils.createVideoThumbnail(f, t, null)
                    ehAudio(a.nome) -> capaDoAudio(f)
                    ehPdf(a.nome) -> primeiraPaginaPdf(f)
                    ehSvg(a.nome) -> desenharSvg(f, t.width)
                    else -> null
                }
            }.getOrNull()?.also { cacheMiniaturas.put(caminho, it) }
        }
    }
    val b = bmp
    if (b != null) Image(b.asImageBitmap(), contentDescription = a.nome, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
    else Icon(
        iconeDoTipo(a.nome), contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.fillMaxSize().padding(margemDoIcone),
    )
}

/** Capa embutida na música, se tiver. */
internal fun capaDoAudio(f: File): android.graphics.Bitmap? {
    val r = android.media.MediaMetadataRetriever()
    return try {
        r.setDataSource(f.absolutePath)
        r.embeddedPicture?.let { b ->
            val opc = android.graphics.BitmapFactory.Options().apply { inSampleSize = 2 }
            android.graphics.BitmapFactory.decodeByteArray(b, 0, b.size, opc)
        }
    } finally {
        r.release()
    }
}

/** Primeira página do PDF, sobre fundo branco. */
internal fun primeiraPaginaPdf(f: File): android.graphics.Bitmap? {
    val pfd = android.os.ParcelFileDescriptor.open(f, android.os.ParcelFileDescriptor.MODE_READ_ONLY)
    return try {
        android.graphics.pdf.PdfRenderer(pfd).use { r ->
            if (r.pageCount == 0) return null
            r.openPage(0).use { pg ->
                val larg = 360
                val alt = (larg * pg.height / pg.width.toFloat()).toInt().coerceAtLeast(1)
                val bmp = android.graphics.Bitmap.createBitmap(larg, alt, android.graphics.Bitmap.Config.ARGB_8888)
                bmp.eraseColor(android.graphics.Color.WHITE)
                pg.render(bmp, null, null, android.graphics.pdf.PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                bmp
            }
        }
    } finally {
        pfd.close()
    }
}

/** Abre o arquivo pelo seletor normal do sistema (que cuida do "Sempre / Só uma vez"). */
internal fun abrirArquivo(contexto: android.content.Context, a: ArquivoMovido) {
    val f = File(a.pasta, a.nome)
    if (!f.isFile) {
        Toast.makeText(contexto, "Arquivo não encontrado", Toast.LENGTH_SHORT).show()
        return
    }
    val uri = FileProvider.getUriForFile(contexto, "${contexto.packageName}.arquivos", f)
    val mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(f.extension.lowercase()) ?: "*/*"
    val intent = Intent(Intent.ACTION_VIEW).setDataAndType(uri, mime).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    runCatching { contexto.startActivity(intent) }
        .onFailure { Toast.makeText(contexto, "Nenhum app abre este arquivo", Toast.LENGTH_SHORT).show() }
}

/** Ícone da lista: o do próprio app para APK, o desenho para SVG, anel com o "µ" para torrent e o ícone cinza do Material para o resto. */
@Composable
internal fun IconeTipo(a: ArquivoMovido) {
    val nome = a.nome
    val forma = RoundedCornerShape(12.dp)
    if (ehApk(nome)) {
        val contexto = LocalContext.current
        val caminho = a.pasta + "/" + a.nome
        val info by produceState<InfoApk?>(null, caminho) { value = withContext(Dispatchers.IO) { lerApk(contexto, caminho) } }
        val ic = info?.icone
        if (ic != null) Image(ic, contentDescription = null, modifier = Modifier.size(44.dp).clip(forma))
        else CaixaDoIcone(forma) { Icon(Icons.Outlined.Android, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) }
    } else if (ehSvg(nome)) {
        CaixaDoIcone(forma) { Miniatura(a, margemDoIcone = 10.dp) }
    } else if (nome.substringAfterLast('.', "").lowercase() == "torrent") {
        CaixaDoIcone(forma) { com.organizadorpro.ui.IconeCategoria("torrent", MaterialTheme.colorScheme.onSurfaceVariant) }
    } else {
        CaixaDoIcone(forma) { Icon(iconeDoTipo(nome), contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

/** Caixinha quadrada do ícone, no mesmo estilo das miniaturas. */
@Composable
internal fun CaixaDoIcone(forma: androidx.compose.ui.graphics.Shape, conteudo: @Composable () -> Unit) {
    Box(
        Modifier.size(44.dp).clip(forma).background(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center,
    ) { conteudo() }
}

internal fun ehApk(nome: String) = nome.substringAfterLast('.', "").lowercase() == "apk"

internal class InfoApk(val nome: String, val versao: String, val icone: androidx.compose.ui.graphics.ImageBitmap?)

/** Nome, versão e ícone de dentro do APK. */
internal fun lerApk(c: android.content.Context, caminho: String): InfoApk? = runCatching {
    val pm = c.packageManager
    val pi = pm.getPackageArchiveInfo(caminho, 0) ?: return null
    val ai = pi.applicationInfo ?: return null
    ai.sourceDir = caminho
    ai.publicSourceDir = caminho
    InfoApk(
        ai.loadLabel(pm).toString(),
        pi.versionName.orEmpty(),
        runCatching { ai.loadIcon(pm).toBitmap(120, 120).asImageBitmap() }.getOrNull(),
    )
}.getOrNull()

/** Entrega o APK ao instalador do sistema, que mostra a própria tela de instalar ou cancelar. */
internal fun instalarApk(c: android.content.Context, f: File) {
    if (!c.packageManager.canRequestPackageInstalls()) {
        Toast.makeText(c, "Permita instalar apps", Toast.LENGTH_LONG).show()
        c.startActivity(
            Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, android.net.Uri.parse("package:${c.packageName}")),
        )
        return
    }
    val uri = FileProvider.getUriForFile(c, "${c.packageName}.arquivos", f)
    val intent = Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/vnd.android.package-archive")
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    runCatching { c.startActivity(intent) }
        .onFailure { Toast.makeText(c, "Não foi possível instalar", Toast.LENGTH_SHORT).show() }
}
