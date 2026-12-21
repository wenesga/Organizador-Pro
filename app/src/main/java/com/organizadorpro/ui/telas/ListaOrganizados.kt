// Moldura da lista de arquivos: título, barra de seleção, barra de ações e caixas. A grade e a lista ficam em arquivos próprios.
package com.organizadorpro.ui.telas

import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.activity.compose.BackHandler
import com.organizadorpro.ui.CaixaDialogo
import com.organizadorpro.ui.TextoDaCaixa
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.material3.Surface
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SelectAll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.organizadorpro.data.ArquivoMovido
import java.io.File
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.organizadorpro.data.ItemResultado
import com.organizadorpro.ui.tamanho
import com.organizadorpro.ui.theme.Espaco

/**
 * Arquivos de um tipo, na folha do Início ou na aba Arquivos, com seleção e ações.
 *
 * Folha por baixo, mas com o arrasto da própria folha desligado: era ele que brigava com a rolagem
 * da lista e fazia tudo tremer. Para fechar, arraste o topo (alça e título) para baixo, toque fora ou use o voltar.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ListaOrganizados(
    item: ItemResultado,
    excluir: (List<ArquivoMovido>) -> Unit,
    renomear: (ArquivoMovido, String) -> Unit,
    copiar: (List<ArquivoMovido>, String) -> Unit = { _, _ -> },
    mover: (List<ArquivoMovido>, String) -> Unit = { _, _ -> },
    fechar: (() -> Unit)?,
    aoMudarSelecao: (Boolean) -> Unit = {},
    /** Na aba (sem folha): entrega a barra de ações para ficar no lugar da barra de abas. */
    aoBarraInferior: ((@Composable () -> Unit)?) -> Unit = {},
    /** Na aba: o cabeçalho (nome, origem, contagem), trocado pela barra de seleção no mesmo quadro. */
    cabecalhoDaAba: (@Composable () -> Unit)? = null,
) {
    val contexto = LocalContext.current
    val selecao = remember { mutableStateOf(setOf<String>()) }
    var selecionados by selecao
    var confirmar by remember { mutableStateOf(false) }
    var renomeando by remember { mutableStateOf<ArquivoMovido?>(null) }
    var informando by remember { mutableStateOf<ArquivoMovido?>(null) }
    var escolhendoDestino by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(selecionados.isNotEmpty()) { aoMudarSelecao(selecionados.isNotEmpty()) }
    val escolhidos = item.arquivos.filter { it.caminho in selecionados }

    // Na aba: a barra de ações sobe para a barra de baixo da tela, no lugar da de abas.
    if (fechar == null) {
        val escolhidosAgora by androidx.compose.runtime.rememberUpdatedState(escolhidos)
        val barraDeAcoes = remember {
            val f: @Composable () -> Unit = {
                BarraInferiorDeAcoes(
                    unico = escolhidosAgora.size == 1,
                    aoCompartilhar = { compartilhar(contexto, escolhidosAgora) },
                    aoCopiar = { escolhendoDestino = "copiar" },
                    aoMover = { escolhendoDestino = "mover" },
                    aoAbrirCom = { abrirCom(contexto, escolhidosAgora.first()) },
                    aoInformar = { informando = escolhidosAgora.first() },
                    aoRenomear = { renomeando = escolhidosAgora.first() },
                    aoExcluir = { confirmar = true },
                )
            }
            f
        }
        val temSelecao = selecionados.isNotEmpty()
        androidx.compose.runtime.DisposableEffect(temSelecao) {
            aoBarraInferior(if (temSelecao) barraDeAcoes else null)
            onDispose { aoBarraInferior(null) }
        }
    }
    // Cartão de imagens ou vídeos vira grade de miniaturas; os outros ficam em lista de nomes.
    val visual = item.arquivos.isNotEmpty() && item.arquivos.count { temMiniatura(it.nome) } * 2 > item.arquivos.size

    val corpo: @Composable (Modifier) -> Unit = { arrastar ->
        androidx.compose.runtime.DisposableEffect(Unit) { onDispose { com.organizadorpro.ui.ReprodutorInterno.parar() } }
        // Voltar com arquivos marcados só desmarca; sair da página fica para o voltar seguinte.
        BackHandler(enabled = selecionados.isNotEmpty()) { selecionados = emptySet() }
        // Lista longa: altura fixa, para a folha não recalcular o tamanho a cada linha que aparece.
        val altura = if (fechar == null) Modifier.fillMaxSize() else if (item.arquivos.size > 6) Modifier.fillMaxHeight(0.9f) else Modifier
        // Na folha, marcar não muda a altura de nada: a altura de antes fica travada, para nada correr por baixo do dedo.
        var alturaSemSelecao by remember { mutableStateOf(0) }
        val travada = fechar != null && selecionados.isNotEmpty() && alturaSemSelecao > 0
        val densidade = LocalDensity.current
        Column(
            Modifier.fillMaxWidth()
                .then(if (travada) Modifier.height(with(densidade) { alturaSemSelecao.toDp() }) else altura)
                .onSizeChanged { if (selecionados.isEmpty()) alturaSemSelecao = it.height }
                .then(if (fechar != null) Modifier.navigationBarsPadding() else Modifier),
        ) {
            Column(
                Modifier.fillMaxWidth().then(arrastar),
            ) {
                if (fechar != null) {
                    Box(Modifier.fillMaxWidth().padding(top = Espaco.g, bottom = Espaco.m), contentAlignment = Alignment.Center) {
                        Box(
                            Modifier.width(32.dp).height(4.dp)
                                .background(MaterialTheme.colorScheme.onSurfaceVariant, RoundedCornerShape(2.dp)),
                        )
                    }
                }
                // Na folha, título e barra de seleção ocupam o mesmo quadro de altura fixa: trocar um pelo outro não empurra a grade.
                Box(
                    if (fechar != null) Modifier.fillMaxWidth().height(64.dp) else Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterStart,
                ) {
                if (escolhidos.isEmpty()) {
                    if (fechar == null) cabecalhoDaAba?.invoke()
                    // Na aba, a contagem e o tamanho ficam no cabeçalho (ao lado do nome da origem); só a folha mostra aqui.
                    if (fechar != null) Column {
                        Text(
                            item.categoria,
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(horizontal = Espaco.xg),
                        )
                        Text(
                            "${item.quantidade} · ${tamanho(item.bytes)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = Espaco.xg, vertical = Espaco.p),
                        )
                    }
                } else {
                    // Barra do topo, no lugar do título: voltar (desmarca), contador e selecionar tudo.
                    Row(
                        (if (fechar == null) Modifier.fillMaxWidth().height(80.dp).padding(start = Espaco.m, end = Espaco.g)
                        else Modifier.fillMaxWidth().padding(start = Espaco.m, end = Espaco.g)),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Espaco.m),
                    ) {
                        IconButton(onClick = { selecionados = emptySet() }) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Cancelar seleção") }
                        Text(
                            if (escolhidos.size == 1) "1 selecionado" else "${escolhidos.size} selecionados",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = { selecionados = item.arquivos.map { it.caminho }.toSet() }) {
                            Icon(Icons.Outlined.SelectAll, contentDescription = "Selecionar todos")
                        }
                    }
                }
                }
            }
            // Grade ou lista, com a barra de ações da folha entrando por cima da parte de baixo (sem empurrar nada).
            // Na folha, o espaço da barra fica sempre reservado no fim da lista: com poucos arquivos, ela não cobre nenhum.
            val margemDaBarra = if (fechar != null) 84.dp else 0.dp
            Box(Modifier.weight(1f, fill = fechar == null || travada)) {
            val preencher = fechar == null || travada
            if (visual) ArquivosEmGrade(item, selecao, preencher, margemDaBarra)
            else ArquivosEmLista(item, selecao, preencher, margemDaBarra)
            // A barra sobe deslizando por cima da lista; a lista ganhou margem embaixo para o último item não ficar escondido.
            if (fechar != null) androidx.compose.animation.AnimatedVisibility(
                visible = selecionados.isNotEmpty(),
                modifier = Modifier.align(Alignment.BottomCenter),
                enter = androidx.compose.animation.slideInVertically(tween(320, easing = FastOutSlowInEasing)) { it },
                exit = androidx.compose.animation.slideOutVertically(tween(220, easing = FastOutSlowInEasing)) { it },
            ) {
                Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 8.dp) {
                    BarraDeAcoes(
                        unico = escolhidos.size == 1,
                        aoCompartilhar = { compartilhar(contexto, escolhidos) },
                        aoCopiar = { escolhendoDestino = "copiar" },
                        aoMover = { escolhendoDestino = "mover" },
                        aoAbrirCom = { abrirCom(contexto, escolhidos.first()) },
                        aoInformar = { informando = escolhidos.first() },
                        aoRenomear = { renomeando = escolhidos.first() },
                        aoExcluir = { confirmar = true },
                    )
                }
            }
            }
            com.organizadorpro.ui.MiniPlayer(capa = { x -> capaDoAudio(File(x.pasta, x.nome)) })
        }
    }
    if (fechar != null) FolhaDeBaixo(fechar, corpo) else corpo(Modifier)
    informando?.let { a -> DialogoInformacoes(a) { informando = null } }
    escolhendoDestino?.let { modo ->
        SeletorPasta(
            titulo = if (modo == "copiar") "Copiar para" else "Mover para",
            fechar = { escolhendoDestino = null },
            criar = true,
        ) { destino ->
            if (modo == "copiar") copiar(escolhidos, destino) else mover(escolhidos, destino)
            selecionados = emptySet()
            escolhendoDestino = null
        }
    }
    renomeando?.let { a ->
        DialogoRenomear(a, item.arquivos.map { it.nome }.toSet() - a.nome, { renomeando = null }) { novo ->
            renomear(a, novo)
            selecionados = emptySet()
            renomeando = null
        }
    }
    if (confirmar) CaixaDialogo(
        titulo = "Excluir?",
        aoFechar = { confirmar = false },
        textoAcao = "Excluir",
        destrutivo = true,
        aoConfirmar = {
            excluir(escolhidos)
            selecionados = emptySet()
            confirmar = false
        },
    ) {
        TextoDaCaixa(if (escolhidos.size == 1) "Excluir este arquivo?" else "Excluir ${escolhidos.size} arquivos?")
    }
}
