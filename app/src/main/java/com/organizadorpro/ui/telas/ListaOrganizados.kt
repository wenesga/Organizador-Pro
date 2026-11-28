package com.organizadorpro.ui.telas

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.outlined.InsertDriveFile
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.webkit.MimeTypeMap
import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material.icons.outlined.FolderZip
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import com.organizadorpro.data.ArquivoMovido
import java.io.File
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.organizadorpro.data.ItemResultado
import com.organizadorpro.ui.caminhoCurto
import com.organizadorpro.ui.tamanho
import com.organizadorpro.ui.theme.Espaco
import kotlinx.coroutines.launch

/**
 * Lista do que foi movido na última organização, para achar onde um arquivo foi parar.
 *
 * Folha por baixo, mas com o arrasto da própria folha desligado: era ele que brigava com a rolagem
 * da lista e fazia tudo tremer. Para fechar, arraste o topo (alça e título) para baixo, toque fora ou use o voltar.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ListaOrganizados(item: ItemResultado, excluir: (List<ArquivoMovido>) -> Unit, fechar: () -> Unit) {
    val contexto = LocalContext.current
    var selecionados by remember { mutableStateOf(setOf<String>()) }
    var confirmar by remember { mutableStateOf(false) }
    fun chave(a: ArquivoMovido) = a.pasta + "/" + a.nome
    fun alternar(a: ArquivoMovido) {
        val k = chave(a)
        selecionados = if (k in selecionados) selecionados - k else selecionados + k
    }
    val escolhidos = item.arquivos.filter { chave(it) in selecionados }
    // Cartão de imagens ou vídeos vira grade de miniaturas; os outros ficam em lista de nomes.
    val visual = item.arquivos.isNotEmpty() && item.arquivos.count { temMiniatura(it.nome) } * 2 > item.arquivos.size

    val estado = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val escopo = rememberCoroutineScope()
    val limite = with(LocalDensity.current) { 72.dp.toPx() }

    ModalBottomSheet(
        onDismissRequest = fechar,
        sheetState = estado,
        sheetGesturesEnabled = false,
        dragHandle = null,
    ) {
        // Lista longa: altura fixa, para a folha não recalcular o tamanho a cada linha que aparece.
        val altura = if (item.arquivos.size > 6) Modifier.fillMaxHeight(0.9f) else Modifier
        Column(Modifier.fillMaxWidth().then(altura).navigationBarsPadding()) {
            Column(
                Modifier.fillMaxWidth().pointerInput(Unit) {
                    var total = 0f
                    detectVerticalDragGestures(
                        onDragStart = { total = 0f },
                        onVerticalDrag = { _, dy -> total += dy },
                        onDragEnd = {
                            if (total > limite) escopo.launch { estado.hide() }.invokeOnCompletion { fechar() }
                        },
                    )
                },
            ) {
                Box(Modifier.fillMaxWidth().padding(top = Espaco.g, bottom = Espaco.m), contentAlignment = Alignment.Center) {
                    Box(
                        Modifier.width(32.dp).height(4.dp)
                            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(2.dp)),
                    )
                }
                Text(
                    item.categoria,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = Espaco.xg),
                )
                if (escolhidos.isEmpty()) {
                    Text(
                        "${item.quantidade} · ${tamanho(item.bytes)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = Espaco.xg, vertical = Espaco.p),
                    )
                } else {
                    Row(Modifier.fillMaxWidth().padding(horizontal = Espaco.m), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { selecionados = emptySet() }) { Icon(Icons.Outlined.Close, contentDescription = "Cancelar seleção") }
                        Text(
                            "${escolhidos.size} selecionados",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = { selecionados = item.arquivos.map { chave(it) }.toSet() }) { Text("Todos") }
                        IconButton(onClick = { confirmar = true }) { Icon(Icons.Outlined.Delete, contentDescription = "Excluir") }
                    }
                }
            }
            if (visual) {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(104.dp),
                    modifier = Modifier.weight(1f, fill = false),
                    contentPadding = PaddingValues(Espaco.m),
                    horizontalArrangement = Arrangement.spacedBy(Espaco.p),
                    verticalArrangement = Arrangement.spacedBy(Espaco.p),
                ) {
                    items(item.arquivos, key = { chave(it) }) { a ->
                        val marcado = chave(a) in selecionados
                        Box(
                            Modifier.aspectRatio(1f).clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .combinedClickable(
                                    onClick = { if (selecionados.isNotEmpty()) alternar(a) else abrirArquivo(contexto, a) },
                                    onLongClick = { alternar(a) },
                                ),
                        ) {
                            Miniatura(a)
                            if (!ehImagem(a.nome) && !ehVideo(a.nome)) Text(
                                a.nome, maxLines = 2, overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelSmall, color = Color.White,
                                modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth()
                                    .background(Color.Black.copy(alpha = 0.55f)).padding(horizontal = 6.dp, vertical = 3.dp),
                            )
                            if (ehVideo(a.nome)) Icon(
                                Icons.Outlined.PlayCircle, contentDescription = null, tint = Color.White,
                                modifier = Modifier.align(Alignment.Center).size(32.dp),
                            )
                            if (marcado) Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)))
                            if (selecionados.isNotEmpty()) Checkbox(
                                checked = marcado, onCheckedChange = null,
                                modifier = Modifier.align(Alignment.TopStart).padding(Espaco.p),
                            )
                        }
                    }
                    if (item.quantidade > item.arquivos.size) item(span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            "e mais ${item.quantidade - item.arquivos.size}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(Espaco.g),
                        )
                    }
                }
            } else {
                LazyColumn(Modifier.weight(1f, fill = false)) {
                    items(item.arquivos, key = { chave(it) }) { a ->
                        val marcado = chave(a) in selecionados
                        ListItem(
                            modifier = Modifier.combinedClickable(
                                onClick = { if (selecionados.isNotEmpty()) alternar(a) else abrirArquivo(contexto, a) },
                                onLongClick = { alternar(a) },
                            ),
                            leadingContent = {
                                if (selecionados.isEmpty()) IconeTipo(a.nome)
                                else Checkbox(checked = marcado, onCheckedChange = null)
                            },
                            headlineContent = { Text(a.nome, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            supportingContent = {
                                Text(
                                    caminhoCurto(a.pasta), maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            },
                            colors = ListItemDefaults.colors(
                                containerColor = if (marcado) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                            ),
                        )
                    }
                    if (item.quantidade > item.arquivos.size) item {
                        Text(
                            "e mais ${item.quantidade - item.arquivos.size}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = Espaco.xg, vertical = Espaco.g),
                        )
                    }
                }
            }
        }
    }
    if (confirmar) AlertDialog(
        onDismissRequest = { confirmar = false },
        title = { Text(if (escolhidos.size == 1) "Excluir 1 arquivo?" else "Excluir ${escolhidos.size} arquivos?") },
        text = { Text("Eles serão apagados do aparelho e não dá para desfazer.") },
        confirmButton = {
            TextButton(onClick = {
                excluir(escolhidos)
                selecionados = emptySet()
                confirmar = false
            }) { Text("Excluir") }
        },
        dismissButton = { TextButton(onClick = { confirmar = false }) { Text("Cancelar") } },
    )
}

private val EXT_IMAGEM = setOf("jpg", "jpeg", "png", "gif", "webp", "bmp", "heic", "heif", "avif")
private val EXT_AUDIO = setOf("mp3", "m4a", "flac", "wav", "ogg", "opus", "aac", "wma")
private val EXT_VIDEO = setOf("mp4", "mkv", "avi", "mov", "webm", "3gp", "m4v", "ts")

private fun ehImagem(nome: String) = nome.substringAfterLast('.', "").lowercase() in EXT_IMAGEM
private fun ehVideo(nome: String) = nome.substringAfterLast('.', "").lowercase() in EXT_VIDEO
private fun ehAudio(nome: String) = nome.substringAfterLast('.', "").lowercase() in EXT_AUDIO
private val EXT_COMPACTADO = setOf("zip", "rar", "7z", "gz", "bz2", "tar", "xz", "tgz")

/** Ícone na frente de cada nome da lista: pilha de arquivo para compactados, robô para apps, folha para o resto. */
private fun iconeDoTipo(nome: String) = when (nome.substringAfterLast('.', "").lowercase()) {
    in EXT_COMPACTADO -> Icons.Outlined.FolderZip
    "apk", "apks", "xapk" -> Icons.Outlined.Android
    else -> Icons.Outlined.InsertDriveFile
}

private fun ehPdf(nome: String) = nome.substringAfterLast('.', "").lowercase() == "pdf"
private fun temMiniatura(nome: String) = ehImagem(nome) || ehVideo(nome) || ehAudio(nome) || ehPdf(nome)

private val cacheMiniaturas = object : android.util.LruCache<String, android.graphics.Bitmap>(80) {}

/** Miniatura do arquivo, carregada fora da tela principal; sem miniatura, mostra um ícone de arquivo. */
@Composable
private fun Miniatura(a: ArquivoMovido) {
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
                    else -> null
                }
            }.getOrNull()?.also { cacheMiniaturas.put(caminho, it) }
        }
    }
    val b = bmp
    if (b != null) Image(b.asImageBitmap(), contentDescription = a.nome, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
    else Icon(
        if (ehAudio(a.nome)) Icons.Outlined.MusicNote else Icons.Outlined.InsertDriveFile, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.fillMaxSize().padding(28.dp),
    )
}

/** Capa embutida na música, se tiver. */
private fun capaDoAudio(f: File): android.graphics.Bitmap? {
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
private fun primeiraPaginaPdf(f: File): android.graphics.Bitmap? {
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
private fun abrirArquivo(contexto: android.content.Context, a: ArquivoMovido) {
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

/** Ícone da lista: anel com o "µ" para torrent; para os outros tipos, o ícone cinza do Material. */
@Composable
private fun IconeTipo(nome: String) {
    if (nome.substringAfterLast('.', "").lowercase() == "torrent") {
        com.organizadorpro.ui.IconeCategoria("torrent", MaterialTheme.colorScheme.onSurfaceVariant)
    } else {
        Icon(iconeDoTipo(nome), contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
