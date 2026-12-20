package com.openlearn.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openlearn.app.i18n.Strings
import com.openlearn.app.model.Course
import com.openlearn.app.state.AppViewModel
import com.openlearn.app.state.UiState
import com.openlearn.app.ui.components.BrandMark
import com.openlearn.app.ui.components.PrimaryButton
import com.openlearn.app.ui.components.SelectableCard

@Composable
fun OnboardingScreen(
    state: UiState,
    course: Course,
    t: Strings,
    viewModel: AppViewModel,
) {
    BackHandler(enabled = state.onboardingStep > 0) {
        viewModel.setOnboardingStep(state.onboardingStep - 1)
    }

    val background = MaterialTheme.colorScheme.background
    val hero = MaterialTheme.colorScheme.primaryContainer

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(hero.copy(alpha = 0.9f), background, background))),
    ) {
        AnimatedContent(
            targetState = state.onboardingStep,
            transitionSpec = {
                (fadeIn(tween(260)) + slideInHorizontally(tween(300)) { it / 5 }) togetherWith
                    (fadeOut(tween(160)) + slideOutHorizontally(tween(220)) { -it / 6 })
            },
            label = "onboardingStep",
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
        ) { step ->
            if (step == 0) {
                LanguageStep(
                    selected = state.onboardingLanguage,
                    loading = state.course?.language != state.onboardingLanguage,
                    t = t,
                    onSelect = viewModel::setOnboardingLanguage,
                    onNext = { viewModel.setOnboardingStep(1) },
                )
            } else {
                LevelAndGoalStep(
                    state = state,
                    course = course,
                    t = t,
                    onBack = { viewModel.setOnboardingStep(0) },
                    onSelectLevel = viewModel::setOnboardingLevel,
                    onSelectGoal = viewModel::setOnboardingGoal,
                    onStart = viewModel::finishOnboarding,
                )
            }
        }
    }
}

@Composable
private fun LanguageStep(
    selected: String,
    loading: Boolean,
    t: Strings,
    onSelect: (String) -> Unit,
    onNext: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(14.dp))
        BrandMark(size = 92.dp)
        Spacer(Modifier.height(14.dp))
        Text(
            text = t.appName,
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = t.tagline,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = t.heroSubtitle,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(28.dp))
        Text(
            text = t.chooseLanguage,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = t.chooseLanguageHint,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(16.dp))

        LanguageCard(
            flag = "🇷🇺",
            title = t.languageRussian,
            subtitle = t.languageRussianHint,
            nativeSample = "Привет! Как дела?",
            selected = selected == "ru",
            onClick = { onSelect("ru") },
        )
        Spacer(Modifier.height(12.dp))
        LanguageCard(
            flag = "🇵🇱",
            title = t.languagePolish,
            subtitle = t.languagePolishHint,
            nativeSample = "Cześć! Jak się masz?",
            selected = selected == "pl",
            onClick = { onSelect("pl") },
        )

        Spacer(Modifier.weight(1f))
        Spacer(Modifier.height(24.dp))
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(28.dp),
                strokeWidth = 3.dp,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(12.dp))
        }
        PrimaryButton(
            text = t.continueBtn,
            emoji = "→",
            onClick = onNext,
            enabled = !loading,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = t.versionLabel,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun LanguageCard(
    flag: String,
    title: String,
    subtitle: String,
    nativeSample: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    SelectableCard(
        selected = selected,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        content = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(flag, fontSize = 28.sp)
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "«$nativeSample»",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                if (selected) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(32.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("✓", fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        },
    )
}

@Composable
private fun LevelAndGoalStep(
    state: UiState,
    course: Course,
    t: Strings,
    onBack: () -> Unit,
    onSelectLevel: (Int) -> Unit,
    onSelectGoal: (Int) -> Unit,
    onStart: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            TextButton(onClick = onBack) {
                Text("← ${t.back}", fontWeight = FontWeight.Bold)
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                Text(
                    text = t.stepOfTwo,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = t.onboardingStartTitle,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = t.onboardingStartHint,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(14.dp))

        course.levels.forEachIndexed { index, level ->
            val selected = index == state.onboardingLevel
            val start = course.levelStartPosition(index)
            SelectableCard(
                selected = selected,
                onClick = { onSelectLevel(index) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                content = {
                    Row(verticalAlignment = Alignment.Top) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer,
                        ) {
                            Text(
                                text = level.code,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = level.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = level.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${t.startFrom} ${start + 1} · ${t.lessonsCount(course.totalLessons - start)}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        if (selected) {
                            Text("✓", fontWeight = FontWeight.Black, fontSize = 18.sp)
                        }
                    }
                },
            )
        }

        Spacer(Modifier.height(14.dp))
        Text(
            text = t.onboardingGoalTitle,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = t.onboardingGoalHint,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))
        val goals = listOf(10, 20, 30, 50)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            goals.chunked(2).forEach { rowGoals ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    rowGoals.forEach { goal ->
                        SelectableCard(
                            selected = state.onboardingGoal == goal,
                            onClick = { onSelectGoal(goal) },
                            modifier = Modifier.weight(1f),
                            content = {
                                Column {
                                    Text(
                                        text = "$goal XP",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Black,
                                    )
                                    Text(
                                        text = t.goalName(goal),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = t.goalMinutes(goal),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            },
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        PrimaryButton(
            text = t.startLearning,
            emoji = "🚀",
            onClick = onStart,
        )
        Spacer(Modifier.height(14.dp))
    }
}
