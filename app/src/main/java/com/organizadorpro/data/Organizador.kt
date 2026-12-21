// Move os arquivos soltos para a pasta da categoria e devolve os de uma organização para o lugar de antes.
package com.organizadorpro.data

import java.io.File
import java.util.UUID

/** O que voltou e o que ainda está na pasta organizada porque não foi possível devolver (caminhos atuais). */
class Devolucao(val voltaram: List<ArquivoMovido>, val faltam: Set<String>, val tocados: List<String>)

/** O que sai daqui é sempre o que de fato foi movido, mesmo que um arquivo ou pasta dê erro no meio. */
fun organizar(c: Configuracao, agora: Long): Organizacao {
    val plano = planejar(c, agora)
    val movidos = linkedMapOf<String, MutableList<Pair<ArquivoMovido, Long>>>()
    for (p in plano.pendentes) {
        val pasta = File(p.destino, p.categoria).apply { mkdirs() }
        val alvo = nomeLivre(File(pasta, p.arquivo.name))
        val bytes = p.arquivo.length()
        if (moverArquivo(p.arquivo, alvo)) {
            movidos.getOrPut(p.categoria) { mutableListOf() } +=
                ArquivoMovido(alvo.name, pasta.absolutePath, p.arquivo.absolutePath) to bytes
        }
    }
    if (c.apagarVazias) apagarVazias(c, plano.subpastas)
    return Organizacao(
        UUID.randomUUID().toString(), agora,
        movidos.map { (categoria, l) -> ItemResultado(categoria, l.size, l.sumOf { it.second }, l.map { it.first }) },
    )
}

private fun apagarVazias(c: Configuracao, subpastas: List<File>) {
    // Das mais fundas para as de cima, para a pasta-mãe esvaziar junto.
    subpastas.sortedByDescending { it.absolutePath.length }.forEach(::apagarSeVazia)
    val nomes = c.categorias.map { it.nome } + NOME_OUTROS
    c.origens.map { c.destinoDe(it) }.distinct().forEach { d -> nomes.forEach { apagarSeVazia(File(d, it)) } }
}

private fun apagarSeVazia(d: File) {
    if (d.isDirectory && d.list()?.isEmpty() == true) d.delete()
}

fun devolver(o: Organizacao, c: Configuracao): Devolucao {
    val nomes = c.categorias.map { it.nome }.toSet() + NOME_OUTROS
    val voltaram = mutableListOf<ArquivoMovido>()
    val faltam = mutableSetOf<String>()
    val tocados = mutableListOf<String>()
    for (a in o.itens.flatMap { it.arquivos }.asReversed()) {
        val atual = File(a.caminho)
        if (a.origem.isEmpty() || !atual.isFile) continue
        val volta = nomeLivre(File(a.origem).apply { parentFile?.mkdirs() })
        if (moverArquivo(atual, volta)) {
            voltaram += a
            tocados += atual.absolutePath
            tocados += volta.absolutePath
            // Pasta de categoria que ficou vazia sai junto.
            atual.parentFile?.takeIf { it.name in nomes }?.let(::apagarSeVazia)
        } else {
            faltam += a.caminho
        }
    }
    return Devolucao(voltaram, faltam, tocados)
}
