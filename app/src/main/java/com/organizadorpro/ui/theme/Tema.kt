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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

// ---- Mesmo tema do Lê Pra Mim: base neutra no claro, fundos escuros com cartões calculados e destaque com dois tons ----

private val EsquemaClaro = lightColorScheme(
    primary = Color(0xFF1B6B4E), onPrimary = Color(0xFFFFFFFF), primaryContainer = Color(0xFFA6F2CD), onPrimaryContainer = Color(0xFF002115),
    secondary = Color(0xFF4C6358), onSecondary = Color(0xFFFFFFFF), secondaryContainer = Color(0xFFCEE9DA), onSecondaryContainer = Color(0xFF092017),
    tertiary = Color(0xFF3E6374), onTertiary = Color(0xFFFFFFFF), tertiaryContainer = Color(0xFFC2E8FC), onTertiaryContainer = Color(0xFF001F2A),
    error = Color(0xFFBA1A1A), onError = Color(0xFFFFFFFF), errorContainer = Color(0xFFFFDAD6), onErrorContainer = Color(0xFF410002),
)

private val EsquemaEscuro = darkColorScheme(
    primary = Color(0xFF8BD6B2), onPrimary = Color(0xFF003826), primaryContainer = Color(0xFF005139), onPrimaryContainer = Color(0xFFA6F2CD),
    secondary = Color(0xFFB3CCBF), onSecondary = Color(0xFF1F352B), secondaryContainer = Color(0xFF354B41), onSecondaryContainer = Color(0xFFCEE9DA),
    tertiary = Color(0xFFA6CCDF), onTertiary = Color(0xFF083544), tertiaryContainer = Color(0xFF254B5B), onTertiaryContainer = Color(0xFFC2E8FC),
    error = Color(0xFFFFB4AB), onError = Color(0xFF690005), errorContainer = Color(0xFF93000A), onErrorContainer = Color(0xFFFFDAD6),
)

private val BaseClara = EsquemaClaro.copy(
    background = Color(0xFFF1F3F4), onBackground = Color(0xFF1B1C1E),
    surface = Color(0xFFF1F3F4), onSurface = Color(0xFF1B1C1E),
    surfaceVariant = Color(0xFFE1E3E6), onSurfaceVariant = Color(0xFF44474A),
    outline = Color(0xFF75777B), outlineVariant = Color(0xFFC5C7CA),
    surfaceDim = Color(0xFFD9DADD), surfaceBright = Color(0xFFF8F9FA),
    surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFF7F8F9),
    surfaceContainer = Color(0xFFECEDEF), surfaceContainerHigh = Color(0xFFE6E7EA),
    surfaceContainerHighest = Color(0xFFE0E2E4),
)

/** Fundo e cartões de cada variação do escuro (os mesmos do Ciclo Treino e do Lê Pra Mim). */
private class Fundo(
    val fundo: Long, val baixissimo: Long, val baixo: Long, val medio: Long, val alto: Long, val altissimo: Long,
    val brilho: Long, val variante: Long, val texto: Long, val textoVariante: Long,
)

/** Fundo bem escuro com cartões calculados a partir dele (vinho, grafite, verde e roxo profundos). */
private fun derivado(bg: Long): Fundo {
    val c = Color(bg)
    fun m(alvo: Color, x: Float) = lerp(c, alvo, x).toArgb().toLong() and 0xFFFFFFFFL
    return Fundo(
        bg, m(Color.Black, 0.3f), m(Color.White, 0.04f), m(Color.White, 0.07f), m(Color.White, 0.11f),
        m(Color.White, 0.15f), m(Color.White, 0.2f), m(Color.White, 0.15f), 0xFFF2F4F8, 0xFFC5CAD6,
    )
}

/** Ardósia: o cartão tem cor própria (#3D4552) e os outros níveis seguem a mesma escala em direção a ela. */
private fun ardosia(): Fundo {
    val bg = Color(0xFF303642)
    val cartao = Color(0xFF3D4552)
    fun c(f: Float) = lerp(bg, cartao, f / 0.11f).toArgb().toLong() and 0xFFFFFFFFL
    return Fundo(0xFF303642, 0xFF303642, c(0.04f), c(0.07f), c(0.11f), c(0.15f), c(0.2f), c(0.11f), 0xFFE8E8EA, 0xFFB4B7BD)
}

private fun fundoDe(f: FundoEscuro) = when (f) {
    FundoEscuro.VINHO -> derivado(0xFF1A1113)
    FundoEscuro.PRETO -> Fundo(0xFF000000, 0xFF000000, 0xFF141516, 0xFF18191B, 0xFF212225, 0xFF2B2C30, 0xFF333438, 0xFF2B2C30, 0xFFE3E3E5, 0xFFC4C6CA)
    FundoEscuro.GRAFITE -> derivado(0xFF121416)
    FundoEscuro.ARDOSIA -> ardosia()
    FundoEscuro.MARINHO -> Fundo(0xFF171A26, 0xFF12141D, 0xFF252A39, 0xFF1F2330, 0xFF2E3447, 0xFF3A4155, 0xFF444C62, 0xFF3A4155, 0xFFF2F4F8, 0xFFC5CAD6)
    FundoEscuro.VERDE -> derivado(0xFF0B1512)
    FundoEscuro.ROXO -> derivado(0xFF14101D)
}

/** Tons de uma cor no tema atual: botão, texto no botão, suave e texto no suave. A Automática vem do papel de parede. */
private class Tons(val botao: Color, val noBotao: Color, val suave: Color, val noSuave: Color)

/** Estilo suave (Material You): tons claros da cor cheia, com texto escuro da mesma cor no claro e no escuro. */
private fun suaveDe(cor: Color, escuro: Boolean): Tons = if (escuro) Tons(
    botao = lerp(cor, Color.White, 0.55f), noBotao = lerp(cor, Color.Black, 0.8f),
    suave = lerp(Color(0xFF14161A), cor, 0.35f), noSuave = lerp(cor, Color.White, 0.8f),
) else Tons(
    botao = lerp(cor, Color.White, 0.55f), noBotao = lerp(cor, Color.Black, 0.8f),
    suave = lerp(Color.White, cor, 0.18f), noSuave = lerp(cor, Color.Black, 0.60f),
)

private fun tonsDe(c: CorDestaque, escuro: Boolean, contexto: Context, cheia: Boolean = true): Tons {
    if (c == CorDestaque.AUTOMATICA && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        fun t(id: Int) = Color(contexto.getColor(id))
        val cheio = t(android.R.color.system_accent1_600)
        return if (cheia) Tons(cheio, Color.White, cheio, Color.White) else suaveDe(cheio, escuro)
    }
    // O tema claro usa a mesma cor e o mesmo tom do tema escuro.
    val m = c.escuro
    // Cheia (como o Clássico do Ciclo Treino): a cor pura no botão e no suave. Suave: tons calculados a partir dela.
    return if (cheia) Tons(Color(m.botao), Color(m.noBotao), Color(m.botao), Color(m.noBotao)) else suaveDe(Color(m.botao), escuro)
}

private fun escuroDe(f: FundoEscuro, t: Tons): ColorScheme {
    val d = fundoDe(f)
    val fundo = Color(d.fundo)
    return EsquemaEscuro.copy(
        background = fundo, surface = fundo, surfaceDim = fundo,
        surfaceContainerLowest = Color(d.baixissimo), surfaceContainerLow = Color(d.baixo),
        surfaceContainer = Color(d.medio), surfaceContainerHigh = Color(d.alto),
        surfaceContainerHighest = Color(d.altissimo), surfaceBright = Color(d.brilho),
        surfaceVariant = Color(d.variante), outlineVariant = Color(d.variante),
        onBackground = Color(d.texto), onSurface = Color(d.texto), onSurfaceVariant = Color(d.textoVariante),
        outline = Color(0xFF8E9195),
    ).comTons(t)
}

/** Botão no `primary` (com o texto próprio), suave no `primaryContainer`; seleções usam o botão. */
private fun ColorScheme.comTons(t: Tons) = copy(
    primary = t.botao, onPrimary = t.noBotao,
    primaryContainer = t.suave, onPrimaryContainer = t.noSuave,
    secondary = t.botao, onSecondary = t.noBotao,
    secondaryContainer = t.botao, onSecondaryContainer = t.noBotao,
    tertiary = t.botao, onTertiary = t.noBotao,
    tertiaryContainer = t.suave, onTertiaryContainer = t.noSuave,
    inversePrimary = t.botao,
)

private fun claroDe(t: Tons) = BaseClara.comTons(t)

/** Cor da bolinha na escolha do destaque: o tom do botão no modo atual (Automática: a do papel de parede). */
fun amostraDe(cor: CorDestaque, escuro: Boolean, contexto: Context, cheia: Boolean = true): Color = tonsDe(cor, escuro, contexto, cheia).botao

private val Formas = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(28.dp),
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
fun TemaOrganizador(
    cheia: Boolean = true,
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
    val contexto = LocalContext.current
    val tons = tonsDe(cor, escuro, contexto, cheia)
    // O aviso de baixo (Snackbar) usa cores invertidas: a ação "Desfazer" precisa do tom do OUTRO tema, senão some no fundo claro.
    val esquema = (if (escuro) escuroDe(fundo, tons) else claroDe(tons))
        .copy(inversePrimary = tonsDe(cor, !escuro, contexto, cheia).botao)
    val view = LocalView.current
    if (!view.isInEditMode) SideEffect {
        (view.context as? Activity)?.window?.let { janela ->
            WindowCompat.getInsetsController(janela, view).apply {
                isAppearanceLightStatusBars = !escuro
                isAppearanceLightNavigationBars = !escuro
            }
        }
    }
    val texto = when {
        escuro && tons.noBotao == Color.White -> lerp(tons.botao, Color.White, 0.4f)
        !escuro && tons.botao.luminance() > 0.3f -> lerp(tons.botao, Color.Black, 0.45f)
        else -> tons.botao
    }
    androidx.compose.runtime.CompositionLocalProvider(LocalTextoDestaque provides texto) {
        MaterialTheme(colorScheme = esquema, shapes = Formas, content = content)
    }
}

/** Botão cheio: a cor cheia do destaque com o texto próprio. */
@Composable
fun corBotao() = androidx.compose.material3.ButtonDefaults.buttonColors(
    containerColor = MaterialTheme.colorScheme.secondaryContainer,
    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
)

/** Interruptor ligado na cor cheia do destaque, com a bolinha na cor do texto do botão. */
@Composable
fun corInterruptor() = androidx.compose.material3.SwitchDefaults.colors(
    checkedTrackColor = MaterialTheme.colorScheme.secondaryContainer,
    checkedThumbColor = MaterialTheme.colorScheme.onSecondaryContainer,
    checkedIconColor = MaterialTheme.colorScheme.secondaryContainer,
)

/**
 * Cor do texto e do ícone em destaque. Na Cheia, no escuro, a cor pura fica apagada sobre o fundo,
 * então o texto usa um tom mais claro da mesma cor; botão, opção escolhida e interruptor continuam na cor pura.
 */
private val LocalTextoDestaque = androidx.compose.runtime.staticCompositionLocalOf { Color.Unspecified }

@Composable
@ReadOnlyComposable
fun textoDestaque(): Color = LocalTextoDestaque.current.takeOrElse { MaterialTheme.colorScheme.primary }
