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
import com.organizadorpro.data.Resultado
import com.organizadorpro.ui.theme.Espaco
import com.wenes.tema.CartaoPadrao
import com.wenes.tema.corCartaoEscuroDestaque
import com.wenes.tema.relevoBotao
import com.wenes.tema.textoDestaque

@Composable
internal fun CartaoResumo(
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
                Anel(pct, letra, realce)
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
            if (podeDesfazer) TextButton(onClick = desfazer, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text("Desfazer", color = realce)
            }
            Spacer(Modifier.height(Espaco.g))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Schedule, contentDescription = null, tint = apoio, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(Espaco.m))
                Text(
                    if (r == null) "Ainda não organizado" else quando(contexto, r.quando),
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

/** Anel de progresso com a porcentagem organizada no meio. */
@Composable
private fun Anel(pct: Int, letra: Color, arco: Color) {
    val progresso by animateFloatAsState(pct / 100f, tween(700), label = "anel")
    Box(Modifier.size(104.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(104.dp)) {
            val esp = 9.dp.toPx()
            val s = Size(size.width - esp, size.height - esp)
            val o = Offset(esp / 2, esp / 2)
            drawArc(arco.copy(alpha = 0.25f), 0f, 360f, false, o, s, style = Stroke(esp))
            drawArc(arco, -90f, 360f * progresso, false, o, s, style = Stroke(esp, cap = StrokeCap.Round))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$pct%", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Medium, color = letra)
            Text("organizado", style = MaterialTheme.typography.labelSmall, color = letra)
        }
    }
}
