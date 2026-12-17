package com.example.recipesapp.presentation.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.distinctUntilChanged
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import recipesapp.shared.generated.resources.Res
import recipesapp.shared.generated.resources.btn_next
import recipesapp.shared.generated.resources.btn_skip
import recipesapp.shared.generated.resources.btn_start
import recipesapp.shared.generated.resources.onboarding_desc_1
import recipesapp.shared.generated.resources.onboarding_desc_2
import recipesapp.shared.generated.resources.onboarding_desc_3
import recipesapp.shared.generated.resources.onboarding_title_1
import recipesapp.shared.generated.resources.onboarding_title_2
import recipesapp.shared.generated.resources.onboarding_title_3

private data class OnboardingSlide(
    val emoji: String,
    val titleRes: StringResource,
    val descRes: StringResource
)

@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel,
    onNavigateToAuth: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    val slides = listOf(
        OnboardingSlide("🍳", Res.string.onboarding_title_1, Res.string.onboarding_desc_1),
        OnboardingSlide("👨‍🍳", Res.string.onboarding_title_2, Res.string.onboarding_desc_2),
        OnboardingSlide("❤️", Res.string.onboarding_title_3, Res.string.onboarding_desc_3)
    )

    val pagerState = rememberPagerState(
        initialPage = state.currentPage,
        pageCount = { slides.size }
    )

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                OnboardingEffect.NavigateToAuth -> onNavigateToAuth()
            }
        }
    }

    LaunchedEffect(state.currentPage) {
        if (pagerState.currentPage != state.currentPage) {
            pagerState.animateScrollToPage(state.currentPage)
        }
    }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .collect { page ->
                viewModel.onIntent(OnboardingIntent.PageChanged(page))
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = { viewModel.onIntent(OnboardingIntent.SkipClicked) }) {
                Text(stringResource(Res.string.btn_skip))
            }
        }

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

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(vertical = 20.dp)
        ) {
            repeat(slides.size) { index ->
                val color = if (state.currentPage == index) {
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

        Button(
            onClick = {
                if (state.isLastPage) {
                    viewModel.onIntent(OnboardingIntent.FinishClicked)
                } else {
                    viewModel.onIntent(OnboardingIntent.NextClicked)
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text(stringResource(if (state.isLastPage) Res.string.btn_start else Res.string.btn_next))
        }
    }
}