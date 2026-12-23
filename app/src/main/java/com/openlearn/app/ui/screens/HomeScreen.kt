package com.openlearn.app.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Surface
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openlearn.app.i18n.Strings
import com.openlearn.app.model.Course
import com.openlearn.app.model.CourseUnit
import com.openlearn.app.model.FlatLesson
import com.openlearn.app.state.AppViewModel
import com.openlearn.app.state.UiState
import com.openlearn.app.ui.components.AnimatedProgressBar
import com.openlearn.app.ui.components.ChunkyButton
import com.openlearn.app.ui.components.CodeBadge
import com.openlearn.app.ui.components.IconBubble
import com.openlearn.app.ui.components.PlayCard
import com.openlearn.app.ui.components.StatPill
import com.openlearn.app.ui.components.TinyBadge
import com.openlearn.app.ui.components.lessonKindIcon
import com.openlearn.app.ui.icons.AppIcons
import com.openlearn.app.ui.theme.LocalBrand
import com.openlearn.app.ui.theme.unitPalette
import kotlinx.coroutines.launch
import java.time.LocalTime

private val NODE_OFFSETS = listOf(0, 44, 68, 36, -28, -60, -68, -30, 30, 62, 0)

@Composable
fun HomeScreen(
    state: UiState,
    course: Course,
    t: Strings,
    viewModel: AppViewModel,
    onRequestReminders: () -> Unit = {},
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

    // On the first unit the greeting + daily goal + "Continue" card stay visible;
    // deeper in the course the list jumps straight to the current unit.
    LaunchedEffect(course.id) {
        if (currentFlat != null && !allDone) {
            val unitIndex = course.units.indexOfFirst { it.id == currentFlat.unit.id }
            if (unitIndex > 0) {
                val lessonIndex = currentFlat.unit.lessons.indexOfFirst { it.id == currentFlat.lesson.id }
                val lazyIndex = 2 + unitIndex * 12 + lessonIndex
                listState.scrollToItem((lazyIndex - 1).coerceAtLeast(0))
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            HomeTopArea(
                state = state,
                course = course,
                t = t,
                onHeartsClick = { viewModel.selectTab(com.openlearn.app.state.Tab.PRACTICE) },
                viewModel = viewModel,
                onRequestReminders = onRequestReminders,
            )
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                item(key = "home_hero") {
                    HomeHero(
                        state = state,
                        course = course,
                        t = t,
                        dark = dark,
                        currentFlat = if (allDone) null else currentFlat,
                        allDone = allDone,
                        modifier = Modifier.animateItem(),
                        onContinue = {
                            if (currentFlat != null) viewModel.startLesson(currentFlat)
                        },
                    )
                }

                course.units.forEachIndexed { unitIndex, unit ->
                    item(key = "unit_${unit.id}") {
                        UnitBanner(
                            unit = unit,
                            unitIndex = unitIndex,
                            lessonCount = unit.lessons.size,
                            completedCount = unit.lessons.count { it.id in progress.completed },
                            t = t,
                            dark = dark,
                            modifier = Modifier
                                .animateItem()
                                .padding(top = if (unitIndex == 0) 12.dp else 24.dp, bottom = 10.dp),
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
private fun HomeTopArea(
    state: UiState,
    course: Course,
    t: Strings,
    onHeartsClick: () -> Unit,
    viewModel: AppViewModel,
    onRequestReminders: () -> Unit,
) {
    val progress = state.progress
    val brand = LocalBrand.current
    val goal = progress.dailyGoal.coerceAtLeast(1)
    val dailyFraction = (progress.dailyXp.toFloat() / goal).coerceIn(0f, 1f)
    val done = progress.dailyXp >= goal
    val hour = remember { LocalTime.now().hour }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 2.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = t.greeting(hour),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = t.homeSubtitle(course.targetName),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                DebugLogo(
                    state = state,
                    t = t,
                    viewModel = viewModel,
                    onRequestReminders = onRequestReminders,
                    size = 40.dp,
                )
                Text(
                    text = t.appName,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StatPill(
                icon = AppIcons.Flame,
                value = progress.streak.toString(),
                iconColor = brand.orange,
                compact = true,
            )
            StatPill(
                icon = AppIcons.Gem,
                value = progress.gems.toString(),
                iconColor = brand.sky,
                compact = true,
            )
            StatPill(
                icon = AppIcons.Heart,
                value = if (progress.infinityHearts) "∞" else progress.hearts.toString(),
                iconColor = brand.rose,
                compact = true,
                modifier = Modifier.clickable(onClick = onHeartsClick),
            )
            Spacer(Modifier.width(2.dp))
            TranslatorButton(state = state, course = course, t = t, viewModel = viewModel)
        }

        Spacer(Modifier.height(6.dp))

        PlayCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            lip = 4.dp,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            containerColor = if (done) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
            contentColor = if (done) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
            borderColor = if (done) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f) else brand.cardBorder,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBubble(
                    icon = if (done) AppIcons.Trophy else AppIcons.Target,
                    containerColor = if (done) brand.green else MaterialTheme.colorScheme.primaryContainer,
                    contentColor = if (done) Color.White else MaterialTheme.colorScheme.onPrimaryContainer,
                    size = 40.dp,
                    iconSize = 22.dp,
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = if (done) t.dailyGoalDone else t.dailyGoal,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${progress.dailyXp} / $goal XP",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Black,
                )
            }
            Spacer(Modifier.height(6.dp))
            AnimatedProgressBar(
                progress = dailyFraction,
                color = if (done) brand.green else MaterialTheme.colorScheme.primary,
                trackColor = if (done) onDoneTrack else MaterialTheme.colorScheme.surfaceContainerHighest,
                height = 10.dp,
            )
        }
    }
}

private val onDoneTrack = Color(0x22000000)

@Composable
private fun HomeHero(
    state: UiState,
    course: Course,
    t: Strings,
    dark: Boolean,
    currentFlat: FlatLesson?,
    allDone: Boolean,
    modifier: Modifier = Modifier,
    onContinue: () -> Unit,
) {
    val progress = state.progress
    val brand = LocalBrand.current
    Column(modifier = modifier) {
        if (currentFlat != null) {
            val palette = unitPalette(currentFlat.unit.colorIndex, dark)
            PlayCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                contentPadding = PaddingValues(16.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBubble(
                        icon = lessonKindIcon(currentFlat.lesson.kind),
                        containerColor = palette.container,
                        contentColor = palette.onContainer,
                        size = 52.dp,
                        iconSize = 27.dp,
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${t.unitN(currentFlat.unit.number)} · ${currentFlat.unit.title}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${t.lessonWord} ${currentFlat.lesson.number}: ${currentFlat.lesson.title}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${t.lessonKindLabel(currentFlat.lesson.kind)} · +${currentFlat.lesson.xp} XP",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                ChunkyButton(
                    text = t.continueLesson,
                    icon = AppIcons.Play,
                    onClick = onContinue,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        } else if (allDone) {
            PlayCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                contentPadding = PaddingValues(18.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBubble(
                        icon = AppIcons.Trophy,
                        containerColor = brand.green,
                        contentColor = Color.White,
                        size = 52.dp,
                        iconSize = 28.dp,
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = t.courseDoneTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                        )
                        Text(
                            text = t.courseDoneText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = t.courseProgress,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${t.levelLabel}: ${course.levels.getOrNull(progress.levelIndex)?.code.orEmpty()} · ${course.levels.getOrNull(progress.levelIndex)?.title.orEmpty()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            // Wrap-content chip (NOT a PlayCard with fillMaxWidth inside, which
            // starved the weighted text column and squeezed it to one letter/line).
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ) {
                Text(
                    text = "${progress.completed.size} / ${course.totalLessons}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                )
            }
        }
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun UnitBanner(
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
    val finished = completedCount == lessonCount && lessonCount > 0

    PlayCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        containerColor = palette.container,
        contentColor = palette.onContainer,
        borderColor = palette.accent.copy(alpha = 0.35f),
        lipColor = palette.accent.copy(alpha = 0.45f),
        lip = 5.dp,
        contentPadding = PaddingValues(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CodeBadge(
                text = levelCode,
                containerColor = palette.accent,
                contentColor = Color.White,
                size = 48.dp,
                corner = 16.dp,
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = t.unitN(unit.number),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.accent,
                )
                Text(
                    text = unit.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (finished) {
                Spacer(Modifier.width(8.dp))
                IconBubble(
                    icon = AppIcons.Trophy,
                    containerColor = palette.accent,
                    contentColor = Color.White,
                    size = 40.dp,
                    iconSize = 22.dp,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        AnimatedProgressBar(
            progress = fraction,
            color = palette.accent,
            trackColor = palette.onContainer.copy(alpha = 0.12f),
            height = 12.dp,
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (finished) {
                    Icon(
                        imageVector = AppIcons.CheckCircle,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                }
                Text(
                    text = if (finished) t.unitCompleted else "$completedCount / $lessonCount ${t.lessonsUnitProgress}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = palette.onContainer.copy(alpha = 0.85f),
                )
            }
            Text(
                text = "${unitIndex + 1} / 50",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = palette.onContainer.copy(alpha = 0.65f),
            )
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
    val brand = LocalBrand.current
    val palette = unitPalette(flat.unit.colorIndex, dark)
    val lesson = flat.lesson
    val levelIndex = course.levels.indexOfFirst { it.id == flat.unit.levelId }
    val levelCode = course.levels.getOrNull(levelIndex)?.code.orEmpty()

    val pulse = rememberInfiniteTransition(label = "currentNodePulse")
    val pulseScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.16f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "currentNodeScale",
    )
    val pulseAlpha by pulse.animateFloat(
        initialValue = 0.42f,
        targetValue = 0.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "currentNodeAlpha",
    )

    val faceColor = when {
        completed || current -> MaterialTheme.colorScheme.primary
        unlocked -> MaterialTheme.colorScheme.surface
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val iconColor = when {
        completed || current -> MaterialTheme.colorScheme.onPrimary
        unlocked -> palette.accent
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
    }
    val lipColor = when {
        completed || current -> brand.greenDark
        unlocked -> brand.lip
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
    }
    val borderColor = when {
        completed || current -> Color.Transparent
        unlocked -> palette.accent.copy(alpha = 0.5f)
        else -> Color.Transparent
    }
    val icon: ImageVector = when {
        !unlocked -> AppIcons.Lock
        completed -> AppIcons.Check
        else -> lessonKindIcon(lesson.kind)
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
                .widthIn(max = 190.dp)
                .semantics(mergeDescendants = true) {
                    contentDescription = "${t.lessonWord} ${lesson.number}: ${lesson.title}. $stateText"
                }
                .clickable(onClick = onClick)
                .padding(vertical = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (current) {
                TinyBadge(
                    text = t.currentLabel,
                    icon = AppIcons.Play,
                )
                Spacer(Modifier.height(4.dp))
            }
            Box(
                modifier = Modifier.size(92.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (current) {
                    Box(
                        modifier = Modifier
                            .size(88.dp)
                            .scale(pulseScale)
                            .alpha(pulseAlpha)
                            .background(MaterialTheme.colorScheme.primary, CircleShape),
                    )
                }
                // 3D node: a coloured face sitting on a darker lip.
                Box(modifier = Modifier.size(72.dp)) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .padding(top = 6.dp)
                            .background(lipColor, CircleShape),
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .padding(bottom = 6.dp)
                            .background(faceColor, CircleShape)
                            .then(
                                if (borderColor != Color.Transparent) {
                                    Modifier.border(2.dp, borderColor, CircleShape)
                                } else {
                                    Modifier
                                },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = iconColor,
                            modifier = Modifier.size(if (completed) 30.dp else 28.dp),
                        )
                    }
                }
            }
            if (current) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${t.lessonWord} ${lesson.number} · ${lesson.title}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 15.sp,
                )
            } else if (levelCode.isNotEmpty() && lesson.kind == "test") {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "$levelCode · ${lesson.title}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (unlocked) palette.accent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
