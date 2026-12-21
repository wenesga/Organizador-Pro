// Fonte do app (Mulish) aplicada a todos os estilos de texto do Material.
package com.organizadorpro.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.organizadorpro.R

private val Mulish = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold).map {
        Font(R.font.mulish, it, variationSettings = FontVariation.Settings(FontVariation.weight(it.weight)))
    },
)

/** Troca a família e reduz 10% o tamanho de cada estilo. */
fun Typography.comMulish(): Typography {
    fun TextStyle.f() = copy(fontFamily = Mulish, fontSize = fontSize * 0.9f, lineHeight = lineHeight * 0.9f)
    return copy(
        displayLarge = displayLarge.f(), displayMedium = displayMedium.f(), displaySmall = displaySmall.f(),
        headlineLarge = headlineLarge.f(), headlineMedium = headlineMedium.f(), headlineSmall = headlineSmall.f(),
        titleLarge = titleLarge.f(), titleMedium = titleMedium.f(), titleSmall = titleSmall.f(),
        bodyLarge = bodyLarge.f(), bodyMedium = bodyMedium.f(), bodySmall = bodySmall.f(),
        labelLarge = labelLarge.f(), labelMedium = labelMedium.f(), labelSmall = labelSmall.f(),
    )
}
