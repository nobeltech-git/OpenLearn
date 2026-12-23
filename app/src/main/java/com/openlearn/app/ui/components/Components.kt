package com.openlearn.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.openlearn.app.ui.icons.AppIcons
import com.openlearn.app.ui.theme.LocalBrand
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * App logo: a rounded green tile with an open white ring and a golden spark.
 * No emoji or bitmap assets are used.
 */
@Composable
fun BrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
    ringColor: Color = Color.White,
    circleColor: Color = MaterialTheme.colorScheme.primary,
    sparkColor: Color = Color.White,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val r = this.size.minDimension / 2f
        val corner = CornerRadius(r * 0.62f, r * 0.62f)
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(lerp(circleColor, Color.White, 0.18f), circleColor),
                startY = 0f,
                endY = h,
            ),
            cornerRadius = corner,
        )
        // Soft highlight in the top-left corner gives the tile a glassy look.
        drawRoundRect(
            color = Color.White.copy(alpha = 0.16f),
            topLeft = Offset(w * 0.12f, h * 0.1f),
            size = Size(w * 0.5f, h * 0.2f),
            cornerRadius = CornerRadius(r * 0.12f, r * 0.12f),
        )
        drawArc(
            color = ringColor,
            startAngle = 78f,
            sweepAngle = 300f,
            useCenter = false,
            topLeft = Offset(w * 0.5f - r * 0.44f, h * 0.5f - r * 0.44f),
            size = Size(r * 0.88f, r * 0.88f),
            style = Stroke(width = r * 0.19f, cap = StrokeCap.Round),
        )
        drawCircle(
            color = sparkColor,
            radius = r * 0.115f,
            center = Offset(w * 0.72f, h * 0.28f),
        )
    }
}

/**
 * Chunky 3D button: a coloured face sitting on a darker "lip". While pressed, the face sinks
 * into the lip with a spring animation. This is the main call-to-action across the app.
 */
@Composable
fun ChunkyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    shadowColor: Color = lerp(containerColor, Color.Black, 0.26f),
    height: Dp = 58.dp,
    horizontalPadding: Dp = 20.dp,
    textStyle: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.titleMedium,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val active = pressed && enabled
    val depth = 5.dp
    val offsetY by animateDpAsState(
        targetValue = if (active) depth else 0.dp,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 1100f),
        label = "chunkyOffset",
    )
    val pressScale by animateFloatAsState(
        targetValue = if (active) 0.985f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 900f),
        label = "chunkyScale",
    )
    val face = if (enabled) containerColor else MaterialTheme.colorScheme.surfaceContainerHighest
    val ink = if (enabled) contentColor else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
    val lip = if (enabled) shadowColor else MaterialTheme.colorScheme.outlineVariant
    val shape = RoundedCornerShape(18.dp)

    Box(modifier = modifier.height(height + depth)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = depth)
                .background(lip, shape),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .offset(y = offsetY)
                .scale(pressScale)
                .clip(shape)
                .background(face)
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = {
                        com.openlearn.app.audio.SoundFx.playClick()
                        onClick()
                    },
                )
                .padding(horizontal = horizontalPadding),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = ink,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = textStyle,
                    fontWeight = FontWeight.ExtraBold,
                    color = ink,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (trailingIcon != null) {
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = trailingIcon,
                        contentDescription = null,
                        tint = ink,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

/** Round, flat-looking card with a soft bottom lip, used for grouped content. */
@Composable
fun PlayCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(24.dp),
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    borderColor: Color = LocalBrand.current.cardBorder,
    lipColor: Color = LocalBrand.current.lip,
    lip: Dp = 4.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = lip)
                .background(lipColor, shape),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = lip)
                .clip(shape)
                .background(containerColor)
                .then(
                    if (borderColor != Color.Transparent) Modifier.border(1.5.dp, borderColor, shape) else Modifier,
                )
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(contentPadding),
        ) {
            CompositionLocalProvider(LocalContentColor provides contentColor) {
                content()
            }
        }
    }
}

/** Rounded progress bar that animates its fill with a spring and a glossy highlight. */
@Composable
fun AnimatedProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    height: Dp = 16.dp,
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 110f),
        label = "progressFill",
    )
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
    ) {
        val h = size.height
        val radius = CornerRadius(h / 2f, h / 2f)
        drawRoundRect(color = trackColor, cornerRadius = radius)
        if (animated > 0.001f) {
            val fillWidth = (size.width * animated).coerceAtLeast(h)
            drawRoundRect(color = color, size = Size(fillWidth, h), cornerRadius = radius)
            val glossInset = h * 0.28f
            if (fillWidth > h * 1.2f) {
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.28f),
                    topLeft = Offset(h * 0.35f, h * 0.2f),
                    size = Size(fillWidth - h * 0.7f, h * 0.24f),
                    cornerRadius = CornerRadius(h * 0.12f, h * 0.12f),
                )
            }
        }
    }
}

/** Small labelled icon chip with a soft 3D lip. The value rolls when it changes. */
@Composable
fun StatPill(
    icon: ImageVector,
    value: String,
    modifier: Modifier = Modifier,
    iconColor: Color = LocalBrand.current.orange,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    borderColor: Color = LocalBrand.current.cardBorder,
    lipColor: Color = LocalBrand.current.lip,
    compact: Boolean = false,
) {
    val shape = RoundedCornerShape(16.dp)
    val lip = if (compact) 3.dp else 4.dp
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = lip)
                .background(lipColor, shape),
        )
        Row(
            modifier = Modifier
                .padding(bottom = lip)
                .clip(shape)
                .background(containerColor)
                .border(1.5.dp, borderColor, shape)
                .padding(horizontal = if (compact) 10.dp else 13.dp, vertical = if (compact) 7.dp else 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(if (compact) 18.dp else 22.dp),
            )
            Spacer(Modifier.width(6.dp))
            AnimatedContent(
                targetState = value,
                transitionSpec = {
                    if (targetState.length >= initialState.length) {
                        (slideInVertically { -it } + fadeIn(tween(160))) togetherWith
                            (slideOutVertically { it } + fadeOut(tween(120)))
                    } else {
                        (slideInVertically { it } + fadeIn(tween(160))) togetherWith
                            (slideOutVertically { -it } + fadeOut(tween(120)))
                    }
                },
                label = "statValue",
            ) { text ->
                Text(
                    text = text,
                    style = if (compact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = contentColor,
                    maxLines = 1,
                )
            }
        }
    }
}

/** Chunky circular icon button (close, speaker, back...) with the same press-down effect. */
@Composable
fun CircleIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    borderColor: Color = LocalBrand.current.cardBorder,
    lipColor: Color = LocalBrand.current.lip,
    size: Dp = 46.dp,
    lip: Dp = 3.dp,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val active = pressed && enabled
    val offsetY by animateDpAsState(
        targetValue = if (active) lip else 0.dp,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 1200f),
        label = "circlePress",
    )
    val ink = if (enabled) contentColor else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
    Box(modifier = modifier.size(size).clickable(
        interactionSource = interaction,
        indication = null,
        enabled = enabled,
        role = Role.Button,
        onClick = onClick,
    )) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = lip)
                .background(lipColor, CircleShape),
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(bottom = lip)
                .offset(y = offsetY)
                .clip(CircleShape)
                .background(containerColor)
                .then(if (borderColor != Color.Transparent) Modifier.border(1.5.dp, borderColor, CircleShape) else Modifier),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = ink,
                modifier = Modifier.size(size * 0.5f),
            )
        }
    }
}

/** Rounded, tappable card with a springy press animation and a clear selected state. */
@Composable
fun SelectableCard(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    selectedContainerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    selectedContentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    borderColor: Color = LocalBrand.current.cardBorder,
    selectedBorderColor: Color = MaterialTheme.colorScheme.primary,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = when {
            !enabled -> 1f
            pressed -> 0.975f
            selected -> 1.012f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 600f),
        label = "selectableScale",
    )
    val shape = RoundedCornerShape(24.dp)
    val lip = 4.dp
    val lipColor = if (selected) selectedBorderColor.copy(alpha = 0.4f) else LocalBrand.current.lip
    Box(modifier = modifier.scale(scale)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = lip)
                .background(lipColor, shape),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = lip)
                .clip(shape)
                .background(if (selected) selectedContainerColor else containerColor)
                .border(
                    border = BorderStroke(
                        width = if (selected) 2.5.dp else 1.5.dp,
                        color = if (selected) selectedBorderColor else borderColor,
                    ),
                    shape = shape,
                )
                .clickable(
                    enabled = enabled,
                    interactionSource = interaction,
                    indication = null,
                    role = Role.RadioButton,
                    onClick = onClick,
                )
                .padding(contentPadding),
        ) {
            CompositionLocalProvider(
                LocalContentColor provides if (selected) selectedContentColor else contentColor,
            ) {
                content()
            }
        }
    }
}

/** Small rounded tile showing a language code such as EN, PL or RU. */
@Composable
fun CodeBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp,
    corner: Dp = 15.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(corner))
            .background(containerColor),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Black,
            color = contentColor,
            maxLines = 1,
        )
    }
}

@Composable
fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        trailing?.invoke()
    }
}

@Composable
fun InfoCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit,
) {
    PlayCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = containerColor,
        contentPadding = PaddingValues(18.dp),
        content = content,
    )
}

/** Round achievement / feature icon in a softly coloured circle. */
@Composable
fun IconBubble(
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp,
    iconSize: Dp = 24.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .background(containerColor, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(iconSize),
        )
    }
}

/** Simple centred badge with an icon and a short text, used for "current lesson" markers. */
@Composable
fun TinyBadge(
    text: String,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor,
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(icon, null, modifier = Modifier.size(13.dp), tint = contentColor)
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
            )
        }
    }
}

// ------------------------------------------------------------------ confetti

private data class ConfettiParticle(
    val x: Float,
    val delay: Float,
    val vx: Float,
    val vy: Float,
    val gravity: Float,
    val rotation: Float,
    val width: Float,
    val height: Float,
    val colorIndex: Int,
    val round: Boolean,
)

/**
 * One-shot confetti rain drawn on a Canvas. Used on the lesson-complete screen.
 * Particles are generated once with a fixed seed so the animation is deterministic.
 */
@Composable
fun Confetti(
    modifier: Modifier = Modifier,
    play: Boolean = true,
    particleCount: Int = 80,
) {
    val brand = LocalBrand.current
    val colors = remember(brand) {
        listOf(brand.green, brand.yellow, brand.sky, brand.rose, brand.violet, brand.orange)
    }
    val particles = remember(particleCount) {
        val random = Random(20261)
        List(particleCount) {
            ConfettiParticle(
                x = random.nextFloat(),
                delay = random.nextFloat() * 0.35f,
                vx = (random.nextFloat() - 0.5f) * 0.35f,
                vy = 0.45f + random.nextFloat() * 0.55f,
                gravity = 0.35f + random.nextFloat() * 0.45f,
                rotation = (random.nextFloat() - 0.5f) * 900f,
                width = 9f + random.nextFloat() * 8f,
                height = 5f + random.nextFloat() * 6f,
                colorIndex = random.nextInt(colors.size),
                round = random.nextBoolean(),
            )
        }
    }
    val progress = remember { Animatable(0f) }
    LaunchedEffect(play) {
        progress.snapTo(0f)
        if (play) {
            progress.animateTo(1f, animationSpec = tween(durationMillis = 2600, easing = FastOutSlowInEasing))
        }
    }
    Canvas(modifier = modifier.fillMaxSize()) {
        if (!play) return@Canvas
        val w = size.width
        val h = size.height
        for (p in particles) {
            val local = ((progress.value - p.delay) / (1f - p.delay)).coerceIn(0f, 1f)
            if (local <= 0f) continue
            val x = (p.x + p.vx * local) * w
            val y = (-0.08f + p.vy * local + p.gravity * local * local) * h
            val alpha = if (local < 0.75f) 1f else ((1f - local) / 0.25f).coerceIn(0f, 1f)
            val color = colors[p.colorIndex].copy(alpha = alpha)
            rotate(degrees = p.rotation * local, pivot = Offset(x, y)) {
                if (p.round) {
                    drawCircle(color = color, radius = p.height * 0.62f, center = Offset(x, y))
                } else {
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(x - p.width / 2f, y - p.height / 2f),
                        size = Size(p.width, p.height),
                        cornerRadius = CornerRadius(2.5f, 2.5f),
                    )
                }
            }
        }
    }
}

// ------------------------------------------------------------------ helpers

/** Icon representing a lesson kind. */
fun lessonKindIcon(kind: String): ImageVector = when (kind) {
    "review" -> AppIcons.Refresh
    "practice" -> AppIcons.Shuffle
    "listening" -> AppIcons.Headphones
    "translation" -> AppIcons.Translate
    "test" -> AppIcons.Trophy
    else -> AppIcons.Star
}

/** Small decorative wave used behind hero headers. */
@Composable
fun GradientBackdrop(
    modifier: Modifier = Modifier,
    topColor: Color = MaterialTheme.colorScheme.primaryContainer,
    bottomColor: Color = MaterialTheme.colorScheme.background,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(topColor, bottomColor), startY = 0f, endY = 620f)),
    ) {
        content()
    }
}
