package com.organizadorpro.ui

import androidx.compose.ui.graphics.luminance
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Linha fina que separa itens de um mesmo cartão (como no Lê Pra Mim). */
@Composable
fun Divisor() = HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

/** Seletor de uma opção, estilo faixa (o mesmo do Lê Pra Mim): faixa neutra e a escolhida preenchida com o tom do botão. */
@Composable
fun <T> Segmentado(opcoes: List<Pair<T, String>>, selecionado: T, modifier: Modifier = Modifier, aoEscolher: (T) -> Unit) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier.fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(com.wenes.tema.corBaseSeletor())
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        opcoes.forEach { (valor, nome) ->
            val sel = valor == selecionado
            val fundo by animateColorAsState(if (sel) cs.primary else Color.Transparent, label = "segmento")
            Box(
                Modifier.weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(fundo)
                    .clickable { aoEscolher(valor) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    nome, maxLines = 1, softWrap = false,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (sel) cs.onPrimary else cs.onSurfaceVariant,
                )
            }
        }
    }
}

/** Aviso de baixo: barra escura nos dois temas, com a ação no tom claro da cor de destaque. */
@Composable
fun BarraDeAviso(dados: androidx.compose.material3.SnackbarData) {
    val cs = MaterialTheme.colorScheme
    androidx.compose.material3.Snackbar(
        dados,
        modifier = Modifier.padding(horizontal = 4.dp),
        shape = RoundedCornerShape(8.dp),
        containerColor = Color(0xFF2F3136),
        contentColor = Color(0xFFF1F2F4),
        actionColor = if (cs.background.luminance() > 0.5f) cs.inversePrimary else com.wenes.tema.textoDestaque(),
    )
}
