package com.colossalgrupo.studioflow.ui.home

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.colossalgrupo.studioflow.ui.components.AppScreen
import com.colossalgrupo.studioflow.ui.components.ButtonKind
import com.colossalgrupo.studioflow.ui.theme.Muted
import org.koin.androidx.compose.koinViewModel

@Composable
fun LocationScreen(onDone: () -> Unit, onBack: (() -> Unit)?, viewModel: LocationViewModel = koinViewModel()) {
    var typed by rememberSaveable { mutableStateOf("") }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        viewModel.useDevice(onDone)
    }

    AppScreen(
        title = "Sua localização",
        onBack = onBack,
        footer = {
            AppButton("Usar minha localização", icon = Icons.Outlined.NearMe, loading = viewModel.isLoading) {
                permission.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
            }
            AppButton(
                if (typed.isBlank()) "Agora não" else "Buscar este endereço",
                kind = ButtonKind.SECONDARY,
                enabled = !viewModel.isLoading
            ) {
                if (typed.isBlank()) onDone() else viewModel.useText(typed, onDone)
            }
        }
    ) {
        Image(
            painterResource(R.drawable.art_map),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(30.dp))
        )
        Text("Onde você está?", Modifier.fillMaxWidth(), style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Text(
            "Com a sua localização, mostramos primeiro o que está mais perto de você.",
            Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.bodyLarge,
            color = Muted,
            textAlign = TextAlign.Center
        )
        AppField(typed, { typed = it }, "Ou digite o bairro ou CEP", placeholder = "Ex.: Pinheiros, São Paulo")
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
