package com.organizadorpro.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val Escuro = darkColorScheme(
    primary = Color(0xFFB9C8FF), onPrimary = Color(0xFF0F1D4A),
    primaryContainer = Color(0xFF26314D), onPrimaryContainer = Color(0xFFDBE2FF),
    background = Color(0xFF0F1115), surface = Color(0xFF0F1115),
    surfaceContainerLow = Color(0xFF15181D), surfaceContainer = Color(0xFF181B21),
    surfaceContainerHigh = Color(0xFF1F232A),
)
private val Claro = lightColorScheme(
    primary = Color(0xFF2F5BD3), onPrimary = Color.White,
    primaryContainer = Color(0xFFDBE2FF), onPrimaryContainer = Color(0xFF0C2A7A),
)

private val Formas = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
)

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

@Composable
fun TemaOrganizador(content: @Composable () -> Unit) {
    val escuro = isSystemInDarkTheme()
    val esquema = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val c = LocalContext.current
            if (escuro) dynamicDarkColorScheme(c) else dynamicLightColorScheme(c)
        }
        escuro -> Escuro
        else -> Claro
    }
    MaterialTheme(colorScheme = esquema, shapes = Formas, content = content)
}
