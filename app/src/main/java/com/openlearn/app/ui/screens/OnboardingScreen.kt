package com.openlearn.app.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.openlearn.app.i18n.Strings
import com.openlearn.app.model.Course
import com.openlearn.app.state.AppViewModel
import com.openlearn.app.state.CourseCatalog
import com.openlearn.app.state.CourseInfo
import com.openlearn.app.state.UiState
import com.openlearn.app.ui.components.BrandMark
import com.openlearn.app.ui.components.ChunkyButton
import com.openlearn.app.ui.components.CodeBadge
import com.openlearn.app.ui.components.GradientBackdrop
import com.openlearn.app.ui.components.IconBubble
import com.openlearn.app.ui.components.SelectableCard
import com.openlearn.app.ui.icons.AppIcons
import com.openlearn.app.ui.theme.LocalBrand

@Composable
private fun languageBadgeColors(code: String): Pair<Color, Color> {
    val b = LocalBrand.current
    return when (code) {
        "en" -> b.skySoft to b.onSkySoft
        "pl" -> b.roseSoft to b.onRoseSoft
        else -> b.violetSoft to b.onVioletSoft
    }
}

@Composable
private fun SelectedCheck() {
    val brand = LocalBrand.current
    IconBubble(
        icon = AppIcons.Check,
        containerColor = brand.green,
        contentColor = Color.White,
        size = 28.dp,
        iconSize = 18.dp,
    )
}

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

    val hero = MaterialTheme.colorScheme.primaryContainer
    val loading = state.course?.id != state.onboardingCourseId

    GradientBackdrop(topColor = hero.copy(alpha = 0.9f)) {
        AnimatedContent(
            targetState = state.onboardingStep,
            transitionSpec = {
                (fadeIn(tween(260)) + slideInHorizontally(tween(320)) { it / 5 }) togetherWith
                    (fadeOut(tween(160)) + slideOutHorizontally(tween(220)) { -it / 6 })
            },
            label = "onboardingStep",
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
        ) { step ->
            when (step) {
                0 -> LanguageStep(
                    selected = state.onboardingLanguage,
                    loading = loading,
                    t = t,
                    viewModel = viewModel,
                    onSelect = viewModel::setOnboardingLanguage,
                    onNext = { viewModel.setOnboardingStep(1) },
                )
                1 -> CourseStep(
                    state = state,
                    loading = loading,
                    t = t,
                    onSelect = viewModel::setOnboardingCourse,
                    onBack = { viewModel.setOnboardingStep(0) },
                    onNext = { viewModel.setOnboardingStep(2) },
                )
                else -> LevelAndGoalStep(
                    state = state,
                    course = course,
                    t = t,
                    onBack = { viewModel.setOnboardingStep(1) },
                    onSelectLevel = viewModel::setOnboardingLevel,
                    onSelectGoal = viewModel::setOnboardingGoal,
                    onStart = viewModel::finishOnboarding,
                )
            }
        }
    }
}

@Composable
private fun StepHeader(
    step: Int,
    t: Strings,
    onBack: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        if (onBack != null) {
            TextButton(onClick = onBack) {
                Icon(
                    imageVector = AppIcons.ArrowLeft,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = t.back,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        } else {
            Spacer(Modifier.width(8.dp))
        }
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
        ) {
            Text(
                text = t.stepOfThree(step),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            )
        }
    }
}

@Composable
private fun LanguageStep(
    selected: String,
    loading: Boolean,
    t: Strings,
    viewModel: AppViewModel,
    onSelect: (String) -> Unit,
    onNext: () -> Unit,
) {
    val brand = LocalBrand.current
    val context = LocalContext.current
    // Import on the very first setup page: restores the backup and goes
    // straight into the app (onboarding is skipped, nothing gets overwritten).
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            val ok = try {
                val text = context.contentResolver.openInputStream(uri)?.use { input ->
                    input.readBytes().toString(Charsets.UTF_8)
                } ?: ""
                viewModel.importProgressBackup(text)
            } catch (_: Exception) {
                false
            }
            Toast.makeText(context, if (ok) t.backupDone else t.backupError, Toast.LENGTH_SHORT).show()
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(6.dp))
        BrandMark(size = 88.dp)
        Spacer(Modifier.height(12.dp))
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
        Spacer(Modifier.height(22.dp))
        StepHeader(step = 1, t = t)
        Spacer(Modifier.height(8.dp))
        Text(
            text = t.uiLanguageStepTitle,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = t.uiLanguageStepHint,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(18.dp))

        LanguageCard(
            code = "RU",
            badgeCode = "ru",
            title = t.languageRussian,
            sample = t.nativeSampleRu,
            selected = selected == "ru",
            onClick = { onSelect("ru") },
        )
        Spacer(Modifier.height(12.dp))
        LanguageCard(
            code = "PL",
            badgeCode = "pl",
            title = t.languagePolish,
            sample = t.nativeSamplePl,
            selected = selected == "pl",
            onClick = { onSelect("pl") },
        )

        Spacer(Modifier.height(24.dp))
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(26.dp),
                strokeWidth = 3.dp,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(10.dp))
        }
        ChunkyButton(
            text = t.continueBtn,
            trailingIcon = AppIcons.ArrowRight,
            onClick = onNext,
            enabled = !loading,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
        ChunkyButton(
            text = t.backupImport,
            icon = AppIcons.Refresh,
            onClick = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            shadowColor = brand.lip,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = t.backupDesc,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = t.versionLabel,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun LanguageCard(
    code: String,
    badgeCode: String,
    title: String,
    sample: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val (container, content) = languageBadgeColors(badgeCode)
    SelectableCard(
        selected = selected,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        content = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CodeBadge(
                    text = code,
                    containerColor = container,
                    contentColor = content,
                    size = 54.dp,
                    corner = 18.dp,
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = LocalContentColor.current,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "«$sample»",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = LocalContentColor.current.copy(alpha = 0.75f),
                    )
                }
                if (selected) {
                    Spacer(Modifier.width(8.dp))
                    SelectedCheck()
                }
            }
        },
    )
}

@Composable
private fun CourseStep(
    state: UiState,
    loading: Boolean,
    t: Strings,
    onSelect: (String) -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
) {
    val options = CourseCatalog.forLanguage(state.onboardingLanguage)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
    ) {
        StepHeader(step = 2, t = t, onBack = onBack)
        Spacer(Modifier.height(8.dp))
        Text(
            text = t.chooseCourseTitle,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = t.chooseCourseHint,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(18.dp))

        options.forEach { info ->
            key(info.id) {
                CourseCard(
                    info = info,
                    selected = state.onboardingCourseId == info.id,
                    t = t,
                    onClick = { onSelect(info.id) },
                )
            }
            Spacer(Modifier.height(12.dp))
        }

        Spacer(Modifier.height(10.dp))
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(26.dp),
                strokeWidth = 3.dp,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(10.dp))
        }
        ChunkyButton(
            text = t.continueBtn,
            trailingIcon = AppIcons.ArrowRight,
            onClick = onNext,
            enabled = !loading,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(14.dp))
    }
}

@Composable
private fun CourseCard(
    info: CourseInfo,
    selected: Boolean,
    t: Strings,
    onClick: () -> Unit,
) {
    val (container, content) = languageBadgeColors(info.target)
    SelectableCard(
        selected = selected,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        content = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CodeBadge(
                    text = CourseCatalog.code(info.target),
                    containerColor = container,
                    contentColor = content,
                    size = 58.dp,
                    corner = 19.dp,
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = t.courseName(info.id),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = LocalContentColor.current,
                    )
                    Text(
                        text = t.courseNativeLabel(info.id),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = LocalContentColor.current.copy(alpha = 0.72f),
                    )
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ) {
                        Text(
                            text = "«${t.sampleFor(info.target)}»",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
                if (selected) {
                    Spacer(Modifier.width(8.dp))
                    SelectedCheck()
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
    val brand = LocalBrand.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
    ) {
        StepHeader(step = 3, t = t, onBack = onBack)
        Spacer(Modifier.height(8.dp))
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
                contentPadding = androidx.compose.foundation.layout.PaddingValues(14.dp),
                content = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CodeBadge(
                            text = level.code,
                            containerColor = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer
                            },
                            contentColor = if (selected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            },
                            size = 46.dp,
                            corner = 15.dp,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = level.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = LocalContentColor.current,
                            )
                            Text(
                                text = level.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = LocalContentColor.current.copy(alpha = 0.72f),
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = "${t.startFrom} ${start + 1} · ${t.lessonsCount(course.totalLessons - start)}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    LocalContentColor.current.copy(alpha = 0.8f)
                                },
                            )
                        }
                        if (selected) {
                            Spacer(Modifier.width(6.dp))
                            SelectedCheck()
                        }
                    }
                },
            )
        }

        Spacer(Modifier.height(12.dp))
        Text(
            text = t.onboardingGoalTitle,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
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
                        val selected = state.onboardingGoal == goal
                        SelectableCard(
                            selected = selected,
                            onClick = { onSelectGoal(goal) },
                            modifier = Modifier.weight(1f),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(14.dp),
                            content = {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = AppIcons.Target,
                                            contentDescription = null,
                                            tint = if (selected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "$goal XP",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Black,
                                            color = LocalContentColor.current,
                                        )
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = t.goalName(goal),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = LocalContentColor.current,
                                    )
                                    Text(
                                        text = t.goalMinutes(goal),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LocalContentColor.current.copy(alpha = 0.68f),
                                    )
                                }
                            },
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = brand.yellowSoft,
            contentColor = brand.onYellowSoft,
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconBubble(
                    icon = AppIcons.Bell,
                    containerColor = brand.yellow.copy(alpha = 0.28f),
                    contentColor = brand.onYellowSoft,
                    size = 42.dp,
                    iconSize = 22.dp,
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = t.onboardingReminderNote,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = brand.onYellowSoft,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(Modifier.height(22.dp))
        ChunkyButton(
            text = t.startLearning,
            icon = AppIcons.Play,
            onClick = onStart,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(16.dp))
    }
}
