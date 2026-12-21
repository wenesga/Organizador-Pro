package com.organizadorpro.ui.telas

import com.wenes.tema.CartaoPadrao
import com.wenes.tema.relevoBotao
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
import com.organizadorpro.data.origensOrganizadas
import com.organizadorpro.data.OrigemOrganizada
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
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
    verArquivos: () -> Unit,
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
        item(span = { GridItemSpan(maxLineSpan) }) { ResumoPorTipo(c, resultado, vm, verArquivos) }
        item(span = { GridItemSpan(maxLineSpan) }) {
            CartaoPadrao {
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
                CartaoPadrao(modifier = Modifier.fillMaxWidth()) {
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
        if (itens.isNotEmpty()) item(span = { GridItemSpan(maxLineSpan) }) {
            Text("Última organização", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(start = Espaco.p))
        }
        items(itens, key = { it.categoria }) { i ->
            val cat = c.categorias.firstOrNull { it.nome == i.categoria }
            val (fundo, destaque) = corCategoria(cat?.cor ?: COR_OUTROS)
            CartaoPadrao(cor = fundo, aoTocar = { if (i.arquivos.isNotEmpty()) aberta = i.categoria }) {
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
    // Clássico: cor de destaque pura e letra branca. Material You: tom suave e a letra dele (igual ao Gestor de Finanças).
    val cs = MaterialTheme.colorScheme
    val fundo = if (c.corCheia) cs.primary else cs.primaryContainer
    val letra = if (c.corCheia) cs.onPrimary else cs.onPrimaryContainer
    CartaoPadrao(cor = fundo) {
        Column(Modifier.fillMaxWidth().padding(Espaco.gg)) {
            // Em cima: o anel de um lado e, do outro, o botão Organizar (com Desfazer embaixo).
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Anel(c, r, letra)
                Spacer(Modifier.width(Espaco.gg))
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Button(onClick = organizar, enabled = permissao && !organizando, modifier = Modifier.fillMaxWidth().height(48.dp).relevoBotao(androidx.compose.foundation.shape.RoundedCornerShape(8.dp), permissao && !organizando), shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
                        // Sobre o cartão na cor pura o botão inverte: fundo branco e letra na cor de destaque.
                        colors = if (c.corCheia) androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = cs.onPrimary, contentColor = cs.primary) else com.wenes.tema.corBotao()) {
                        if (organizando) {
                            CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = androidx.compose.material3.LocalContentColor.current)
                        } else {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(Espaco.m))
                        Text("Organizar")
                    }
                    if (podeDesfazer) TextButton(onClick = desfazer) {
                        Text("Desfazer", color = letra)
                    }
                }
            }
            Spacer(Modifier.height(Espaco.g))
            // Embaixo: o texto ocupa a largura toda e cresce em linhas conforme o número de pastas.
            Text(
                text = when {
                    r == null -> "Ainda não organizado"
                    else -> quando(contexto, r.quando) + " · " + c.origens.joinToString { caminhoCurto(it) }
                },
                style = MaterialTheme.typography.bodyMedium,
                color = letra,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** As pastas que já têm arquivos organizados, as mesmas da aba Arquivos, em cartões que rolam de lado. */
@Composable
private fun ResumoPorTipo(c: Configuracao, resultado: Resultado?, vm: OrganizadorViewModel, verArquivos: () -> Unit) {
    val alteracoes by vm.alteracoes.collectAsStateWithLifecycle()
    val origens by androidx.compose.runtime.produceState(emptyList<OrigemOrganizada>(), c, resultado, alteracoes) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { origensOrganizadas(c) }
    }
    if (origens.isEmpty()) return
    Column {
        Row(Modifier.fillMaxWidth().padding(horizontal = Espaco.p), verticalAlignment = Alignment.CenterVertically) {
            Text("Organizados", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
            Text("Ver tudo", style = MaterialTheme.typography.labelLarge, color = com.wenes.tema.textoDestaque(),
                modifier = Modifier.clickable(onClick = verArquivos).padding(vertical = Espaco.p))
        }
        Spacer(Modifier.height(Espaco.m))
        androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(Espaco.m)) {
            items(items = origens, key = { it.caminho }) { o ->
                val (fundo, destaque) = corCategoria(origens.indexOf(o))
                CartaoPadrao(modifier = Modifier.width(132.dp), aoTocar = { vm.abrirOrigem.value = o.caminho; verArquivos() }) {
                    Column(Modifier.fillMaxWidth().padding(vertical = Espaco.g, horizontal = Espaco.m), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(40.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp)).background(fundo), contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Folder, contentDescription = null, tint = destaque)
                        }
                        Spacer(Modifier.height(Espaco.m))
                        Text("${o.quantidade}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                        Text(o.tituloCurto, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(tamanho(o.pastas.sumOf { it.bytes }), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        // Os tipos que há dentro da pasta, em ícones pequenos.
                        Spacer(Modifier.height(Espaco.m))
                        Row(horizontalArrangement = Arrangement.spacedBy(Espaco.p)) {
                            o.pastas.take(4).forEach { t ->
                                val (_, cor) = corCategoria(t.cor)
                                if (t.icone == null) Icon(ICONE_OUTROS, contentDescription = null, tint = cor, modifier = Modifier.size(16.dp))
                                else IconeCategoria(t.icone, cor, Modifier.size(16.dp))
                            }
                        }
                    }
                }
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
private fun Anel(c: Configuracao, r: Resultado?, letra: androidx.compose.ui.graphics.Color) {
    // Mesma ordem dos cartões: do maior para o menor, a partir do topo, no sentido horário.
    val itens = r?.itens.orEmpty().sortedByDescending { it.quantidade }
    val total = r?.total ?: 0
    val progresso by animateFloatAsState(if (r == null) 0f else 1f, tween(700), label = "anel")
    val partes = itens.map { i ->
        val cor = corCategoria(c.categorias.firstOrNull { it.nome == i.categoria }?.cor ?: COR_OUTROS).second
        cor to i.quantidade.toFloat() / total.coerceAtLeast(1)
    }
    val trilho = letra.copy(alpha = 0.22f)
    Box(Modifier.size(88.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(88.dp)) {
            val esp = 10.dp.toPx()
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
            Text("$total", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Medium,
                color = letra)
            Text(if (total == 1) "arquivo" else "arquivos", style = MaterialTheme.typography.labelSmall,
                color = letra)
        }
    }
}

@Composable
fun CartaoPermissao() {
    val contexto = LocalContext.current
    CartaoPadrao(cor = MaterialTheme.colorScheme.errorContainer) {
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
