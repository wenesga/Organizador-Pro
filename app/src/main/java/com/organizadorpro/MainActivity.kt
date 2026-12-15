package com.organizadorpro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.organizadorpro.data.CorDestaque
import com.organizadorpro.data.ModoTema
import com.organizadorpro.ui.App
import com.organizadorpro.ui.OrganizadorViewModel
import com.organizadorpro.ui.theme.TemaOrganizador

class MainActivity : ComponentActivity() {
    private val vm: OrganizadorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val config by vm.config.collectAsStateWithLifecycle()
            TemaOrganizador(
                modo = config?.modoTema ?: ModoTema.SISTEMA,
                cor = config?.corDestaque ?: CorDestaque.AZUL_ACO,
                cheia = config?.corCheia ?: true,
                fundo = config?.fundoEscuro ?: com.organizadorpro.data.FundoEscuro.MARINHO,
            ) { App(vm) }
        }
    }
}
