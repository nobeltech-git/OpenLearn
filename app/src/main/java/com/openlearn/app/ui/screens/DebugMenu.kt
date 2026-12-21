package com.openlearn.app.ui.screens

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.openlearn.app.BuildConfig
import com.openlearn.app.MainActivity
import com.openlearn.app.R
import com.openlearn.app.i18n.Strings
import com.openlearn.app.state.AppViewModel
import com.openlearn.app.state.CourseCatalog
import com.openlearn.app.state.UiState
import com.openlearn.app.ui.components.BrandMark
import com.openlearn.app.ui.components.ChunkyButton
import com.openlearn.app.ui.components.IconBubble
import com.openlearn.app.ui.components.PlayCard
import com.openlearn.app.ui.icons.AppIcons
import com.openlearn.app.ui.theme.LocalBrand

/**
 * The OpenLearn logo. In debug builds tapping it opens the secret test menu;
 * in release builds it is a plain, inert logo (the debug build behaves exactly
 * like release everywhere else).
 */
@Composable
fun DebugLogo(
    state: UiState,
    t: Strings,
    viewModel: AppViewModel,
    onRequestReminders: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
) {
    var showMenu by remember { mutableStateOf(false) }
    if (BuildConfig.DEBUG) {
        Column(
            modifier = modifier
                .clickable { showMenu = true }
                .semantics { contentDescription = "OpenLearn debug menu" },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BrandMark(size = size)
        }
        if (showMenu) {
            DebugMenuDialog(
                state = state,
                t = t,
                viewModel = viewModel,
                onRequestReminders = onRequestReminders,
                onDismiss = { showMenu = false },
            )
        }
    } else {
        BrandMark(modifier = modifier, size = size)
    }
}

private data class DebugAction(
    val icon: ImageVector,
    val bubble: Color,
    val content: Color,
    val label: String,
    val run: () -> Unit,
)

@Composable
private fun DebugMenuDialog(
    state: UiState,
    t: Strings,
    viewModel: AppViewModel,
    onRequestReminders: () -> Unit,
    onDismiss: () -> Unit,
) {
    val brand = LocalBrand.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    fun tr(ru: String, pl: String): String = if (t.lang == "pl") pl else ru

    val nextCourse = remember(state.course?.id) {
        val ids = CourseCatalog.courses.map { it.id }
        val current = ids.indexOf(state.course?.id)
        ids.getOrNull((current + 1).mod(ids.size))
    }

    val actions = listOf(
        DebugAction(AppIcons.Bell, brand.yellowSoft, brand.onYellowSoft, tr("Тест уведомления", "Test powiadomienia")) {
            postTestNotification(context, t, onRequestReminders)
        },
        DebugAction(AppIcons.Bolt, brand.yellowSoft, brand.onYellowSoft, tr("+100 XP", "+100 XP")) {
            viewModel.debugAddXp(100)
        },
        DebugAction(AppIcons.Gem, brand.skySoft, brand.onSkySoft, tr("+1000 кристаллов", "+1000 kryształów")) {
            viewModel.debugAddGems(1000)
        },
        DebugAction(AppIcons.Heart, brand.roseSoft, brand.onRoseSoft, tr("Сердца полные (5)", "Pełne serca (5)")) {
            viewModel.debugSetHearts(5)
        },
        DebugAction(AppIcons.Heart, brand.redSoft, brand.onRedSoft, tr("Сердца пустые (0)", "Puste serca (0)")) {
            viewModel.debugSetHearts(0)
        },
        DebugAction(AppIcons.Flame, brand.orangeSoft, brand.onOrangeSoft, tr("Серия +7 дней", "Seria +7 dni")) {
            viewModel.debugAddStreak(7)
        },
        DebugAction(AppIcons.Target, brand.greenSoft, brand.onGreenSoft, tr("Дневная цель выполнена", "Cel dzienny ukończony")) {
            viewModel.debugFillDailyGoal()
        },
        DebugAction(AppIcons.CheckCircle, brand.greenSoft, brand.onGreenSoft, tr("Открыть +10 уроков", "Odblokuj +10 lekcji")) {
            viewModel.debugUnlockNext(10)
        },
        DebugAction(AppIcons.Trash, brand.redSoft, brand.onRedSoft, tr("Сбросить ошибки", "Wyczyść błędy")) {
            viewModel.debugClearMistakes()
        },
        DebugAction(AppIcons.Globe, brand.skySoft, brand.onSkySoft, tr("Следующий курс", "Następny kurs")) {
            if (nextCourse != null) viewModel.switchCourse(nextCourse)
        },
        DebugAction(AppIcons.Bell, brand.violetSoft, brand.onVioletSoft, tr("Напоминания вкл/выкл", "Przypomnienia wł/wył")) {
            if (state.remindersEnabled) viewModel.disableReminders() else onRequestReminders()
        },
        DebugAction(AppIcons.Star, brand.violetSoft, brand.onVioletSoft, tr("Бэкап в буфер обмена", "Backup do schowka")) {
            clipboard.setText(AnnotatedString(viewModel.exportProgressBackup()))
        },
        DebugAction(AppIcons.Refresh, brand.redSoft, brand.onRedSoft, tr("Сбросить прогресс курса", "Resetuj postęp kursu")) {
            viewModel.resetProgress()
        },
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        PlayCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .fillMaxHeight(0.86f),
            shape = RoundedCornerShape(28.dp),
            lip = 5.dp,
            contentPadding = PaddingValues(20.dp),
        ) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBubble(
                        icon = AppIcons.Bolt,
                        containerColor = brand.yellowSoft,
                        contentColor = brand.onYellowSoft,
                        size = 44.dp,
                        iconSize = 23.dp,
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = t.debugMenuTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = tr("Только debug-сборка. Release этого не видит.", "Tylko build debug. Release tego nie widzi."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(14.dp))
                actions.forEach { action ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                action.run()
                                onDismiss()
                            }
                            .padding(vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconBubble(
                            icon = action.icon,
                            containerColor = action.bubble,
                            contentColor = action.content,
                            size = 42.dp,
                            iconSize = 21.dp,
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = action.label,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(
                            imageVector = AppIcons.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(2.dp),
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                ChunkyButton(
                    text = t.close,
                    icon = AppIcons.Close,
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(6.dp))
            }
        }
    }
}

private fun postTestNotification(context: Context, t: Strings, onRequestReminders: () -> Unit) {
    val granted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
    if (!granted) {
        onRequestReminders()
        return
    }
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    if (manager.getNotificationChannel("openlearn_reminders") == null) {
        manager.createNotificationChannel(
            NotificationChannel(
                "openlearn_reminders",
                t.reminderChannelName,
                NotificationManager.IMPORTANCE_HIGH,
            ).apply { description = t.remindersSettingDesc },
        )
    }
    val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
    }
    val pending = android.app.PendingIntent.getActivity(
        context,
        0,
        intent,
        android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE,
    )
    val notification = NotificationCompat.Builder(context, "openlearn_reminders")
        .setSmallIcon(R.drawable.ic_stat_openlearn)
        .setColor(0xFF111111.toInt())
        .setContentTitle(t.reminderTitle)
        .setContentText(t.reminderText)
        .setStyle(NotificationCompat.BigTextStyle().bigText(t.reminderText))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setCategory(NotificationCompat.CATEGORY_REMINDER)
        .setAutoCancel(true)
        .setContentIntent(pending)
        .build()
    try {
        NotificationManagerCompat.from(context).notify(9999, notification)
    } catch (_: SecurityException) {
        onRequestReminders()
    }
}
