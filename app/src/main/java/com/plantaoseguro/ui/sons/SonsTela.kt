package com.plantaoseguro.ui.sons

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.clickable
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.plantaoseguro.modelo.SomRef
import com.plantaoseguro.sirene.Catalogo
import com.plantaoseguro.sirene.CategoriaSom
import com.plantaoseguro.ui.comum.BarraTopo
import com.plantaoseguro.ui.comum.Bloco
import com.plantaoseguro.ui.comum.Divisoria
import com.plantaoseguro.ui.comum.LinhaAjuste
import com.plantaoseguro.ui.comum.TituloSecao
import com.plantaoseguro.ui.tema.Extras
import kotlin.math.roundToInt

class AcoesSons(
    val escolher: (SomRef) -> Unit = {},
    val previa: (SomRef) -> Unit = {},
    val pararPrevia: () -> Unit = {},
    val volume: (Int) -> Unit = {},
    val adicionar: () -> Unit = {},
    val remover: (SomRef) -> Unit = {},
    val usar: () -> Unit = {},
    val voltar: () -> Unit = {}
)

/**
 * Biblioteca de sons. Tocar numa linha escolhe e já toca uma prévia de alguns
 * segundos no volume real do alerta.
 */
@Composable
fun SonsTela(
    selecionado: SomRef,
    previa: SomRef?,
    volume: Int,
    doCelular: List<SomRef.Sistema>,
    acoes: AcoesSons,
    meusSons: List<SomRef> = emptyList()
) {
    // Um som escolhido antes de existir a lista também aparece nela.
    val meus = if (selecionado is SomRef.Embutido || selecionado in meusSons || selecionado in doCelular) meusSons else meusSons + selecionado
    // Nulo mostra tudo; senão, o nome do grupo.
    var grupo by rememberSaveable { mutableStateOf<String?>(null) }
    Scaffold(
        topBar = { BarraTopo("Escolha o som", acoes.voltar) },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.background) {
                Column(Modifier.navigationBarsPadding().padding(start = 16.dp, end = 16.dp, bottom = 12.dp)) {
                    TextButton(onClick = acoes.adicionar, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Adicionar som")
                    }
                    Button(onClick = acoes.usar, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                        Text("Usar ${Catalogo.nome(selecionado)}", maxLines = 1)
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { pad ->
        LazyColumn(Modifier.padding(pad).fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
            item { Filtros(grupo, meus.isNotEmpty()) { grupo = it } }
            item { Volume(volume, acoes.volume) }
            if (meus.isNotEmpty() && (grupo == null || grupo == GRUPO_MEUS)) item {
                TituloSecao("Meus sons")
                Bloco {
                    meus.forEachIndexed { i, s ->
                        if (i > 0) Divisoria()
                        LinhaSom(
                            nome = Catalogo.nome(s),
                            descricao = "Adicionado por você",
                            selecionado = selecionado == s,
                            tocando = previa == s,
                            onSelecionar = { acoes.escolher(s); acoes.previa(s) },
                            onTocar = { if (previa == s) acoes.pararPrevia() else acoes.previa(s) },
                            onRemover = { acoes.remover(s) }
                        )
                    }
                }
            }
            for (cat in CategoriaSom.entries.filter { grupo == null || grupo == it.name }) {
                item {
                    TituloSecao(cat.titulo)
                    // Gravações e eletrônicos lado a lado, cada um no seu bloco.
                    for ((gravados, rotulo) in listOf(true to "Gravações e toques", false to "Feitos para o app")) {
                        val lista = Catalogo.sons.filter { it.categoria == cat && it.gravado == gravados }
                        if (lista.isEmpty()) continue
                        Text(
                            rotulo,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 20.dp, top = 4.dp, bottom = 6.dp)
                        )
                    Bloco {
                            lista.forEachIndexed { i, s ->
                                if (i > 0) Divisoria()
                                val ref = SomRef.Embutido(s.id)
                                LinhaSom(
                                    nome = s.nome,
                                    descricao = s.descricao,
                                    selecionado = selecionado == ref,
                                    tocando = previa == ref,
                                    onSelecionar = { acoes.escolher(ref); acoes.previa(ref) },
                                    onTocar = { if (previa == ref) acoes.pararPrevia() else acoes.previa(ref) }
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                    }
                }
            }
            if (doCelular.isNotEmpty() && (grupo == null || grupo == GRUPO_CELULAR)) item {
                TituloSecao("Alarmes do celular")
                Bloco {
                    doCelular.forEachIndexed { i, s ->
                        if (i > 0) Divisoria()
                        LinhaSom(
                            nome = s.nome,
                            descricao = "Alarme do celular",
                            selecionado = selecionado == s,
                            tocando = previa == s,
                            onSelecionar = { acoes.escolher(s); acoes.previa(s) },
                            onTocar = { if (previa == s) acoes.pararPrevia() else acoes.previa(s) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LinhaAdicionarSom(onClick: () -> Unit) {
    LinhaAjuste(Icons.Rounded.Add, "Adicionar som", "Um toque do celular, uma música ou um arquivo.", corIcone = Extras.cores.sinal, onClick = onClick)
}

/** De onde vem o som novo. */
@Composable
fun DialogoAdicionarSom(onToques: () -> Unit, onArquivo: () -> Unit, onFechar: () -> Unit) {
    AlertDialog(
        onDismissRequest = onFechar,
        title = { Text("Adicionar som") },
        text = {
            Column {
                OpcaoAdicionar(Icons.Rounded.PhoneAndroid, "Toque do celular") { onFechar(); onToques() }
                OpcaoAdicionar(Icons.Rounded.LibraryMusic, "Música ou arquivo") { onFechar(); onArquivo() }
            }
        },
        confirmButton = { TextButton(onClick = onFechar) { Text("Cancelar") } }
    )
}

@Composable
private fun OpcaoAdicionar(icone: ImageVector, texto: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).heightIn(min = 56.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icone, contentDescription = null, tint = Extras.cores.sinal)
        Spacer(Modifier.width(16.dp))
        Text(texto, style = MaterialTheme.typography.bodyLarge)
    }
}

/** O som foi guardado: onde usar? */
@Composable
fun DialogoUsarSom(nome: String, opcoes: List<Pair<String, () -> Unit>>, onFechar: () -> Unit) {
    AlertDialog(
        onDismissRequest = onFechar,
        title = { Text(nome, maxLines = 2) },
        text = {
            Column {
                Text("Usar em:", style = MaterialTheme.typography.bodyMedium)
                opcoes.forEach { (texto, acao) ->
                    TextButton(onClick = { acao(); onFechar() }, modifier = Modifier.fillMaxWidth()) { Text(texto) }
                }
            }
        },
        confirmButton = { TextButton(onClick = onFechar) { Text("Só guardar") } }
    )
}

private const val GRUPO_MEUS = "meus"
private const val GRUPO_CELULAR = "celular"

/** Grupos de sons numa faixa que desliza, para não procurar na lista inteira. */
@Composable
private fun Filtros(grupo: String?, comMeus: Boolean, onGrupo: (String?) -> Unit) {
    val opcoes = buildList<Pair<String?, String>> {
        add(null to "Todos")
        if (comMeus) add(GRUPO_MEUS to "Meus")
        CategoriaSom.entries.forEach { add(it.name to it.curto) }
        add(GRUPO_CELULAR to "Do celular")
    }
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        for ((valor, rotulo) in opcoes) {
            FilterChip(
                selected = grupo == valor,
                onClick = { onGrupo(valor) },
                label = { Text(rotulo) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    }
}

@Composable
private fun Volume(volume: Int, onVolume: (Int) -> Unit) {
    var valor by remember(volume) { mutableFloatStateOf(volume.toFloat()) }
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Volume", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Text("${valor.roundToInt()}%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        Slider(
            value = valor,
            onValueChange = { valor = it },
            onValueChangeFinished = { onVolume(valor.roundToInt()) },
            valueRange = 10f..100f,
            steps = 8
        )
        Text(
            "Toque num som para ouvir neste volume.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun LinhaSom(
    nome: String,
    descricao: String,
    selecionado: Boolean,
    tocando: Boolean,
    onSelecionar: () -> Unit,
    onTocar: (() -> Unit)?,
    onRemover: (() -> Unit)? = null
) {
    Row(
        Modifier
            .fillMaxWidth()
            .selectable(selected = selecionado, role = Role.RadioButton, onClick = onSelecionar)
            .padding(start = 8.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selecionado, onClick = null, modifier = Modifier.padding(start = 6.dp, end = 4.dp))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f).padding(vertical = 8.dp)) {
            Text(nome, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(descricao, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (onRemover != null) {
            IconButton(onClick = onRemover) {
                Icon(Icons.Rounded.Delete, contentDescription = "Remover $nome", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (onTocar != null) {
            IconButton(onClick = onTocar) {
                val cor = if (tocando) Extras.cores.sinal else MaterialTheme.colorScheme.primary
                Box(
                    Modifier.size(36.dp).background(cor.copy(alpha = 0.14f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (tocando) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                        contentDescription = if (tocando) "Parar prévia de $nome" else "Ouvir $nome",
                        tint = cor
                    )
                }
            }
        }
    }
}
