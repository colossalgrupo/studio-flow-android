package com.colossalgrupo.studioflow.ui.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.colossalgrupo.studioflow.R
import com.colossalgrupo.studioflow.ui.components.AppButton
import com.colossalgrupo.studioflow.ui.components.ButtonKind
import com.colossalgrupo.studioflow.ui.theme.Green
import com.colossalgrupo.studioflow.ui.theme.Line
import com.colossalgrupo.studioflow.ui.theme.Muted
import kotlinx.coroutines.launch

private data class Page(val art: Int, val title: String, val text: String)

private val pages = listOf(
    Page(R.drawable.art_onboarding_1, "Encontre quem cuida de você, bem perto", "Barbearias, manicures, pilates e tranças, do mais próximo ao mais distante."),
    Page(R.drawable.art_onboarding_2, "Escolha o dia e o horário em segundos", "Veja os horários livres de cada profissional e marque na hora."),
    Page(R.drawable.art_onboarding_3, "Seu horário garantido, sem ligação", "Acompanhe, remarque e veja como chegar, tudo pelo app.")
)

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val pager = rememberPagerState { pages.size }
    val scope = rememberCoroutineScope()
    val last = pager.currentPage == pages.lastIndex

    Column(Modifier.fillMaxSize().background(Color.White).statusBarsPadding().navigationBarsPadding()) {
        TextButton(onClick = onFinish, modifier = Modifier.align(Alignment.End).padding(horizontal = 12.dp)) {
            Text("Pular", color = Muted)
        }
        HorizontalPager(pager, Modifier.weight(1f)) { index ->
            val page = pages[index]
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Image(painterResource(page.art), contentDescription = null, modifier = Modifier.fillMaxWidth().height(300.dp))
                Text(page.title, style = MaterialTheme.typography.headlineMedium)
                Text(page.text, style = MaterialTheme.typography.bodyLarge, color = Muted)
            }
        }
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(pages.size) { index ->
                    val current = index == pager.currentPage
                    Box(
                        Modifier.width(if (current) 26.dp else 8.dp).height(8.dp).clip(CircleShape)
                            .background(if (current) Green else Line)
                    )
                }
            }
            AppButton(if (last) "Começar" else "Continuar") {
                if (last) onFinish() else scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
            }
            AppButton("Já tenho conta", kind = ButtonKind.TEXT, onClick = onFinish)
        }
    }
}
