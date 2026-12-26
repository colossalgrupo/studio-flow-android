package com.colossalgrupo.studioflow.ui.splash

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.colossalgrupo.studioflow.ui.components.BrandLogo
import com.colossalgrupo.studioflow.domain.repository.SessionState
import org.koin.androidx.compose.koinViewModel

@Composable
fun SplashScreen(
    onFinished: (SessionState) -> Unit,
    viewModel: SplashViewModel = koinViewModel()
) {
    LaunchedEffect(viewModel.session) {
        viewModel.session?.let(onFinished)
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            BrandLogo()
            Text(
                text = "Agendamento e pagamento para o seu negócio de beleza e bem-estar",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 24.dp)
            )
        }
    }
}
