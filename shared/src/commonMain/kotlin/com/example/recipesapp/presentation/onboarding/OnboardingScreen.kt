package com.example.recipesapp.presentation.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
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
import androidx.window.core.layout.WindowHeightSizeClass
import androidx.window.core.layout.WindowSizeClass
import androidx.window.core.layout.WindowWidthSizeClass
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
    onNavigateToAuth: () -> Unit,
    windowSizeClass: WindowSizeClass = currentWindowAdaptiveInfo().windowSizeClass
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

    val widthClass = windowSizeClass.windowWidthSizeClass
    val heightClass = windowSizeClass.windowHeightSizeClass
    val isTwoPane = widthClass == WindowWidthSizeClass.EXPANDED ||
        heightClass == WindowHeightSizeClass.COMPACT
    val isMedium = widthClass == WindowWidthSizeClass.MEDIUM && !isTwoPane

    val onPrimaryAction = {
        if (state.isLastPage) {
            viewModel.onIntent(OnboardingIntent.FinishClicked)
        } else {
            viewModel.onIntent(OnboardingIntent.NextClicked)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    when {
                        isTwoPane -> Modifier.widthIn(max = 960.dp).padding(horizontal = 32.dp, vertical = 16.dp)
                        isMedium -> Modifier.widthIn(max = 560.dp).padding(horizontal = 32.dp, vertical = 24.dp)
                        else -> Modifier.padding(24.dp)
                    }
                ),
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
                if (isTwoPane) {
                    TwoPaneOnboardingSlide(slide = slide)
                } else {
                    VerticalOnboardingSlide(
                        slide = slide,
                        isMedium = isMedium
                    )
                }
            }

            if (isTwoPane) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PageIndicators(
                        totalPages = slides.size,
                        currentPage = state.currentPage
                    )
                    Button(
                        onClick = onPrimaryAction,
                        modifier = Modifier
                            .widthIn(min = 180.dp, max = 280.dp)
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(stringResource(if (state.isLastPage) Res.string.btn_start else Res.string.btn_next))
                    }
                }
            } else {
                PageIndicators(
                    totalPages = slides.size,
                    currentPage = state.currentPage,
                    modifier = Modifier.padding(vertical = 20.dp)
                )
                Button(
                    onClick = onPrimaryAction,
                    modifier = Modifier
                        .then(if (isMedium) Modifier.widthIn(max = 360.dp) else Modifier)
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(stringResource(if (state.isLastPage) Res.string.btn_start else Res.string.btn_next))
                }
            }
        }
    }
}

@Composable
private fun VerticalOnboardingSlide(
    slide: OnboardingSlide,
    isMedium: Boolean
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.size(if (isMedium) 148.dp else 120.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(text = slide.emoji, fontSize = if (isMedium) 76.sp else 64.sp)
            }
        }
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
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun TwoPaneOnboardingSlide(
    slide: OnboardingSlide
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(32.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier.size(140.dp),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = slide.emoji, fontSize = 72.sp)
                }
            }
        }

        Column(
            modifier = Modifier.weight(1.3f),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = stringResource(slide.titleRes),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Start
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(slide.descRes),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f),
                textAlign = TextAlign.Start
            )
        }
    }
}

@Composable
private fun PageIndicators(
    totalPages: Int,
    currentPage: Int,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
    ) {
        repeat(totalPages) { index ->
            val color = if (currentPage == index) {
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
}