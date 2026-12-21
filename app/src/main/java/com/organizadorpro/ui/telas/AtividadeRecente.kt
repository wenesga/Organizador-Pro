// Atividade recente: o histórico das organizações, a mais nova primeiro. Cada uma abre os tipos que moveu.
package com.organizadorpro.ui.telas

import android.text.format.DateUtils
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.organizadorpro.data.Configuracao
import com.organizadorpro.data.ItemResultado
import com.organizadorpro.data.Organizacao
import com.organizadorpro.ui.Divisor
import com.organizadorpro.ui.ICONE_OUTROS
import com.organizadorpro.ui.IconeCategoria
import com.organizadorpro.ui.OrganizadorViewModel
import com.organizadorpro.ui.tamanho
import com.organizadorpro.ui.theme.COR_OUTROS
import com.organizadorpro.ui.theme.Espaco
import com.organizadorpro.ui.theme.corCategoria
import com.wenes.tema.CartaoPadrao
import com.wenes.tema.textoDestaque
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** Quantas organizações aparecem no Início; as outras ficam em Ver tudo. */
private const val NO_INICIO = 5

/** [versaoDoDisco] muda quando os arquivos mudam: a lista mostra só os que ainda existem. */
@Composable
internal fun AtividadeRecente(organizacoes: List<Organizacao>, c: Configuracao, versaoDoDisco: Long?, vm: OrganizadorViewModel) {
    // Organização e categoria da lista de arquivos aberta.
    var organizacaoSel by rememberSaveable { mutableStateOf<String?>(null) }
    var categoriaSel by rememberSaveable { mutableStateOf<String?>(null) }
    var vendoTudo by rememberSaveable { mutableStateOf(false) }
    val abrir = { o: Organizacao, i: ItemResultado -> organizacaoSel = o.id; categoriaSel = i.categoria }

    Column {
        Row(Modifier.fillMaxWidth().padding(horizontal = Espaco.p), verticalAlignment = Alignment.CenterVertically) {
            Text("Atividade recente", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
            if (organizacoes.size > NO_INICIO) Text(
                "Ver tudo", style = MaterialTheme.typography.labelLarge, color = textoDestaque(),
                modifier = Modifier.clickable { vendoTudo = true }.padding(vertical = Espaco.p),
            )
        }
        Spacer(Modifier.height(Espaco.m))
        CartaoPadrao(modifier = Modifier.fillMaxWidth()) {
            organizacoes.take(NO_INICIO).forEachIndexed { n, o ->
                androidx.compose.runtime.key(o.id) {
                    if (n > 0) Divisor()
                    LinhaDaOrganizacao(o, c, versaoDoDisco, abertaDeInicio = n == 0, abrir)
                }
            }
        }
    }

    if (vendoTudo) FolhaDeBaixo({ vendoTudo = false }) { arrastar ->
        Column(Modifier.fillMaxWidth().fillMaxHeight(0.9f).navigationBarsPadding()) {
            Column(Modifier.fillMaxWidth().then(arrastar)) {
                Box(Modifier.fillMaxWidth().padding(top = Espaco.g, bottom = Espaco.m), contentAlignment = Alignment.Center) {
                    Box(Modifier.width(32.dp).height(4.dp).background(MaterialTheme.colorScheme.onSurfaceVariant, RoundedCornerShape(2.dp)))
                }
                Text("Atividade recente", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(horizontal = Espaco.xg, vertical = Espaco.m))
            }
            LazyColumn(Modifier.weight(1f)) {
                items(organizacoes, key = { it.id }) { o ->
                    LinhaDaOrganizacao(o, c, versaoDoDisco, abertaDeInicio = false, abrir)
                    Divisor()
                }
            }
        }
    }

    val escolhido = organizacoes.firstOrNull { it.id == organizacaoSel }?.itens?.firstOrNull { it.categoria == categoriaSel }
    if (escolhido != null) {
        val item by produceState<ItemResultado?>(null, escolhido, versaoDoDisco) { value = withContext(Dispatchers.IO) { escolhido.soExistentes() } }
        item?.let {
            ListaOrganizados(
                it, excluir = vm::excluirArquivos, renomear = vm::renomearArquivo, copiar = vm::copiarArquivos, mover = vm::moverArquivos,
                fechar = { organizacaoSel = null; categoriaSel = null },
            )
        }
    }
}

/** Só os arquivos que ainda estão no disco; os que passaram do limite de nomes guardados continuam na conta. */
private fun ItemResultado.soExistentes(): ItemResultado {
    val vivos = arquivos.filter { File(it.caminho).isFile }
    return copy(quantidade = vivos.size + quantidade - arquivos.size, bytes = vivos.sumOf { File(it.caminho).length() }, arquivos = vivos)
}

@Composable
private fun LinhaDaOrganizacao(
    o: Organizacao, c: Configuracao, versaoDoDisco: Long?, abertaDeInicio: Boolean, abrir: (Organizacao, ItemResultado) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    var aberta by rememberSaveable(abertaDeInicio) { mutableStateOf(abertaDeInicio) }
    val giro by animateFloatAsState(if (aberta) 180f else 0f, tween(320, easing = FastOutSlowInEasing), label = "seta")
    Row(
        Modifier.fillMaxWidth().clickable { aberta = !aberta }.padding(horizontal = Espaco.gg, vertical = Espaco.g),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(40.dp).clip(CircleShape).background(cs.primaryContainer), contentAlignment = Alignment.Center) {
            Icon(Icons.Outlined.Check, contentDescription = null, tint = cs.onPrimaryContainer)
        }
        Spacer(Modifier.width(Espaco.g))
        Column(Modifier.weight(1f)) {
            Text(plural(o.total), style = MaterialTheme.typography.bodyLarge)
            Text(quando(LocalContext.current, o.quando), style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
        }
        Icon(
            Icons.Outlined.ExpandMore, contentDescription = if (aberta) "Fechar" else "Ver tipos",
            tint = cs.onSurfaceVariant, modifier = Modifier.graphicsLayer { rotationZ = giro },
        )
    }
    AnimatedVisibility(
        visible = aberta,
        enter = expandVertically(tween(320, easing = FastOutSlowInEasing)) + fadeIn(tween(320)),
        exit = shrinkVertically(tween(320, easing = FastOutSlowInEasing)) + fadeOut(tween(220)),
    ) {
        // Categorias que ainda têm algum arquivo no lugar: só elas abrem a lista.
        val comArquivos by produceState(emptySet<String>(), o, versaoDoDisco) {
            value = withContext(Dispatchers.IO) {
                o.itens.filter { i -> i.arquivos.any { File(it.caminho).isFile } }.map { it.categoria }.toSet()
            }
        }
        Column {
            o.itens.sortedByDescending { it.quantidade }.forEach { i ->
                Divisor()
                LinhaDoTipo(i, c, i.categoria in comArquivos) { abrir(o, i) }
            }
        }
    }
}

@Composable
private fun LinhaDoTipo(i: ItemResultado, c: Configuracao, abre: Boolean, abrir: () -> Unit) {
    val categoria = c.categorias.firstOrNull { it.nome == i.categoria }
    val (fundo, destaque) = corCategoria(categoria?.cor ?: COR_OUTROS)
    Row(
        Modifier.fillMaxWidth().clickable(enabled = abre, onClick = abrir).padding(horizontal = Espaco.gg, vertical = Espaco.g),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(fundo), contentAlignment = Alignment.Center) {
            if (categoria == null) Icon(ICONE_OUTROS, contentDescription = null, tint = destaque)
            else IconeCategoria(categoria.icone, destaque, fundo = fundo)
        }
        Spacer(Modifier.width(Espaco.g))
        Column(Modifier.weight(1f)) {
            Text(i.categoria, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                plural(i.quantidade) + if (i.bytes > 0) " · " + tamanho(i.bytes) else "",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** "Agora", "Hoje, 05:33", "Ontem, 06:00" ou "9 de nov., 06:00". */
internal fun quando(contexto: android.content.Context, t: Long): String {
    val agora = System.currentTimeMillis()
    if (agora - t < 60_000) return "Agora"
    val hora = DateUtils.formatDateTime(contexto, t, DateUtils.FORMAT_SHOW_TIME)
    return when {
        DateUtils.isToday(t) -> "Hoje, $hora"
        DateUtils.isToday(t + DateUtils.DAY_IN_MILLIS) -> "Ontem, $hora"
        else -> DateUtils.formatDateTime(contexto, t, DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_ABBREV_MONTH) + ", $hora"
    }
}
