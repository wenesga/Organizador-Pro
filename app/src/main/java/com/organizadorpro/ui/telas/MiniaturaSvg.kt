// Desenho dos arquivos SVG, que o Android não abre sozinho.
package com.organizadorpro.ui.telas

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import com.caverock.androidsvg.SVG
import java.io.File
import kotlin.math.roundToInt

private const val LADO_SEM_MEDIDA = 1024f

internal fun ehSvg(nome: String) = nome.substringAfterLast('.', "").lowercase() == "svg"

/** O desenho inteiro, com [lado] na maior medida, sobre fundo branco (muitos SVG são só um traço escuro). */
internal fun desenharSvg(f: File, lado: Int): Bitmap {
    val svg = f.inputStream().use { SVG.getFromInputStream(it) }
    val caixa = svg.documentViewBox
    val largura = svg.documentWidth.takeIf { it > 0 } ?: caixa?.width() ?: LADO_SEM_MEDIDA
    val altura = svg.documentHeight.takeIf { it > 0 } ?: caixa?.height() ?: LADO_SEM_MEDIDA
    // Sem viewBox o desenho não acompanha o tamanho: ele seria cortado.
    if (caixa == null) svg.setDocumentViewBox(0f, 0f, largura, altura)
    svg.setDocumentWidth("100%")
    svg.setDocumentHeight("100%")
    val escala = lado / maxOf(largura, altura)
    val imagem = Bitmap.createBitmap(
        (largura * escala).roundToInt().coerceAtLeast(1),
        (altura * escala).roundToInt().coerceAtLeast(1),
        Bitmap.Config.ARGB_8888,
    )
    imagem.eraseColor(Color.WHITE)
    svg.renderToCanvas(Canvas(imagem))
    return imagem
}
