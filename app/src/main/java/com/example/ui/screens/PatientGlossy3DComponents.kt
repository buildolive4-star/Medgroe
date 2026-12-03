package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.PatientAvatar
import com.example.ui.components.perspective3DCardMotion
import kotlinx.coroutines.delay

// Patient Portal Glossy 3D Palette Tokens
val PatientNavy = Color(0xFF0E2954)
val PatientRoyalBlue = Color(0xFF1557C0)
val PatientDeepBlue = Color(0xFF0B3A92)
val PatientBlueBright = Color(0xFF1E88E5)
val PatientCyanGlow = Color(0xFF38BDF8)
val PatientEmerald = Color(0xFF0E8F64)
val PatientEmeraldBright = Color(0xFF16B970)
val PatientEmeraldDark = Color(0xFF065F46)
val PatientMintChip = Color(0xFFD9F7E9)
val PatientSkyTile = Color(0xFFE3F2FF)
val PatientLavenderTile = Color(0xFFF2E8FF)
val PatientPeachTile = Color(0xFFFFEFE0)
val PatientMintTile = Color(0xFFE0FAEE)
val PatientRoseTile = Color(0xFFFFE8EE)
val PatientGoldYellow = Color(0xFFFDE047)
val PatientVerifiedBlue = Color(0xFF1D74F5)

/**
 * Full-bleed Patient Portal Background Wallpaper (Image 1) with subtle animated ambient glow.
 */
@Composable
fun PatientPortalBackgroundShell(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "patient_bg_ambient")
    val glowPulse by infinite.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.18f,
        animationSpec = infiniteRepeatable(tween(4200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bg_glow_pulse"
    )

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_patient_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(PatientCyanGlow.copy(alpha = glowPulse), Color.Transparent),
                            center = Offset(size.width * 0.15f, size.height * 0.12f),
                            radius = size.width * 0.58f
                        ),
                        radius = size.width * 0.58f,
                        center = Offset(size.width * 0.15f, size.height * 0.12f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(PatientEmeraldBright.copy(alpha = glowPulse * 0.85f), Color.Transparent),
                            center = Offset(size.width * 0.88f, size.height * 0.82f),
                            radius = size.width * 0.52f
                        ),
                        radius = size.width * 0.52f,
                        center = Offset(size.width * 0.88f, size.height * 0.82f)
                    )
                }
        )
        content()
    }
}

/**
 * Glossy 3D white translucent surface card used across Patient Portal screens.
 */
@Composable
fun PatientGlassCard3D(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(22.dp),
    containerColor: Color = Color.White.copy(alpha = 0.93f),
    borderColor: Color = Color.White.copy(alpha = 0.92f),
    glowColor: Color = PatientCyanGlow.copy(alpha = 0.24f),
    elevation: Dp = 10.dp,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val cardMod = modifier
        .then(if (onClick != null) Modifier.perspective3DCardMotion() else Modifier)
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = glowColor,
            spotColor = PatientRoyalBlue.copy(alpha = 0.22f)
        )
        .clip(shape)
        .background(containerColor)
        .border(
            width = 1.2.dp,
            brush = Brush.linearGradient(
                listOf(borderColor, PatientCyanGlow.copy(alpha = 0.35f), Color.White.copy(alpha = 0.7f))
            ),
            shape = shape
        )
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)

    Column(
        modifier = cardMod.padding(contentPadding),
        content = content
    )
}

/**
 * Circular glossy 3D back/menu button matching Images 6, 7, 9.
 */
@Composable
fun PatientHeaderCircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.95f),
        shadowElevation = 6.dp,
        border = BorderStroke(1.2.dp, Color.White),
        modifier = modifier.size(44.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = PatientNavy,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

/**
 * Notification bell with red unread badge + circular bordered patient avatar.
 */
@Composable
fun PatientNotificationAndAvatar(
    unreadCount: Int,
    onOpenNotifications: () -> Unit,
    onOpenProfile: () -> Unit,
    showSwitchPortal: Boolean = false,
    onSwitchPortal: () -> Unit = {}
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (showSwitchPortal) {
            Surface(
                onClick = onSwitchPortal,
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.92f),
                shadowElevation = 5.dp,
                border = BorderStroke(1.dp, PatientCyanGlow.copy(alpha = 0.45f)),
                modifier = Modifier
                    .size(40.dp)
                    .testTag("patient_header_switch_portal_btn")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.SwapHoriz,
                        contentDescription = "Switch Hospital Portal",
                        tint = PatientRoyalBlue,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .size(42.dp)
                .clickable(onClick = onOpenNotifications)
                .testTag("dashboard_notifications_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Notifications,
                contentDescription = "Notifications",
                tint = PatientNavy,
                modifier = Modifier.size(26.dp)
            )
            if (unreadCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-2).dp, y = 2.dp)
                        .size(19.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEF4444))
                        .border(1.5.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (unreadCount > 9) "9+" else "$unreadCount",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .size(44.dp)
                .shadow(6.dp, CircleShape, spotColor = PatientEmerald.copy(alpha = 0.35f))
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(PatientEmeraldBright, PatientCyanGlow)))
                .padding(2.dp)
                .clickable(onClick = onOpenProfile)
                .testTag("dashboard_profile_avatar"),
            contentAlignment = Alignment.Center
        ) {
            PatientAvatar(
                contentDescription = "Patient profile",
                size = 40.dp
            )
        }
    }
}

/**
 * Glossy 3D Emerald Pill CTA Button with specular highlight & glow.
 */
@Composable
fun PatientGlossyGreenButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = Icons.AutoMirrored.Filled.ArrowForward,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    darkStyle: Boolean = false,
    height: Dp = 54.dp
) {
    val gradientColors = if (darkStyle) {
        listOf(Color(0xFF0A8F62), Color(0xFF066349), Color(0xFF044E3B))
    } else {
        listOf(Color(0xFF28D17C), Color(0xFF0FA968), Color(0xFF067B52))
    }
    Box(
        modifier = modifier
            .height(height)
            .shadow(
                elevation = if (enabled) 12.dp else 2.dp,
                shape = RoundedCornerShape(28.dp),
                ambientColor = PatientEmeraldBright.copy(alpha = 0.55f),
                spotColor = PatientEmerald.copy(alpha = 0.55f)
            )
            .clip(RoundedCornerShape(28.dp))
            .background(
                if (enabled) Brush.verticalGradient(gradientColors)
                else Brush.verticalGradient(listOf(Color(0xFF94A3B8), Color(0xFF64748B)))
            )
            .border(
                width = 1.4.dp,
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.65f), Color.White.copy(alpha = 0.12f))
                ),
                shape = RoundedCornerShape(28.dp)
            )
            .clickable(enabled = enabled && !isLoading, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        // Specular top sheen
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth(0.86f)
                .height(height * 0.42f)
                .padding(top = 2.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.30f), Color.Transparent)
                    )
                )
        )
        if (isLoading) {
            CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 2.2.dp,
                modifier = Modifier.size(22.dp)
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = if (height <= 46.dp) 12.dp else 18.dp)
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(if (height <= 46.dp) 18.dp else 20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = text,
                    color = Color.White,
                    fontSize = if (height <= 46.dp) 13.5.sp else 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
                if (trailingIcon != null) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = trailingIcon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(if (height <= 46.dp) 18.dp else 20.dp)
                    )
                }
            }
        }
    }
}

/**
 * 16:9 Auto-Sliding Hero Banner Carousel featuring Image 3 (Female Doctor),
 * Image 4 (Male Doctor), and Nano Banana 3D Heart Banner (Image 5)
 * with readable text & CTA overlaid cleanly on the LEFT side.
 */
@Composable
fun PatientPromo16x9Carousel(
    onBookAppointment: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenRecords: () -> Unit,
    modifier: Modifier = Modifier
) {
    data class PromoSlide(
        val drawableRes: Int,
        val headlineTop: String,
        val headlineAccent: String,
        val accentColor: Color,
        val subtitle: String,
        val ctaLabel: String,
        val onClick: () -> Unit
    )

    val slides = remember(onBookAppointment, onOpenQueue, onOpenRecords) {
        listOf(
            PromoSlide(
                drawableRes = R.drawable.img_banner_doctor_female,
                headlineTop = "Your Health",
                headlineAccent = "Our Priority",
                accentColor = Color(0xFF7BF1A8),
                subtitle = "Expert Care • Better Life",
                ctaLabel = "Book Appointment",
                onClick = onBookAppointment
            ),
            PromoSlide(
                drawableRes = R.drawable.img_banner_doctor_male,
                headlineTop = "Instant OPD",
                headlineAccent = "Live Queue",
                accentColor = PatientGoldYellow,
                subtitle = "15-Min Slots • Till 10 PM",
                ctaLabel = "Check Live Queue",
                onClick = onOpenQueue
            ),
            PromoSlide(
                drawableRes = R.drawable.img_health_heart_banner_3d,
                headlineTop = "Your Health",
                headlineAccent = "Our Priority",
                accentColor = PatientGoldYellow,
                subtitle = "Stay Healthy, Stay Happy",
                ctaLabel = "View Health Plan",
                onClick = onOpenRecords
            )
        )
    }

    val pagerState = rememberPagerState(pageCount = { slides.size })

    LaunchedEffect(pagerState) {
        while (true) {
            delay(4200)
            val next = (pagerState.currentPage + 1) % slides.size
            pagerState.animateScrollToPage(next)
        }
    }

    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .shadow(
                elevation = 14.dp,
                shape = shape,
                ambientColor = PatientRoyalBlue.copy(alpha = 0.42f),
                spotColor = PatientEmerald.copy(alpha = 0.35f)
            )
            .clip(shape)
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.85f), PatientCyanGlow.copy(alpha = 0.55f))
                ),
                shape = shape
            )
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val slide = slides[page]
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(onClick = slide.onClick)
            ) {
                Image(
                    painter = painterResource(id = slide.drawableRes),
                    contentDescription = "${slide.headlineTop} ${slide.headlineAccent}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Smooth left-side dark royal-blue readability gradient so left text always shines
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                0.0f to Color(0xDD072A75),
                                0.42f to Color(0xB80A3B94),
                                0.65f to Color(0x330A3B94),
                                1.0f to Color.Transparent
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .fillMaxWidth(0.62f)
                        .padding(start = 18.dp, top = 14.dp, bottom = 24.dp, end = 8.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = slide.headlineTop,
                        color = Color.White,
                        fontSize = 21.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                    Text(
                        text = slide.headlineAccent,
                        color = slide.accentColor,
                        fontSize = 22.sp,
                        lineHeight = 25.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = slide.subtitle,
                        color = Color.White.copy(alpha = 0.92f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        onClick = slide.onClick,
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White,
                        shadowElevation = 6.dp
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = slide.ctaLabel,
                                color = PatientNavy,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = PatientNavy,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }
        }

        // Glowing Pager Dots at Bottom-Left
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 18.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(slides.size) { index ->
                val isSelected = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .height(6.dp)
                        .width(if (isSelected) 18.dp else 6.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) Color.White else Color.White.copy(alpha = 0.45f)
                        )
                )
            }
        }
    }
}

/**
 * Glowing 3D Pastel Quick Action Tile matching Images 2 & 5.
 */
@Composable
fun PatientQuickActionTile3D(
    label: String,
    icon: ImageVector,
    tint: Color,
    gradientStart: Color,
    gradientEnd: Color,
    borderColor: Color,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .perspective3DCardMotion()
            .shadow(
                elevation = 8.dp,
                shape = shape,
                ambientColor = tint.copy(alpha = 0.28f),
                spotColor = tint.copy(alpha = 0.28f)
            )
            .clip(shape)
            .background(Brush.verticalGradient(listOf(gradientStart, gradientEnd)))
            .border(1.4.dp, borderColor, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 12.dp)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .shadow(4.dp, RoundedCornerShape(12.dp), spotColor = tint.copy(alpha = 0.35f))
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.85f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(23.dp)
            )
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = label,
            color = PatientNavy,
            fontSize = 11.sp,
            lineHeight = 13.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Royal Blue 3D Glowing Health Summary Card (Image 2):
 * Animated 98% Health Score circular gauge + 4 vitals + Nano Banana 3D glowing human-heart illustration.
 */
@Composable
fun PatientHealthSummaryBlueCard(
    healthScorePercent: Int = 98,
    onViewDetails: () -> Unit,
    modifier: Modifier = Modifier
) {
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }
    val animatedSweep by animateFloatAsState(
        targetValue = if (started) (healthScorePercent / 100f) * 265f else 0f,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "health_score_sweep"
    )
    val shape = RoundedCornerShape(24.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 14.dp,
                shape = shape,
                ambientColor = PatientRoyalBlue.copy(alpha = 0.55f),
                spotColor = PatientCyanGlow.copy(alpha = 0.45f)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF0A328B), Color(0xFF1557C0), Color(0xFF0C48B8))
                )
            )
            .border(
                width = 1.4.dp,
                brush = Brush.linearGradient(
                    listOf(PatientCyanGlow.copy(alpha = 0.7f), Color.White.copy(alpha = 0.3f))
                ),
                shape = shape
            )
            .clickable(onClick = onViewDetails)
    ) {
        // Holographic Glowing Human Body + Heart illustration on right edge
        Image(
            painter = painterResource(id = R.drawable.img_vitals_body_3d),
            contentDescription = "Health Vitals Visualization",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(104.dp)
                .height(176.dp)
                .padding(end = 2.dp)
        )
        // Left-to-right gradient mask blending illustration seamlessly into card background
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to Color(0xFF0A328B),
                        0.66f to Color(0xEA124DB2),
                        0.82f to Color(0x55124DB2),
                        1.0f to Color.Transparent
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(PatientEmeraldBright.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MonitorHeart,
                            contentDescription = null,
                            tint = Color(0xFF5EEAD4),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Health Summary",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "This Month",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowDown,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 68.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Animated Glowing Circular Arc Gauge
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier.size(84.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = 9.dp.toPx()
                            val inset = stroke / 2f
                            val arcSize = Size(size.width - stroke, size.height - stroke)
                            drawArc(
                                color = Color.White.copy(alpha = 0.18f),
                                startAngle = 135f,
                                sweepAngle = 270f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                            drawArc(
                                brush = Brush.sweepGradient(
                                    listOf(PatientCyanGlow, Color(0xFF4ADE80), Color(0xFF86EFAC))
                                ),
                                startAngle = 135f,
                                sweepAngle = animatedSweep,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                        }
                        Text(
                            text = "$healthScorePercent%",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Text(
                        text = "Health Score",
                        color = Color.White.copy(alpha = 0.88f),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // 2x2 Vitals Grid
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CompactVitalBlueCell(
                            icon = Icons.Filled.WaterDrop,
                            iconTint = Color(0xFFFF6B6B),
                            value = "118/76",
                            unit = "mmHg",
                            label = "Blood Pressure",
                            modifier = Modifier.weight(1f)
                        )
                        CompactVitalBlueCell(
                            icon = Icons.Filled.Favorite,
                            iconTint = Color(0xFFFF4D8D),
                            value = "72",
                            unit = "bpm",
                            label = "Heart Rate",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CompactVitalBlueCell(
                            icon = Icons.Filled.Thermostat,
                            iconTint = Color(0xFFFBBF24),
                            value = "98.4",
                            unit = "°F",
                            label = "Temperature",
                            modifier = Modifier.weight(1f)
                        )
                        CompactVitalBlueCell(
                            icon = Icons.Filled.Opacity,
                            iconTint = Color(0xFF38BDF8),
                            value = "104",
                            unit = "mg/dL",
                            label = "Blood Sugar",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactVitalBlueCell(
    icon: ImageVector,
    iconTint: Color,
    value: String,
    unit: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(16.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Column {
            Text(
                text = value,
                color = Color.White,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
            Text(
                text = "$unit\n$label",
                color = Color.White.copy(alpha = 0.78f),
                fontSize = 9.5.sp,
                lineHeight = 11.5.sp,
                maxLines = 2
            )
        }
    }
}

/**
 * 2x2 Pastel Sparkline Vitals Card matching Image 5 (BP, Heart Rate, Temp, Blood Sugar).
 */
@Composable
fun PatientVitalSparklineCard(
    value: String,
    unit: String,
    label: String,
    icon: ImageVector,
    accentColor: Color,
    tintBg: Color,
    sparklinePoints: List<Float>,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .shadow(8.dp, shape, ambientColor = accentColor.copy(alpha = 0.2f), spotColor = accentColor.copy(alpha = 0.22f))
            .clip(shape)
            .background(
                Brush.linearGradient(listOf(Color.White.copy(alpha = 0.96f), tintBg.copy(alpha = 0.85f)))
            )
            .border(1.2.dp, Color.White, shape)
            .padding(horizontal = 10.dp, vertical = 11.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.14f))
                    .border(1.dp, accentColor.copy(alpha = 0.25f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = value,
                        color = PatientNavy,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = unit,
                        color = PatientNavy.copy(alpha = 0.75f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
                Text(
                    text = label,
                    color = PatientNavy.copy(alpha = 0.65f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            // Custom Canvas Sparkline Curve
            Canvas(
                modifier = Modifier
                    .width(48.dp)
                    .height(26.dp)
            ) {
                if (sparklinePoints.size >= 2) {
                    val stepX = size.width / (sparklinePoints.size - 1)
                    val path = Path()
                    val fillPath = Path()
                    sparklinePoints.forEachIndexed { idx, v ->
                        val x = idx * stepX
                        val y = size.height * (1f - v.coerceIn(0.08f, 0.94f))
                        if (idx == 0) {
                            path.moveTo(x, y)
                            fillPath.moveTo(x, size.height)
                            fillPath.lineTo(x, y)
                        } else {
                            val prevX = (idx - 1) * stepX
                            val prevY = size.height * (1f - sparklinePoints[idx - 1].coerceIn(0.08f, 0.94f))
                            val midX = (prevX + x) / 2f
                            path.cubicTo(midX, prevY, midX, y, x, y)
                            fillPath.cubicTo(midX, prevY, midX, y, x, y)
                        }
                    }
                    fillPath.lineTo(size.width, size.height)
                    fillPath.close()
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            listOf(accentColor.copy(alpha = 0.26f), Color.Transparent)
                        )
                    )
                    drawPath(
                        path = path,
                        color = accentColor,
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }
        }
    }
}

/**
 * Floating Rounded White 3D Patient Bottom Navigation Bar matching Images 2, 5, 6, 9.
 * Explicitly respects WindowInsets.navigationBars via navigationBarsPadding().
 */
data class PatientBottomTabItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val badgeCount: Int = 0
)

@Composable
fun PatientFloating3DBottomBar(
    tabs: List<PatientBottomTabItem>,
    currentRoute: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        val shape = RoundedCornerShape(28.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 16.dp,
                    shape = shape,
                    ambientColor = PatientRoyalBlue.copy(alpha = 0.25f),
                    spotColor = PatientEmerald.copy(alpha = 0.25f)
                )
                .clip(shape)
                .background(Color.White.copy(alpha = 0.97f))
                .border(
                    width = 1.4.dp,
                    brush = Brush.linearGradient(
                        listOf(Color.White, PatientCyanGlow.copy(alpha = 0.45f), PatientMintChip)
                    ),
                    shape = shape
                )
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab ->
                val selected = currentRoute == tab.route
                val isHomeSelected = selected && tab.label.equals("Home", ignoreCase = true)
                val pillShape = RoundedCornerShape(22.dp)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .clip(pillShape)
                        .then(
                            when {
                                isHomeSelected -> Modifier.background(
                                    Brush.verticalGradient(listOf(PatientEmeraldBright, PatientEmerald))
                                )
                                selected -> Modifier
                                    .background(
                                        Brush.verticalGradient(listOf(Color(0xFFD5F9EA), Color(0xFFB7F1DA)))
                                    )
                                    .border(1.dp, PatientEmeraldBright.copy(alpha = 0.45f), pillShape)
                                else -> Modifier
                            }
                        )
                        .clickable { onSelect(tab.route) }
                        .padding(vertical = 5.dp, horizontal = 2.dp)
                        .testTag("bottom_nav_${tab.label.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label,
                                tint = when {
                                    isHomeSelected -> Color.White
                                    selected -> PatientEmeraldDark
                                    else -> PatientNavy.copy(alpha = 0.72f)
                                },
                                modifier = Modifier.size(22.dp)
                            )
                            if (tab.badgeCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 7.dp, y = (-4).dp)
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFEF4444))
                                        .border(1.2.dp, Color.White, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (tab.badgeCount > 9) "9+" else "${tab.badgeCount}",
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1
                                    )
                                }
                            } else if (selected && !isHomeSelected) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 5.dp, y = (-3).dp)
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(PatientEmerald)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            color = when {
                                isHomeSelected -> Color.White
                                selected -> PatientEmeraldDark
                                else -> PatientNavy.copy(alpha = 0.78f)
                            },
                            fontSize = 10.5.sp,
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * Curved Blue-Green Decorative Medical Wave Footer with Glowing Heart-EKG & Hospital Sticker
 * matching Images 8 & 9.
 */
@Composable
fun PatientMedicalWaveFooter(
    showHospitalSticker: Boolean = true,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val backWave = Path().apply {
                moveTo(0f, h * 0.56f)
                cubicTo(w * 0.25f, h * 0.24f, w * 0.62f, h * 0.85f, w, h * 0.34f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                path = backWave,
                brush = Brush.horizontalGradient(
                    listOf(Color(0xFF22C55E).copy(alpha = 0.35f), PatientCyanGlow.copy(alpha = 0.45f), Color(0xFF10B981).copy(alpha = 0.4f))
                )
            )
            val frontWave = Path().apply {
                moveTo(0f, h * 0.72f)
                cubicTo(w * 0.32f, h * 0.45f, w * 0.68f, h * 0.92f, w, h * 0.52f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                path = frontWave,
                brush = Brush.horizontalGradient(
                    listOf(PatientRoyalBlue.copy(alpha = 0.78f), PatientCyanGlow.copy(alpha = 0.75f), PatientEmerald.copy(alpha = 0.82f))
                )
            )
        }
        // Center glowing shield/heart emblem
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-6).dp)
                .size(50.dp)
                .shadow(10.dp, CircleShape, spotColor = PatientEmeraldBright.copy(alpha = 0.6f))
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(PatientEmeraldBright, PatientEmeraldDark)))
                .border(2.dp, Color.White.copy(alpha = 0.85f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.MonitorHeart,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
        if (showHospitalSticker) {
            Image(
                painter = painterResource(id = R.drawable.img_sticker_hospital),
                contentDescription = "MediCare Hospital",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 10.dp, bottom = 2.dp)
                    .size(72.dp)
            )
        }
    }
}
