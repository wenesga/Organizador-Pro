// Arquivos em linhas com nome, tamanho e data, com toque, segurar e arrastar para marcar.
package com.organizadorpro.ui.telas

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.geometry.Offset
import kotlin.math.abs
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Checkbox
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.organizadorpro.data.ItemResultado
import com.organizadorpro.ui.tamanho
import com.organizadorpro.ui.theme.Espaco
import kotlinx.coroutines.launch
import androidx.compose.runtime.MutableState

/** Lista de nomes. [selecao] guarda os caminhos marcados. */
@Composable
internal fun ArquivosEmLista(item: ItemResultado, selecao: MutableState<Set<String>>, preencher: Boolean, margemDaBarra: Dp) {
    val contexto = LocalContext.current
    var selecionados by selecao
    val listaEstado = rememberLazyListState()
    val escopoLista = rememberCoroutineScope()
    var marcandoLista by remember { mutableStateOf(true) }
    fun indiceLinha(pos: Offset): Int? = listaEstado.layoutInfo.visibleItemsInfo.firstOrNull {
        pos.y >= it.offset && pos.y < it.offset + it.size
    }?.index
    var ancoraLista by remember { mutableStateOf(0) }
    var baseLista by remember { mutableStateOf(setOf<String>()) }
    fun aplicarFaixaLista(i: Int) {
        val chaves = (minOf(ancoraLista, i)..maxOf(ancoraLista, i)).mapNotNull { item.arquivos.getOrNull(it) }.map { it.caminho }
        selecionados = if (marcandoLista) baseLista + chaves else baseLista - chaves.toSet()
    }
    fun tocarLinha(a: ArquivoMovido) {
        if (selecionados.isNotEmpty()) selecionados = if (a.caminho in selecionados) selecionados - a.caminho else selecionados + a.caminho
        else if (ehApk(a.nome)) instalarApk(contexto, File(a.pasta, a.nome))
        else if (ehAudio(a.nome)) com.organizadorpro.ui.ReprodutorInterno.tocar(a)
        else abrirArquivo(contexto, a)
    }
    LazyColumn(
        state = listaEstado,
        modifier = (if (preencher) Modifier.fillMaxSize() else Modifier.fillMaxWidth())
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
                            item.arquivos.getOrNull(i)?.let { a -> marcandoLista = a.caminho !in selecionados; ancoraLista = i; baseLista = selecionados; aplicarFaixaLista(i) }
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
        items(item.arquivos, key = { it.caminho }) { a ->
            val marcado = a.caminho in selecionados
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
