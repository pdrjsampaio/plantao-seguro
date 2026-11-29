package com.plantaoseguro.ui.boasvindas

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.plantaoseguro.ui.tema.BarlowCondensada
import com.plantaoseguro.ui.tema.Paleta

/** Desenho da abertura: o celular de madrugada, tocando com a mensagem do plantão. */
@Composable
internal fun CelularTocando(animar: Boolean) {
    val transicao = rememberInfiniteTransition(label = "celular")
    val ondaViva by transicao.animateFloat(0f, 1f, infiniteRepeatable(tween(2600, easing = LinearEasing)), label = "onda")
    val giroVivo by transicao.animateFloat(-1.6f, 1.6f, infiniteRepeatable(tween(110), RepeatMode.Reverse), label = "giro")
    val onda = if (animar) ondaViva else 0.4f

    // A letra do desenho não cresce com a fonte do sistema: é figura, não texto.
    val densidade = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(densidade.density, 1f)) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(280.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF22386B), Color(0xFF14213F))))
                .clearAndSetSemantics { },
            contentAlignment = Alignment.TopCenter
        ) {
            Canvas(Modifier.fillMaxWidth().height(280.dp)) {
                val centro = Offset(size.width / 2, 168.dp.toPx())
                val base = 92.dp.toPx()
                drawCircle(
                    Brush.radialGradient(listOf(Paleta.Sinal.copy(alpha = 0.45f), Color.Transparent), centro, base * 1.9f),
                    base * 1.9f, centro
                )
                for (i in 0 until 3) {
                    val f = (onda + i / 3f) % 1f
                    drawCircle(
                        Paleta.SinalClaro.copy(alpha = (1f - f) * 0.55f),
                        base * (1f + f * 0.95f), centro, style = Stroke(2.5.dp.toPx())
                    )
                }
            }
            // O celular é mais alto que o quadro: a parte de baixo fica cortada de propósito.
            Box(Modifier.offset(y = 30.dp).wrapContentHeight(Alignment.Top, unbounded = true)) {
                Box(
                    Modifier
                        // Treme em rajadas, como um celular vibrando, e descansa no meio.
                        .graphicsLayer { rotationZ = if (animar && ondaViva < 0.45f) giroVivo else 0f }
                        .width(190.dp)
                        .height(330.dp)
                        .clip(RoundedCornerShape(34.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFF0B1428), Color(0xFF16264A))))
                        .border(5.dp, Color(0xFFDCE4F2), RoundedCornerShape(34.dp))
                ) {
                    TelaDoCelular()
                }
            }
        }
    }
}

@Composable
private fun TelaDoCelular() {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(15.dp))
        Box(Modifier.size(9.dp).background(Color(0xFF33456C), CircleShape))
        Spacer(Modifier.height(8.dp))
        Text("03:12", fontFamily = BarlowCondensada, fontWeight = FontWeight.Bold, fontSize = 54.sp, lineHeight = 56.sp, color = Color.White)
        Spacer(Modifier.height(12.dp))
        Row(
            Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(18.dp)).padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(34.dp).background(Paleta.Sinal, CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(9.dp))
            Column {
                Text("Plantão", fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 17.sp, color = Paleta.Tinta)
                Text("Nova mensagem", fontSize = 12.sp, lineHeight = 15.sp, color = Paleta.TintaSuave, maxLines = 1)
            }
        }
        Spacer(Modifier.height(12.dp))
        Box(
            Modifier.fillMaxWidth().height(40.dp).background(Paleta.Sinal, RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) { Text("Parar", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White) }
    }
}
