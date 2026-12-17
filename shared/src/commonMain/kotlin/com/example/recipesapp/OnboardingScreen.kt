package com.example.recipesapp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import co.touchlab.kermit.Logger
import com.russhwolf.settings.Settings
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import recipesapp.shared.generated.resources.*

data class OnboardingSlide(
    val emoji: String,
    val titleRes: StringResource,
    val descRes: StringResource
)

@Composable
fun OnboardingScreen(
    settings: Settings,
    onFinish: () -> Unit
) {
    val slides = listOf(
        OnboardingSlide("🍳", Res.string.onboarding_title_1, Res.string.onboarding_desc_1),
        OnboardingSlide("👨‍🍳", Res.string.onboarding_title_2, Res.string.onboarding_desc_2),
        OnboardingSlide("❤️", Res.string.onboarding_title_3, Res.string.onboarding_desc_3)
    )

    val pagerState = rememberPagerState(pageCount = { slides.size })
    val scope = rememberCoroutineScope()

    LaunchedEffect(pagerState.currentPage) {
        Logger.d("Onboarding") { "Current slide: ${pagerState.currentPage + 1}/${slides.size}" }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Кнопка "Пропустити" зверху справа
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = {
                settings.putBoolean("onboarding_done", true)
                Logger.i("Onboarding") { "Onboarding skipped" }
                onFinish()
            }) {
                Text(stringResource(Res.string.btn_skip))
            }
        }

        // Слайди
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f)
        ) { page ->
            val slide = slides[page]
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = slide.emoji, fontSize = 72.sp)
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = stringResource(slide.titleRes),
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(slide.descRes),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Індикатори сторінок
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(vertical = 20.dp)
        ) {
            repeat(slides.size) { index ->
                val color = if (pagerState.currentPage == index) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                }
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(color)
                )
            }
        }

        // Кнопка Далі / Почати
        Button(
            onClick = {
                if (pagerState.currentPage < slides.lastIndex) {
                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                } else {
                    settings.putBoolean("onboarding_done", true)
                    Logger.i("Onboarding") { "Onboarding finished and saved" }
                    onFinish()
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            val isLast = pagerState.currentPage == slides.lastIndex
            Text(stringResource(if (isLast) Res.string.btn_start else Res.string.btn_next))
        }
    }
}