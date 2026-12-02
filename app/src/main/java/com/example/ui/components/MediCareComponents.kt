package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

fun formatInr(amount: Int): String {
    val nf = NumberFormat.getNumberInstance(Locale("en", "IN"))
    return "₹${nf.format(amount)}"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediCareTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    onMenuClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                ambientColor = MediAqua.copy(alpha = 0.25f),
                spotColor = MediTeal.copy(alpha = 0.22f)
            )
    ) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            },
            navigationIcon = {
                when {
                    onBack != null -> {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("top_bar_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Navigate back"
                            )
                        }
                    }
                    onMenuClick != null -> {
                        IconButton(
                            onClick = onMenuClick,
                            modifier = Modifier.testTag("top_bar_menu_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Open navigation menu"
                            )
                        }
                    }
                }
            },
            actions = actions,
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface,
                titleContentColor = MaterialTheme.colorScheme.onSurface
            )
        )
        GlowingAccentHairline(
            primaryColor = MaterialTheme.colorScheme.secondary,
            secondaryColor = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
fun MediCareCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    glowColor: Color? = null,
    pulseGlow: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // Automatically add selective ambient glow on accent/highlighted cards or explicit glowColor
    val effectiveGlowColor = glowColor ?: when (containerColor) {
        MediTealSoft, MediTealContainer -> MediAqua
        MediDangerBg -> MediDanger
        MediWarningBg, AdminGoldSoft -> MediWarning
        MediSuccessBg -> MediSuccess
        MediInfoBg, DocSurfaceTint -> MediInfo
        else -> null
    }
    val effectivePulse = pulseGlow || effectiveGlowColor != null

    val shape = RoundedCornerShape(18.dp)
    val shadowSpot = (effectiveGlowColor ?: MaterialTheme.colorScheme.primary).copy(alpha = 0.22f)
    val shadowAmbient = (effectiveGlowColor ?: MaterialTheme.colorScheme.secondary).copy(alpha = 0.16f)

    val motionModifier = modifier
        .perspective3DCardMotion(isPressed = isPressed)
        .surface3DBevelAndGlow(
            cornerRadius = 18.dp,
            glowColor = effectiveGlowColor,
            pulseGlow = effectivePulse,
            bevelBottomColor = (effectiveGlowColor ?: MaterialTheme.colorScheme.primary).copy(alpha = 0.11f)
        )
        .shadow(
            elevation = if (isPressed) 2.dp else 7.dp,
            shape = shape,
            ambientColor = shadowAmbient,
            spotColor = shadowSpot
        )

    val clickModifier = if (onClick != null) {
        motionModifier
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = (effectiveGlowColor ?: MaterialTheme.colorScheme.primary).copy(alpha = 0.22f)),
                onClick = onClick
            )
    } else motionModifier

    Card(
        modifier = clickModifier,
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    (effectiveGlowColor ?: MaterialTheme.colorScheme.primary).copy(alpha = 0.34f),
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
                    (effectiveGlowColor ?: MaterialTheme.colorScheme.secondary).copy(alpha = 0.26f)
                )
            )
        )
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun StatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    val showLiveDot = remember(text) {
        val u = text.uppercase()
        u.contains("LIVE") || u.contains("ACTIVE") || u.contains("CRITICAL") || u.contains("SERVING") || u.contains("ON DUTY")
    }
    val pillShape = RoundedCornerShape(50)

    Surface(
        modifier = modifier
            .shadow(
                elevation = if (showLiveDot) 5.dp else 2.dp,
                shape = pillShape,
                ambientColor = contentColor.copy(alpha = 0.35f),
                spotColor = contentColor.copy(alpha = 0.45f)
            ),
        color = containerColor,
        contentColor = contentColor,
        shape = pillShape,
        border = BorderStroke(0.9.dp, contentColor.copy(alpha = if (showLiveDot) 0.45f else 0.20f))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            if (showLiveDot) {
                PulsingGlowDot(color = contentColor, size = 6.dp)
                Spacer(modifier = Modifier.width(5.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(18.dp)
                    .shadow(
                        elevation = 6.dp,
                        shape = RoundedCornerShape(50),
                        spotColor = MediAqua,
                        ambientColor = MediAqua
                    )
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.verticalGradient(
                            listOf(MediAqua, MaterialTheme.colorScheme.primary)
                        )
                    )
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (actionLabel != null && onActionClick != null) {
            TextButton(
                onClick = onActionClick,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
fun DoctorAvatar(
    isFemale: Boolean,
    contentDescription: String,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val drawableId = if (isFemale) {
        R.drawable.img_doctor_female_1795682686867
    } else {
        R.drawable.img_doctor_male_1795682686374
    }
    Image(
        painter = painterResource(id = drawableId),
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 8.dp,
                shape = CircleShape,
                ambientColor = MediAqua.copy(alpha = 0.45f),
                spotColor = MediTeal.copy(alpha = 0.50f)
            )
            .clip(CircleShape)
            .border(
                width = 2.dp,
                brush = Brush.sweepGradient(listOf(MediAqua, MediTeal, MediInfo, MediAqua)),
                shape = CircleShape
            )
    )
}

@Composable
fun PatientAvatar(
    contentDescription: String,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(id = R.drawable.img_patient_avatar_1795682686994),
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 8.dp,
                shape = CircleShape,
                ambientColor = MediAqua.copy(alpha = 0.45f),
                spotColor = MediInfo.copy(alpha = 0.45f)
            )
            .clip(CircleShape)
            .border(
                width = 2.dp,
                brush = Brush.sweepGradient(listOf(MediAqua, MediInfo, MediTeal, MediAqua)),
                shape = CircleShape
            )
    )
}

@Composable
fun KeyValueRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    boldValue: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.45f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = valueColor,
            fontWeight = if (boldValue) FontWeight.SemiBold else FontWeight.Medium,
            modifier = Modifier.weight(0.55f)
        )
    }
}

@Composable
fun EmptyStateView(
    title: String,
    subtitle: String,
    icon: ImageVector = Icons.Outlined.Inbox,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val infinite = rememberInfiniteTransition(label = "empty_float")
    val floatY by infinite.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "empty_float_y"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .graphicsLayer { translationY = floatY }
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(MediAqua.copy(alpha = 0.34f), Color.Transparent),
                            radius = size.maxDimension * 0.9f
                        ),
                        radius = size.maxDimension * 0.9f
                    )
                }
                .shadow(8.dp, CircleShape, spotColor = MediAqua, ambientColor = MediTeal)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(MediTealSoft, MediTealContainer))),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MediTeal,
                modifier = Modifier.size(34.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onAction) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
fun ConfirmActionDialog(
    title: String,
    message: String,
    confirmLabel: String,
    isDestructive: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = if (isDestructive) {
                    ButtonDefaults.buttonColors(containerColor = MediDanger)
                } else {
                    ButtonDefaults.buttonColors()
                }
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun DeterministicQrCode(
    seedText: String,
    modifier: Modifier = Modifier,
    sizeDp: Dp = 148.dp
) {
    Surface(
        modifier = modifier
            .size(sizeDp)
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(14.dp),
                ambientColor = MediAqua.copy(alpha = 0.25f),
                spotColor = MediTeal.copy(alpha = 0.30f)
            ),
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.2.dp, MediAqua.copy(alpha = 0.45f))
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            val grid = 15
            val cell = size.width / grid
            val hash = seedText.hashCode()

            fun drawFinder(startCol: Int, startRow: Int) {
                drawRect(
                    color = MediNavy,
                    topLeft = Offset(startCol * cell, startRow * cell),
                    size = Size(cell * 4, cell * 4)
                )
                drawRect(
                    color = Color.White,
                    topLeft = Offset((startCol + 0.7f) * cell, (startRow + 0.7f) * cell),
                    size = Size(cell * 2.6f, cell * 2.6f)
                )
                drawRect(
                    color = MediTeal,
                    topLeft = Offset((startCol + 1.3f) * cell, (startRow + 1.3f) * cell),
                    size = Size(cell * 1.4f, cell * 1.4f)
                )
            }

            drawFinder(0, 0)
            drawFinder(grid - 4, 0)
            drawFinder(0, grid - 4)

            for (r in 0 until grid) {
                for (c in 0 until grid) {
                    val inFinder = (r < 5 && c < 5) || (r < 5 && c >= grid - 5) || (r >= grid - 5 && c < 5)
                    if (!inFinder) {
                        val bit = ((hash xor (r * 31 + c * 17)) and 3) == 0 || ((r + c) % 3 == 0 && (r * c + hash) % 2 == 0)
                        if (bit) {
                            drawRect(
                                color = MediNavy,
                                topLeft = Offset(c * cell, r * cell),
                                size = Size(cell * 0.88f, cell * 0.88f)
                            )
                        }
                    }
                }
            }
        }
    }
}
