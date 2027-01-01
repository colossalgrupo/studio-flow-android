package com.colossalgrupo.studioflow.ui.booking

import android.app.Activity
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.colossalgrupo.studioflow.R
import com.colossalgrupo.studioflow.data.remote.dto.AppointmentDto
import com.colossalgrupo.studioflow.ui.auth.ErrorText
import com.colossalgrupo.studioflow.ui.components.AppButton
import com.colossalgrupo.studioflow.ui.components.AppCard
import com.colossalgrupo.studioflow.ui.components.AppField
import com.colossalgrupo.studioflow.ui.components.AppScreen
import com.colossalgrupo.studioflow.ui.components.IconTile
import com.colossalgrupo.studioflow.ui.components.Loading
import com.colossalgrupo.studioflow.ui.components.Mask
import com.colossalgrupo.studioflow.ui.components.money
import com.colossalgrupo.studioflow.ui.theme.BrandGradient
import com.colossalgrupo.studioflow.ui.theme.Green
import com.colossalgrupo.studioflow.ui.theme.Muted
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

private val CardNumberMask = Mask("#### #### #### ####")
private val ExpiryMask = Mask("##/##")
private val ZipMask = Mask("#####-###")
private val PhoneMask = Mask("(##) #####-####")

private fun digits(value: String, max: Int) = value.filter(Char::isDigit).take(max)

/** Impede captura de tela e a prévia nos apps recentes enquanto há dados de cartão. */
@Composable
private fun SecureWindow() {
    val context = LocalContext.current
    DisposableEffect(Unit) {
        val window = (context as? Activity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE) }
    }
}

@Composable
fun CardScreen(
    id: String,
    onBack: () -> Unit,
    onPaid: (AppointmentDto) -> Unit,
    onPix: () -> Unit,
    viewModel: CardViewModel = koinViewModel(),
    session: BookingSession = koinInject()
) {
    SecureWindow()
    LaunchedEffect(id) { viewModel.load(id) }
    val appointment = viewModel.appointment
    val form = viewModel.form

    if (CardOutcome(viewModel, onBack, onPix)) return

    AppScreen(
        title = "Novo cartão",
        onBack = onBack,
        footer = {
            ErrorText(viewModel.error)
            AppButton(
                appointment?.let { "Pagar ${money(it.valor)}" } ?: "Pagar",
                icon = Icons.Outlined.Lock,
                enabled = appointment != null && form.complete
            ) { viewModel.payWithNewCard(id, session.cpf, onPaid) }
            SecurePayment()
        }
    ) {
        CardPreview(form)
        AppField(
            form.number, { form.number = digits(it, 19) }, "Número do cartão",
            keyboardType = KeyboardType.Number, icon = Icons.Outlined.CreditCard,
            placeholder = "0000 0000 0000 0000", transformation = CardNumberMask
        )
        AppField(
            form.name, { form.name = it.take(60) }, "Nome impresso no cartão",
            icon = Icons.Outlined.Person, placeholder = "Como está no cartão"
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AppField(
                form.expiry, { form.expiry = digits(it, 4) }, "Validade", Modifier.weight(1f),
                keyboardType = KeyboardType.Number, placeholder = "MM/AA", transformation = ExpiryMask
            )
            AppField(
                form.cvv, { form.cvv = digits(it, 4) }, "CVV", Modifier.weight(1f),
                keyboardType = KeyboardType.NumberPassword, icon = Icons.Outlined.Lock,
                placeholder = "123", transformation = PasswordVisualTransformation()
            )
        }
        Text("Endereço e celular do titular", style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AppField(
                form.zip, { form.zip = digits(it, 8) }, "CEP", Modifier.weight(1f),
                keyboardType = KeyboardType.Number, placeholder = "00000-000", transformation = ZipMask
            )
            AppField(
                form.addressNumber, { form.addressNumber = it.take(10) }, "Número", Modifier.weight(1f),
                placeholder = "123"
            )
        }
        AppField(
            form.phone, { form.phone = digits(it, 11) }, "Celular com DDD",
            keyboardType = KeyboardType.Phone, icon = Icons.Outlined.Phone,
            placeholder = "(00) 00000-0000", transformation = PhoneMask
        )
        Row(
            modifier = Modifier.fillMaxWidth()
                .toggleable(value = form.save, role = Role.Checkbox) { form.save = it }
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = form.save, onCheckedChange = null)
            Text("Salvar cartão para as próximas vezes", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun SavedCardScreen(
    id: String,
    onBack: () -> Unit,
    onPaid: (AppointmentDto) -> Unit,
    onPix: () -> Unit,
    onOtherCard: () -> Unit,
    viewModel: CardViewModel = koinViewModel(),
    session: BookingSession = koinInject()
) {
    SecureWindow()
    LaunchedEffect(id) { viewModel.load(id) }
    val appointment = viewModel.appointment
    val card = viewModel.savedCard

    if (CardOutcome(viewModel, onBack, onPix, onOtherCard)) return

    AppScreen(
        title = "Confirmar cartão",
        onBack = onBack,
        footer = {
            ErrorText(viewModel.error)
            AppButton(
                appointment?.let { "Pagar ${money(it.valor)}" } ?: "Pagar",
                icon = Icons.Outlined.Lock,
                enabled = appointment != null && card != null
            ) { viewModel.payWithSavedCard(id, session.cpf, onPaid) }
            SecurePayment()
        }
    ) {
        if (appointment == null) {
            Loading()
            return@AppScreen
        }
        Total(appointment)
        card?.let {
            AppCard(modifier = Modifier.border(2.dp, Green, RoundedCornerShape(22.dp))) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconTile(Icons.Outlined.CreditCard)
                    Column(Modifier.weight(1f)) {
                        Text("Cartão final ${it.final4}", style = MaterialTheme.typography.titleSmall)
                        Text("Crédito à vista", style = MaterialTheme.typography.bodySmall, color = Muted)
                    }
                    RadioButton(selected = true, onClick = null)
                }
            }
        }
        TextButton(onClick = onOtherCard) { Text("Usar outro cartão") }
        TextButton(onClick = { viewModel.forget(onBack) }) { Text("Remover cartão salvo", color = Muted) }
    }
}

/** Telas que cobrem o formulário: processando e recusado. Diz se desenhou alguma. */
@Composable
private fun CardOutcome(
    viewModel: CardViewModel,
    onBack: () -> Unit,
    onPix: () -> Unit,
    onOtherCard: (() -> Unit)? = null
): Boolean {
    if (viewModel.processing) {
        // Sair no meio deixaria a pessoa sem saber se foi cobrada.
        BackHandler {}
        ProcessingPayment("Isso leva poucos segundos. Não feche o app.")
        return true
    }
    val declined = viewModel.declined ?: return false
    PaymentDeclined(
        declined,
        onOtherCard = {
            viewModel.retry()
            onOtherCard?.invoke()
        },
        onPix = onPix
    )
    BackHandler(onBack = onBack)
    return true
}

@Composable
private fun CardPreview(form: CardForm) {
    Column(
        modifier = Modifier.fillMaxWidth().height(176.dp).clip(RoundedCornerShape(24.dp))
            .background(BrandGradient).padding(22.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Box(Modifier.size(44.dp, 32.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFFF6C453)))
            Image(painterResource(R.drawable.ic_logo_mark_white), contentDescription = null, modifier = Modifier.size(36.dp))
        }
        val last = if (form.number.length >= 13) form.number.takeLast(4) else "0000"
        // É o desenho de um cartão: o número tem tamanho fixo para caber sempre em uma linha.
        val numberSize = with(LocalDensity.current) { 16.dp.toSp() }
        Text(
            "•••• •••• •••• $last",
            color = Color.White,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = numberSize, letterSpacing = numberSize * .1f),
            maxLines = 1,
            softWrap = false
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                form.name.trim().uppercase().ifBlank { "NOME NO CARTÃO" },
                Modifier.weight(1f), maxLines = 1, color = Color.White, style = MaterialTheme.typography.bodySmall
            )
            Text(
                if (form.expiry.isEmpty()) "MM/AA" else ExpiryMask.apply(form.expiry),
                color = Color.White, style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
