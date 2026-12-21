// Medidas e cores de categoria do Organizador. O tema (cores de destaque, fundos, formas) vem do módulo Tema-Padrao.
package com.organizadorpro.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.unit.dp


/** Espaçamentos em múltiplos de 4 dp. */
object Espaco {
    val p = 4.dp
    val m = 8.dp
    val g = 12.dp
    val gg = 16.dp
    val xg = 24.dp
}

/** Fundo e destaque de cada categoria, no claro e no escuro. */
private val CoresEscuro = listOf(
    Color(0xFF1A2440) to Color(0xFF8FB0FF), Color(0xFF33241A) to Color(0xFFFFB784),
    Color(0xFF2A1F38) to Color(0xFFD3A8FF), Color(0xFF2E2A16) to Color(0xFFF2D36B),
    Color(0xFF163028) to Color(0xFF7FE3BD), Color(0xFF331B22) to Color(0xFFFF9DB3),
    Color(0xFF162A33) to Color(0xFF7FD3F2), Color(0xFF26261F) to Color(0xFFCFCBB0),
)
private val CoresClaro = listOf(
    Color(0xFFE3EBFF) to Color(0xFF2F5BD3), Color(0xFFFFE9DB) to Color(0xFFB4561A),
    Color(0xFFF1E5FF) to Color(0xFF7A3FC0), Color(0xFFFBF1CC) to Color(0xFF85690A),
    Color(0xFFDDF5EB) to Color(0xFF137A55), Color(0xFFFFE1E8) to Color(0xFFB02A4D),
    Color(0xFFDCF1FA) to Color(0xFF14708F), Color(0xFFEDEBE2) to Color(0xFF5F5B45),
)
val QTD_CORES = CoresEscuro.size

/** Cor neutra para Outros. */
const val COR_OUTROS = -1

@Composable
@ReadOnlyComposable
fun corCategoria(indice: Int): Pair<Color, Color> {
    val escuro = MaterialTheme.colorScheme.background.let { (it.red + it.green + it.blue) / 3 < 0.5f }
    if (indice < 0) return MaterialTheme.colorScheme.surfaceContainerHigh to MaterialTheme.colorScheme.onSurfaceVariant
    return (if (escuro) CoresEscuro else CoresClaro)[indice % QTD_CORES]
}

/** Claridade igual para todas as cores do anel e quanto da força de cada uma fica, no Oklab. */
private const val CLARIDADE_NO_ANEL = 0.66f
private const val FORCA_NO_ANEL = 0.6f

/** Cor da categoria em versão fosca, para o anel: mostra o tipo sem chamar mais atenção que o botão. */
@Composable
@ReadOnlyComposable
fun corNoAnel(indice: Int): Color {
    val c = corCategoria(indice).second.convert(ColorSpaces.Oklab)
    return Color(CLARIDADE_NO_ANEL, c.green * FORCA_NO_ANEL, c.blue * FORCA_NO_ANEL, 1f, ColorSpaces.Oklab).convert(ColorSpaces.Srgb)
}
