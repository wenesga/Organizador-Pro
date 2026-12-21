// Arquivos em grade de miniaturas, com toque, segurar e arrastar para marcar.
package com.organizadorpro.ui.telas

import com.wenes.tema.relevoCartao
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Check
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.border
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.geometry.Offset
import kotlin.math.abs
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
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.organizadorpro.data.ArquivoMovido
import java.io.File
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.organizadorpro.data.ItemResultado
import com.organizadorpro.ui.theme.Espaco
import kotlinx.coroutines.launch
import androidx.compose.runtime.MutableState

/** Grade de miniaturas. [selecao] guarda os caminhos marcados. */
@Composable
internal fun ArquivosEmGrade(item: ItemResultado, selecao: MutableState<Set<String>>, preencher: Boolean, margemDaBarra: Dp) {
    val contexto = LocalContext.current
    var selecionados by selecao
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
        val chaves = (minOf(ancora, i)..maxOf(ancora, i)).mapNotNull { item.arquivos.getOrNull(it) }.map { it.caminho }
        selecionados = if (marcando) base + chaves else base - chaves.toSet()
    }
    fun tocar(a: ArquivoMovido) {
        if (selecionados.isNotEmpty()) selecionados = if (a.caminho in selecionados) selecionados - a.caminho else selecionados + a.caminho
        else if (ehApk(a.nome)) instalarApk(contexto, File(a.pasta, a.nome))
        else if (ehAudio(a.nome)) com.organizadorpro.ui.ReprodutorInterno.tocar(a)
        else abrirArquivo(contexto, a)
    }
    LazyVerticalGrid(
        state = gradeEstado,
        columns = GridCells.Adaptive(104.dp),
        modifier = (if (preencher) Modifier.fillMaxSize() else Modifier.fillMaxWidth())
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
                        item.arquivos.getOrNull(i)?.let { a -> marcando = a.caminho !in selecionados; ancora = i; base = selecionados; aplicarFaixa(i) }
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
        items(item.arquivos, key = { it.caminho }) { a ->
            val marcado = a.caminho in selecionados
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
}
