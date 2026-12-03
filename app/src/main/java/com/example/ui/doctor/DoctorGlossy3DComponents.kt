package com.example.ui.doctor

import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

// --- Doctor Glossy 3D Palette (Matched to User Mockups 1–10) ---
val DocHeroDeep = Color(0xFF042B5E)
val DocHeroMid = Color(0xFF0A5CA8)
val DocHeroTeal = Color(0xFF0B8F9A)
val DocCyanBright = Color(0xFF22E5F2)
val DocMintNeon = Color(0xFF34F5C5)
val DocDarkEmrBtn = Color(0xFF04444F)
val DocDarkEmrBtnEnd = Color(0xFF096B73)
val DocRoyalBtnStart = Color(0xFF0A4DA6)
val DocRoyalBtnEnd = Color(0xFF062E6F)
val DocEmeraldBtnStart = Color(0xFF059669)
val DocEmeraldBtnEnd = Color(0xFF0D9488)
val DocNavyInk = Color(0xFF0C2244)
val DocSlateText = Color(0xFF47607E)
val DocBlueLink = Color(0xFF0B6BD6)
val DocGoldHighlight = Color(0xFFFDE047)
val DocAmberPillBg = Color(0xFFFFE082)
val DocAmberPillBorder = Color(0xFFF59E0B)
val DocAmberInk = Color(0xFF78350F)
val DocMintPillBg = Color(0xFFCFFCE8)
val DocMintPillBorder = Color(0xFF10B981)
val DocMintInk = Color(0xFF065F46)
val DocRosePillBg = Color(0xFFFFE4E6)
val DocRosePillBorder = Color(0xFFFB7185)
val DocRoseInk = Color(0xFFB91C1C)

/**
 * Full-screen Doctor Panel background using the user's 3rd attached image (img_doctor_bg.jpg)
 * with a clean frosted readability overlay so glossy 3D cards pop with luminous clarity.
 */
@Composable
fun DoctorPortalBackgroundShell(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_doctor_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x18042B5E),
                            Color(0x52E6F7FF),
                            Color(0x68EEF9FF)
                        )
                    )
                )
        )
        content()
    }
}

/**
 * Glossy 3D Frosted Glass Card with top specular border & soft cyan-blue shadow.
 */
@Composable
fun Doctor3DGlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    tintColors: List<Color> = listOf(Color(0xF7FFFFFF), Color(0xEFF2FAFF)),
    borderColor: Color = Color(0xFFBCE6FB),
    cornerRadius: Dp = 22.dp,
    elevation: Dp = 10.dp,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val baseMod = modifier
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = DocHeroMid.copy(alpha = 0.22f),
            spotColor = DocHeroTeal.copy(alpha = 0.26f)
        )
        .clip(shape)
        .background(Brush.verticalGradient(tintColors))
        .border(BorderStroke(1.2.dp, borderColor), shape)

    if (onClick != null) {
        Column(
            modifier = baseMod
                .clickable(onClick = onClick)
                .padding(contentPadding),
            content = content
        )
    } else {
        Column(
            modifier = baseMod.padding(contentPadding),
            content = content
        )
    }
}

/**
 * Animated ECG Heartbeat Pulse Line drawn in cyan glow inside Doctor curved headers & footers.
 */
@Composable
fun DoctorGlowingEcgLine(
    modifier: Modifier = Modifier,
    color: Color = DocCyanBright
) {
    val transition = rememberInfiniteTransition(label = "doc_ecg_glow")
    val glowAlpha by transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ecg_alpha"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val mid = h * 0.55f
        val path = Path().apply {
            moveTo(0f, mid)
            lineTo(w * 0.28f, mid)
            lineTo(w * 0.34f, mid - h * 0.18f)
            lineTo(w * 0.39f, mid + h * 0.14f)
            lineTo(w * 0.46f, h * 0.10f)
            lineTo(w * 0.52f, h * 0.88f)
            lineTo(w * 0.58f, mid - h * 0.26f)
            lineTo(w * 0.64f, mid)
            lineTo(w, mid)
        }
        // Outer glow stroke
        drawPath(
            path = path,
            color = color.copy(alpha = glowAlpha * 0.35f),
            style = Stroke(width = 7f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        // Core bright line
        drawPath(
            path = path,
            color = color.copy(alpha = glowAlpha),
            style = Stroke(width = 2.8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

/**
 * Curved Deep Sapphire-Teal 3D Header container with glowing orbs & subtle ECG accent.
 */
@Composable
fun Doctor3DCurvedHero(
    modifier: Modifier = Modifier,
    showEcg: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 16.dp,
                shape = shape,
                ambientColor = DocHeroMid.copy(alpha = 0.45f),
                spotColor = DocHeroTeal.copy(alpha = 0.45f)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(DocHeroDeep, DocHeroMid, DocHeroTeal),
                    start = Offset(0f, 0f),
                    end = Offset(1000f, 600f)
                )
            )
            .border(BorderStroke(1.dp, DocCyanBright.copy(alpha = 0.45f)), shape)
    ) {
        // Decorative translucent radial orbs
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 34.dp, y = (-26).dp)
                .size(160.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(DocCyanBright.copy(alpha = 0.30f), Color.Transparent)
                    )
                )
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-30).dp, y = 26.dp)
                .size(140.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(DocMintNeon.copy(alpha = 0.22f), Color.Transparent)
                    )
                )
        )
        if (showEcg) {
            DoctorGlowingEcgLine(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(34.dp)
                    .padding(horizontal = 12.dp)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
        ) {
            content()
        }
    }
}

/**
 * Circular Frosted Glass Header Icon Button (Menu / Back / Notification / Chat / Home).
 */
@Composable
fun Doctor3DCircularIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeCount: Int = 0,
    showRedDot: Boolean = false,
    containerColor: Color = Color.White.copy(alpha = 0.22f),
    tint: Color = Color.White
) {
    Box(modifier = modifier.size(48.dp), contentAlignment = Alignment.Center) {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = containerColor,
            border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.55f)),
            shadowElevation = 6.dp,
            modifier = Modifier.size(42.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = tint,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-1).dp, y = 1.dp)
                    .size(19.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFEF4444))
                    .border(1.5.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (badgeCount > 9) "9+" else "$badgeCount",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        } else if (showRedDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-3).dp, y = 3.dp)
                    .size(11.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFEF4444))
                    .border(1.5.dp, Color.White, CircleShape)
            )
        }
    }
}

/**
 * Glossy 3D Pill Button supporting gradient fills (Dark EMR Teal, Royal Blue, Neon Cyan, Emerald, White Glass).
 */
@Composable
fun DoctorGlossyPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    gradient: List<Color> = listOf(DocDarkEmrBtn, DocDarkEmrBtnEnd),
    textColor: Color = Color.White,
    borderColor: Color = Color.White.copy(alpha = 0.45f),
    enabled: Boolean = true,
    height: Dp = 44.dp
) {
    val shape = RoundedCornerShape(50)
    val effectiveColors = if (enabled) gradient else listOf(Color(0xFFCBD5E1), Color(0xFF94A3B8))
    Box(
        modifier = modifier
            .height(height)
            .shadow(
                elevation = if (enabled) 7.dp else 1.dp,
                shape = shape,
                spotColor = effectiveColors.first().copy(alpha = 0.42f)
            )
            .clip(shape)
            .background(Brush.horizontalGradient(effectiveColors))
            .border(BorderStroke(1.dp, borderColor), shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = textColor,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Crisp 3D Sticker renderer for all 10 user-provided transparent PNG stickers.
 */
@Composable
fun Doctor3DSticker(
    @DrawableRes resId: Int,
    contentDescription: String,
    size: Dp = 64.dp,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(id = resId),
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        modifier = modifier.size(size)
    )
}

/**
 * Glowing Status Pill matched to Images 1, 2, 4, 8, 9.
 */
@Composable
fun DoctorGlossyStatusPill(
    text: String,
    bgColor: Color,
    borderColor: Color,
    textColor: Color,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 3.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(13.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = textColor,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Floating 3D Glossy Doctor Bottom Navigation Bar (exact match to Images 1 & 2).
 */
@Composable
fun DoctorFloating3DBottomBar(
    tabs: List<Triple<String, String, ImageVector>>,
    currentRoute: String?,
    onSelect: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        val shape = RoundedCornerShape(28.dp)
        Surface(
            shape = shape,
            color = Color(0xF7FFFFFF),
            border = BorderStroke(1.3.dp, Color(0xFFB3E5FC)),
            shadowElevation = 14.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFFFFFFFF), Color(0xFFF0F9FF))
                        )
                    )
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEachIndexed { idx, (label, route, icon) ->
                    val selected = currentRoute == route
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(22.dp))
                            .then(
                                if (selected) {
                                    Modifier
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(Color(0xFF9DF7F2), Color(0xFF67E8F9))
                                            )
                                        )
                                        .border(1.dp, Color.White, RoundedCornerShape(22.dp))
                                } else {
                                    Modifier
                                }
                            )
                            .clickable { onSelect(route) }
                            .testTag("doctor_bottom_tab_${label.lowercase().replace("-", "_")}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 2.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = if (selected) DocHeroDeep else Color(0xFF1E3A5F),
                                modifier = Modifier.size(21.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = if (label.length > 9) 9.sp else 10.sp,
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = if (selected) DocHeroDeep else Color(0xFF1E3A5F),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (idx < tabs.lastIndex && !selected && currentRoute != tabs[idx + 1].second) {
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(26.dp)
                                .background(Color(0xFFD5E9F8))
                        )
                    }
                }
            }
        }
    }
}

/**
 * Exact Image 10 Glossy 3D Doctor Hamburger Navigation Drawer!
 * Features glowing emerald shield logo, Dr. Rahul Sharma • EMR Pro + Verified badge,
 * 3D Doctor sticker on right, glossy pill menu items with glowing E-Prescription & active highlight,
 * unread red badge on Live Team Chat, and "Healthcare at Your Fingertips" ECG footer.
 */
@Composable
fun DoctorGlossy3DDrawerContent(
    doctorName: String,
    chatBadgeCount: Int,
    showSwitchPortal: Boolean,
    items: List<Triple<String, String, ImageVector>>,
    currentRoute: String?,
    onSelect: (String) -> Unit,
    onSwitchPortal: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFD9F3FF),
                        Color(0xFFF0FAFF),
                        Color(0xFFE3F9F4)
                    )
                )
            )
    ) {
        // Curved Top Header matching Image 10
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFFCCEEFF), Color(0xFFE6FAFF), Color(0xFF8BEAD5))
                    )
                )
                .border(
                    BorderStroke(1.dp, Color.White.copy(alpha = 0.85f)),
                    RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                )
                .statusBarsPadding()
                .padding(start = 14.dp, end = 8.dp, top = 12.dp, bottom = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .shadow(8.dp, RoundedCornerShape(14.dp), spotColor = DocHeroTeal)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.linearGradient(listOf(DocEmeraldBtnStart, DocHeroMid))
                                )
                                .border(1.5.dp, DocCyanBright, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.HealthAndSafety,
                                contentDescription = "MediCare Doctor Shield",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(SpanStyle(color = DocNavyInk, fontWeight = FontWeight.ExtraBold)) {
                                        append("MediCare ")
                                    }
                                    withStyle(SpanStyle(color = Color(0xFF059669), fontWeight = FontWeight.ExtraBold)) {
                                        append("Doctor")
                                    }
                                },
                                fontSize = 18.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "$doctorName • EMR Pro",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DocNavyInk,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = "Verified Doctor",
                                    tint = Color(0xFF059669),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Better Care... Healthier Tomorrow...",
                        style = MaterialTheme.typography.labelSmall,
                        fontStyle = FontStyle.Italic,
                        color = DocHeroDeep,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // 3D Doctor Sticker (Image 15) right inside Drawer Header (exact Image 10 placement!)
                Doctor3DSticker(
                    resId = R.drawable.sticker_doc_doctor,
                    contentDescription = "Doctor Illustration",
                    size = 78.dp
                )
            }
        }

        // Scrollable Glossy Pill Menu Items (Image 10)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (showSwitchPortal) {
                DoctorGlossyPillButton(
                    text = "Switch Hospital Portal",
                    icon = Icons.Filled.SwapHoriz,
                    gradient = listOf(DocHeroMid, DocHeroTeal),
                    onClick = onSwitchPortal,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("doctor_drawer_switch_portal")
                )
                Spacer(modifier = Modifier.height(2.dp))
            }

            items.forEach { (title, route, icon) ->
                val isSelected = currentRoute == route
                val isErx = route == DoctorRoutes.E_PRESCRIPTION
                val isChat = route == DoctorRoutes.CHAT

                val bgBrush = when {
                    isSelected -> Brush.horizontalGradient(listOf(Color(0xFFA7F3D0), Color(0xFFBAE6FD)))
                    isErx -> Brush.horizontalGradient(listOf(Color(0xFFD1FAE5), Color(0xFFA5F3FC)))
                    else -> Brush.verticalGradient(listOf(Color(0xFAFFFFFF), Color(0xF0F1F8FF)))
                }
                val strokeColor = when {
                    isSelected -> Color(0xFF10B981)
                    isErx -> Color(0xFF2DD4BF)
                    else -> Color(0xFFCFE6F7)
                }

                Surface(
                    onClick = { onSelect(route) },
                    shape = RoundedCornerShape(18.dp),
                    color = Color.Transparent,
                    shadowElevation = if (isSelected || isErx) 8.dp else 3.dp,
                    border = BorderStroke(if (isSelected || isErx) 1.5.dp else 1.dp, strokeColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("doctor_drawer_item_${route}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(bgBrush)
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) Brush.linearGradient(listOf(DocHeroTeal, DocHeroMid))
                                    else Brush.linearGradient(listOf(Color(0xFFE0F2FE), Color(0xFFD1FAE5)))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (isSelected) Color.White else DocHeroDeep,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isErx && !isSelected) Color(0xFF065F46) else DocNavyInk,
                            fontWeight = if (isSelected || isErx) FontWeight.ExtraBold else FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (isChat && chatBadgeCount > 0) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFEF4444)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (chatBadgeCount > 9) "9+" else "$chatBadgeCount",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        if (isErx) {
                            Icon(
                                imageVector = Icons.Filled.Medication,
                                contentDescription = null,
                                tint = DocHeroMid,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = null,
                            tint = DocHeroDeep.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Bottom ECG Tagline Footer (exact Image 10)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                DoctorGlowingEcgLine(
                    color = DocHeroTeal,
                    modifier = Modifier.weight(1f).height(20.dp)
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(DocHeroTeal),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Favorite,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                }
                DoctorGlowingEcgLine(
                    color = DocHeroTeal,
                    modifier = Modifier.weight(1f).height(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Healthcare at Your Fingertips",
                style = MaterialTheme.typography.labelMedium,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Bold,
                color = DocHeroDeep,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Decorative glowing ECG + "Your Health... Our Priority" footer seen in Image 6.
 */
@Composable
fun DoctorPriorityFooter(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DoctorGlowingEcgLine(color = DocHeroMid, modifier = Modifier.weight(1f).height(24.dp))
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .shadow(8.dp, CircleShape, spotColor = DocCyanBright)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(DocHeroMid, DocHeroTeal)))
                    .border(1.5.dp, DocCyanBright, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            DoctorGlowingEcgLine(color = DocHeroMid, modifier = Modifier.weight(1f).height(24.dp))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Your Health... Our Priority",
            style = MaterialTheme.typography.titleSmall,
            fontStyle = FontStyle.Italic,
            fontWeight = FontWeight.ExtraBold,
            color = DocHeroDeep
        )
    }
}
