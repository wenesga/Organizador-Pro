// Confere o contraste mínimo de 4,5 para 1 em todas as cores de destaque, na Cheia e na Suave, no claro e no escuro.
package com.organizadorpro.ui.theme

import androidx.compose.ui.graphics.toArgb
import org.junit.Assert.assertTrue
import org.junit.Test

class TonsMaterialTest {
    /** Cores de origem de `CorDestaque` (o arquivo de dados mexe no armazenamento e não carrega fora do Android). */
    private val cores = listOf(
        "Azul-aço" to 0xFF3F6383, "Índigo" to 0xFF5C6BC0, "Turquesa" to 0xFF1F8F85,
        "Verde" to 0xFF257E5E, "Sálvia" to 0xFF6B8F71, "Marrom" to 0xFF8C6446, "Cinza" to 0xFF50545E,
    )

    /** Cartões mais claros de cada tema: o pior caso para o texto em destaque. */
    private val cartaoClaro = 0xFFE6E7EA.toInt()
    private val cartaoEscuro = 0xFF3D4552.toInt()

    @Test
    fun contrasteMinimo() {
        val falhas = mutableListOf<String>()
        for ((rotulo, origem) in cores) for (escuro in listOf(false, true)) for (cheia in listOf(true, false)) {
            val t = tonsMaterial(origem.toInt(), escuro, cheia)
            val nome = "$rotulo ${if (escuro) "escuro" else "claro"} ${if (cheia) "Cheia" else "Suave"}"
            val cartao = if (escuro) cartaoEscuro else cartaoClaro
            val medidas = listOf(
                "texto no botão" to contraste(t.noBotao.toArgb(), t.botao.toArgb()),
                "texto no suave" to contraste(t.noSuave.toArgb(), t.suave.toArgb()),
                "texto em destaque no cartão" to contraste(t.texto.toArgb(), cartao),
            )
            println("$nome: " + medidas.joinToString { "%s %.1f".format(it.first, it.second) })
            medidas.filter { it.second < 4.5 }.forEach { falhas += "$nome, ${it.first} %.1f".format(it.second) }
        }
        assertTrue(falhas.joinToString("\n"), falhas.isEmpty())
    }
}
