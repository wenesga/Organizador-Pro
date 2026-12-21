// Guarda a configuração do app e lê as versões antigas dela.
package com.organizadorpro.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

internal val Context.dados by preferencesDataStore("organizador")

/** Guarda a configuração em JSON no DataStore. */
class Repositorio(private val contexto: Context) {

    private val chaveConfig = stringPreferencesKey("config")

    val configuracao: Flow<Configuracao> = contexto.dados.data.map { p ->
        p[chaveConfig]?.let(::lerConfig) ?: configuracaoPadrao()
    }

    suspend fun config(): Configuracao = configuracao.first()

    /** Aplica a mudança e devolve a configuração de antes e a de depois. */
    suspend fun alterar(mudanca: (Configuracao) -> Configuracao): Pair<Configuracao, Configuracao> {
        var antes = configuracaoPadrao()
        var depois = antes
        contexto.dados.edit { p ->
            antes = p[chaveConfig]?.let(::lerConfig) ?: configuracaoPadrao()
            depois = mudanca(antes)
            p[chaveConfig] = gravarConfig(depois)
        }
        return antes to depois
    }

    suspend fun exportar(): String = gravarConfig(config())

    /** Lê o texto de um backup e o aplica; devolve falso se o texto não for válido. */
    suspend fun importar(texto: String): Boolean {
        val nova = lerConfig(texto) ?: return false
        alterar { nova }
        return true
    }

    private fun gravarConfig(c: Configuracao): String = JSONObject().apply {
        put("categorias", JSONArray().apply {
            c.categorias.forEach { k ->
                put(JSONObject().apply {
                    put("id", k.id); put("nome", k.nome); put("icone", k.icone); put("cor", k.cor)
                    put("extensoes", JSONArray(k.extensoes))
                })
            }
        })
        put("origens", JSONArray(c.origens))
        put("destino", c.destino)
        put("destinosDasOrigens", JSONObject(c.destinosDasOrigens))
        put("tiposDasOrigens", JSONObject().apply { c.tiposDasOrigens.forEach { (o, t) -> put(o, JSONArray(t)) } })
        put("automatico", c.automatico)
        put("hora", c.hora); put("minuto", c.minuto)
        put("apagarVazias", c.apagarVazias); put("notificar", c.notificar); put("incluirSubpastas", c.incluirSubpastas)
        put("modoTema", c.modoTema.name); put("corDestaque", c.corDestaque.name); put("fundoEscuro", c.fundoEscuro.name); put("corCheia", c.corCheia)
    }.toString()

    private fun lerConfig(texto: String): Configuracao? = runCatching {
        val j = JSONObject(texto)
        val cats = j.getJSONArray("categorias").let { a ->
            (0 until a.length()).map { i ->
                val k = a.getJSONObject(i)
                Categoria(k.getString("id"), k.getString("nome"), k.getJSONArray("extensoes").strings(), k.getString("icone"), k.getInt("cor"))
            }
        }
        Configuracao(
            categorias = cats,
            origens = j.getJSONArray("origens").strings(),
            // O destino geral saiu da tela: quem tinha um passa a ter esse destino em cada pasta que ainda não tinha o seu.
            destino = "",
            destinosDasOrigens = j.getJSONArray("origens").strings().let { origens ->
                val geral = j.optString("destino")
                val proprios = j.optJSONObject("destinosDasOrigens")?.let { o -> o.keys().asSequence().associateWith { o.getString(it) } }.orEmpty()
                (if (geral.isBlank()) emptyMap() else origens.associateWith { geral }) + proprios
            },
            tiposDasOrigens = j.optJSONObject("tiposDasOrigens")?.let { o -> o.keys().asSequence().associateWith { o.getJSONArray(it).strings() } }.orEmpty(),
            automatico = j.optBoolean("automatico"),
            hora = j.optInt("hora", 6), minuto = j.optInt("minuto"),
            apagarVazias = j.optBoolean("apagarVazias", true), notificar = j.optBoolean("notificar", true),
            incluirSubpastas = j.optBoolean("incluirSubpastas"),
            modoTema = runCatching { ModoTema.valueOf(j.optString("modoTema")) }.getOrDefault(ModoTema.SISTEMA),
            corDestaque = j.optString("corDestaque").let { nome ->
                val atual = when (nome) { "AMBAR", "LARANJA" -> "MARROM"; "VERMELHO" -> "VINHO"; "VERDE" -> "SALVIA"; "ROXO", "INDIGO" -> "AZUL"; "CIANO" -> "TURQUESA"; else -> nome }
                runCatching { CorDestaque.valueOf(atual) }.getOrDefault(CorDestaque.AZUL_ACO)
            },
            corCheia = j.optBoolean("corCheia", true),
            fundoEscuro = runCatching { FundoEscuro.valueOf(j.optString("fundoEscuro").let { if (it == "ARDOSIA") "PETROLEO" else it }) }.getOrDefault(FundoEscuro.MARINHO),
        )
    }.getOrNull()

    private fun JSONArray.strings() = (0 until length()).map { getString(it) }
}
