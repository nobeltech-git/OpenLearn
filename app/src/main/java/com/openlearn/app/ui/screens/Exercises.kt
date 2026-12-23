package com.openlearn.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openlearn.app.data.BankToken
import com.openlearn.app.data.ExerciseEngine
import com.openlearn.app.i18n.Strings
import com.openlearn.app.model.Item
import com.openlearn.app.state.LessonPhase
import com.openlearn.app.state.LessonRun
import com.openlearn.app.ui.components.ChunkyButton
import com.openlearn.app.ui.components.CircleIconButton
import com.openlearn.app.ui.components.PlayCard
import com.openlearn.app.ui.components.TinyBadge
import com.openlearn.app.ui.icons.AppIcons
import com.openlearn.app.ui.theme.LocalBrand
import kotlinx.coroutines.delay
import kotlin.random.Random

enum class OptionVisual { IDLE, SELECTED, CORRECT, WRONG, DIMMED }

@Composable
private fun languageColors(lang: String): Pair<Color, Color> {
    val b = LocalBrand.current
    return when (lang) {
        "en" -> b.skySoft to b.onSkySoft
        "pl" -> b.roseSoft to b.onRoseSoft
        else -> b.violetSoft to b.onVioletSoft
    }
}

/** Small coloured tag with the language code of the prompt, e.g. "EN" or "RU". */
@Composable
fun LanguageTag(
    languageCode: String,
    modifier: Modifier = Modifier,
) {
    val container = MaterialTheme.colorScheme.inverseSurface
    val content = MaterialTheme.colorScheme.inverseOnSurface
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(9.dp))
            .background(container)
            .padding(horizontal = 9.dp, vertical = 4.dp),
    ) {
        Text(
            text = languageCode.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Black,
            color = content,
            letterSpacing = 1.sp,
        )
    }
}

/** Wobbles horizontally three times whenever [key] changes to a non-null value. */
@Composable
private fun Modifier.shakeOn(key: Any?): Modifier {
    val shift = remember { Animatable(0f) }
    LaunchedEffect(key) {
        if (key != null) {
            shift.snapTo(0f)
            repeat(3) {
                shift.animateTo(-9f, animationSpec = tween(45))
                shift.animateTo(9f, animationSpec = tween(45))
            }
            shift.animateTo(0f, animationSpec = tween(45))
        }
    }
    return graphicsLayer { translationX = shift.value }
}

@Composable
fun ExerciseScaffold(
    run: LessonRun,
    t: Strings,
    canCheck: Boolean,
    onCheck: () -> Unit,
    onContinue: () -> Unit,
    answerLine: String?,
    showCheckBar: Boolean = true,
    correctTitle: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val phase = run.phase
    val showFeedback = phase == LessonPhase.CORRECT || phase == LessonPhase.WRONG
    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 4.dp, bottom = 18.dp),
        ) {
            QuestionHeader(run, t)
            Spacer(Modifier.height(12.dp))
            content()
        }
        ExerciseBottomBar(
            showFeedback = showFeedback,
            showCheckBar = showCheckBar,
            canCheck = canCheck,
            onCheck = onCheck,
            run = run,
            t = t,
            answerLine = answerLine,
            correctTitle = correctTitle,
            onContinue = onContinue,
        )
    }
}

@Composable
private fun ExerciseBottomBar(
    showFeedback: Boolean,
    showCheckBar: Boolean,
    canCheck: Boolean,
    onCheck: () -> Unit,
    run: LessonRun,
    t: Strings,
    answerLine: String?,
    correctTitle: String?,
    onContinue: () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter,
    ) {
        AnimatedVisibility(
            visible = !showFeedback,
            enter = fadeIn(tween(180)) + slideInVertically(tween(220)) { it / 2 },
            exit = fadeOut(tween(120)) + slideOutVertically(tween(160)) { it / 2 },
        ) {
            if (showCheckBar) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                ) {
                    ChunkyButton(
                        text = t.check,
                        icon = AppIcons.Check,
                        onClick = onCheck,
                        enabled = canCheck,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
        AnimatedVisibility(
            visible = showFeedback,
            enter = slideInVertically(spring(dampingRatio = 0.82f, stiffness = 380f)) { it } + fadeIn(tween(160)),
            exit = fadeOut(tween(120)),
        ) {
            if (showFeedback) {
                FeedbackPanel(
                    run = run,
                    t = t,
                    answerLine = answerLine,
                    correctTitle = correctTitle,
                    onContinue = onContinue,
                )
            }
        }
    }
}

@Composable
private fun QuestionHeader(run: LessonRun, t: Strings) {
    val brand = LocalBrand.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ) {
            Text(
                text = "${t.questionOf} ${run.index + 1} ${t.ofWord} ${run.lesson.exercises.size}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }
        Spacer(Modifier.width(8.dp))
        AnimatedVisibility(
            visible = run.combo >= 3,
            enter = scaleIn(spring(dampingRatio = 0.4f, stiffness = 500f)) + fadeIn(tween(150)),
            exit = scaleOut(tween(120)) + fadeOut(tween(120)),
        ) {
            TinyBadge(
                text = "x${run.combo}",
                icon = AppIcons.Bolt,
                containerColor = brand.orange,
                contentColor = Color.White,
            )
        }
    }
}

@Composable
private fun FeedbackPanel(
    run: LessonRun,
    t: Strings,
    answerLine: String?,
    correctTitle: String?,
    onContinue: () -> Unit,
) {
    val brand = LocalBrand.current
    val haptics = LocalHapticFeedback.current
    val correct = run.phase == LessonPhase.CORRECT
    val panelColor = if (correct) brand.greenSoft else brand.redSoft
    val contentColor = if (correct) brand.onGreenSoft else brand.onRedSoft
    val accent = if (correct) brand.green else brand.red
    val accentLip = if (correct) brand.greenDark else brand.redDark

    val pop = remember { Animatable(0.4f) }
    LaunchedEffect(correct) {
        pop.animateTo(1f, animationSpec = spring(dampingRatio = 0.4f, stiffness = 420f))
    }
    LaunchedEffect(Unit) {
        haptics.performHapticFeedback(
            if (correct) HapticFeedbackType.Confirm else HapticFeedbackType.Reject,
        )
        if (correct) {
            com.openlearn.app.audio.SoundFx.playCorrect(run.combo)
        } else {
            com.openlearn.app.audio.SoundFx.playWrong()
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = panelColor,
        contentColor = contentColor,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 16.dp, bottom = 14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .scale(pop.value)
                        .background(accent, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (correct) AppIcons.Check else AppIcons.Close,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    text = if (correct) {
                        correctTitle ?: if (run.combo >= 5) t.perfect else t.correct
                    } else {
                        t.wrong
                    },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                )
            }
            if (!answerLine.isNullOrBlank()) {
                Spacer(Modifier.height(10.dp))
                Column(modifier = Modifier.padding(start = 4.dp)) {
                    if (!correct) {
                        Text(
                            text = t.correctAnswer,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = contentColor.copy(alpha = 0.8f),
                        )
                    }
                    Text(
                        text = answerLine,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            ChunkyButton(
                text = t.continueBtn,
                trailingIcon = AppIcons.ArrowRight,
                onClick = onContinue,
                containerColor = accent,
                contentColor = Color.White,
                shadowColor = accentLip,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** Big white prompt card with a coloured language tag and an optional speaker button. */
@Composable
fun PromptCard(
    text: String,
    languageCode: String,
    modifier: Modifier = Modifier,
    onSpeak: (() -> Unit)? = null,
) {
    val brand = LocalBrand.current
    val entrance = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        entrance.animateTo(1f, animationSpec = spring(dampingRatio = 0.72f, stiffness = 320f))
    }
    PlayCard(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = entrance.value
                translationY = (1f - entrance.value) * 36f
                scaleX = 0.96f + entrance.value * 0.04f
                scaleY = 0.96f + entrance.value * 0.04f
            },
        shape = RoundedCornerShape(26.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(64.dp)
                    .background(brand.green, RoundedCornerShape(3.dp)),
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                LanguageTag(languageCode)
                Spacer(Modifier.height(10.dp))
                Text(
                    text = text,
                    style = if (text.length > 26) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 32.sp,
                )
            }
            if (onSpeak != null) {
                Spacer(Modifier.width(12.dp))
                CircleIconButton(
                    icon = AppIcons.Speaker,
                    contentDescription = null,
                    onClick = onSpeak,
                    containerColor = brand.skySoft,
                    contentColor = brand.onSkySoft,
                    borderColor = Color.Transparent,
                    lipColor = brand.sky.copy(alpha = 0.4f),
                    size = 54.dp,
                )
            }
        }
    }
}

/**
 * Chunky answer option: white card on a soft lip. Becomes sky-blue when selected,
 * green when correct and red when wrong, with a springy press-down animation.
 */
@Composable
fun OptionCard(
    text: String,
    visual: OptionVisual,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    minHeight: Dp = 62.dp,
    shakeKey: Any? = null,
    entryIndex: Int = 0,
    badge: String? = null,
) {
    val brand = LocalBrand.current
    val shape = RoundedCornerShape(18.dp)
    val lip = 4.dp

    val container = when (visual) {
        OptionVisual.IDLE -> MaterialTheme.colorScheme.surface
        OptionVisual.SELECTED -> brand.skySoft
        OptionVisual.CORRECT -> brand.greenSoft
        OptionVisual.WRONG -> brand.redSoft
        OptionVisual.DIMMED -> MaterialTheme.colorScheme.surfaceContainerLow
    }
    val content = when (visual) {
        OptionVisual.IDLE -> MaterialTheme.colorScheme.onSurface
        OptionVisual.SELECTED -> brand.onSkySoft
        OptionVisual.CORRECT -> brand.onGreenSoft
        OptionVisual.WRONG -> brand.onRedSoft
        OptionVisual.DIMMED -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
    }
    val border = when (visual) {
        OptionVisual.IDLE, OptionVisual.DIMMED -> brand.cardBorder
        OptionVisual.SELECTED -> brand.sky
        OptionVisual.CORRECT -> brand.green
        OptionVisual.WRONG -> brand.red
    }
    val borderWidth = when (visual) {
        OptionVisual.SELECTED, OptionVisual.CORRECT, OptionVisual.WRONG -> 2.dp
        else -> 1.5.dp
    }
    val lipColor = when (visual) {
        OptionVisual.IDLE, OptionVisual.DIMMED -> brand.lip
        OptionVisual.SELECTED -> brand.sky.copy(alpha = 0.45f)
        OptionVisual.CORRECT -> brand.green.copy(alpha = 0.45f)
        OptionVisual.WRONG -> brand.red.copy(alpha = 0.45f)
    }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val sink by animateDpAsState(
        targetValue = if (pressed && enabled) lip else 0.dp,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 1100f),
        label = "optionSink",
    )
    val scale by animateFloatAsState(
        targetValue = if (visual == OptionVisual.SELECTED) 1.015f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 520f),
        label = "optionScale",
    )
    val shakeModifier = Modifier.shakeOn(shakeKey)
    // Staggered entrance: options cascade in one by one.
    val entrance = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay((entryIndex * 70).toLong())
        entrance.animateTo(1f, animationSpec = spring(dampingRatio = 0.68f, stiffness = 380f))
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minHeight + lip)
            .graphicsLayer {
                alpha = entrance.value
                translationY = (1f - entrance.value) * 30f
            }
            .scale(scale)
            .then(shakeModifier),
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = lip)
                .background(lipColor, shape),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minHeight)
                .padding(bottom = lip)
                .offset(y = sink)
                .clip(shape)
                .background(container)
                .border(borderWidth, border, shape)
                .clickable(
                    enabled = enabled,
                    interactionSource = interaction,
                    indication = null,
                    onClick = onClick,
                )
                .padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (badge != null) {
                val badgeBg = when (visual) {
                    OptionVisual.SELECTED, OptionVisual.CORRECT -> MaterialTheme.colorScheme.inverseSurface
                    OptionVisual.WRONG -> brand.red
                    else -> MaterialTheme.colorScheme.surfaceContainerHigh
                }
                val badgeFg = when (visual) {
                    OptionVisual.WRONG -> Color.White
                    OptionVisual.SELECTED, OptionVisual.CORRECT -> MaterialTheme.colorScheme.inverseOnSurface
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(badgeBg, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Black,
                        color = badgeFg,
                    )
                }
                Spacer(Modifier.width(12.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = content,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Start,
                lineHeight = 22.sp,
            )
            if (visual == OptionVisual.CORRECT) {
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = AppIcons.CheckCircle,
                    contentDescription = null,
                    tint = brand.green,
                    modifier = Modifier.size(24.dp),
                )
            } else if (visual == OptionVisual.WRONG) {
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = AppIcons.Close,
                    contentDescription = null,
                    tint = brand.red,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}

// ------------------------------------------------------------------ multiple choice

@Composable
fun ChoiceExercise(
    useNative: Boolean,
    target: Item,
    pool: List<Item>,
    seed: Long,
    run: LessonRun,
    t: Strings,
    targetLang: String,
    nativeLang: String,
    onSubmit: (Boolean, String?) -> Unit,
    onContinue: () -> Unit,
) {
    val tts = rememberTtsController(targetLang)
    val options = remember(target.id, seed, useNative) {
        ExerciseEngine.choiceOptions(target, pool, useNative, seed)
    }
    val correctText = if (useNative) target.native else target.target
    val correctNorm = ExerciseEngine.normalize(correctText)
    var selected by remember { mutableStateOf<Int?>(null) }
    val phase = run.phase
    val answered = phase != LessonPhase.ANSWERING
    val wrong = phase == LessonPhase.WRONG
    val promptText = if (useNative) target.target else target.native
    val promptLang = if (useNative) targetLang else nativeLang
    val speak: (() -> Unit)? = if (useNative) {
        { tts.speak(target.target) }
    } else {
        null
    }

    ExerciseScaffold(
        run = run,
        t = t,
        canCheck = selected != null,
        onCheck = {
            val index = selected
            if (index != null) {
                onSubmit(ExerciseEngine.normalize(options[index]) == correctNorm, target.id)
            }
        },
        onContinue = onContinue,
        answerLine = "${target.target} — ${target.native}",
    ) {
        Text(
            text = if (useNative) t.chooseTranslation else t.chooseTarget(targetLang),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(14.dp))
        PromptCard(
            text = promptText,
            languageCode = promptLang,
            onSpeak = speak,
            modifier = Modifier.shakeOn(if (wrong) run.index else null),
        )
        Spacer(Modifier.height(18.dp))
        options.forEachIndexed { index, option ->
            val visual = when {
                !answered -> if (selected == index) OptionVisual.SELECTED else OptionVisual.IDLE
                ExerciseEngine.normalize(option) == correctNorm -> OptionVisual.CORRECT
                wrong && selected == index -> OptionVisual.WRONG
                else -> OptionVisual.DIMMED
            }
            key(index) {
                OptionCard(
                    text = option,
                    visual = visual,
                    enabled = !answered,
                    shakeKey = if (wrong && selected == index) run.index else null,
                    entryIndex = index,
                    badge = ('A' + index).toString(),
                    onClick = { if (!answered) selected = index },
                )
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

// ------------------------------------------------------------------ listening

@Composable
fun ListeningExercise(
    target: Item,
    pool: List<Item>,
    seed: Long,
    run: LessonRun,
    t: Strings,
    targetLang: String,
    onSubmit: (Boolean, String?) -> Unit,
    onContinue: () -> Unit,
) {
    val brand = LocalBrand.current
    val tts = rememberTtsController(targetLang)
    val options = remember(target.id, seed) {
        ExerciseEngine.choiceOptions(target, pool, useNative = false, seed)
    }
    val correctNorm = ExerciseEngine.normalize(target.target)
    var selected by remember { mutableStateOf<Int?>(null) }
    val phase = run.phase
    val answered = phase != LessonPhase.ANSWERING
    val wrong = phase == LessonPhase.WRONG

    LaunchedEffect(target.id) {
        tts.speak(target.target)
    }

    val pulse = rememberInfiniteTransition(label = "listenPulse")
    val ringScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.22f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "listenScale",
    )
    val ringAlpha by pulse.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "listenAlpha",
    )

    ExerciseScaffold(
        run = run,
        t = t,
        canCheck = selected != null,
        onCheck = {
            val index = selected
            if (index != null) {
                onSubmit(ExerciseEngine.normalize(options[index]) == correctNorm, target.id)
            }
        },
        onContinue = onContinue,
        answerLine = "${target.target} — ${target.native}",
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = t.whatHeard,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f),
            )
            LanguageTag(languageCode = targetLang)
        }
        Spacer(Modifier.height(16.dp))
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier.size(140.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .scale(ringScale)
                        .alpha(ringAlpha)
                        .background(brand.sky, CircleShape),
                )
                CircleIconButton(
                    icon = AppIcons.Speaker,
                    contentDescription = t.tapToListen,
                    onClick = { tts.speak(target.target) },
                    containerColor = brand.sky,
                    contentColor = Color.White,
                    borderColor = Color.Transparent,
                    lipColor = brand.skyDark,
                    size = 100.dp,
                    lip = 6.dp,
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = AppIcons.Headphones,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = t.tapToListen,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(Modifier.height(18.dp))
        options.forEachIndexed { index, option ->
            val visual = when {
                !answered -> if (selected == index) OptionVisual.SELECTED else OptionVisual.IDLE
                ExerciseEngine.normalize(option) == correctNorm -> OptionVisual.CORRECT
                wrong && selected == index -> OptionVisual.WRONG
                else -> OptionVisual.DIMMED
            }
            key(index) {
                OptionCard(
                    text = option,
                    visual = visual,
                    enabled = !answered,
                    shakeKey = if (wrong && selected == index) run.index else null,
                    entryIndex = index,
                    badge = ('A' + index).toString(),
                    onClick = { if (!answered) selected = index },
                )
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

// ------------------------------------------------------------------ word bank

private enum class TokenState { BANK, CHOSEN, CORRECT, WRONG }

@Composable
private fun WordTokenChip(
    text: String,
    state: TokenState,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val brand = LocalBrand.current
    val container: Color
    val content: Color
    val border: Color
    val lipColor: Color
    when (state) {
        TokenState.BANK -> {
            container = MaterialTheme.colorScheme.surface
            content = MaterialTheme.colorScheme.onSurface
            border = brand.cardBorder
            lipColor = brand.lip
        }
        TokenState.CHOSEN -> {
            container = brand.skySoft
            content = brand.onSkySoft
            border = brand.sky
            lipColor = brand.sky.copy(alpha = 0.45f)
        }
        TokenState.CORRECT -> {
            container = brand.greenSoft
            content = brand.onGreenSoft
            border = brand.green
            lipColor = brand.green.copy(alpha = 0.45f)
        }
        TokenState.WRONG -> {
            container = brand.redSoft
            content = brand.onRedSoft
            border = brand.red
            lipColor = brand.red.copy(alpha = 0.45f)
        }
    }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val lip = 3.dp
    val sink by animateDpAsState(
        targetValue = if (pressed && enabled) lip else 0.dp,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 1100f),
        label = "tokenSink",
    )
    val shape = RoundedCornerShape(14.dp)
    Box(modifier = Modifier.height(44.dp)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = lip)
                .background(lipColor, shape),
        )
        Box(
            modifier = Modifier
                .padding(bottom = lip)
                .offset(y = sink)
                .clip(shape)
                .background(container)
                .border(1.5.dp, border, shape)
                .clickable(
                    enabled = enabled,
                    interactionSource = interaction,
                    indication = null,
                    onClick = onClick,
                )
                .padding(horizontal = 14.dp)
                .height(41.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = content,
                maxLines = 1,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordBankExercise(
    target: Item,
    pool: List<Item>,
    seed: Long,
    run: LessonRun,
    t: Strings,
    nativeLang: String,
    onSubmit: (Boolean, String?) -> Unit,
    onContinue: () -> Unit,
) {
    val brand = LocalBrand.current
    val bank = remember(target.id, seed) { ExerciseEngine.buildBank(target, pool, seed) }
    var chosen by remember { mutableStateOf(listOf<BankToken>()) }
    val correctNorm = ExerciseEngine.normalize(target.target)
    val phase = run.phase
    val answered = phase != LessonPhase.ANSWERING
    val correct = phase == LessonPhase.CORRECT
    val wrong = phase == LessonPhase.WRONG
    val shape = RoundedCornerShape(20.dp)

    ExerciseScaffold(
        run = run,
        t = t,
        canCheck = chosen.isNotEmpty(),
        onCheck = {
            val attempt = chosen.joinToString(" ") { it.text }
            onSubmit(ExerciseEngine.normalize(attempt) == correctNorm, target.id)
        },
        onContinue = onContinue,
        answerLine = "${target.target} — ${target.native}",
    ) {
        Text(
            text = t.buildSentence,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(14.dp))
        PromptCard(
            text = target.native,
            languageCode = nativeLang,
            modifier = Modifier.shakeOn(if (wrong) run.index else null),
        )
        Spacer(Modifier.height(16.dp))

        Box(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .padding(top = 4.dp)
                    .background(if (answered) brand.cardBorder else brand.lip, shape),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp)
                    .heightIn(min = 96.dp)
                    .clip(shape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(
                        width = 1.5.dp,
                        color = when {
                            !answered -> brand.cardBorder
                            correct -> brand.green
                            else -> brand.red
                        },
                        shape = shape,
                    )
                    .padding(12.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (chosen.isEmpty()) {
                    Text(
                        text = t.bankEmptyHint,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 6.dp),
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        chosen.forEach { token ->
                            val state = when {
                                !answered -> TokenState.CHOSEN
                                correct -> TokenState.CORRECT
                                else -> TokenState.WRONG
                            }
                            key(token.id) {
                                WordTokenChip(
                                    text = token.text,
                                    state = state,
                                    enabled = true,
                                    onClick = {
                                        if (!answered) chosen = chosen.filterNot { it.id == token.id }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            bank.forEach { token ->
                val isChosen = chosen.any { it.id == token.id }
                if (!isChosen) {
                    key(token.id) {
                        WordTokenChip(
                            text = token.text,
                            state = TokenState.BANK,
                            enabled = !answered,
                            onClick = {
                                if (!answered) chosen = chosen + token
                            },
                        )
                    }
                }
            }
        }
    }
}

// ------------------------------------------------------------------ typing

@Composable
fun TypingExercise(
    target: Item,
    run: LessonRun,
    t: Strings,
    targetLang: String,
    nativeLang: String,
    onSubmit: (Boolean, String?) -> Unit,
    onContinue: () -> Unit,
) {
    val brand = LocalBrand.current
    var text by remember { mutableStateOf("") }
    val phase = run.phase
    val answered = phase != LessonPhase.ANSWERING
    val correctNorm = ExerciseEngine.normalize(target.target)
    val check: () -> Unit = {
        if (text.isNotBlank() && !answered) {
            onSubmit(ExerciseEngine.normalize(text) == correctNorm, target.id)
        }
    }

    ExerciseScaffold(
        run = run,
        t = t,
        canCheck = text.isNotBlank(),
        onCheck = check,
        onContinue = onContinue,
        answerLine = "${target.target} — ${target.native}",
    ) {
        Text(
            text = t.typeInTarget(targetLang),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(14.dp))
        PromptCard(
            text = target.native,
            languageCode = nativeLang,
            modifier = Modifier.shakeOn(if (phase == LessonPhase.WRONG) run.index else null),
        )
        Spacer(Modifier.height(18.dp))
        OutlinedTextField(
            value = text,
            onValueChange = { if (!answered) text = it },
            modifier = Modifier.fillMaxWidth(),
            enabled = !answered,
            placeholder = {
                Text(
                    text = t.typeHere,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                )
            },
            textStyle = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            shape = RoundedCornerShape(20.dp),
            minLines = 2,
            maxLines = 4,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.None,
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { check() }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = brand.sky,
                unfocusedBorderColor = brand.cardBorder,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                disabledContainerColor = MaterialTheme.colorScheme.surface,
                disabledBorderColor = if (phase == LessonPhase.WRONG) brand.red else brand.green,
                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                cursorColor = brand.sky,
            ),
        )
    }
}

// ------------------------------------------------------------------ match pairs

@Composable
fun MatchExercise(
    items: List<Item>,
    seed: Long,
    run: LessonRun,
    t: Strings,
    onSubmit: (Boolean, String?) -> Unit,
    onContinue: () -> Unit,
    onMatchMistake: (String?) -> Unit,
) {
    val leftColumn = remember(items, seed) { items.shuffled(Random(seed)) }
    val rightColumn = remember(items, seed) { items.shuffled(Random(seed + 101L)) }
    val matched = remember { mutableStateListOf<String>() }
    var pickLeft by remember { mutableStateOf<String?>(null) }
    var pickRight by remember { mutableStateOf<String?>(null) }
    var wrongLeft by remember { mutableStateOf<String?>(null) }
    var wrongRight by remember { mutableStateOf<String?>(null) }
    val phase = run.phase
    val answering = phase == LessonPhase.ANSWERING
    val busy = wrongLeft != null

    LaunchedEffect(wrongLeft) {
        if (wrongLeft != null) {
            delay(520)
            wrongLeft = null
            wrongRight = null
        }
    }

    fun resolve(leftId: String, rightId: String) {
        pickLeft = null
        pickRight = null
        if (leftId == rightId) {
            matched.add(leftId)
            if (matched.size == items.size) {
                onSubmit(true, null)
            }
        } else {
            wrongLeft = leftId
            wrongRight = rightId
            onMatchMistake(leftId)
        }
    }

    ExerciseScaffold(
        run = run,
        t = t,
        canCheck = false,
        onCheck = {},
        onContinue = onContinue,
        answerLine = null,
        showCheckBar = false,
        correctTitle = t.allPairsMatched,
    ) {
        Text(
            text = t.matchPairs,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = t.matchPairsHint,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                leftColumn.forEach { item ->
                    val isMatched = item.id in matched
                    val visual = when {
                        isMatched -> OptionVisual.CORRECT
                        wrongLeft == item.id -> OptionVisual.WRONG
                        pickLeft == item.id -> OptionVisual.SELECTED
                        else -> OptionVisual.IDLE
                    }
                    key(item.id) {
                        OptionCard(
                            text = item.target,
                            visual = visual,
                            enabled = answering && !isMatched && !busy,
                            minHeight = 64.dp,
                            shakeKey = if (wrongLeft == item.id) run.index else null,
                            onClick = {
                                val rightId = pickRight
                                if (rightId != null) {
                                    resolve(item.id, rightId)
                                } else {
                                    pickLeft = if (pickLeft == item.id) null else item.id
                                }
                            },
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                rightColumn.forEach { item ->
                    val isMatched = item.id in matched
                    val visual = when {
                        isMatched -> OptionVisual.CORRECT
                        wrongRight == item.id -> OptionVisual.WRONG
                        pickRight == item.id -> OptionVisual.SELECTED
                        else -> OptionVisual.IDLE
                    }
                    key(item.id) {
                        OptionCard(
                            text = item.native,
                            visual = visual,
                            enabled = answering && !isMatched && !busy,
                            minHeight = 64.dp,
                            shakeKey = if (wrongRight == item.id) run.index else null,
                            onClick = {
                                val leftId = pickLeft
                                if (leftId != null) {
                                    resolve(leftId, item.id)
                                } else {
                                    pickRight = if (pickRight == item.id) null else item.id
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}
