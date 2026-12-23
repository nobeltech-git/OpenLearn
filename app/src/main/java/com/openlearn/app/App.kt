package com.openlearn.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.openlearn.app.i18n.Strings
import com.openlearn.app.model.Course
import com.openlearn.app.state.AppViewModel
import com.openlearn.app.state.Tab
import com.openlearn.app.state.UiState
import com.openlearn.app.ui.components.BrandMark
import com.openlearn.app.ui.components.ChunkyButton
import com.openlearn.app.ui.components.IconBubble
import com.openlearn.app.ui.components.PlayCard
import com.openlearn.app.ui.icons.AppIcons
import com.openlearn.app.ui.screens.HomeScreen
import com.openlearn.app.ui.screens.LessonScreen
import com.openlearn.app.ui.screens.OnboardingScreen
import com.openlearn.app.ui.screens.PracticeScreen
import com.openlearn.app.ui.screens.ShopScreen
import com.openlearn.app.ui.screens.ProfileScreen
import com.openlearn.app.ui.theme.LocalBrand
import com.openlearn.app.ui.theme.OpenLearnTheme
import kotlinx.coroutines.delay

@Composable
fun OpenLearnApp(viewModel: AppViewModel) {
    OpenLearnTheme {
        val state by viewModel.state.collectAsState()
        val t = remember(state.language) { Strings(state.language) }
        val course = state.course
        val context = LocalContext.current

        // Android 13+ needs a runtime permission before any reminder can be posted.
        val permissionLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission(),
        ) { granted ->
            viewModel.onReminderPermissionResult(granted)
        }
        val requestReminders: () -> Unit = remember(context, permissionLauncher) {
            {
                val needsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                    PackageManager.PERMISSION_GRANTED
                if (needsPermission) {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    viewModel.onReminderPermissionResult(true)
                }
            }
        }

        LaunchedEffect(Unit) {
            while (true) {
                delay(30_000)
                viewModel.refreshHearts()
            }
        }

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            when {
                state.loadError -> LoadErrorScreen(t, onRetry = viewModel::retryLoad)
                !state.loaded || course == null -> SplashScreen(t)
                state.lesson != null -> LessonScreen(
                    state = state,
                    course = course,
                    t = t,
                    viewModel = viewModel,
                )
                !state.onboarded -> OnboardingScreen(
                    state = state,
                    course = course,
                    t = t,
                    viewModel = viewModel,
                )
                else -> MainShell(
                    state = state,
                    course = course,
                    t = t,
                    viewModel = viewModel,
                    onRequestReminders = requestReminders,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SplashScreen(t: Strings) {
    val brand = LocalBrand.current
    val pop = remember { Animatable(0.55f) }
    val fade = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        pop.animateTo(1f, animationSpec = spring(dampingRatio = 0.42f, stiffness = 220f))
    }
    LaunchedEffect(Unit) {
        fade.animateTo(1f, animationSpec = tween(500))
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF000000),
                        Color(0xFF1C1C1C),
                    ),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(32.dp),
        ) {
            BrandMark(
                modifier = Modifier.scale(pop.value),
                size = 112.dp,
                circleColor = Color.White,
                ringColor = Color.Black,
                sparkColor = Color.Black,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = t.appName,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White.copy(alpha = 0.85f),
                letterSpacing = 2.sp,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = t.tagline,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.92f),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(34.dp))
            LoadingIndicator(
                modifier = Modifier.size(44.dp),
                color = Color.White,
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = t.loading,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.88f),
            )
        }
    }
}

@Composable
private fun LoadErrorScreen(t: Strings, onRetry: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            BrandMark(size = 84.dp)
            Spacer(Modifier.height(22.dp))
            Text(
                text = t.loadErrorTitle,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = t.loadErrorText,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(24.dp))
            ChunkyButton(
                text = t.retry,
                icon = AppIcons.Refresh,
                onClick = onRetry,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

private data class NavEntry(val tab: Tab, val icon: ImageVector)

@Composable
private fun MainShell(
    state: UiState,
    course: Course,
    t: Strings,
    viewModel: AppViewModel,
    onRequestReminders: () -> Unit,
) {
    val entries = listOf(
        NavEntry(Tab.HOME, AppIcons.Home),
        NavEntry(Tab.PRACTICE, AppIcons.Practice),
        NavEntry(Tab.SHOP, AppIcons.Bag),
        NavEntry(Tab.PROFILE, AppIcons.Profile),
    )
    BackHandler(enabled = state.tab != Tab.HOME) { viewModel.selectTab(Tab.HOME) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            BottomNav(
                current = state.tab,
                entries = entries,
                t = t,
                onSelect = viewModel::selectTab,
            )
        },
    ) { innerPadding ->
        AnimatedContent(
            targetState = state.tab,
            transitionSpec = {
                fadeIn(tween(220)) togetherWith fadeOut(tween(140))
            },
            label = "mainTab",
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) { tab ->
            when (tab) {
                Tab.HOME -> HomeScreen(
                    state = state,
                    course = course,
                    t = t,
                    viewModel = viewModel,
                    onRequestReminders = onRequestReminders,
                )
                Tab.PRACTICE -> PracticeScreen(
                    state = state,
                    course = course,
                    t = t,
                    viewModel = viewModel,
                )
                Tab.SHOP -> ShopScreen(
                    state = state,
                    course = course,
                    t = t,
                    viewModel = viewModel,
                )
                Tab.PROFILE -> ProfileScreen(
                    state = state,
                    course = course,
                    t = t,
                    viewModel = viewModel,
                    onRequestReminders = onRequestReminders,
                )
            }
        }
    }

    if (state.showReminderPrompt) {
        ReminderPromptDialog(
            t = t,
            onEnable = onRequestReminders,
            onDismiss = viewModel::dismissReminderPrompt,
        )
    }
}

@Composable
private fun BottomNav(
    current: Tab,
    entries: List<NavEntry>,
    t: Strings,
    onSelect: (Tab) -> Unit,
) {
    val brand = LocalBrand.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, brand.navBorder),
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            entries.forEach { entry ->
                val selected = current == entry.tab
                val label = when (entry.tab) {
                    Tab.HOME -> t.navLearn
                    Tab.PRACTICE -> t.navPractice
                    Tab.SHOP -> t.navShop
                    Tab.PROFILE -> t.navProfile
                }
                val pill by animateColorAsState(
                    targetValue = if (selected) brand.greenSoft else Color.Transparent,
                    animationSpec = tween(220),
                    label = "navPill",
                )
                val iconScale by animateFloatAsState(
                    targetValue = if (selected) 1.14f else 1f,
                    animationSpec = spring(dampingRatio = 0.42f, stiffness = 420f),
                    label = "navScale",
                )
                val lift by animateDpAsState(
                    targetValue = if (selected) (-1).dp else 0.dp,
                    animationSpec = spring(dampingRatio = 0.5f, stiffness = 500f),
                    label = "navLift",
                )
                val tint by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = tween(200),
                    label = "navTint",
                )
                val interaction = remember { MutableInteractionSource() }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(
                            interactionSource = interaction,
                            indication = null,
                            role = Role.Tab,
                            onClick = { onSelect(entry.tab) },
                        )
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(pill)
                            .padding(horizontal = if (selected) 18.dp else 10.dp, vertical = 5.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = entry.icon,
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier
                                .size(25.dp)
                                .offset(y = lift)
                                .scale(iconScale),
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                        color = tint,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

@Composable
private fun ReminderPromptDialog(
    t: Strings,
    onEnable: () -> Unit,
    onDismiss: () -> Unit,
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
                        icon = AppIcons.Bell,
                        containerColor = brand.yellowSoft,
                        contentColor = brand.onYellowSoft,
                        size = 76.dp,
                        iconSize = 38.dp,
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = t.reminderPromptTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = t.reminderPromptText,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(20.dp))
                    ChunkyButton(
                        text = t.reminderEnable,
                        icon = AppIcons.Bell,
                        onClick = onEnable,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(6.dp))
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = t.reminderNotNow,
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
