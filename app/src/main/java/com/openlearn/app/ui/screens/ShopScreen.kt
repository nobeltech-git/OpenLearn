package com.openlearn.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.openlearn.app.audio.SoundFx
import com.openlearn.app.i18n.Strings
import com.openlearn.app.model.Course
import com.openlearn.app.state.AppViewModel
import com.openlearn.app.state.UiState
import com.openlearn.app.ui.components.IconBubble
import com.openlearn.app.ui.components.PlayCard
import com.openlearn.app.ui.icons.AppIcons
import com.openlearn.app.ui.theme.LocalBrand

/** Shop tab: spend XP on upgrades. Infinity Hearts (1000 XP) = unlimited lives forever. */
@Composable
fun ShopScreen(
    state: UiState,
    course: Course,
    t: Strings,
    viewModel: AppViewModel,
) {
    val brand = LocalBrand.current
    val progress = state.progress
    val context = LocalContext.current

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

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "shop_header") {
            Column {
                Text(
                    text = t.shopTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = t.shopDesc,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item(key = "shop_balance") {
            PlayCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateItem(),
                shape = RoundedCornerShape(28.dp),
                containerColor = MaterialTheme.colorScheme.inverseSurface,
                contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                borderColor = Color.Transparent,
                lipColor = brand.greenDark,
                contentPadding = PaddingValues(18.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBubble(
                        icon = AppIcons.Bag,
                        containerColor = Color.White.copy(alpha = 0.16f),
                        contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                        size = 56.dp,
                        iconSize = 28.dp,
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${progress.xp} XP",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.inverseOnSurface,
                        )
                        Text(
                            text = t.totalXp,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.75f),
                        )
                    }
                    Icon(
                        imageVector = AppIcons.Bolt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.7f),
                        modifier = Modifier.padding(4.dp),
                    )
                }
            }
        }

        item(key = "shop_items") {
            PlayCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateItem(),
                shape = RoundedCornerShape(26.dp),
                contentPadding = PaddingValues(16.dp),
            ) {
                shopItems.forEachIndexed { index, item ->
                    ShopRow(
                        item = item,
                        xp = progress.xp,
                        t = t,
                        onBuy = {
                            val ok = item.onBuy()
                            if (ok) SoundFx.playCorrect(3)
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

        if (progress.infinityHearts) {
            item(key = "shop_infinity_owned") {
                PlayCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem(),
                    shape = RoundedCornerShape(24.dp),
                    containerColor = MaterialTheme.colorScheme.inverseSurface,
                    contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                    borderColor = Color.Transparent,
                    lipColor = brand.greenDark,
                    contentPadding = PaddingValues(16.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBubble(
                            icon = AppIcons.Heart,
                            containerColor = Color.White.copy(alpha = 0.16f),
                            contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                            size = 42.dp,
                            iconSize = 21.dp,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = t.shopInfinity,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.inverseOnSurface,
                            )
                            Text(
                                text = t.shopInfinityDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.8f),
                            )
                        }
                    }
                }
            }
        }
    }
}
