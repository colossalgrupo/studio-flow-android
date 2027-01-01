package com.colossalgrupo.studioflow.ui.home

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AccessibilityNew
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.PanTool
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.colossalgrupo.studioflow.data.remote.dto.AppointmentDto
import com.colossalgrupo.studioflow.data.remote.dto.PlaceDto
import com.colossalgrupo.studioflow.ui.PRIVACY_URL
import com.colossalgrupo.studioflow.ui.TERMS_URL
import com.colossalgrupo.studioflow.ui.components.AppCard
import com.colossalgrupo.studioflow.ui.components.Badge
import com.colossalgrupo.studioflow.ui.components.BottomTabs
import com.colossalgrupo.studioflow.ui.components.ErrorBlock
import com.colossalgrupo.studioflow.ui.components.IconTile
import com.colossalgrupo.studioflow.ui.components.Initials
import com.colossalgrupo.studioflow.ui.components.Loading
import com.colossalgrupo.studioflow.ui.components.NavRow
import com.colossalgrupo.studioflow.ui.components.categoryColors
import com.colossalgrupo.studioflow.ui.components.categoryCover
import com.colossalgrupo.studioflow.ui.components.categoryIcon
import com.colossalgrupo.studioflow.ui.components.categoryLabel
import com.colossalgrupo.studioflow.ui.components.dayAndMonth
import com.colossalgrupo.studioflow.ui.components.dayAndTime
import com.colossalgrupo.studioflow.ui.components.distance
import com.colossalgrupo.studioflow.ui.components.moneyShort
import com.colossalgrupo.studioflow.ui.components.time
import com.colossalgrupo.studioflow.ui.theme.Amber
import com.colossalgrupo.studioflow.ui.theme.AmberSoft
import com.colossalgrupo.studioflow.ui.theme.BrandGradient
import com.colossalgrupo.studioflow.ui.theme.Danger
import com.colossalgrupo.studioflow.ui.theme.DangerSoft
import com.colossalgrupo.studioflow.ui.theme.Green
import com.colossalgrupo.studioflow.ui.theme.GreenOnDark
import com.colossalgrupo.studioflow.ui.theme.GreenSoft
import com.colossalgrupo.studioflow.ui.theme.Ink
import com.colossalgrupo.studioflow.ui.theme.Line
import com.colossalgrupo.studioflow.ui.theme.Muted
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeScreen(
    onPlace: (String) -> Unit,
    onAppointment: (String) -> Unit,
    onChangeLocation: () -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: HomeViewModel = koinViewModel()
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(Unit) { viewModel.load() }

    Column(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            viewModel.error?.let { ErrorBlock(it, viewModel::load) }
            when (tab) {
                0 -> Explore(viewModel, onPlace, onAppointment, onChangeLocation)
                1 -> Agenda(viewModel, onAppointment)
                else -> Profile(viewModel, onLoggedOut, onChangeLocation)
            }
        }
        BottomTabs(
            listOf("Início" to Icons.Outlined.Home, "Agenda" to Icons.Outlined.CalendarMonth, "Perfil" to Icons.Outlined.Person),
            selected = tab,
            onSelect = { tab = it }
        )
    }
}

private val categories: List<Triple<String?, String, ImageVector>> = listOf(
    Triple(null, "Todos", Icons.Outlined.AutoAwesome),
    Triple("BARBEARIA", "Barbearia", Icons.Outlined.ContentCut),
    Triple("MANICURE", "Manicure", Icons.Outlined.PanTool),
    Triple("ESTUDIO_PILATES", "Pilates", Icons.Outlined.AccessibilityNew),
    Triple("TRANCISTA", "Tranças", Icons.Outlined.Face),
    Triple("PERSONAL_TRAINER", "Personal", Icons.Outlined.AccessibilityNew),
    Triple("MASSOTERAPIA", "Massagem", Icons.Outlined.PanTool),
    Triple("PODOLOGIA", "Podologia", Icons.Outlined.PanTool),
    Triple("OUTRO", "Outros", Icons.Outlined.AutoAwesome)
)

@Composable
private fun Explore(
    viewModel: HomeViewModel,
    onPlace: (String) -> Unit,
    onAppointment: (String) -> Unit,
    onChangeLocation: () -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxWidth().clickable(onClick = onChangeLocation)) {
        Text("Olá, ${viewModel.userName.substringBefore(' ')}", style = MaterialTheme.typography.bodyMedium, color = Muted)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(Icons.Outlined.Place, contentDescription = null, tint = Green, modifier = Modifier.size(18.dp))
            Text(
                viewModel.origin?.label ?: "Escolher localização",
                Modifier.weight(1f, fill = false),
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = "Mudar localização", modifier = Modifier.size(18.dp))
        }
    }
    val focus = LocalFocusManager.current
    fun type(text: String) {
        query = text
        viewModel.search(text)
    }
    SearchField(query, ::type)
    if (viewModel.suggestions.isNotEmpty()) {
        AppCard {
            Text("Ver o que há perto de", style = MaterialTheme.typography.labelMedium, color = Muted)
            viewModel.suggestions.forEach { address ->
                NavRow(Icons.Outlined.Place, address.label) {
                    viewModel.choose(address)
                    query = ""
                    focus.clearFocus()
                }
            }
        }
    }

    viewModel.upcoming().firstOrNull()?.let { next ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(BrandGradient)
                .clickable { onAppointment(next.id) }
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Initials(next.profissionalNome, 56.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Seu próximo horário", style = MaterialTheme.typography.bodySmall, color = GreenOnDark)
                Text(dayAndTime(next.dataHora), style = MaterialTheme.typography.titleMedium, color = Color.White)
                Text(
                    "${next.servicoNome} · ${next.estabelecimentoNome}",
                    style = MaterialTheme.typography.bodySmall,
                    color = GreenOnDark,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, tint = Color.White)
        }
    }

    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        categories.forEach { (value, label, icon) ->
            val selected = category == value
            Column(
                // Com a fonte do sistema maior, a coluna alarga em vez de cortar o nome.
                modifier = Modifier.widthIn(min = 62.dp).clickable { category = value },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(RoundedCornerShape(21.dp))
                        .background(if (selected) BrandGradient else SolidColor(Color.White)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = if (selected) Color.White else Green)
                }
                Text(label, style = MaterialTheme.typography.labelSmall, color = if (selected) Green else Ink, maxLines = 1, softWrap = false)
            }
        }
    }

    val origin = viewModel.origin
    val chosen = viewModel.isAddressChosen && origin != null
    Text(
        if (chosen) "Perto do endereço escolhido" else "Perto de você",
        style = MaterialTheme.typography.titleMedium
    )
    if (chosen) {
        Text(
            "Voltar para a minha localização",
            Modifier.clickable(onClick = viewModel::useMyLocation).padding(vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
            color = Green
        )
    }
    val places = viewModel.places
    if (places == null) {
        if (viewModel.isLoading) Loading()
        return
    }
    val matching = places
        .filter { category == null || it.categoria == category }
        .filter { query.isBlank() || "${it.nome} ${it.endereco.bairro}".contains(query.trim(), ignoreCase = true) }
    // Enquanto as distâncias não chegam, mostra tudo junto em vez de dizer que não há nada perto.
    val measured = origin != null && viewModel.distances.isNotEmpty()
    val (near, far) = splitByDistance(matching, measured) { viewModel.distances[it.id] }
    if (near.isEmpty()) {
        Text(
            if (far.isEmpty()) "Nada por aqui ainda." else "Ainda não há estabelecimentos em até 50 km.",
            color = Muted
        )
    }
    near.forEach { PlaceCard(it, viewModel.distances[it.id]) { onPlace(it.id) } }
    if (far.isNotEmpty()) {
        Text("Mais distantes", style = MaterialTheme.typography.titleMedium)
        far.forEach { PlaceCard(it, viewModel.distances[it.id]) { onPlace(it.id) } }
    }
}

@Composable
private fun PlaceCard(place: PlaceDto, meters: Float?, onClick: () -> Unit) {
    AppCard(onClick = onClick, padding = 12.dp) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(
                painterResource(categoryCover(place.categoria)),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(88.dp).clip(RoundedCornerShape(16.dp))
            )
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(place.nome, style = MaterialTheme.typography.titleSmall)
                Text("${categoryLabel(place.categoria)} · ${place.endereco.bairro}", style = MaterialTheme.typography.bodySmall, color = Muted)
                Text(
                    listOfNotNull(meters?.let(::distance), "desde ${moneyShort(place.precoAPartir)}").joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted
                )
            }
        }
    }
}

@Composable
private fun Agenda(viewModel: HomeViewModel, onAppointment: (String) -> Unit) {
    var past by rememberSaveable { mutableStateOf(false) }
    Text("Sua agenda", style = MaterialTheme.typography.headlineSmall)
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.surfaceVariant).padding(4.dp)
    ) {
        listOf("Próximos" to false, "Anteriores" to true).forEach { (label, value) ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(13.dp))
                    .background(if (past == value) Color.White else Color.Transparent)
                    .clickable { past = value }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(label, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
    if (viewModel.appointments == null) {
        if (viewModel.isLoading) Loading()
        return
    }
    val items = if (past) viewModel.past() else viewModel.upcoming()
    if (items.isEmpty()) Text("Nenhum horário por aqui.", color = Muted)
    items.forEach { AppointmentCard(it) { onAppointment(it.id) } }
}

@Composable
private fun AppointmentCard(item: AppointmentDto, onClick: () -> Unit) {
    AppCard(onClick = onClick) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            val (color, background) = categoryColors(item.categoria)
            IconTile(categoryIcon(item.categoria), color = color, background = background)
            Column(Modifier.weight(1f)) {
                Text(item.servicoNome, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    item.estabelecimentoNome,
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            StatusBadge(item)
        }
        HorizontalDivider(Modifier.padding(top = 4.dp), color = Line)
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            IconText(Icons.Outlined.CalendarToday, dayAndMonth(item.dataHora))
            IconText(Icons.Outlined.Schedule, time(item.dataHora))
        }
    }
}

@Composable
private fun IconText(icon: ImageVector, text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = Green, modifier = Modifier.size(16.dp))
        Text(text, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun SearchField(value: String, onChange: (String) -> Unit) {
    TextField(
        value = value,
        onValueChange = onChange,
        singleLine = true,
        placeholder = {
            Text(
                "Buscar local ou endereço",
                color = Muted,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = Muted) },
        textStyle = MaterialTheme.typography.bodyMedium,
        shape = RoundedCornerShape(18.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(18.dp), ambientColor = Color(0x220E3C20), spotColor = Color(0x330E3C20))
    )
}

@Composable
fun StatusBadge(item: AppointmentDto) {
    when {
        item.status == "CANCELADO" -> Badge("Cancelado", Danger, DangerSoft)
        item.status == "CONCLUIDO" -> Badge("Concluído", Muted, GreenSoft)
        item.status == "PENDENTE_PAGAMENTO" ->
            Badge(if (item.reservadoAte != null) "Reservado" else "Pagar", Amber, AmberSoft)
        item.pagamento?.status == "APROVADO" -> Badge("Pago")
        else -> Badge("Confirmado")
    }
}

@Composable
private fun Profile(viewModel: HomeViewModel, onLoggedOut: () -> Unit, onChangeLocation: () -> Unit) {
    val context = LocalContext.current
    fun open(url: String) = context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))

    var confirmDelete by rememberSaveable { mutableStateOf(false) }

    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Initials(viewModel.userName, 96.dp)
        Text(viewModel.userName, style = MaterialTheme.typography.titleLarge)
        Text(viewModel.userEmail, style = MaterialTheme.typography.bodyMedium, color = Muted)
    }
    AppCard {
        NavRow(Icons.Outlined.Place, "Minha localização", onChangeLocation)
    }
    AppCard {
        NavRow(Icons.Outlined.HelpOutline, "Ajuda") { open("mailto:contato@studioschedulle.com.br") }
        NavRow(Icons.Outlined.Description, "Termos de uso") { open(TERMS_URL) }
        NavRow(Icons.Outlined.PrivacyTip, "Privacidade") { open(PRIVACY_URL) }
        NavRow(Icons.AutoMirrored.Outlined.Logout, "Sair") { viewModel.logout(onLoggedOut) }
    }
    TextButton(
        onClick = {
            viewModel.deleteError = null
            confirmDelete = true
        },
        modifier = Modifier.fillMaxWidth()
    ) { Text("Excluir minha conta", color = Muted) }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Excluir sua conta?") },
            text = {
                Text(
                    viewModel.deleteError
                        ?: "Seus dados de acesso são apagados e não dá para desfazer. " +
                        "Registros de pagamento ficam guardados, sem o seu nome, pelo prazo da lei."
                )
            },
            confirmButton = {
                TextButton(enabled = !viewModel.isDeleting, onClick = { viewModel.deleteAccount(onLoggedOut) }) {
                    Text("Excluir", color = Danger)
                }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Voltar") } }
        )
    }
}
