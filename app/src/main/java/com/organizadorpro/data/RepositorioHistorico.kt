// Guarda o histórico das organizações num DataStore próprio e traz o que o formato antigo tinha.
package com.organizadorpro.data

import android.content.Context
import androidx.datastore.core.DataMigration
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import java.io.File

private val CHAVE = stringPreferencesKey("historico")
private val CHAVE_ANTIGA = stringPreferencesKey("resultado")

private val Context.dadosDoHistorico by preferencesDataStore("historico", produceMigrations = { listOf(DoFormatoAntigo(it)) })

class RepositorioHistorico(private val contexto: Context) {

    val historico: Flow<Historico> = contexto.dadosDoHistorico.data.map(::ler).flowOn(Dispatchers.Default)

    suspend fun atual(): Historico = historico.first()

    suspend fun alterar(mudanca: (Historico) -> Historico) {
        contexto.dadosDoHistorico.edit { it[CHAVE] = mudanca(ler(it)).paraJson() }
    }
}

private fun ler(p: Preferences): Historico = p[CHAVE]?.let { runCatching { historicoDeJson(it) }.getOrNull() } ?: Historico()

/** O app guardava só a última organização: o resultado junto da configuração e o Desfazer num arquivo. */
private class DoFormatoAntigo(private val contexto: Context) : DataMigration<Preferences> {
    private val registro get() = File(contexto.filesDir, "desfazer.json")

    override suspend fun shouldMigrate(currentData: Preferences) = CHAVE !in currentData

    override suspend fun migrate(currentData: Preferences): Preferences {
        val pares = registro.takeIf { it.isFile }?.let { runCatching { it.readText() }.getOrNull() }
        val antigo = historicoAntigo(contexto.dados.data.first()[CHAVE_ANTIGA], pares, System.currentTimeMillis())
        return currentData.toMutablePreferences().apply { this[CHAVE] = antigo.paraJson() }
    }

    override suspend fun cleanUp() {
        contexto.dados.edit { it.remove(CHAVE_ANTIGA) }
        registro.delete()
    }
}
