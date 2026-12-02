package com.example.ui.components

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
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
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.MediAqua
import com.example.ui.theme.MediInfo
import com.example.ui.theme.MediTeal
import kotlinx.coroutines.launch

/**
 * Unified 3D depth-zoom & slide page transitions for every NavHost across all 4 panels.
 */
object MediCare3DNavTransitions {
    val enter: EnterTransition =
        fadeIn(animationSpec = tween(260, easing = FastOutSlowInEasing)) +
            scaleIn(
                initialScale = 0.93f,
                animationSpec = tween(300, easing = FastOutSlowInEasing)
            ) +
            slideInHorizontally(
                initialOffsetX = { fullWidth -> (fullWidth * 0.14f).toInt() },
                animationSpec = tween(300, easing = FastOutSlowInEasing)
            )

    val exit: ExitTransition =
        fadeOut(animationSpec = tween(220, easing = FastOutSlowInEasing)) +
            scaleOut(
                targetScale = 0.96f,
                animationSpec = tween(240, easing = FastOutSlowInEasing)
            ) +
            slideOutHorizontally(
                targetOffsetX = { fullWidth -> -(fullWidth * 0.08f).toInt() },
                animationSpec = tween(240, easing = FastOutSlowInEasing)
            )

    val popEnter: EnterTransition =
        fadeIn(animationSpec = tween(260, easing = FastOutSlowInEasing)) +
            scaleIn(
                initialScale = 0.96f,
                animationSpec = tween(280, easing = FastOutSlowInEasing)
            ) +
            slideInHorizontally(
                initialOffsetX = { fullWidth -> -(fullWidth * 0.12f).toInt() },
                animationSpec = tween(280, easing = FastOutSlowInEasing)
            )

    val popExit: ExitTransition =
        fadeOut(animationSpec = tween(220, easing = FastOutSlowInEasing)) +
            scaleOut(
                targetScale = 0.93f,
                animationSpec = tween(260, easing = FastOutSlowInEasing)
            ) +
            slideOutHorizontally(
                targetOffsetX = { fullWidth -> (fullWidth * 0.14f).toInt() },
                animationSpec = tween(260, easing = FastOutSlowInEasing)
            )
}

/**
 * Pointer-transparent ambient 3D glow layer placed at the root of each panel so EVERY page
 * has subtle, breathing, selectively glowing atmospheric accents at screen edges without ever
 * obscuring text or blocking touches.
 */
@Composable
fun MediCare3DAmbientShell(
    modifier: Modifier = Modifier,
    primaryGlow: Color = MediAqua,
    secondaryGlow: Color = MediInfo,
    content: @Composable BoxScope.() -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "ambient_3d_glow")
    val drift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_drift"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.07f,
        targetValue = 0.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    Box(modifier = modifier.fillMaxSize()) {
        content()
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft top-right ambient radial glow
            val topRightCenter = Offset(
                x = w * (0.90f - 0.08f * drift),
                y = h * (0.08f + 0.05f * drift)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryGlow.copy(alpha = pulse),
                        primaryGlow.copy(alpha = pulse * 0.35f),
                        Color.Transparent
                    ),
                    center = topRightCenter,
                    radius = w * 0.62f
                ),
                radius = w * 0.62f,
                center = topRightCenter
            )

            // Soft bottom-left ambient radial glow
            val bottomLeftCenter = Offset(
                x = w * (0.10f + 0.08f * drift),
                y = h * (0.88f - 0.06f * drift)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        secondaryGlow.copy(alpha = pulse * 0.85f),
                        secondaryGlow.copy(alpha = pulse * 0.25f),
                        Color.Transparent
                    ),
                    center = bottomLeftCenter,
                    radius = w * 0.56f
                ),
                radius = w * 0.56f,
                center = bottomLeftCenter
            )
        }
    }
}

/**
 * 3D perspective entrance + interactive touch-tilt modifier.
 * Gives cards a physical 3D tilt-in reveal and responsive press depth.
 */
fun Modifier.perspective3DCardMotion(
    isPressed: Boolean = false
): Modifier = composed {
    val density = LocalDensity.current.density
    val entranceProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            entranceProgress.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.78f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.972f else 1f,
        animationSpec = spring(
            dampingRatio = 0.65f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "card_3d_press_scale"
    )
    val pressTiltX by animateFloatAsState(
        targetValue = if (isPressed) 3.8f else 0f,
        animationSpec = spring(
            dampingRatio = 0.7f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "card_3d_press_tilt"
    )

    val p = entranceProgress.value
    val enterScale = 0.95f + 0.05f * p
    val enterRotX = (1f - p) * 7.5f
    val enterTransY = (1f - p) * 20f

    this.graphicsLayer {
        cameraDistance = 14f * density
        scaleX = enterScale * pressScale
        scaleY = enterScale * pressScale
        rotationX = enterRotX + pressTiltX
        translationY = enterTransY
        alpha = (0.35f + 0.65f * p).coerceIn(0f, 1f)
    }
}

/**
 * Draws a 3D specular top highlight rim + subtle bottom extruded 3D lip + optional pulsing glow ring.
 */
fun Modifier.surface3DBevelAndGlow(
    cornerRadius: Dp = 18.dp,
    glowColor: Color? = null,
    pulseGlow: Boolean = false,
    bevelBottomColor: Color = Color.Black.copy(alpha = 0.09f)
): Modifier = composed {
    val glowAlpha = if (glowColor != null && pulseGlow) {
        val infinite = rememberInfiniteTransition(label = "card_glow_pulse")
        infinite.animateFloat(
            initialValue = 0.20f,
            targetValue = 0.52f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "glow_alpha"
        ).value
    } else if (glowColor != null) {
        0.28f
    } else {
        0f
    }

    this
        .drawBehind {
            val cr = cornerRadius.toPx()
            // Soft outer glow bloom for highlighted / glowing surfaces
            if (glowColor != null && glowAlpha > 0f) {
                drawRoundRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            glowColor.copy(alpha = glowAlpha * 0.55f),
                            glowColor.copy(alpha = glowAlpha * 0.18f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.5f),
                        radius = maxOf(size.width, size.height) * 0.72f
                    ),
                    topLeft = Offset(-6.dp.toPx(), -4.dp.toPx()),
                    size = Size(size.width + 12.dp.toPx(), size.height + 10.dp.toPx()),
                    cornerRadius = CornerRadius(cr + 6.dp.toPx(), cr + 6.dp.toPx())
                )
            }
            // Subtle 3D extruded base plate beneath card
            drawRoundRect(
                color = bevelBottomColor,
                topLeft = Offset(1.dp.toPx(), 3.dp.toPx()),
                size = Size(size.width - 2.dp.toPx(), size.height),
                cornerRadius = CornerRadius(cr, cr)
            )
        }
        .drawWithContent {
            drawContent()
            val cr = cornerRadius.toPx()
            // Crisp 3D top glass specular highlight edge
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.52f),
                        Color.White.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = size.height * 0.35f
                ),
                cornerRadius = CornerRadius(cr, cr),
                style = Stroke(width = 1.25.dp.toPx())
            )
            // Optional glowing rim stroke
            if (glowColor != null && glowAlpha > 0f) {
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            glowColor.copy(alpha = glowAlpha),
                            Color.Transparent,
                            glowColor.copy(alpha = glowAlpha * 0.7f)
                        )
                    ),
                    cornerRadius = CornerRadius(cr, cr),
                    style = Stroke(width = 1.4.dp.toPx())
                )
            }
        }
}

/**
 * Diagonal animated glass light-sweep shimmer for hero banners & primary OPD token cards.
 */
fun Modifier.hero3DShimmerGlow(
    shimmerColor: Color = Color.White,
    glowAccent: Color = MediAqua
): Modifier = composed {
    val infinite = rememberInfiniteTransition(label = "hero_shimmer")
    val progress by infinite.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_sweep"
    )
    val orbPulse by infinite.animateFloat(
        initialValue = 0.18f,
        targetValue = 0.36f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hero_orb_pulse"
    )

    this.drawWithContent {
        drawContent()
        val w = size.width
        val h = size.height

        // Corner ambient glow orb inside hero card
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    glowAccent.copy(alpha = orbPulse),
                    Color.Transparent
                ),
                center = Offset(w * 0.88f, h * 0.22f),
                radius = w * 0.42f
            ),
            radius = w * 0.42f,
            center = Offset(w * 0.88f, h * 0.22f)
        )

        // Subtle moving diagonal specular glass sheen
        val sweepX = w * progress
        val bandWidth = w * 0.28f
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    shimmerColor.copy(alpha = 0.13f),
                    Color.Transparent
                ),
                start = Offset(sweepX - bandWidth, 0f),
                end = Offset(sweepX + bandWidth, h)
            )
        )
    }
}

/**
 * Animated luminous glowing bottom hairline for TopAppBars and NavigationBars.
 */
@Composable
fun GlowingAccentHairline(
    primaryColor: Color = MediAqua,
    secondaryColor: Color = MediTeal,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "hairline_glow")
    val shift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hairline_shift"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(2.dp)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        secondaryColor.copy(alpha = 0.15f + 0.25f * shift),
                        primaryColor.copy(alpha = 0.85f),
                        secondaryColor.copy(alpha = 0.45f + 0.35f * (1f - shift)),
                        primaryColor.copy(alpha = 0.20f)
                    )
                )
            )
    )
}

/**
 * Spring-animated 3D glowing icon container for active Bottom Navigation Bar items.
 */
@Composable
fun GlowingNavIcon(
    selected: Boolean,
    glowColor: Color = MediAqua,
    content: @Composable () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.14f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
        label = "nav_icon_scale"
    )
    val liftY by animateFloatAsState(
        targetValue = if (selected) -3f else 0f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "nav_icon_lift"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationY = liftY
            }
            .drawBehind {
                if (selected) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                glowColor.copy(alpha = 0.38f),
                                glowColor.copy(alpha = 0.12f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = size.maxDimension * 1.05f
                        ),
                        radius = size.maxDimension * 1.05f
                    )
                }
            }
    ) {
        content()
    }
}

/**
 * Tiny breathing live glow indicator dot for active badges and status pills.
 */
@Composable
fun PulsingGlowDot(
    color: Color,
    size: Dp = 7.dp
) {
    val infinite = rememberInfiniteTransition(label = "live_dot")
    val pulse by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot_pulse"
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(size * 1.7f)
    ) {
        Box(
            modifier = Modifier
                .size(size * (1.1f + 0.6f * pulse))
                .clip(CircleShape)
                .background(color.copy(alpha = 0.32f * (1.2f - pulse)))
        )
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(color)
        )
    }
}
