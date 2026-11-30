package com.plantaoseguro.sirene

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.OutlinedButton
import com.plantaoseguro.modelo.BotaoPonto
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.plantaoseguro.modelo.MomentoPlantao
import com.plantaoseguro.nucleo.AlertaAtivo
import com.plantaoseguro.ui.tema.BarlowCondensada
import com.plantaoseguro.util.Formato

/**
 * Alarme de começo (sol) ou fim (lua) do plantão. Calmo de propósito: o
 * vermelho e a sirene ficam só para mensagem de trabalho.
 */
@Composable
fun AlarmePlantaoTela(
    alerta: AlertaAtivo,
    volumePara: Boolean,
    onParar: () -> Unit,
    onSoParar: () -> Unit,
    animar: Boolean = true,
    /** Para e abre o app do ponto; nulo sem app escolhido. */
    onPonto: (() -> Unit)? = null,
    doisToques: Boolean = false,
    botaoPonto: BotaoPonto = BotaoPonto.GRANDE
) {
    val comeco = alerta.momento == MomentoPlantao.COMECO
    val luz = if (comeco) Color(0xFFFFA63D) else Color(0xFF5FE0B4)
    val ceu = if (comeco) listOf(Color(0xFF0B1430), Color(0xFF2B1F3F), Color(0xFF57302F))
    else listOf(Color(0xFF071422), Color(0xFF0A2A38), Color(0xFF0F4A47))
    val transicao = rememberInfiniteTransition(label = "alarme-plantao")
    val onda by transicao.animateFloat(
        0f, 1f, infiniteRepeatable(tween(3200, easing = LinearEasing)), label = "onda"
    )

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(ceu)).doisToques(onPonto.takeIf { doisToques })) {
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Relogio(Formato.hora(alerta.inicio), comeco, luz, if (animar) onda else 0.35f)
                Text(
                    alerta.tituloMomento.orEmpty(),
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    alerta.regraNome,
                    style = MaterialTheme.typography.titleLarge,
                    color = luz,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Text(
                    alerta.detalhe.orEmpty(),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFFD5DEEE),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            if (alerta.pontoNome != null) {
                Row(
                    Modifier.padding(vertical = 14.dp)
                        .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(50))
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, tint = luz, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Ao parar, abre o ${alerta.pontoNome}", style = MaterialTheme.typography.titleSmall, color = Color.White)
                }
            }
            Button(
                onClick = onParar,
                modifier = Modifier.fillMaxWidth().heightIn(min = 104.dp).semantics { contentDescription = "Parar o alarme" },
                shape = RoundedCornerShape(36.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = ceu.first())
            ) {
                Text("Parar", fontFamily = BarlowCondensada, fontWeight = FontWeight.Bold, fontSize = 42.sp)
            }
            if (alerta.pontoNome != null) {
                TextButton(onClick = onSoParar, modifier = Modifier.padding(top = 6.dp).heightIn(min = 48.dp)) {
                    Text("Parar sem abrir o ponto", color = Color.White)
                }
            }
            if (alerta.pontoNome == null && onPonto != null) BotaoDoPonto(botaoPonto, onPonto, Modifier.padding(top = 12.dp))
            if (volumePara) {
                Text(
                    "Os botões de volume também param o alarme.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFD5DEEE),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

/** Grande ou pequeno, como a pessoa escolheu; nunca maior que o Parar. */
@Composable
internal fun BotaoDoPonto(tipo: BotaoPonto, onPonto: () -> Unit, modifier: Modifier = Modifier) {
    when (tipo) {
        BotaoPonto.NAO -> Unit
        BotaoPonto.GRANDE -> OutlinedButton(
            onClick = onPonto,
            modifier = modifier.fillMaxWidth().heightIn(min = 64.dp),
            shape = RoundedCornerShape(32.dp),
            border = BorderStroke(2.dp, Color.White.copy(alpha = 0.75f)),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White.copy(alpha = 0.14f), contentColor = Color.White)
        ) {
            Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(10.dp))
            Text("Parar e abrir o ponto", style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        }
        BotaoPonto.PEQUENO -> TextButton(onClick = onPonto, modifier = modifier.heightIn(min = 48.dp)) {
            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Parar e abrir o ponto", color = Color.White, textAlign = TextAlign.Center)
        }
    }
}

internal fun Modifier.doisToques(acao: (() -> Unit)?): Modifier =
    if (acao == null) this else pointerInput(Unit) { detectTapGestures(onDoubleTap = { acao() }) }

@Composable
private fun Relogio(hora: String, comeco: Boolean, luz: Color, onda: Float) {
    Box(Modifier.widthIn(max = 330.dp).fillMaxWidth().aspectRatio(1f), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val centro = Offset(size.width / 2, size.height / 2)
            val raio = size.minDimension / 2
            drawCircle(Brush.radialGradient(listOf(luz.copy(alpha = 0.42f), Color.Transparent), centro, raio), raio, centro)
            for (i in 0 until 3) {
                val f = (onda + i / 3f) % 1f
                drawCircle(luz.copy(alpha = (1f - f) * 0.45f), raio * (0.58f + 0.4f * f), centro, style = Stroke(2.dp.toPx()))
            }
            drawCircle(Color(0xFF0A1226).copy(alpha = 0.72f), raio * 0.58f, centro)
            drawCircle(luz, raio * 0.58f, centro, style = Stroke(3.dp.toPx()))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                if (comeco) Icons.Rounded.WbSunny else Icons.Rounded.Bedtime,
                contentDescription = null, tint = luz, modifier = Modifier.size(34.dp)
            )
            Text(hora, fontFamily = BarlowCondensada, fontWeight = FontWeight.Bold, fontSize = 68.sp, lineHeight = 72.sp, color = Color.White, maxLines = 1)
        }
    }
}
