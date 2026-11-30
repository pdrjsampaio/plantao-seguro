package com.plantaoseguro.ui.boasvindas

import androidx.compose.animation.animateContentSize
import com.plantaoseguro.ui.sons.LinhasSomProprio
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material3.TextButton
import com.plantaoseguro.ui.permissoes.BotoesFeito
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.plantaoseguro.modelo.Plantao
import com.plantaoseguro.modelo.SomRef
import com.plantaoseguro.nucleo.Texto
import com.plantaoseguro.sirene.CategoriaSom
import com.plantaoseguro.sirene.Catalogo
import com.plantaoseguro.sirene.SomEmbutido
import com.plantaoseguro.sistema.Permissoes
import com.plantaoseguro.sistema.Requisito
import com.plantaoseguro.ui.apps.ItemApp
import com.plantaoseguro.ui.apps.pareceAppDePonto
import com.plantaoseguro.ui.comum.Divisoria
import com.plantaoseguro.ui.comum.IconeRedondo
import com.plantaoseguro.ui.comum.LinhaExpandir
import com.plantaoseguro.ui.permissoes.GuiaRestritas
import com.plantaoseguro.ui.permissoes.iconeDe
import com.plantaoseguro.ui.plantao.Semanal
import com.plantaoseguro.ui.plantao.SomDoCelular
import com.plantaoseguro.ui.som.QualSom
import com.plantaoseguro.ui.tema.Extras
import com.plantaoseguro.util.Formato

/** Sons mostrados de saída; os outros aparecem em "Mais sons". */
val SONS_INICIAIS = listOf("sirene_classica", "alarme_incendio", "chamada_enfermagem", "bipe_pager")

private fun sonsIniciais(q: QualSom): List<SomEmbutido> = when (q) {
    QualSom.MENSAGEM -> SONS_INICIAIS.mapNotNull { Catalogo.porId(it) }
    QualSom.COMECO -> Catalogo.sons.filter { it.categoria == CategoriaSom.COMECO }.take(4)
    QualSom.FIM -> Catalogo.sons.filter { it.categoria == CategoriaSom.FIM }.take(4)
}

// ------------------------------------------------------------------ peças

/** Cabeçalho de cada passo: ícone grande, título e uma frase. */
@Composable
private fun Cabecalho(icone: ImageVector, cor: Color, titulo: String, texto: String) {
    Box(
        Modifier.size(68.dp).background(
            Brush.linearGradient(listOf(cor.copy(alpha = 0.32f), cor.copy(alpha = 0.10f))), MaterialTheme.shapes.large
        ),
        contentAlignment = Alignment.Center
    ) { Icon(icone, contentDescription = null, tint = cor, modifier = Modifier.size(34.dp)) }
    Spacer(Modifier.height(18.dp))
    Text(titulo, style = MaterialTheme.typography.headlineLarge)
    Spacer(Modifier.height(6.dp))
    Text(texto, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(20.dp))
}

@Composable
private fun Cartao(modifier: Modifier = Modifier, conteudo: @Composable () -> Unit) {
    Surface(
        modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer
    ) { Column { conteudo() } }
}

@Composable
private fun IconeApp(app: ItemApp) {
    if (app.icone != null) {
        Image(app.icone, contentDescription = null, modifier = Modifier.size(42.dp))
    } else {
        Box(
            Modifier.size(42.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
            contentAlignment = Alignment.Center
        ) { Text(app.nome.take(1), style = MaterialTheme.typography.titleMedium) }
    }
}

/** Lista de apps com os principais à vista e o resto, com busca, em "Mais opções". */
@Composable
private fun ListaApps(
    principais: List<ItemApp>,
    todos: List<ItemApp>?,
    marcado: (String) -> Boolean,
    unico: Boolean,
    onMudar: (String, Boolean) -> Unit
) {
    var mais by rememberSaveable { mutableStateOf(false) }
    var busca by rememberSaveable { mutableStateOf("") }
    // Um app escolhido na lista completa continua à vista quando ela fecha.
    val fora = todos.orEmpty().filter { t -> marcado(t.pacote) && principais.none { it.pacote == t.pacote } }
    val aVista = principais + fora
    Cartao {
        aVista.forEachIndexed { i, app ->
            if (i > 0) Divisoria()
            LinhaApp(app, marcado(app.pacote), unico) { onMudar(app.pacote, it) }
        }
        if (aVista.isNotEmpty()) Divisoria()
        LinhaExpandir("Mais opções", "Todos os apps do celular", mais) { mais = !mais }
    }
    if (!mais) return
    Spacer(Modifier.height(12.dp))
    if (todos == null) {
        Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    OutlinedTextField(
        value = busca,
        onValueChange = { busca = it },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
        placeholder = { Text("Buscar app") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(12.dp))
    val resto = todos.filter { t ->
        aVista.none { it.pacote == t.pacote } && (busca.isBlank() || Texto.normalizar(t.nome).contains(Texto.normalizar(busca)))
    }
    Cartao {
        if (resto.isEmpty()) Text("Nenhum app encontrado.", modifier = Modifier.padding(20.dp))
        resto.forEachIndexed { i, app ->
            if (i > 0) Divisoria()
            LinhaApp(app, marcado(app.pacote), unico) { onMudar(app.pacote, it) }
        }
    }
}

@Composable
private fun LinhaApp(app: ItemApp, marcado: Boolean, unico: Boolean, onMudar: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(if (marcado) MaterialTheme.colorScheme.primary.copy(alpha = 0.10f) else Color.Transparent)
            .toggleable(value = marcado, role = if (unico) Role.RadioButton else Role.Checkbox, onValueChange = onMudar)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconeApp(app)
        Spacer(Modifier.width(14.dp))
        Text(app.nome, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        if (unico) RadioButton(selected = marcado, onClick = null) else Checkbox(checked = marcado, onCheckedChange = null)
    }
}

// ------------------------------------------------------------------ passos

@Composable
internal fun PassoIntro(animar: Boolean) {
    CelularTocando(animar)
    Spacer(Modifier.height(22.dp))
    Text("Plantão Seguro", style = MaterialTheme.typography.displaySmall)
    Spacer(Modifier.height(8.dp))
    Text(
        "Durante o plantão, o app toca um alarme quando chega mensagem de trabalho.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(18.dp))
    Cartao {
        Vantagem(Icons.Rounded.NotificationsActive, Extras.cores.sinal, "Você escolhe os horários e os apps", "Fora do plantão, o celular fica normal.")
        Divisoria()
        Vantagem(Icons.Rounded.WbSunny, Extras.cores.aviso, "Avisa quando começa e termina", "E tem um botão para abrir o ponto.")
        Divisoria()
        Vantagem(Icons.Rounded.Lock, Extras.cores.ok, "Privacidade", "O app não guarda nem envia suas mensagens.")
    }
}

@Composable
private fun Vantagem(icone: ImageVector, cor: Color, titulo: String, texto: String) {
    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        IconeRedondo(icone, cor, cor.copy(alpha = 0.14f), 44)
        Spacer(Modifier.width(14.dp))
        Column {
            Text(titulo, style = MaterialTheme.typography.titleMedium)
            Text(texto, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
internal fun PassoApps(e: EstadoBoasVindas, acoes: AcoesBoasVindas) {
    Cabecalho(Icons.Rounded.Apps, MaterialTheme.colorScheme.primary, "Quais apps você usa no trabalho?", "O alarme toca quando chegar mensagem neles.")
    ListaApps(e.apps.take(5), e.todosApps, { it in e.appsEscolhidos }, unico = false) { pkg, v -> acoes.alternarApp(pkg, v) }
}

@Composable
internal fun PassoPermissoes(e: EstadoBoasVindas, acoes: AcoesBoasVindas) {
    val essenciais = e.permissoes.filter { it.first.essencial }
    val feitas = essenciais.count { it.second }
    Cabecalho(
        Icons.Rounded.Lock, Extras.cores.aviso,
        if (feitas == essenciais.size) "Tudo liberado" else "Permissões",
        "$feitas de ${essenciais.size} liberadas. Toque em Permitir, ligue a opção e volte."
    )
    if (e.acessoNegadoPossivel) {
        GuiaRestritas(
            e.restritas, Permissoes.passosRestritas(e.fabricante), acoes.restritas,
            { acoes.feito(Permissoes.FEITO_RESTRITAS, it) },
            marcado = Permissoes.FEITO_RESTRITAS in e.ajustes.feitos
        )
        Spacer(Modifier.height(14.dp))
    }
    Cartao {
        // Ordem fixa: se a lista mudasse ao liberar, o próximo toque cairia em outro item.
        e.permissoes.forEachIndexed { i, (r, ok) ->
            if (i > 0) Divisoria()
            LinhaPermissao(
                r, ok, { acoes.permitir(r) },
                onFeito = if (r == Requisito.SEM_PAUSA) ({ acoes.feito(Permissoes.FEITO_SEM_PAUSA, true) }) else null,
                onDesfazer = if (r == Requisito.SEM_PAUSA && Permissoes.FEITO_SEM_PAUSA in e.ajustes.feitos) ({ acoes.feito(Permissoes.FEITO_SEM_PAUSA, false) }) else null
            )
        }
    }
}

@Composable
private fun LinhaPermissao(r: Requisito, ok: Boolean, onPermitir: () -> Unit, onFeito: (() -> Unit)?, onDesfazer: (() -> Unit)?) {
    val cor = if (ok) Extras.cores.ok else Extras.cores.aviso
    Row(Modifier.fillMaxWidth().animateContentSize().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        IconeRedondo(if (ok) Icons.Rounded.CheckCircle else iconeDe(r), cor, cor.copy(alpha = 0.14f), 44)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(r.titulo, style = MaterialTheme.typography.titleMedium)
            if (!ok) {
                Text(r.porque, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (onFeito != null) {
                    BotoesFeito("Abrir", onPermitir, onFeito)
                } else {
                    FilledTonalButton(onClick = onPermitir, modifier = Modifier.padding(top = 8.dp)) { Text("Permitir") }
                }
            }
        }
        if (ok && onDesfazer != null) TextButton(onClick = onDesfazer) { Text("Desfazer") }
    }
}

@Composable
internal fun PassoFabricante(e: EstadoBoasVindas, acoes: AcoesBoasVindas) {
    val feitas = e.dicas.count { Permissoes.chave(it) in e.dicasFeitas }
    Cabecalho(
        Icons.Rounded.PhoneAndroid, if (feitas == e.dicas.size) Extras.cores.ok else MaterialTheme.colorScheme.primary,
        "Ajustes do celular",
        "$feitas de ${e.dicas.size} feitos. Ajuste no celular e toque em Feito."
    )
    e.dicas.forEachIndexed { i, d ->
        val feita = Permissoes.chave(d) in e.dicasFeitas
        val marcada = Permissoes.chave(d) in e.ajustes.feitos
        val cor = if (feita) Extras.cores.ok else MaterialTheme.colorScheme.primary
        if (i > 0) Spacer(Modifier.height(12.dp))
        Cartao {
            Row(Modifier.animateContentSize().padding(16.dp), verticalAlignment = if (feita) Alignment.CenterVertically else Alignment.Top) {
                Box(Modifier.size(36.dp).background(cor.copy(alpha = 0.16f), CircleShape), contentAlignment = Alignment.Center) {
                    if (feita) Icon(Icons.Rounded.CheckCircle, contentDescription = "Feito", tint = cor, modifier = Modifier.size(22.dp))
                    else Text("${i + 1}", style = MaterialTheme.typography.titleMedium, color = cor)
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(d.titulo, style = MaterialTheme.typography.titleMedium)
                    if (!feita) {
                        Text(d.passos, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        BotoesFeito("Abrir".takeIf { d.atalhos.isNotEmpty() }, { acoes.dica(d) }) { acoes.feito(Permissoes.chave(d), true) }
                    }
                }
                if (feita && marcada) TextButton(onClick = { acoes.feito(Permissoes.chave(d), false) }) { Text("Desfazer") }
            }
        }
    }
}

@Composable
internal fun PassoSons(e: EstadoBoasVindas, acoes: AcoesBoasVindas) {
    Cabecalho(
        Icons.AutoMirrored.Rounded.VolumeUp, Extras.cores.sinal, "Sons",
        "Toque em um som para ouvir e escolher."
    )
    var aberto by rememberSaveable { mutableStateOf(QualSom.MENSAGEM) }
    QualSom.entries.forEachIndexed { i, q ->
        if (i > 0) Spacer(Modifier.height(12.dp))
        CartaoSom(q, e, aberto == q, acoes) { aberto = q }
    }
}

@Composable
private fun CartaoSom(q: QualSom, e: EstadoBoasVindas, aberto: Boolean, acoes: AcoesBoasVindas, onAbrir: () -> Unit) {
    val ligado = q.ligado(e.ajustes)
    val som = q.toque(e.ajustes).som
    val (icone, cor) = when (q) {
        QualSom.MENSAGEM -> Icons.Rounded.NotificationsActive to MaterialTheme.colorScheme.error
        QualSom.COMECO -> Icons.Rounded.WbSunny to Extras.cores.sinal
        QualSom.FIM -> Icons.Rounded.Flag to Extras.cores.ok
    }
    var mais by rememberSaveable(q.name) { mutableStateOf(false) }
    Surface(
        Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = if (aberto && ligado) BorderStroke(2.dp, cor.copy(alpha = 0.6f)) else null
    ) {
        Column {
            Row(
                Modifier.fillMaxWidth().selectable(selected = aberto, onClick = onAbrir).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconeRedondo(icone, cor, cor.copy(alpha = 0.14f), 44)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(q.titulo, style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (ligado) Catalogo.nome(som) else "Desligado",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (q.momento != null) {
                    Switch(
                        checked = ligado,
                        onCheckedChange = { acoes.ligarSom(q, it) },
                        modifier = Modifier.semantics { contentDescription = "Alarme: ${q.titulo}" }
                    )
                }
            }
            if (!aberto || !ligado) return@Column
            val iniciais = sonsIniciais(q)
            val escolhidoFora = (som as? SomRef.Embutido)?.let { s -> Catalogo.porId(s.id) }?.takeIf { it !in iniciais }
            (iniciais + listOfNotNull(escolhidoFora)).forEach { LinhaSom(it, som, e.ouvindo, cor) { s -> acoes.escolherSom(q, s) } }
            if (som !is SomRef.Embutido) LinhaSomEscolhido(som, e.ouvindo, cor) { acoes.escolherSom(q, som) }
            Divisoria()
            LinhasSomProprio({ acoes.toquesDoCelular(q) }, { acoes.arquivoDoCelular(q) })
            Divisoria()
            LinhaExpandir("Mais sons", "Todos os ${Catalogo.sons.size} sons do app, por grupo", mais) { mais = !mais }
            if (mais) {
                for (cat in CategoriaSom.entries) {
                    Text(
                        cat.titulo,
                        style = MaterialTheme.typography.titleSmall,
                        color = cor,
                        modifier = Modifier.padding(start = 20.dp, top = 14.dp, bottom = 2.dp)
                    )
                    Catalogo.sons.filter { it.categoria == cat }.forEach { LinhaSom(it, som, e.ouvindo, cor) { s -> acoes.escolherSom(q, s) } }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun LinhaSomEscolhido(som: SomRef, ouvindo: SomRef?, cor: Color, onTocar: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(cor.copy(alpha = 0.10f))
            .selectable(selected = true, role = Role.RadioButton, onClick = onTocar)
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .heightIn(min = 44.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = true, onClick = null)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(Catalogo.nome(som), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text("Do seu celular", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(if (ouvindo == som) Icons.Rounded.Stop else Icons.Rounded.PlayArrow, contentDescription = null, tint = cor)
    }
}

@Composable
private fun LinhaSom(s: SomEmbutido, atual: SomRef, ouvindo: SomRef?, cor: Color, onEscolher: (SomRef) -> Unit) {
    val ref = SomRef.Embutido(s.id)
    Row(
        Modifier
            .fillMaxWidth()
            .background(if (atual == ref) cor.copy(alpha = 0.10f) else Color.Transparent)
            .selectable(selected = atual == ref, role = Role.RadioButton) { onEscolher(ref) }
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .heightIn(min = 44.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = atual == ref, onClick = null)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(s.nome, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(s.descricao, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(
            if (ouvindo == ref) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
            contentDescription = null, tint = cor
        )
    }
}

@Composable
internal fun PassoPonto(e: EstadoBoasVindas, acoes: AcoesBoasVindas) {
    Cabecalho(
        Icons.Rounded.Schedule, MaterialTheme.colorScheme.primary, "Ponto e horário de serviço",
        "Opcional. Se não usar, toque em Continuar."
    )
    Text("App do ponto", style = MaterialTheme.typography.titleMedium)
    Text(
        "Um botão na tela do alarme abre esse app.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(10.dp))
    ListaApps(
        e.todosApps.orEmpty().filter { pareceAppDePonto(it.nome) }.take(4),
        e.todosApps, { it == e.appPonto }, unico = true
    ) { pkg, v -> acoes.escolherPonto(if (v) pkg else null) }
    if (e.appPonto != null) {
        Spacer(Modifier.height(8.dp))
        Text(
            "Para não usar, toque de novo no app.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    Spacer(Modifier.height(26.dp))
    Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainer) {
        Column {
            Row(
                Modifier
                    .fillMaxWidth()
                    .toggleable(value = e.servico != null, role = Role.Switch) { acoes.ligarServico(it) }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconeRedondo(Icons.Rounded.Work, Extras.cores.ok, Extras.cores.ok.copy(alpha = 0.14f), 44)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text("Horário de serviço", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Tira o celular do mudo e do Não Perturbe no horário de trabalho. Depois volta como estava.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(10.dp))
                Switch(checked = e.servico != null, onCheckedChange = null)
            }
            if (e.servico != null) {
                Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) { Semanal(e.servico, acoes.mudarServico) }
            }
        }
    }
    if (e.servico != null) {
        Spacer(Modifier.height(12.dp))
        Cartao {
            LinhaLigar(Icons.AutoMirrored.Rounded.VolumeUp, "Tirar do silencioso", e.servico.tirarDoSilencioso) { v ->
                acoes.mudarServico { it.copy(tirarDoSilencioso = v) }
            }
            Divisoria()
            LinhaLigar(Icons.Rounded.DoNotDisturbOn, "Desligar o Não Perturbe", e.servico.desligarNaoPerturbe) { v ->
                acoes.mudarServico { it.copy(desligarNaoPerturbe = v) }
            }
        }
    }
}

@Composable
private fun LinhaLigar(icone: ImageVector, titulo: String, ligado: Boolean, onMudar: (Boolean) -> Unit) {
    val cor = MaterialTheme.colorScheme.primary
    Row(
        Modifier.fillMaxWidth().toggleable(value = ligado, role = Role.Switch, onValueChange = onMudar).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconeRedondo(icone, cor, cor.copy(alpha = 0.12f))
        Spacer(Modifier.width(14.dp))
        Text(titulo, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(checked = ligado, onCheckedChange = null)
    }
}

@Composable
internal fun PassoPronto(e: EstadoBoasVindas, acoes: AcoesBoasVindas) {
    val faltam = e.permissoes.count { it.first.essencial && !it.second }
    Cabecalho(
        Icons.Rounded.CheckCircle, if (faltam == 0) Extras.cores.ok else Extras.cores.aviso,
        if (faltam == 0) "Tudo pronto" else "Quase pronto",
        if (faltam == 0) "Confira e faça um teste." else "Permissões que faltam: $faltam. O alarme pode não tocar. Volte ao passo 3."
    )
    val nomes = (e.todosApps.orEmpty() + e.apps).distinctBy { it.pacote }.filter { it.pacote in e.appsEscolhidos }.map { it.nome }
    Cartao {
        Resumo(Icons.Rounded.Apps, "Apps", nomes.joinToString(", ").ifEmpty { "${e.appsEscolhidos.size} escolhido(s)" })
        for (q in QualSom.entries) {
            Divisoria()
            Resumo(
                when (q) {
                    QualSom.MENSAGEM -> Icons.Rounded.NotificationsActive
                    QualSom.COMECO -> Icons.Rounded.WbSunny
                    QualSom.FIM -> Icons.Rounded.Flag
                },
                q.titulo, if (q.ligado(e.ajustes)) Catalogo.nome(q.toque(e.ajustes).som) else "Sem alarme"
            )
        }
        Divisoria()
        Resumo(Icons.Rounded.Schedule, "App do ponto", e.todosApps.orEmpty().firstOrNull { it.pacote == e.appPonto }?.nome ?: if (e.appPonto == null) "Não usar" else "Escolhido")
        Divisoria()
        Resumo(Icons.Rounded.Work, "Horário de serviço", e.servico?.let { resumoServico(it) } ?: "Não usar")
    }
    Spacer(Modifier.height(16.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        FilledTonalButton(onClick = acoes.testar, modifier = Modifier.weight(1f).heightIn(min = 50.dp)) { Text("Testar agora") }
        OutlinedButton(onClick = acoes.testarBloqueado, modifier = Modifier.weight(1f).heightIn(min = 50.dp)) {
            Text("Testar bloqueado", textAlign = TextAlign.Center)
        }
    }
    Text(
        "Testar bloqueado: toque, bloqueie o celular e espere 10 segundos.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 8.dp)
    )
}

private fun resumoServico(p: Plantao): String =
    if (p.dias.isEmpty()) "Nenhum dia marcado" else "${Formato.dias(p.dias)}, ${Formato.horaMin(p.inicioMin)} às ${Formato.horaMin(p.fimMin)}"

@Composable
private fun Resumo(icone: ImageVector, titulo: String, valor: String) {
    val cor = MaterialTheme.colorScheme.primary
    Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        IconeRedondo(icone, cor, cor.copy(alpha = 0.12f))
        Spacer(Modifier.width(14.dp))
        Column {
            Text(titulo, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(valor, style = MaterialTheme.typography.titleMedium)
        }
    }
}
