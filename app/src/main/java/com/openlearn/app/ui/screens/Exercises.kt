package com.openlearn.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.Color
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
import com.openlearn.app.ui.components.PrimaryButton
import kotlinx.coroutines.delay
import kotlin.random.Random

enum class OptionVisual { IDLE, SELECTED, CORRECT, WRONG, DIMMED }

private fun nativeFlag(t: Strings): String = if (t.lang == "pl") "🇵🇱" else "🇷🇺"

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
            Spacer(Modifier.height(14.dp))
            content()
        }
        when (phase) {
            LessonPhase.ANSWERING -> {
                if (showCheckBar) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                    ) {
                        PrimaryButton(
                            text = t.check,
                            emoji = "✓",
                            onClick = onCheck,
                            enabled = canCheck,
                        )
                    }
                }
            }
            LessonPhase.CORRECT, LessonPhase.WRONG -> {
                FeedbackPanel(
                    run = run,
                    t = t,
                    answerLine = answerLine,
                    correctTitle = correctTitle,
                    onContinue = onContinue,
                )
            }
            else -> Unit
        }
    }
}

@Composable
private fun QuestionHeader(run: LessonRun, t: Strings) {
    Row(verticalAlignment = Alignment.CenterVertically) {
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
    val correct = run.phase == LessonPhase.CORRECT
    val panelColor = if (correct) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
    val contentColor = if (correct) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer
    val accentColor = if (correct) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
    val accentContent = if (correct) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onError

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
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
                        .background(accentColor, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (correct) "✓" else "✕",
                        color = accentContent,
                        fontWeight = FontWeight.Black,
                        fontSize = 22.sp,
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
            PrimaryButton(
                text = t.continueBtn,
                emoji = "→",
                onClick = onContinue,
                containerColor = accentColor,
                contentColor = accentContent,
            )
        }
    }
}

@Composable
fun PromptCard(
    text: String,
    emoji: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(emoji, fontSize = 30.sp)
            Spacer(Modifier.height(8.dp))
            Text(
                text = text,
                style = if (text.length > 26) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                lineHeight = 32.sp,
            )
        }
    }
}

@Composable
fun OptionCard(
    text: String,
    visual: OptionVisual,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    minHeight: Dp = 60.dp,
) {
    val container = when (visual) {
        OptionVisual.IDLE -> MaterialTheme.colorScheme.surfaceContainerLow
        OptionVisual.SELECTED -> MaterialTheme.colorScheme.primaryContainer
        OptionVisual.CORRECT -> MaterialTheme.colorScheme.primaryContainer
        OptionVisual.WRONG -> MaterialTheme.colorScheme.errorContainer
        OptionVisual.DIMMED -> MaterialTheme.colorScheme.surfaceContainerLow
    }
    val content = when (visual) {
        OptionVisual.IDLE -> MaterialTheme.colorScheme.onSurface
        OptionVisual.SELECTED -> MaterialTheme.colorScheme.onPrimaryContainer
        OptionVisual.CORRECT -> MaterialTheme.colorScheme.onPrimaryContainer
        OptionVisual.WRONG -> MaterialTheme.colorScheme.onErrorContainer
        OptionVisual.DIMMED -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
    }
    val borderColor = when (visual) {
        OptionVisual.SELECTED, OptionVisual.CORRECT -> MaterialTheme.colorScheme.primary
        OptionVisual.WRONG -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (visual == OptionVisual.DIMMED) 0.45f else 1f)
    }
    val borderWidth = when (visual) {
        OptionVisual.SELECTED, OptionVisual.CORRECT, OptionVisual.WRONG -> 2.5.dp
        else -> 1.5.dp
    }

    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minHeight),
        shape = RoundedCornerShape(22.dp),
        color = container,
        contentColor = content,
        border = BorderStroke(borderWidth, borderColor),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Start,
                lineHeight = 22.sp,
            )
            if (visual == OptionVisual.CORRECT) {
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "✓",
                    fontWeight = FontWeight.Black,
                    fontSize = 19.sp,
                    color = MaterialTheme.colorScheme.primary,
                )
            } else if (visual == OptionVisual.WRONG) {
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "✕",
                    fontWeight = FontWeight.Black,
                    fontSize = 19.sp,
                    color = MaterialTheme.colorScheme.error,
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
    onSubmit: (Boolean, String?) -> Unit,
    onContinue: () -> Unit,
) {
    val options = remember(target.id, seed, useNative) {
        ExerciseEngine.choiceOptions(target, pool, useNative, seed)
    }
    val correctText = if (useNative) target.native else target.en
    val correctNorm = ExerciseEngine.normalize(correctText)
    var selected by remember { mutableStateOf<Int?>(null) }
    val phase = run.phase
    val answered = phase != LessonPhase.ANSWERING
    val wrong = phase == LessonPhase.WRONG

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
        answerLine = "${target.en} — ${target.native}",
    ) {
        Text(
            text = if (useNative) t.chooseTranslation else t.chooseEnglish,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(14.dp))
        PromptCard(
            text = if (useNative) target.en else target.native,
            emoji = if (useNative) "🇬🇧" else nativeFlag(t),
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
    onSubmit: (Boolean, String?) -> Unit,
    onContinue: () -> Unit,
) {
    val tts = rememberTtsController()
    val options = remember(target.id, seed) {
        ExerciseEngine.choiceOptions(target, pool, useNative = false, seed)
    }
    val correctNorm = ExerciseEngine.normalize(target.en)
    var selected by remember { mutableStateOf<Int?>(null) }
    val phase = run.phase
    val answered = phase != LessonPhase.ANSWERING
    val wrong = phase == LessonPhase.WRONG

    LaunchedEffect(target.id) {
        tts.speak(target.en)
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
        answerLine = "${target.en} — ${target.native}",
    ) {
        Text(
            text = t.whatHeard,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(18.dp))
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                onClick = { tts.speak(target.en) },
                modifier = Modifier.size(108.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                shadowElevation = 2.dp,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("🔊", fontSize = 46.sp)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = "🎧 ${t.tapToListen}",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(20.dp))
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
    val container: Color
    val content: Color
    val border: Color
    when (state) {
        TokenState.BANK -> {
            container = MaterialTheme.colorScheme.surfaceContainerLow
            content = MaterialTheme.colorScheme.onSurface
            border = MaterialTheme.colorScheme.outlineVariant
        }
        TokenState.CHOSEN -> {
            container = MaterialTheme.colorScheme.primaryContainer
            content = MaterialTheme.colorScheme.onPrimaryContainer
            border = MaterialTheme.colorScheme.primary
        }
        TokenState.CORRECT -> {
            container = MaterialTheme.colorScheme.primaryContainer
            content = MaterialTheme.colorScheme.onPrimaryContainer
            border = MaterialTheme.colorScheme.primary
        }
        TokenState.WRONG -> {
            container = MaterialTheme.colorScheme.errorContainer
            content = MaterialTheme.colorScheme.onErrorContainer
            border = MaterialTheme.colorScheme.error
        }
    }
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        color = container,
        contentColor = content,
        border = BorderStroke(1.5.dp, border),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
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
    onSubmit: (Boolean, String?) -> Unit,
    onContinue: () -> Unit,
) {
    val bank = remember(target.id, seed) { ExerciseEngine.buildBank(target, pool, seed) }
    var chosen by remember { mutableStateOf(listOf<BankToken>()) }
    val correctNorm = ExerciseEngine.normalize(target.en)
    val phase = run.phase
    val answered = phase != LessonPhase.ANSWERING
    val correct = phase == LessonPhase.CORRECT

    ExerciseScaffold(
        run = run,
        t = t,
        canCheck = chosen.isNotEmpty(),
        onCheck = {
            val attempt = chosen.joinToString(" ") { it.text }
            onSubmit(ExerciseEngine.normalize(attempt) == correctNorm, target.id)
        },
        onContinue = onContinue,
        answerLine = "${target.en} — ${target.native}",
    ) {
        Text(
            text = t.buildSentence,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(14.dp))
        PromptCard(text = target.native, emoji = nativeFlag(t))
        Spacer(Modifier.height(16.dp))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 92.dp),
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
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
    onSubmit: (Boolean, String?) -> Unit,
    onContinue: () -> Unit,
) {
    var text by remember { mutableStateOf("") }
    val phase = run.phase
    val answered = phase != LessonPhase.ANSWERING
    val correctNorm = ExerciseEngine.normalize(target.en)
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
        answerLine = target.en,
    ) {
        Text(
            text = t.typeInEnglish,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(14.dp))
        PromptCard(text = target.native, emoji = nativeFlag(t))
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
            shape = RoundedCornerShape(22.dp),
            minLines = 2,
            maxLines = 4,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.None,
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { check() }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                disabledBorderColor = if (phase == LessonPhase.WRONG) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                disabledTextColor = MaterialTheme.colorScheme.onSurface,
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
            delay(480)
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
            fontWeight = FontWeight.ExtraBold,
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
                            text = item.en,
                            visual = visual,
                            enabled = answering && !isMatched && !busy,
                            minHeight = 66.dp,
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
                            minHeight = 66.dp,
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
