// Confere, em pastas temporárias, o que a organização move, o que ela deixa quieto e o que o Desfazer devolve.
package com.organizadorpro.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class OrganizacaoTest {
    @get:Rule val raiz = TemporaryFolder()
    private lateinit var download: File
    private lateinit var whats: File
    private val agora = System.currentTimeMillis()

    @Before fun pastas() {
        download = raiz.newFolder("Download")
        whats = raiz.newFolder("WhatsApp")
    }

    private fun arquivo(pasta: File, nome: String, texto: String = nome, idadeMs: Long = 3_600_000) =
        File(pasta, nome).apply { parentFile!!.mkdirs(); writeText(texto); setLastModified(agora - idadeMs) }

    private fun config(origens: List<File> = listOf(download), subpastas: Boolean = false) = Configuracao(
        categorias = categoriasPadrao() + Categoria("tasker", "Tasker", listOf("prj.xml"), "pasta", 0) + Categoria("xml", "Xml", listOf("xml"), "pasta", 1),
        origens = origens.map { it.path }, destino = "", automatico = false, hora = 6, minuto = 0,
        apagarVazias = true, notificar = false, incluirSubpastas = subpastas,
        modoTema = ModoTema.SISTEMA, corDestaque = CorDestaque.AZUL_ACO,
    )

    @Test fun moveCadaTipoParaASuaPasta() {
        arquivo(download, "a.JPG"); arquivo(download, "b.prj.xml"); arquivo(download, "c.xml"); arquivo(download, "d.qqq")
        assertEquals(4, organizar(config(), agora).total)
        listOf("Imagens/a.JPG", "Tasker/b.prj.xml", "Xml/c.xml", "Outros/d.qqq").forEach { assertTrue(it, File(download, it).isFile) }
    }

    @Test fun aContagemEAMesmaDaOrganizacao() {
        arquivo(download, "a.jpg"); arquivo(download, "sub/b.pdf"); arquivo(download, "c.zip.crdownload"); arquivo(download, ".oculto")
        arquivo(download, "novo.jpg", idadeMs = 5_000)
        for (c in listOf(config(), config(subpastas = true))) {
            val plano = planejar(c, agora)
            assertTrue(plano.recentes)
            assertEquals(plano.pendentes.size, organizar(c, agora).total)
            assertEquals(0, planejar(c, agora).pendentes.size)
        }
        assertTrue(File(download, "novo.jpg").isFile)
        assertTrue(File(download, "c.zip.crdownload").isFile)
        assertFalse(File(download, "sub").exists())
    }

    @Test fun umaOrigemNaoMexeNoOrganizadoDeOutra() {
        val dentro = File(download, "Fotos").apply { mkdirs() }
        arquivo(dentro, "Imagens/pronta.jpg"); arquivo(whats, "w.jpg"); arquivo(download, "a.jpg")
        val c = config(listOf(download, whats), subpastas = true).copy(destinosDasOrigens = mapOf(whats.path to dentro.path))
        assertEquals(2, organizar(c, agora).total)
        assertTrue(File(dentro, "Imagens/pronta.jpg").isFile)
        assertTrue(File(dentro, "Imagens/w.jpg").isFile)
        assertEquals(0, organizar(c, agora).total)
    }

    @Test fun origemDentroDeOutraSegueAsPropriasRegras() {
        val filha = File(download, "Filha").apply { mkdirs() }
        arquivo(filha, "a.jpg"); arquivo(filha, "b.pdf")
        val c = config(listOf(download, filha), subpastas = true).copy(tiposDasOrigens = mapOf(filha.path to listOf("imagens")))
        assertEquals(1, organizar(c, agora).total)
        assertTrue(File(filha, "Imagens/a.jpg").isFile)
        assertTrue(File(filha, "b.pdf").isFile)
    }

    @Test fun nomeRepetidoNaoApagaOOutro() {
        arquivo(download, "Imagens/a.jpg", "velho"); arquivo(download, "a.jpg", "novo")
        organizar(config(), agora)
        assertEquals("velho", File(download, "Imagens/a.jpg").readText())
        assertEquals("novo", File(download, "Imagens/a (1).jpg").readText())
    }

    @Test fun moverNaoEscrevePorCimaDeArquivoQueExiste() {
        val de = arquivo(download, "a.jpg", "novo"); val para = arquivo(whats, "a.jpg", "velho")
        assertFalse(moverArquivo(de, para))
        assertEquals("velho", para.readText()); assertEquals("novo", de.readText())
    }

    @Test fun desfazerDevolveParaOndeEstava() {
        arquivo(download, "a.jpg"); arquivo(download, "sub/b.pdf")
        val c = config(subpastas = true)
        val o = organizar(c, agora)
        val h = Historico().registrar(o)
        val d = devolver(o, c)
        assertEquals(2, d.voltaram.size)
        assertTrue(File(download, "a.jpg").isFile); assertTrue(File(download, "sub/b.pdf").isFile)
        assertFalse(File(download, "Imagens").exists())
        assertTrue(h.desfeita(o.id, d.faltam) { 0 }.organizacoes.isEmpty())
    }

    @Test fun desfazerEncontraArquivoRenomeadoNoApp() {
        arquivo(download, "a.jpg")
        val o = organizar(config(), agora)
        val antigo = File(o.itens[0].arquivos[0].caminho); val novo = File(antigo.parentFile, "z.jpg")
        antigo.renameTo(novo)
        val h = Historico().registrar(o).comCaminhos(mapOf(o.itens[0].arquivos[0].caminho to novo.absolutePath))
        assertEquals(1, devolver(h.organizacoes[0], config()).voltaram.size)
        assertTrue(File(download, "a.jpg").isFile)
        assertNull(h.desfeita(o.id, emptySet()) { 0 }.idDesfazer)
    }
}
