package com.organizadorpro.ui.telas

import android.content.Intent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.shadow
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Check
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.border
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.clickable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Surface
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlin.math.roundToInt
import androidx.core.graphics.drawable.toBitmap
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
import androidx.compose.material.icons.outlined.Edit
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
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ListaOrganizados(
    item: ItemResultado,
    excluir: (List<ArquivoMovido>) -> Unit,
    renomear: (ArquivoMovido, String) -> Unit,
    fechar: (() -> Unit)?,
) {
    val contexto = LocalContext.current
    var selecionados by remember { mutableStateOf(setOf<String>()) }
    var confirmar by remember { mutableStateOf(false) }
    var renomeando by remember { mutableStateOf<ArquivoMovido?>(null) }
    fun chave(a: ArquivoMovido) = a.pasta + "/" + a.nome
    fun alternar(a: ArquivoMovido) {
        val k = chave(a)
        selecionados = if (k in selecionados) selecionados - k else selecionados + k
    }
    val escolhidos = item.arquivos.filter { chave(it) in selecionados }
    // Cartão de imagens ou vídeos vira grade de miniaturas; os outros ficam em lista de nomes.
    val visual = item.arquivos.isNotEmpty() && item.arquivos.count { temMiniatura(it.nome) } * 2 > item.arquivos.size

    val corpo: @Composable (Modifier) -> Unit = { arrastar ->
        // Lista longa: altura fixa, para a folha não recalcular o tamanho a cada linha que aparece.
        val altura = if (fechar == null) Modifier.fillMaxSize() else if (item.arquivos.size > 6) Modifier.fillMaxHeight(0.9f) else Modifier
        Column(Modifier.fillMaxWidth().then(altura).then(if (fechar != null) Modifier.navigationBarsPadding() else Modifier)) {
            Column(
                Modifier.fillMaxWidth().then(arrastar),
            ) {
                if (fechar != null) {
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
                }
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
                            if (escolhidos.size == 1) "1 selecionado" else "${escolhidos.size} selecionados",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = { selecionados = item.arquivos.map { chave(it) }.toSet() }) { Text("Todos") }
                        if (escolhidos.size == 1) IconButton(onClick = { renomeando = escolhidos.first() }) {
                            Icon(Icons.Outlined.Edit, contentDescription = "Renomear")
                        }
                        IconButton(onClick = { confirmar = true }) { Icon(Icons.Outlined.Delete, contentDescription = "Excluir") }
                    }
                }
            }
            if (visual) {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(104.dp),
                    modifier = Modifier.weight(1f, fill = false),
                    contentPadding = PaddingValues(Espaco.g),
                    horizontalArrangement = Arrangement.spacedBy(Espaco.g),
                    verticalArrangement = Arrangement.spacedBy(Espaco.g),
                ) {
                    items(item.arquivos, key = { chave(it) }) { a ->
                        val marcado = chave(a) in selecionados
                        val forma = RoundedCornerShape(14.dp)
                        // Marcada, a miniatura encolhe um pouco e ganha um anel: dá para ver o que está escolhido sem esconder a imagem.
                        val escala by animateFloatAsState(if (marcado) 0.92f else 1f, tween(160), label = "escala")
                        Box(
                            Modifier.aspectRatio(1f)
                                .graphicsLayer { scaleX = escala; scaleY = escala }
                                .shadow(3.dp, forma)
                                .clip(forma)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .then(if (marcado) Modifier.border(3.dp, MaterialTheme.colorScheme.primary, forma) else Modifier)
                                .combinedClickable(
                                    onClick = { if (selecionados.isNotEmpty()) alternar(a) else if (ehApk(a.nome)) instalarApk(contexto, File(a.pasta, a.nome)) else abrirArquivo(contexto, a) },
                                    onLongClick = { alternar(a) },
                                ),
                        ) {
                            Miniatura(a)
                            if (!ehImagem(a.nome) && !ehVideo(a.nome)) Text(
                                a.nome, maxLines = 2, overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelSmall, color = Color.White,
                                modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth()
                                    .background(Color.Black.copy(alpha = 0.55f)).padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                            if (ehVideo(a.nome)) Box(
                                Modifier.align(Alignment.Center).size(36.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.45f)),
                                contentAlignment = Alignment.Center,
                            ) { Icon(Icons.Outlined.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp)) }
                            if (selecionados.isNotEmpty()) Box(
                                Modifier.align(Alignment.TopEnd).padding(8.dp).size(22.dp).clip(CircleShape)
                                    .background(if (marcado) MaterialTheme.colorScheme.primary else Color.Black.copy(alpha = 0.35f))
                                    .border(1.5.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) { if (marcado) Icon(Icons.Outlined.Check, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(15.dp)) }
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
                                onClick = { if (selecionados.isNotEmpty()) alternar(a) else if (ehApk(a.nome)) instalarApk(contexto, File(a.pasta, a.nome)) else abrirArquivo(contexto, a) },
                                onLongClick = { alternar(a) },
                            ),
                            leadingContent = { IconeTipo(a) },
                            trailingContent = if (selecionados.isEmpty()) null else {
                                { Checkbox(checked = marcado, onCheckedChange = null) }
                            },
                            headlineContent = { Text(a.nome, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            supportingContent = {
                                Text(
                                    caminhoCurto(a.pasta), maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            },
                            colors = ListItemDefaults.colors(
                                containerColor = if (marcado) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) else Color.Transparent,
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
    if (fechar != null) FolhaDeBaixo(fechar, corpo) else corpo(Modifier)
    renomeando?.let { a ->
        DialogoRenomear(a, item.arquivos.map { it.nome }.toSet() - a.nome, { renomeando = null }) { novo ->
            renomear(a, novo)
            selecionados = emptySet()
            renomeando = null
        }
    }
    if (confirmar) AlertDialog(
        onDismissRequest = { confirmar = false },
        title = { Text(if (escolhidos.size == 1) "Excluir 1 arquivo?" else "Excluir ${escolhidos.size} arquivos?") },
        text = { Text(if (escolhidos.size == 1) "Ele será apagado do aparelho e não dá para desfazer." else "Eles serão apagados do aparelho e não dá para desfazer.") },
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

/** Ícone da lista: o do próprio app para APK, anel com o "µ" para torrent e o ícone cinza do Material para o resto. */
@Composable
private fun IconeTipo(a: ArquivoMovido) {
    val nome = a.nome
    if (ehApk(nome)) {
        val contexto = LocalContext.current
        val caminho = a.pasta + "/" + a.nome
        val info by produceState<InfoApk?>(null, caminho) { value = withContext(Dispatchers.IO) { lerApk(contexto, caminho) } }
        val ic = info?.icone
        if (ic != null) Image(ic, contentDescription = null, modifier = Modifier.size(40.dp))
        else Icon(Icons.Outlined.Android, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    } else if (nome.substringAfterLast('.', "").lowercase() == "torrent") {
        com.organizadorpro.ui.IconeCategoria("torrent", MaterialTheme.colorScheme.onSurfaceVariant)
    } else {
        Icon(iconeDoTipo(nome), contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun ehApk(nome: String) = nome.substringAfterLast('.', "").lowercase() == "apk"

private class InfoApk(val nome: String, val versao: String, val icone: androidx.compose.ui.graphics.ImageBitmap?)

/** Nome, versão e ícone de dentro do APK. */
private fun lerApk(c: android.content.Context, caminho: String): InfoApk? = runCatching {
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
private fun instalarApk(c: android.content.Context, f: File) {
    if (!c.packageManager.canRequestPackageInstalls()) {
        Toast.makeText(c, "Permita instalar apps pelo Organizador e toque de novo", Toast.LENGTH_LONG).show()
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

/**
 * Folha de baixo própria: sobe devagar e desce arrastando, tanto pelo topo quanto pela própria lista quando ela está no começo.
 * O ModalBottomSheet do Material não deixava ajustar a velocidade e brigava com a rolagem.
 */
@Composable
private fun FolhaDeBaixo(fechar: () -> Unit, conteudo: @Composable (Modifier) -> Unit) {
    val escopo = rememberCoroutineScope()
    val alturaTela = with(LocalDensity.current) { LocalConfiguration.current.screenHeightDp.dp.toPx() }
    var y by remember { mutableFloatStateOf(alturaTela) }
    var altura by remember { mutableFloatStateOf(alturaTela) }

    fun levarPara(alvo: Float, ms: Int, depois: () -> Unit = {}) {
        escopo.launch {
            animate(y, alvo, animationSpec = tween(ms, easing = FastOutSlowInEasing)) { v, _ -> y = v }
            depois()
        }
    }
    fun fecharAnimado() = levarPara(altura, 300) { fechar() }
    fun soltar(velocidade: Float) {
        if (y > altura * 0.3f || velocidade > 1500f) fecharAnimado() else levarPara(0f, 250)
    }
    LaunchedEffect(Unit) { animate(alturaTela, 0f, animationSpec = tween(480, easing = FastOutSlowInEasing)) { v, _ -> y = v } }

    val conexao = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < 0f && y > 0f) {
                    val novo = (y + available.y).coerceAtLeast(0f)
                    val usado = novo - y
                    y = novo
                    return Offset(0f, usado)
                }
                return Offset.Zero
            }
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (available.y > 0f && source == NestedScrollSource.UserInput) {
                    y += available.y
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }
            override suspend fun onPreFling(available: Velocity): Velocity {
                if (y > 0f) { soltar(available.y); return available }
                return Velocity.Zero
            }
        }
    }
    val arrastarTopo = Modifier.draggable(
        state = rememberDraggableState { dy -> y = (y + dy).coerceAtLeast(0f) },
        orientation = Orientation.Vertical,
        onDragStopped = { v -> soltar(v) },
    )

    Dialog(
        onDismissRequest = { fecharAnimado() },
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Box(Modifier.fillMaxSize()) {
            Box(
                Modifier.fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.32f * (1f - (y / altura).coerceIn(0f, 1f))))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { fecharAnimado() },
            )
            Surface(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                    .onSizeChanged { altura = it.height.toFloat().coerceAtLeast(1f) }
                    .offset { IntOffset(0, y.roundToInt()) }
                    .nestedScroll(conexao),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) { Column { conteudo(arrastarTopo) } }
        }
    }
}

/** Pede o nome novo; o cursor já começa no fim do nome, e o campo rola junto com ele em nomes longos. */
@Composable
private fun DialogoRenomear(a: ArquivoMovido, usados: Set<String>, fechar: () -> Unit, ok: (String) -> Unit) {
    var campo by remember {
        mutableStateOf(androidx.compose.ui.text.input.TextFieldValue(a.nome, androidx.compose.ui.text.TextRange(a.nome.length)))
    }
    val foco = remember { androidx.compose.ui.focus.FocusRequester() }
    val novo = campo.text.trim()
    val erro = when {
        novo.isEmpty() -> "Digite um nome"
        '/' in novo -> "O nome não pode ter /"
        novo in usados || (novo != a.nome && File(a.pasta, novo).exists()) -> "Já existe um arquivo com esse nome"
        else -> null
    }
    LaunchedEffect(Unit) { foco.requestFocus() }
    AlertDialog(
        onDismissRequest = fechar,
        title = { Text("Renomear") },
        text = {
            androidx.compose.material3.OutlinedTextField(
                value = campo, onValueChange = { campo = it }, singleLine = true,
                isError = erro != null && novo != a.nome,
                supportingText = { if (erro != null && novo != a.nome) Text(erro) },
                modifier = Modifier.fillMaxWidth().focusRequester(foco),
            )
        },
        confirmButton = { TextButton(onClick = { ok(novo) }, enabled = erro == null && novo != a.nome) { Text("Renomear") } },
        dismissButton = { TextButton(onClick = fechar) { Text("Cancelar") } },
    )
}
