package com.openlearn.app.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openlearn.app.i18n.Strings
import com.openlearn.app.model.Course
import com.openlearn.app.model.FlatLesson
import com.openlearn.app.model.CourseUnit
import com.openlearn.app.state.AppViewModel
import com.openlearn.app.state.UiState
import com.openlearn.app.ui.components.BrandMark
import com.openlearn.app.ui.components.PrimaryButton
import com.openlearn.app.ui.components.WavyProgress
import com.openlearn.app.ui.theme.unitPalette
import kotlinx.coroutines.launch
import java.time.LocalTime

private val NODE_OFFSETS = listOf(0, 46, 72, 38, -26, -62, -72, -30, 32, 66, 0)

@Composable
fun HomeScreen(
    state: UiState,
    course: Course,
    t: Strings,
    viewModel: AppViewModel,
) {
    val progress = state.progress
    val dark = isSystemInDarkTheme()
    val listState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val lastPosition = (course.totalLessons - 1).coerceAtLeast(0)
    val currentPosition = progress.maxUnlocked.coerceIn(0, lastPosition)
    val currentFlat = course.lessonAt(currentPosition)
    val allDone = currentFlat != null && currentFlat.lesson.id in progress.completed

    // Scroll to the unit header + current lesson when the screen opens.
    LaunchedEffect(Unit) {
        if (currentFlat != null) {
            val unitIndex = course.units.indexOfFirst { it.id == currentFlat.unit.id }
            val lessonIndex = currentFlat.unit.lessons.indexOfFirst { it.id == currentFlat.lesson.id }
            val lazyIndex = 2 + unitIndex * 12 + lessonIndex
            listState.scrollToItem((lazyIndex - 1).coerceAtLeast(0))
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            item(key = "home_header") {
                HomeHeader(
                    state = state,
                    course = course,
                    t = t,
                    currentFlat = if (allDone) null else currentFlat,
                    onContinue = {
                        if (currentFlat != null) viewModel.startLesson(currentFlat)
                    },
                )
            }

            course.units.forEachIndexed { unitIndex, unit ->
                item(key = "unit_${unit.id}") {
                    UnitHeader(
                        unit = unit,
                        unitIndex = unitIndex,
                        lessonCount = unit.lessons.size,
                        completedCount = unit.lessons.count { it.id in progress.completed },
                        t = t,
                        dark = dark,
                        modifier = Modifier.padding(top = if (unitIndex == 0) 18.dp else 26.dp, bottom = 10.dp),
                    )
                }
                items(count = unit.lessons.size, key = { idx -> unit.lessons[idx].id }) { idx ->
                    val lesson = unit.lessons[idx]
                    val position = course.lessonPosition[lesson.id] ?: 0
                    val flat = FlatLesson(unit, lesson, position)
                    val completed = lesson.id in progress.completed
                    val unlocked = position <= progress.maxUnlocked || completed
                    val current = unlocked && !completed && position == progress.maxUnlocked && !allDone
                    LessonNodeRow(
                        flat = flat,
                        course = course,
                        completed = completed,
                        unlocked = unlocked,
                        current = current,
                        t = t,
                        dark = dark,
                        offsetDp = NODE_OFFSETS[idx % NODE_OFFSETS.size],
                        onClick = {
                            if (unlocked) {
                                viewModel.startLesson(flat)
                            } else {
                                scope.launch { snackbarHostState.showSnackbar(t.lockedLesson) }
                            }
                        },
                    )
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
private fun HomeHeader(
    state: UiState,
    course: Course,
    t: Strings,
    currentFlat: FlatLesson?,
    onContinue: () -> Unit,
) {
    val progress = state.progress
    val goal = progress.dailyGoal.coerceAtLeast(1)
    val dailyFraction = (progress.dailyXp.toFloat() / goal).coerceIn(0f, 1f)
    val done = progress.dailyXp >= goal
    val hour = remember { LocalTime.now().hour }
    val dark = isSystemInDarkTheme()

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = t.greeting(hour),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = t.homeSubtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            BrandMark(size = 50.dp)
        }

        Spacer(Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HomeStat(
                emoji = "🔥",
                value = progress.streak.toString(),
                label = t.streakShort,
                container = unitPalette(3, dark).container,
                content = unitPalette(3, dark).onContainer,
                modifier = Modifier.weight(1f),
            )
            HomeStat(
                emoji = "💎",
                value = progress.gems.toString(),
                label = t.gemsShort,
                container = unitPalette(1, dark).container,
                content = unitPalette(1, dark).onContainer,
                modifier = Modifier.weight(1f),
            )
            HomeStat(
                emoji = "❤️",
                value = progress.hearts.toString(),
                label = t.heartsShort,
                container = unitPalette(4, dark).container,
                content = unitPalette(4, dark).onContainer,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(Modifier.height(14.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(32.dp),
            color = if (done) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = if (done) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.65f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(if (done) "🎉" else "🎯", fontSize = 23.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = t.dailyGoal,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = if (done) t.dailyGoalDone else t.xpToGo((goal - progress.dailyXp).coerceAtLeast(0)),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = "${progress.dailyXp} / $goal XP",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                    )
                }
                Spacer(Modifier.height(14.dp))
                WavyProgress(
                    progress = dailyFraction,
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                )
            }
        }

        if (currentFlat != null) {
            Spacer(Modifier.height(14.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(32.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val palette = unitPalette(currentFlat.unit.colorIndex, dark)
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .background(palette.container, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(t.lessonKindEmoji(currentFlat.lesson.kind), fontSize = 25.sp)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${t.unitN(currentFlat.unit.number)} · ${currentFlat.unit.title}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "${t.lessonWord} ${currentFlat.lesson.number}: ${currentFlat.lesson.title}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    PrimaryButton(
                        text = t.continueLesson,
                        emoji = "▶",
                        onClick = onContinue,
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = t.courseProgress,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = "${t.levelLabel}: ${course.levels.getOrNull(progress.levelIndex)?.code.orEmpty()} · ${course.levels.getOrNull(progress.levelIndex)?.title.orEmpty()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ) {
                Text(
                    text = "${progress.completed.size} / ${course.totalLessons}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun HomeStat(
    emoji: String,
    value: String,
    label: String,
    container: Color,
    content: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = container,
        contentColor = content,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(emoji, fontSize = 19.sp)
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                maxLines = 1,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun UnitHeader(
    unit: CourseUnit,
    unitIndex: Int,
    lessonCount: Int,
    completedCount: Int,
    t: Strings,
    dark: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = unitPalette(unit.colorIndex, dark)
    val levelCode = unit.levelId.uppercase()
    val fraction = if (lessonCount == 0) 0f else completedCount.toFloat() / lessonCount
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        color = palette.container,
        contentColor = palette.onContainer,
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .background(palette.accent.copy(alpha = 0.16f), RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(unit.emoji, fontSize = 27.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$levelCode · ${t.unitN(unit.number)}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.accent,
                    )
                    Text(
                        text = unit.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                    )
                }
                if (completedCount == lessonCount && lessonCount > 0) {
                    Text("🏅", fontSize = 26.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
            WavyProgress(
                progress = fraction,
                color = palette.accent,
                trackColor = palette.onContainer.copy(alpha = 0.12f),
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = if (completedCount == lessonCount && lessonCount > 0) {
                        "✓ ${t.unitCompleted}"
                    } else {
                        "$completedCount / $lessonCount ${t.lessonsUnitProgress}"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "${unitIndex + 1} / 50",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.onContainer.copy(alpha = 0.7f),
                )
            }
        }
    }
}

@Composable
private fun LessonNodeRow(
    flat: FlatLesson,
    course: Course,
    completed: Boolean,
    unlocked: Boolean,
    current: Boolean,
    t: Strings,
    dark: Boolean,
    offsetDp: Int,
    onClick: () -> Unit,
) {
    val palette = unitPalette(flat.unit.colorIndex, dark)
    val lesson = flat.lesson
    val levelIndex = course.levels.indexOfFirst { it.id == flat.unit.levelId }
    val levelCode = course.levels.getOrNull(levelIndex)?.code.orEmpty()

    val pulse = rememberInfiniteTransition(label = "currentNodePulse")
    val pulseScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.045f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "currentNodeScale",
    )

    val nodeColor = when {
        completed -> MaterialTheme.colorScheme.primary
        current -> MaterialTheme.colorScheme.primaryContainer
        unlocked -> palette.container
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val nodeContent = when {
        completed -> MaterialTheme.colorScheme.onPrimary
        current -> MaterialTheme.colorScheme.onPrimaryContainer
        unlocked -> palette.onContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
    }
    val borderColor = when {
        current -> MaterialTheme.colorScheme.primary
        completed -> MaterialTheme.colorScheme.primary
        unlocked -> palette.accent.copy(alpha = 0.45f)
        else -> Color.Transparent
    }
    val titleColor = when {
        current -> MaterialTheme.colorScheme.primary
        completed -> MaterialTheme.colorScheme.onSurfaceVariant
        unlocked -> MaterialTheme.colorScheme.onSurface
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
    }

    val stateText = when {
        completed -> t.replayLesson
        current -> t.currentLabel
        unlocked -> lesson.title
        else -> t.lockedLesson
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .offset(x = offsetDp.dp)
                .widthIn(max = 156.dp)
                .semantics(mergeDescendants = true) {
                    contentDescription = "${t.lessonWord} ${lesson.number}: ${lesson.title}. $stateText"
                }
                .clickable(onClick = onClick)
                .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (current) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ) {
                    Text(
                        text = t.currentLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                    )
                }
                Spacer(Modifier.height(6.dp))
            }
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .scale(if (current) pulseScale else 1f),
                contentAlignment = Alignment.Center,
            ) {
                if (current) {
                    Surface(
                        modifier = Modifier.size(84.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    ) {}
                }
                Surface(
                    modifier = Modifier.size(68.dp),
                    shape = CircleShape,
                    color = nodeColor,
                    contentColor = nodeContent,
                    border = if (borderColor != Color.Transparent) BorderStroke(3.dp, borderColor) else null,
                    shadowElevation = if (completed || current) 3.dp else 0.dp,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = when {
                                !unlocked -> "🔒"
                                completed -> t.lessonKindEmoji(lesson.kind)
                                else -> t.lessonKindEmoji(lesson.kind)
                            },
                            fontSize = if (!unlocked) 21.sp else 26.sp,
                            modifier = Modifier.alpha(if (unlocked) 1f else 0.65f),
                        )
                        if (completed) {
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .offset(x = 3.dp, y = 3.dp)
                                    .size(24.dp),
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.primary,
                                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("✓", fontSize = 12.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (current) "${t.lessonWord} ${lesson.number} · ${lesson.title}" else "${if (levelCode.isNotEmpty()) "$levelCode · " else ""}${lesson.title}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (current) FontWeight.ExtraBold else FontWeight.SemiBold,
                color = titleColor,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 15.sp,
            )
        }
    }
}
