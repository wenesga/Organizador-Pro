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
import com.organizadorpro.data.FundoEscuro
import com.organizadorpro.data.ModoTema
import androidx.compose.ui.graphics.toArgb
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

/** Destaque: texto no escuro (tom claro), botão no escuro (tom forte) e claro (tom forte). */
private val Paletas = mapOf(
    CorDestaque.AZUL to Triple(0xFF60A5FA, 0xFF2F6FEB, 0xFF3D7FEF),
    CorDestaque.VERDE to Triple(0xFF4ADE80, 0xFF0E9F6E, 0xFF0E9F6E),
    CorDestaque.ROXO to Triple(0xFFB794F6, 0xFF8E6BD6, 0xFF8E6BD6),
    CorDestaque.TURQUESA to Triple(0xFF4DB6AC, 0xFF1F8F85, 0xFF1F8F85),
    CorDestaque.LARANJA to Triple(0xFFF4A261, 0xFFD9803A, 0xFFD9803A),
    CorDestaque.ROSA to Triple(0xFFFB7185, 0xFFD9638A, 0xFFD9638A),
)

/** Cor mostrada no círculo de escolha: a do botão no modo atual. */
fun amostra(c: CorDestaque, escuro: Boolean = false): Color {
    val p = Paletas[c] ?: Paletas.getValue(CorDestaque.AZUL)
    return Color(if (escuro) p.second else p.third)
}
/** No Preto puro os cartões somem; clarear mais para aparecerem. */
private fun escalaCartao(f: FundoEscuro, tablet: Boolean) = if (f == FundoEscuro.PRETO && tablet) 1.6f else 1f

private fun misturar(a: Color, b: Color, f: Float) = Color(ColorUtils.blendARGB(a.toArgb(), b.toArgb(), f))

/** Cor que a opção Automática usa agora, para o círculo de escolha mostrar a cor real. */
fun amostraAutomatica(c: Context, escuro: Boolean): Color =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (escuro) destaqueVivo(c.getColor(android.R.color.system_accent1_300)) else dynamicLightColorScheme(c).primaryContainer
    } else {
        Color(0xFF888888)
    }

private fun esquema(cor: CorDestaque, escuro: Boolean, fundoEscuro: FundoEscuro, tablet: Boolean): ColorScheme {
    val d = amostra(cor, escuro)
    if (!escuro) {
        // O destaque escolhido aparece cheio, com texto branco.
        val recipiente = d
        val noRecipiente = Color.White
        return lightColorScheme(
            primary = d, onPrimary = Color.White,
            primaryContainer = recipiente, onPrimaryContainer = noRecipiente,
            secondary = d, secondaryContainer = recipiente, onSecondaryContainer = noRecipiente,
        )
    }
    val fundo = Color(fundoEscuro.cor)
    // Cartões: o fundo clareado em 4%, 7%, 11%, 15% e 20%.
    fun claro(f: Float) = misturar(fundo, Color.White, f * escalaCartao(fundoEscuro, tablet))
    val recipiente = d
    val noRecipiente = Color.White
    val texto = Color((Paletas[cor] ?: Paletas.getValue(CorDestaque.AZUL)).first)
    // Texto e ícones usam o tom claro; botões e seleções usam o tom forte com texto branco.
    return darkColorScheme(
        primary = texto, onPrimary = Color(0xFF101418),
        primaryContainer = recipiente, onPrimaryContainer = noRecipiente,
        secondary = d, secondaryContainer = recipiente, onSecondaryContainer = noRecipiente,
        background = fundo, surface = fundo,
        surfaceContainerLowest = fundo,
        surfaceContainerLow = claro(0.04f), surfaceContainer = claro(0.07f),
        surfaceContainerHigh = claro(0.11f), surfaceContainerHighest = claro(0.15f),
        surfaceVariant = claro(0.20f),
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
    fundo: FundoEscuro = FundoEscuro.MARINHO,
    content: @Composable () -> Unit,
) {
    val escuro = when (modo) {
        ModoTema.SISTEMA -> isSystemInDarkTheme()
        ModoTema.CLARO -> false
        ModoTema.ESCURO -> true
    }
    val tablet = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp >= 600
    val esquema = if (cor == CorDestaque.AUTOMATICA && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val c = LocalContext.current
        // No escuro, o destaque do sistema é muito claro; usa um tom mais médio da mesma cor do papel de parede.
        if (escuro) {
            val vivo = destaqueVivo(c.getColor(android.R.color.system_accent1_300))
            val fundoCor = Color(fundo.cor)
            fun claro(f: Float) = misturar(fundoCor, Color.White, f * escalaCartao(fundo, tablet))
            // Na Automática só o destaque vem do sistema; o fundo é o escolhido.
            dynamicDarkColorScheme(c).copy(
                primary = vivo, primaryContainer = vivo, onPrimaryContainer = Color(0xFF101418),
                background = fundoCor, surface = fundoCor, surfaceContainerLowest = fundoCor,
                surfaceContainerLow = claro(0.04f), surfaceContainer = claro(0.07f),
                surfaceContainerHigh = claro(0.11f), surfaceContainerHighest = claro(0.15f),
                surfaceVariant = claro(0.20f),
            )
        }
        else dynamicLightColorScheme(c)
    } else {
        esquema(cor, escuro, fundo, tablet)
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

/** Botão cheio: usa o tom forte do destaque, com texto branco. */
@Composable
fun corBotao() = androidx.compose.material3.ButtonDefaults.buttonColors(
    containerColor = MaterialTheme.colorScheme.primaryContainer,
    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
)
