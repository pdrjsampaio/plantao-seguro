package com.plantaoseguro.ui.permissoes

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import com.plantaoseguro.sistema.EstadoRestritas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import com.plantaoseguro.sistema.Permissoes
import androidx.compose.material3.TextButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.HourglassDisabled
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.plantaoseguro.sistema.Dica
import com.plantaoseguro.sistema.Fabricante
import com.plantaoseguro.sistema.Requisito
import com.plantaoseguro.ui.comum.BarraTopo
import com.plantaoseguro.ui.comum.Bloco
import com.plantaoseguro.ui.comum.Divisoria
import com.plantaoseguro.ui.comum.IconeRedondo
import com.plantaoseguro.ui.comum.LinhaAjuste
import com.plantaoseguro.ui.comum.TituloSecao
import com.plantaoseguro.ui.tema.Extras

fun iconeDe(r: Requisito): ImageVector = when (r) {
    Requisito.NOTIFICACOES -> Icons.Rounded.Notifications
    Requisito.ESCUTA -> Icons.Rounded.Visibility
    Requisito.NAO_PERTURBE -> Icons.Rounded.DoNotDisturbOn
    Requisito.TELA_CHEIA -> Icons.Rounded.Fullscreen
    Requisito.BATERIA -> Icons.Rounded.BatteryChargingFull
    Requisito.ALARMES -> Icons.Rounded.Alarm
    Requisito.SEM_PAUSA -> Icons.Rounded.HourglassDisabled
    Requisito.ABRIR_APPS -> Icons.AutoMirrored.Rounded.OpenInNew
}

/**
 * "Permitir configurações restritas" vem antes do acesso às notificações em app
 * instalado por arquivo. Quando o celular não deixa conferir, a pessoa marca.
 */
@Composable
fun GuiaRestritas(
    estado: EstadoRestritas,
    passos: List<String>,
    onAbrir: () -> Unit,
    onFeito: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    /** A pessoa marcou (dá para desfazer); falso = o celular confirmou. */
    marcado: Boolean = false
) {
    var pedido by rememberSaveable { mutableStateOf(false) }
    if (estado == EstadoRestritas.NAO_PRECISA && !pedido) {
        TextButton(onClick = { pedido = true }, modifier = modifier) { Text("Apareceu \"Acesso negado\"?") }
        return
    }
    val aviso = Extras.cores.aviso
    val feito = estado == EstadoRestritas.LIBERADA
    val fundo by animateColorAsState(if (feito) MaterialTheme.colorScheme.surfaceContainer else aviso.copy(alpha = 0.14f), label = "fundo")
    // Um cartão só: ao marcar, a mensagem recolhe e sobra a linha com o check.
    Surface(modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = fundo) {
        Column(Modifier.animateContentSize().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (feito) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                    contentDescription = if (feito) "Feito" else null,
                    tint = if (feito) Extras.cores.ok else aviso,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    if (feito) "Configurações restritas" else "Libere isto antes",
                    style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f)
                )
                if (feito && marcado) TextButton(onClick = { onFeito(false) }) { Text("Desfazer") }
            }
            if (feito) return@Column
            Text(
                "Sem isso, o Android não deixa ligar o acesso às notificações.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 6.dp)
            )
            passos.forEachIndexed { i, p ->
                Row(Modifier.padding(top = 8.dp)) {
                    Text("${i + 1}.", style = MaterialTheme.typography.titleSmall, modifier = Modifier.width(24.dp))
                    Text(p, style = MaterialTheme.typography.bodyMedium)
                }
            }
            Text(
                "Não achou a opção? Toque em Permitir no Acesso às notificações, feche o aviso e volte aqui.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 10.dp)
            )
            BotoesFeito("Abrir informações do app", onAbrir) { onFeito(true) }
        }
    }
}

/** Abrir a tela do sistema e, como o app não consegue conferir, marcar como feito. */
@Composable
fun BotoesFeito(abrir: String?, onAbrir: () -> Unit, onFeito: () -> Unit) {
    FlowRow(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (abrir != null) FilledTonalButton(onClick = onAbrir) { Text(abrir) }
        OutlinedButton(onClick = onFeito) { Text("Feito") }
    }
}

@Composable
fun PermissoesTela(
    status: List<Pair<Requisito, Boolean>>,
    fabricante: Fabricante,
    dicas: List<Dica>,
    onPermitir: (Requisito) -> Unit,
    onDica: (Dica) -> Unit,
    onTestar: () -> Unit,
    onTestarBloqueado: () -> Unit,
    onVoltar: () -> Unit,
    restritas: EstadoRestritas = EstadoRestritas.NAO_PRECISA,
    acessoNegadoPossivel: Boolean = false,
    onRestritas: () -> Unit = {},
    feitos: Set<String> = emptySet(),
    dicasFeitas: Set<String> = emptySet(),
    onFeito: (String, Boolean) -> Unit = { _, _ -> }
) {
    val faltam = status.count { !it.second && it.first.essencial }
    Scaffold(
        topBar = { BarraTopo("Permissões e bateria", onVoltar) },
        containerColor = MaterialTheme.colorScheme.background
    ) { pad ->
        LazyColumn(Modifier.padding(pad).fillMaxSize(), contentPadding = PaddingValues(bottom = 32.dp)) {
            item {
                Row(Modifier.padding(horizontal = 20.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (faltam == 0) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Extras.cores.ok, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("Tudo liberado", style = MaterialTheme.typography.headlineMedium)
                    } else {
                        Text(
                            if (faltam == 1) "Falta liberar 1 item" else "Faltam liberar $faltam itens",
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }
                }
                Text(
                    "Toque em Permitir, ligue a opção do Plantão Seguro na tela que abrir e volte para cá.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
            if (acessoNegadoPossivel) {
                item {
                    GuiaRestritas(
                        restritas, Permissoes.passosRestritas(fabricante), onRestritas,
                        { onFeito(Permissoes.FEITO_RESTRITAS, it) },
                        Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp),
                        marcado = Permissoes.FEITO_RESTRITAS in feitos
                    )
                }
            }
            item {
                TituloSecao("Do Android")
                Bloco {
                    status.forEachIndexed { i, (r, ok) ->
                        if (i > 0) Divisoria()
                        LinhaRequisito(r, ok, { onPermitir(r) }) { onFeito(Permissoes.FEITO_SEM_PAUSA, true) }
                    }
                }
            }
            if (dicas.isNotEmpty()) {
                item {
                    TituloSecao("No celular ${fabricante.nome}")
                    Text(
                        "O Android não deixa o app conferir estes ajustes. Faça uma vez e pronto.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 8.dp)
                    )
                    Bloco {
                        dicas.forEachIndexed { i, d ->
                            if (i > 0) Divisoria()
                            LinhaDica(d, Permissoes.chave(d) in dicasFeitas, { onDica(d) }) { onFeito(Permissoes.chave(d), true) }
                        }
                    }
                }
            }
            item {
                TituloSecao("Teste completo")
                Bloco {
                    LinhaAjuste(
                        Icons.Rounded.NotificationsActive,
                        "Testar agora",
                        "Toca a sirene por 8 segundos.",
                        corIcone = Extras.cores.sinal,
                        onClick = onTestar
                    )
                    Divisoria()
                    LinhaAjuste(
                        Icons.Rounded.Lock,
                        "Testar com a tela bloqueada",
                        "Toque aqui, bloqueie o celular e espere 10 segundos. A sirene deve tocar e acender a tela.",
                        corIcone = Extras.cores.sinal,
                        onClick = onTestarBloqueado
                    )
                }
            }
        }
    }
}

@Composable
private fun LinhaRequisito(r: Requisito, ok: Boolean, onPermitir: () -> Unit, onFeito: () -> Unit) {
    val cor = if (ok) Extras.cores.ok else Extras.cores.aviso
    Row(Modifier.fillMaxWidth().animateContentSize().padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        IconeRedondo(iconeDe(r), cor, cor.copy(alpha = 0.13f))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(r.titulo, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            if (!ok) Text(r.porque, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (!ok && r == Requisito.SEM_PAUSA) BotoesFeito("Abrir", onPermitir, onFeito)
        }
        Spacer(Modifier.width(10.dp))
        if (ok) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = "Liberado", tint = Extras.cores.ok)
        } else if (r != Requisito.SEM_PAUSA) {
            FilledTonalButton(onClick = onPermitir) { Text("Permitir") }
        }
    }
}

@Composable
private fun LinhaDica(d: Dica, feita: Boolean, onAbrir: () -> Unit, onFeito: () -> Unit) {
    val cor = if (feita) Extras.cores.ok else MaterialTheme.colorScheme.primary
    Row(Modifier.fillMaxWidth().animateContentSize().padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        IconeRedondo(if (feita) Icons.Rounded.CheckCircle else Icons.Rounded.PhoneAndroid, cor, cor.copy(alpha = 0.12f))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(d.titulo, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            if (!feita) Text(d.passos, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (!feita) BotoesFeito("Abrir".takeIf { d.atalhos.isNotEmpty() }, onAbrir, onFeito)
        }
    }
}
