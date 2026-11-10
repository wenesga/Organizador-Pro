package com.organizadorpro.ui.telas

import android.os.Build
import androidx.activity.compose.BackHandler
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.organizadorpro.data.Configuracao
import com.organizadorpro.data.CorDestaque
import com.organizadorpro.data.ModoTema
import com.organizadorpro.ui.OrganizadorViewModel
import com.organizadorpro.ui.theme.Espaco
import com.organizadorpro.ui.theme.amostra

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TelaConfiguracoes(c: Configuracao, vm: OrganizadorViewModel, voltar: () -> Unit) {
    BackHandler(onBack = voltar)
    val cores = CorDestaque.entries.filter { it != CorDestaque.AUTOMATICA || Build.VERSION.SDK_INT >= Build.VERSION_CODES.S }
    // O círculo mostra a cor que o tema usa de verdade, no claro ou no escuro.
    val escuro = when (c.modoTema) {
        ModoTema.ESCURO -> true
        ModoTema.CLARO -> false
        ModoTema.SISTEMA -> isSystemInDarkTheme()
    }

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
            Text("Aparência", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = Espaco.p))
            Card(shape = MaterialTheme.shapes.large) {
                Column(Modifier.fillMaxWidth().padding(Espaco.gg)) {
                    Text("Tema", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(Espaco.g))
                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                        ModoTema.entries.forEachIndexed { i, m ->
                            SegmentedButton(
                                selected = c.modoTema == m,
                                onClick = { vm.definirModoTema(m) },
                                shape = SegmentedButtonDefaults.itemShape(i, ModoTema.entries.size),
                            ) { Text(m.rotulo) }
                        }
                    }
                    Spacer(Modifier.height(Espaco.xg))
                    Text("Cor de destaque", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(Espaco.g))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(Espaco.g), verticalArrangement = Arrangement.spacedBy(Espaco.g)) {
                        cores.forEach { cor ->
                            val marcada = c.corDestaque == cor
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(64.dp)) {
                                Box(
                                    Modifier.size(48.dp).clip(CircleShape)
                                        .then(
                                            if (cor == CorDestaque.AUTOMATICA) Modifier.background(MaterialTheme.colorScheme.surfaceContainerHighest)
                                            else Modifier.background(amostra(cor, escuro)),
                                        )
                                        .then(if (marcada) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier)
                                        .clickable(role = Role.RadioButton) { vm.definirCorDestaque(cor) }
                                        .semantics { contentDescription = cor.rotulo; selected = marcada },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    when {
                                        marcada -> Icon(Icons.Filled.Check, contentDescription = null,
                                            tint = when {
                                                cor == CorDestaque.AUTOMATICA -> MaterialTheme.colorScheme.onSurface
                                                escuro -> Color(0xFF1A1A1A)
                                                else -> Color.White
                                            })
                                        cor == CorDestaque.AUTOMATICA -> Icon(Icons.Outlined.AutoAwesome, contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Spacer(Modifier.height(Espaco.p))
                                Text(cor.rotulo, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}
