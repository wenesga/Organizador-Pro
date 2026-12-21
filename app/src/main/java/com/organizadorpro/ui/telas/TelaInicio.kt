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
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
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
    // Conta de novo sempre que o app volta para a frente (arquivo baixado com o app aberto).
    var voltas by remember { mutableStateOf(0) }
    androidx.lifecycle.compose.LifecycleResumeEffect(Unit) { voltas++; onPauseOrDispose { } }
    val alteracoes by vm.alteracoes.collectAsStateWithLifecycle()
    // Arquivos soltos nas origens: o que o Organizar vai mover.
    val soltos by androidx.compose.runtime.produceState(0, c, resultado, voltas) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            c.origens.sumOf { o ->
                val tipos = c.tiposDe(o)
                java.io.File(o).listFiles()?.count { it.isFile && !it.name.startsWith(".") && (tipos == null || c.idDoTipo(it.name) in tipos) } ?: 0
            }
        }
    }
    // O que já está organizado, por pasta de destino.
    val origens by androidx.compose.runtime.produceState(emptyList<OrigemOrganizada>(), c, resultado, alteracoes) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { origensOrganizadas(c) }
    }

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
            CartaoResumo(c, resultado, soltos, origens.sumOf { it.quantidade }, permissao, organizando, vm::organizar, podeDesfazer && !organizando, vm::desfazer)
        }
        item(span = { GridItemSpan(maxLineSpan) }) { ResumoPorTipo(origens, vm, verArquivos) }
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
        // Atividade recente: o que a última organização moveu; a próxima organização substitui.
        if (resultado != null) item(span = { GridItemSpan(maxLineSpan) }) {
            val contexto = LocalContext.current
            Column {
                Text("Atividade recente", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(start = Espaco.p, bottom = Espaco.m))
                CartaoPadrao(modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = Espaco.gg, vertical = Espaco.g), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(40.dp).clip(androidx.compose.foundation.shape.CircleShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Check, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                        Spacer(Modifier.width(Espaco.g))
                        Column(Modifier.weight(1f)) {
                            Text("Organização concluída", style = MaterialTheme.typography.bodyMedium)
                            Text(quando(contexto, resultado.quando) + " · " + plural(resultado.total), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    itens.forEach { i ->
                        com.organizadorpro.ui.Divisor()
                        val cat = c.categorias.firstOrNull { it.nome == i.categoria }
                        val (fundo, destaque) = corCategoria(cat?.cor ?: COR_OUTROS)
                        Row(
                            Modifier.fillMaxWidth().clickable(enabled = i.arquivos.isNotEmpty()) { aberta = i.categoria }.padding(horizontal = Espaco.gg, vertical = Espaco.g),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(Modifier.size(40.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp)).background(fundo), contentAlignment = Alignment.Center) {
                                if (cat == null) Icon(ICONE_OUTROS, contentDescription = null, tint = destaque) else IconeCategoria(cat.icone, destaque, fundo = fundo)
                            }
                            Spacer(Modifier.width(Espaco.g))
                            Column(Modifier.weight(1f)) {
                                Text(i.categoria, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    (if (i.quantidade == 1) "1 arquivo movido" else "${i.quantidade} arquivos movidos") + " · " + tamanho(i.bytes),
                                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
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
    soltos: Int,
    organizados: Int,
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
    val total = organizados + soltos
    val pct = if (total == 0) 100 else (organizados * 100 / total).let { if (soltos > 0) it.coerceAtMost(99) else it }
    val (titulo, texto) = when {
        soltos == 0 -> "Tudo em ordem!" to "Nenhum arquivo solto para organizar."
        pct >= 90 -> "Tudo quase pronto!" to "Faltam só ${plural(soltos)} para deixar tudo no lugar."
        else -> "Vamos organizar?" to "${plural(soltos)} soltos esperando para ir ao lugar."
    }
    val forma = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
    CartaoPadrao(cor = fundo) {
        Column(Modifier.fillMaxWidth().padding(Espaco.gg)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Anel(pct, letra)
                Spacer(Modifier.width(Espaco.gg))
                Column(Modifier.weight(1f)) {
                    Text(titulo, style = MaterialTheme.typography.titleMedium, color = letra)
                    Spacer(Modifier.height(Espaco.p))
                    Text(texto, style = MaterialTheme.typography.bodyMedium, color = letra)
                }
            }
            Spacer(Modifier.height(Espaco.gg))
            Button(
                onClick = organizar, enabled = permissao && !organizando,
                modifier = Modifier.fillMaxWidth().height(46.dp).relevoBotao(forma, permissao && !organizando), shape = forma,
                // Sobre o cartão na cor pura o botão inverte: fundo branco e letra na cor de destaque.
                colors = if (c.corCheia) androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = cs.onPrimary, contentColor = cs.primary) else com.wenes.tema.corBotao(),
            ) {
                if (organizando) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = androidx.compose.material3.LocalContentColor.current)
                else Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(Espaco.m))
                Text("Organizar agora", modifier = Modifier.weight(1f, fill = false))
                Spacer(Modifier.width(Espaco.m))
                Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, modifier = Modifier.size(20.dp))
            }
            if (podeDesfazer) TextButton(onClick = desfazer, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text("Desfazer", color = letra)
            }
            Spacer(Modifier.height(Espaco.g))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Schedule, contentDescription = null, tint = letra, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(Espaco.m))
                Text(
                    if (r == null) "Ainda não organizado" else quando(contexto, r.quando),
                    style = MaterialTheme.typography.labelMedium, color = letra, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.width(Espaco.m))
                Text(
                    if (c.origens.size == 1) "1 pasta monitorada" else "${c.origens.size} pastas monitoradas",
                    style = MaterialTheme.typography.labelMedium, color = letra,
                    modifier = Modifier.clip(androidx.compose.foundation.shape.RoundedCornerShape(50)).background(letra.copy(alpha = 0.18f)).padding(horizontal = Espaco.g, vertical = Espaco.p),
                )
            }
        }
    }
}

private fun plural(n: Int) = if (n == 1) "1 arquivo" else "$n arquivos"

/** As pastas que já têm arquivos organizados, as mesmas da aba Arquivos, em cartões que rolam de lado. */
@Composable
private fun ResumoPorTipo(origens: List<OrigemOrganizada>, vm: OrganizadorViewModel, verArquivos: () -> Unit) {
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

/** Anel de progresso com a porcentagem organizada no meio. */
@Composable
private fun Anel(pct: Int, letra: androidx.compose.ui.graphics.Color) {
    val progresso by animateFloatAsState(pct / 100f, tween(700), label = "anel")
    Box(Modifier.size(104.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(104.dp)) {
            val esp = 9.dp.toPx()
            val s = Size(size.width - esp, size.height - esp)
            val o = Offset(esp / 2, esp / 2)
            drawArc(letra.copy(alpha = 0.25f), 0f, 360f, false, o, s, style = Stroke(esp))
            drawArc(letra, -90f, 360f * progresso, false, o, s, style = Stroke(esp, cap = StrokeCap.Round))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$pct%", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Medium, color = letra)
            Text("organizado", style = MaterialTheme.typography.labelSmall, color = letra)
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
