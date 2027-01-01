package com.colossalgrupo.studioflow.ui.home

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NearMe
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.colossalgrupo.studioflow.R
import com.colossalgrupo.studioflow.ui.auth.ErrorText
import com.colossalgrupo.studioflow.ui.components.AppButton
import com.colossalgrupo.studioflow.ui.components.AppField
import com.colossalgrupo.studioflow.ui.components.BackButton
import com.colossalgrupo.studioflow.ui.components.ButtonKind
import com.colossalgrupo.studioflow.ui.theme.Muted
import org.koin.androidx.compose.koinViewModel

@Composable
fun LocationScreen(onDone: () -> Unit, onBack: (() -> Unit)?, viewModel: LocationViewModel = koinViewModel()) {
    var typing by rememberSaveable { mutableStateOf(false) }
    var typed by rememberSaveable { mutableStateOf("") }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        viewModel.useDevice(onDone)
    }

    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .statusBarsPadding().navigationBarsPadding().imePadding()
    ) {
        BoxWithConstraints(Modifier.weight(1f)) {
        // O mapa usa o que a tela tiver, sem empurrar o texto para trás dos botões.
        val mapHeight = if (typing) (maxHeight * .35f).coerceIn(96.dp, 220.dp) else (maxHeight * .6f).coerceIn(140.dp, 420.dp)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box {
                    Image(
                        painterResource(R.drawable.art_map),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(mapHeight).clip(RoundedCornerShape(30.dp))
                    )
                    if (onBack != null) Box(Modifier.padding(12.dp)) { BackButton(onBack) }
                }
                Text("Onde você está?", Modifier.fillMaxWidth().padding(top = 8.dp), style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
                Text(
                    "Com a sua localização, mostramos primeiro os horários mais perto de você.",
                    Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Muted,
                    textAlign = TextAlign.Center
                )
                if (typing) AppField(typed, { typed = it }, "Rua, bairro ou cidade", placeholder = "Ex.: Pinheiros, São Paulo")
                ErrorText(viewModel.error)
                Text(
                    "Posição dos estabelecimentos: © colaboradores do OpenStreetMap.",
                    Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                    textAlign = TextAlign.Center
                )
            }
        }
        Column(Modifier.padding(start = 20.dp, end = 20.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            AppButton("Usar minha localização", icon = Icons.Outlined.NearMe, loading = viewModel.isLoading) {
                permission.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
            }
            AppButton(
                if (typing) "Buscar este endereço" else "Digitar rua, bairro ou cidade",
                kind = ButtonKind.SECONDARY,
                enabled = !viewModel.isLoading && (!typing || typed.isNotBlank())
            ) {
                if (typing) viewModel.useText(typed, onDone) else typing = true
            }
        }
    }
}
