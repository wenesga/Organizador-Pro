package com.organizadorpro.ui.telas

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import com.organizadorpro.data.ItemResultado
import com.organizadorpro.ui.caminhoCurto
import com.organizadorpro.ui.tamanho
import com.organizadorpro.ui.theme.Espaco

/** Lista do que foi movido na última organização, para achar onde um arquivo foi parar. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaOrganizados(item: ItemResultado, fechar: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = fechar,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        // Lista longa: altura fixa. Sem isso, a folha recalculava o tamanho a cada linha nova e tremia ao rolar.
        val altura = if (item.arquivos.size > 6) Modifier.fillMaxHeight(0.9f) else Modifier
        Column(Modifier.fillMaxWidth().then(altura).navigationBarsPadding()) {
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
