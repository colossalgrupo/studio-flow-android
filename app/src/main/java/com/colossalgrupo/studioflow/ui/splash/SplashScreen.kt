package com.colossalgrupo.studioflow.ui.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.colossalgrupo.studioflow.R
import com.colossalgrupo.studioflow.domain.repository.SessionState
import com.colossalgrupo.studioflow.ui.theme.BrandGradient
import com.colossalgrupo.studioflow.ui.theme.GreenOnDark
import org.koin.androidx.compose.koinViewModel

@Composable
fun SplashScreen(
    onFinished: (SessionState) -> Unit,
    viewModel: SplashViewModel = koinViewModel()
) {
    LaunchedEffect(viewModel.session) {
        viewModel.session?.let(onFinished)
    }

    Column(
        modifier = Modifier.fillMaxSize().background(BrandGradient).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painterResource(R.drawable.ic_logo_mark),
            contentDescription = null,
            colorFilter = ColorFilter.tint(Color.White),
            modifier = Modifier.size(140.dp)
        )
        Text("Studio Schedulle", style = MaterialTheme.typography.headlineMedium, color = Color.White)
        Text(
            "Seu horário, sem ligação e sem fila",
            style = MaterialTheme.typography.bodyLarge,
            color = GreenOnDark,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}
