package com.organizadorpro.ui.telas

// Ações sobre os arquivos marcados: barras de ações, renomear, propriedades, compartilhar e abrir com.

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

/** Pede o nome novo; o cursor já começa no fim do nome, e o campo rola junto com ele em nomes longos. */
@Composable
internal fun DialogoRenomear(a: ArquivoMovido, usados: Set<String>, fechar: () -> Unit, ok: (String) -> Unit) {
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
internal fun DialogoInformacoes(a: ArquivoMovido, fechar: () -> Unit) {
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
internal fun LinhaInfo(rotulo: String, valor: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 1.dp), horizontalArrangement = Arrangement.spacedBy(Espaco.g)) {
        Text(rotulo, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.38f))
        Text(valor, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(0.62f))
    }
}

/** Ações embaixo, com ícone e nome, como na galeria do aparelho. Renomear e Informações ficam em Mais, só com um arquivo marcado. */
@Composable
internal fun BarraDeAcoes(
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
internal fun compartilhar(contexto: android.content.Context, arquivos: List<ArquivoMovido>) {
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
internal fun AcaoDaBarra(icone: androidx.compose.ui.graphics.vector.ImageVector, rotulo: String, aoTocar: () -> Unit, modifier: Modifier) {
    Column(modifier.clickable(onClick = aoTocar).padding(vertical = Espaco.g), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icone, contentDescription = null)
        Text(rotulo, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = Espaco.p))
    }
}

/** "15:40" se for de hoje; senão "27/11/2026". */
internal fun horaOuData(t: Long): String {
    val formato = if (android.text.format.DateUtils.isToday(t)) "HH:mm" else "dd/MM/yyyy"
    return java.text.SimpleDateFormat(formato, java.util.Locale.forLanguageTag("pt-BR")).format(java.util.Date(t))
}

/** "Abrir com": mostra a lista de apps para escolher, em vez de abrir direto no último usado. */
internal fun abrirCom(contexto: android.content.Context, a: ArquivoMovido) {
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
internal fun BarraInferiorDeAcoes(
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
