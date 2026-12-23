package com.openlearn.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.openlearn.app.audio.SoundFx
import com.openlearn.app.data.OfflineTranslator
import com.openlearn.app.i18n.Strings
import com.openlearn.app.model.Course
import com.openlearn.app.state.AppViewModel
import com.openlearn.app.state.UiState
import com.openlearn.app.ui.components.ChunkyButton
import com.openlearn.app.ui.components.CircleIconButton
import com.openlearn.app.ui.components.IconBubble
import com.openlearn.app.ui.components.PlayCard
import com.openlearn.app.ui.icons.AppIcons
import com.openlearn.app.ui.theme.LocalBrand

/**
 * Translator button with a daily-tries badge (5 per day, refills next day).
 * Lives next to the hearts in the lesson top bar and on the home screen.
 */
@Composable
fun TranslatorButton(
    state: UiState,
    course: Course,
    t: Strings,
    viewModel: AppViewModel,
    modifier: Modifier = Modifier,
) {
    var show by remember { mutableStateOf(false) }
    val brand = LocalBrand.current
    Box(modifier = modifier) {
        CircleIconButton(
            icon = AppIcons.Translate,
            contentDescription = t.translatorTitle,
            onClick = { show = true },
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            borderColor = brand.cardBorder,
            lipColor = brand.lip,
            size = 44.dp,
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(20.dp)
                .background(MaterialTheme.colorScheme.inverseSurface, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = state.translatorLeft.toString(),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.inverseOnSurface,
            )
        }
    }
    if (show) {
        TranslatorDialog(
            state = state,
            course = course,
            t = t,
            viewModel = viewModel,
            onDismiss = { show = false },
        )
    }
}

@Composable
private fun TranslatorDialog(
    state: UiState,
    course: Course,
    t: Strings,
    viewModel: AppViewModel,
    onDismiss: () -> Unit,
) {
    val brand = LocalBrand.current
    var input by remember { mutableStateOf("") }
    var targetToNative by remember { mutableStateOf(true) }
    var result by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    val fromLang = if (targetToNative) course.targetLanguage else course.nativeLanguage
    val toLang = if (targetToNative) course.nativeLanguage else course.targetLanguage
    val ttsFrom = rememberTtsController(fromLang)
    val ttsTo = rememberTtsController(toLang)

    fun doTranslate() {
        val found = OfflineTranslator.translate(course, input, targetToNative)
        when {
            found == null -> {
                error = t.translatorNotFound
                result = null
                SoundFx.playWrong()
            }
            !viewModel.translatorTryConsume() -> {
                error = t.translatorNoTries
                result = null
            }
            else -> {
                error = null
                result = found
                SoundFx.playCorrect(0)
                ttsTo.speak(found)
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        PlayCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(28.dp),
            lip = 5.dp,
            contentPadding = PaddingValues(20.dp),
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBubble(
                        icon = AppIcons.Translate,
                        containerColor = MaterialTheme.colorScheme.inverseSurface,
                        contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                        size = 46.dp,
                        iconSize = 24.dp,
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = t.translatorTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    CircleIconButton(
                        icon = AppIcons.Close,
                        contentDescription = t.close,
                        onClick = onDismiss,
                        size = 40.dp,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = t.translatorHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(14.dp))

                // Direction: FROM -> swap -> TO
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LanguageTag(languageCode = fromLang)
                    Spacer(Modifier.weight(1f))
                    CircleIconButton(
                        icon = AppIcons.Refresh,
                        contentDescription = null,
                        onClick = {
                            targetToNative = !targetToNative
                            result = null
                            error = null
                        },
                        size = 40.dp,
                    )
                    Spacer(Modifier.weight(1f))
                    LanguageTag(languageCode = toLang)
                }
                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = input,
                    onValueChange = {
                        input = it
                        error = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(t.translatorInputHint) },
                    shape = RoundedCornerShape(18.dp),
                    minLines = 2,
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = brand.cardBorder,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    ),
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = t.translatorLeft(state.translatorLeft, AppViewModel.TRANSLATOR_DAILY_LIMIT),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (state.translatorLeft <= 0) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.weight(1f),
                    )
                    if (input.isNotBlank()) {
                        CircleIconButton(
                            icon = AppIcons.Speaker,
                            contentDescription = t.translatorListen,
                            onClick = { ttsFrom.speak(input.trim()) },
                            containerColor = brand.skySoft,
                            contentColor = brand.onSkySoft,
                            borderColor = Color.Transparent,
                            lipColor = brand.sky.copy(alpha = 0.4f),
                            size = 44.dp,
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                ChunkyButton(
                    text = t.translatorButton,
                    icon = AppIcons.Translate,
                    onClick = { doTranslate() },
                    enabled = input.isNotBlank() && state.translatorLeft > 0,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (state.translatorLeft <= 0) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = t.translatorNoTries,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (error != null) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = error.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                val shown = result
                if (shown != null) {
                    Spacer(Modifier.height(16.dp))
                    PlayCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        borderColor = Color.Transparent,
                        lipColor = brand.lip,
                        contentPadding = PaddingValues(16.dp),
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Column(modifier = Modifier.weight(1f)) {
                                LanguageTag(languageCode = toLang)
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = shown,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            CircleIconButton(
                                icon = AppIcons.Speaker,
                                contentDescription = t.translatorListen,
                                onClick = { ttsTo.speak(shown) },
                                containerColor = MaterialTheme.colorScheme.inverseSurface,
                                contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                                borderColor = Color.Transparent,
                                lipColor = brand.greenDark,
                                size = 50.dp,
                            )
                        }
                    }
                }
            }
        }
    }
}
