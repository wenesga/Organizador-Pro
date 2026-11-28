package com.organizadorpro.ui

import android.graphics.Bitmap
import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.organizadorpro.data.ArquivoMovido
import com.organizadorpro.ui.theme.Espaco
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * Tocador de música do próprio app, só para ouvir rápido e conferir o arquivo.
 * Toca com o app aberto, sem serviço em segundo plano: por isso não sofre com a restrição de bateria
 * que impede alguns tocadores de abrir. Para quando a lista fecha.
 */
object ReprodutorInterno {
    var atual by mutableStateOf<ArquivoMovido?>(null)
        private set
    var tocando by mutableStateOf(false)
        private set
    var posicao by mutableIntStateOf(0)
        private set
    var duracao by mutableIntStateOf(0)
        private set

    private var player: MediaPlayer? = null

    fun tocar(a: ArquivoMovido) {
        if (atual == a && player != null) { alternar(); return }
        parar()
        val mp = MediaPlayer()
        try {
            mp.setAudioAttributes(
                AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build(),
            )
            mp.setDataSource(File(a.pasta, a.nome).absolutePath)
            mp.prepare()
            mp.setOnCompletionListener { tocando = false; posicao = 0; runCatching { it.seekTo(0) } }
            mp.start()
        } catch (e: Exception) {
            mp.release()
            return
        }
        player = mp
        atual = a
        duracao = mp.duration
        posicao = 0
        tocando = true
    }

    fun alternar() {
        val mp = player ?: return
        if (mp.isPlaying) { mp.pause(); tocando = false } else { mp.start(); tocando = true }
    }

    fun buscar(ms: Int) {
        val mp = player ?: return
        mp.seekTo(ms.coerceIn(0, duracao))
        posicao = ms.coerceIn(0, duracao)
    }

    fun atualizar() {
        player?.let { posicao = it.currentPosition }
    }

    fun parar() {
        player?.let { runCatching { it.stop() }; it.release() }
        player = null
        atual = null
        tocando = false
        posicao = 0
        duracao = 0
    }
}

private fun tempo(ms: Int): String {
    val s = ms / 1000
    return "%d:%02d".format(s / 60, s % 60)
}

/** Cartão pequeno com capa, nome, tempo, play/pausa e barra de progresso; só aparece quando há música tocando ou pausada. */
@Composable
fun MiniPlayer(capa: (ArquivoMovido) -> Bitmap?, modifier: Modifier = Modifier) {
    val a = ReprodutorInterno.atual ?: return
    LaunchedEffect(ReprodutorInterno.tocando) {
        while (ReprodutorInterno.tocando) {
            ReprodutorInterno.atualizar()
            delay(250)
        }
    }
    val imagem by produceState<Bitmap?>(null, a) { value = withContext(Dispatchers.IO) { runCatching { capa(a) }.getOrNull() } }
    val forma = RoundedCornerShape(20.dp)
    Surface(
        modifier.fillMaxWidth().padding(horizontal = Espaco.g, vertical = Espaco.m).shadow(6.dp, forma),
        shape = forma,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column {
            Row(Modifier.padding(start = Espaco.m, end = Espaco.m, top = Espaco.m), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceContainerHighest),
                    contentAlignment = Alignment.Center,
                ) {
                    val img = imagem
                    if (img != null) Image(img.asImageBitmap(), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.size(48.dp))
                    else Icon(Icons.Outlined.MusicNote, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column(Modifier.weight(1f).padding(horizontal = Espaco.g)) {
                    Text(
                        a.nome.substringBeforeLast('.', a.nome), style = MaterialTheme.typography.bodyLarge,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        "${tempo(ReprodutorInterno.posicao)} / ${tempo(ReprodutorInterno.duracao)}",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Box(
                    Modifier.size(44.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary).clickable { ReprodutorInterno.alternar() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        if (ReprodutorInterno.tocando) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                        contentDescription = if (ReprodutorInterno.tocando) "Pausar" else "Tocar",
                        tint = MaterialTheme.colorScheme.onPrimary,
                    )
                }
                Box(Modifier.size(44.dp).clip(CircleShape).clickable { ReprodutorInterno.parar() }, contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.Close, contentDescription = "Fechar", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            // Barra de progresso fina: toque ou arraste para ir a outro ponto.
            val fracao = if (ReprodutorInterno.duracao > 0) ReprodutorInterno.posicao.toFloat() / ReprodutorInterno.duracao else 0f
            Box(
                Modifier.fillMaxWidth().height(28.dp)
                    .pointerInput(Unit) {
                        detectTapGestures { p -> ReprodutorInterno.buscar((p.x / size.width * ReprodutorInterno.duracao).toInt()) }
                    }
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures { change, _ ->
                            change.consume()
                            ReprodutorInterno.buscar((change.position.x / size.width * ReprodutorInterno.duracao).toInt())
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Box(Modifier.padding(horizontal = Espaco.g).fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)).background(MaterialTheme.colorScheme.surfaceContainerHighest)) {
                    Box(Modifier.fillMaxWidth(fracao.coerceIn(0f, 1f)).height(4.dp).background(MaterialTheme.colorScheme.primary))
                }
            }
        }
    }
}
