package com.organizadorpro.ui.telas

import com.wenes.tema.relevoBotao
import com.wenes.tema.relevoCartao
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.text.format.DateUtils
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.organizadorpro.data.Configuracao
import com.organizadorpro.data.idDoTipo
import com.organizadorpro.data.Resultado
import com.organizadorpro.ui.CaixaDialogo
import com.organizadorpro.ui.ICONE_OUTROS
import com.organizadorpro.ui.IconeCategoria
import com.organizadorpro.ui.OrganizadorViewModel
import com.organizadorpro.ui.caminhoCurto
import com.organizadorpro.ui.icone
import com.organizadorpro.ui.tamanho
import com.organizadorpro.ui.theme.COR_OUTROS
import com.organizadorpro.ui.theme.Espaco
import com.organizadorpro.ui.theme.corCategoria

@Composable
fun TelaInicio(
    c: Configuracao,
    resultado: Resultado?,
    permissao: Boolean,
    organizando: Boolean,
    vm: OrganizadorViewModel,
    abrirConfig: () -> Unit,
) {
    var escolherHora by rememberSaveable { mutableStateOf(false) }
    var aberta by rememberSaveable { mutableStateOf<String?>(null) }
    val itens = resultado?.itens.orEmpty().sortedByDescending { it.quantidade }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(150.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(Espaco.gg),
        horizontalArrangement = Arrangement.spacedBy(Espaco.m),
        verticalArrangement = Arrangement.spacedBy(Espaco.m),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Organizador", style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.weight(1f).padding(vertical = Espaco.m))
                androidx.compose.material3.IconButton(onClick = abrirConfig) {
                    Icon(androidx.compose.material.icons.Icons.Outlined.Settings, contentDescription = "Configurações")
                }
            }
        }
        if (!permissao) item(span = { GridItemSpan(maxLineSpan) }) { CartaoPermissao() }
        item(span = { GridItemSpan(maxLineSpan) }) {
            val podeDesfazer by vm.podeDesfazer.collectAsStateWithLifecycle()
            CartaoResumo(c, resultado, permissao, organizando, vm::organizar, podeDesfazer && !organizando, vm::desfazer)
        }
        items(itens, key = { it.categoria }) { i ->
            val cat = c.categorias.firstOrNull { it.nome == i.categoria }
            val (fundo, destaque) = corCategoria(cat?.cor ?: COR_OUTROS)
            Card(
                onClick = { if (i.arquivos.isNotEmpty()) aberta = i.categoria },
                colors = CardDefaults.cardColors(containerColor = fundo),
                shape = MaterialTheme.shapes.large, elevation = androidx.compose.material3.CardDefaults.cardElevation(0.dp), modifier = Modifier.relevoCartao(MaterialTheme.shapes.large)) {
                Column(Modifier.padding(Espaco.gg)) {
                    if (cat == null) Icon(ICONE_OUTROS, contentDescription = null, tint = destaque) else IconeCategoria(cat.icone, destaque, fundo = fundo)
                    Spacer(Modifier.height(Espaco.m))
                    Text("${i.quantidade}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Medium)
                    Text(
                        i.categoria,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        tamanho(i.bytes),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Card(shape = MaterialTheme.shapes.large, elevation = androidx.compose.material3.CardDefaults.cardElevation(0.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh), modifier = Modifier.relevoCartao(MaterialTheme.shapes.large)) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = Espaco.gg, vertical = Espaco.g),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(Espaco.g))
                    Column(Modifier.weight(1f)) {
                        Text("Automático", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Todo dia às %02d:%02d".format(c.hora, c.minuto),
                            style = MaterialTheme.typography.bodyMedium,
                            color = com.wenes.tema.textoDestaque(),
                            modifier = Modifier.clickable { escolherHora = true }.padding(top = 2.dp),
                        )
                    }
                    Switch(checked = c.automatico, onCheckedChange = vm::definirAutomatico, colors = com.wenes.tema.corInterruptor())
                }
            }
        }
        // Arquivos soltos em cada origem: mostra o que o Organizar vai mover.
        item(span = { GridItemSpan(maxLineSpan) }) {
            // Conta de novo sempre que o app volta para a frente (arquivo baixado com o app aberto).
            var voltas by remember { mutableStateOf(0) }
            androidx.lifecycle.compose.LifecycleResumeEffect(Unit) { voltas++; onPauseOrDispose { } }
            val soltos by androidx.compose.runtime.produceState(emptyList<Pair<String, Int>>(), c, resultado, voltas) {
                value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    c.origens.map { o ->
                        val tipos = c.tiposDe(o)
                        caminhoCurto(o) to (java.io.File(o).listFiles()?.count { it.isFile && !it.name.startsWith(".") && (tipos == null || c.idDoTipo(it.name) in tipos) } ?: 0)
                    }
                }
            }
            val pendentes = soltos.filter { it.second > 0 }
            if (soltos.isNotEmpty()) Column {
                Text("Para organizar", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(start = Espaco.p, bottom = Espaco.m))
                Card(modifier = Modifier.fillMaxWidth().relevoCartao(MaterialTheme.shapes.large), shape = MaterialTheme.shapes.large, elevation = androidx.compose.material3.CardDefaults.cardElevation(0.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                    if (pendentes.isEmpty()) Row(Modifier.fillMaxWidth().padding(horizontal = Espaco.gg, vertical = Espaco.g), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Check, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(Espaco.g))
                        Text("Tudo organizado", style = MaterialTheme.typography.bodyLarge)
                    }
                    pendentes.forEachIndexed { i, (nome, qtd) ->
                        if (i > 0) com.organizadorpro.ui.Divisor()
                        Row(Modifier.fillMaxWidth().padding(horizontal = Espaco.gg, vertical = Espaco.g), verticalAlignment = Alignment.CenterVertically) {
                            Text(nome, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                if (qtd == 1) "1 arquivo" else "$qtd arquivos",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (qtd > 0) com.wenes.tema.textoDestaque() else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }

    itens.firstOrNull { it.categoria == aberta }?.let { ListaOrganizados(it, excluir = { a -> vm.excluirArquivos(it.categoria, a) }, renomear = { a, n -> vm.renomearArquivo(it.categoria, a, n) }, copiar = vm::copiarArquivos, mover = { a, d -> vm.moverArquivos(it.categoria, a, d) }, fechar = { aberta = null }) }

    if (escolherHora) DialogoHora(c.hora, c.minuto, { escolherHora = false }) { h, m ->
        vm.definirHorario(h, m)
        escolherHora = false
    }
}

@Composable
private fun CartaoResumo(
    c: Configuracao,
    r: Resultado?,
    permissao: Boolean,
    organizando: Boolean,
    organizar: () -> Unit,
    podeDesfazer: Boolean,
    desfazer: () -> Unit,
) {
    val contexto = LocalContext.current
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        shape = MaterialTheme.shapes.large, elevation = androidx.compose.material3.CardDefaults.cardElevation(0.dp), modifier = Modifier.relevoCartao(MaterialTheme.shapes.large)) {
        Column(
            Modifier.fillMaxWidth().padding(Espaco.xg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Anel(c, r)
            Spacer(Modifier.height(Espaco.g))
            Text(
                text = when {
                    r == null -> "Ainda não organizado"
                    else -> quando(contexto, r.quando) + " · " + c.origens.joinToString { caminhoCurto(it) }
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            Spacer(Modifier.height(Espaco.gg))
            Button(onClick = organizar, enabled = permissao && !organizando, modifier = Modifier.height(48.dp).relevoBotao(androidx.compose.foundation.shape.RoundedCornerShape(8.dp), permissao && !organizando), shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp), colors = com.wenes.tema.corBotao()) {
                if (organizando) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                } else {
                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(Espaco.m))
                Text("Organizar")
            }
            if (podeDesfazer) TextButton(onClick = desfazer) {
                Text("Desfazer", color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

/** "Agora", "Hoje, 05:33", "Ontem, 06:00" ou "9 de nov., 06:00". */
private fun quando(contexto: android.content.Context, t: Long): String {
    val agora = System.currentTimeMillis()
    if (agora - t < 60_000) return "Agora"
    val hora = DateUtils.formatDateTime(contexto, t, DateUtils.FORMAT_SHOW_TIME)
    return when {
        DateUtils.isToday(t) -> "Hoje, $hora"
        DateUtils.isToday(t + DateUtils.DAY_IN_MILLIS) -> "Ontem, $hora"
        else -> DateUtils.formatDateTime(contexto, t, DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_ABBREV_MONTH) + ", $hora"
    }
}

/** Anel com a parte de cada categoria no último resultado e o total no meio. */
@Composable
private fun Anel(c: Configuracao, r: Resultado?) {
    // Mesma ordem dos cartões: do maior para o menor, a partir do topo, no sentido horário.
    val itens = r?.itens.orEmpty().sortedByDescending { it.quantidade }
    val total = r?.total ?: 0
    val progresso by animateFloatAsState(if (r == null) 0f else 1f, tween(700), label = "anel")
    val partes = itens.map { i ->
        val cor = corCategoria(c.categorias.firstOrNull { it.nome == i.categoria }?.cor ?: COR_OUTROS).second
        cor to i.quantidade.toFloat() / total.coerceAtLeast(1)
    }
    val trilho = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    Box(Modifier.size(132.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(132.dp)) {
            val esp = 14.dp.toPx()
            val s = Size(size.width - esp, size.height - esp)
            val o = Offset(esp / 2, esp / 2)
            drawArc(trilho, 0f, 360f, false, o, s, style = Stroke(esp))
            var inicio = -90f
            partes.forEach { (cor, fr) ->
                val varre = 360f * fr * progresso
                drawArc(cor, inicio, (varre - 3f).coerceAtLeast(0.5f), false, o, s, style = Stroke(esp, cap = StrokeCap.Butt))
                inicio += varre
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$total", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface)
            Text(if (total == 1) "arquivo" else "arquivos", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
fun CartaoPermissao() {
    val contexto = LocalContext.current
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        shape = MaterialTheme.shapes.large, elevation = androidx.compose.material3.CardDefaults.cardElevation(0.dp), modifier = Modifier.relevoCartao(MaterialTheme.shapes.large)) {
        Row(Modifier.padding(Espaco.gg), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
            Spacer(Modifier.width(Espaco.g))
            Text(
                "Acesso aos arquivos desligado",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = {
                contexto.startActivity(
                    Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Uri.parse("package:${contexto.packageName}")),
                )
            }) { Text("Permitir") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DialogoHora(hora: Int, minuto: Int, fechar: () -> Unit, ok: (Int, Int) -> Unit) {
    val estado = rememberTimePickerState(hora, minuto, is24Hour = true)
    CaixaDialogo(
        titulo = "Horário",
        aoFechar = fechar,
        textoAcao = "OK",
        aoConfirmar = { ok(estado.hour, estado.minute) },
    ) { TimePicker(estado) }
}
