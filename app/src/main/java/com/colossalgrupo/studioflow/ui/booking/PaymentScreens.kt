package com.colossalgrupo.studioflow.ui.booking

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Pix
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.colossalgrupo.studioflow.data.remote.dto.AppointmentDto
import com.colossalgrupo.studioflow.ui.auth.ErrorText
import com.colossalgrupo.studioflow.ui.components.AppButton
import com.colossalgrupo.studioflow.ui.components.AppCard
import com.colossalgrupo.studioflow.ui.components.AppField
import com.colossalgrupo.studioflow.ui.components.AppScreen
import com.colossalgrupo.studioflow.ui.components.ButtonKind
import com.colossalgrupo.studioflow.ui.components.IconTile
import com.colossalgrupo.studioflow.ui.components.LineItem
import com.colossalgrupo.studioflow.ui.components.Loading
import com.colossalgrupo.studioflow.ui.components.ResultScreen
import com.colossalgrupo.studioflow.ui.components.dayAndTime
import com.colossalgrupo.studioflow.ui.components.money
import com.colossalgrupo.studioflow.ui.theme.BrandGradient
import com.colossalgrupo.studioflow.ui.theme.Danger
import com.colossalgrupo.studioflow.ui.theme.DangerSoft
import com.colossalgrupo.studioflow.ui.theme.GreenOnDark
import com.colossalgrupo.studioflow.ui.theme.Muted
import kotlinx.coroutines.delay
import org.koin.androidx.compose.koinViewModel
import java.time.Duration
import java.time.Instant

@Composable
private fun Total(appointment: AppointmentDto) {
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(BrandGradient).padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Total a pagar", style = MaterialTheme.typography.bodySmall, color = GreenOnDark)
        Text(money(appointment.valor), style = MaterialTheme.typography.displaySmall, color = Color.White)
        Text(
            "${appointment.servicoNome} · ${dayAndTime(appointment.dataHora)}",
            style = MaterialTheme.typography.bodySmall,
            color = GreenOnDark
        )
    }
}

/** Quanto falta para a reserva cair. */
@Composable
private fun Countdown(reservedUntil: String) {
    val deadline = remember(reservedUntil) { Instant.parse(reservedUntil) }
    var seconds by remember { mutableStateOf(0L) }
    LaunchedEffect(deadline) {
        do {
            seconds = Duration.between(Instant.now(), deadline).seconds.coerceAtLeast(0)
            delay(1_000)
        } while (seconds > 0)
    }
    Text(
        "Horário reservado para você por %d:%02d. Pague antes para garantir.".format(seconds / 60, seconds % 60),
        style = MaterialTheme.typography.bodyMedium,
        color = Muted
    )
}

@Composable
private fun ReservationExpired(onBack: () -> Unit) {
    ResultScreen(
        Icons.Outlined.Close,
        "Reserva expirada",
        "O pagamento não chegou a tempo e o horário foi liberado. Escolha um horário novamente.",
        Danger,
        DangerSoft
    ) {
        AppButton("Voltar", onClick = onBack)
    }
}

@Composable
fun PaymentScreen(id: String, onBack: () -> Unit, onStarted: () -> Unit, viewModel: AppointmentViewModel = koinViewModel()) {
    LaunchedEffect(id) { viewModel.load(id) }
    val appointment = viewModel.appointment
    var method by rememberSaveable { mutableStateOf("PIX") }
    var cpf by rememberSaveable { mutableStateOf("") }
    val pending = appointment?.pagamento?.takeIf { it.status == "PENDENTE" }

    if (appointment?.status == "CANCELADO") {
        ReservationExpired(onBack)
        return
    }

    AppScreen(
        title = "Pagamento",
        onBack = onBack,
        footer = {
            ErrorText(viewModel.error)
            if (pending != null) {
                AppButton("Continuar o pagamento", onClick = onStarted)
            } else {
                AppButton(
                    if (method == "PIX") "Pagar com Pix" else "Pagar com cartão",
                    enabled = appointment != null && cpf.count(Char::isDigit) == 11,
                    loading = viewModel.isLoading
                ) { viewModel.pay(id, method, cpf) { onStarted() } }
            }
        }
    ) {
        if (appointment == null) {
            if (viewModel.isLoading) Loading()
            return@AppScreen
        }
        Total(appointment)
        appointment.reservadoAte?.let { Countdown(it) }
        if (pending != null) return@AppScreen
        Text("Como quer pagar?", style = MaterialTheme.typography.titleMedium)
        listOf(
            Triple("PIX", "Pix", "Aprovação na hora"),
            Triple("CARTAO", "Cartão de crédito", "Na página segura da Asaas")
        ).forEach { (value, label, detail) ->
            AppCard(onClick = { method = value }) {
                androidx.compose.foundation.layout.Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconTile(if (value == "PIX") Icons.Outlined.Pix else Icons.Outlined.CreditCard)
                    Column(Modifier.weight(1f)) {
                        Text(label, style = MaterialTheme.typography.titleSmall)
                        Text(detail, style = MaterialTheme.typography.bodySmall, color = Muted)
                    }
                    RadioButton(selected = method == value, onClick = null)
                }
            }
        }
        AppField(cpf, { cpf = it.filter(Char::isDigit).take(11) }, "CPF do pagador", keyboardType = KeyboardType.Number)
    }
}

/** Espera a confirmação: mostra o Pix ou o atalho para a página do cartão. */
@Composable
fun PaymentWaitScreen(
    id: String,
    onBack: () -> Unit,
    onApproved: () -> Unit,
    onRetry: () -> Unit,
    viewModel: AppointmentViewModel = koinViewModel()
) {
    val context = LocalContext.current
    LaunchedEffect(id) { viewModel.watchPayment(id) }
    val appointment = viewModel.appointment
    val payment = appointment?.pagamento

    LaunchedEffect(payment?.status) {
        if (payment?.status == "APROVADO") onApproved()
    }

    if (appointment?.status == "CANCELADO") {
        ReservationExpired(onBack)
        return
    }

    if (payment?.status == "RECUSADO") {
        ResultScreen(Icons.Outlined.Close, "Pagamento não aprovado", "Nada foi cobrado.", Danger, DangerSoft) {
            AppButton("Tentar de novo", onClick = onRetry)
            AppButton("Voltar", kind = ButtonKind.TEXT, onClick = onBack)
        }
        return
    }

    val pix = payment?.metodo == "PIX"
    AppScreen(
        title = if (pix) "Pague com Pix" else "Pagamento com cartão",
        onBack = onBack,
        footer = {
            val code = payment?.qrCodePayload
            val url = payment?.urlPagamento
            if (code != null) {
                AppButton("Copiar código Pix", icon = Icons.Outlined.ContentCopy) {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("Pix", code))
                }
            }
            if (url != null) {
                AppButton("Abrir página de pagamento") {
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                }
            }
        }
    ) {
        if (appointment == null) {
            Loading()
            return@AppScreen
        }
        Total(appointment)
        appointment.reservadoAte?.let { Countdown(it) }
        val qr = remember(payment?.qrCodeImagemBase64) {
            payment?.qrCodeImagemBase64?.let {
                runCatching {
                    val bytes = Base64.decode(it, Base64.DEFAULT)
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
                }.getOrNull()
            }
        }
        if (qr != null) {
            AppCard {
                Image(qr, contentDescription = "QR Code do Pix", modifier = Modifier.size(220.dp).align(Alignment.CenterHorizontally))
            }
        }
        payment?.qrCodePayload?.let {
            AppCard { Text(it, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall, color = Muted) }
        }
        Text("Esta tela atualiza sozinha quando o pagamento for confirmado.", color = Muted)
    }
}

@Composable
fun SuccessScreen(id: String, onAgenda: () -> Unit, viewModel: AppointmentViewModel = koinViewModel()) {
    LaunchedEffect(id) { viewModel.load(id) }
    val appointment = viewModel.appointment
    val context = LocalContext.current
    ResultScreen(
        icon = Icons.Outlined.Check,
        title = "Horário garantido!",
        message = if (appointment?.pagamento?.status == "APROVADO") "Pagamento aprovado." else "Seu agendamento está confirmado.",
        extra = {
            appointment?.let {
                AppCard {
                    LineItem("Local", it.estabelecimentoNome)
                    LineItem("Serviço", it.servicoNome)
                    LineItem("Profissional", it.profissionalNome)
                    LineItem("Quando", dayAndTime(it.dataHora))
                    LineItem("Valor", money(it.valor))
                }
            }
        }
    ) {
        AppButton("Ver meus agendamentos", onClick = onAgenda)
        appointment?.let {
            AppButton("Como chegar", kind = ButtonKind.SECONDARY) { openRoute(context, it.endereco, waze = false) }
        }
    }
}
