// Tela Início: cartão principal, pastas organizadas, organização automática e atividade recente.
package com.organizadorpro.ui.telas

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.organizadorpro.data.Configuracao
import com.organizadorpro.data.EstadoDoDisco
import com.organizadorpro.data.Historico
import com.organizadorpro.data.OrigemOrganizada
import com.organizadorpro.ui.CaixaDialogo
import com.organizadorpro.ui.ICONE_OUTROS
import com.organizadorpro.ui.IconeCategoria
import com.organizadorpro.ui.OrganizadorViewModel
import com.organizadorpro.ui.icone
import com.organizadorpro.ui.tamanho
import com.organizadorpro.ui.theme.Espaco
import com.organizadorpro.ui.theme.corCategoria
import com.wenes.tema.CartaoPadrao

@Composable
fun TelaInicio(
    c: Configuracao,
    historico: Historico,
    disco: EstadoDoDisco?,
    permissao: Boolean,
    organizando: Boolean,
    vm: OrganizadorViewModel,
    verArquivos: () -> Unit,
    abrirConfig: () -> Unit,
) {
    var escolherHora by rememberSaveable { mutableStateOf(false) }
    val origens = disco?.origens.orEmpty()

    LazyVerticalGrid(
        columns = GridCells.Adaptive(150.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(Espaco.gg),
        horizontalArrangement = Arrangement.spacedBy(Espaco.m),
        verticalArrangement = Arrangement.spacedBy(Espaco.m),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Organizador", style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.weight(1f).padding(vertical = Espaco.m))
                androidx.compose.material3.IconButton(onClick = abrirConfig) {
                    Icon(androidx.compose.material.icons.Icons.Outlined.Settings, contentDescription = "Configurações")
                }
            }
        }
        if (!permissao) item(span = { GridItemSpan(maxLineSpan) }) { CartaoPermissao() }
        item(span = { GridItemSpan(maxLineSpan) }) {
            CartaoResumo(c, disco, historico.conferencia, permissao, organizando, vm::organizar, historico.idDesfazer?.let { id -> { vm.desfazer(id) } })
        }
        item(span = { GridItemSpan(maxLineSpan) }) { ResumoPorTipo(origens, vm, verArquivos) }
        item(span = { GridItemSpan(maxLineSpan) }) {
            CartaoPadrao {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = Espaco.gg, vertical = Espaco.g),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(Espaco.g))
                    Column(Modifier.weight(1f)) {
                        Text("Automático", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Todo dia às %02d:%02d".format(c.hora, c.minuto),
                            style = MaterialTheme.typography.bodyMedium,
                            color = com.wenes.tema.textoDestaque(),
                            modifier = Modifier.clickable { escolherHora = true }.padding(top = 2.dp),
                        )
                    }
                    Switch(checked = c.automatico, onCheckedChange = vm::definirAutomatico, colors = com.wenes.tema.corInterruptor())
                }
            }
        }
        if (historico.organizacoes.isNotEmpty()) item(span = { GridItemSpan(maxLineSpan) }) {
            AtividadeRecente(historico.organizacoes, c, disco?.versao, vm)
        }
    }

    if (escolherHora) DialogoHora(c.hora, c.minuto, { escolherHora = false }) { h, m ->
        vm.definirHorario(h, m)
        escolherHora = false
    }
}

internal fun plural(n: Int) = if (n == 1) "1 arquivo" else "$n arquivos"

/** As pastas que já têm arquivos organizados, as mesmas da aba Arquivos, em cartões que rolam de lado. */
@Composable
private fun ResumoPorTipo(origens: List<OrigemOrganizada>, vm: OrganizadorViewModel, verArquivos: () -> Unit) {
    if (origens.isEmpty()) return
    Column {
        Row(Modifier.fillMaxWidth().padding(horizontal = Espaco.p), verticalAlignment = Alignment.CenterVertically) {
            Text("Organizados", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
            Text("Ver tudo", style = MaterialTheme.typography.labelLarge, color = com.wenes.tema.textoDestaque(),
                modifier = Modifier.clickable(onClick = verArquivos).padding(vertical = Espaco.p))
        }
        Spacer(Modifier.height(Espaco.m))
        val rolagem = androidx.compose.foundation.lazy.rememberLazyListState()
        val prender = remember(rolagem) { prenderNaFileira { rolagem.canScrollForward || rolagem.canScrollBackward } }
        androidx.compose.foundation.lazy.LazyRow(
            modifier = Modifier.nestedScroll(prender),
            state = rolagem,
            horizontalArrangement = Arrangement.spacedBy(Espaco.m),
        ) {
            items(items = origens, key = { it.caminho }) { o ->
                val (fundo, destaque) = corCategoria(origens.indexOf(o))
                CartaoPadrao(modifier = Modifier.width(132.dp), aoTocar = { vm.abrirOrigem.value = o.caminho; verArquivos() }) {
                    Column(Modifier.fillMaxWidth().padding(vertical = Espaco.g, horizontal = Espaco.m), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(40.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp)).background(fundo), contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Folder, contentDescription = null, tint = destaque)
                        }
                        Spacer(Modifier.height(Espaco.m))
                        Text("${o.quantidade}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                        Text(o.tituloCurto, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(tamanho(o.pastas.sumOf { it.bytes }), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        // Os tipos que há dentro da pasta, em ícones pequenos.
                        Spacer(Modifier.height(Espaco.m))
                        Row(horizontalArrangement = Arrangement.spacedBy(Espaco.p)) {
                            o.pastas.take(4).forEach { t ->
                                val (_, cor) = corCategoria(t.cor)
                                if (t.icone == null) Icon(ICONE_OUTROS, contentDescription = null, tint = cor, modifier = Modifier.size(16.dp))
                                else IconeCategoria(t.icone, cor, Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

/** O que sobra do arraste nas pontas da fileira fica nela, para não trocar de aba. Sem o que rolar, o arraste passa. */
private fun prenderNaFileira(rola: () -> Boolean) = object : NestedScrollConnection {
    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource) =
        if (rola()) Offset(available.x, 0f) else Offset.Zero

    override suspend fun onPostFling(consumed: Velocity, available: Velocity) =
        if (rola()) Velocity(available.x, 0f) else Velocity.Zero
}

@Composable
fun CartaoPermissao() {
    val contexto = LocalContext.current
    CartaoPadrao(cor = MaterialTheme.colorScheme.errorContainer) {
        Row(Modifier.padding(Espaco.gg), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
            Spacer(Modifier.width(Espaco.g))
            Text(
                "Acesso aos arquivos desligado",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = {
                contexto.startActivity(
                    Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Uri.parse("package:${contexto.packageName}")),
                )
            }) { Text("Permitir") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DialogoHora(hora: Int, minuto: Int, fechar: () -> Unit, ok: (Int, Int) -> Unit) {
    val estado = rememberTimePickerState(hora, minuto, is24Hour = true)
    CaixaDialogo(
        titulo = "Horário",
        aoFechar = fechar,
        textoAcao = "OK",
        aoConfirmar = { ok(estado.hour, estado.minute) },
    ) { TimePicker(estado) }
}
