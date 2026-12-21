// Confere que o histórico soma, guarda o Desfazer certo e traz o que o formato antigo tinha.
package com.organizadorpro.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HistoricoTest {
    private fun arq(nome: String) = ArquivoMovido(nome, "/d/Imagens", "/d/$nome")
    private fun org(id: String, quando: Long, vararg nomes: String) = Organizacao(
        id, quando, if (nomes.isEmpty()) emptyList() else listOf(ItemResultado("Imagens", nomes.size, 10L * nomes.size, nomes.map(::arq))),
    )

    @Test fun cadaOrganizacaoEUmaEntradaComAMaisNovaEmCima() {
        val h = Historico().registrar(org("1", 1, "a")).registrar(org("2", 2, "b", "c"))
        assertEquals(listOf("2", "1"), h.organizacoes.map { it.id })
        assertEquals(listOf(2, 1), h.organizacoes.map { it.total })
        assertEquals("2", h.idDesfazer)
    }

    @Test fun organizacaoVaziaSoMudaAHora() {
        val antes = Historico().registrar(org("1", 1, "a"))
        assertEquals(antes.copy(conferencia = 9), antes.registrar(org("2", 9)))
    }

    @Test fun desfazerTiraSoAUltimaENaoPassaParaAAnterior() {
        val h = Historico().registrar(org("1", 1, "a")).registrar(org("2", 2, "b")).desfeita("2", emptySet()) { 0 }
        assertEquals(listOf("1"), h.organizacoes.map { it.id })
        assertNull(h.idDesfazer)
    }

    @Test fun oQueNaoVoltouContinuaPodendoSerDesfeito() {
        val h = Historico().registrar(org("1", 1, "a", "b")).desfeita("1", setOf("/d/Imagens/b")) { 7 }
        assertEquals("1", h.idDesfazer)
        assertEquals(listOf(ItemResultado("Imagens", 1, 7, listOf(arq("b")))), h.organizacoes[0].itens)
    }

    @Test fun limites() {
        val muitos = (1..500).map { "f$it" }.toTypedArray()
        var h = Historico().registrar(org("0", 0, *muitos))
        assertEquals(500, h.organizacoes[0].itens[0].arquivos.size)
        for (i in 1..250) h = h.registrar(org("$i", i.toLong(), "a"))
        assertEquals(LIMITE_HISTORICO, h.organizacoes.size)
        val antiga = Historico().registrar(org("0", 0, *muitos)).registrar(org("1", 1, "a")).organizacoes[1]
        assertEquals(500, antiga.total)
        assertEquals(LIMITE_LISTA, antiga.itens[0].arquivos.size)
    }

    @Test fun jsonVaiEVolta() {
        val h = Historico().registrar(org("1", 1, "a")).registrar(org("2", 2, "b"))
        assertEquals(h, historicoDeJson(h.paraJson()))
        assertEquals(Historico(), historicoDeJson(Historico().paraJson()))
    }

    private val resultado = """{"quando":5,"itens":[{"categoria":"Imagens","quantidade":2,"bytes":20,"arquivos":[{"nome":"a","pasta":"/d/Imagens"}]}]}"""

    @Test fun formatoAntigoViraAPrimeiraEntrada() {
        val h = historicoAntigo(resultado, """[["/d/Imagens/a","/d/a"],["/d/Imagens/b","/d/b"]]""", 99)
        val o = h.organizacoes.single()
        assertEquals(5L, o.quando); assertEquals(5L, h.conferencia); assertEquals(o.id, h.idDesfazer)
        assertEquals(2, o.total); assertEquals(20L, o.bytes)
        assertEquals(listOf("/d/a", "/d/b"), o.itens.single().arquivos.map { it.origem.replace('\\', '/') })
    }

    @Test fun formatoAntigoSemDesfazerOuVazio() {
        assertNull(historicoAntigo(resultado, null, 99).idDesfazer)
        assertEquals(Historico(conferencia = 5), historicoAntigo("""{"quando":5,"itens":[]}""", null, 99))
        assertEquals(Historico(), historicoAntigo(null, null, 99))
    }
}
