package com.organizadorpro.ui.telas

import android.content.Intent
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.DriveFileMove
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Share
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.activity.compose.BackHandler
import com.organizadorpro.ui.CaixaDialogo
import com.organizadorpro.ui.TextoDaCaixa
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
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.SelectAll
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
    copiar: (List<ArquivoMovido>, String) -> Unit = { _, _ -> },
    mover: (List<ArquivoMovido>, String) -> Unit = { _, _ -> },
    fechar: (() -> Unit)?,
    aoMudarSelecao: (Boolean) -> Unit = {},
    /** Na aba (sem folha): entrega a barra de ações para ficar no lugar da barra de abas. */
    aoBarraInferior: ((@Composable () -> Unit)?) -> Unit = {},
    /** Na aba: o cabeçalho (nome, origem, contagem), trocado pela barra de seleção no mesmo quadro. */
    cabecalhoDaAba: (@Composable () -> Unit)? = null,
) {
    val contexto = LocalContext.current
    var selecionados by remember { mutableStateOf(setOf<String>()) }
    var confirmar by remember { mutableStateOf(false) }
    var renomeando by remember { mutableStateOf<ArquivoMovido?>(null) }
    var informando by remember { mutableStateOf<ArquivoMovido?>(null) }
    var escolhendoDestino by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(selecionados.isNotEmpty()) { aoMudarSelecao(selecionados.isNotEmpty()) }
    fun chave(a: ArquivoMovido) = a.pasta + "/" + a.nome
    fun alternar(a: ArquivoMovido) {
        val k = chave(a)
        selecionados = if (k in selecionados) selecionados - k else selecionados + k
    }
    val escolhidos = item.arquivos.filter { chave(it) in selecionados }

    // Na aba: a barra de ações sobe para a barra de baixo da tela, no lugar da de abas.
    if (fechar == null) {
        val escolhidosAgora by androidx.compose.runtime.rememberUpdatedState(escolhidos)
        val barraDeAcoes = remember {
            val f: @Composable () -> Unit = {
                BarraInferiorDeAcoes(
                    unico = escolhidosAgora.size == 1,
                    aoCompartilhar = { compartilhar(contexto, escolhidosAgora) },
                    aoCopiar = { escolhendoDestino = "copiar" },
                    aoMover = { escolhendoDestino = "mover" },
                    aoAbrirCom = { abrirCom(contexto, escolhidosAgora.first()) },
                    aoInformar = { informando = escolhidosAgora.first() },
                    aoRenomear = { renomeando = escolhidosAgora.first() },
                    aoExcluir = { confirmar = true },
                )
            }
            f
        }
        val temSelecao = selecionados.isNotEmpty()
        androidx.compose.runtime.DisposableEffect(temSelecao) {
            aoBarraInferior(if (temSelecao) barraDeAcoes else null)
            onDispose { aoBarraInferior(null) }
        }
    }
    // Cartão de imagens ou vídeos vira grade de miniaturas; os outros ficam em lista de nomes.
    val visual = item.arquivos.isNotEmpty() && item.arquivos.count { temMiniatura(it.nome) } * 2 > item.arquivos.size

    val corpo: @Composable (Modifier) -> Unit = { arrastar ->
        androidx.compose.runtime.DisposableEffect(Unit) { onDispose { com.organizadorpro.ui.ReprodutorInterno.parar() } }
        // Voltar com arquivos marcados só desmarca; sair da página fica para o voltar seguinte.
        BackHandler(enabled = selecionados.isNotEmpty()) { selecionados = emptySet() }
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
                }
                if (escolhidos.isEmpty()) {
                    if (fechar == null) cabecalhoDaAba?.invoke()
                    if (fechar != null) Text(
                        item.categoria,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(horizontal = Espaco.xg),
                    )
                    // Na aba, a contagem e o tamanho ficam no cabeçalho (ao lado do nome da origem); só a folha mostra aqui.
                    if (fechar != null) Text(
                        "${item.quantidade} · ${tamanho(item.bytes)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = Espaco.xg, vertical = Espaco.p),
                    )
                } else {
                    // Barra do topo, no lugar do título: voltar (desmarca), contador e selecionar tudo.
                    Row(
                        (if (fechar == null) Modifier.fillMaxWidth().height(80.dp).padding(start = Espaco.m, end = Espaco.g)
                        else Modifier.fillMaxWidth().padding(start = Espaco.m, end = Espaco.g, top = Espaco.m)),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Espaco.m),
                    ) {
                        IconButton(onClick = { selecionados = emptySet() }) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Cancelar seleção") }
                        Text(
                            if (escolhidos.size == 1) "1 selecionado" else "${escolhidos.size} selecionados",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = { selecionados = item.arquivos.map { chave(it) }.toSet() }) {
                            Icon(Icons.Outlined.SelectAll, contentDescription = "Selecionar todos")
                        }
                    }
                    if (fechar != null) androidx.compose.foundation.layout.Spacer(Modifier.height(Espaco.m))
                }
            }
            if (visual) {
                val gradeEstado = rememberLazyGridState()
                val escopoGrade = rememberCoroutineScope()
                var marcando by remember { mutableStateOf(true) }
                fun indiceEm(pos: Offset): Int? = gradeEstado.layoutInfo.visibleItemsInfo.firstOrNull {
                    pos.x >= it.offset.x && pos.x < it.offset.x + it.size.width && pos.y >= it.offset.y && pos.y < it.offset.y + it.size.height
                }?.index
                // Faixa: do item onde o dedo começou até o atual; se o dedo volta, o que sobrou deixa de ser marcado.
                var ancora by remember { mutableStateOf(0) }
                var base by remember { mutableStateOf(setOf<String>()) }
                fun aplicarFaixa(i: Int) {
                    val chaves = (minOf(ancora, i)..maxOf(ancora, i)).mapNotNull { item.arquivos.getOrNull(it) }.map { chave(it) }
                    selecionados = if (marcando) base + chaves else base - chaves.toSet()
                }
                fun tocar(a: ArquivoMovido) {
                    if (selecionados.isNotEmpty()) alternar(a)
                    else if (ehApk(a.nome)) instalarApk(contexto, File(a.pasta, a.nome))
                    else if (ehAudio(a.nome)) com.organizadorpro.ui.ReprodutorInterno.tocar(a)
                    else abrirArquivo(contexto, a)
                }
                LazyVerticalGrid(
                    state = gradeEstado,
                    columns = GridCells.Adaptive(104.dp),
                    modifier = Modifier.weight(1f, fill = fechar == null)
                        .pointerInput(item.arquivos) {
                            detectTapGestures(onTap = { pos -> indiceEm(pos)?.let { i -> item.arquivos.getOrNull(i)?.let { tocar(it) } } })
                        }
                        .pointerInput(item.arquivos) {
                        // Segurar e arrastar marca (ou desmarca) as miniaturas por onde o dedo passa.
                        detectDragGesturesAfterLongPress(
                            onDragStart = { pos ->
                                indiceEm(pos)?.let { i ->
                                    item.arquivos.getOrNull(i)?.let { a -> marcando = chave(a) !in selecionados; ancora = i; base = selecionados; aplicarFaixa(i) }
                                }
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                indiceEm(change.position)?.let { i -> aplicarFaixa(i) }
                                if (change.position.y < 120f) escopoGrade.launch { gradeEstado.scrollBy(-40f) }
                                else if (change.position.y > size.height - 120f) escopoGrade.launch { gradeEstado.scrollBy(40f) }
                            },
                        )
                    },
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
                                ,
                        ) {
                            Miniatura(a)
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
                val listaEstado = rememberLazyListState()
                val escopoLista = rememberCoroutineScope()
                var marcandoLista by remember { mutableStateOf(true) }
                fun indiceLinha(pos: Offset): Int? = listaEstado.layoutInfo.visibleItemsInfo.firstOrNull {
                    pos.y >= it.offset && pos.y < it.offset + it.size
                }?.index
                var ancoraLista by remember { mutableStateOf(0) }
                var baseLista by remember { mutableStateOf(setOf<String>()) }
                fun aplicarFaixaLista(i: Int) {
                    val chaves = (minOf(ancoraLista, i)..maxOf(ancoraLista, i)).mapNotNull { item.arquivos.getOrNull(it) }.map { chave(it) }
                    selecionados = if (marcandoLista) baseLista + chaves else baseLista - chaves.toSet()
                }
                fun tocarLinha(a: ArquivoMovido) {
                    if (selecionados.isNotEmpty()) alternar(a)
                    else if (ehApk(a.nome)) instalarApk(contexto, File(a.pasta, a.nome))
                    else if (ehAudio(a.nome)) com.organizadorpro.ui.ReprodutorInterno.tocar(a)
                    else abrirArquivo(contexto, a)
                }
                LazyColumn(
                    state = listaEstado,
                    modifier = Modifier.weight(1f, fill = fechar == null)
                        .pointerInput(item.arquivos) {
                            detectTapGestures(onTap = { pos -> indiceLinha(pos)?.let { i -> item.arquivos.getOrNull(i)?.let { tocarLinha(it) } } })
                        }
                        .pointerInput(item.arquivos) {
                            // Segurar e arrastar marca (ou desmarca) as linhas por onde o dedo passa.
                            detectDragGesturesAfterLongPress(
                                onDragStart = { pos ->
                                    indiceLinha(pos)?.let { i ->
                                        item.arquivos.getOrNull(i)?.let { a -> marcandoLista = chave(a) !in selecionados; ancoraLista = i; baseLista = selecionados; aplicarFaixaLista(i) }
                                    }
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    indiceLinha(change.position)?.let { i -> aplicarFaixaLista(i) }
                                    if (change.position.y < 120f) escopoLista.launch { listaEstado.scrollBy(-40f) }
                                    else if (change.position.y > size.height - 120f) escopoLista.launch { listaEstado.scrollBy(40f) }
                                },
                            )
                        },
                    contentPadding = PaddingValues(horizontal = Espaco.m, vertical = Espaco.p),
                    // Espaço entre as linhas: marcadas lado a lado não ficam coladas.
                    verticalArrangement = Arrangement.spacedBy(Espaco.m),
                ) {
                    items(item.arquivos, key = { chave(it) }) { a ->
                        val marcado = chave(a) in selecionados
                        // Lista plana, como nos apps de arquivos: sem cartão nem sombra; só a linha marcada ganha um fundo suave.
                        Box(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                                .background(if (marcado) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) else Color.Transparent),
                        ) {
                            ListItem(
                                leadingContent = { IconeTipo(a) },
                                trailingContent = if (selecionados.isEmpty()) null else {
                                    { Checkbox(checked = marcado, onCheckedChange = null) }
                                },
                                headlineContent = { Text(a.nome, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                supportingContent = {
                                    // Tamanho e hora (se for de hoje) ou data, em cinza claro.
                                    val detalhe = remember(a) {
                                        val f = File(a.pasta, a.nome)
                                        tamanho(f.length()) + " · " + horaOuData(f.lastModified())
                                    }
                                    Text(detalhe, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f), maxLines = 1)
                                },
                                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            )
                        }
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
            com.organizadorpro.ui.MiniPlayer(capa = { x -> capaDoAudio(File(x.pasta, x.nome)) })
            if (fechar != null && selecionados.isNotEmpty()) BarraDeAcoes(
                unico = escolhidos.size == 1,
                aoCompartilhar = { compartilhar(contexto, escolhidos) },
                aoCopiar = { escolhendoDestino = "copiar" },
                aoMover = { escolhendoDestino = "mover" },
                aoAbrirCom = { abrirCom(contexto, escolhidos.first()) },
                aoInformar = { informando = escolhidos.first() },
                aoRenomear = { renomeando = escolhidos.first() },
                aoExcluir = { confirmar = true },
            )
        }
    }
    if (fechar != null) FolhaDeBaixo(fechar, corpo) else corpo(Modifier)
    informando?.let { a -> DialogoInformacoes(a) { informando = null } }
    escolhendoDestino?.let { modo ->
        SeletorPasta(
            titulo = if (modo == "copiar") "Copiar para" else "Mover para",
            fechar = { escolhendoDestino = null },
            criar = true,
        ) { destino ->
            if (modo == "copiar") copiar(escolhidos, destino) else mover(escolhidos, destino)
            selecionados = emptySet()
            escolhendoDestino = null
        }
    }
    renomeando?.let { a ->
        DialogoRenomear(a, item.arquivos.map { it.nome }.toSet() - a.nome, { renomeando = null }) { novo ->
            renomear(a, novo)
            selecionados = emptySet()
            renomeando = null
        }
    }
    if (confirmar) CaixaDialogo(
        titulo = "Excluir?",
        aoFechar = { confirmar = false },
        textoAcao = "Excluir",
        destrutivo = true,
        aoConfirmar = {
            excluir(escolhidos)
            selecionados = emptySet()
            confirmar = false
        },
    ) {
        TextoDaCaixa(if (escolhidos.size == 1) "Excluir este arquivo?" else "Excluir ${escolhidos.size} arquivos?")
    }
}

private val EXT_IMAGEM = setOf("jpg", "jpeg", "png", "gif", "webp", "bmp", "heic", "heif", "avif")
private val EXT_AUDIO = setOf("mp3", "m4a", "flac", "wav", "ogg", "opus", "aac", "wma")
private val EXT_VIDEO = setOf("mp4", "mkv", "avi", "mov", "webm", "3gp", "m4v", "ts")

private fun ehImagem(nome: String) = nome.substringAfterLast('.', "").lowercase() in EXT_IMAGEM
private fun ehVideo(nome: String) = nome.substringAfterLast('.', "").lowercase() in EXT_VIDEO
private fun ehAudio(nome: String) = nome.substringAfterLast('.', "").lowercase() in EXT_AUDIO
private val EXT_COMPACTADO = setOf("zip", "rar", "7z", "gz", "bz2", "tar", "xz", "tgz")

private val EXT_LEGENDA = setOf("srt", "sub", "sbv", "smi", "ssa", "ass", "vtt")
private val EXT_DOCUMENTO = setOf("pdf", "doc", "docx", "odt", "rtf", "txt", "xls", "xlsx", "ods", "csv", "ppt", "pptx", "pps", "ppsx", "epub")

/** Ícone na frente de cada nome da lista: o mesmo que a categoria do tipo usa nos cartões. */
private fun iconeDoTipo(nome: String): androidx.compose.ui.graphics.vector.ImageVector {
    val ext = nome.substringAfterLast('.', "").lowercase()
    return when {
        ext in EXT_COMPACTADO -> com.organizadorpro.ui.icone("compactado")
        ext in setOf("apk", "apks", "xapk") -> com.organizadorpro.ui.icone("aplicativo")
        ext in EXT_LEGENDA -> com.organizadorpro.ui.icone("legenda")
        ext in EXT_DOCUMENTO -> com.organizadorpro.ui.icone("documento")
        ehImagem(nome) -> com.organizadorpro.ui.icone("imagem")
        ehVideo(nome) -> com.organizadorpro.ui.icone("video")
        ehAudio(nome) -> com.organizadorpro.ui.icone("musica")
        else -> Icons.Outlined.InsertDriveFile
    }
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
    val forma = RoundedCornerShape(12.dp)
    if (ehApk(nome)) {
        val contexto = LocalContext.current
        val caminho = a.pasta + "/" + a.nome
        val info by produceState<InfoApk?>(null, caminho) { value = withContext(Dispatchers.IO) { lerApk(contexto, caminho) } }
        val ic = info?.icone
        if (ic != null) Image(ic, contentDescription = null, modifier = Modifier.size(44.dp).clip(forma))
        else CaixaDoIcone(forma) { Icon(Icons.Outlined.Android, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) }
    } else if (nome.substringAfterLast('.', "").lowercase() == "torrent") {
        CaixaDoIcone(forma) { com.organizadorpro.ui.IconeCategoria("torrent", MaterialTheme.colorScheme.onSurfaceVariant) }
    } else {
        CaixaDoIcone(forma) { Icon(iconeDoTipo(nome), contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

/** Caixinha quadrada do ícone, no mesmo estilo das miniaturas. */
@Composable
private fun CaixaDoIcone(forma: androidx.compose.ui.graphics.Shape, conteudo: @Composable () -> Unit) {
    Box(
        Modifier.size(44.dp).clip(forma).background(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center,
    ) { conteudo() }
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
    var texto by remember { mutableStateOf(a.nome) }
    val novo = texto.trim()
    val erro = when {
        novo.isEmpty() -> "Digite um nome"
        '/' in novo -> "Sem / no nome"
        novo in usados || (novo != a.nome && File(a.pasta, novo).exists()) -> "Nome já existe"
        else -> null
    }
    CaixaDialogo(
        titulo = "Renomear",
        aoFechar = fechar,
        textoAcao = "OK",
        // O OK fica sempre na cor de destaque (como na Xiaomi); sem mudança ou com erro, ele não renomeia.
        aoConfirmar = { if (erro == null) { if (novo != a.nome) ok(novo) else fechar() } },
    ) {
        com.organizadorpro.ui.TextoDaCaixa("Inserir novo nome")
        androidx.compose.foundation.layout.Spacer(Modifier.height(Espaco.g))
        // Campo nativo do Android: o texto acompanha o cursor, inclusive ao arrastar a alça.
        com.organizadorpro.ui.CampoNativo(
            texto = a.nome, aoMudar = { texto = it }, comErro = erro != null && novo != a.nome,
            selecaoFim = a.nome.substringBeforeLast('.', a.nome).length,
        )
        if (erro != null && novo != a.nome) Text(
            erro, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(start = Espaco.g, top = Espaco.p),
        )
    }
}

/** Nome, tamanho, data e pasta do arquivo, numa caixa só com Fechar. */
@Composable
private fun DialogoInformacoes(a: ArquivoMovido, fechar: () -> Unit) {
    val f = File(a.pasta, a.nome)
    val data = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.forLanguageTag("pt-BR")).format(java.util.Date(f.lastModified()))
    // Duração e resolução, só de vídeo, áudio e imagem.
    val midia = remember(a) {
        var duracao: String? = null
        var resolucao: String? = null
        runCatching {
            if (ehVideo(a.nome) || ehAudio(a.nome)) {
                val r = android.media.MediaMetadataRetriever()
                r.setDataSource(f.absolutePath)
                r.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()?.let { ms ->
                    val s = ms / 1000
                    duracao = if (s >= 3600) "%d:%02d:%02d".format(s / 3600, s % 3600 / 60, s % 60) else "%02d:%02d".format(s / 60, s % 60)
                }
                if (ehVideo(a.nome)) {
                    val l = r.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
                    val h = r.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
                    if (l != null && h != null) resolucao = "$l x $h"
                }
                r.release()
            } else if (ehImagem(a.nome)) {
                val o = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
                android.graphics.BitmapFactory.decodeFile(f.absolutePath, o)
                if (o.outWidth > 0) resolucao = "${o.outWidth} x ${o.outHeight}"
            }
        }
        duracao to resolucao
    }
    CaixaDialogo(
        titulo = "Propriedades",
        aoFechar = fechar,
        textoAcao = "OK",
        aoConfirmar = fechar,
        mostrarCancelar = false,
    ) {
        LinhaInfo("Nome", a.nome)
        LinhaInfo("Caminho", a.pasta.replace(Regex("^/storage/[^/]+/\\d+/?"), "").ifEmpty { "/" })
        LinhaInfo("Tamanho", tamanho(f.length()))
        LinhaInfo("Formato", f.extension.lowercase().ifEmpty { "-" })
        midia.first?.let { LinhaInfo("Duração", it) }
        midia.second?.let { LinhaInfo("Resolução", it) }
        LinhaInfo("Modificação", data)
    }
}

/** Rótulo à esquerda e valor à direita, em duas colunas alinhadas. */
@Composable
private fun LinhaInfo(rotulo: String, valor: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 1.dp), horizontalArrangement = Arrangement.spacedBy(Espaco.g)) {
        Text(rotulo, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.38f))
        Text(valor, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(0.62f))
    }
}

/** Ações embaixo, com ícone e nome, como na galeria do aparelho. Renomear e Informações ficam em Mais, só com um arquivo marcado. */
@Composable
private fun BarraDeAcoes(
    unico: Boolean,
    aoCompartilhar: () -> Unit,
    aoCopiar: () -> Unit,
    aoMover: () -> Unit,
    aoAbrirCom: () -> Unit,
    aoInformar: () -> Unit,
    aoRenomear: () -> Unit,
    aoExcluir: () -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().padding(vertical = Espaco.p)) {
        AcaoDaBarra(Icons.Outlined.Share, "Compart.", aoCompartilhar, Modifier.weight(1f))
        AcaoDaBarra(Icons.Outlined.ContentCopy, "Copiar", aoCopiar, Modifier.weight(1f))
        AcaoDaBarra(Icons.Outlined.DriveFileMove, "Mover", aoMover, Modifier.weight(1f))
        AcaoDaBarra(Icons.Outlined.Delete, "Excluir", aoExcluir, Modifier.weight(1f))
        if (unico) Box(Modifier.weight(1f)) {
            AcaoDaBarra(Icons.Outlined.MoreVert, "Mais", { menu = true }, Modifier.fillMaxWidth())
            androidx.compose.material3.DropdownMenu(
                expanded = menu, onDismissRequest = { menu = false },
                offset = androidx.compose.ui.unit.DpOffset((-58).dp, 0.dp),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                shadowElevation = 6.dp,
            ) {
                androidx.compose.material3.DropdownMenuItem(text = { Text("Abrir com") }, onClick = { menu = false; aoAbrirCom() })
                androidx.compose.material3.DropdownMenuItem(text = { Text("Renomear") }, onClick = { menu = false; aoRenomear() })
                androidx.compose.material3.DropdownMenuItem(text = { Text("Propriedades") }, onClick = { menu = false; aoInformar() })
            }
        }
    }
}

/** Abre o compartilhar do Android com os arquivos marcados. */
private fun compartilhar(contexto: android.content.Context, arquivos: List<ArquivoMovido>) {
    val uris = arquivos.map { FileProvider.getUriForFile(contexto, "${contexto.packageName}.arquivos", File(it.pasta, it.nome)) }
    val tipos = arquivos.map { MimeTypeMap.getSingleton().getMimeTypeFromExtension(File(it.nome).extension.lowercase()) ?: "*/*" }
    val tipo = if (tipos.distinct().size == 1) tipos.first() else if (tipos.map { it.substringBefore('/') }.distinct().size == 1) tipos.first().substringBefore('/') + "/*" else "*/*"
    val intent = if (uris.size == 1) {
        Intent(Intent.ACTION_SEND).putExtra(Intent.EXTRA_STREAM, uris.first())
    } else {
        Intent(Intent.ACTION_SEND_MULTIPLE).putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
    }.setType(tipo).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    runCatching { contexto.startActivity(Intent.createChooser(intent, null)) }
        .onFailure { Toast.makeText(contexto, "Não foi possível compartilhar", Toast.LENGTH_SHORT).show() }
}

@Composable
private fun AcaoDaBarra(icone: androidx.compose.ui.graphics.vector.ImageVector, rotulo: String, aoTocar: () -> Unit, modifier: Modifier) {
    Column(modifier.clickable(onClick = aoTocar).padding(vertical = Espaco.g), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icone, contentDescription = null)
        Text(rotulo, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = Espaco.p))
    }
}

/** "15:40" se for de hoje; senão "27/11/2026". */
private fun horaOuData(t: Long): String {
    val formato = if (android.text.format.DateUtils.isToday(t)) "HH:mm" else "dd/MM/yyyy"
    return java.text.SimpleDateFormat(formato, java.util.Locale.forLanguageTag("pt-BR")).format(java.util.Date(t))
}

/** "Abrir com": mostra a lista de apps para escolher, em vez de abrir direto no último usado. */
private fun abrirCom(contexto: android.content.Context, a: ArquivoMovido) {
    val f = File(a.pasta, a.nome)
    if (!f.isFile) {
        Toast.makeText(contexto, "Arquivo não encontrado", Toast.LENGTH_SHORT).show()
        return
    }
    val uri = FileProvider.getUriForFile(contexto, "${contexto.packageName}.arquivos", f)
    val mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(f.extension.lowercase()) ?: "*/*"
    val intent = Intent(Intent.ACTION_VIEW).setDataAndType(uri, mime).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    runCatching { contexto.startActivity(Intent.createChooser(intent, null)) }
        .onFailure { Toast.makeText(contexto, "Nenhum app abre este arquivo", Toast.LENGTH_SHORT).show() }
}

/** A barra de ações como barra de baixo da tela: mesma cor e mesma altura (80 dp) da barra de abas, para tomar o lugar dela sem pular. */
@Composable
private fun BarraInferiorDeAcoes(
    unico: Boolean,
    aoCompartilhar: () -> Unit,
    aoCopiar: () -> Unit,
    aoMover: () -> Unit,
    aoAbrirCom: () -> Unit,
    aoInformar: () -> Unit,
    aoRenomear: () -> Unit,
    aoExcluir: () -> Unit,
) {
    androidx.compose.material3.Surface(color = MaterialTheme.colorScheme.surfaceContainer, tonalElevation = 3.dp) {
        Column(Modifier.navigationBarsPadding()) {
            Box(Modifier.fillMaxWidth().heightIn(min = 80.dp), contentAlignment = Alignment.Center) {
                BarraDeAcoes(unico, aoCompartilhar, aoCopiar, aoMover, aoAbrirCom, aoInformar, aoRenomear, aoExcluir)
            }
        }
    }
}
