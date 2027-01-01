package com.colossalgrupo.studioflow.ui.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.dp
import com.colossalgrupo.studioflow.R
import com.colossalgrupo.studioflow.ui.components.AppButton
import com.colossalgrupo.studioflow.ui.components.ButtonKind
import com.colossalgrupo.studioflow.ui.theme.Green
import com.colossalgrupo.studioflow.ui.theme.Muted
import kotlinx.coroutines.launch

/** [highlight] é o trecho do título que vem em verde. */
private data class Page(val art: Int, val title: String, val highlight: String, val text: String)

private val pages = listOf(
    Page(
        R.drawable.art_onboarding_1,
        "Encontre quem cuida de você, bem perto",
        "bem perto",
        "Barbearias, manicures, pilates e tranças, do mais próximo ao mais distante."
    ),
    Page(
        R.drawable.art_onboarding_2,
        "Escolha o dia e o horário em segundos",
        "em segundos",
        "Veja os horários livres de cada profissional e marque na hora."
    ),
    Page(
        R.drawable.art_onboarding_3,
        "Pague com Pix ou cartão, direto no app",
        "Pix ou cartão",
        "Seu horário fica garantido e o comprovante fica guardado."
    )
)

private fun Page.styledTitle() = buildAnnotatedString {
    append(title)
    val start = title.indexOf(highlight)
    addStyle(SpanStyle(color = Green), start, start + highlight.length)
}

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val pager = rememberPagerState { pages.size }
    val scope = rememberCoroutineScope()
    val last = pager.currentPage == pages.lastIndex

    Column(Modifier.fillMaxSize().background(Color.White).statusBarsPadding().navigationBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 24.dp, end = 12.dp, top = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(painterResource(R.drawable.ic_logo_mark), contentDescription = null, modifier = Modifier.size(34.dp))
            TextButton(onClick = onFinish) { Text("Pular", color = Muted) }
        }
        HorizontalPager(pager, Modifier.weight(1f)) { index ->
            val page = pages[index]
            BoxWithConstraints(Modifier.fillMaxSize()) {
            // Em tela baixa a arte encolhe, para o título e o texto aparecerem sem rolar.
            val artHeight = (maxHeight * .5f).coerceIn(120.dp, 300.dp)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Image(
                        painterResource(page.art),
                        contentDescription = null,
                        modifier = Modifier.fillMaxWidth().padding(top = 16.dp).height(artHeight)
                    )
                    Row(Modifier.padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        repeat(pages.size) { dot ->
                            Box(
                                Modifier.width(if (dot == index) 26.dp else 8.dp).height(8.dp).clip(CircleShape)
                                    .background(if (dot == index) Green else Color(0xFFC9D8CE))
                            )
                        }
                    }
                    Text(page.styledTitle(), style = MaterialTheme.typography.headlineMedium)
                    Text(page.text, style = MaterialTheme.typography.bodyLarge, color = Muted)
                }
            }
        }
        Column(Modifier.padding(horizontal = 24.dp, vertical = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AppButton(if (last) "Começar" else "Continuar") {
                if (last) onFinish() else scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
            }
            AppButton("Já tenho conta", kind = ButtonKind.TEXT, onClick = onFinish)
        }
    }
}
