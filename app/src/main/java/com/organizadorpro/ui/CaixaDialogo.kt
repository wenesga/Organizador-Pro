package com.organizadorpro.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animate
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import kotlin.math.roundToInt
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.organizadorpro.ui.theme.Espaco
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Caixa de diálogo do app: um cartão que sobe de baixo, com título e texto centralizados e dois botões
 * em pílula lado a lado (Cancelar e a ação). Substitui o AlertDialog do Material em todas as telas.
 *
 * [destrutivo] pinta a ação de vermelho. A ação roda na hora; só o fechar por Cancelar, toque fora ou voltar
 * tem animação de saída.
 */
@Composable
fun CaixaDialogo(
    titulo: String,
    aoFechar: () -> Unit,
    textoAcao: String,
    aoConfirmar: () -> Unit,
    acaoHabilitada: Boolean = true,
    destrutivo: Boolean = false,
    textoCancelar: String = "Cancelar",
    mostrarCancelar: Boolean = true,
    conteudo: @Composable ColumnScope.() -> Unit,
) {
    val escopo = rememberCoroutineScope()
    var visivel by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visivel = true }
    fun fechar() {
        visivel = false
        escopo.launch { delay(220); aoFechar() }
    }
    // Arrastar o cartão para baixo fecha: passou de 30% da altura ou soltou com velocidade; senão volta. A lista rola primeiro.
    var arrasto by remember { mutableFloatStateOf(0f) }
    var altura by remember { mutableFloatStateOf(1f) }
    fun levarPara(alvo: Float, ms: Int, depois: () -> Unit = {}) {
        escopo.launch {
            animate(arrasto, alvo, animationSpec = tween(ms, easing = FastOutSlowInEasing)) { v, _ -> arrasto = v }
            depois()
        }
    }
    fun soltar(velocidade: Float) {
        if (arrasto > altura * 0.3f || velocidade > 1500f) levarPara(altura, 200) { aoFechar() } else levarPara(0f, 220)
    }
    val conexao = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < 0f && arrasto > 0f) {
                    val novo = (arrasto + available.y).coerceAtLeast(0f)
                    val usado = novo - arrasto
                    arrasto = novo
                    return Offset(0f, usado)
                }
                return Offset.Zero
            }
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (available.y > 0f && source == NestedScrollSource.UserInput) {
                    arrasto += available.y
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }
            override suspend fun onPreFling(available: Velocity): Velocity {
                if (arrasto > 0f) { soltar(available.y); return available }
                return Velocity.Zero
            }
        }
    }
    val veuBase by animateFloatAsState(if (visivel) 0.5f else 0f, tween(260), label = "veu")
    val veu = veuBase * (1f - (arrasto / altura).coerceIn(0f, 1f))

    Dialog(
        onDismissRequest = { fechar() },
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Box(Modifier.fillMaxSize()) {
            Box(
                Modifier.fillMaxSize().background(Color.Black.copy(alpha = veu))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { fechar() },
            )
            AnimatedVisibility(
                visible = visivel,
                modifier = Modifier.align(Alignment.BottomCenter),
                enter = slideInVertically(tween(320, easing = FastOutSlowInEasing)) { it } + fadeIn(tween(200)),
                exit = slideOutVertically(tween(220, easing = FastOutSlowInEasing)) { it } + fadeOut(tween(180)),
            ) {
                Surface(
                    Modifier.fillMaxWidth().navigationBarsPadding().imePadding().padding(horizontal = Espaco.g, vertical = Espaco.g)
                        .onSizeChanged { altura = it.height.toFloat().coerceAtLeast(1f) }
                        .offset { IntOffset(0, arrasto.roundToInt()) }
                        .nestedScroll(conexao)
                        .draggable(
                            state = rememberDraggableState { dy -> arrasto = (arrasto + dy).coerceAtLeast(0f) },
                            orientation = Orientation.Vertical,
                            onDragStopped = { v -> soltar(v) },
                        )
                        .shadow(6.dp, RoundedCornerShape(28.dp)),
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                ) {
                    Column(Modifier.padding(start = Espaco.gg, end = Espaco.gg, bottom = Espaco.gg), horizontalAlignment = Alignment.CenterHorizontally) {
                        // Alça: mostra que a caixa fecha arrastando para baixo.
                        Box(Modifier.padding(top = Espaco.g, bottom = Espaco.p).width(32.dp).height(4.dp).background(MaterialTheme.colorScheme.onSurfaceVariant, RoundedCornerShape(2.dp)))
                        Text(
                            titulo, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(top = Espaco.m, bottom = Espaco.g),
                        )
                        conteudo()
                        Row(Modifier.fillMaxWidth().padding(top = Espaco.gg), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(Espaco.g)) {
                            if (mostrarCancelar) Pilula(textoCancelar, MaterialTheme.colorScheme.onSurface, true, Modifier.weight(1f)) { fechar() }
                            // Ação normal: botão preenchido na cor de destaque. Destrutiva: cinza com texto vermelho.
                            Pilula(
                                textoAcao,
                                MaterialTheme.colorScheme.onPrimary,
                                acaoHabilitada, Modifier.weight(1f),
                                preenchida = acaoHabilitada,
                            ) { aoConfirmar() }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Pilula(texto: String, cor: Color, habilitado: Boolean, modifier: Modifier, preenchida: Boolean = false, destrutiva: Boolean = false, aoTocar: () -> Unit) {
    Box(
        modifier.height(52.dp)
            .background(
                when {
                    preenchida -> MaterialTheme.colorScheme.primary
                    destrutiva -> MaterialTheme.colorScheme.error.copy(alpha = 0.16f)
                    else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                },
                RoundedCornerShape(26.dp),
            )
            .then(if (habilitado) Modifier.clickable { aoTocar() } else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            texto, style = MaterialTheme.typography.titleMedium,
            color = if (habilitado) cor else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
            maxLines = 1,
        )
    }
}

/** Texto de apoio padrão das caixas: centralizado e em cor suave. */
@Composable
fun TextoDaCaixa(texto: String) {
    Text(
        texto, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.fillMaxWidth(),
    )
}
