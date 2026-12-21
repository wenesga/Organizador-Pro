// O que está no disco agora: arquivos soltos por organizar e o conteúdo das pastas organizadas.
package com.organizadorpro.data

import java.io.File

/** Pasta onde o Organizador guarda um tipo de arquivo (Imagens, Vídeos...), com o que há nela hoje. */
data class PastaOrganizada(val nome: String, val caminho: String, val quantidade: Int, val bytes: Long, val icone: String?, val cor: Int)

/** Pasta de origem (Download, DCIM...) com as pastas organizadas que ficaram dentro do destino dela. */
data class OrigemOrganizada(val titulo: String, val caminho: String, val pastas: List<PastaOrganizada>) {
    val quantidade: Int get() = pastas.sumOf { it.quantidade }

    /** Nome sem o parêntese: "Imagens (DCIM)" vira "Imagens". */
    val tituloCurto: String get() = titulo.substringBefore(" (")
}

/** Retrato do disco para as telas. [versao] muda a cada leitura, para a lista de uma pasta aberta recarregar. */
data class EstadoDoDisco(val versao: Long, val soltos: Int, val recentes: Boolean, val origens: List<OrigemOrganizada>) {
    val organizados: Int get() = origens.sumOf { it.quantidade }

    /** Pastas do mesmo tipo de todos os destinos, somadas numa só, da maior para a menor. */
    val porTipo: List<PastaOrganizada> get() = origens.flatMap { it.pastas }.groupBy { it.nome }.values
        .map { l -> l.first().copy(quantidade = l.sumOf { it.quantidade }, bytes = l.sumOf { it.bytes }) }
        .sortedByDescending { it.quantidade }
}

fun lerDisco(c: Configuracao, versao: Long): EstadoDoDisco =
    planejar(c, System.currentTimeMillis()).let { EstadoDoDisco(versao, it.pendentes.size, it.recentes, origensOrganizadas(c)) }

/** Nome amigável das pastas de sempre do Android, com o nome real entre parênteses. */
fun tituloDaOrigem(caminho: String): String {
    val nome = File(caminho).name
    return when (nome) {
        "Download" -> "Download"
        "DCIM" -> "Imagens (DCIM)"
        "Pictures" -> "Imagens (Pictures)"
        "Movies" -> "Vídeos (Movies)"
        "Documents" -> "Documentos (Documents)"
        "Music" -> "Músicas (Music)"
        else -> nome
    }
}

/**
 * O que está em disco agora nas pastas organizadas, uma entrada por pasta de destino. Origens que guardam no mesmo
 * destino (WhatsApp indo para Download, por exemplo) aparecem juntas, sem repetir os mesmos arquivos.
 */
fun origensOrganizadas(c: Configuracao): List<OrigemOrganizada> {
    val nomes = c.categorias.map { it.nome } + NOME_OUTROS
    return c.origens.map { it to c.destinoDe(it) }.distinctBy { it.second.absolutePath }.mapNotNull { (origem, destino) ->
        val pastas = nomes.mapNotNull { nome ->
            val pasta = File(destino, nome)
            val arquivos = pasta.listFiles()?.filter { it.isFile }.orEmpty()
            if (arquivos.isEmpty()) null else {
                val cat = c.categorias.firstOrNull { it.nome == nome }
                PastaOrganizada(nome, pasta.absolutePath, arquivos.size, arquivos.sumOf { it.length() }, cat?.icone, cat?.cor ?: -1)
            }
        }
        if (pastas.isEmpty()) null else OrigemOrganizada(tituloDaOrigem(destino.path), origem, pastas)
    }
}

fun arquivosDaPasta(caminho: String): List<ArquivoMovido> =
    File(caminho).listFiles()?.filter { it.isFile }?.sortedBy { it.name.lowercase() }
        ?.map { ArquivoMovido(it.name, it.parent ?: caminho) }.orEmpty()
