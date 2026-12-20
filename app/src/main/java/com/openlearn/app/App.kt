package com.openlearn.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openlearn.app.i18n.Strings
import com.openlearn.app.model.Course
import com.openlearn.app.state.AppViewModel
import com.openlearn.app.state.Tab
import com.openlearn.app.state.UiState
import com.openlearn.app.ui.components.BrandMark
import com.openlearn.app.ui.components.PrimaryButton
import com.openlearn.app.ui.screens.HomeScreen
import com.openlearn.app.ui.screens.LessonScreen
import com.openlearn.app.ui.screens.OnboardingScreen
import com.openlearn.app.ui.screens.PracticeScreen
import com.openlearn.app.ui.screens.ProfileScreen
import com.openlearn.app.ui.theme.OpenLearnTheme
import kotlinx.coroutines.delay

@Composable
fun OpenLearnApp(viewModel: AppViewModel) {
    OpenLearnTheme {
        val state by viewModel.state.collectAsState()
        val t = remember(state.language) { Strings(state.language) }
        val course = state.course

        LaunchedEffect(Unit) {
            while (true) {
                delay(30_000)
                viewModel.refreshHearts()
            }
        }

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            when {
                state.loadError -> LoadErrorScreen(t, onRetry = viewModel::retryLoad)
                !state.loaded || course == null -> SplashScreen(t)
                state.lesson != null -> LessonScreen(
                    state = state,
                    course = course,
                    t = t,
                    viewModel = viewModel,
                )
                !state.progress.onboarded -> OnboardingScreen(
                    state = state,
                    course = course,
                    t = t,
                    viewModel = viewModel,
                )
                else -> MainShell(
                    state = state,
                    course = course,
                    t = t,
                    viewModel = viewModel,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SplashScreen(t: Strings) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(32.dp),
        ) {
            BrandMark(
                size = 108.dp,
                circleColor = MaterialTheme.colorScheme.onPrimary,
                ringColor = MaterialTheme.colorScheme.primary,
                sparkColor = Color(0xFFFFD54F),
            )
            Spacer(Modifier.height(22.dp))
            Text(
                text = t.appName,
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onPrimary,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = t.tagline,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(34.dp))
            LoadingIndicator(
                modifier = Modifier.size(44.dp),
                color = MaterialTheme.colorScheme.onPrimary,
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = t.loading,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
            )
        }
    }
}

@Composable
private fun LoadErrorScreen(t: Strings, onRetry: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            BrandMark(size = 76.dp)
            Spacer(Modifier.height(22.dp))
            Text(
                text = t.loadErrorTitle,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = t.loadErrorText,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(24.dp))
            PrimaryButton(text = t.retry, emoji = "🔄", onClick = onRetry)
        }
    }
}

private data class NavEntry(val tab: Tab, val emoji: String, val selectedEmoji: String)

@Composable
private fun MainShell(
    state: UiState,
    course: Course,
    t: Strings,
    viewModel: AppViewModel,
) {
    val entries = listOf(
        NavEntry(Tab.HOME, "🏠", "🏡"),
        NavEntry(Tab.PRACTICE, "🎯", "🎯"),
        NavEntry(Tab.PROFILE, "👤", "👤"),
    )
    BackHandler(enabled = state.tab != Tab.HOME) { viewModel.selectTab(Tab.HOME) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                tonalElevation = 0.dp,
            ) {
                entries.forEach { entry ->
                    val selected = state.tab == entry.tab
                    val label = when (entry.tab) {
                        Tab.HOME -> t.navLearn
                        Tab.PRACTICE -> t.navPractice
                        Tab.PROFILE -> t.navProfile
                    }
                    NavigationBarItem(
                        selected = selected,
                        onClick = { viewModel.selectTab(entry.tab) },
                        icon = {
                            Text(
                                text = if (selected) entry.selectedEmoji else entry.emoji,
                                fontSize = if (selected) 25.sp else 22.sp,
                            )
                        },
                        label = {
                            Text(
                                text = label,
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.onSurface,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                    )
                }
            }
        },
    ) { innerPadding ->
        AnimatedContent(
            targetState = state.tab,
            transitionSpec = {
                fadeIn(tween(220)) togetherWith fadeOut(tween(160))
            },
            label = "mainTab",
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) { tab ->
            when (tab) {
                Tab.HOME -> HomeScreen(
                    state = state,
                    course = course,
                    t = t,
                    viewModel = viewModel,
                )
                Tab.PRACTICE -> PracticeScreen(
                    state = state,
                    course = course,
                    t = t,
                    viewModel = viewModel,
                )
                Tab.PROFILE -> ProfileScreen(
                    state = state,
                    course = course,
                    t = t,
                    viewModel = viewModel,
                )
            }
        }
    }
}
