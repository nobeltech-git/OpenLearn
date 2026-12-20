package com.openlearn.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.openlearn.app.i18n.Strings
import com.openlearn.app.model.Course
import com.openlearn.app.state.AppViewModel
import com.openlearn.app.state.UiState
import com.openlearn.app.ui.components.ChunkyButton
import com.openlearn.app.ui.components.IconBubble
import com.openlearn.app.ui.components.PlayCard
import com.openlearn.app.ui.components.SectionTitle
import com.openlearn.app.ui.icons.AppIcons
import com.openlearn.app.ui.theme.LocalBrand
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PracticeScreen(
    state: UiState,
    course: Course,
    t: Strings,
    viewModel: AppViewModel,
) {
    val brand = LocalBrand.current
    val progress = state.progress
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val completedUnitIds = remember(course, progress.completed) {
        course.flatLessons
            .filter { it.lesson.id in progress.completed }
            .map { it.unit.id }
            .toSet()
    }
    val learnedItems = remember(course, completedUnitIds) {
        course.units
            .filter { it.id in completedUnitIds }
            .flatMap { it.items }
            .distinctBy { it.id }
    }
    val mistakeItems = remember(course, progress.mistakes) {
        progress.mistakes.entries
            .filter { it.value > 0 && course.itemsById.containsKey(it.key) }
            .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
            .mapNotNull { entry -> course.itemsById[entry.key]?.let { item -> item to entry.value } }
    }
    val accuracy: Int? = if (progress.totalAnswers > 0) {
        ((progress.correctAnswers.toFloat() / progress.totalAnswers) * 100f).toInt().coerceIn(0, 100)
    } else {
        null
    }
    val canPractice = progress.completed.isNotEmpty()

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "practice_header") {
                Column {
                    Text(
                        text = t.practiceTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = t.practiceSubtitle,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item(key = "practice_hero") {
                PlayCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem(),
                    shape = RoundedCornerShape(30.dp),
                    containerColor = brand.violetSoft,
                    contentColor = brand.onVioletSoft,
                    borderColor = Color.Transparent,
                    lipColor = brand.violet.copy(alpha = 0.35f),
                    contentPadding = PaddingValues(20.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBubble(
                            icon = AppIcons.Practice,
                            containerColor = brand.violet,
                            contentColor = Color.White,
                            size = 56.dp,
                            iconSize = 28.dp,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = t.smartReviewTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black,
                                color = brand.onVioletSoft,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = t.lessonsCount(progress.completed.size) + " · " + t.streakDays(progress.streak),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = brand.onVioletSoft.copy(alpha = 0.78f),
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = t.smartReviewDesc,
                        style = MaterialTheme.typography.bodyMedium,
                        color = brand.onVioletSoft.copy(alpha = 0.9f),
                    )
                    Spacer(Modifier.height(16.dp))
                    ChunkyButton(
                        text = t.startReview,
                        icon = AppIcons.Play,
                        enabled = canPractice,
                        onClick = {
                            val started = viewModel.startSmartReview()
                            if (!started) {
                                scope.launch { snackbarHostState.showSnackbar(t.reviewNeedsLesson) }
                            }
                        },
                        containerColor = brand.violet,
                        contentColor = Color.White,
                        shadowColor = brand.violetDark,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (!canPractice) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = t.reviewNeedsLesson,
                            style = MaterialTheme.typography.bodySmall,
                            color = brand.onVioletSoft.copy(alpha = 0.85f),
                        )
                    }
                }
            }

            item(key = "practice_stats") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PracticeStat(
                        icon = AppIcons.Target,
                        value = accuracy?.let { "$it%" } ?: "—",
                        label = t.accuracy,
                        iconColor = brand.sky,
                        bubbleColor = brand.skySoft,
                        modifier = Modifier.weight(1f),
                    )
                    PracticeStat(
                        icon = AppIcons.Bolt,
                        value = mistakeItems.size.toString(),
                        label = t.weakWordsShort,
                        iconColor = brand.orange,
                        bubbleColor = brand.orangeSoft,
                        modifier = Modifier.weight(1f),
                    )
                    PracticeStat(
                        icon = AppIcons.Book,
                        value = learnedItems.size.toString(),
                        label = t.learnedShort,
                        iconColor = brand.green,
                        bubbleColor = brand.greenSoft,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            item(key = "practice_mistakes") {
                Column {
                    SectionTitle(
                        text = t.mistakesTitle,
                        trailing = {
                            if (mistakeItems.isNotEmpty()) {
                                CountChip("${mistakeItems.size}")
                            }
                        },
                    )
                    Spacer(Modifier.height(10.dp))
                    if (mistakeItems.isEmpty()) {
                        PlayCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            contentPadding = PaddingValues(16.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconBubble(
                                    icon = AppIcons.CheckCircle,
                                    containerColor = brand.greenSoft,
                                    contentColor = brand.green,
                                    size = 42.dp,
                                    iconSize = 22.dp,
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = t.noMistakes,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    } else {
                        PlayCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(26.dp),
                            contentPadding = PaddingValues(vertical = 4.dp),
                        ) {
                            mistakeItems.forEachIndexed { index, (item, count) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    LanguageTag(languageCode = course.targetLanguage)
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.target,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = item.native,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Surface(
                                        shape = CircleShape,
                                        color = brand.redSoft,
                                        contentColor = brand.onRedSoft,
                                    ) {
                                        Text(
                                            text = "×$count",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Black,
                                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                        )
                                    }
                                }
                                if (index != mistakeItems.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item(key = "practice_words") {
                Column {
                    SectionTitle(
                        text = t.learnedWordsTitle,
                        trailing = { CountChip(t.wordsN(learnedItems.size)) },
                    )
                    Spacer(Modifier.height(10.dp))
                    PlayCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(26.dp),
                        contentPadding = PaddingValues(14.dp),
                    ) {
                        if (learnedItems.isEmpty()) {
                            Text(
                                text = t.reviewNeedsLesson,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        } else {
                            val shown = learnedItems.take(30)
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                shown.forEach { item ->
                                    Surface(
                                        shape = RoundedCornerShape(13.dp),
                                        color = brand.skySoft,
                                        contentColor = brand.onSkySoft,
                                    ) {
                                        Text(
                                            text = item.target,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        )
                                    }
                                }
                                if (learnedItems.size > shown.size) {
                                    Surface(
                                        shape = RoundedCornerShape(13.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ) {
                                        Text(
                                            text = "+${learnedItems.size - shown.size} ${t.moreWords}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "practice_history") {
                PlayCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    contentPadding = PaddingValues(18.dp),
                ) {
                    Text(
                        text = t.practiceHistoryTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        HistoryStat(
                            icon = AppIcons.CheckCircle,
                            iconColor = brand.green,
                            bubbleColor = brand.greenSoft,
                            value = "${progress.correctAnswers} / ${progress.totalAnswers}",
                            label = t.successfulAnswers,
                            modifier = Modifier.weight(1f),
                        )
                        HistoryStat(
                            icon = AppIcons.Star,
                            iconColor = brand.yellowDark,
                            bubbleColor = brand.yellowSoft,
                            value = progress.perfectLessons.toString(),
                            label = t.perfectLessonsLabel,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            item(key = "practice_tip") {
                PlayCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    containerColor = brand.yellowSoft,
                    contentColor = brand.onYellowSoft,
                    borderColor = Color.Transparent,
                    lipColor = brand.yellow.copy(alpha = 0.45f),
                    contentPadding = PaddingValues(16.dp),
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        IconBubble(
                            icon = AppIcons.Bulb,
                            containerColor = brand.yellow.copy(alpha = 0.3f),
                            contentColor = brand.onYellowSoft,
                            size = 44.dp,
                            iconSize = 24.dp,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = t.practiceTipTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                color = brand.onYellowSoft,
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = t.practiceTip,
                                style = MaterialTheme.typography.bodyMedium,
                                color = brand.onYellowSoft.copy(alpha = 0.9f),
                            )
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp),
        )
    }
}

@Composable
private fun PracticeStat(
    icon: ImageVector,
    value: String,
    label: String,
    iconColor: Color,
    bubbleColor: Color,
    modifier: Modifier = Modifier,
) {
    PlayCard(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 12.dp),
        lip = 4.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            IconBubble(
                icon = icon,
                containerColor = bubbleColor,
                contentColor = iconColor,
                size = 36.dp,
                iconSize = 19.dp,
            )
            Spacer(Modifier.height(7.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
                maxLines = 2,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun HistoryStat(
    icon: ImageVector,
    iconColor: Color,
    bubbleColor: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        IconBubble(
            icon = icon,
            containerColor = bubbleColor,
            contentColor = iconColor,
            size = 40.dp,
            iconSize = 21.dp,
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
            )
        }
    }
}

@Composable
private fun CountChip(text: String) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}
