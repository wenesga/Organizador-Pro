// Cartão principal do Início: anel de progresso, Organizar agora, Desfazer e rodapé.
package com.organizadorpro.ui.telas

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.organizadorpro.data.Configuracao
import com.organizadorpro.data.EstadoDoDisco
import com.organizadorpro.data.PastaOrganizada
import com.organizadorpro.ui.theme.corCategoria
import androidx.compose.foundation.shape.CircleShape
import com.organizadorpro.ui.theme.Espaco
import com.wenes.tema.CartaoPadrao
import com.wenes.tema.corCartaoEscuroDestaque
import com.wenes.tema.relevoBotao
import com.wenes.tema.textoDestaque

@Composable
internal fun CartaoResumo(
    c: Configuracao,
    disco: EstadoDoDisco?,
    conferencia: Long?,
    permissao: Boolean,
    organizando: Boolean,
    organizar: () -> Unit,
    /** Nulo quando não há organização para desfazer. */
    desfazer: (() -> Unit)?,
) {
    val contexto = LocalContext.current
    // Clássico: no claro, cor de destaque pura e letra branca; no escuro, a versão escura do destaque.
    // Material You: tom suave e a letra dele.
    val cs = MaterialTheme.colorScheme
    val escuro = cs.background.luminance() < 0.5f
    val pura = c.corCheia && !escuro
    val tingido = c.corCheia && escuro
    val fundo = when {
        pura -> cs.primary
        tingido -> corCartaoEscuroDestaque()
        else -> cs.primaryContainer
    }
    val letra = when {
        pura -> cs.onPrimary
        tingido -> cs.onSurface
        else -> cs.onPrimaryContainer
    }
    val apoio = if (tingido) cs.onSurfaceVariant else letra
    val realce = if (tingido) textoDestaque() else letra
    val soltos = disco?.soltos ?: 0
    val total = (disco?.organizados ?: 0) + soltos
    // Sem permissão ou antes da primeira leitura não dá para saber: o anel fica vazio.
    val pct = when {
        !permissao || disco == null -> null
        total == 0 -> 100
        else -> ((total - soltos) * 100L / total).toInt()
    }
    val (titulo, texto) = when {
        !permissao -> "Falta a permissão" to "Permita o acesso aos arquivos para organizar."
        pct == null -> "Conferindo" to "Procurando arquivos soltos."
        soltos == 0 -> "Tudo em ordem!" to "Nenhum arquivo solto para organizar."
        pct >= 90 -> "Tudo quase pronto!" to (if (soltos == 1) "Falta só 1 arquivo" else "Faltam só $soltos arquivos") + " para deixar tudo no lugar."
        else -> "Vamos organizar?" to (if (soltos == 1) "1 arquivo solto esperando" else "$soltos arquivos soltos esperando") + " para ir ao lugar."
    }
    val forma = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
    CartaoPadrao(cor = fundo) {
        Column(Modifier.fillMaxWidth().padding(Espaco.gg)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Anel(pct, disco?.porTipo.orEmpty(), total, letra, realce, disco = pura)
                Spacer(Modifier.width(Espaco.gg))
                Column(Modifier.weight(1f)) {
                    Text(titulo, style = MaterialTheme.typography.titleMedium, color = letra)
                    Spacer(Modifier.height(Espaco.p))
                    Text(texto, style = MaterialTheme.typography.bodyMedium, color = apoio)
                }
            }
            Spacer(Modifier.height(Espaco.gg))
            Button(
                onClick = organizar, enabled = permissao && !organizando,
                modifier = Modifier.fillMaxWidth().height(46.dp).relevoBotao(forma, permissao && !organizando), shape = forma,
                // Sobre o cartão na cor pura o botão inverte: fundo branco e letra na cor de destaque.
                colors = if (pura) androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = cs.onPrimary, contentColor = cs.primary) else com.wenes.tema.corBotao(),
            ) {
                if (organizando) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = androidx.compose.material3.LocalContentColor.current)
                else Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(Espaco.m))
                Text("Organizar agora", modifier = Modifier.weight(1f, fill = false))
                Spacer(Modifier.width(Espaco.m))
                Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, modifier = Modifier.size(20.dp))
            }
            if (desfazer != null) TextButton(onClick = desfazer, enabled = !organizando, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text("Desfazer", color = realce)
            }
            Spacer(Modifier.height(Espaco.g))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Schedule, contentDescription = null, tint = apoio, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(Espaco.m))
                Text(
                    if (conferencia == null) "Ainda não organizado" else quando(contexto, conferencia),
                    style = MaterialTheme.typography.labelMedium, color = apoio, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.width(Espaco.m))
                Text(
                    if (c.origens.size == 1) "1 pasta monitorada" else "${c.origens.size} pastas monitoradas",
                    style = MaterialTheme.typography.labelMedium, color = apoio,
                    modifier = Modifier.clip(androidx.compose.foundation.shape.RoundedCornerShape(50)).background(realce.copy(alpha = 0.18f)).padding(horizontal = Espaco.g, vertical = Espaco.p),
                )
            }
        }
    }
}

/**
 * Anel com a porcentagem organizada no meio. A parte feita é dividida nas cores de cada tipo de arquivo e a que falta
 * fica só no trilho. [disco] põe um fundo neutro atrás: na cor pura do destaque, as cores dos tipos não se destacam.
 */
@Composable
private fun Anel(pct: Int?, tipos: List<PastaOrganizada>, total: Int, letra: Color, arco: Color, disco: Boolean) {
    val progresso by animateFloatAsState(if (pct == null) 0f else 1f, tween(700), label = "anel")
    val partes = if (pct == null) emptyList() else tipos.map { corCategoria(it.cor).second to it.quantidade.toFloat() / total }
    val texto = if (disco) MaterialTheme.colorScheme.onSurface else letra
    val trilho = if (disco) MaterialTheme.colorScheme.surfaceContainerHighest else arco.copy(alpha = 0.25f)
    val fundo = if (disco) MaterialTheme.colorScheme.surfaceContainerHigh else Color.Transparent
    Box(Modifier.size(104.dp).clip(CircleShape).background(fundo), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(if (disco) 94.dp else 104.dp)) {
            val esp = 9.dp.toPx()
            val s = Size(size.width - esp, size.height - esp)
            val o = Offset(esp / 2, esp / 2)
            drawArc(trilho, 0f, 360f, false, o, s, style = Stroke(esp))
            // Uma folga separa as cores; com um tipo só, o anel fecha inteiro.
            val folga = if (partes.size > 1) 3f else 0f
            var inicio = -90f
            partes.forEach { (cor, fracao) ->
                val varre = 360f * fracao * progresso
                drawArc(cor, inicio, (varre - folga).coerceAtLeast(1.5f), false, o, s, style = Stroke(esp, cap = StrokeCap.Butt))
                inicio += varre
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(if (pct == null) "–" else "$pct%", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Medium, color = texto)
            Text("organizado", style = MaterialTheme.typography.labelSmall, color = texto)
        }
    }
}
