package com.openlearn.app.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openlearn.app.i18n.Strings
import com.openlearn.app.state.LessonPhase
import com.openlearn.app.state.LessonRun
import com.openlearn.app.ui.components.BrandMark
import com.openlearn.app.ui.components.PrimaryButton
import com.openlearn.app.ui.components.SecondaryButton
import java.time.LocalTime

@Composable
fun LessonCompleteScreen(
    run: LessonRun,
    t: Strings,
    onDone: () -> Unit,
) {
    val background = MaterialTheme.colorScheme.background
    val hero = MaterialTheme.colorScheme.primaryContainer
    val total = run.lesson.exercises.size.coerceAtLeast(1)
    val accuracy = ((run.correctFirstTry.toFloat() / total) * 100f).toInt().coerceIn(0, 100)
    val isTest = !run.lesson.isPractice && run.lesson.kind == "test"
    val title = when {
        run.lesson.isPractice -> t.practiceComplete
        isTest -> t.testComplete
        else -> t.lessonComplete
    }
    val emoji = when {
        isTest -> "🏆"
        run.lesson.isPractice -> "✨"
        run.perfectBonus -> "🌟"
        else -> "🎉"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(hero.copy(alpha = 0.95f), background, background))),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(10.dp))
            Surface(
                modifier = Modifier.size(124.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(emoji, fontSize = 62.sp)
                }
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (run.lesson.isPractice) {
                    t.smartReviewTitle
                } else {
                    "${t.unitN(run.lesson.unitNumber ?: 0)} · ${run.lesson.unitTitle.orEmpty()}".trim(' ', '·')
                },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            if (!run.lesson.isPractice) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = run.lesson.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ResultStatCard(
                    emoji = "⚡",
                    value = "+${run.xpGained}",
                    label = t.xpEarned,
                    modifier = Modifier.weight(1f),
                    container = MaterialTheme.colorScheme.primaryContainer,
                    content = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                ResultStatCard(
                    emoji = "🎯",
                    value = "$accuracy%",
                    label = t.accuracy,
                    modifier = Modifier.weight(1f),
                    container = MaterialTheme.colorScheme.secondaryContainer,
                    content = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                ResultStatCard(
                    emoji = "🔥",
                    value = run.bestCombo.toString(),
                    label = t.comboBest,
                    modifier = Modifier.weight(1f),
                    container = MaterialTheme.colorScheme.tertiaryContainer,
                    content = MaterialTheme.colorScheme.onTertiaryContainer,
                )
            }

            Spacer(Modifier.height(14.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${t.mistakesLabel}: ${run.mistakes}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        ) {
                            Text(
                                text = t.gemsPlus(run.gemsGained),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                    if (run.perfectBonus) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ) {
                            Text(
                                text = "✨ ${t.perfectBonus}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(26.dp))
            PrimaryButton(
                text = t.continueBtn,
                emoji = "→",
                onClick = onDone,
            )
            Spacer(Modifier.height(18.dp))
            BrandMark(size = 38.dp)
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun ResultStatCard(
    emoji: String,
    value: String,
    label: String,
    container: Color,
    content: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(26.dp),
        color = container,
        contentColor = content,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(emoji, fontSize = 20.sp)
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
                maxLines = 2,
            )
        }
    }
}

@Composable
fun OutOfHeartsScreen(
    run: LessonRun,
    gems: Int,
    heartRefillAt: Long,
    t: Strings,
    onClose: () -> Unit,
    onRefill: () -> Unit,
    onExit: () -> Unit,
) {
    val now = System.currentTimeMillis()
    val minutes = remember(heartRefillAt, now) {
        val left = (heartRefillAt - now).coerceAtLeast(0L)
        ((left + 59_999L) / 60_000L).toInt().coerceAtLeast(1)
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding(),
    ) {
        LessonTopBar(
            progress = (run.index.toFloat() / run.lesson.exercises.size.coerceAtLeast(1)).coerceIn(0f, 1f),
            hearts = 0,
            onClose = onClose,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(22.dp))
            Surface(
                modifier = Modifier.size(116.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("💔", fontSize = 56.sp)
                }
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = t.heartsOutTitle,
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = t.heartsOutText,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(22.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "💎 ${t.gemsShort}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = gems.toString(),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("⏳", fontSize = 18.sp)
                            Spacer(Modifier.size(8.dp))
                            Text(
                                text = t.nextHeartIn(minutes),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            PrimaryButton(
                text = t.refillHearts,
                emoji = "❤️",
                onClick = onRefill,
                enabled = gems >= 50,
            )
            if (gems < 50) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = t.notEnoughGems,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(12.dp))
            SecondaryButton(
                text = t.goHome,
                emoji = "🏠",
                onClick = onExit,
            )
            Spacer(Modifier.height(20.dp))
        }
    }
}
