package com.plantaoseguro.ui.som

import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.plantaoseguro.modelo.Ajustes
import com.plantaoseguro.modelo.MomentoPlantao
import com.plantaoseguro.modelo.Toque
import com.plantaoseguro.sirene.Catalogo
import com.plantaoseguro.ui.comum.IconeRedondo
import com.plantaoseguro.ui.tema.Extras

/** Os três sons que o app toca, cada um com nome que diz quando ele toca. */
enum class QualSom(val titulo: String, val explicacao: String, val momento: MomentoPlantao?) {
    MENSAGEM("Mensagem no plantão", "Toca quando chega mensagem de trabalho.", null),
    COMECO("Começo do plantão", "Alarme na hora em que o plantão começa.", MomentoPlantao.COMECO),
    FIM("Fim do plantão", "Alarme na hora em que o plantão termina.", MomentoPlantao.FIM);

    fun toque(a: Ajustes): Toque = if (momento == null) a.toquePadrao else a.alarme(momento).toque

    fun ligado(a: Ajustes): Boolean = momento == null || a.alarme(momento).ligado

    fun mudar(a: Ajustes, f: (Toque) -> Toque): Ajustes = when (this) {
        MENSAGEM -> a.copy(toquePadrao = f(a.toquePadrao))
        COMECO -> a.copy(alarmeComeco = a.alarmeComeco.copy(toque = f(a.alarmeComeco.toque)))
        FIM -> a.copy(alarmeFim = a.alarmeFim.copy(toque = f(a.alarmeFim.toque)))
    }

    fun ligar(a: Ajustes, v: Boolean): Ajustes = when (this) {
        MENSAGEM -> a
        COMECO -> a.copy(alarmeComeco = a.alarmeComeco.copy(ligado = v))
        FIM -> a.copy(alarmeFim = a.alarmeFim.copy(ligado = v))
    }
}

/** "Ligado no começo e no fim" — resumo dos alarmes do plantão. */
fun resumoAlarmes(a: Ajustes): String = when {
    a.alarmeComeco.ligado && a.alarmeFim.ligado -> "Ligado no começo e no fim."
    a.alarmeComeco.ligado -> "Ligado só no começo."
    a.alarmeFim.ligado -> "Ligado só no fim."
    else -> "Desligado."
}

class AcoesCentralSons(
    val ligar: (QualSom, Boolean) -> Unit = { _, _ -> },
    val ouvir: (QualSom) -> Unit = {},
    val trocar: (QualSom) -> Unit = {},
    val ajustar: (QualSom) -> Unit = {},
    val toquesDoCelular: (QualSom) -> Unit = {},
    val arquivoDoCelular: (QualSom) -> Unit = {}
)

/** Aba Sons: tudo que toca, num lugar só. */
@Composable
fun CentralSonsTela(a: Ajustes, ouvindo: QualSom?, acoes: AcoesCentralSons) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 4.dp)) {
                Text("Sons", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Escolha o que toca em cada momento: som do app, do celular ou uma música.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        items(QualSom.entries, key = { it.name }) { q ->
            CartaoMomento(q, q.toque(a), q.ligado(a), ouvindo == q, acoes)
        }
    }
}

@Composable
private fun CartaoMomento(q: QualSom, t: Toque, ligado: Boolean, ouvindo: Boolean, acoes: AcoesCentralSons) {
    val (icone, cor) = visual(q)
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconeRedondo(icone, cor, cor.copy(alpha = 0.14f), 44)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(q.titulo, style = MaterialTheme.typography.titleMedium)
                    Text(q.explicacao, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (q.momento != null) {
                    Spacer(Modifier.width(10.dp))
                    Switch(
                        checked = ligado,
                        onCheckedChange = { acoes.ligar(q, it) },
                        modifier = Modifier.semantics { contentDescription = "Alarme: ${q.titulo}" }
                    )
                }
            }
            if (ligado) SomDoMomento(q, t, ouvindo, acoes)
        }
    }
}

@Composable
private fun ColumnScope.SomDoMomento(q: QualSom, t: Toque, ouvindo: Boolean, acoes: AcoesCentralSons) {
    Spacer(Modifier.height(14.dp))
    Text(
        if (t.tocarSom) Catalogo.nome(t.som) else "Só vibração",
        style = MaterialTheme.typography.headlineMedium
    )
    Text(
        (if (t.tocarSom) "Volume ${t.volume}%, " else "") + duracaoToque(t),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(
            onClick = { acoes.trocar(q) },
            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Extras.cores.sinal, contentColor = Extras.cores.noSinal)
        ) { Text("Trocar som") }
        OutlinedButton(
            onClick = { acoes.ouvir(q) },
            enabled = t.tocarSom,
            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
        ) {
            Icon(if (ouvindo) Icons.Rounded.Stop else Icons.Rounded.PlayArrow, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text(if (ouvindo) "Parar" else "Ouvir")
        }
    }
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        BotaoDoCelular(Icons.Rounded.PhoneAndroid, "Do celular", Modifier.weight(1f)) { acoes.toquesDoCelular(q) }
        BotaoDoCelular(Icons.Rounded.LibraryMusic, "Música", Modifier.weight(1f)) { acoes.arquivoDoCelular(q) }
    }
    TextButton(onClick = { acoes.ajustar(q) }, modifier = Modifier.fillMaxWidth()) {
        Text("Volume, vibração e duração")
    }
}

@Composable
private fun BotaoDoCelular(icone: ImageVector, texto: String, modifier: Modifier, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = modifier.heightIn(min = 48.dp)) {
        Icon(icone, contentDescription = null)
        Spacer(Modifier.width(6.dp))
        Text(texto)
    }
}

@Composable
private fun visual(q: QualSom): Pair<ImageVector, Color> = when (q) {
    QualSom.MENSAGEM -> Icons.Rounded.NotificationsActive to MaterialTheme.colorScheme.error
    QualSom.COMECO -> Icons.Rounded.WbSunny to Extras.cores.sinal
    QualSom.FIM -> Icons.Rounded.Flag to Extras.cores.ok
}
