// Histórico das organizações: cada uma é uma entrada, a mais nova primeiro. Só regras e JSON, sem Android.
package com.organizadorpro.data

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** Uma organização que moveu arquivos. As quantidades são o que foi movido na hora e não mudam depois. */
data class Organizacao(val id: String, val quando: Long, val itens: List<ItemResultado>) {
    val total: Int get() = itens.sumOf { it.quantidade }
    val bytes: Long get() = itens.sumOf { it.bytes }
}

/** [conferencia]: hora da última vez que organizou, mesmo sem nada para mover. [idDesfazer]: a organização que o Desfazer devolve. */
data class Historico(
    val organizacoes: List<Organizacao> = emptyList(),
    val conferencia: Long? = null,
    val idDesfazer: String? = null,
)

/** Quantas organizações ficam guardadas. */
const val LIMITE_HISTORICO = 200

/** Quantos nomes por categoria ficam nas organizações antigas; a que dá para desfazer guarda todos. */
const val LIMITE_LISTA = 300

/** Organização que não moveu nada só muda a hora: não cria entrada nem tira o Desfazer. */
fun Historico.registrar(o: Organizacao): Historico {
    if (o.total == 0) return copy(conferencia = o.quando)
    val antigas = organizacoes.map { a -> a.copy(itens = a.itens.map { it.copy(arquivos = it.arquivos.take(LIMITE_LISTA)) }) }
    return Historico((listOf(o) + antigas).take(LIMITE_HISTORICO), o.quando, o.id)
}

/** Desfeita, a organização sai do histórico. Se algum arquivo não voltou, ela fica só com os que [faltam] e continua podendo ser desfeita. */
fun Historico.desfeita(id: String, faltam: Set<String>, bytesDe: (ArquivoMovido) -> Long): Historico {
    if (faltam.isEmpty()) return copy(organizacoes = organizacoes.filter { it.id != id }, idDesfazer = null)
    return copy(
        organizacoes = organizacoes.map { o ->
            if (o.id != id) o else o.copy(
                itens = o.itens.mapNotNull { i ->
                    val restam = i.arquivos.filter { it.caminho in faltam }
                    if (restam.isEmpty()) null else i.copy(quantidade = restam.size, bytes = restam.sumOf(bytesDe), arquivos = restam)
                },
            )
        },
    )
}

/** Arquivos renomeados ou movidos pelo app: [novos] leva do caminho antigo para o atual. */
fun Historico.comCaminhos(novos: Map<String, String>): Historico = copy(
    organizacoes = organizacoes.map { o ->
        o.copy(
            itens = o.itens.map { i ->
                i.copy(arquivos = i.arquivos.map { a ->
                    novos[a.caminho]?.let(::File)?.let { a.copy(nome = it.name, pasta = it.parent.orEmpty()) } ?: a
                })
            },
        )
    },
)

// ---- JSON ----

fun Historico.paraJson(): String = JSONObject().apply {
    conferencia?.let { put("conferencia", it) }
    idDesfazer?.let { put("idDesfazer", it) }
    put("organizacoes", JSONArray().apply {
        organizacoes.forEach { o ->
            put(JSONObject().put("id", o.id).put("quando", o.quando).put("itens", JSONArray().apply {
                o.itens.forEach { i ->
                    put(JSONObject().put("categoria", i.categoria).put("quantidade", i.quantidade).put("bytes", i.bytes)
                        .put("arquivos", JSONArray().apply {
                            i.arquivos.forEach { put(JSONObject().put("nome", it.nome).put("pasta", it.pasta).put("origem", it.origem)) }
                        }))
                }
            }))
        }
    })
}.toString()

fun historicoDeJson(texto: String): Historico = JSONObject(texto).let { j ->
    Historico(
        organizacoes = j.getJSONArray("organizacoes").objetos().map { Organizacao(it.getString("id"), it.getLong("quando"), lerItens(it)) },
        conferencia = if (j.has("conferencia")) j.getLong("conferencia") else null,
        idDesfazer = if (j.has("idDesfazer")) j.getString("idDesfazer") else null,
    )
}

private fun lerItens(o: JSONObject) = o.getJSONArray("itens").objetos().map { i ->
    ItemResultado(
        i.getString("categoria"), i.getInt("quantidade"), i.getLong("bytes"),
        i.optJSONArray("arquivos")?.objetos().orEmpty().map { ArquivoMovido(it.getString("nome"), it.getString("pasta"), it.optString("origem")) },
    )
}

private fun JSONArray.objetos() = (0 until length()).map { getJSONObject(it) }

/**
 * Junta o formato antigo, que guardava só a última organização: o resultado e, à parte,
 * os pares "onde ficou, de onde veio" do Desfazer. [agora] só vale se não houver resultado com a hora.
 */
fun historicoAntigo(resultado: String?, desfazer: String?, agora: Long): Historico {
    val r = resultado?.let { runCatching { JSONObject(it) }.getOrNull() }
    val quando = r?.optLong("quando")?.takeIf { it > 0 }
    val pares = desfazer?.let { t ->
        runCatching { JSONArray(t).let { a -> (0 until a.length()).associate { a.getJSONArray(it).run { getString(0) to getString(1) } } } }.getOrNull()
    }.orEmpty()
    val itens = r?.let { runCatching { lerItens(it) }.getOrNull() }.orEmpty()
        .map { i -> i.copy(arquivos = i.arquivos.map { it.copy(origem = pares[it.caminho].orEmpty()) }) }
    // O resultado guardava no máximo 300 nomes por categoria; o resto só estava nos pares.
    val listados = itens.flatMap { i -> i.arquivos.map { it.caminho } }.toSet()
    val soNosPares = pares.filterKeys { it !in listados }
        .map { (atual, origem) -> File(atual).let { ArquivoMovido(it.name, it.parent.orEmpty(), origem) } }
        .groupBy { File(it.pasta).name }
    val completos = itens.map { i -> i.copy(arquivos = i.arquivos + soNosPares[i.categoria].orEmpty()) } +
        soNosPares.filterKeys { k -> itens.none { it.categoria == k } }.map { (k, l) -> ItemResultado(k, l.size, 0L, l) }
    if (completos.sumOf { it.quantidade } == 0) return Historico(conferencia = quando)
    val o = Organizacao("antiga", quando ?: agora, completos)
    return Historico(listOf(o), quando ?: agora, if (pares.isEmpty()) null else o.id)
}
