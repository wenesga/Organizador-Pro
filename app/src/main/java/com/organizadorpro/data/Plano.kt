// Decide quais arquivos a organização vai mover e para onde. A contagem da tela e a organização usam esta mesma lista.
package com.organizadorpro.data

import java.io.File

/** Arquivo solto e a categoria para onde ele vai, dentro de [destino]. */
data class Pendente(val arquivo: File, val categoria: String, val destino: File)

/**
 * [recentes]: há arquivo alterado há menos de um minuto, que fica para a próxima vez.
 * [subpastas]: pastas visitadas, que podem ser apagadas se ficarem vazias.
 */
data class Plano(val pendentes: List<Pendente>, val recentes: Boolean, val subpastas: List<File>)

private const val ESPERA_MS = 60_000L
private val EM_ANDAMENTO = listOf(".crdownload", ".part", ".tmp", ".download", ".pending")

fun planejar(c: Configuracao, agora: Long): Plano {
    // Extensões mais longas primeiro, para "prj.xml" ganhar de "xml".
    val regras = c.categorias
        .flatMap { k -> k.extensoes.map { ".${it.trim().trimStart('.').lowercase()}" to k } }
        .filter { it.first.length > 1 }
        .sortedByDescending { it.first.length }
    val fechadas = pastasFechadas(c)
    val pendentes = mutableListOf<Pendente>()
    val subpastas = mutableListOf<File>()
    var recentes = false

    for (caminho in c.origens) {
        val origem = File(caminho)
        if (!origem.isDirectory) continue
        val destino = c.destinoDe(caminho)
        val tipos = c.tiposDe(caminho)
        val arquivos = if (c.incluirSubpastas) {
            origem.walkTopDown().onEnter { d -> d == origem || podeEntrar(d, fechadas).also { if (it) subpastas += d } }
        } else {
            origem.listFiles().orEmpty().asSequence()
        }
        for (arq in arquivos) {
            if (!arq.isFile || ignorar(arq.name)) continue
            val nome = arq.name.lowercase()
            val categoria = regras.firstOrNull { nome.endsWith(it.first) }?.second
            // Origem com tipos escolhidos: o que não é desses tipos fica onde está.
            if (tipos != null && (categoria?.id ?: ID_OUTROS) !in tipos) continue
            if (agora - arq.lastModified() < ESPERA_MS) { recentes = true; continue }
            pendentes += Pendente(arq, categoria?.nome ?: NOME_OUTROS, destino)
        }
    }
    return Plano(pendentes.distinctBy { it.arquivo.absolutePath }, recentes, subpastas)
}

/**
 * Onde a busca nas subpastas não entra: as pastas das categorias de todos os destinos (já organizadas),
 * os próprios destinos e as outras origens (cada uma tem as suas regras).
 */
private fun pastasFechadas(c: Configuracao): Set<String> {
    val nomes = c.categorias.map { it.nome } + NOME_OUTROS
    val destinos = c.origens.map { c.destinoDe(it) }
    return (destinos + destinos.flatMap { d -> nomes.map { File(d, it) } } + c.origens.map(::File)).map(::real).toSet()
}

/** Pastas de figurinhas (como "WhatsApp Stickers") ficam de fora: são webp e iriam para Imagens. */
private fun podeEntrar(d: File, fechadas: Set<String>) =
    !d.name.startsWith(".") && !d.name.endsWith("Stickers") && real(d) !in fechadas

private fun real(f: File): String = runCatching { f.canonicalPath }.getOrDefault(f.absolutePath)

/** Ocultos e downloads em andamento. */
private fun ignorar(nome: String) = nome.startsWith(".") || EM_ANDAMENTO.any { nome.lowercase().endsWith(it) }
