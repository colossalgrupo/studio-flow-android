package com.colossalgrupo.studioflow.ui.booking

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.NearMe
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.colossalgrupo.studioflow.data.remote.dto.AddressDto
import com.colossalgrupo.studioflow.data.remote.dto.AppointmentDto
import com.colossalgrupo.studioflow.ui.auth.ErrorText
import com.colossalgrupo.studioflow.ui.components.AppButton
import com.colossalgrupo.studioflow.ui.components.AppCard
import com.colossalgrupo.studioflow.ui.components.AppScreen
import com.colossalgrupo.studioflow.ui.components.BackButton
import com.colossalgrupo.studioflow.ui.components.Badge
import com.colossalgrupo.studioflow.ui.components.ButtonKind
import com.colossalgrupo.studioflow.ui.components.ErrorBlock
import com.colossalgrupo.studioflow.ui.components.Footer
import com.colossalgrupo.studioflow.ui.components.IconTile
import com.colossalgrupo.studioflow.ui.components.Initials
import com.colossalgrupo.studioflow.ui.components.LineItem
import com.colossalgrupo.studioflow.ui.components.Loading
import com.colossalgrupo.studioflow.ui.components.PtBr
import com.colossalgrupo.studioflow.ui.components.RouteMap
import com.colossalgrupo.studioflow.ui.components.categoryCover
import com.colossalgrupo.studioflow.ui.components.categoryIcon
import com.colossalgrupo.studioflow.ui.components.categoryLabel
import com.colossalgrupo.studioflow.ui.components.dayAndTime
import com.colossalgrupo.studioflow.ui.components.duration
import com.colossalgrupo.studioflow.ui.components.fullDay
import com.colossalgrupo.studioflow.ui.components.money
import com.colossalgrupo.studioflow.ui.components.moneyShort
import com.colossalgrupo.studioflow.ui.components.openingLabel
import com.colossalgrupo.studioflow.ui.components.time
import com.colossalgrupo.studioflow.ui.theme.Amber
import com.colossalgrupo.studioflow.ui.theme.AmberSoft
import com.colossalgrupo.studioflow.ui.theme.Green
import com.colossalgrupo.studioflow.ui.theme.GreenSoft
import com.colossalgrupo.studioflow.ui.theme.Line
import com.colossalgrupo.studioflow.ui.theme.Muted
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.format.TextStyle

/** Abre o endereço no app de mapas escolhido. */
fun openRoute(context: Context, address: AddressDto, waze: Boolean) {
    val query = Uri.encode(address.full)
    val url = if (waze) {
        "https://waze.com/ul?q=$query&navigate=yes"
    } else {
        "https://www.google.com/maps/dir/?api=1&destination=$query"
    }
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
}

/** Pop-up para escolher em qual app abrir a rota. */
@Composable
fun RouteDialog(address: AddressDto, onDismiss: () -> Unit) {
    val context = LocalContext.current
    fun choose(waze: Boolean) {
        onDismiss()
        openRoute(context, address, waze)
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Como chegar") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Abrir a rota em qual app?")
                AppButton("Google Maps", kind = ButtonKind.SECONDARY, icon = Icons.Outlined.Place) { choose(false) }
                AppButton("Waze", kind = ButtonKind.SECONDARY, icon = Icons.Outlined.NearMe) { choose(true) }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Fechar") } }
    )
}

@Composable
fun RouteButton(address: AddressDto, modifier: Modifier = Modifier) {
    var choosing by rememberSaveable { mutableStateOf(false) }
    AppButton("Como chegar", modifier, ButtonKind.SECONDARY, Icons.Outlined.NearMe) { choosing = true }
    if (choosing) RouteDialog(address) { choosing = false }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlaceScreen(id: String, onBack: () -> Unit, onContinue: () -> Unit, viewModel: PlaceViewModel = koinViewModel()) {
    LaunchedEffect(id) { viewModel.load(id) }
    val detail = viewModel.detail
    var choosingRoute by rememberSaveable { mutableStateOf(false) }

    if (detail == null) {
        AppScreen(title = "", onBack = onBack) {
            viewModel.error?.let { message -> ErrorBlock(message) { viewModel.load(id) } }
            if (viewModel.isLoading) Loading()
        }
        return
    }
    val place = detail.local

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .then(if (detail.servicos.isEmpty()) Modifier.navigationBarsPadding() else Modifier)
        ) {
            Box {
                Image(
                    painterResource(categoryCover(place.categoria)),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(250.dp)
                )
                Box(Modifier.statusBarsPadding().padding(start = 20.dp, top = 16.dp)) { BackButton(onBack) }
            }
            Column(
                modifier = Modifier
                    .offset(y = (-28).dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .background(MaterialTheme.colorScheme.background)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    // O selo fica ao lado do nome; com nome comprido, desce para a linha de baixo.
                    FlowRow(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(place.nome, style = MaterialTheme.typography.headlineSmall)
                        openingLabel(detail.funcionamento)?.let {
                            if (it.startsWith("Aberto")) Badge(it) else Badge(it, Amber, AmberSoft)
                        }
                    }
                    Text(categoryLabel(place.categoria), style = MaterialTheme.typography.bodySmall, color = Muted)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconTile(Icons.Outlined.Place)
                    Column {
                        Text("${place.endereco.logradouro}, ${place.endereco.numero}", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${place.endereco.bairro}, ${place.endereco.cidade} · ${place.endereco.estado}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted
                        )
                    }
                }
                RouteMap { choosingRoute = true }
                AppButton("Como chegar", kind = ButtonKind.SECONDARY, icon = Icons.Outlined.NearMe) { choosingRoute = true }
                val count = detail.profissionais.size
                if (count > 0) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Equipe", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                        Text(
                            if (count == 1) "1 profissional" else "$count profissionais",
                            style = MaterialTheme.typography.labelMedium,
                            color = Green
                        )
                    }
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        detail.profissionais.forEach {
                            Column(
                                modifier = Modifier.width(64.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Initials(it.nome, 58.dp)
                                Text(
                                    it.nome.substringBefore(' '),
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
        if (detail.servicos.isNotEmpty()) Footer { AppButton("Ver serviços e horários", onClick = onContinue) }
    }
    if (choosingRoute) RouteDialog(place.endereco) { choosingRoute = false }
}

@Composable
private fun StepBar(step: Int) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(4) { index ->
            Box(Modifier.weight(1f).height(5.dp).clip(RoundedCornerShape(3.dp)).background(if (index < step) Green else Line))
        }
    }
}

@Composable
private fun PriceLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            label,
            Modifier.weight(1f).padding(end = 12.dp),
            style = MaterialTheme.typography.bodySmall,
            color = Muted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(value, style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
private fun Option(
    selected: Boolean,
    onClick: () -> Unit,
    price: String? = null,
    content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color.White)
            .border(2.dp, if (selected) Green else Color.White, shape)
            .clickable(onClick = onClick)
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        content()
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (price != null) Text(price, style = MaterialTheme.typography.titleSmall)
            RadioButton(selected = selected, onClick = null)
        }
    }
}

@Composable
fun ServiceScreen(onBack: () -> Unit, onContinue: () -> Unit, session: BookingSession = koinInject()) {
    var selected by remember { mutableStateOf(session.service) }
    AppScreen(
        title = "Escolha o serviço",
        onBack = onBack,
        footer = {
            selected?.let { PriceLine("${it.nome} · ${duration(it.duracaoMin)}", money(it.preco)) }
            AppButton("Continuar", enabled = selected != null) {
                if (session.service != selected) session.professional = null
                session.service = selected
                onContinue()
            }
        }
    ) {
        StepBar(1)
        // O ícone segue o ramo do local: tesoura não serve para manicure ou pilates.
        val icon = categoryIcon(session.place?.local?.categoria.orEmpty())
        session.place?.servicos.orEmpty().forEach { service ->
            Option(selected?.id == service.id, { selected = service }, price = moneyShort(service.preco)) {
                IconTile(icon, size = 52.dp)
                Column(Modifier.weight(1f)) {
                    Text(service.nome, style = MaterialTheme.typography.titleSmall)
                    Text(duration(service.duracaoMin), style = MaterialTheme.typography.bodySmall, color = Muted)
                }
            }
        }
    }
}

@Composable
fun ProfessionalScreen(onBack: () -> Unit, onContinue: () -> Unit, session: BookingSession = koinInject()) {
    var selected by remember { mutableStateOf(session.professional?.id) }
    val professionals = session.service?.let(session::professionalsFor).orEmpty()
    AppScreen(
        title = "Com quem?",
        onBack = onBack,
        footer = {
            AppButton("Ver horários") {
                session.professional = professionals.firstOrNull { it.id == selected }
                onContinue()
            }
        }
    ) {
        StepBar(2)
        Option(selected == null, { selected = null }) {
            IconTile(Icons.Outlined.AutoAwesome, size = 56.dp)
            Column(Modifier.weight(1f)) {
                Text("Sem preferência", style = MaterialTheme.typography.titleSmall)
                Text("Mostra todos os horários livres", style = MaterialTheme.typography.bodySmall, color = Muted)
            }
        }
        professionals.forEach { professional ->
            Option(selected == professional.id, { selected = professional.id }) {
                Initials(professional.nome, 56.dp)
                Column(Modifier.weight(1f)) {
                    Text(professional.nome, style = MaterialTheme.typography.titleSmall)
                    Text(professional.especialidades.joinToString(), style = MaterialTheme.typography.bodySmall, color = Muted)
                }
            }
        }
    }
}

@Composable
private fun MonthCalendar(selected: LocalDate, onSelect: (LocalDate) -> Unit) {
    val today = LocalDate.now()
    var month by remember { mutableStateOf(YearMonth.from(selected)) }
    AppCard(padding = 12.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { month = month.minusMonths(1) }, enabled = month > YearMonth.from(today)) {
                Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, contentDescription = "Mês anterior")
            }
            Text(
                "${month.month.getDisplayName(TextStyle.FULL, PtBr).replaceFirstChar { it.uppercase() }} ${month.year}",
                Modifier.weight(1f),
                style = MaterialTheme.typography.titleSmall,
                textAlign = TextAlign.Center
            )
            IconButton(onClick = { month = month.plusMonths(1) }, enabled = month < YearMonth.from(today).plusMonths(2)) {
                Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = "Próximo mês")
            }
        }
        Row {
            listOf("Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom").forEach {
                Text(it, Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, color = Muted, textAlign = TextAlign.Center)
            }
        }
        val blanks = month.atDay(1).dayOfWeek.value - 1
        val cells = List(blanks) { null } + (1..month.lengthOfMonth()).map(month::atDay)
        cells.chunked(7).forEach { week ->
            Row {
                week.forEach { day ->
                    if (day == null) {
                        Spacer(Modifier.weight(1f))
                    } else {
                        val enabled = !day.isBefore(today)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(2.dp)
                                .height(34.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    when {
                                        day == selected -> Green
                                        enabled -> GreenSoft
                                        else -> Color.Transparent
                                    }
                                )
                                .clickable(enabled = enabled) { onSelect(day) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                day.dayOfMonth.toString(),
                                style = MaterialTheme.typography.labelMedium,
                                color = when {
                                    day == selected -> Color.White
                                    enabled -> MaterialTheme.colorScheme.onSurface
                                    else -> Muted.copy(alpha = .5f)
                                }
                            )
                        }
                    }
                }
                repeat(7 - week.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/**
 * Escolha de dia e horário. Serve para o agendamento novo e para a remarcação, por isso
 * recebe o serviço e o profissional em vez de ler da sessão.
 */
@Composable
fun DateTimeScreen(
    serviceId: String,
    professionalId: String?,
    step: Boolean,
    actionText: String,
    onBack: () -> Unit,
    onChosen: (String) -> Unit,
    error: String? = null,
    loading: Boolean = false,
    price: String? = null,
    viewModel: SlotsViewModel = koinViewModel()
) {
    LaunchedEffect(serviceId, professionalId) { viewModel.select(viewModel.date, serviceId, professionalId) }
    val selected = viewModel.selected

    AppScreen(
        title = "Data e horário",
        onBack = onBack,
        footer = {
            if (selected != null) {
                if (price != null) PriceLine(dayAndTime(selected.dataHora), price)
                else LineItem("Escolhido", dayAndTime(selected.dataHora))
            }
            ErrorText(error)
            AppButton(actionText, enabled = selected != null, loading = loading) {
                selected?.let {
                    viewModel.confirmChoice()
                    onChosen(it.dataHora)
                }
            }
        }
    ) {
        if (step) StepBar(3)
        MonthCalendar(viewModel.date) { viewModel.select(it, serviceId, professionalId) }
        val slots = viewModel.slots
        when {
            viewModel.error != null -> ErrorBlock(viewModel.error.orEmpty()) {
                viewModel.select(viewModel.date, serviceId, professionalId)
            }
            slots == null -> Loading()
            slots.isEmpty() -> Text("Sem horários livres neste dia.", color = Muted)
            else -> {
                val (morning, afternoon) = slots.partition { LocalDateTime.parse(it.dataHora).hour < 12 }
                listOf("Manhã" to morning, "Tarde" to afternoon).filter { it.second.isNotEmpty() }.forEach { (label, period) ->
                    Text(label, style = MaterialTheme.typography.titleSmall)
                    period.chunked(4).forEach { line ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            line.forEach { slot ->
                                val on = slot == selected
                                val shape = RoundedCornerShape(14.dp)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                        .clip(shape)
                                        .background(if (on) Green else Color.White)
                                        .border(1.5.dp, if (on) Green else Line, shape)
                                        .clickable { viewModel.selected = slot },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        time(slot.dataHora),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (on) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            repeat(4 - line.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReviewScreen(
    onBack: () -> Unit,
    onBooked: (AppointmentDto) -> Unit,
    viewModel: ReviewViewModel = koinViewModel(),
    session: BookingSession = koinInject()
) {
    val place = session.place
    val service = session.service
    val slot = session.slot
    val online = place?.pagamentoOnline == true

    AppScreen(
        title = "Revisar",
        onBack = onBack,
        footer = {
            ErrorText(viewModel.error)
            AppButton("Ir para o pagamento", enabled = online, loading = viewModel.isLoading) {
                viewModel.book(onBooked)
            }
        }
    ) {
        StepBar(4)
        if (place == null || service == null || slot == null) {
            Text("Escolha o serviço e o horário novamente.", color = Muted)
            return@AppScreen
        }
        AppCard {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painterResource(categoryCover(place.local.categoria)),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(72.dp).clip(RoundedCornerShape(16.dp))
                )
                Column {
                    Text(place.local.nome, style = MaterialTheme.typography.titleMedium)
                    Text(place.local.endereco.short, style = MaterialTheme.typography.bodySmall, color = Muted)
                }
            }
        }
        AppCard {
            LineItem("Serviço", service.nome)
            LineItem("Profissional", session.professionalName(slot.profissionalId))
            LineItem("Data", fullDay(slot.dataHora))
            LineItem("Horário", "${time(slot.dataHora)} · ${duration(service.duracaoMin)}")
            HorizontalDivider(color = Line)
            PriceLine("Total", money(service.preco))
        }
        place.politicaCancelamento?.let { policy ->
            AppCard {
                Text("Se você cancelar", style = MaterialTheme.typography.titleSmall)
                LineItem("Com 48h ou mais", "${policy.reembolso48h}% de volta")
                LineItem("Entre 24h e 48h", "${policy.reembolso24h}% de volta")
                LineItem("Com menos de 24h", "${policy.reembolsoMenos24h}% de volta")
            }
        }
        if (online) {
            Text(
                "Guardamos o horário por 10 minutos. Ele só fica marcado depois do pagamento.",
                style = MaterialTheme.typography.bodySmall,
                color = Muted
            )
        }
        if (!online) {
            Text(
                "O agendamento pelo app abre assim que o pagamento online for ativado.",
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(GreenSoft).padding(16.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
