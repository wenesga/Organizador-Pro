package com.organizadorpro.ui.telas

import com.wenes.tema.relevoBotao
import com.wenes.tema.relevoCartao
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.organizadorpro.data.Configuracao
import com.organizadorpro.data.CorDestaque
import com.organizadorpro.data.FundoEscuro
import com.organizadorpro.data.ModoTema
import com.organizadorpro.ui.OrganizadorViewModel
import com.organizadorpro.ui.theme.Espaco
import com.wenes.tema.amostraDe

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TelaConfiguracoes(c: Configuracao, vm: OrganizadorViewModel, voltar: () -> Unit) {
    BackHandler(onBack = voltar)
    val cores = CorDestaque.disponiveis().filter { it != CorDestaque.AUTOMATICA || Build.VERSION.SDK_INT >= Build.VERSION_CODES.S }
    // O círculo mostra a cor que o tema usa de verdade, no claro ou no escuro.
    val escuro = when (c.modoTema) {
        ModoTema.ESCURO -> true
        ModoTema.CLARO -> false
        ModoTema.SISTEMA -> isSystemInDarkTheme()
    }
    val contexto = LocalContext.current
    val sobre = if (escuro) Color.White else Color(0xFF1A1A1A)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Configurações") },
                navigationIcon = {
                    IconButton(onClick = voltar) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Voltar") }
                },
            )
        },
    ) { margens ->
        Column(
            Modifier.fillMaxSize().padding(margens).verticalScroll(rememberScrollState()).padding(Espaco.gg),
            verticalArrangement = Arrangement.spacedBy(Espaco.m),
        ) {
            Text("Tema", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(start = Espaco.p))
            Card(
                shape = MaterialTheme.shapes.large,
                elevation = androidx.compose.material3.CardDefaults.cardElevation(0.dp),
                colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh), modifier = Modifier.relevoCartao(MaterialTheme.shapes.large)) {
                Column(Modifier.fillMaxWidth().padding(Espaco.gg)) {
                    com.organizadorpro.ui.Segmentado(ModoTema.entries.map { it to it.rotulo }, c.modoTema) { vm.definirModoTema(it) }
                    // Uma linha antes de cada bloco: o "Fundo escuro" só existe no tema escuro, então no claro fica uma linha só.
                    if (escuro) {
                        Spacer(Modifier.height(Espaco.g))
                        com.organizadorpro.ui.Divisor()
                        Spacer(Modifier.height(Espaco.g))
                        Text("Fundo escuro · " + c.fundoEscuro.rotulo, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(Espaco.m))
                        androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
                        val lado = tamanhoBolinha(maxWidth, FundoEscuro.entries.size)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            FundoEscuro.entries.forEach { f ->
                                val marcado = c.fundoEscuro == f
                                Box(
                                    Modifier.size(lado).clip(CircleShape).background(com.wenes.tema.amostraDoFundo(f))
                                        .border(if (marcado) 3.dp else 1.dp,
                                            if (marcado) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
                                            CircleShape)
                                        .clickable(role = Role.RadioButton) { vm.definirFundoEscuro(f) }
                                        .semantics { contentDescription = f.rotulo; selected = marcado },
                                )
                            }
                        }
                        }
                    }
                    Spacer(Modifier.height(Espaco.g))
                    com.organizadorpro.ui.Divisor()
                    Spacer(Modifier.height(Espaco.g))
                    Text("Destaque · " + c.corDestaque.rotulo, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(Espaco.m))
                    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val lado = tamanhoBolinha(maxWidth, cores.size)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        cores.forEach { cor ->
                            val marcada = c.corDestaque == cor
                            Box(
                                Modifier.size(lado).clip(CircleShape)
                                    .background(amostraDe(cor, escuro, contexto, c.corCheia))
                                    .then(if (marcada) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier)
                                    .clickable(role = Role.RadioButton) { vm.definirCorDestaque(cor) }
                                    .semantics { contentDescription = cor.rotulo; selected = marcada },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (cor == CorDestaque.AUTOMATICA) Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = sobre)
                            }
                        }
                    }
                    }
                    Spacer(Modifier.height(Espaco.g))
                    com.organizadorpro.ui.Segmentado(com.wenes.tema.EstilosDeCor, c.corCheia) { vm.definirCorCheia(it) }
                }
            }
            Text("Backup", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(start = Espaco.p, top = Espaco.m))
            val exportar = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { u ->
                u?.let(vm::exportar)
            }
            val importar = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { u ->
                u?.let(vm::importar)
            }
            // Os dois lado a lado num cartão, com o botão do Lê Pra Mim: retângulo de cantos pequenos (8 dp), com ícone e texto.
            Card(
                shape = MaterialTheme.shapes.large,
                elevation = androidx.compose.material3.CardDefaults.cardElevation(0.dp),
                colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh), modifier = Modifier.relevoCartao(MaterialTheme.shapes.large)) {
                Row(Modifier.fillMaxWidth().padding(Espaco.gg), horizontalArrangement = Arrangement.spacedBy(Espaco.g)) {
                    androidx.compose.material3.Button(
                        onClick = { exportar.launch("organizador-pro.json") },
                        modifier = Modifier.weight(1f).height(48.dp).relevoBotao(androidx.compose.foundation.shape.RoundedCornerShape(8.dp)),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = Espaco.g),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
                        colors = com.wenes.tema.corBotao()) {
                        Icon(androidx.compose.material.icons.Icons.Outlined.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(Espaco.m))
                        Text("Backup", maxLines = 1)
                    }
                    androidx.compose.material3.Button(
                        onClick = { importar.launch(arrayOf("application/json", "text/*", "application/octet-stream")) },
                        modifier = Modifier.weight(1f).height(48.dp).relevoBotao(androidx.compose.foundation.shape.RoundedCornerShape(8.dp)),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = Espaco.g),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        )) {
                        Icon(androidx.compose.material.icons.Icons.Outlined.History, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(Espaco.m))
                        Text("Restaurar", maxLines = 1)
                    }
                }
            }
        }
    }
}

/** Bolinha de 40 dp; com muitas cores, encolhe para caber na linha com folga mínima de 6 dp. */
private fun tamanhoBolinha(largura: androidx.compose.ui.unit.Dp, quantidade: Int) =
    minOf(40.dp, (largura - 6.dp * (quantidade - 1)) / quantidade)
