// Cuida dos tons da cor de destaque calculados pelo Material 3 (Tonal Spot na Suave, Fidelity na Cheia),
// a partir de uma cor de origem, com contraste mínimo de 4,5 para 1 no texto.
package com.organizadorpro.ui.theme

import androidx.compose.ui.graphics.Color
import com.materialkolor.contrast.Contrast
import com.materialkolor.scheme.Variant
import com.materialkolor.hct.Hct
import com.materialkolor.palettes.TonalPalette
import com.materialkolor.scheme.DynamicScheme
import com.materialkolor.scheme.SchemeFidelity
import com.materialkolor.scheme.SchemeNeutral
import com.materialkolor.scheme.SchemeTonalSpot
import com.materialkolor.utils.ColorUtils

/** Tons de uma cor no tema atual, com os papéis secundário e terciário do próprio esquema. */
internal class Tons(
    val botao: Color, val noBotao: Color, val suave: Color, val noSuave: Color,
    /** Texto e ícone em destaque: tom 40 no claro e 80 no escuro. */
    val texto: Color,
    val esquema: DynamicScheme,
)

private const val QUASE_PRETO = 0xFF1A1A1A.toInt()
private const val BRANCO = 0xFFFFFFFF.toInt()
private const val MINIMO = 4.5

/** Força padrão da Suave (Tonal Spot); cor mais fraca que isso mantém a própria força, senão o marrom vira laranja. */
private const val CROMA_SUAVE = 36.0

/** Abaixo deste croma a cor é tratada como cinza: o Tonal Spot daria cor a ela (o Cinza viraria azul). */
private const val CROMA_CINZA = 16.0

/** Suave segue o Tonal Spot, sem aumentar a força de cor mais fraca (o Neutral, se a cor de origem for cinza); Cheia segue o Fidelity, com a cor pura no botão. */
internal fun tonsMaterial(origem: Int, escuro: Boolean, cheia: Boolean): Tons {
    val hct = Hct.fromInt(origem)
    if (!cheia) {
        val s = suave(hct, escuro)
        return Tons(
            Color(s.primary), Color(s.onPrimary), Color(s.primaryContainer), Color(s.onPrimaryContainer),
            Color(s.primary), s,
        )
    }
    val s = SchemeFidelity(hct, escuro, 0.0)
    val (botao, noBotao) = corPuraLegivel(origem)
    return Tons(
        Color(botao), Color(noBotao), Color(s.primaryContainer), Color(s.onPrimaryContainer),
        Color(s.primary), s,
    )
}

/** Tonal Spot com a força limitada à da própria cor; cinza usa o Neutral. */
private fun suave(hct: Hct, escuro: Boolean): DynamicScheme {
    if (hct.chroma < CROMA_CINZA) return SchemeNeutral(hct, escuro, 0.0)
    val base = SchemeTonalSpot(hct, escuro, 0.0)
    if (hct.chroma >= CROMA_SUAVE) return base
    return DynamicScheme(
        hct, Variant.TONAL_SPOT, escuro, 0.0,
        TonalPalette.fromHueAndChroma(hct.hue, hct.chroma),
        base.secondaryPalette, base.tertiaryPalette, base.neutralPalette, base.neutralVariantPalette,
    )
}

/** Cor pura com texto branco ou quase preto, o que der 4,5 para 1; se nenhum der, escurece a cor até o branco dar. */
private fun corPuraLegivel(cor: Int): Pair<Int, Int> {
    if (contraste(BRANCO, cor) >= MINIMO) return cor to BRANCO
    if (contraste(QUASE_PRETO, cor) >= MINIMO) return cor to QUASE_PRETO
    val hct = Hct.fromInt(cor)
    var tom = hct.tone
    var c = cor
    while (tom > 0 && contraste(BRANCO, c) < MINIMO) {
        tom -= 1.0
        c = Hct.from(hct.hue, hct.chroma, tom).toInt()
    }
    return c to BRANCO
}

/** Contraste entre duas cores, de 1 a 21, pela claridade percebida. */
internal fun contraste(a: Int, b: Int): Double =
    Contrast.ratioOfTones(ColorUtils.lstarFromArgb(a), ColorUtils.lstarFromArgb(b))
