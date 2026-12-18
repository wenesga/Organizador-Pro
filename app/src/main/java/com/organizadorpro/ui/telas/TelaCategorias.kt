package com.organizadorpro.ui.telas

import com.wenes.tema.relevoBotao
import com.wenes.tema.relevoCartao
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.organizadorpro.data.Categoria
import com.organizadorpro.data.Configuracao
import com.organizadorpro.data.NOME_OUTROS
import com.organizadorpro.ui.ICONES
import com.organizadorpro.ui.IconeCategoria
import com.organizadorpro.ui.OrganizadorViewModel
import com.organizadorpro.ui.icone
import com.organizadorpro.ui.tamanho
import com.organizadorpro.ui.theme.COR_OUTROS
import com.organizadorpro.ui.theme.Espaco
import com.organizadorpro.ui.theme.QTD_CORES
import com.organizadorpro.ui.theme.corCategoria

@Composable
fun TelaCategorias(c: Configuracao, espaco: Map<String, Long>, vm: OrganizadorViewModel, abrirConfig: () -> Unit = {}) {
    var editando by remember { mutableStateOf<Categoria?>(null) }
    var menu by remember { mutableStateOf(false) }

    // Celular: sempre duas colunas. Tela larga (tablet): quantas couberem, sem estreitar demais o cartão.
    val colunas = if (LocalConfiguration.current.screenWidthDp < 600) GridCells.Fixed(2) else GridCells.Adaptive(176.dp)

    Box(Modifier.fillMaxSize()) {
        LazyVerticalGrid(
            columns = colunas,
            contentPadding = PaddingValues(start = Espaco.gg, end = Espaco.gg, top = Espaco.gg, bottom = 96.dp),
            horizontalArrangement = Arrangement.spacedBy(Espaco.m),
            verticalArrangement = Arrangement.spacedBy(Espaco.m),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Categorias", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f).padding(vertical = Espaco.m))
                    androidx.compose.material3.IconButton(onClick = abrirConfig) {
                        Icon(androidx.compose.material.icons.Icons.Outlined.Settings, contentDescription = "Configurações")
                    }
                    Box {
                        IconButton(onClick = { menu = true }) { Icon(Icons.Outlined.MoreVert, contentDescription = "Mais opções") }
                        DropdownMenu(
                            expanded = menu, onDismissRequest = { menu = false },
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shadowElevation = 6.dp,
                        ) {
                            DropdownMenuItem(text = { Text("Restaurar") }, onClick = { menu = false; vm.restaurarCategorias() })
                        }
                    }
                }
            }
            item(span = { GridItemSpan(maxLineSpan) }) { BarraEspaco(c, espaco) }
            items(c.categorias, key = { it.id }) { k ->
                val (fundo, destaque) = corCategoria(k.cor)
                Card(
                    onClick = { editando = k },
                    colors = CardDefaults.cardColors(containerColor = fundo),
                    shape = MaterialTheme.shapes.large, elevation = androidx.compose.material3.CardDefaults.cardElevation(0.dp), modifier = Modifier.relevoCartao(MaterialTheme.shapes.large)) {
                    Column(Modifier.fillMaxWidth().padding(Espaco.gg)) {
                        IconeCategoria(k.icone, destaque, fundo = fundo)
                        Spacer(Modifier.height(Espaco.m))
                        Text(
                            k.nome, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            resumoExtensoes(k.extensoes),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = { editando = Categoria(vm.novoId(), "", emptyList(), "pasta", c.categorias.size % QTD_CORES) },
            modifier = Modifier.align(Alignment.BottomEnd).padding(Espaco.gg),
            containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ) { Icon(Icons.Outlined.Add, contentDescription = "Adicionar categoria") }
    }

    editando?.let { k ->
        val nova = c.categorias.none { it.id == k.id }
        EditarCategoria(
            inicial = k,
            nova = nova,
            nomesUsados = c.categorias.filter { it.id != k.id }.map { it.nome.lowercase() } + NOME_OUTROS.lowercase(),
            fechar = { editando = null },
            salvar = { vm.salvarCategoria(it); editando = null },
            remover = { vm.removerCategoria(k); editando = null },
        )
    }
}

private fun resumoExtensoes(ext: List<String>): String =
    if (ext.size <= 3) ext.joinToString() else ext.take(3).joinToString() + " +${ext.size - 3}"

@Composable
private fun BarraEspaco(c: Configuracao, espaco: Map<String, Long>) {
    val total = espaco.values.sum()
    Card(shape = MaterialTheme.shapes.large, elevation = androidx.compose.material3.CardDefaults.cardElevation(0.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh), modifier = Modifier.relevoCartao(MaterialTheme.shapes.large)) {
        Column(Modifier.fillMaxWidth().padding(Espaco.gg)) {
            Text("Espaço organizado", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(Espaco.m))
            Row(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)).background(MaterialTheme.colorScheme.surfaceContainerHighest)) {
                if (total > 0) espaco.filterValues { it > 0 }.forEach { (nome, b) ->
                    val cor = corCategoria(c.categorias.firstOrNull { it.nome == nome }?.cor ?: COR_OUTROS).second
                    Box(Modifier.weight(b.toFloat()).fillMaxSize().background(if (MaterialTheme.colorScheme.background.luminance() > 0.5f) cor.copy(alpha = 0.55f) else cor))
                }
            }
            Spacer(Modifier.height(Espaco.m))
            Text(tamanho(total), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun EditarCategoria(
    inicial: Categoria,
    nova: Boolean,
    nomesUsados: List<String>,
    fechar: () -> Unit,
    salvar: (Categoria) -> Unit,
    remover: () -> Unit,
) {
    var nome by rememberSaveable { mutableStateOf(inicial.nome) }
    var ext by rememberSaveable { mutableStateOf(inicial.extensoes.joinToString(", ")) }
    var ic by rememberSaveable { mutableStateOf(inicial.icone) }
    var cor by rememberSaveable { mutableStateOf(inicial.cor) }
    var tentou by rememberSaveable { mutableStateOf(false) }

    val nomeLimpo = nome.trim()
    val lista = ext.split(',', ' ', ';').map { it.trim().trimStart('.').lowercase() }.filter { it.isNotEmpty() }.distinct()
    val erroNome = when {
        nomeLimpo.isEmpty() -> "Informe o nome"
        nomeLimpo.lowercase() in nomesUsados -> "Já existe"
        nomeLimpo.any { it in "/\\:*?\"<>|" } -> "Caractere inválido"
        else -> null
    }
    val erroExt = if (lista.isEmpty()) "Informe ao menos uma" else null

    ModalBottomSheet(onDismissRequest = fechar, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.padding(horizontal = Espaco.xg).navigationBarsPadding()) {
            Text(if (nova) "Nova categoria" else "Alterar categoria", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(Espaco.gg))
            OutlinedTextField(
                value = nome, onValueChange = { nome = it }, label = { Text("Nome") }, singleLine = true,
                isError = tentou && erroNome != null,
                supportingText = if (tentou && erroNome != null) { { Text(erroNome) } } else null,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = ext, onValueChange = { ext = it }, label = { Text("Extensões") },
                placeholder = { Text("pdf, docx, txt") },
                isError = tentou && erroExt != null,
                supportingText = if (tentou && erroExt != null) { { Text(erroExt) } } else null,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(Espaco.m))
            Text("Ícone", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(Espaco.m))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Espaco.m), verticalArrangement = Arrangement.spacedBy(Espaco.m)) {
                val (fundo, destaque) = corCategoria(cor)
                ICONES.forEach { (chave, v) ->
                    val marcado = chave == ic
                    Box(
                        Modifier.size(48.dp).clip(CircleShape)
                            .background(if (marcado) fundo else MaterialTheme.colorScheme.surfaceContainerHigh)
                            .then(if (marcado) Modifier.border(2.dp, destaque, CircleShape) else Modifier)
                            .clickable { ic = chave },
                        contentAlignment = Alignment.Center,
                    ) { IconeCategoria(chave, if (marcado) destaque else MaterialTheme.colorScheme.onSurfaceVariant, fundo = if (marcado) fundo else MaterialTheme.colorScheme.surfaceContainerHigh) }
                }
            }
            Spacer(Modifier.height(Espaco.gg))
            Text("Cor", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(Espaco.m))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Espaco.m)) {
                repeat(QTD_CORES) { i ->
                    val (fundo, destaque) = corCategoria(i)
                    Box(
                        Modifier.size(48.dp).clip(CircleShape).background(fundo).border(2.dp, destaque, CircleShape).clickable { cor = i },
                        contentAlignment = Alignment.Center,
                    ) { if (i == cor) Icon(Icons.Filled.Check, contentDescription = "Cor escolhida", tint = destaque) }
                }
            }
            Spacer(Modifier.height(Espaco.xg))
            Row(horizontalArrangement = Arrangement.spacedBy(Espaco.m), modifier = Modifier.fillMaxWidth()) {
                if (!nova) OutlinedButton(onClick = remover, modifier = Modifier.height(48.dp)) { Text("Remover") }
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = {
                        tentou = true
                        if (erroNome == null && erroExt == null) salvar(inicial.copy(nome = nomeLimpo, extensoes = lista, icone = ic, cor = cor))
                    },
                    modifier = Modifier.height(48.dp).relevoBotao(androidx.compose.material3.ButtonDefaults.shape),
                    colors = com.wenes.tema.corBotao()) { Text("Salvar") }
            }
            Spacer(Modifier.height(Espaco.gg))
        }
    }
}
