package com.organizadorpro.ui.telas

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
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaOrganizados(item: ItemResultado, fechar: () -> Unit) {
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
                Text(
                    "${item.quantidade} · ${tamanho(item.bytes)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = Espaco.xg, vertical = Espaco.p),
                )
            }
            LazyColumn(Modifier.weight(1f, fill = false)) {
                items(item.arquivos) { a ->
                    ListItem(
                        headlineContent = { Text(a.nome, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        supportingContent = {
                            Text(
                                caminhoCurto(a.pasta), maxLines = 1, overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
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
