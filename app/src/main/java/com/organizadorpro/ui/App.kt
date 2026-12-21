// Moldura do app: abas, barra de baixo, avisos e a entrada em Configurações.
package com.organizadorpro.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.RuleFolder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.RuleFolder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.luminance
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.organizadorpro.ui.telas.TelaCategorias
import com.organizadorpro.ui.telas.TelaArquivos
import com.organizadorpro.ui.telas.TelaConfiguracoes
import com.organizadorpro.ui.telas.TelaInicio
import com.organizadorpro.ui.telas.TelaPastas

private enum class Aba(val rotulo: String, val cheio: ImageVector, val vazio: ImageVector) {
    INICIO("Início", Icons.Filled.Home, Icons.Outlined.Home),
    CATEGORIAS("Categorias", Icons.Filled.Category, Icons.Outlined.Category),
    PASTAS("Pastas", Icons.Filled.RuleFolder, Icons.Outlined.RuleFolder),
    ARQUIVOS("Arquivos", Icons.Filled.FolderOpen, Icons.Outlined.FolderOpen),
}

@Composable
fun App(vm: OrganizadorViewModel = viewModel()) {
    var aba by rememberSaveable { mutableStateOf(Aba.INICIO) }
    val snack = remember { SnackbarHostState() }
    val config by vm.config.collectAsStateWithLifecycle()
    val historico by vm.historico.collectAsStateWithLifecycle()
    val permissao by vm.permissao.collectAsStateWithLifecycle()
    val organizando by vm.organizando.collectAsStateWithLifecycle()
    val disco by vm.disco.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.conferirPermissao() }
    // Arquivo que acabou de chegar só entra na conta depois de um minuto: com o app aberto, confere de novo.
    val ciclo = LocalLifecycleOwner.current
    LaunchedEffect(disco?.recentes) {
        if (disco?.recentes == true) ciclo.repeatOnLifecycle(Lifecycle.State.RESUMED) { while (true) { delay(60_000); vm.lerDeNovo() } }
    }
    LaunchedEffect(Unit) {
        vm.avisos.collect { a ->
            val r = snack.showSnackbar(
                message = a.texto,
                actionLabel = if (a.desfazer != null) "Desfazer" else null,
                // Curto: o Desfazer também fica no cartão do Início, então o aviso não precisa durar.
                duration = SnackbarDuration.Short,
            )
            if (r == SnackbarResult.ActionPerformed) a.desfazer?.let(vm::desfazer)
        }
    }

    val pedirNotificacao = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33) pedirNotificacao.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    var configAberta by rememberSaveable { mutableStateOf(false) }
    // Voltar segue o caminho da pessoa: volta à aba de onde ela veio. Sem caminho, sai do app.
    var trilha by rememberSaveable { mutableStateOf(arrayListOf<Int>()) }
    // Barra de ações da seleção: quando existe, ocupa o lugar da barra de abas (uma só por vez, sem pular).
    var barraInferior by remember { mutableStateOf<(@Composable () -> Unit)?>(null) }
    fun mudar(nova: Aba) {
        if (nova == aba) return
        val i = trilha.lastIndexOf(nova.ordinal)
        trilha = ArrayList(if (i >= 0) trilha.take(i) else trilha + aba.ordinal)
        aba = nova
    }
    BackHandler(enabled = trilha.isNotEmpty() && !configAberta) {
        aba = Aba.entries[trilha.last()]
        trilha = ArrayList(trilha.dropLast(1))
    }
    AnimatedContent(
        targetState = configAberta,
        transitionSpec = {
            // Configurações entra deslizando pela direita; ao voltar, ela sai para a direita e o Início reaparece por baixo.
            if (targetState) {
                (slideInHorizontally(tween(320, easing = FastOutSlowInEasing)) { it } + fadeIn(tween(200))) togetherWith
                    (slideOutHorizontally(tween(320, easing = FastOutSlowInEasing)) { -it / 5 } + fadeOut(tween(260)))
            } else {
                (slideInHorizontally(tween(320, easing = FastOutSlowInEasing)) { -it / 5 } + fadeIn(tween(260))) togetherWith
                    (slideOutHorizontally(tween(320, easing = FastOutSlowInEasing)) { it } + fadeOut(tween(200)))
            }.using(androidx.compose.animation.SizeTransform(clip = false))
        },
        label = "config",
    ) { aberta ->
    if (aberta) {
        config?.let { TelaConfiguracoes(it, vm) { configAberta = false } }
    } else Scaffold(
        snackbarHost = { SnackbarHost(snack) { BarraDeAviso(it) } },
        bottomBar = {
            val barra = barraInferior
            if (barra != null) barra() else NavigationBar(
                // Branca no claro, como os cartões; no escuro, o tom padrão.
                containerColor = with(MaterialTheme.colorScheme) { if (background.luminance() > 0.5f) surfaceContainerHigh else surfaceContainer },
            ) {
                Aba.entries.forEach { a ->
                    NavigationBarItem(
                        selected = aba == a,
                        onClick = { mudar(a) },
                        icon = { Icon(if (aba == a) a.cheio else a.vazio, contentDescription = null) },
                        label = { Text(a.rotulo) },
                        colors = androidx.compose.material3.NavigationBarItemDefaults.colors(selectedTextColor = com.wenes.tema.textoDestaque()),
                    )
                }
            }
        },
    ) { margens ->
        val c = config ?: return@Scaffold
        // Deslizar de lado troca de aba, e o botão de baixo e o voltar acompanham.
        var deslizeLivre by remember { mutableStateOf(true) }
        val paginas = rememberPagerState(initialPage = aba.ordinal) { Aba.entries.size }
        LaunchedEffect(aba) {
            if (paginas.currentPage != aba.ordinal) paginas.animateScrollToPage(aba.ordinal)
        }
        LaunchedEffect(paginas.settledPage) { mudar(Aba.entries[paginas.settledPage]) }
        // As três abas ficam prontas: sem isso, o primeiro deslize rápido a partir do Início era ignorado.
        HorizontalPager(
            state = paginas,
            userScrollEnabled = deslizeLivre,
            modifier = Modifier.padding(margens),
            beyondViewportPageCount = Aba.entries.size,
            verticalAlignment = Alignment.Top,
            // Na tela larga do tablet, passar de aba exigia arrastar mais da metade; agora basta um quarto.
            flingBehavior = PagerDefaults.flingBehavior(state = paginas, snapPositionalThreshold = 0.25f),
        ) { pagina ->
            when (Aba.entries[pagina]) {
                Aba.INICIO -> TelaInicio(c, historico, disco, permissao, organizando, vm, { mudar(Aba.ARQUIVOS) }) { configAberta = true }
                Aba.CATEGORIAS -> TelaCategorias(c, disco, vm) { configAberta = true }
                Aba.PASTAS -> TelaPastas(c, permissao, vm) { configAberta = true }
                Aba.ARQUIVOS -> TelaArquivos(disco, aba == Aba.ARQUIVOS, vm, { deslizeLivre = !it }, { barraInferior = it }, { configAberta = true })
            }
        }
    }
    }
}
