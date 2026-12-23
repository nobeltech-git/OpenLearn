package com.openlearn.app.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.openlearn.app.i18n.Strings
import com.openlearn.app.model.Course
import com.openlearn.app.state.AppViewModel
import com.openlearn.app.state.CourseCatalog
import com.openlearn.app.state.CourseInfo
import com.openlearn.app.state.UiState
import com.openlearn.app.ui.components.ChunkyButton
import com.openlearn.app.ui.components.CodeBadge
import com.openlearn.app.ui.components.IconBubble
import com.openlearn.app.ui.components.InfoCard
import com.openlearn.app.ui.components.PlayCard
import com.openlearn.app.ui.components.SectionTitle
import com.openlearn.app.ui.components.SelectableCard
import com.openlearn.app.ui.components.TinyBadge
import com.openlearn.app.ui.icons.AppIcons
import com.openlearn.app.ui.theme.LocalBrand

private data class AchievementItem(
    val icon: ImageVector,
    val accent: Color,
    val bubble: Color,
    val title: String,
    val description: String,
    val unlocked: Boolean,
)

@Composable
private fun targetBadgeColors(code: String): Pair<Color, Color> {
    val b = LocalBrand.current
    return when (code) {
        "en" -> b.skySoft to b.onSkySoft
        "pl" -> b.roseSoft to b.onRoseSoft
        else -> b.violetSoft to b.onVioletSoft
    }
}

@Composable
fun ProfileScreen(
    state: UiState,
    course: Course,
    t: Strings,
    viewModel: AppViewModel,
    onRequestReminders: () -> Unit,
) {
    val brand = LocalBrand.current
    val progress = state.progress
    var showLevelDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    val level = course.levels.getOrNull(progress.levelIndex) ?: course.levels.first()
    val accuracy: Int = if (progress.totalAnswers > 0) {
        ((progress.correctAnswers.toFloat() / progress.totalAnswers) * 100f).toInt().coerceIn(0, 100)
    } else {
        0
    }
    val unitMastered = remember(course, progress.completed) {
        course.units.any { unit -> unit.lessons.isNotEmpty() && unit.lessons.all { it.id in progress.completed } }
    }
    val achievements = listOf(
        AchievementItem(AppIcons.School, brand.green, brand.greenSoft, t.achFirstTitle, t.achFirstDesc, progress.completed.isNotEmpty()),
        AchievementItem(AppIcons.Flame, brand.orange, brand.orangeSoft, t.achStreak3Title, t.achStreak3Desc, progress.streak >= 3),
        AchievementItem(AppIcons.Bolt, brand.yellowDark, brand.yellowSoft, t.achStreak7Title, t.achStreak7Desc, progress.streak >= 7),
        AchievementItem(AppIcons.Gem, brand.sky, brand.skySoft, t.achXpTitle, t.achXpDesc, progress.xp >= 500),
        AchievementItem(AppIcons.Book, brand.violet, brand.violetSoft, t.achLessonsTitle, t.achLessonsDesc, progress.completed.size >= 25),
        AchievementItem(AppIcons.Trophy, brand.rose, brand.roseSoft, t.achUnitTitle, t.achUnitDesc, unitMastered),
    )
    val unlockedCount = achievements.count { it.unlocked }

    val context = LocalContext.current
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            val ok = try {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(viewModel.exportProgressBackup().toByteArray(Charsets.UTF_8))
                }
                true
            } catch (_: Exception) {
                false
            }
            Toast.makeText(context, if (ok) t.backupDone else t.backupError, Toast.LENGTH_SHORT).show()
        }
    }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            val ok = try {
                val text = context.contentResolver.openInputStream(uri)?.use { input ->
                    input.readBytes().toString(Charsets.UTF_8)
                } ?: ""
                viewModel.importProgressBackup(text)
            } catch (_: Exception) {
                false
            }
            Toast.makeText(context, if (ok) t.backupDone else t.backupError, Toast.LENGTH_SHORT).show()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "profile_header") {
            Text(
                text = t.profileTitle,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        item(key = "profile_user") {
            PlayCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateItem(),
                shape = RoundedCornerShape(30.dp),
                containerColor = brand.greenSoft,
                contentColor = brand.onGreenSoft,
                borderColor = Color.Transparent,
                lipColor = brand.green.copy(alpha = 0.35f),
                contentPadding = PaddingValues(18.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(Color.White.copy(alpha = 0.55f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = AppIcons.Profile,
                            contentDescription = null,
                            tint = brand.green,
                            modifier = Modifier.size(38.dp),
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = t.learnerName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = brand.onGreenSoft,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${t.lessonsCount(progress.completed.size)} · ${t.streakDays(progress.streak)}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = brand.onGreenSoft.copy(alpha = 0.8f),
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.6f),
                        contentColor = brand.onGreenSoft,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = AppIcons.School,
                                contentDescription = null,
                                tint = brand.green,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "${level.code} · ${level.title}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.6f),
                        contentColor = brand.onGreenSoft,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = AppIcons.Flame,
                                contentDescription = null,
                                tint = brand.orange,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = progress.streak.toString(),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }
            }
        }

        item(key = "profile_stats") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ProfileStat(
                        icon = AppIcons.Bolt,
                        value = progress.xp.toString(),
                        label = t.totalXp,
                        iconColor = brand.yellowDark,
                        container = brand.yellowSoft,
                        content = brand.onYellowSoft,
                        modifier = Modifier.weight(1f),
                    )
                    ProfileStat(
                        icon = AppIcons.Book,
                        value = progress.completed.size.toString(),
                        label = t.lessonsDone,
                        iconColor = brand.violet,
                        container = brand.violetSoft,
                        content = brand.onVioletSoft,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ProfileStat(
                        icon = AppIcons.Target,
                        value = "$accuracy%",
                        label = t.accuracy,
                        iconColor = brand.sky,
                        container = brand.skySoft,
                        content = brand.onSkySoft,
                        modifier = Modifier.weight(1f),
                    )
                    ProfileStat(
                        icon = AppIcons.Gem,
                        value = progress.gems.toString(),
                        label = t.gemsShort,
                        iconColor = brand.rose,
                        container = brand.roseSoft,
                        content = brand.onRoseSoft,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        item(key = "profile_achievements") {
            Column {
                SectionTitle(
                    text = t.achievements,
                    trailing = { CountChip("$unlockedCount / ${achievements.size}") },
                )
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    achievements.forEach { achievement ->
                        AchievementRow(achievement)
                    }
                }
            }
        }

        item(key = "profile_settings") {
            Column {
                SectionTitle(text = t.settings)
                Spacer(Modifier.height(10.dp))
                InfoCard {
                    // ------------------------------------------------ language & course
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBubble(
                            icon = AppIcons.Globe,
                            containerColor = brand.skySoft,
                            contentColor = brand.sky,
                            size = 42.dp,
                            iconSize = 22.dp,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = t.courseSetting,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = t.courseSettingDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Pill(
                            text = t.languageRussian,
                            selected = state.language == "ru",
                            onClick = { viewModel.setLanguage("ru") },
                            modifier = Modifier.weight(1f),
                        )
                        Pill(
                            text = t.languagePolish,
                            selected = state.language == "pl",
                            onClick = { viewModel.setLanguage("pl") },
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = t.chooseCourseSetting,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = t.chooseCourseSettingDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        CourseCatalog.courses.forEach { info ->
                            val current = course.id == info.id
                            CourseRow(
                                info = info,
                                current = current,
                                progressText = if (current) {
                                    t.unitProgressShort(progress.completed.size, course.totalLessons)
                                } else {
                                    t.lessonsCount(550)
                                },
                                t = t,
                                onClick = { if (!current) viewModel.switchCourse(info.id) },
                            )
                        }
                    }

                    SettingsDivider()

                    // ------------------------------------------------ reminders
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBubble(
                            icon = AppIcons.Bell,
                            containerColor = brand.yellowSoft,
                            contentColor = brand.onYellowSoft,
                            size = 42.dp,
                            iconSize = 22.dp,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = t.remindersSetting,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = t.remindersSettingDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Switch(
                            checked = state.remindersEnabled,
                            onCheckedChange = { checked ->
                                if (checked) onRequestReminders() else viewModel.disableReminders()
                            },
                        )
                    }

                    SettingsDivider()

                    // ------------------------------------------------ level
                    Surface(
                        onClick = { showLevelDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconBubble(
                                icon = AppIcons.School,
                                containerColor = brand.violetSoft,
                                contentColor = brand.violet,
                                size = 42.dp,
                                iconSize = 22.dp,
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = t.learningLevel,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                Text(
                                    text = t.learningLevelDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            TinyBadge(
                                text = level.code,
                                containerColor = brand.violetSoft,
                                contentColor = brand.onVioletSoft,
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = AppIcons.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }

                    SettingsDivider()

                    // ------------------------------------------------ daily goal
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBubble(
                            icon = AppIcons.Target,
                            containerColor = brand.greenSoft,
                            contentColor = brand.green,
                            size = 42.dp,
                            iconSize = 22.dp,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = t.dailyGoalSetting,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "${t.goalName(progress.dailyGoal)} · ${t.goalMinutes(progress.dailyGoal)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    val goalRows = listOf(listOf(10, 20), listOf(30, 50))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        goalRows.forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                row.forEach { goal ->
                                    Pill(
                                        text = "$goal XP",
                                        selected = progress.dailyGoal == goal,
                                        onClick = { viewModel.setDailyGoal(goal) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }

                    SettingsDivider()

                    // ------------------------------------------------ reset
                    Surface(
                        onClick = { showResetDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconBubble(
                                icon = AppIcons.Trash,
                                containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.16f),
                                contentColor = MaterialTheme.colorScheme.error,
                                size = 42.dp,
                                iconSize = 21.dp,
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = t.resetProgress,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                imageVector = AppIcons.ChevronRight,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }
        }

        item(key = "profile_shop") {
            Column {
                SectionTitle(text = t.shopTitle)
                Spacer(Modifier.height(10.dp))
                PlayCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    contentPadding = PaddingValues(16.dp),
                ) {
                    Text(
                        text = t.shopDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${progress.xp} XP",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(12.dp))
                    val shopItems = listOf(
                        ShopItem(
                            icon = AppIcons.Heart,
                            title = t.shopInfinity,
                            desc = t.shopInfinityDesc,
                            cost = 1000,
                            owned = progress.infinityHearts,
                            featured = true,
                            onBuy = { viewModel.buyInfinityHearts() },
                        ),
                        ShopItem(
                            icon = AppIcons.Heart,
                            title = t.shopHeartsRefill,
                            desc = t.shopHeartsRefillDesc,
                            cost = 100,
                            owned = false,
                            onBuy = { viewModel.buyHeartRefill() },
                        ),
                        ShopItem(
                            icon = AppIcons.Gem,
                            title = t.shopGems,
                            desc = t.shopGemsDesc,
                            cost = 300,
                            owned = false,
                            onBuy = { viewModel.buyGems(500, 300) },
                        ),
                        ShopItem(
                            icon = AppIcons.Flame,
                            title = t.shopStreak,
                            desc = t.shopStreakDesc,
                            cost = 250,
                            owned = false,
                            onBuy = { viewModel.buyStreakDay() },
                        ),
                        ShopItem(
                            icon = AppIcons.Trash,
                            title = t.shopClearMistakes,
                            desc = t.shopClearMistakesDesc,
                            cost = 150,
                            owned = false,
                            onBuy = { viewModel.buyClearMistakes() },
                        ),
                        ShopItem(
                            icon = AppIcons.CheckCircle,
                            title = t.shopUnlock,
                            desc = t.shopUnlockDesc,
                            cost = 400,
                            owned = false,
                            onBuy = { viewModel.buyUnlockNext(5, 400) },
                        ),
                    )
                    shopItems.forEachIndexed { index, item ->
                        ShopRow(
                            item = item,
                            xp = progress.xp,
                            t = t,
                            onBuy = {
                                val ok = item.onBuy()
                                if (ok) {
                                    com.openlearn.app.audio.SoundFx.playCorrect(3)
                                }
                                Toast.makeText(
                                    context,
                                    if (ok) t.shopBought else t.shopNotEnough,
                                    Toast.LENGTH_SHORT,
                                ).show()
                            },
                        )
                        if (index != shopItems.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 10.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                            )
                        }
                    }
                }
            }
        }

        item(key = "profile_backup") {
            Column {
                SectionTitle(text = t.backupTitle)
                Spacer(Modifier.height(10.dp))
                PlayCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    contentPadding = PaddingValues(16.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBubble(
                            icon = AppIcons.Refresh,
                            containerColor = brand.greenSoft,
                            contentColor = brand.green,
                            size = 42.dp,
                            iconSize = 22.dp,
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = t.backupDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    ChunkyButton(
                        text = t.backupExport,
                        icon = AppIcons.Star,
                        onClick = { exportLauncher.launch("openlearn-progress.json") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    ChunkyButton(
                        text = t.backupImport,
                        icon = AppIcons.Refresh,
                        onClick = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        shadowColor = brand.lip,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        item(key = "profile_about") {
            PlayCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(30.dp),
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                borderColor = Color.Transparent,
                lipColor = brand.lip,
                contentPadding = PaddingValues(20.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    DebugLogo(
                        state = state,
                        t = t,
                        viewModel = viewModel,
                        onRequestReminders = onRequestReminders,
                        size = 54.dp,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = t.appName,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        letterSpacing = 1.5.sp,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = t.aboutTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = t.aboutText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = t.versionLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }

    if (showLevelDialog) {
        ChooseLevelDialog(
            course = course,
            currentIndex = progress.levelIndex,
            currentStart = course.levelStartPosition(progress.levelIndex),
            t = t,
            onDismiss = { showLevelDialog = false },
            onSelect = { index ->
                viewModel.studyLevel(index)
                showLevelDialog = false
            },
        )
    }

    if (showResetDialog) {
        ResetProgressDialog(
            t = t,
            onDismiss = { showResetDialog = false },
            onConfirm = {
                showResetDialog = false
                viewModel.resetProgress()
            },
        )
    }
}

private data class ShopItem(
    val icon: ImageVector,
    val title: String,
    val desc: String,
    val cost: Int,
    val owned: Boolean,
    val featured: Boolean = false,
    val onBuy: () -> Boolean,
)

@Composable
private fun ShopRow(
    item: ShopItem,
    xp: Int,
    t: Strings,
    onBuy: () -> Unit,
) {
    val brand = LocalBrand.current
    val canAfford = xp >= item.cost && !item.owned
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconBubble(
            icon = item.icon,
            containerColor = if (item.featured) {
                MaterialTheme.colorScheme.inverseSurface
            } else {
                brand.roseSoft
            },
            contentColor = if (item.featured) {
                MaterialTheme.colorScheme.inverseOnSurface
            } else {
                brand.rose
            },
            size = 44.dp,
            iconSize = 22.dp,
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = item.desc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(8.dp))
        Surface(
            onClick = { if (canAfford) onBuy() },
            shape = CircleShape,
            color = when {
                item.owned -> MaterialTheme.colorScheme.surfaceContainerHighest
                canAfford -> MaterialTheme.colorScheme.inverseSurface
                else -> MaterialTheme.colorScheme.surfaceContainerHighest
            },
            contentColor = when {
                item.owned -> MaterialTheme.colorScheme.onSurfaceVariant
                canAfford -> MaterialTheme.colorScheme.inverseOnSurface
                else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            },
        ) {
            Text(
                text = if (item.owned) t.shopOwned else "${item.cost} XP",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Black,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            )
        }
    }
}

@Composable
private fun CourseRow(
    info: CourseInfo,
    current: Boolean,
    progressText: String,
    t: Strings,
    onClick: () -> Unit,
) {
    val (container, content) = targetBadgeColors(info.target)
    SelectableCard(
        selected = current,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(12.dp),
        content = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CodeBadge(
                    text = CourseCatalog.code(info.target),
                    containerColor = container,
                    contentColor = content,
                    size = 42.dp,
                    corner = 14.dp,
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = t.courseProfileLabel(info.id),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = LocalContentColor.current,
                        maxLines = 2,
                    )
                    Text(
                        text = progressText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = LocalContentColor.current.copy(alpha = 0.7f),
                    )
                }
                if (current) {
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = AppIcons.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        },
    )
}

@Composable
private fun ProfileStat(
    icon: ImageVector,
    value: String,
    label: String,
    iconColor: Color,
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
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(Color.White.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = content.copy(alpha = 0.78f),
                    maxLines = 2,
                )
            }
        }
    }
}

@Composable
private fun AchievementRow(achievement: AchievementItem) {
    val unlocked = achievement.unlocked
    val brand = LocalBrand.current
    PlayCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        containerColor = if (unlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceContainerLow,
        borderColor = if (unlocked) brand.cardBorder else Color.Transparent,
        lipColor = if (unlocked) achievement.accent.copy(alpha = 0.32f) else brand.lip.copy(alpha = 0.6f),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.alpha(if (unlocked) 1f else 0.45f)) {
                IconBubble(
                    icon = achievement.icon,
                    containerColor = if (unlocked) achievement.bubble else MaterialTheme.colorScheme.surfaceContainerHighest,
                    contentColor = if (unlocked) achievement.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                    size = 46.dp,
                    iconSize = 23.dp,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = achievement.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (unlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                )
                Text(
                    text = achievement.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (unlocked) 0.9f else 0.6f),
                )
            }
            Spacer(Modifier.width(8.dp))
            if (unlocked) {
                IconBubble(
                    icon = AppIcons.Check,
                    containerColor = brand.green,
                    contentColor = Color.White,
                    size = 28.dp,
                    iconSize = 18.dp,
                )
            } else {
                Icon(
                    imageVector = AppIcons.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = 14.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
    )
}

@Composable
private fun Pill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val brand = LocalBrand.current
    Surface(
        onClick = onClick,
        modifier = modifier.height(46.dp),
        shape = CircleShape,
        color = if (selected) brand.green else MaterialTheme.colorScheme.surfaceContainerHighest,
        contentColor = if (selected) brand.onGreen else MaterialTheme.colorScheme.onSurfaceVariant,
        shadowElevation = 0.dp,
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                textAlign = TextAlign.Center,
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

@Composable
private fun ChooseLevelDialog(
    course: Course,
    currentIndex: Int,
    currentStart: Int,
    t: Strings,
    onDismiss: () -> Unit,
    onSelect: (Int) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = t.chooseLevelTitle,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
            )
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    text = t.chooseLevelHint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(14.dp))
                course.levels.forEachIndexed { index, lv ->
                    val selected = index == currentIndex
                    SelectableCard(
                        selected = selected,
                        onClick = { onSelect(index) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        contentPadding = PaddingValues(12.dp),
                        content = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CodeBadge(
                                    text = lv.code,
                                    containerColor = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.secondaryContainer
                                    },
                                    contentColor = if (selected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    },
                                    size = 42.dp,
                                    corner = 14.dp,
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = lv.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = LocalContentColor.current,
                                    )
                                    Text(
                                        text = lv.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = LocalContentColor.current.copy(alpha = 0.72f),
                                    )
                                    if (index == currentIndex) {
                                        Text(
                                            text = t.lessonsCount(course.totalLessons - currentStart),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
                            }
                        },
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(t.close, fontWeight = FontWeight.ExtraBold)
            }
        },
        shape = RoundedCornerShape(32.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    )
}

@Composable
private fun ResetProgressDialog(
    t: Strings,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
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
                        icon = AppIcons.Trash,
                        containerColor = brand.redSoft,
                        contentColor = brand.red,
                        size = 68.dp,
                        iconSize = 32.dp,
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = t.resetTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = t.resetText,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(20.dp))
                    ChunkyButton(
                        text = t.resetConfirm,
                        icon = AppIcons.Trash,
                        onClick = onConfirm,
                        containerColor = brand.red,
                        contentColor = Color.White,
                        shadowColor = brand.redDark,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(6.dp))
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = t.cancel,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
