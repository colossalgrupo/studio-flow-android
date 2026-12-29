package com.colossalgrupo.studioflow.ui.appointments

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.NearMe
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.colossalgrupo.studioflow.data.remote.dto.AppointmentDto
import com.colossalgrupo.studioflow.ui.auth.ErrorText
import com.colossalgrupo.studioflow.ui.booking.AppointmentViewModel
import com.colossalgrupo.studioflow.ui.booking.RouteDialog
import com.colossalgrupo.studioflow.ui.components.AppButton
import com.colossalgrupo.studioflow.ui.components.AppCard
import com.colossalgrupo.studioflow.ui.components.AppScreen
import com.colossalgrupo.studioflow.ui.components.ButtonKind
import com.colossalgrupo.studioflow.ui.components.Initials
import com.colossalgrupo.studioflow.ui.components.LineItem
import com.colossalgrupo.studioflow.ui.components.Loading
import com.colossalgrupo.studioflow.ui.components.categoryCover
import com.colossalgrupo.studioflow.ui.components.day
import com.colossalgrupo.studioflow.ui.components.dayAndTime
import com.colossalgrupo.studioflow.ui.components.money
import com.colossalgrupo.studioflow.ui.components.time
import com.colossalgrupo.studioflow.ui.home.StatusBadge
import com.colossalgrupo.studioflow.ui.theme.Danger
import com.colossalgrupo.studioflow.ui.theme.Green
import com.colossalgrupo.studioflow.ui.theme.Muted
import org.koin.androidx.compose.koinViewModel
import java.time.LocalDateTime

@Composable
fun DetailScreen(
    id: String,
    onBack: () -> Unit,
    onReschedule: (AppointmentDto) -> Unit,
    onPay: (String) -> Unit,
    viewModel: AppointmentViewModel = koinViewModel()
) {
    LaunchedEffect(id) { viewModel.load(id) }
    val item = viewModel.appointment
    val context = LocalContext.current
    var choosingRoute by remember { mutableStateOf(false) }
    var confirming by remember { mutableStateOf(false) }
    val open = item != null && item.status != "CANCELADO" && item.status != "CONCLUIDO" &&
        LocalDateTime.parse(item.dataHora).isAfter(LocalDateTime.now())

    AppScreen(
        title = "Seu horário",
        onBack = onBack,
        footer = if (item != null && open) {
            {
                ErrorText(viewModel.error)
                if (item.pagamentoOnline && item.status == "PENDENTE_PAGAMENTO") {
                    AppButton("Pagar agora") { onPay(item.id) }
                }
                val payNow = item.pagamentoOnline && item.status == "PENDENTE_PAGAMENTO"
                val kind = if (payNow) ButtonKind.SECONDARY else ButtonKind.PRIMARY
                AppButton("Remarcar", kind = kind, icon = Icons.Outlined.CalendarMonth) { onReschedule(item) }
                AppButton("Cancelar agendamento", kind = ButtonKind.DANGER, loading = viewModel.isLoading) { confirming = true }
            }
        } else {
            null
        }
    ) {
        if (item == null) {
            if (viewModel.isLoading) Loading() else ErrorText(viewModel.error)
            return@AppScreen
        }
        AppCard {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painterResource(categoryCover(item.categoria)),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(72.dp).clip(RoundedCornerShape(16.dp))
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(item.estabelecimentoNome, style = MaterialTheme.typography.titleMedium)
                    Text(item.endereco.short, style = MaterialTheme.typography.bodySmall, color = Muted)
                }
            }
        }
        AppCard {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Initials(item.profissionalNome)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(item.profissionalNome, style = MaterialTheme.typography.titleSmall)
                    Text("${item.servicoNome} · ${item.duracaoMin} min", style = MaterialTheme.typography.bodySmall, color = Muted)
                }
            }
            LineItem("Data", "${day(item.dataHora)} · ${time(item.dataHora)}")
            val method = item.pagamento?.takeIf { it.status == "APROVADO" }?.let { if (it.metodo == "PIX") "Pix" else "Cartão" }
            LineItem("Valor", listOfNotNull(money(item.valor), method).joinToString(" · "))
            item.pagamento?.valorReembolsado?.let { LineItem("Reembolsado", money(it)) }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Situação", style = MaterialTheme.typography.bodyMedium, color = Muted)
                StatusBadge(item)
            }
        }
        RouteMap { choosingRoute = true }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AppButton("Como chegar", Modifier.weight(1f), ButtonKind.SECONDARY, Icons.Outlined.NearMe) {
                choosingRoute = true
            }
            item.telefone?.takeIf { it.isNotBlank() }?.let { phone ->
                AppButton("Ligar", Modifier.weight(1f), ButtonKind.SECONDARY, Icons.Outlined.Call) { dial(context, phone) }
            }
        }
    }

    if (choosingRoute && item != null) {
        RouteDialog(item.endereco) { choosingRoute = false }
    }

    if (confirming && item != null) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            title = { Text("Cancelar este horário?") },
            text = {
                val refund = item.reembolsoSeCancelar?.let {
                    if (it.percentual > 0) {
                        "\n\nVocê recebe de volta ${money(it.valor)} (${it.percentual}% do valor pago)."
                    } else {
                        "\n\nCom esta antecedência, o valor pago não é devolvido."
                    }
                }.orEmpty()
                Text("${item.servicoNome}, ${dayAndTime(item.dataHora)}.$refund")
            },
            confirmButton = {
                TextButton(onClick = {
                    confirming = false
                    viewModel.cancel(item.id)
                }) { Text("Sim, cancelar", color = Danger) }
            },
            dismissButton = { TextButton(onClick = { confirming = false }) { Text("Manter meu horário") } }
        )
    }
}

private fun dial(context: Context, phone: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))) }
}

/** Mapa ilustrativo, como no protótipo. O trajeto de verdade abre no app de mapas. */
@Composable
private fun RouteMap(onClick: () -> Unit) {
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
