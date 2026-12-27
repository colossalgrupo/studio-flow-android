package com.colossalgrupo.studioflow.ui.appointments

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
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
import androidx.compose.ui.unit.dp
import com.colossalgrupo.studioflow.data.remote.dto.AppointmentDto
import com.colossalgrupo.studioflow.ui.auth.ErrorText
import com.colossalgrupo.studioflow.ui.booking.AppointmentViewModel
import com.colossalgrupo.studioflow.ui.booking.RouteButtons
import com.colossalgrupo.studioflow.ui.components.AppButton
import com.colossalgrupo.studioflow.ui.components.AppCard
import com.colossalgrupo.studioflow.ui.components.AppScreen
import com.colossalgrupo.studioflow.ui.components.ButtonKind
import com.colossalgrupo.studioflow.ui.components.Initials
import com.colossalgrupo.studioflow.ui.components.LineItem
import com.colossalgrupo.studioflow.ui.components.Loading
import com.colossalgrupo.studioflow.ui.components.dayAndTime
import com.colossalgrupo.studioflow.ui.components.money
import com.colossalgrupo.studioflow.ui.home.StatusBadge
import com.colossalgrupo.studioflow.ui.theme.Danger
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
                AppButton("Remarcar", kind = ButtonKind.SECONDARY, icon = Icons.Outlined.CalendarMonth) { onReschedule(item) }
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
            Text(item.estabelecimentoNome, style = MaterialTheme.typography.titleMedium)
            Text(item.endereco.short, style = MaterialTheme.typography.bodySmall, color = Muted)
        }
        AppCard {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Initials(item.profissionalNome)
                Text(item.profissionalNome, style = MaterialTheme.typography.titleSmall)
                StatusBadge(item)
            }
            LineItem("Serviço", "${item.servicoNome} · ${item.duracaoMin} min")
            LineItem("Quando", dayAndTime(item.dataHora))
            LineItem("Valor", money(item.valor))
            item.pagamento?.valorReembolsado?.let { LineItem("Reembolsado", money(it)) }
        }
        RouteButtons(item.endereco)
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
