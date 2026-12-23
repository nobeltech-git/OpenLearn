package com.openlearn.app.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.openlearn.app.i18n.Strings
import com.openlearn.app.state.LessonRun
import com.openlearn.app.ui.components.BrandMark
import com.openlearn.app.ui.components.ChunkyButton
import com.openlearn.app.ui.components.Confetti
import com.openlearn.app.ui.components.GradientBackdrop
import com.openlearn.app.ui.components.IconBubble
import com.openlearn.app.ui.components.PlayCard
import com.openlearn.app.ui.components.TinyBadge
import com.openlearn.app.ui.components.lessonKindIcon
import com.openlearn.app.ui.icons.AppIcons
import com.openlearn.app.ui.theme.LocalBrand

@Composable
fun LessonCompleteScreen(
    run: LessonRun,
    t: Strings,
    onDone: () -> Unit,
) {
    val brand = LocalBrand.current
    val total = run.lesson.exercises.size.coerceAtLeast(1)
    val accuracy = ((run.correctFirstTry.toFloat() / total) * 100f).toInt().coerceIn(0, 100)
    val isTest = !run.lesson.isPractice && run.lesson.kind == "test"
    val title = when {
        run.lesson.isPractice -> t.practiceComplete
        isTest -> t.testComplete
        else -> t.lessonComplete
    }
    val heroIcon: ImageVector = when {
        isTest -> AppIcons.Trophy
        run.lesson.isPractice -> AppIcons.Practice
        run.perfectBonus -> AppIcons.Star
        else -> AppIcons.CheckCircle
    }
    val heroBubble = when {
        isTest -> brand.yellow
        run.lesson.isPractice -> brand.violet
        else -> brand.green
    }
    val heroLip = when {
        isTest -> brand.yellowDark
        run.lesson.isPractice -> brand.violetDark
        else -> brand.greenDark
    }

    val pop = remember { Animatable(0.4f) }
    LaunchedEffect(Unit) {
        pop.animateTo(1f, animationSpec = spring(dampingRatio = 0.42f, stiffness = 280f))
        com.openlearn.app.audio.SoundFx.playComplete()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GradientBackdrop(topColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.95f)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(8.dp))

                // Hero badge sitting on a darker lip.
                Box(
                    modifier = Modifier
                        .size(width = 132.dp, height = 138.dp)
                        .scale(pop.value),
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .size(width = 124.dp, height = 124.dp)
                            .background(heroLip, RoundedCornerShape(42.dp)),
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .size(124.dp)
                            .background(heroBubble, RoundedCornerShape(42.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = heroIcon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(66.dp),
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))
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
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                if (!run.lesson.isPractice) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = run.lesson.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center,
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TinyBadge(
                        text = t.lessonKindLabel(run.lesson.kind),
                        icon = lessonKindIcon(run.lesson.kind),
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    TinyBadge(
                        text = t.xpPlus(run.xpGained),
                        icon = AppIcons.Bolt,
                        containerColor = brand.yellowSoft,
                        contentColor = brand.onYellowSoft,
                    )
                }

                Spacer(Modifier.height(22.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ResultStatCard(
                        icon = AppIcons.Bolt,
                        value = "+${run.xpGained}",
                        label = t.xpEarned,
                        container = brand.yellowSoft,
                        content = brand.onYellowSoft,
                        accent = brand.yellow,
                        modifier = Modifier.weight(1f),
                    )
                    ResultStatCard(
                        icon = AppIcons.Target,
                        value = "$accuracy%",
                        label = t.accuracy,
                        container = brand.skySoft,
                        content = brand.onSkySoft,
                        accent = brand.sky,
                        modifier = Modifier.weight(1f),
                    )
                    ResultStatCard(
                        icon = AppIcons.Flame,
                        value = run.bestCombo.toString(),
                        label = t.comboBest,
                        container = brand.orangeSoft,
                        content = brand.onOrangeSoft,
                        accent = brand.orange,
                        modifier = Modifier.weight(1f),
                    )
                }

                Spacer(Modifier.height(14.dp))

                PlayCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconBubble(
                            icon = AppIcons.Close,
                            containerColor = if (run.mistakes == 0) brand.greenSoft else brand.redSoft,
                            contentColor = if (run.mistakes == 0) brand.green else brand.red,
                            size = 40.dp,
                            iconSize = 20.dp,
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "${t.mistakesLabel}: ${run.mistakes}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        TinyBadge(
                            text = t.gemsPlus(run.gemsGained),
                            icon = AppIcons.Gem,
                            containerColor = brand.skySoft,
                            contentColor = brand.onSkySoft,
                        )
                    }
                    if (run.perfectBonus) {
                        Spacer(Modifier.height(12.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = brand.greenSoft,
                            contentColor = brand.onGreenSoft,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = AppIcons.Star,
                                    contentDescription = null,
                                    tint = brand.green,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = t.perfectBonus,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
                ChunkyButton(
                    text = t.continueBtn,
                    trailingIcon = AppIcons.ArrowRight,
                    onClick = onDone,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(20.dp))
                BrandMark(size = 38.dp)
                Spacer(Modifier.height(10.dp))
            }
        }
        // Confetti is purely decorative and drawn above the content.
        Confetti(
            modifier = Modifier.fillMaxSize(),
            play = true,
        )
    }
}

@Composable
private fun ResultStatCard(
    icon: ImageVector,
    value: String,
    label: String,
    container: Color,
    content: Color,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = container,
        contentColor = content,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(Color.White.copy(alpha = 0.55f), RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(21.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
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
                color = content.copy(alpha = 0.82f),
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
    val brand = LocalBrand.current
    val now = System.currentTimeMillis()
    val minutes = remember(heartRefillAt, now) {
        val left = (heartRefillAt - now).coerceAtLeast(0L)
        ((left + 59_999L) / 60_000L).toInt().coerceAtLeast(1)
    }
    val thump = remember { Animatable(0.7f) }
    LaunchedEffect(Unit) {
        thump.animateTo(1f, animationSpec = spring(dampingRatio = 0.35f, stiffness = 240f))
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
            Spacer(Modifier.height(18.dp))
            Box(
                modifier = Modifier
                    .size(126.dp)
                    .scale(thump.value),
                contentAlignment = Alignment.Center,
            ) {
                IconBubble(
                    icon = AppIcons.Heart,
                    containerColor = brand.redSoft,
                    contentColor = brand.red,
                    size = 116.dp,
                    iconSize = 58.dp,
                )
            }
            Spacer(Modifier.height(18.dp))
            Text(
                text = t.heartsOutTitle,
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = t.heartsOutText,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(22.dp))
            PlayCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconBubble(
                        icon = AppIcons.Gem,
                        containerColor = brand.skySoft,
                        contentColor = brand.sky,
                        size = 42.dp,
                        iconSize = 22.dp,
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = t.gemsShort,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = gems.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Spacer(Modifier.height(12.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = brand.skySoft,
                    contentColor = brand.onSkySoft,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = AppIcons.Clock,
                            contentDescription = null,
                            tint = brand.sky,
                            modifier = Modifier.size(19.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = t.nextHeartIn(minutes),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            ChunkyButton(
                text = t.refillHearts,
                icon = AppIcons.Heart,
                onClick = onRefill,
                enabled = gems >= 50,
                containerColor = brand.red,
                contentColor = Color.White,
                shadowColor = brand.redDark,
                modifier = Modifier.fillMaxWidth(),
            )
            if (gems < 50) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = t.notEnoughGems,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(12.dp))
            ChunkyButton(
                text = t.goHome,
                icon = AppIcons.Home,
                onClick = onExit,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                shadowColor = brand.lip,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(20.dp))
        }
    }
}
