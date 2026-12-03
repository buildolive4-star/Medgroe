package com.example.ui.staff

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.Doctor
import com.example.ui.components.hero3DShimmerGlow
import com.example.ui.components.perspective3DCardMotion
import com.example.ui.components.surface3DBevelAndGlow
import com.example.ui.theme.*

// Glossy 3D Hospital Palette matching the user's reference screens (Images 1–7)
val GlossNavy = Color(0xFF0A2463)
val GlossRoyalBlue = Color(0xFF0B46C6)
val GlossBrightBlue = Color(0xFF1D7AF3)
val GlossSkyBlue = Color(0xFF38BDF8)
val GlossIceBg = Color(0xFFF0F7FF)
val GlossGreenBright = Color(0xFF18C94D)
val GlossGreenDeep = Color(0xFF007E4A)
val GlossLimeChip = Color(0xFFC7F6AD)
val GlossMintSoft = Color(0xFFE5FAF0)
val GlossGold = Color(0xFFFACC15)
val GlossAmberAccent = Color(0xFFEA580C)
val GlossAmberSoft = Color(0xFFFFF2D8)
val GlossPurpleAccent = Color(0xFF7C3AED)
val GlossPurpleSoft = Color(0xFFEDE9FE)

fun isFemaleDoctorName(name: String): Boolean {
    val n = name.lowercase()
    return n.contains("priya") || n.contains("meera") || n.contains("sneha") ||
        n.contains("anjali") || n.contains("kavita") || n.contains("neha") ||
        n.contains("divya") || n.contains("pooja") || n.contains("sunita") ||
        n.contains("nisha") || n.contains("shreya") || n.contains("rekha")
}

/**
 * Glossy 3D emerald-lime gradient pill CTA button with top glass highlight and green glow shadow.
 */
@Composable
fun Glossy3DGreenButton(
    text: String,
    icon: ImageVector? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    showArrowCircle: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "green_btn_scale"
    )
    val shape = RoundedCornerShape(50)

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (enabled) 10.dp else 2.dp,
                shape = shape,
                ambientColor = GlossGreenBright.copy(alpha = 0.55f),
                spotColor = GlossGreenBright.copy(alpha = 0.65f)
            )
            .clip(shape)
            .background(
                if (enabled) {
                    Brush.horizontalGradient(
                        listOf(GlossGreenBright, Color(0xFF06A954), GlossGreenDeep)
                    )
                } else {
                    Brush.horizontalGradient(listOf(Color(0xFF94A3B8), Color(0xFF64748B)))
                }
            )
            .border(
                width = 1.4.dp,
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.72f), GlossGreenBright.copy(alpha = 0.35f))
                ),
                shape = shape
            )
            .clickable(
                enabled = enabled && !isLoading,
                interactionSource = interactionSource,
                indication = ripple(color = Color.White.copy(alpha = 0.3f)),
                onClick = onClick
            )
            .padding(horizontal = 18.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
            } else if (icon != null) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            if (showArrowCircle && !isLoading) {
                Spacer(modifier = Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = GlossNavy,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

/**
 * Floating 3D Tab Card (Patients / Fees / Rx Photo) matching Images 4, 5, 6.
 */
@Composable
fun Glossy3DTabCard(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    unselectedTint: Color,
    unselectedBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(18.dp)
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.03f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "tab_3d_scale"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (selected) 10.dp else 5.dp,
                shape = shape,
                ambientColor = if (selected) GlossBrightBlue.copy(alpha = 0.55f) else unselectedTint.copy(alpha = 0.25f),
                spotColor = if (selected) GlossRoyalBlue.copy(alpha = 0.65f) else unselectedTint.copy(alpha = 0.30f)
            )
            .clip(shape)
            .background(
                if (selected) {
                    Brush.verticalGradient(listOf(GlossBrightBlue, GlossRoyalBlue))
                } else {
                    Brush.verticalGradient(listOf(Color.White, unselectedBg.copy(alpha = 0.72f)))
                }
            )
            .border(
                width = if (selected) 1.5.dp else 1.2.dp,
                brush = Brush.verticalGradient(
                    if (selected) listOf(GlossSkyBlue.copy(alpha = 0.9f), Color.White.copy(alpha = 0.3f))
                    else listOf(Color.White, unselectedTint.copy(alpha = 0.32f))
                ),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) Color.White else unselectedTint,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontSize = if (label.length > 9) 11.sp else 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) Color.White else GlossNavy,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            if (selected) {
                Box(
                    modifier = Modifier
                        .width(34.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(50))
                        .background(GlossSkyBlue)
                )
            }
        }
    }
}

/**
 * 3D Glowing KPI Card matching Image 4 (OPD Today / Waiting / IPD Beds).
 */
@Composable
fun Reception3DKpiCard(
    label: String,
    value: String,
    mainIcon: ImageVector,
    miniIcon: ImageVector,
    accentColor: Color,
    softBg: Color,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .perspective3DCardMotion()
            .surface3DBevelAndGlow(
                cornerRadius = 18.dp,
                glowColor = accentColor,
                pulseGlow = true
            )
            .shadow(
                elevation = 7.dp,
                shape = shape,
                ambientColor = accentColor.copy(alpha = 0.25f),
                spotColor = accentColor.copy(alpha = 0.35f)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(Color.White, softBg.copy(alpha = 0.65f))
                )
            )
            .border(1.2.dp, accentColor.copy(alpha = 0.35f), shape)
            .padding(horizontal = 8.dp, vertical = 10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .shadow(4.dp, CircleShape, spotColor = accentColor)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(listOf(softBg, accentColor.copy(alpha = 0.35f)))
                    )
                    .border(1.2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(mainIcon, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = value,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = GlossNavy,
                        maxLines = 1
                    )
                    Icon(miniIcon, contentDescription = null, tint = accentColor, modifier = Modifier.size(14.dp))
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = GlossNavy.copy(alpha = 0.8f),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Curved glowing blue-green wave banner with EKG heartbeat line & optional tagline (Images 1, 4, 6).
 */
@Composable
fun MedicalWaveEkgFooter(
    taglineFirst: String = "Better Care...",
    taglineSecond: String = "Healthier Tomorrow...",
    showTagline: Boolean = true,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "ekg_glow")
    val pulse by infinite.animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ekg_pulse"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(if (showTagline) 60.dp else 44.dp)
            .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(GlossBrightBlue, GlossRoyalBlue, GlossGreenDeep, GlossGreenBright)
                )
            )
            .hero3DShimmerGlow(shimmerColor = Color.White, glowAccent = GlossSkyBlue),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Soft luminous wave overlay
            val wave = Path().apply {
                moveTo(0f, h * 0.30f)
                cubicTo(w * 0.25f, h * 0.05f, w * 0.65f, h * 0.65f, w, h * 0.20f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                path = wave,
                brush = Brush.horizontalGradient(
                    listOf(
                        GlossSkyBlue.copy(alpha = 0.25f * pulse),
                        GlossGreenBright.copy(alpha = 0.22f * pulse),
                        GlossRoyalBlue.copy(alpha = 0.30f)
                    )
                )
            )

            // Crisp EKG heartbeat waveform
            val midY = h * 0.52f
            val ekg = Path().apply {
                moveTo(w * 0.04f, midY)
                lineTo(w * 0.14f, midY)
                lineTo(w * 0.17f, midY - 12.dp.toPx())
                lineTo(w * 0.20f, midY + 10.dp.toPx())
                lineTo(w * 0.23f, midY - 4.dp.toPx())
                lineTo(w * 0.26f, midY)
                moveTo(w * 0.78f, midY)
                lineTo(w * 0.84f, midY)
                lineTo(w * 0.87f, midY - 13.dp.toPx())
                lineTo(w * 0.90f, midY + 11.dp.toPx())
                lineTo(w * 0.93f, midY - 4.dp.toPx())
                lineTo(w * 0.97f, midY)
            }
            drawPath(
                path = ekg,
                color = Color.White.copy(alpha = 0.55f * pulse),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        if (showTagline) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Icon(
                    Icons.Filled.Favorite,
                    contentDescription = null,
                    tint = GlossSkyBlue,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic)) {
                            append("$taglineFirst ")
                        }
                        withStyle(SpanStyle(color = GlossGold, fontWeight = FontWeight.ExtraBold, fontStyle = FontStyle.Italic)) {
                            append(taglineSecond)
                        }
                    },
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            Icon(
                Icons.Filled.Favorite,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.9f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * Exact 3D Glowing "Edit Consultation Fee" Dialog matching Image 7!
 */
@Composable
fun Reception3DEditFeeDialog(
    doctor: Doctor,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit,
    onError: (String) -> Unit
) {
    var feeInput by remember(doctor.id) { mutableStateOf(doctor.consultationFeeInr.toString()) }
    val isFemale = remember(doctor.name) { isFemaleDoctorName(doctor.name) }
    val avatarRes = if (isFemale) R.drawable.img_doctor_female_1795682686867 else R.drawable.img_doctor_male_1795682686374

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        val outerShape = RoundedCornerShape(28.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .widthIn(max = 460.dp)
                .perspective3DCardMotion()
                .shadow(
                    elevation = 18.dp,
                    shape = outerShape,
                    ambientColor = GlossSkyBlue.copy(alpha = 0.65f),
                    spotColor = GlossBrightBlue.copy(alpha = 0.75f)
                )
                .clip(outerShape)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFFF6FBFF), Color.White, Color(0xFFEAF4FF))
                    )
                )
                .border(
                    width = 2.2.dp,
                    brush = Brush.linearGradient(
                        listOf(GlossSkyBlue, Color.White, GlossBrightBlue, GlossSkyBlue)
                    ),
                    shape = outerShape
                )
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Curved Royal Blue Top Header Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(listOf(GlossBrightBlue, GlossRoyalBlue, Color(0xFF07349E)))
                        )
                        .hero3DShimmerGlow(shimmerColor = Color.White, glowAccent = GlossSkyBlue)
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .shadow(6.dp, CircleShape, spotColor = GlossSkyBlue)
                                    .clip(CircleShape)
                                    .background(Brush.radialGradient(listOf(GlossSkyBlue, GlossRoyalBlue)))
                                    .border(1.5.dp, Color.White.copy(alpha = 0.8f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.MedicalServices,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.ExtraBold)) {
                                        append("Edit ")
                                    }
                                    withStyle(SpanStyle(color = GlossGold, fontWeight = FontWeight.ExtraBold)) {
                                        append("Consultation Fee")
                                    }
                                },
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.22f))
                                .border(1.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                // Doctor Info + New Fee Input Row (Image 7 layout)
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Doctor portrait inside glowing pastel blue frame
                        Box(
                            modifier = Modifier
                                .size(width = 104.dp, height = 122.dp)
                                .shadow(6.dp, RoundedCornerShape(18.dp), spotColor = GlossSkyBlue)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Brush.verticalGradient(listOf(Color(0xFFD6EEFF), Color(0xFFF0F9FF))))
                                .border(1.5.dp, Color.White, RoundedCornerShape(18.dp))
                        ) {
                            Image(
                                painter = painterResource(id = avatarRes),
                                contentDescription = doctor.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = doctor.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = GlossNavy,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Favorite, contentDescription = null, tint = MediDanger, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "${doctor.specialization} • ₹${doctor.consultationFeeInr}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GlossGreenDeep,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // Glowing New Fee Input Box
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFFEAF5FF),
                                border = BorderStroke(1.2.dp, GlossBrightBlue.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                    Text(
                                        "New Fee (INR ₹)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GlossNavy,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    OutlinedTextField(
                                        value = feeInput,
                                        onValueChange = { feeInput = it.filter { ch -> ch.isDigit() }.take(5) },
                                        prefix = {
                                            Text(
                                                "₹ ",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = GlossNavy
                                            )
                                        },
                                        trailingIcon = {
                                            Icon(
                                                Icons.Filled.Calculate,
                                                contentDescription = null,
                                                tint = GlossBrightBlue,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        },
                                        textStyle = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            color = GlossNavy
                                        ),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = Color.White,
                                            unfocusedContainerColor = Color.White,
                                            focusedBorderColor = GlossBrightBlue,
                                            unfocusedBorderColor = GlossBrightBlue.copy(alpha = 0.5f)
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("reception_doctor_fee_input")
                                    )
                                }
                            }
                        }
                    }

                    // Preset Glossy Fee Chips (Image 7 style)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(listOf(300, 500, 700, 900, 1200, 1500)) { preset ->
                            val isSelected = feeInput == preset.toString()
                            val chipShape = RoundedCornerShape(14.dp)
                            Surface(
                                shape = chipShape,
                                color = if (isSelected) GlossLimeChip else Color.White,
                                border = BorderStroke(
                                    width = if (isSelected) 1.6.dp else 1.dp,
                                    color = if (isSelected) GlossGreenBright else Color(0xFFCBD5E1)
                                ),
                                shadowElevation = if (isSelected) 6.dp else 2.dp,
                                modifier = Modifier
                                    .clip(chipShape)
                                    .clickable { feeInput = preset.toString() }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            Icons.Filled.CheckCircle,
                                            contentDescription = null,
                                            tint = GlossGreenDeep,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                    }
                                    Text(
                                        text = "₹$preset",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) GlossGreenDeep else GlossNavy,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }

                    // Bottom Action Buttons: Cancel + Glossy Green Save Fee
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.3.dp, GlossBrightBlue.copy(alpha = 0.55f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.White,
                                contentColor = GlossRoyalBlue
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Cancel", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                        }

                        Glossy3DGreenButton(
                            text = "Save Fee",
                            icon = Icons.Filled.Save,
                            onClick = {
                                val parsed = feeInput.toIntOrNull()
                                if (parsed == null || parsed < 50) {
                                    onError("Enter a valid fee (₹50 or more)")
                                } else {
                                    onSave(parsed)
                                }
                            },
                            modifier = Modifier
                                .weight(1.25f)
                                .height(48.dp)
                                .testTag("reception_save_doctor_fee_btn")
                        )
                    }
                }

                // Bottom curved blue EKG footer inside modal
                MedicalWaveEkgFooter(showTagline = false)
            }
        }
    }
}

/**
 * Floating 3D Pill Bottom Navigation Bar matching Images 4, 5, 6!
 */
@Composable
fun StaffFloating3DBottomBar(
    tabs: List<Triple<String, String, ImageVector>>,
    currentRoute: String?,
    onSelect: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(Color.Transparent, GlossSkyBlue.copy(alpha = 0.16f), GlossBrightBlue.copy(alpha = 0.24f))
                )
            )
            .navigationBarsPadding()
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        val barShape = RoundedCornerShape(24.dp)
        Surface(
            shape = barShape,
            color = Color.White.copy(alpha = 0.96f),
            border = BorderStroke(
                width = 1.3.dp,
                brush = Brush.horizontalGradient(
                    listOf(GlossSkyBlue.copy(alpha = 0.7f), Color.White, GlossGreenBright.copy(alpha = 0.6f))
                )
            ),
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 12.dp,
                    shape = barShape,
                    ambientColor = GlossBrightBlue.copy(alpha = 0.35f),
                    spotColor = GlossRoyalBlue.copy(alpha = 0.45f)
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { (label, route, icon) ->
                    val selected = currentRoute == route
                    val itemShape = RoundedCornerShape(18.dp)
                    val scale by animateFloatAsState(
                        targetValue = if (selected) 1.04f else 1f,
                        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
                        label = "staff_bottom_scale"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            }
                            .then(
                                if (selected) {
                                    Modifier
                                        .shadow(
                                            elevation = 8.dp,
                                            shape = itemShape,
                                            ambientColor = GlossSkyBlue.copy(alpha = 0.6f),
                                            spotColor = GlossBrightBlue.copy(alpha = 0.7f)
                                        )
                                        .clip(itemShape)
                                        .background(
                                            Brush.verticalGradient(listOf(GlossBrightBlue, GlossRoyalBlue))
                                        )
                                } else {
                                    Modifier.clip(itemShape)
                                }
                            )
                            .clickable { onSelect(route) }
                            .padding(vertical = 8.dp, horizontal = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = if (selected) Color.White else GlossNavy.copy(alpha = 0.85f),
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (selected) Color.White else GlossNavy.copy(alpha = 0.85f),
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
}
