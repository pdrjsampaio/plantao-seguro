package com.plantaoseguro.ui.boasvindas

import com.plantaoseguro.sistema.EstadoRestritas
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import com.plantaoseguro.ui.tema.LocalEscuro
import com.plantaoseguro.modelo.Tema
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.plantaoseguro.modelo.Ajustes
import com.plantaoseguro.modelo.Plantao
import com.plantaoseguro.modelo.SomRef
import com.plantaoseguro.sistema.Dica
import com.plantaoseguro.sistema.Fabricante
import com.plantaoseguro.sistema.Requisito
import com.plantaoseguro.ui.apps.ItemApp
import com.plantaoseguro.ui.som.QualSom
import com.plantaoseguro.ui.tema.Extras

const val PASSOS_BOAS_VINDAS = 7

enum class DepoisDasBoasVindas { NOVO_PLANTAO, COMECAR_AGORA, INICIO }

@Immutable
data class EstadoBoasVindas(
    val passo: Int,
    val apps: List<ItemApp>,
    /** Todos os apps do celular; nulo enquanto carrega. */
    val todosApps: List<ItemApp>?,
    val appsEscolhidos: Set<String>,
    val permissoes: List<Pair<Requisito, Boolean>>,
    val restritas: EstadoRestritas,
    val acessoNegadoPossivel: Boolean,
    val fabricante: Fabricante,
    val dicas: List<Dica>,
    val ajustes: Ajustes,
    val ouvindo: SomRef? = null,
    val servico: Plantao? = null,
    /** Dicas já feitas (confirmadas pelo celular ou marcadas). */
    val dicasFeitas: Set<String> = emptySet()
) {
    /** Os passos que aparecem: sem ajustes do fabricante, o 3 não existe. */
    val passos: List<Int> get() = passosVisiveis(dicas.isNotEmpty())
    val appPonto: String? get() = ajustes.appPonto
}

fun passosVisiveis(temDicas: Boolean): List<Int> = (0 until PASSOS_BOAS_VINDAS).filter { it != 3 || temDicas }

class AcoesBoasVindas(
    val alternarApp: (String, Boolean) -> Unit = { _, _ -> },
    val permitir: (Requisito) -> Unit = {},
    val restritas: () -> Unit = {},
    val feito: (String, Boolean) -> Unit = { _, _ -> },
    val dica: (Dica) -> Unit = {},
    val escolherSom: (QualSom, SomRef) -> Unit = { _, _ -> },
    val toquesDoCelular: (QualSom) -> Unit = {},
    val arquivoDoCelular: (QualSom) -> Unit = {},
    val ligarSom: (QualSom, Boolean) -> Unit = { _, _ -> },
    val escolherPonto: (String?) -> Unit = {},
    val ligarServico: (Boolean) -> Unit = {},
    val mudarTema: (Tema) -> Unit = {},
    val mudarServico: ((Plantao) -> Plantao) -> Unit = {},
    val testar: () -> Unit = {},
    val testarBloqueado: () -> Unit = {},
    val avancar: () -> Unit = {},
    val voltar: () -> Unit = {},
    val concluir: (DepoisDasBoasVindas) -> Unit = {}
)

@Composable
fun BoasVindasTela(e: EstadoBoasVindas, acoes: AcoesBoasVindas, animar: Boolean = true) {
    val ultimo = e.passo == PASSOS_BOAS_VINDAS - 1
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Progresso(e.passos.indexOf(e.passo), e.passos.size, acoes.mudarTema)
        Box(Modifier.weight(1f)) {
            if (animar) {
                AnimatedContent(
                    targetState = e.passo,
                    transitionSpec = {
                        val lado = if (targetState > initialState) 1 else -1
                        (slideInHorizontally { it / 5 * lado } + fadeIn()) togetherWith fadeOut()
                    },
                    label = "passo"
                ) { p -> Passo(p, e, acoes, true) }
            } else {
                Passo(e.passo, e, acoes, false)
            }
        }
        if (ultimo) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { acoes.concluir(DepoisDasBoasVindas.NOVO_PLANTAO) },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Extras.cores.sinal, contentColor = Extras.cores.noSinal)
                ) { Text("Cadastrar meu plantão") }
                OutlinedButton(onClick = { acoes.concluir(DepoisDasBoasVindas.COMECAR_AGORA) }, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                    Text("Começar um plantão agora")
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = acoes.voltar) { Text("Voltar") }
                    TextButton(onClick = { acoes.concluir(DepoisDasBoasVindas.INICIO) }) { Text("Ir para o início") }
                }
            }
        } else {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (e.passo > 0) TextButton(onClick = acoes.voltar) { Text("Voltar") }
                Button(
                    onClick = acoes.avancar,
                    enabled = e.passo != 1 || e.appsEscolhidos.isNotEmpty(),
                    modifier = Modifier.weight(1f).height(56.dp)
                ) { Text(if (e.passo == 0) "Começar" else "Continuar") }
            }
        }
    }
}

@Composable
private fun Passo(passo: Int, e: EstadoBoasVindas, acoes: AcoesBoasVindas, animar: Boolean) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp)) {
        when (passo) {
            0 -> PassoIntro(animar)
            1 -> PassoApps(e, acoes)
            2 -> PassoPermissoes(e, acoes)
            3 -> PassoFabricante(e, acoes)
            4 -> PassoSons(e, acoes)
            5 -> PassoPonto(e, acoes)
            else -> PassoPronto(e, acoes)
        }
    }
}

/** O modo em uso fica pintado; o outro, apagado. */
@Composable
private fun OpcaoTema(icone: ImageVector, texto: String, ativo: Boolean, onClick: () -> Unit) {
    val cor = if (ativo) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(if (ativo) MaterialTheme.colorScheme.primary else Color.Transparent)
            .selectable(selected = ativo, role = Role.RadioButton, onClick = onClick)
            .heightIn(min = 44.dp)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icone, contentDescription = null, tint = cor, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(texto, style = MaterialTheme.typography.titleSmall, color = cor)
    }
}

@Composable
private fun Progresso(passo: Int, total: Int, onTema: (Tema) -> Unit) {
    val escuro = LocalEscuro.current
    Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 2.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (i in 0 until total) {
                Box(
                    Modifier
                        .weight(1f)
                        .height(5.dp)
                        .background(
                            if (i <= passo) Extras.cores.sinal else MaterialTheme.colorScheme.surfaceVariant,
                            RoundedCornerShape(3.dp)
                        )
                )
            }
        }
        Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Passo ${passo + 1} de $total",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            OpcaoTema(Icons.Rounded.LightMode, "Claro", !escuro) { onTema(Tema.CLARO) }
            Spacer(Modifier.width(4.dp))
            OpcaoTema(Icons.Rounded.DarkMode, "Escuro", escuro) { onTema(Tema.ESCURO) }
        }
    }
}
