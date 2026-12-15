package com.organizadorpro.data

import android.content.Context
import android.media.MediaScannerConnection
import org.json.JSONArray
import java.io.File

/**
 * Move os arquivos soltos de cada pasta de origem para a subpasta da sua categoria.
 * O que não tem categoria vai para [NOME_OUTROS]. Só olha o primeiro nível da pasta.
 */
class Organizador(private val contexto: Context) {

    fun organizar(config: Configuracao): Resultado {
        val contagem = linkedMapOf<String, Pair<Int, Long>>()
        val listas = linkedMapOf<String, MutableList<ArquivoMovido>>()
        val pares = mutableListOf<Pair<String, String>>() // onde ficou, de onde veio
        val movidos = mutableListOf<String>()
        val removidos = mutableListOf<String>()
        // Extensões mais longas primeiro, para "prj.xml" ganhar de "xml".
        val regras = config.categorias
            .flatMap { c -> c.extensoes.map { it.trim().trimStart('.').lowercase() to c.nome } }
            .filter { it.first.isNotEmpty() }
            .sortedByDescending { it.first.length }
        val nomesCategorias = config.categorias.map { it.nome }.toSet() + NOME_OUTROS
        val idPorNome = config.categorias.associate { it.nome to it.id } + (NOME_OUTROS to ID_OUTROS)
        val agora = System.currentTimeMillis()

        for (caminho in config.origens) {
            val origem = File(caminho)
            val destino = config.destinoDe(caminho)
            val tipos = config.tiposDe(caminho)
            if (!origem.isDirectory) continue
            // Pastas das categorias ficam de fora da busca, para não mexer no que já foi organizado.
            val protegidas = nomesCategorias.map { File(destino, it).canonicalPath }.toSet() + destino.canonicalPath
            val subpastas = mutableListOf<File>()
            val arquivos = if (config.incluirSubpastas) {
                origem.walkTopDown()
                    // Pastas de figurinhas (como "WhatsApp Stickers") ficam de fora: são webp e iriam para Imagens.
                    .onEnter { d -> d == origem || (!d.name.startsWith(".") && !d.name.endsWith("Stickers") && d.canonicalPath !in protegidas).also { if (it) subpastas += d } }
                    .filter { it.isFile }
                    .toList()
            } else {
                origem.listFiles()?.toList().orEmpty()
            }
            for (arq in arquivos) {
                if (!arq.isFile || ignorar(arq, agora)) continue
                val nome = arq.name.lowercase()
                val categoria = regras.firstOrNull { nome.endsWith(".${it.first}") }?.second ?: NOME_OUTROS
                // Origem com tipos escolhidos: o que não é desses tipos fica onde está.
                if (tipos != null && idPorNome[categoria] !in tipos) continue
                val pasta = File(destino, categoria).apply { mkdirs() }
                val alvo = livre(File(pasta, arq.name))
                val tamanho = arq.length()
                if (mover(arq, alvo)) {
                    val (q, b) = contagem[categoria] ?: (0 to 0L)
                    contagem[categoria] = (q + 1) to (b + tamanho)
                    pares += alvo.absolutePath to arq.absolutePath
                    listas.getOrPut(categoria) { mutableListOf() }.let {
                        if (it.size < LIMITE_LISTA) it += ArquivoMovido(alvo.name, pasta.absolutePath)
                    }
                    removidos += arq.absolutePath
                    movidos += alvo.absolutePath
                }
            }
            if (config.apagarVazias) {
                // Das mais fundas para as de cima, para a pasta-mãe esvaziar junto.
                subpastas.sortedByDescending { it.absolutePath.length }.forEach { d ->
                    if (d != origem && d.list()?.isEmpty() == true) d.delete()
                }
                nomesCategorias.forEach { n ->
                    val p = File(destino, n)
                    if (p.isDirectory && p.list()?.isEmpty() == true) p.delete()
                }
            }
        }
        if (movidos.isNotEmpty()) {
            MediaScannerConnection.scanFile(contexto, (removidos + movidos).toTypedArray(), null, null)
        }
        gravarDesfazer(pares)
        return Resultado(agora, contagem.map { (k, v) -> ItemResultado(k, v.first, v.second, listas[k].orEmpty()) })
    }

    // ---- Desfazer: guarda de onde cada arquivo veio, só da última organização ----

    private val registro get() = File(contexto.filesDir, "desfazer.json")

    private fun gravarDesfazer(pares: List<Pair<String, String>>) {
        if (pares.isEmpty()) { registro.delete(); return }
        val a = JSONArray()
        pares.forEach { a.put(JSONArray().put(it.first).put(it.second)) }
        registro.writeText(a.toString())
    }

    fun temDesfazer(): Boolean = registro.isFile

    /** Arquivo renomeado na lista: o registro de desfazer passa a apontar para o nome novo. */
    fun renomearNoRegistro(antigo: String, novo: String) {
        val a = runCatching { JSONArray(registro.readText()) }.getOrNull() ?: return
        for (i in 0 until a.length()) {
            val par = a.getJSONArray(i)
            if (par.getString(0) == antigo) par.put(0, novo)
        }
        registro.writeText(a.toString())
    }

    /** Devolve os arquivos da última organização para onde estavam. Retorna quantos voltaram. */
    fun desfazer(config: Configuracao): Int {
        val a = runCatching { JSONArray(registro.readText()) }.getOrNull() ?: return 0
        val nomesCategorias = config.categorias.map { it.nome }.toSet() + NOME_OUTROS
        val tocados = mutableListOf<String>()
        var voltaram = 0
        for (i in a.length() - 1 downTo 0) {
            val par = a.getJSONArray(i)
            val atual = File(par.getString(0))
            if (!atual.isFile) continue
            val volta = File(par.getString(1)).apply { parentFile?.mkdirs() }.let { livre(it) }
            if (mover(atual, volta)) {
                voltaram++
                tocados += atual.absolutePath
                tocados += volta.absolutePath
                // Pasta de categoria que ficou vazia sai junto.
                atual.parentFile?.takeIf { it.name in nomesCategorias && it.list()?.isEmpty() == true }?.delete()
            }
        }
        registro.delete()
        if (tocados.isNotEmpty()) MediaScannerConnection.scanFile(contexto, tocados.toTypedArray(), null, null)
        return voltaram
    }

    /** Ignora ocultos, downloads em andamento e arquivos alterados no último minuto. */
    private fun ignorar(f: File, agora: Long): Boolean {
        val n = f.name.lowercase()
        return n.startsWith(".") ||
            listOf(".crdownload", ".part", ".tmp", ".download", ".pending").any { n.endsWith(it) } ||
            n.startsWith(".pending-") ||
            agora - f.lastModified() < 60_000
    }

    /** "foto.jpg" vira "foto (1).jpg" se já existir. */
    private fun livre(f: File): File {
        if (!f.exists()) return f
        val base = f.nameWithoutExtension
        val ext = f.extension.let { if (it.isEmpty()) "" else ".$it" }
        var i = 1
        while (true) {
            val c = File(f.parentFile, "$base ($i)$ext")
            if (!c.exists()) return c
            i++
        }
    }

    private fun mover(de: File, para: File): Boolean {
        if (de.renameTo(para)) return true
        return runCatching {
            de.copyTo(para)
            if (para.length() == de.length()) de.delete() else { para.delete(); false }
        }.getOrDefault(false)
    }
}

/** Id da categoria do arquivo pela extensão mais longa; sem categoria, [ID_OUTROS]. */
fun Configuracao.idDoTipo(nomeArquivo: String): String {
    val n = nomeArquivo.lowercase()
    return categorias
        .flatMap { c -> c.extensoes.map { it.trim().trimStart('.').lowercase() to c.id } }
        .filter { it.first.isNotEmpty() && n.endsWith(".${it.first}") }
        .maxByOrNull { it.first.length }?.second ?: ID_OUTROS
}
