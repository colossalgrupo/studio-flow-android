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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Pix
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.colossalgrupo.studioflow.data.remote.dto.AppointmentDto
import com.colossalgrupo.studioflow.ui.auth.ErrorText
import com.colossalgrupo.studioflow.ui.components.AppButton
import com.colossalgrupo.studioflow.ui.components.AppCard
import com.colossalgrupo.studioflow.ui.components.AppField
import com.colossalgrupo.studioflow.ui.components.AppScreen
import com.colossalgrupo.studioflow.ui.components.Badge
import com.colossalgrupo.studioflow.ui.components.ButtonKind
import com.colossalgrupo.studioflow.ui.components.IconTile
import com.colossalgrupo.studioflow.ui.components.LineItem
import com.colossalgrupo.studioflow.ui.components.Loading
import com.colossalgrupo.studioflow.ui.components.ResultScreen
import com.colossalgrupo.studioflow.ui.components.day
import com.colossalgrupo.studioflow.ui.components.dayAndTime
import com.colossalgrupo.studioflow.ui.components.money
import com.colossalgrupo.studioflow.ui.components.time
import com.colossalgrupo.studioflow.ui.theme.Amber
import com.colossalgrupo.studioflow.ui.theme.AmberSoft
import com.colossalgrupo.studioflow.ui.theme.Background
import com.colossalgrupo.studioflow.ui.theme.BrandGradient
import com.colossalgrupo.studioflow.ui.theme.Danger
import com.colossalgrupo.studioflow.ui.theme.DangerSoft
import com.colossalgrupo.studioflow.ui.theme.Green
import com.colossalgrupo.studioflow.ui.theme.GreenOnDark
import com.colossalgrupo.studioflow.ui.theme.GreenSoft
import com.colossalgrupo.studioflow.ui.theme.Muted
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.delay
import org.koin.androidx.compose.koinViewModel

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

/** Segundos que faltam para a reserva cair. */
@Composable
private fun secondsLeft(reservedUntil: String): Long {
    val deadline = remember(reservedUntil) { Instant.parse(reservedUntil) }
    var seconds by remember(reservedUntil) { mutableStateOf(Duration.between(Instant.now(), deadline).seconds.coerceAtLeast(0)) }
    LaunchedEffect(deadline) {
        while (seconds > 0) {
            delay(1_000)
            seconds = Duration.between(Instant.now(), deadline).seconds.coerceAtLeast(0)
        }
    }
    return seconds
}

/** Quanto falta para a reserva cair. */
@Composable
private fun Countdown(reservedUntil: String) {
    val seconds = secondsLeft(reservedUntil)
    Text(
        "Horário reservado para você por %d:%02d. Pague antes para garantir.".format(seconds / 60, seconds % 60),
        style = MaterialTheme.typography.bodyMedium,
        color = Muted
    )
}

@Composable
private fun ReservationExpired(pix: Boolean, onChooseAgain: () -> Unit) {
    ResultScreen(
        Icons.Outlined.Schedule,
        if (pix) "O código Pix expirou" else "O tempo para pagar acabou",
        "O pagamento não chegou a tempo e o horário foi liberado. Escolha um horário novamente.",
        Amber,
        AmberSoft
    ) {
        AppButton("Escolher outro horário", onClick = onChooseAgain)
    }
}

@Composable
fun PaymentScreen(
    id: String,
    onBack: () -> Unit,
    onStarted: () -> Unit,
    onChooseAgain: (String) -> Unit,
    preferred: String? = null,
    viewModel: AppointmentViewModel = koinViewModel()
) {
    LaunchedEffect(id) { viewModel.load(id) }
    val appointment = viewModel.appointment
    var method by rememberSaveable { mutableStateOf("PIX") }
    LaunchedEffect(preferred) { preferred?.let { method = it } }
    var cpf by rememberSaveable { mutableStateOf("") }
    val pending = appointment?.pagamento?.takeIf { it.status == "PENDENTE" }

    if (appointment?.status == "CANCELADO") {
        ReservationExpired(appointment.pagamento?.metodo == "PIX") { onChooseAgain(appointment.estabelecimentoId) }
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
                    icon = if (method == "PIX") Icons.Outlined.Pix else Icons.Outlined.CreditCard,
                    enabled = appointment != null && cpf.length == 11,
                    loading = viewModel.isLoading
                ) { viewModel.pay(id, method, cpf) { onStarted() } }
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.VerifiedUser, contentDescription = null, tint = Green, modifier = Modifier.size(14.dp))
                Text("Pagamento protegido", style = MaterialTheme.typography.bodySmall, color = Muted)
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
            val on = method == value
            AppCard(
                modifier = Modifier.border(2.dp, if (on) Green else Color.Transparent, RoundedCornerShape(22.dp)),
                onClick = { method = value }
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (value == "PIX") {
                        IconTile(Icons.Outlined.Pix, color = PixTeal, background = PixSoft)
                    } else {
                        IconTile(Icons.Outlined.CreditCard)
                    }
                    Column(Modifier.weight(1f)) {
                        Text(label, style = MaterialTheme.typography.titleSmall)
                        Text(detail, style = MaterialTheme.typography.bodySmall, color = Muted)
                    }
                    RadioButton(selected = on, onClick = null)
                }
            }
        }
        AppField(
            cpf,
            { cpf = it.filter(Char::isDigit).take(11) },
            "CPF do pagador",
            keyboardType = KeyboardType.Number,
            icon = Icons.Outlined.Description,
            placeholder = "000.000.000-00",
            transformation = CpfMask
        )
    }
}

private val PixTeal = Color(0xFF1F9C8F)
private val PixSoft = Color(0xFFDFF5F3)

/** Mostra os 11 dígitos como 000.000.000-00, sem mudar o que é guardado. */
private val CpfMask = VisualTransformation { text ->
    val masked = buildString {
        text.forEachIndexed { index, digit ->
            if (index == 3 || index == 6) append('.')
            if (index == 9) append('-')
            append(digit)
        }
    }
    TransformedText(
        AnnotatedString(masked),
        object : OffsetMapping {
            override fun originalToTransformed(offset: Int) =
                (offset + listOf(3, 6, 9).count { offset > it }).coerceAtMost(masked.length)

            override fun transformedToOriginal(offset: Int) =
                (offset - listOf(3, 7, 11).count { offset > it }).coerceIn(0, text.length)
        }
    )
}

/** Espera a confirmação: mostra o Pix ou acompanha a página do cartão. */
@Composable
fun PaymentWaitScreen(
    id: String,
    onBack: () -> Unit,
    onApproved: () -> Unit,
    onRetry: (String) -> Unit,
    onChooseAgain: (String) -> Unit,
    viewModel: AppointmentViewModel = koinViewModel()
) {
    val context = LocalContext.current
    LaunchedEffect(id) { viewModel.watchPayment(id) }
    val appointment = viewModel.appointment
    val payment = appointment?.pagamento
    val pix = payment?.metodo == "PIX"

    LaunchedEffect(payment?.status) {
        if (payment?.status == "APROVADO") onApproved()
    }

    if (appointment?.status == "CANCELADO") {
        ReservationExpired(pix) { onChooseAgain(appointment.estabelecimentoId) }
        return
    }

    if (payment?.status == "RECUSADO") {
        ResultScreen(
            Icons.Outlined.Close,
            "Pagamento não aprovado",
            "O pagamento foi recusado e nada foi cobrado." +
                if (appointment.reservadoAte != null) " O horário ainda está reservado por alguns minutos." else "",
            Danger,
            DangerSoft
        ) {
            if (pix) {
                AppButton("Tentar de novo") { onRetry("PIX") }
                AppButton("Voltar", kind = ButtonKind.TEXT, onClick = onBack)
            } else {
                AppButton("Tentar outro cartão") { onRetry("CARTAO") }
                AppButton("Pagar com Pix", kind = ButtonKind.SECONDARY, icon = Icons.Outlined.Pix) { onRetry("PIX") }
            }
        }
        return
    }

    if (appointment != null && !pix) {
        CardWait(payment?.urlPagamento, onBack) { url ->
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
        }
        return
    }

    val code = payment?.qrCodePayload
    fun copy() {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Pix", code))
    }

    AppScreen(
        title = "Pague com Pix",
        onBack = onBack,
        footer = {
            if (code != null) AppButton("Copiar código Pix", icon = Icons.Outlined.ContentCopy, onClick = ::copy)
            AppButton("Já paguei", kind = ButtonKind.TEXT, loading = viewModel.isLoading) { viewModel.load(id) }
        }
    ) {
        if (appointment == null) {
            Loading()
            return@AppScreen
        }
        val qr = remember(payment?.qrCodeImagemBase64) {
            payment?.qrCodeImagemBase64?.let {
                runCatching {
                    val bytes = Base64.decode(it, Base64.DEFAULT)
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
                }.getOrNull()
            }
        }
        AppCard {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                appointment.reservadoAte?.let {
                    val seconds = secondsLeft(it)
                    Badge("Expira em %02d:%02d".format(seconds / 60, seconds % 60), Amber, AmberSoft)
                }
                if (qr != null) Image(qr, contentDescription = "QR Code do Pix", modifier = Modifier.size(200.dp))
                Text(money(appointment.valor), style = MaterialTheme.typography.headlineSmall)
                Text(appointment.estabelecimentoNome, style = MaterialTheme.typography.bodySmall, color = Muted)
            }
        }
        if (code != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .dashedBorder()
                    .clickable(onClickLabel = "Copiar código Pix", onClick = ::copy)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(code, Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall, color = Muted)
                Icon(Icons.Outlined.ContentCopy, contentDescription = null, tint = Green, modifier = Modifier.size(18.dp))
            }
        }
        listOf("Abra o app do seu banco", "Escolha Pix e “copia e cola”", "Confirme: esta tela atualiza sozinha")
            .forEachIndexed { index, step ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(26.dp).clip(CircleShape).background(GreenSoft), contentAlignment = Alignment.Center) {
                        Text("${index + 1}", style = MaterialTheme.typography.labelSmall, color = Green)
                    }
                    Text(step, style = MaterialTheme.typography.bodyMedium)
                }
            }
    }
}

private fun Modifier.dashedBorder(): Modifier = drawBehind {
    drawRoundRect(
        color = Color(0xFFB5C3BA),
        cornerRadius = CornerRadius(16.dp.toPx()),
        style = Stroke(1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())))
    )
}

@Composable
private fun CardWait(url: String?, onBack: () -> Unit, onOpen: (String) -> Unit) {
    ResultScreenFrame {
        CircularProgressIndicator(Modifier.size(110.dp), color = Green, trackColor = GreenSoft, strokeWidth = 10.dp)
        Text("Confirmando seu pagamento", style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Text(
            "Termine na página segura do cartão. Esta tela atualiza sozinha.",
            style = MaterialTheme.typography.bodyLarge,
            color = Muted,
            textAlign = TextAlign.Center
        )
        if (url != null) AppButton("Abrir página de pagamento") { onOpen(url) }
        AppButton("Voltar", kind = ButtonKind.TEXT, onClick = onBack)
    }
}

@Composable
private fun ResultScreenFrame(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(Color.White).statusBarsPadding().navigationBarsPadding().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        content = content
    )
}

@Composable
fun SuccessScreen(id: String, onAgenda: () -> Unit, viewModel: AppointmentViewModel = koinViewModel()) {
    LaunchedEffect(id) { viewModel.load(id) }
    val appointment = viewModel.appointment
    val paid = appointment?.pagamento?.status == "APROVADO"
    ResultScreen(
        icon = Icons.Outlined.Check,
        title = "Horário garantido!",
        // O servidor manda o comprovante quando o pagamento é aprovado.
        message = if (paid) "Enviamos o comprovante para o seu e-mail." else "Seu agendamento está confirmado.",
        success = true,
        extra = {
            appointment?.let {
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Background).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(it.estabelecimentoNome, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = Muted)
                        if (paid) Badge("Pago")
                    }
                    LineItem("Serviço", it.servicoNome)
                    LineItem("Profissional", it.profissionalNome)
                    LineItem("Quando", "${day(it.dataHora)} · ${time(it.dataHora)}")
                    val method = if (paid) if (it.pagamento?.metodo == "PIX") "Pix" else "Cartão" else null
                    LineItem("Valor", listOfNotNull(money(it.valor), method).joinToString(" · "))
                }
            }
        }
    ) {
        AppButton("Ver meus agendamentos", onClick = onAgenda)
        appointment?.let {
            RouteButton(it.endereco)
        }
    }
}
