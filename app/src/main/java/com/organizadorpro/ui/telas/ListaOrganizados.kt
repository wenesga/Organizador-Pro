package com.organizadorpro.ui.telas

import com.wenes.tema.relevoCartao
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
import kotlin.math.abs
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
        // Na folha, marcar não muda a altura de nada: a altura de antes fica travada, para nada correr por baixo do dedo.
        var alturaSemSelecao by remember { mutableStateOf(0) }
        val travada = fechar != null && selecionados.isNotEmpty() && alturaSemSelecao > 0
        val densidade = LocalDensity.current
        Column(
            Modifier.fillMaxWidth()
                .then(if (travada) Modifier.height(with(densidade) { alturaSemSelecao.toDp() }) else altura)
                .onSizeChanged { if (selecionados.isEmpty()) alturaSemSelecao = it.height }
                .then(if (fechar != null) Modifier.navigationBarsPadding() else Modifier),
        ) {
            Column(
                Modifier.fillMaxWidth().then(arrastar),
            ) {
                if (fechar != null) {
                    Box(Modifier.fillMaxWidth().padding(top = Espaco.g, bottom = Espaco.m), contentAlignment = Alignment.Center) {
                        Box(
                            Modifier.width(32.dp).height(4.dp)
                                .background(MaterialTheme.colorScheme.onSurfaceVariant, RoundedCornerShape(2.dp)),
                        )
                    }
                }
                // Na folha, título e barra de seleção ocupam o mesmo quadro de altura fixa: trocar um pelo outro não empurra a grade.
                Box(
                    if (fechar != null) Modifier.fillMaxWidth().height(64.dp) else Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterStart,
                ) {
                if (escolhidos.isEmpty()) {
                    if (fechar == null) cabecalhoDaAba?.invoke()
                    // Na aba, a contagem e o tamanho ficam no cabeçalho (ao lado do nome da origem); só a folha mostra aqui.
                    if (fechar != null) Column {
                        Text(
                            item.categoria,
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(horizontal = Espaco.xg),
                        )
                        Text(
                            "${item.quantidade} · ${tamanho(item.bytes)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = Espaco.xg, vertical = Espaco.p),
                        )
                    }
                } else {
                    // Barra do topo, no lugar do título: voltar (desmarca), contador e selecionar tudo.
                    Row(
                        (if (fechar == null) Modifier.fillMaxWidth().height(80.dp).padding(start = Espaco.m, end = Espaco.g)
                        else Modifier.fillMaxWidth().padding(start = Espaco.m, end = Espaco.g)),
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
                }
                }
            }
            // Grade ou lista, com a barra de ações da folha entrando por cima da parte de baixo (sem empurrar nada).
            // Na folha, o espaço da barra fica sempre reservado no fim da lista: com poucos arquivos, ela não cobre nenhum.
            val margemDaBarra = if (fechar != null) 84.dp else 0.dp
            Box(Modifier.weight(1f, fill = fechar == null || travada)) {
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
                    modifier = (if (fechar == null || travada) Modifier.fillMaxSize() else Modifier.fillMaxWidth())
                        .pointerInput(item.arquivos) {
                            detectTapGestures(onTap = { pos -> indiceEm(pos)?.let { i -> item.arquivos.getOrNull(i)?.let { tocar(it) } } })
                        }
                        .pointerInput(item.arquivos) {
                        // Segurar e arrastar marca (ou desmarca) as miniaturas por onde o dedo passa.
                        var inicioY = 0f
                        detectDragGesturesAfterLongPress(
                            onDragStart = { pos ->
                                inicioY = pos.y
                                indiceEm(pos)?.let { i ->
                                    item.arquivos.getOrNull(i)?.let { a -> marcando = chave(a) !in selecionados; ancora = i; base = selecionados; aplicarFaixa(i) }
                                }
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                indiceEm(change.position)?.let { i -> aplicarFaixa(i) }
                                // Só rola sozinha depois que o dedo andou de verdade: um tremor perto da borda não marca a grade toda.
                                if (abs(change.position.y - inicioY) > 48.dp.toPx()) {
                                    if (change.position.y < 120f) escopoGrade.launch { gradeEstado.scrollBy(-40f) }
                                    else if (change.position.y > size.height - 120f) escopoGrade.launch { gradeEstado.scrollBy(40f) }
                                }
                            },
                        )
                    },
                    contentPadding = PaddingValues(start = Espaco.g, top = Espaco.g, end = Espaco.g, bottom = Espaco.g + margemDaBarra),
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
                                .relevoCartao(forma)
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
                    modifier = (if (fechar == null || travada) Modifier.fillMaxSize() else Modifier.fillMaxWidth())
                        .pointerInput(item.arquivos) {
                            detectTapGestures(onTap = { pos -> indiceLinha(pos)?.let { i -> item.arquivos.getOrNull(i)?.let { tocarLinha(it) } } })
                        }
                        .pointerInput(item.arquivos) {
                            // Segurar e arrastar marca (ou desmarca) as linhas por onde o dedo passa.
                            var inicioY = 0f
                            detectDragGesturesAfterLongPress(
                                onDragStart = { pos ->
                                    inicioY = pos.y
                                    indiceLinha(pos)?.let { i ->
                                        item.arquivos.getOrNull(i)?.let { a -> marcandoLista = chave(a) !in selecionados; ancoraLista = i; baseLista = selecionados; aplicarFaixaLista(i) }
                                    }
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    indiceLinha(change.position)?.let { i -> aplicarFaixaLista(i) }
                                    if (abs(change.position.y - inicioY) > 48.dp.toPx()) {
                                        if (change.position.y < 120f) escopoLista.launch { listaEstado.scrollBy(-40f) }
                                        else if (change.position.y > size.height - 120f) escopoLista.launch { listaEstado.scrollBy(40f) }
                                    }
                                },
                            )
                        },
                    contentPadding = PaddingValues(start = Espaco.m, top = Espaco.p, end = Espaco.m, bottom = Espaco.p + margemDaBarra),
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
            // A barra sobe deslizando por cima da lista; a lista ganhou margem embaixo para o último item não ficar escondido.
            if (fechar != null) androidx.compose.animation.AnimatedVisibility(
                visible = selecionados.isNotEmpty(),
                modifier = Modifier.align(Alignment.BottomCenter),
                enter = androidx.compose.animation.slideInVertically(tween(320, easing = FastOutSlowInEasing)) { it },
                exit = androidx.compose.animation.slideOutVertically(tween(220, easing = FastOutSlowInEasing)) { it },
            ) {
                Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 8.dp) {
                    BarraDeAcoes(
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
            }
            com.organizadorpro.ui.MiniPlayer(capa = { x -> capaDoAudio(File(x.pasta, x.nome)) })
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
