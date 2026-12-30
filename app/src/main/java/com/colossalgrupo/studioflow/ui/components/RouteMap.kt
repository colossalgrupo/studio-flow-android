package com.colossalgrupo.studioflow.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.colossalgrupo.studioflow.ui.theme.Green

/** Mapa ilustrativo, como no protótipo. O trajeto de verdade abre no app de mapas. */
@Composable
fun RouteMap(onClick: () -> Unit) {
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(150.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFFE9EFE8))
            .clickable(onClick = onClick)
            .semantics { contentDescription = "Abrir rota no mapa" }
    ) {
        // Desenhado em 358x150 e recortado para preencher a largura.
        val factor = maxOf(size.width / 358f, size.height / 150f)
        withTransform({
            translate((size.width - 358f * factor) / 2, (size.height - 150f * factor) / 2)
            scale(factor, factor, Offset.Zero)
        }) {
            drawPath(Path().apply { moveTo(250f, 0f); lineTo(358f, 0f); lineTo(358f, 68f); lineTo(268f, 68f); close() }, Color(0xFFCFE6D3))
            val river = Path().apply {
                moveTo(0f, 117f)
                quadraticBezierTo(90f, 87f, 180f, 117f)
                quadraticBezierTo(270f, 147f, 358f, 107f)
                lineTo(358f, 137f)
                quadraticBezierTo(270f, 161f, 180f, 137f)
                quadraticBezierTo(90f, 113f, 0f, 150f)
                close()
            }
            drawPath(river, Color(0xFFCFE4F0))
            listOf(
                Offset(-10f, 90f) to Offset(370f, 45f),
                Offset(80f, -10f) to Offset(130f, 160f),
                Offset(260f, -10f) to Offset(230f, 160f),
                Offset(-10f, 27f) to Offset(370f, 57f)
            ).forEach { (from, to) -> drawLine(Color.White, from, to, strokeWidth = 12f) }
            val route = Path().apply { moveTo(95f, 93f); lineTo(116f, 75f); lineTo(205f, 65f); lineTo(215f, 52f) }
            drawPath(route, Green, style = Stroke(5f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f, 9f))))
            drawCircle(Color.White, 13.5f, Offset(95f, 93f))
            drawCircle(Color(0xFF2F6FE0), 8.5f, Offset(95f, 93f))
            drawCircle(Color.White, 19f, Offset(215f, 51f))
            drawCircle(Green, 15f, Offset(215f, 51f))
            drawCircle(Color.White, 5f, Offset(215f, 51f))
        }
    }
}
