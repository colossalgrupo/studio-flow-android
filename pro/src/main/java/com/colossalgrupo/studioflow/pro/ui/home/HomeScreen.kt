package com.colossalgrupo.studioflow.pro.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.colossalgrupo.studioflow.pro.data.remote.PerfilDto
import com.colossalgrupo.studioflow.pro.ui.HELP_URL
import com.colossalgrupo.studioflow.pro.ui.TERMS_URL
import com.colossalgrupo.studioflow.pro.ui.components.AppButton
import com.colossalgrupo.studioflow.pro.ui.components.AppCard
import com.colossalgrupo.studioflow.pro.ui.components.BottomTabs
import com.colossalgrupo.studioflow.pro.ui.components.ButtonKind
import com.colossalgrupo.studioflow.pro.ui.components.ErrorBlock
import com.colossalgrupo.studioflow.pro.ui.components.IconTile
import com.colossalgrupo.studioflow.pro.ui.components.Initials
import com.colossalgrupo.studioflow.pro.ui.components.Loading
import com.colossalgrupo.studioflow.pro.ui.components.NavRow
import com.colossalgrupo.studioflow.pro.ui.theme.Background
import com.colossalgrupo.studioflow.pro.ui.theme.Muted
import org.koin.androidx.compose.koinViewModel

private val TABS = listOf(
    "Agenda" to Icons.Outlined.CalendarMonth,
    "Horários" to Icons.Outlined.Schedule,
    "Ganhos" to Icons.Outlined.AccountBalanceWallet,
    "Perfil" to Icons.Outlined.Person
)

@Composable
fun HomeScreen(
    onChangePassword: () -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: HomeViewModel = koinViewModel()
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize().background(Background)) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(TABS[tab].first, style = MaterialTheme.typography.headlineSmall)
            val profile = viewModel.profile
            val error = viewModel.errorMessage
            when {
                tab == 3 -> ProfileTab(profile, error, viewModel, onChangePassword, onLoggedOut)
                error != null -> ErrorBlock(error, viewModel::load)
                profile == null -> Loading()
                tab == 0 -> ComingSoon(
                    TABS[0].second,
                    "Olá, ${profile.nome.substringBefore(' ')}!",
                    "Sua agenda na ${profile.estabelecimento} aparece aqui em breve."
                )
                tab == 1 -> ComingSoon(TABS[1].second, "Seus horários", "Em breve você vai bloquear horários e pedir hora extra por aqui.")
                else -> ComingSoon(TABS[2].second, "Seus ganhos", "Em breve você vai acompanhar o que ganhou e os repasses.")
            }
        }
        BottomTabs(TABS, tab) { tab = it }
    }
}

@Composable
private fun ComingSoon(icon: ImageVector, title: String, message: String) {
    AppCard {
        IconTile(icon)
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(message, style = MaterialTheme.typography.bodyMedium, color = Muted)
    }
}

@Composable
private fun ProfileTab(
    profile: PerfilDto?,
    error: String?,
    viewModel: HomeViewModel,
    onChangePassword: () -> Unit,
    onLoggedOut: () -> Unit
) {
    val links = LocalUriHandler.current
    when {
        error != null -> ErrorBlock(error, viewModel::load)
        profile == null -> Loading()
        else -> AppCard {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Initials(profile.nome)
                Column {
                    Text(profile.nome, style = MaterialTheme.typography.titleMedium)
                    Text(profile.estabelecimento, style = MaterialTheme.typography.bodyMedium, color = Muted)
                    Text(profile.email, style = MaterialTheme.typography.bodySmall, color = Muted)
                }
            }
        }
    }
    // As opções continuam disponíveis mesmo sem conseguir carregar os dados.
    AppCard {
        NavRow(Icons.Outlined.Lock, "Alterar senha", onChangePassword)
        NavRow(Icons.Outlined.HelpOutline, "Ajuda") { links.openUri(HELP_URL) }
        NavRow(Icons.Outlined.Description, "Termos e privacidade") { links.openUri(TERMS_URL) }
    }
    AppButton("Sair", kind = ButtonKind.DANGER) { viewModel.logout(onLoggedOut) }
}
