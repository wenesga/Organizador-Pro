package com.organizadorpro.ui.theme

import android.app.Activity
import android.content.Context
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.graphics.ColorUtils
import androidx.core.view.WindowCompat
import com.organizadorpro.data.CorDestaque
import com.organizadorpro.data.ModoTema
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

/** Tons de uma cor de destaque: principal e recipiente, no claro e no escuro. */
private class Paleta(
    val claro: Long, val claroRecipiente: Long, val claroNoRecipiente: Long,
    val escuro: Long, val escuroNo: Long, val escuroRecipiente: Long, val escuroNoRecipiente: Long,
)

private val Paletas = mapOf(
    CorDestaque.AZUL to Paleta(0xFF2F5BD3, 0xFFDBE2FF, 0xFF0C2A7A, 0xFF8FA8FF, 0xFF0A1A4D, 0xFF2A3F86, 0xFFDBE2FF),
    CorDestaque.VERDE to Paleta(0xFF0E7C5A, 0xFFC8F0DD, 0xFF00382A, 0xFF5CCB9E, 0xFF003828, 0xFF0F4D3A, 0xFFC8F0DD),
    CorDestaque.LARANJA to Paleta(0xFFB4561A, 0xFFFFDBC8, 0xFF3D1600, 0xFFFF9A5C, 0xFF4A1F00, 0xFFB45A12, 0xFFFFDBC8),
    CorDestaque.ROXO to Paleta(0xFF7A3FC0, 0xFFEEDCFF, 0xFF2B0052, 0xFFC093FF, 0xFF41106F, 0xFF5B2E92, 0xFFEEDCFF),
    CorDestaque.VERMELHO to Paleta(0xFFB3261E, 0xFFFFDAD5, 0xFF410001, 0xFFFF8A80, 0xFF4A0A07, 0xFF9A2B38, 0xFFFFDAD5),
)

/** Cor mostrada no círculo de escolha. */
fun amostra(c: CorDestaque, escuro: Boolean = false): Color {
    // A cor que domina o tema na tela é a do cartão grande do Início, então o círculo mostra essa.
    val p = Paletas[c]
    return Color((if (escuro) p?.escuroRecipiente else p?.claroRecipiente) ?: 0xFF2A3F86)
}

/** Cor que a opção Automática usa agora, para o círculo de escolha mostrar a cor real. */
fun amostraAutomatica(c: Context, escuro: Boolean): Color =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        (if (escuro) dynamicDarkColorScheme(c) else dynamicLightColorScheme(c)).primaryContainer
    } else {
        Color(0xFF888888)
    }

private fun esquema(cor: CorDestaque, escuro: Boolean): ColorScheme {
    val p = Paletas[cor] ?: Paletas.getValue(CorDestaque.AZUL)
    return if (escuro) darkColorScheme(
        primary = Color(p.escuro), onPrimary = Color(p.escuroNo),
        primaryContainer = Color(p.escuroRecipiente), onPrimaryContainer = Color(p.escuroNoRecipiente),
        secondary = Color(p.escuro), secondaryContainer = Color(p.escuroRecipiente),
        onSecondaryContainer = Color(p.escuroNoRecipiente),
        background = Color(0xFF0F1115), surface = Color(0xFF0F1115),
        surfaceContainerLow = Color(0xFF15181D), surfaceContainer = Color(0xFF181B21),
        surfaceContainerHigh = Color(0xFF1F232A), surfaceContainerHighest = Color(0xFF292D35),
    ) else lightColorScheme(
        primary = Color(p.claro), onPrimary = Color.White,
        primaryContainer = Color(p.claroRecipiente), onPrimaryContainer = Color(p.claroNoRecipiente),
        secondary = Color(p.claro), secondaryContainer = Color(p.claroRecipiente),
        onSecondaryContainer = Color(p.claroNoRecipiente),
    )
}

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

/** Mesma cor do papel de parede, mas mais viva e de brilho médio, para o texto de destaque aparecer no escuro. */
private fun destaqueVivo(cor: Int): Color {
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(cor, hsl)
    hsl[1] = maxOf(hsl[1], 0.85f)
    hsl[2] = 0.72f
    return Color(ColorUtils.HSLToColor(hsl))
}

@Composable
fun TemaOrganizador(
    modo: ModoTema = ModoTema.SISTEMA,
    cor: CorDestaque = CorDestaque.AZUL,
    content: @Composable () -> Unit,
) {
    val escuro = when (modo) {
        ModoTema.SISTEMA -> isSystemInDarkTheme()
        ModoTema.CLARO -> false
        ModoTema.ESCURO -> true
    }
    val esquema = if (cor == CorDestaque.AUTOMATICA && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val c = LocalContext.current
        // No escuro, o destaque do sistema é muito claro; usa um tom mais médio da mesma cor do papel de parede.
        if (escuro) dynamicDarkColorScheme(c).copy(primary = destaqueVivo(c.getColor(android.R.color.system_accent1_300)))
        else dynamicLightColorScheme(c)
    } else {
        esquema(cor, escuro)
    }
    val view = LocalView.current
    if (!view.isInEditMode) SideEffect {
        (view.context as? Activity)?.window?.let { janela ->
            WindowCompat.getInsetsController(janela, view).apply {
                isAppearanceLightStatusBars = !escuro
                isAppearanceLightNavigationBars = !escuro
            }
        }
    }
    MaterialTheme(colorScheme = esquema, shapes = Formas, content = content)
}
