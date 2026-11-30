package com.plantaoseguro.ui

import com.plantaoseguro.ui.sons.DialogoUsarSom
import com.plantaoseguro.ui.sons.DialogoAdicionarSom
import androidx.core.net.toUri
import androidx.core.content.IntentCompat
import android.content.ActivityNotFoundException
import android.media.RingtoneManager
import com.plantaoseguro.sirene.SonsProprios
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.Lifecycle
import kotlinx.coroutines.delay
import android.content.pm.PackageManager
import com.plantaoseguro.ui.boasvindas.passosVisiveis
import com.plantaoseguro.sistema.EstadoRestritas
import java.util.UUID
import com.plantaoseguro.modelo.Plantao
import com.plantaoseguro.ui.boasvindas.EstadoBoasVindas
import com.plantaoseguro.ui.som.resumoAlarmes
import com.plantaoseguro.ui.som.AcoesCentralSons
import com.plantaoseguro.ui.som.CentralSonsTela
import com.plantaoseguro.ui.som.QualSom
import com.plantaoseguro.modelo.Ajustes
import androidx.compose.material3.Surface
import androidx.compose.material.icons.rounded.MusicNote
import android.Manifest
import android.app.Application
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.plantaoseguro.modelo.Toque
import com.plantaoseguro.ui.apps.AppPontoTela
import com.plantaoseguro.ui.som.SomPadraoTela
import com.plantaoseguro.ui.som.AcoesToque
import com.plantaoseguro.ui.som.AcoesSomPadrao
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.plantaoseguro.BuildConfig
import com.plantaoseguro.dados.Backup
import com.plantaoseguro.dados.Repositorio
import com.plantaoseguro.modelo.Nivel
import com.plantaoseguro.modelo.Regra
import com.plantaoseguro.modelo.SomRef
import com.plantaoseguro.modelo.TipoEvento
import com.plantaoseguro.sentinela.SentinelaService
import com.plantaoseguro.sirene.Catalogo
import com.plantaoseguro.sistema.Apps
import com.plantaoseguro.sistema.Correcao
import com.plantaoseguro.sistema.Diagnostico
import com.plantaoseguro.sistema.Permissoes
import com.plantaoseguro.sistema.Requisito
import com.plantaoseguro.ui.ajuda.AjudaTela
import com.plantaoseguro.ui.ajuda.TipoAjuda
import com.plantaoseguro.ui.ajustes.AcoesAjustes
import com.plantaoseguro.ui.ajustes.AjustesTela
import com.plantaoseguro.ui.apps.AppsTela
import com.plantaoseguro.ui.apps.ItemApp
import com.plantaoseguro.ui.boasvindas.AcoesBoasVindas
import com.plantaoseguro.ui.boasvindas.BoasVindasTela
import com.plantaoseguro.ui.boasvindas.DepoisDasBoasVindas
import com.plantaoseguro.ui.boasvindas.PASSOS_BOAS_VINDAS
import com.plantaoseguro.ui.diagnostico.AcoesDiagnostico
import com.plantaoseguro.ui.diagnostico.DiagnosticoTela
import com.plantaoseguro.ui.diagnostico.TesteEscuta
import com.plantaoseguro.ui.historico.FormatoExportacao
import com.plantaoseguro.ui.historico.HistoricoTela
import com.plantaoseguro.ui.inicio.AcoesInicio
import com.plantaoseguro.ui.inicio.InicioTela
import com.plantaoseguro.ui.inicio.InicioViewModel
import com.plantaoseguro.ui.permissoes.PermissoesTela
import com.plantaoseguro.ui.plantao.EditorTela
import com.plantaoseguro.ui.plantao.EditorViewModel
import com.plantaoseguro.ui.regras.AcoesRegra
import com.plantaoseguro.ui.regras.EscolhaSom
import com.plantaoseguro.ui.regras.RegraEditorTela
import com.plantaoseguro.ui.regras.RegraViewModel
import com.plantaoseguro.ui.regras.RegrasTela
import com.plantaoseguro.ui.regras.resumir
import com.plantaoseguro.ui.sons.AcoesSons
import com.plantaoseguro.ui.sons.SonsTela
import com.plantaoseguro.util.Exportar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer

private enum class Aba(val rota: String, val rotulo: String, val icone: ImageVector) {
    INICIO("inicio", "Início", Icons.Rounded.Shield),
    SONS("sons", "Sons", Icons.Rounded.MusicNote),
    ALERTAS("alertas", "Alertas", Icons.Rounded.NotificationsActive),
    HISTORICO("historico", "Histórico", Icons.Rounded.History),
    AJUSTES("ajustes", "Ajustes", Icons.Rounded.Tune)
}

private const val CHAVE_SOM = "som_escolhido"
private const val CHAVE_SOM_ATUAL = "som_atual"
private const val CHAVE_APPS = "apps_escolhidos"
private const val CHAVE_APPS_ATUAIS = "apps_atuais"

private val versao: String get() = BuildConfig.VERSION_NAME

/**
 * Raiz do app: primeiros passos na primeira vez; depois, as abas.
 * [destino] é uma tela pedida de fora (notificação, fim dos primeiros passos).
 */
@Composable
fun AppPlantao(destino: String?, onDestinoAberto: () -> Unit) {
    val grafo = LocalGrafo.current
    val dados by grafo.repo.dados.collectAsStateWithLifecycle()
    if (!dados.ajustes.boasVindasConcluida) {
        // Surface pinta o fundo e define a cor do texto, como nas outras telas.
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { BoasVindasRota() }
        return
    }
    val nav = rememberNavController()
    val entrada by nav.currentBackStackEntryAsState()
    val rotaAtual = entrada?.destination?.route
    val naAba = Aba.entries.any { it.rota == rotaAtual }

    Scaffold(
        bottomBar = {
            if (naAba) {
                NavigationBar {
                    for (aba in Aba.entries) {
                        NavigationBarItem(
                            selected = rotaAtual == aba.rota,
                            onClick = {
                                nav.navigate(aba.rota) {
                                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(aba.icone, contentDescription = null) },
                            label = { Text(aba.rotulo) }
                        )
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { pad ->
        Box(Modifier.fillMaxSize().padding(bottom = if (naAba) pad.calculateBottomPadding() else 0.dp)) {
            NavHost(nav, startDestination = Aba.INICIO.rota) {
                aba(Aba.INICIO) { InicioRota(nav) }
                composable(Aba.SONS.rota) { e ->
                    Box(Modifier.fillMaxSize().statusBarsPadding()) { CentralSonsRota(nav, e.savedStateHandle) }
                }
                aba(Aba.ALERTAS) { RegrasRota(nav) }
                aba(Aba.HISTORICO) { HistoricoRota() }
                aba(Aba.AJUSTES) { AjustesRota(nav) }
                composable("plantao/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { e ->
                    EditorPlantaoRota(nav, e.arguments?.getString("id")?.takeIf { it != "novo" })
                }
                composable("regra/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { e ->
                    RegraRota(nav, e.arguments?.getString("id")?.takeIf { it != "nova" }, e.savedStateHandle)
                }
                composable("escolher-apps") { AppsRota(nav) }
                composable("$ROTA_AJUSTE_SOM/{qual}", arguments = listOf(navArgument("qual") { type = NavType.StringType })) { e ->
                    AjusteSomRota(nav, QualSom.valueOf(e.arguments?.getString("qual") ?: QualSom.MENSAGEM.name), e.savedStateHandle)
                }
                composable(MainActivity.DESTINO_APP_PONTO) { AppPontoRota(nav) }
                composable("escolher-som") { SonsRota(nav) }
                composable(MainActivity.DESTINO_PERMISSOES) { PermissoesRota(nav) }
                composable(MainActivity.DESTINO_DIAGNOSTICO) { DiagnosticoRota(nav) }
                composable("ajuda") { AjudaTela(TipoAjuda.AJUDA, versao, { nav.popBackStack() }, { nav.navigate("privacidade") }) }
                composable("privacidade") { AjudaTela(TipoAjuda.PRIVACIDADE, versao, { nav.popBackStack() }, {}) }
            }
            // Depois do NavHost: o grafo de navegação já existe quando o efeito roda.
            LaunchedEffect(destino) {
                if (destino != null) {
                    onDestinoAberto()
                    nav.navigate(destino) { launchSingleTop = true }
                }
            }
        }
    }
}

private const val ROTA_AJUSTE_SOM = "ajuste-som"
private const val CHAVE_QUAL = "qual_som"

private fun rotaSom(q: QualSom) = "$ROTA_AJUSTE_SOM/${q.name}"

/** As abas não têm barra de topo própria: só precisam desviar da barra de status. */
private fun NavGraphBuilder.aba(aba: Aba, conteudo: @Composable () -> Unit) {
    composable(aba.rota) {
        Box(Modifier.fillMaxSize().statusBarsPadding()) { conteudo() }
    }
}

// ------------------------------------------------------------------ abas

@Composable
private fun InicioRota(nav: NavController) {
    val grafo = LocalGrafo.current
    val app = LocalContext.current.applicationContext as Application
    val vm = vm { g -> InicioViewModel(g, app) }
    val e by vm.estado.collectAsStateWithLifecycle()
    LifecycleResumeEffect(Unit) {
        vm.atualizarPendencias()
        onPauseOrDispose { }
    }
    InicioTela(
        e,
        AcoesInicio(
            novo = { nav.navigate("plantao/novo") },
            novoServico = { nav.navigate("plantao/${EditorViewModel.NOVO_SERVICO}") },
            editar = { nav.navigate("plantao/$it") },
            ligar = vm::ligarDesligar,
            folga = vm::folga,
            desfazerFolga = vm::desfazerFolga,
            comecar = vm::comecarAgora,
            encerrar = vm::encerrar,
            testar = vm::testar,
            parar = vm::confirmar,
            resolver = { nav.navigate(MainActivity.DESTINO_DIAGNOSTICO) },
            abrirPonto = {
                // Se o app do ponto foi desinstalado, cai na escolha de outro.
                val pacote = grafo.repo.dados.value.ajustes.appPonto
                if (pacote == null || !Apps.abrir(app, pacote)) nav.navigate(MainActivity.DESTINO_APP_PONTO)
            }
        )
    )
}

@Composable
private fun RegrasRota(nav: NavController) {
    val grafo = LocalGrafo.current
    val contexto = LocalContext.current
    val escopo = rememberCoroutineScope()
    val dados by grafo.repo.dados.collectAsStateWithLifecycle()
    val nomes = remember { HashMap<String, String>() }
    val agora = System.currentTimeMillis()
    val padrao = dados.ajustes.toquePadrao
    RegrasTela(
        regras = dados.regras.map { r -> resumir(r, { p -> nomes.getOrPut(p) { Apps.nome(contexto, p) } }, agora, padrao) },
        onNova = { nav.navigate("regra/nova") },
        onEditar = { nav.navigate("regra/$it") },
        onLigar = { id, v -> escopo.launch { grafo.coordenador.ligarDesligarRegra(id, v) } }
    )
}

/** Aba Sons: os três sons do app, com ouvir e trocar direto daqui. */
@Composable
private fun CentralSonsRota(nav: NavController, estado: androidx.lifecycle.SavedStateHandle) {
    val grafo = LocalGrafo.current
    val escopo = rememberCoroutineScope()
    val dados by grafo.repo.dados.collectAsStateWithLifecycle()
    val previa by grafo.sirene.previa.collectAsStateWithLifecycle()
    var ouvindo by remember { mutableStateOf<QualSom?>(null) }
    var novo by remember { mutableStateOf<SomRef?>(null) }
    val proprio = rememberSomProprio { novo = it }
    val mudar: ((Ajustes) -> Ajustes) -> Unit = { f -> escopo.launch { grafo.repo.atualizar { d -> d.copy(ajustes = f(d.ajustes)) } } }
    val somDevolvido by estado.getStateFlow<String?>(CHAVE_SOM, null).collectAsStateWithLifecycle()
    LaunchedEffect(somDevolvido) {
        val texto = somDevolvido ?: return@LaunchedEffect
        val qual = estado.get<String>(CHAVE_QUAL)?.let { n -> QualSom.entries.firstOrNull { it.name == n } }
        val escolha = runCatching { Repositorio.JSON.decodeFromString(EscolhaSom.serializer(), texto) }.getOrNull()
        if (qual != null && escolha != null) {
            mudar { a -> qual.mudar(a) { it.copy(som = escolha.som, volume = escolha.volume, tocarSom = true) } }
        }
        estado[CHAVE_SOM] = null
    }
    DisposableEffect(Unit) { onDispose { grafo.sirene.pararPrevia() } }
    novo?.let { som ->
        DialogoUsarSom(
            nome = Catalogo.nome(som),
            opcoes = QualSom.entries.map { q ->
                q.titulo to {
                    mudar { a -> q.mudar(a) { it.copy(som = som, tocarSom = true) } }
                    ouvindo = q
                    grafo.sirene.previa(som, q.toque(dados.ajustes).volume)
                }
            },
            onFechar = { novo = null }
        )
    }
    CentralSonsTela(
        a = dados.ajustes,
        ouvindo = ouvindo.takeIf { previa != null },
        acoes = AcoesCentralSons(
            ligar = { q, v -> mudar { q.ligar(it, v) } },
            ouvir = { q ->
                if (previa != null && ouvindo == q) {
                    grafo.sirene.pararPrevia()
                } else {
                    val t = q.toque(dados.ajustes)
                    ouvindo = q
                    grafo.sirene.previa(t.som, t.volume)
                }
            },
            trocar = { q ->
                val t = q.toque(dados.ajustes)
                estado[CHAVE_QUAL] = q.name
                estado[CHAVE_SOM_ATUAL] = Repositorio.JSON.encodeToString(EscolhaSom.serializer(), EscolhaSom(t.som, t.volume))
                nav.navigate("escolher-som")
            },
            ajustar = { q -> nav.navigate(rotaSom(q)) },
            adicionar = proprio.adicionar
        )
    )
}

/** Ajuste fino de um dos sons: muda na hora, sem botão de salvar. */
@Composable
private fun AjusteSomRota(nav: NavController, qual: QualSom, estado: androidx.lifecycle.SavedStateHandle) {
    val grafo = LocalGrafo.current
    val escopo = rememberCoroutineScope()
    val dados by grafo.repo.dados.collectAsStateWithLifecycle()
    val previa by grafo.sirene.previa.collectAsStateWithLifecycle()
    val t = qual.toque(dados.ajustes)
    val mudar: ((Toque) -> Toque) -> Unit = { f ->
        escopo.launch { grafo.repo.atualizar { d -> d.copy(ajustes = qual.mudar(d.ajustes, f)) } }
    }
    val somDevolvido by estado.getStateFlow<String?>(CHAVE_SOM, null).collectAsStateWithLifecycle()
    LaunchedEffect(somDevolvido) {
        somDevolvido?.let {
            runCatching { Repositorio.JSON.decodeFromString(EscolhaSom.serializer(), it) }.getOrNull()?.let { e ->
                mudar { tq -> tq.copy(som = e.som, volume = e.volume, tocarSom = true) }
            }
            estado[CHAVE_SOM] = null
        }
    }
    DisposableEffect(Unit) { onDispose { grafo.sirene.pararPrevia() } }
    SomPadraoTela(
        qual = qual,
        t = t,
        ouvindo = previa != null && previa == t.som,
        regrasComPadrao = dados.regras.count { !it.somProprio },
        regrasTotal = dados.regras.size,
        acoes = AcoesSomPadrao(
            toque = AcoesToque(
                mudar = mudar,
                escolherSom = {
                    estado[CHAVE_SOM_ATUAL] = Repositorio.JSON.encodeToString(EscolhaSom.serializer(), EscolhaSom(t.som, t.volume))
                    nav.navigate("escolher-som")
                },
                previaVibracao = { v -> grafo.sirene.previaVibracao(v) }
            ),
            ouvir = { if (previa == t.som) grafo.sirene.pararPrevia() else grafo.sirene.previa(t.som, t.volume) },
            testar = { qual.momento?.let { grafo.coordenador.testarAlarme(it) } ?: grafo.coordenador.testar(null) },
            voltar = { nav.popBackStack() }
        )
    )
}

@Composable
private fun HistoricoRota() {
    val grafo = LocalGrafo.current
    val contexto = LocalContext.current
    val eventos by grafo.historico.eventos.collectAsStateWithLifecycle()
    HistoricoTela(
        eventos = eventos,
        agora = System.currentTimeMillis(),
        onExportar = { formato ->
            when (formato) {
                FormatoExportacao.TEXTO -> Exportar.compartilharArquivo(contexto, "historico-plantao-seguro.txt", Exportar.historicoTexto(eventos), "text/plain", "Exportar histórico")
                FormatoExportacao.CSV -> Exportar.compartilharArquivo(contexto, "historico-plantao-seguro.csv", Exportar.historicoCsv(eventos), "text/csv", "Exportar histórico")
            }
        },
        onLimpar = { grafo.historico.limpar() }
    )
}

@Composable
private fun AjustesRota(nav: NavController) {
    val grafo = LocalGrafo.current
    val contexto = LocalContext.current
    val escopo = rememberCoroutineScope()
    val dados by grafo.repo.dados.collectAsStateWithLifecycle()
    var pendencias by remember { mutableIntStateOf(0) }
    LifecycleResumeEffect(Unit) {
        pendencias = Permissoes.pendentes(contexto).size
        onPauseOrDispose { }
    }
    val exportar = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri: Uri? ->
        if (uri != null) {
            val ok = Exportar.escreverTexto(contexto, uri, Backup.exportar(grafo.repo.dados.value, versao))
            Toast.makeText(contexto, if (ok) "Cópia guardada." else "Não consegui gravar o arquivo.", Toast.LENGTH_LONG).show()
        }
    }
    val importar = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            val texto = Exportar.lerTexto(contexto, uri)
            if (texto == null) {
                Toast.makeText(contexto, "Não consegui ler o arquivo.", Toast.LENGTH_LONG).show()
            } else {
                val (novos, resultado) = Backup.importar(texto, grafo.repo.dados.value)
                when (resultado) {
                    is Backup.Resultado.Erro -> Toast.makeText(contexto, resultado.motivo, Toast.LENGTH_LONG).show()
                    is Backup.Resultado.Ok -> escopo.launch {
                        grafo.repo.atualizar { novos ?: it }
                        grafo.historico.registrar(TipoEvento.SISTEMA, Nivel.OK, "Cópia restaurada", "${resultado.regras} regra(s) e ${resultado.plantoes} plantão(ões).")
                        grafo.coordenador.sincronizar("cópia restaurada", comAlarme = false)
                        Toast.makeText(
                            contexto,
                            "Cópia restaurada: ${resultado.regras} regra(s) e ${resultado.plantoes} plantão(ões)." +
                                if (resultado.sonsTrocados > 0) " ${resultado.sonsTrocados} som(ns) de arquivo voltaram ao padrão." else "",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }
    }
    val appPonto = dados.ajustes.appPonto
    val appPontoNome = remember(appPonto) { appPonto?.takeIf { Apps.instalado(contexto, it) }?.let { Apps.nome(contexto, it) } }
    AjustesTela(
        appPontoNome = appPontoNome,
        a = dados.ajustes,
        pendencias = pendencias,
        versao = versao,
        acoes = AcoesAjustes(
            mudar = { f -> escopo.launch { grafo.repo.atualizar { d -> d.copy(ajustes = f(d.ajustes)) } } },
            permissoes = { nav.navigate(MainActivity.DESTINO_PERMISSOES) },
            diagnostico = { nav.navigate(MainActivity.DESTINO_DIAGNOSTICO) },
            testar = { grafo.coordenador.testar(null) },
            somPadrao = { nav.navigate(Aba.SONS.rota) { launchSingleTop = true } },
            appPonto = { nav.navigate(MainActivity.DESTINO_APP_PONTO) },
            exportar = { exportar.launch("plantao-seguro-configuracoes.json") },
            importar = { importar.launch(arrayOf("application/json", "text/plain", "*/*")) },
            ajuda = { nav.navigate("ajuda") },
            privacidade = { nav.navigate("privacidade") },
            compartilhar = { Exportar.compartilharApp(contexto) }
        )
    )
}

// ------------------------------------------------------------------ editores

@Composable
private fun EditorPlantaoRota(nav: NavController, id: String?) {
    val vm = vm(chave = "plantao-$id") { g -> EditorViewModel(g, id) }
    val p by vm.plantao.collectAsStateWithLifecycle()
    val erro by vm.erro.collectAsStateWithLifecycle()
    val grafo = LocalGrafo.current
    val contexto = LocalContext.current
    val dados by grafo.repo.dados.collectAsStateWithLifecycle()
    val appPonto = dados.ajustes.appPonto
    val appPontoNome = remember(appPonto) { appPonto?.takeIf { Apps.instalado(contexto, it) }?.let { Apps.nome(contexto, it) } }
    EditorTela(
        appPontoNome = appPontoNome,
        onEscolherAppPonto = { nav.navigate(MainActivity.DESTINO_APP_PONTO) },
        resumoAlarmes = resumoAlarmes(dados.ajustes),
        onAlarmes = { nav.navigate(Aba.SONS.rota) { launchSingleTop = true } },
        p = p,
        novo = vm.novo,
        erro = erro,
        onMudar = vm::mudar,
        onSalvar = { vm.salvar { nav.popBackStack() } },
        onExcluir = { vm.excluir { nav.popBackStack() } },
        onVoltar = { nav.popBackStack() }
    )
}

@Composable
private fun RegraRota(nav: NavController, id: String?, estado: androidx.lifecycle.SavedStateHandle) {
    val grafo = LocalGrafo.current
    val contexto = LocalContext.current
    val vm = vm(chave = "regra-$id") { g -> RegraViewModel(g, id) }
    val r by vm.regra.collectAsStateWithLifecycle()
    val erro by vm.erro.collectAsStateWithLifecycle()

    // Resultados das telas de som e de apps.
    val somDevolvido by estado.getStateFlow<String?>(CHAVE_SOM, null).collectAsStateWithLifecycle()
    LaunchedEffect(somDevolvido) {
        somDevolvido?.let {
            runCatching { Repositorio.JSON.decodeFromString(EscolhaSom.serializer(), it) }.getOrNull()?.let(vm::aplicarSom)
            estado[CHAVE_SOM] = null
        }
    }
    val appsDevolvidos by estado.getStateFlow<String?>(CHAVE_APPS, null).collectAsStateWithLifecycle()
    LaunchedEffect(appsDevolvidos) {
        appsDevolvidos?.let {
            runCatching { Repositorio.JSON.decodeFromString(ListSerializer(String.serializer()), it) }.getOrNull()?.let { l -> vm.aplicarApps(l.toSet()) }
            estado[CHAVE_APPS] = null
        }
    }

    val dadosAtuais by grafo.repo.dados.collectAsStateWithLifecycle()
    RegraEditorTela(
        padrao = dadosAtuais.ajustes.toquePadrao,
        r = r,
        nova = vm.nova,
        erro = erro,
        nomesApps = r.apps.map { Apps.nome(contexto, it) }.sorted(),
        plantoes = vm.plantoes,
        agora = System.currentTimeMillis(),
        acoes = AcoesRegra(
            mudar = vm::mudar,
            mudarToque = vm::mudarToque,
            usarSomProprio = vm::usarSomProprio,
            abrirSomPadrao = { nav.navigate(rotaSom(QualSom.MENSAGEM)) },
            escolherApps = {
                estado[CHAVE_APPS_ATUAIS] = Repositorio.JSON.encodeToString(ListSerializer(String.serializer()), r.apps.toList())
                nav.navigate("escolher-apps")
            },
            escolherSom = {
                estado[CHAVE_SOM_ATUAL] = Repositorio.JSON.encodeToString(EscolhaSom.serializer(), EscolhaSom(r.toque.som, r.toque.volume))
                nav.navigate("escolher-som")
            },
            previaVibracao = vm::previaVibracao,
            testar = vm::testar,
            silenciar = vm::silenciar,
            salvar = { vm.salvar { nav.popBackStack() } },
            excluir = { vm.excluir { nav.popBackStack() } },
            voltar = {
                grafo.sirene.pararPrevia()
                nav.popBackStack()
            }
        )
    )
}

/** Escolha de um app só: o que abre para bater o ponto. */
@Composable
private fun AppPontoRota(nav: NavController) {
    val grafo = LocalGrafo.current
    val contexto = LocalContext.current
    val escopo = rememberCoroutineScope()
    val dados by grafo.repo.dados.collectAsStateWithLifecycle()
    val todos by produceState<List<ItemApp>?>(initialValue = null) {
        value = withContext(Dispatchers.IO) {
            Apps.comIcone(contexto).map { ItemApp(it.pacote, it.nome, Apps.icone(contexto, it.pacote)) }
        }
    }
    var abreSozinho by remember { mutableStateOf(Permissoes.ok(contexto, Requisito.ABRIR_APPS)) }
    LifecycleResumeEffect(Unit) {
        abreSozinho = Permissoes.ok(contexto, Requisito.ABRIR_APPS)
        onPauseOrDispose { }
    }
    AppPontoTela(
        todos = todos,
        escolhido = dados.ajustes.appPonto,
        onEscolher = { pacote ->
            escopo.launch {
                grafo.repo.atualizar { d -> d.copy(ajustes = d.ajustes.copy(appPonto = pacote)) }
                // Com app escolhido, fica na tela: as opções dele aparecem aqui.
                if (pacote == null) nav.popBackStack()
            }
        },
        abreSozinho = abreSozinho || dados.plantoes.none { it.abrirPonto },
        botaoPonto = dados.ajustes.botaoPonto,
        onBotaoPonto = { v -> escopo.launch { grafo.repo.atualizar { d -> d.copy(ajustes = d.ajustes.copy(botaoPonto = v)) } } },
        doisToques = dados.ajustes.doisToquesPonto,
        onDoisToques = { v -> escopo.launch { grafo.repo.atualizar { d -> d.copy(ajustes = d.ajustes.copy(doisToquesPonto = v)) } } },
        onPermitirAbrir = { Permissoes.abrir(contexto, Requisito.ABRIR_APPS) },
        onVoltar = { nav.popBackStack() }
    )
}

@Composable
private fun AppsRota(nav: NavController) {
    val contexto = LocalContext.current
    val anterior = nav.previousBackStackEntry?.savedStateHandle
    var escolhidos by rememberSaveable {
        mutableStateOf(
            anterior?.get<String>(CHAVE_APPS_ATUAIS)?.let {
                runCatching { Repositorio.JSON.decodeFromString(ListSerializer(String.serializer()), it) }.getOrNull()?.toSet()
            } ?: emptySet()
        )
    }
    val sugeridos by produceState(initialValue = emptyList<ItemApp>()) {
        value = withContext(Dispatchers.IO) {
            Apps.sugeridos.filter { Apps.instalado(contexto, it.pacote) }
                .map { ItemApp(it.pacote, Apps.nome(contexto, it.pacote), Apps.icone(contexto, it.pacote)) }
        }
    }
    var outros by remember { mutableStateOf<List<ItemApp>?>(null) }
    val escopo = rememberCoroutineScope()
    fun devolver() {
        anterior?.set(CHAVE_APPS, Repositorio.JSON.encodeToString(ListSerializer(String.serializer()), escolhidos.toList()))
        nav.popBackStack()
    }
    BackHandler { devolver() }
    AppsTela(
        sugeridos = sugeridos,
        outros = outros,
        escolhidos = escolhidos,
        onAlternar = { pkg, v -> escolhidos = if (v) escolhidos + pkg else escolhidos - pkg },
        onMostrarOutros = {
            escopo.launch {
                outros = withContext(Dispatchers.IO) {
                    val sug = Apps.sugeridos.map { it.pacote }.toSet()
                    Apps.comIcone(contexto).filter { it.pacote !in sug }
                        .map { ItemApp(it.pacote, it.nome, Apps.icone(contexto, it.pacote)) }
                }
            }
        },
        onVoltar = { devolver() }
    )
}

@Composable
private fun SonsRota(nav: NavController) {
    val grafo = LocalGrafo.current
    val contexto = LocalContext.current
    val anterior = nav.previousBackStackEntry?.savedStateHandle
    val inicial = remember {
        anterior?.get<String>(CHAVE_SOM_ATUAL)?.let {
            runCatching { Repositorio.JSON.decodeFromString(EscolhaSom.serializer(), it) }.getOrNull()
        } ?: EscolhaSom(SomRef.Embutido(Catalogo.padrao.id), 100)
    }
    var som by remember { mutableStateOf(inicial.som) }
    var volume by remember { mutableIntStateOf(inicial.volume) }
    val previa by grafo.sirene.previa.collectAsStateWithLifecycle()
    val doCelular by produceState(initialValue = emptyList<SomRef.Sistema>()) {
        value = withContext(Dispatchers.IO) { Catalogo.alarmesDoCelular(contexto) }
    }
    val proprio = rememberSomProprio { escolhido ->
        som = escolhido
        grafo.sirene.previa(escolhido, volume)
    }
    DisposableEffect(Unit) { onDispose { grafo.sirene.pararPrevia() } }
    val dados by grafo.repo.dados.collectAsStateWithLifecycle()
    val escopo = rememberCoroutineScope()
    SonsTela(
        meusSons = dados.ajustes.meusSons,
        selecionado = som,
        previa = previa,
        volume = volume,
        doCelular = doCelular,
        acoes = AcoesSons(
            escolher = { som = it },
            previa = { grafo.sirene.previa(it, volume) },
            pararPrevia = { grafo.sirene.pararPrevia() },
            volume = { volume = it },
            adicionar = proprio.adicionar,
            remover = { s ->
                if (som == s) som = SomRef.Embutido(Catalogo.padrao.id)
                grafo.sirene.pararPrevia()
                escopo.launch { grafo.repo.atualizar { d -> d.copy(ajustes = d.ajustes.copy(meusSons = d.ajustes.meusSons - s)) } }
            },
            usar = {
                anterior?.set(CHAVE_SOM, Repositorio.JSON.encodeToString(EscolhaSom.serializer(), EscolhaSom(som, volume)))
                nav.popBackStack()
            },
            voltar = { nav.popBackStack() }
        )
    )
}

private class SomProprio(val adicionar: () -> Unit)

/** "Adicionar som": pergunta de onde, guarda em Meus sons e devolve pronto para usar. */
@Composable
private fun rememberSomProprio(onEscolhido: (SomRef) -> Unit): SomProprio {
    val contexto = LocalContext.current
    val escopo = rememberCoroutineScope()
    val grafo = LocalGrafo.current
    val devolver by rememberUpdatedState(onEscolhido)
    var perguntando by rememberSaveable { mutableStateOf(false) }
    fun guardar(uri: Uri, nome: () -> String) {
        escopo.launch {
            val som = withContext(Dispatchers.IO) { SonsProprios.guardar(contexto, uri, nome()) }
            if (som != null) {
                grafo.repo.atualizar { d -> d.copy(ajustes = d.ajustes.copy(meusSons = (d.ajustes.meusSons + som).distinct())) }
                devolver(som)
            } else Toast.makeText(contexto, "Não consegui usar esse som. Tente outro, ou escolha em Música ou arquivo.", Toast.LENGTH_LONG).show()
        }
    }
    val toques = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
        val uri = r.data?.let { IntentCompat.getParcelableExtra(it, RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java) }
        if (uri != null) guardar(uri) { SonsProprios.nomeDoToque(contexto, uri) }
    }
    val arquivo = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) guardar(uri) { Exportar.nomeDoArquivo(contexto, uri) }
    }
    fun abrir(acao: () -> Unit) {
        try {
            acao()
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(contexto, "Este celular não tem um app para isso.", Toast.LENGTH_LONG).show()
        }
    }
    if (perguntando) {
        DialogoAdicionarSom(
            onToques = {
                abrir {
                    toques.launch(
                        Intent(RingtoneManager.ACTION_RINGTONE_PICKER)
                            .putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALL)
                            .putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Escolha o som")
                            .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                            .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, false)
                    )
                }
            },
            onArquivo = { abrir { arquivo.launch(arrayOf("audio/*", "application/ogg")) } },
            onFechar = { perguntando = false }
        )
    }
    return SomProprio { perguntando = true }
}

// ------------------------------------------------------------------ proteção

@Composable
private fun rememberPedirNotificacoes(): () -> Unit {
    val contexto = LocalContext.current
    val pedir = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        // Negado, ou concedido com as notificações do app ainda desligadas: um toque só já leva à tela certa.
        if (!Permissoes.ok(contexto, Requisito.NOTIFICACOES)) Permissoes.abrir(contexto, Requisito.NOTIFICACOES)
    }
    return {
        val jaConcedida = Build.VERSION.SDK_INT < 33 ||
            contexto.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        if (jaConcedida) Permissoes.abrir(contexto, Requisito.NOTIFICACOES)
        else pedir.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
}

/** Alguns celulares só contam a permissão um instante depois de voltar: confere a cada segundo com a tela aberta. */
@Composable
private fun ConferirSempre(vararg chaves: Any?, conferir: () -> Unit) {
    val dono = LocalLifecycleOwner.current
    val atual by rememberUpdatedState(conferir)
    LaunchedEffect(dono, *chaves) {
        dono.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                atual()
                delay(1_000)
            }
        }
    }
}

@Composable
private fun PermissoesRota(nav: NavController) {
    val contexto = LocalContext.current
    val grafo = LocalGrafo.current
    val comPonto = remember { grafo.repo.dados.value.let { d -> d.ajustes.appPonto != null && d.plantoes.any { it.abrirPonto } } }
    var tentouEscuta by rememberSaveable { mutableStateOf(false) }
    var status by remember { mutableStateOf(Permissoes.aplicaveis(comPonto).map { it to Permissoes.ok(contexto, it) }) }
    val dados by grafo.repo.dados.collectAsStateWithLifecycle()
    val escopo = rememberCoroutineScope()
    val feitos = dados.ajustes.feitos
    val fabricante = remember { Permissoes.fabricante() }
    val dicas = remember { Permissoes.dicas(contexto, fabricante) }
    var viuFaltar by rememberSaveable { mutableStateOf(false) }
    var restritas by remember { mutableStateOf(EstadoRestritas.NAO_PRECISA) }
    var dicasFeitas by remember { mutableStateOf(emptySet<String>()) }
    ConferirSempre(feitos) {
        status = Permissoes.aplicaveis(comPonto).map { it to Permissoes.ok(contexto, it, feitos) }
        restritas = Permissoes.estadoRestritas(contexto, Permissoes.FEITO_RESTRITAS in feitos, viuFaltar, tentouEscuta)
        if (restritas == EstadoRestritas.FALTA) viuFaltar = true
        dicasFeitas = dicas.filter { Permissoes.feita(contexto, it, feitos) }.map { Permissoes.chave(it) }.toSet()
    }
    LifecycleResumeEffect(Unit) {
        SentinelaService.pedirReconexao(contexto)
        onPauseOrDispose { }
    }
    val pedirNotificacoes = rememberPedirNotificacoes()
    PermissoesTela(
        feitos = feitos,
        dicasFeitas = dicasFeitas,
        onFeito = { k, v -> escopo.launch { grafo.repo.atualizar { d -> d.copy(ajustes = d.ajustes.copy(feitos = if (v) d.ajustes.feitos + k else d.ajustes.feitos - k)) } } },
        status = status,
        fabricante = fabricante,
        dicas = dicas,
        restritas = restritas,
        acessoNegadoPossivel = status.any { it.first == Requisito.ESCUTA && !it.second } && Permissoes.podeTerAcessoNegado(contexto),
        onRestritas = { Permissoes.abrirInformacoes(contexto) },
        onPermitir = { r ->
            if (r == Requisito.ESCUTA) tentouEscuta = true
            if (r == Requisito.NOTIFICACOES) pedirNotificacoes() else Permissoes.abrir(contexto, r)
        },
        onDica = { d -> Permissoes.abrirPrimeiro(contexto, d.atalhos) },
        onTestar = { grafo.coordenador.testar(null) },
        onTestarBloqueado = {
            grafo.coordenador.testarComTelaBloqueada(10)
            Toast.makeText(contexto, "Bloqueie o celular agora. O alerta toca em 10 segundos.", Toast.LENGTH_LONG).show()
        },
        onVoltar = { nav.popBackStack() }
    )
}

@Composable
private fun DiagnosticoRota(nav: NavController) {
    val contexto = LocalContext.current
    val grafo = LocalGrafo.current
    val escopo = rememberCoroutineScope()
    var itens by remember { mutableStateOf(Diagnostico.verificar(contexto, grafo)) }
    var teste by remember { mutableStateOf<TesteEscuta>(TesteEscuta.NaoFeito) }
    val conectada by SentinelaService.conectada.collectAsStateWithLifecycle()
    LifecycleResumeEffect(conectada) {
        itens = Diagnostico.verificar(contexto, grafo)
        onPauseOrDispose { }
    }
    DiagnosticoTela(
        itens = itens,
        teste = teste,
        acoes = AcoesDiagnostico(
            corrigir = { c ->
                when (c) {
                    Correcao.PERMISSOES -> nav.navigate(MainActivity.DESTINO_PERMISSOES)
                    Correcao.RELIGAR_ESCUTA -> {
                        SentinelaService.pedirReconexao(contexto)
                        escopo.launch {
                            kotlinx.coroutines.delay(1500)
                            itens = Diagnostico.verificar(contexto, grafo)
                        }
                    }
                    Correcao.REGRAS -> nav.navigate(Aba.ALERTAS.rota)
                    Correcao.NENHUMA -> Unit
                }
            },
            testarEscuta = {
                teste = TesteEscuta.Rodando
                escopo.launch {
                    val ms = Diagnostico.testarEscuta(grafo)
                    teste = if (ms != null) TesteEscuta.Ok(ms) else TesteEscuta.Falhou
                    grafo.historico.registrar(
                        TipoEvento.TESTE, if (ms != null) Nivel.OK else Nivel.ERRO,
                        if (ms != null) "Teste da escuta: funcionou" else "Teste da escuta: falhou",
                        if (ms != null) "A notificação de teste foi percebida em $ms ms." else "A escuta não percebeu a notificação de teste em 6 segundos."
                    )
                    itens = Diagnostico.verificar(contexto, grafo)
                }
            },
            testarAlerta = { grafo.coordenador.testar(null) },
            testarBloqueado = {
                grafo.coordenador.testarComTelaBloqueada(10)
                Toast.makeText(contexto, "Bloqueie o celular agora. O alerta toca em 10 segundos.", Toast.LENGTH_LONG).show()
            },
            voltar = { nav.popBackStack() }
        )
    )
}

// ------------------------------------------------------------------ primeiros passos

@Composable
private fun BoasVindasRota() {
    val contexto = LocalContext.current
    val grafo = LocalGrafo.current
    val escopo = rememberCoroutineScope()
    val dados by grafo.repo.dados.collectAsStateWithLifecycle()
    val previa by grafo.sirene.previa.collectAsStateWithLifecycle()
    var passo by rememberSaveable { mutableIntStateOf(0) }
    val apps by produceState(initialValue = emptyList<ItemApp>()) {
        value = withContext(Dispatchers.IO) {
            Apps.sugeridos.filter { Apps.instalado(contexto, it.pacote) }
                .map { ItemApp(it.pacote, Apps.nome(contexto, it.pacote), Apps.icone(contexto, it.pacote)) }
        }
    }
    val todosApps by produceState<List<ItemApp>?>(initialValue = null) {
        value = withContext(Dispatchers.IO) {
            Apps.comIcone(contexto).map { ItemApp(it.pacote, it.nome, Apps.icone(contexto, it.pacote)) }
        }
    }
    val regraPadrao = dados.regras.firstOrNull { it.id == Regra.ID_PADRAO } ?: dados.regras.firstOrNull() ?: Regra.padrao()
    var escolhidos by rememberSaveable { mutableStateOf<Set<String>?>(null) }
    LaunchedEffect(apps) {
        if (escolhidos == null && apps.isNotEmpty()) {
            val instalados = apps.map { it.pacote }.toSet()
            val atuais = regraPadrao.apps.filter { it in instalados }.toSet()
            escolhidos = atuais.ifEmpty { setOf(apps.first().pacote) }
        }
    }
    // Guardado em texto para sobreviver à ida às configurações do Android.
    var servicoTexto by rememberSaveable { mutableStateOf<String?>(null) }
    val servico = remember(servicoTexto) { servicoTexto?.let { Repositorio.JSON.decodeFromString(Plantao.serializer(), it) } }
    fun guardarServico(p: Plantao?) {
        servicoTexto = p?.let { Repositorio.JSON.encodeToString(Plantao.serializer(), it) }
    }
    // Tentou liberar o acesso às notificações e voltou sem conseguir: mostra os passos.
    var tentouEscuta by rememberSaveable { mutableStateOf(false) }
    var status by remember { mutableStateOf(Permissoes.aplicaveis().map { it to Permissoes.ok(contexto, it) }) }
    val feitos = dados.ajustes.feitos
    val fabricante = remember { Permissoes.fabricante() }
    val dicas = remember { Permissoes.dicas(contexto, fabricante) }
    val passos = passosVisiveis(dicas.isNotEmpty())
    var viuFaltar by rememberSaveable { mutableStateOf(false) }
    var restritas by remember { mutableStateOf(EstadoRestritas.NAO_PRECISA) }
    var acessoNegado by remember { mutableStateOf(false) }
    var dicasFeitas by remember { mutableStateOf(emptySet<String>()) }
    ConferirSempre(passo, feitos) {
        status = Permissoes.aplicaveis().map { it to Permissoes.ok(contexto, it, feitos) }
        restritas = Permissoes.estadoRestritas(contexto, Permissoes.FEITO_RESTRITAS in feitos, viuFaltar, tentouEscuta)
        if (restritas == EstadoRestritas.FALTA) viuFaltar = true
        // Depois de liberado continua à vista, com o check.
        acessoNegado = Permissoes.podeTerAcessoNegado(contexto) || (viuFaltar && restritas == EstadoRestritas.LIBERADA)
        dicasFeitas = dicas.filter { Permissoes.feita(contexto, it, feitos) }.map { Permissoes.chave(it) }.toSet()
    }
    val pedirNotificacoes = rememberPedirNotificacoes()
    val mudar: ((Ajustes) -> Ajustes) -> Unit = { f -> escopo.launch { grafo.repo.atualizar { d -> d.copy(ajustes = f(d.ajustes)) } } }
    fun salvarRegra(f: (Regra) -> Regra) {
        escopo.launch {
            grafo.repo.atualizar { d ->
                val atual = d.regras.firstOrNull { it.id == regraPadrao.id } ?: regraPadrao
                d.copy(regras = d.regras.filterNot { it.id == atual.id }.let { listOf(f(atual)) + it })
            }
        }
    }
    // Qual dos três sons está recebendo o som do celular.
    var somDe by rememberSaveable { mutableStateOf(QualSom.MENSAGEM) }
    val proprio = rememberSomProprio { s ->
        mudar { a -> somDe.mudar(a) { it.copy(som = s, tocarSom = true) } }
        grafo.sirene.previa(s, somDe.toque(dados.ajustes).volume)
    }
    BackHandler(enabled = passo > 0) { passo = passos[passos.indexOf(passo) - 1] }
    BoasVindasTela(
        e = EstadoBoasVindas(
            passo = passo,
            apps = apps,
            todosApps = todosApps,
            appsEscolhidos = escolhidos ?: regraPadrao.apps,
            permissoes = status,
            restritas = restritas,
            acessoNegadoPossivel = acessoNegado,
            fabricante = fabricante,
            dicas = dicas,
            dicasFeitas = dicasFeitas,
            ajustes = dados.ajustes,
            ouvindo = previa,
            servico = servico
        ),
        acoes = AcoesBoasVindas(
            alternarApp = { pkg, v -> escolhidos = (escolhidos ?: emptySet()).let { if (v) it + pkg else it - pkg } },
            permitir = { r ->
                if (r == Requisito.ESCUTA) tentouEscuta = true
                if (r == Requisito.NOTIFICACOES) pedirNotificacoes() else Permissoes.abrir(contexto, r)
            },
            restritas = { Permissoes.abrirInformacoes(contexto) },
            feito = { k, v -> mudar { a -> a.copy(feitos = if (v) a.feitos + k else a.feitos - k) } },
            dica = { d -> Permissoes.abrirPrimeiro(contexto, d.atalhos) },
            escolherSom = { q, s ->
                if (previa == s) {
                    grafo.sirene.pararPrevia()
                } else {
                    mudar { a -> q.mudar(a) { it.copy(som = s, tocarSom = true) } }
                    grafo.sirene.previa(s, q.toque(dados.ajustes).volume)
                }
            },
            adicionarSom = { q -> somDe = q; proprio.adicionar() },
            ligarSom = { q, v -> mudar { q.ligar(it, v) } },
            escolherPonto = { pkg -> mudar { it.copy(appPonto = pkg) } },
            ligarServico = { v ->
                guardarServico(
                    if (v) EditorViewModel.comoServico(
                        Plantao(id = UUID.randomUUID().toString(), nome = "Serviço", cor = 1, criadoEm = System.currentTimeMillis())
                    ) else null
                )
            },
            mudarTema = { t -> mudar { it.copy(tema = t) } },
            mudarServico = { f -> servico?.let { guardarServico(f(it)) } },
            testar = { grafo.coordenador.testar(regraPadrao.id) },
            testarBloqueado = {
                grafo.coordenador.testarComTelaBloqueada(10)
                Toast.makeText(contexto, "Bloqueie o celular agora. O alerta toca em 10 segundos.", Toast.LENGTH_LONG).show()
            },
            avancar = {
                grafo.sirene.pararPrevia()
                if (passo == 1) escolhidos?.let { e -> if (e.isNotEmpty()) salvarRegra { it.copy(apps = e) } }
                if (passo < PASSOS_BOAS_VINDAS - 1) passo = passos[passos.indexOf(passo) + 1]
            },
            voltar = {
                grafo.sirene.pararPrevia()
                if (passo > 0) passo = passos[passos.indexOf(passo) - 1]
            },
            concluir = { depois ->
                grafo.sirene.pararPrevia()
                if (depois == DepoisDasBoasVindas.NOVO_PLANTAO) MainActivity.destinoPendente = "plantao/novo"
                // Escopo do app, não desta tela: marcar os primeiros passos como
                // concluídos tira esta tela da composição e cancelaria o escopo dela.
                grafo.escopo.launch {
                    if (servico != null && servico.dias.isNotEmpty()) grafo.coordenador.salvarPlantao(servico)
                    if (depois == DepoisDasBoasVindas.COMECAR_AGORA) {
                        grafo.coordenador.comecarAgora(grafo.repo.dados.value.ajustes.duracaoRapidoMin)
                    }
                    grafo.historico.registrar(TipoEvento.SISTEMA, Nivel.OK, "Primeiros passos concluídos", null)
                    grafo.repo.atualizar { d -> d.copy(ajustes = d.ajustes.copy(boasVindasConcluida = true)) }
                }
            }
        )
    )
}
