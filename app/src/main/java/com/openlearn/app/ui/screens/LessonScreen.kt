package com.openlearn.app.ui.screens

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.openlearn.app.i18n.Strings
import com.openlearn.app.model.Course
import com.openlearn.app.model.Exercise
import com.openlearn.app.model.Item
import com.openlearn.app.state.AppViewModel
import com.openlearn.app.state.LessonPhase
import com.openlearn.app.state.LessonRun
import com.openlearn.app.state.Tab
import com.openlearn.app.state.UiState
import com.openlearn.app.ui.components.AnimatedProgressBar
import com.openlearn.app.ui.components.ChunkyButton
import com.openlearn.app.ui.components.CircleIconButton
import com.openlearn.app.ui.components.IconBubble
import com.openlearn.app.ui.components.PlayCard
import com.openlearn.app.ui.components.StatPill
import com.openlearn.app.ui.icons.AppIcons
import com.openlearn.app.ui.theme.LocalBrand
import java.util.Locale

/** Small wrapper around Android's offline TextToSpeech engine, tuned to the course language. */
class TtsController(context: Context, private val languageTag: String) {
    private var engine: TextToSpeech? = null
    private var ready = false
    private var pending: String? = null
    private var closed = false

    private fun localeFor(tag: String): Locale = when (tag) {
        "en" -> Locale.US
        "pl" -> Locale("pl", "PL")
        "ru" -> Locale("ru", "RU")
        else -> Locale.getDefault()
    }

    init {
        engine = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS && !closed) {
                val tts = engine
                if (tts != null) {
                    try {
                        val preferred = localeFor(languageTag)
                        val result = tts.setLanguage(preferred)
                        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                            tts.setLanguage(Locale.getDefault())
                        }
                        tts.setSpeechRate(0.9f)
                        tts.setPitch(1.0f)
                    } catch (_: Exception) {
                        // Some OEM engines throw when the voice is not installed; the device default is used instead.
                    }
                }
                ready = true
                val queued = pending
                pending = null
                if (queued != null) speak(queued)
            }
        }
    }

    fun speak(text: String) {
        if (closed) return
        if (!ready) {
            pending = text
            return
        }
        try {
            engine?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "ol-${text.hashCode()}")
        } catch (_: Exception) {
            // Ignore TTS errors so the lesson never crashes on devices without a speech engine.
        }
    }

    fun shutdown() {
        closed = true
        pending = null
        try {
            engine?.stop()
            engine?.shutdown()
        } catch (_: Exception) {
            // Nothing to do.
        }
        engine = null
    }
}

@Composable
fun rememberTtsController(languageTag: String): TtsController {
    val context = LocalContext.current
    val controller = remember(languageTag) { TtsController(context, languageTag) }
    DisposableEffect(controller) {
        onDispose { controller.shutdown() }
    }
    return controller
}

@Composable
fun LessonScreen(
    state: UiState,
    course: Course,
    t: Strings,
    viewModel: AppViewModel,
) {
    val run = state.lesson ?: return

    val heartsAvailable = state.progress.hearts > 0
    LaunchedEffect(run.phase, heartsAvailable) {
        if (run.phase == LessonPhase.OUT_OF_HEARTS && heartsAvailable) {
            viewModel.resumeIfHeartsAvailable()
        }
    }

    if (run.phase == LessonPhase.COMPLETED) {
        LessonCompleteScreen(run = run, t = t) {
            viewModel.exitLesson()
            viewModel.selectTab(Tab.HOME)
        }
        return
    }
    if (run.phase == LessonPhase.OUT_OF_HEARTS) {
        OutOfHeartsScreen(
            run = run,
            gems = state.progress.gems,
            heartRefillAt = state.progress.heartRefillAt,
            t = t,
            onClose = viewModel::exitLesson,
            onRefill = viewModel::refillHeartsAndContinue,
            onExit = viewModel::exitLesson,
        )
        return
    }

    var showExitDialog by remember { mutableStateOf(false) }
    BackHandler { showExitDialog = true }

    val total = run.lesson.exercises.size.coerceAtLeast(1)
    val exercise = run.lesson.exercises.getOrNull(run.index)
    val pool = remember(course.id, run.lesson.id, run.lesson.poolItemIds) {
        viewModel.poolItems(run.lesson.poolItemIds)
    }
    val onSubmit: (Boolean, String?) -> Unit = { correct, itemId ->
        viewModel.submitAnswer(correct, itemId)
    }
    val onContinue: () -> Unit = { viewModel.continueLesson() }

    // Launch animation: the lesson screen scales up from the tapped node and
    // fades in, like opening an app from the home screen on Android.
    val launchScale = remember(run.lesson.id) { Animatable(0.78f) }
    LaunchedEffect(run.lesson.id) {
        launchScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.72f, stiffness = 260f),
        )
    }
    val scaleNow = launchScale.value
    val alphaNow = ((scaleNow - 0.78f) / 0.22f).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = scaleNow
                scaleY = scaleNow
                alpha = alphaNow
            }
            .background(
                androidx.compose.ui.graphics.Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                ),
            )
            .systemBarsPadding(),
    ) {
        LessonTopBar(
            progress = run.index.toFloat() / total,
            hearts = state.progress.hearts,
            infinityHearts = state.progress.infinityHearts,
            onClose = { showExitDialog = true },
            translator = {
                TranslatorButton(state = state, course = course, t = t, viewModel = viewModel)
            },
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            if (exercise == null) {
                Text(
                    text = t.loadErrorTitle,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                    textAlign = TextAlign.Center,
                )
            } else {
                // Slide+fade between exercises (no abrupt cuts).
                AnimatedContent(
                    targetState = run.index,
                    transitionSpec = {
                        (slideInHorizontally(
                            animationSpec = tween(320, easing = FastOutSlowInEasing),
                        ) { it / 4 } + fadeIn(tween(240))) togetherWith
                            (slideOutHorizontally(
                                animationSpec = tween(220, easing = FastOutSlowInEasing),
                            ) { -it / 5 } + fadeOut(tween(160)))
                    },
                    label = "exerciseTransition",
                    modifier = Modifier.fillMaxSize(),
                ) { index ->
                    key(run.lesson.id, index) {
                        ExerciseHost(
                            exercise = exercise,
                            run = run,
                            course = course,
                            pool = pool,
                            t = t,
                            onSubmit = onSubmit,
                            onContinue = onContinue,
                            onMatchMistake = viewModel::recordMatchMistake,
                        )
                    }
                }
            }
        }
    }

    if (showExitDialog) {
        ExitLessonDialog(
            t = t,
            onDismiss = { showExitDialog = false },
            onExit = {
                showExitDialog = false
                viewModel.exitLesson()
            },
        )
    }
}

@Composable
private fun ExerciseHost(
    exercise: Exercise,
    run: LessonRun,
    course: Course,
    pool: List<Item>,
    t: Strings,
    onSubmit: (Boolean, String?) -> Unit,
    onContinue: () -> Unit,
    onMatchMistake: (String?) -> Unit,
) {
    val seed = com.openlearn.app.data.ExerciseEngine.seedFor(run.lesson.id, run.index, 11)
    when (exercise.type) {
        "choice_native", "choice_target" -> {
            val target = course.itemsById[exercise.itemId]
            if (target == null) {
                MissingExercise(run, t, onContinue)
            } else {
                ChoiceExercise(
                    useNative = exercise.type == "choice_native",
                    target = target,
                    pool = pool,
                    seed = seed,
                    run = run,
                    t = t,
                    targetLang = course.targetLanguage,
                    nativeLang = course.nativeLanguage,
                    onSubmit = onSubmit,
                    onContinue = onContinue,
                )
            }
        }
        "listening" -> {
            val target = course.itemsById[exercise.itemId]
            if (target == null) {
                MissingExercise(run, t, onContinue)
            } else {
                ListeningExercise(
                    target = target,
                    pool = pool,
                    seed = seed,
                    run = run,
                    t = t,
                    targetLang = course.targetLanguage,
                    onSubmit = onSubmit,
                    onContinue = onContinue,
                )
            }
        }
        "word_bank" -> {
            val target = course.itemsById[exercise.itemId]
            if (target == null) {
                MissingExercise(run, t, onContinue)
            } else {
                WordBankExercise(
                    target = target,
                    pool = pool,
                    seed = seed,
                    run = run,
                    t = t,
                    nativeLang = course.nativeLanguage,
                    onSubmit = onSubmit,
                    onContinue = onContinue,
                )
            }
        }
        "typing" -> {
            val target = course.itemsById[exercise.itemId]
            if (target == null) {
                MissingExercise(run, t, onContinue)
            } else {
                TypingExercise(
                    target = target,
                    run = run,
                    t = t,
                    targetLang = course.targetLanguage,
                    nativeLang = course.nativeLanguage,
                    onSubmit = onSubmit,
                    onContinue = onContinue,
                )
            }
        }
        "match" -> {
            val items = exercise.itemIds.mapNotNull { course.itemsById[it] }
            if (items.size < 2) {
                MissingExercise(run, t, onContinue)
            } else {
                MatchExercise(
                    items = items,
                    seed = seed,
                    run = run,
                    t = t,
                    onSubmit = onSubmit,
                    onContinue = onContinue,
                    onMatchMistake = onMatchMistake,
                )
            }
        }
        else -> MissingExercise(run, t, onContinue)
    }
}

@Composable
private fun MissingExercise(run: LessonRun, t: Strings, onContinue: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(t.loadErrorTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        ChunkyButton(
            text = t.continueBtn,
            onClick = onContinue,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
fun LessonTopBar(
    progress: Float,
    hearts: Int,
    onClose: () -> Unit,
    translator: (@Composable () -> Unit)? = null,
    infinityHearts: Boolean = false,
) {
    val brand = LocalBrand.current
    val lowHearts = hearts <= 1
    val pulse = rememberInfiniteTransition(label = "heartPulse")
    val heartScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = if (lowHearts) 1.18f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(520, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "heartScale",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircleIconButton(
            icon = AppIcons.Close,
            contentDescription = null,
            onClick = onClose,
            size = 44.dp,
        )
        Spacer(Modifier.width(12.dp))
        AnimatedProgressBar(
            progress = progress,
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            height = 16.dp,
        )
        if (translator != null) {
            Spacer(Modifier.width(10.dp))
            translator()
        }
        Spacer(Modifier.width(12.dp))
        StatPill(
            icon = AppIcons.Heart,
            value = if (infinityHearts) "∞" else hearts.toString(),
            iconColor = if (lowHearts) brand.red else brand.rose,
            compact = true,
            modifier = if (lowHearts) {
                Modifier.graphicsLayer {
                    scaleX = heartScale
                    scaleY = heartScale
                }
            } else {
                Modifier
            },
        )
    }
}

@Composable
private fun ExitLessonDialog(t: Strings, onDismiss: () -> Unit, onExit: () -> Unit) {
    val brand = LocalBrand.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
            PlayCard(
                shape = RoundedCornerShape(30.dp),
                lip = 6.dp,
                contentPadding = PaddingValues(24.dp),
                containerColor = MaterialTheme.colorScheme.surface,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconBubble(
                        icon = AppIcons.Close,
                        containerColor = brand.redSoft,
                        contentColor = brand.onRedSoft,
                        size = 68.dp,
                        iconSize = 34.dp,
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = t.exitLessonTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = t.exitLessonText,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(20.dp))
                    ChunkyButton(
                        text = t.stay,
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(6.dp))
                    TextButton(
                        onClick = onExit,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = t.exit,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }
    }
}
