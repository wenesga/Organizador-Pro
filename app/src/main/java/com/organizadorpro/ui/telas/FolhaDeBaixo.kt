package com.organizadorpro.ui.telas

// Folha de baixo própria, que sobe de baixo e fecha arrastando.

import androidx.compose.foundation.clickable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Surface
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlin.math.roundToInt
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/**
 * Folha de baixo própria: sobe devagar e desce arrastando, tanto pelo topo quanto pela própria lista quando ela está no começo.
 * O ModalBottomSheet do Material não deixava ajustar a velocidade e brigava com a rolagem.
 */
@Composable
internal fun FolhaDeBaixo(fechar: () -> Unit, conteudo: @Composable (Modifier) -> Unit) {
    val escopo = rememberCoroutineScope()
    val alturaTela = with(LocalDensity.current) { LocalConfiguration.current.screenHeightDp.dp.toPx() }
    var y by remember { mutableFloatStateOf(alturaTela) }
    var altura by remember { mutableFloatStateOf(alturaTela) }

    fun levarPara(alvo: Float, ms: Int, depois: () -> Unit = {}) {
        escopo.launch {
            animate(y, alvo, animationSpec = tween(ms, easing = FastOutSlowInEasing)) { v, _ -> y = v }
            depois()
        }
    }
    fun fecharAnimado() = levarPara(altura, 300) { fechar() }
    fun soltar(velocidade: Float) {
        if (y > altura * 0.3f || velocidade > 1500f) fecharAnimado() else levarPara(0f, 250)
    }
    LaunchedEffect(Unit) { animate(alturaTela, 0f, animationSpec = tween(480, easing = FastOutSlowInEasing)) { v, _ -> y = v } }

    val conexao = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < 0f && y > 0f) {
                    val novo = (y + available.y).coerceAtLeast(0f)
                    val usado = novo - y
                    y = novo
                    return Offset(0f, usado)
                }
                return Offset.Zero
            }
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (available.y > 0f && source == NestedScrollSource.UserInput) {
                    y += available.y
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }
            override suspend fun onPreFling(available: Velocity): Velocity {
                if (y > 0f) { soltar(available.y); return available }
                return Velocity.Zero
            }
        }
    }
    val arrastarTopo = Modifier.draggable(
        state = rememberDraggableState { dy -> y = (y + dy).coerceAtLeast(0f) },
        orientation = Orientation.Vertical,
        onDragStopped = { v -> soltar(v) },
    )

    Dialog(
        onDismissRequest = { fecharAnimado() },
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Box(Modifier.fillMaxSize()) {
            Box(
                Modifier.fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.32f * (1f - (y / altura).coerceIn(0f, 1f))))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { fecharAnimado() },
            )
            Surface(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                    .onSizeChanged { altura = it.height.toFloat().coerceAtLeast(1f) }
                    .offset { IntOffset(0, y.roundToInt()) }
                    .nestedScroll(conexao),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) { Column { conteudo(arrastarTopo) } }
        }
    }
}
