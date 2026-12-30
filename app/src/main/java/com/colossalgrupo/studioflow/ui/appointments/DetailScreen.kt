package com.colossalgrupo.studioflow.ui.appointments

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.NearMe
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.colossalgrupo.studioflow.data.remote.dto.AppointmentDto
import com.colossalgrupo.studioflow.ui.auth.ErrorText
import com.colossalgrupo.studioflow.ui.booking.AppointmentViewModel
import com.colossalgrupo.studioflow.ui.booking.RouteDialog
import com.colossalgrupo.studioflow.ui.components.AppButton
import com.colossalgrupo.studioflow.ui.components.AppCard
import com.colossalgrupo.studioflow.ui.components.AppScreen
import com.colossalgrupo.studioflow.ui.components.ButtonKind
import com.colossalgrupo.studioflow.ui.components.IconTile
import com.colossalgrupo.studioflow.ui.components.Initials
import com.colossalgrupo.studioflow.ui.components.LineItem
import com.colossalgrupo.studioflow.ui.components.Loading
import com.colossalgrupo.studioflow.ui.components.RouteMap
import com.colossalgrupo.studioflow.ui.components.categoryCover
import com.colossalgrupo.studioflow.ui.components.day
import com.colossalgrupo.studioflow.ui.components.dayAndTime
import com.colossalgrupo.studioflow.ui.components.money
import com.colossalgrupo.studioflow.ui.components.time
import com.colossalgrupo.studioflow.ui.home.StatusBadge
import com.colossalgrupo.studioflow.ui.theme.Amber
import com.colossalgrupo.studioflow.ui.theme.AmberSoft
import com.colossalgrupo.studioflow.ui.theme.Danger
import com.colossalgrupo.studioflow.ui.theme.DangerSoft
import com.colossalgrupo.studioflow.ui.theme.Muted
import java.time.LocalDateTime
import org.koin.androidx.compose.koinViewModel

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
        CancelSheet(
            item = item,
            onDismiss = { confirming = false },
            onConfirm = {
                confirming = false
                viewModel.cancel(item.id)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CancelSheet(item: AppointmentDto, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconTile(Icons.Outlined.CalendarMonth, color = Danger, background = DangerSoft, size = 72.dp)
            Text("Cancelar este horário?", style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            Text(
                "${item.servicoNome}, ${dayAndTime(item.dataHora)}.",
                style = MaterialTheme.typography.bodyLarge,
                color = Muted,
                textAlign = TextAlign.Center
            )
            item.reembolsoSeCancelar?.let {
                Text(
                    if (it.percentual > 0) {
                        "Você recebe de volta ${money(it.valor)} (${it.percentual}% do valor pago)."
                    } else {
                        "Com esta antecedência, o valor pago não é devolvido."
                    },
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(AmberSoft).padding(14.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = Amber,
                    textAlign = TextAlign.Center
                )
            }
            AppButton("Sim, cancelar", kind = ButtonKind.DANGER, onClick = onConfirm)
            AppButton("Manter meu horário", onClick = onDismiss)
        }
    }
}

private fun dial(context: Context, phone: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))) }
}
