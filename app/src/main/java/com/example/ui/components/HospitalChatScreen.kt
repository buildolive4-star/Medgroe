package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.firebase.ChatChannel
import com.example.data.firebase.HospitalChatMessage
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Locale

private val ChatHeaderBlueDeep = Color(0xFF0A4D9C)
private val ChatHeaderBlueMid = Color(0xFF1277D4)
private val ChatHeaderTealGlow = Color(0xFF0E9F8B)
private val ChatSentEmeraldStart = Color(0xFF058C6B)
private val ChatSentBlueEnd = Color(0xFF0D6EBD)
private val ChatDarkNavy = Color(0xFF0F2544)
private val ChatSubSlate = Color(0xFF4F647F)

@Composable
fun AdminBroadcastBanner(
    noticeText: String,
    modifier: Modifier = Modifier
) {
    if (noticeText.isBlank()) return
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MediWarningBg,
        border = BorderStroke(1.dp, MediWarning.copy(alpha = 0.35f)),
        shadowElevation = 4.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MediWarning.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Campaign,
                    contentDescription = "Hospital Broadcast Notice",
                    tint = MediWarning,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "LIVE ADMIN NOTICE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MediWarning,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = noticeText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MediNavy,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun FeatureLockedPlaceholder(
    featureTitle: String,
    subtitle: String = "This feature has been temporarily paused by the Main Hospital Admin (buildolive4@gmail.com).",
    onBack: (() -> Unit)? = null
) {
    Scaffold(
        topBar = {
            if (onBack != null) {
                MediCareTopBar(title = featureTitle, subtitle = "Managed by Admin", onBack = onBack)
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            MediCareCard(
                modifier = Modifier.widthIn(max = 440.dp),
                contentPadding = PaddingValues(24.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(MediWarningBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AdminPanelSettings,
                            contentDescription = "Feature disabled by admin",
                            tint = MediWarning,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "$featureTitle Paused",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    if (onBack != null) {
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = onBack,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Go Back")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HospitalChatScreen(
    messages: List<HospitalChatMessage>,
    currentUid: String,
    senderDisplayName: String,
    senderRole: String,
    isMainAdmin: Boolean,
    chatEnabled: Boolean,
    initialChannel: ChatChannel = ChatChannel.GENERAL,
    hasParentBottomBar: Boolean = false,
    onBack: (() -> Unit)? = null,
    onOpenDrawer: (() -> Unit)? = null,
    onSendMessage: (channel: ChatChannel, text: String, pinned: Boolean) -> Unit,
    onTogglePin: (messageId: String, pinned: Boolean) -> Unit,
    onDeleteMessage: (messageId: String) -> Unit
) {
    if (!chatEnabled && !isMainAdmin) {
        FeatureLockedPlaceholder(
            featureTitle = "Hospital Live Chat",
            onBack = onBack
        )
        return
    }

    // Only expose Admin Notice pin controls when actively operating in an Admin role
    val canPinAdminNotice = isMainAdmin && senderRole.contains("ADMIN", ignoreCase = true)

    var selectedChannel by remember { mutableStateOf(initialChannel) }
    var draftText by remember { mutableStateOf("") }
    var pinNextMessage by remember { mutableStateOf(false) }

    val channelMessages = remember(messages, selectedChannel) {
        messages.filter { it.channel == selectedChannel.code }
    }
    val pinnedMessages = remember(channelMessages) {
        channelMessages.filter { it.pinned }
    }
    val quickReplies = remember(senderRole, selectedChannel) {
        quickRepliesForRole(senderRole, selectedChannel)
    }

    val listState = rememberLazyListState()
    val timeFormatter = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }

    val pulseTransition = rememberInfiniteTransition(label = "chat_live_pulse")
    val liveDotAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "live_dot_alpha"
    )

    LaunchedEffect(channelMessages.size, selectedChannel) {
        if (channelMessages.isNotEmpty()) {
            listState.animateScrollToItem(channelMessages.lastIndex)
        }
    }

    // Direct full-height Column (NO nested Scaffold / NO double navigationBarsPadding!)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0x55E6F6FF),
                        Color(0x88F2FAFF),
                        Color(0xBBEAF8F4)
                    )
                )
            )
            .imePadding()
            .then(if (!hasParentBottomBar) Modifier.navigationBarsPadding() else Modifier)
    ) {
        // 1. Glossy 3D Curved Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 14.dp,
                    shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
                    ambientColor = ChatHeaderBlueMid.copy(alpha = 0.35f),
                    spotColor = ChatHeaderTealGlow.copy(alpha = 0.35f)
                )
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(ChatHeaderBlueDeep, ChatHeaderBlueMid, ChatHeaderTealGlow)
                    )
                )
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                )
        ) {
            // Subtle decorative glowing orb inside header
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 28.dp, y = (-18).dp)
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.12f))
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val useDrawer = hasParentBottomBar && onOpenDrawer != null
                    val navAction: (() -> Unit)? = if (useDrawer) onOpenDrawer else (onBack ?: onOpenDrawer)
                    val navIcon = if (useDrawer || (onBack == null && onOpenDrawer != null)) {
                        Icons.Filled.Menu
                    } else {
                        Icons.AutoMirrored.Filled.ArrowBack
                    }
                    val navDesc = if (navIcon == Icons.Filled.Menu) "Open navigation menu" else "Go back"

                    if (navAction != null) {
                        Surface(
                            onClick = navAction,
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("chat_header_nav_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = navIcon,
                                    contentDescription = navDesc,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "MediCare Live Chat",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF4ADE80).copy(alpha = liveDotAlpha))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${selectedChannel.label} • Live Cloud Sync",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.9f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = senderRole.replace("_", " "),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Channel Context Info Strip
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = channelIcon(selectedChannel),
                                contentDescription = null,
                                tint = if (selectedChannel == ChatChannel.EMERGENCY) Color(0xFFFCA5A5) else Color(0xFFA7F3D0),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(7.dp))
                            Text(
                                text = selectedChannel.description,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.94f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.24f)
                        ) {
                            Text(
                                text = "${channelMessages.size} msgs",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        // 2. Glossy 3D Floating Channel Switcher
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(ChatChannel.entries) { ch ->
                val isSelected = selectedChannel == ch
                val count = messages.count { it.channel == ch.code }
                val isEmergency = ch == ChatChannel.EMERGENCY

                val activeGradient = if (isEmergency) {
                    Brush.horizontalGradient(listOf(Color(0xFFDC2626), Color(0xFFEF4444)))
                } else {
                    Brush.horizontalGradient(listOf(ChatHeaderBlueMid, ChatHeaderTealGlow))
                }

                Surface(
                    onClick = { selectedChannel = ch },
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Transparent,
                    shadowElevation = if (isSelected) 8.dp else 3.dp,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isSelected) Color.White.copy(alpha = 0.65f)
                        else if (isEmergency) MediDanger.copy(alpha = 0.35f)
                        else Color(0xFFD5E6F7)
                    ),
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .testTag("chat_channel_${ch.code.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                brush = if (isSelected) activeGradient
                                else Brush.verticalGradient(listOf(Color.White, Color(0xFFF3F9FF)))
                            )
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = channelIcon(ch),
                            contentDescription = null,
                            tint = when {
                                isSelected -> Color.White
                                isEmergency -> MediDanger
                                else -> ChatHeaderBlueMid
                            },
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = ch.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = when {
                                isSelected -> Color.White
                                isEmergency -> MediDanger
                                else -> ChatDarkNavy
                            },
                            maxLines = 1,
                            softWrap = false
                        )
                        if (count > 0) {
                            Surface(
                                shape = CircleShape,
                                color = if (isSelected) Color.White.copy(alpha = 0.28f)
                                else if (isEmergency) MediDangerBg
                                else Color(0xFFE0F2FE)
                            ) {
                                Text(
                                    text = "$count",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isSelected) Color.White
                                    else if (isEmergency) MediDanger
                                    else ChatHeaderBlueDeep,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Pinned Notice Glass Banner
        if (pinnedMessages.isNotEmpty()) {
            val latestPinned = pinnedMessages.last()
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFFFFBEB),
                border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.45f)),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFEF3C7)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.PushPin,
                            contentDescription = "Pinned Notice",
                            tint = Color(0xFFD97706),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "PINNED BY ${latestPinned.senderName.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFB45309),
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = latestPinned.text,
                            style = MaterialTheme.typography.bodySmall,
                            color = ChatDarkNavy,
                            fontWeight = FontWeight.Medium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }

        // 4. Live Messages Feed (weight(1f) fills space cleanly with ZERO dead gap)
        if (channelMessages.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = Color.White.copy(alpha = 0.92f),
                    border = BorderStroke(1.2.dp, Color(0xFFD2E9F9)),
                    shadowElevation = 10.dp,
                    modifier = Modifier.widthIn(max = 380.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .shadow(10.dp, CircleShape, spotColor = ChatHeaderTealGlow.copy(alpha = 0.4f))
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(listOf(ChatHeaderBlueMid, ChatHeaderTealGlow))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = channelIcon(selectedChannel),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "${selectedChannel.label} Channel",
                            style = MaterialTheme.typography.titleMedium,
                            color = ChatDarkNavy,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${selectedChannel.description}. Tap a quick reply chip below or type your message — updates appear live across Patient, Doctor, Staff & Admin panels.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ChatSubSlate,
                            textAlign = TextAlign.Center,
                            lineHeight = 19.sp
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item(key = "channel_day_pill") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.82f),
                            border = BorderStroke(1.dp, Color(0xFFD5E8F7))
                        ) {
                            Text(
                                text = "Live Sync • ${selectedChannel.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ChatSubSlate,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                items(channelMessages, key = { it.id }) { msg ->
                    val isMine = (currentUid.isNotBlank() && msg.senderUid == currentUid && msg.senderRole.equals(senderRole, ignoreCase = true)) ||
                        (msg.senderName.equals(senderDisplayName, ignoreCase = true) && msg.senderRole.equals(senderRole, ignoreCase = true))
                    val timeStr = msg.createdAt?.toDate()?.let { timeFormatter.format(it) } ?: "Just now"

                    GlossyChatBubbleRow(
                        msg = msg,
                        isMine = isMine,
                        timeStr = timeStr,
                        canPin = canPinAdminNotice,
                        canDelete = isMine || canPinAdminNotice,
                        onTogglePin = { onTogglePin(msg.id, !msg.pinned) },
                        onDelete = { onDeleteMessage(msg.id) }
                    )
                }
            }
        }

        // 5. Role-Specific 1-Tap Quick Reply Chips Strip
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(quickReplies) { quickText ->
                Surface(
                    onClick = {
                        onSendMessage(selectedChannel, quickText, canPinAdminNotice && pinNextMessage)
                        pinNextMessage = false
                    },
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, ChatHeaderTealGlow.copy(alpha = 0.35f)),
                    shadowElevation = 2.dp,
                    modifier = Modifier.heightIn(min = 34.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = ChatHeaderTealGlow,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = quickText,
                            style = MaterialTheme.typography.labelSmall,
                            color = ChatDarkNavy,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        // 6. Sleek Glossy Floating Composer Bar (Flush above bottom nav bar — ZERO dead space)
        Surface(
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = Color.White.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, Color(0xFFD6EAF8)),
            shadowElevation = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                if (canPinAdminNotice) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 6.dp)
                    ) {
                        FilterChip(
                            selected = pinNextMessage,
                            onClick = { pinNextMessage = !pinNextMessage },
                            label = {
                                Text(
                                    "Pin as Official Admin Notice",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Filled.PushPin, null, modifier = Modifier.size(14.dp))
                            }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = draftText,
                        onValueChange = { draftText = it },
                        placeholder = {
                            Text(
                                text = "Message as $senderDisplayName...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ChatSubSlate.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        singleLine = false,
                        maxLines = 3,
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChatHeaderTealGlow,
                            unfocusedBorderColor = Color(0xFFCCE2F4),
                            focusedContainerColor = Color(0xFFF6FBFF),
                            unfocusedContainerColor = Color(0xFFF6FBFF),
                            focusedTextColor = ChatDarkNavy,
                            unfocusedTextColor = ChatDarkNavy
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_message_input")
                    )

                    val hasDraft = draftText.isNotBlank()
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .shadow(
                                elevation = if (hasDraft) 10.dp else 4.dp,
                                shape = CircleShape,
                                spotColor = ChatHeaderTealGlow.copy(alpha = 0.55f)
                            )
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = if (hasDraft) listOf(ChatSentEmeraldStart, ChatHeaderBlueMid)
                                    else listOf(ChatHeaderTealGlow.copy(alpha = 0.75f), ChatHeaderBlueMid.copy(alpha = 0.75f))
                                )
                            )
                            .border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                            .clickable {
                                if (draftText.isNotBlank()) {
                                    onSendMessage(
                                        selectedChannel,
                                        draftText.trim(),
                                        canPinAdminNotice && pinNextMessage
                                    )
                                    draftText = ""
                                    pinNextMessage = false
                                }
                            }
                            .testTag("chat_send_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send chat message",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlossyChatBubbleRow(
    msg: HospitalChatMessage,
    isMine: Boolean,
    timeStr: String,
    canPin: Boolean,
    canDelete: Boolean,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!isMine) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .shadow(4.dp, CircleShape, spotColor = roleContentColor(msg.senderRole).copy(alpha = 0.35f))
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                roleContentColor(msg.senderRole),
                                roleContentColor(msg.senderRole).copy(alpha = 0.72f)
                            )
                        )
                    )
                    .border(1.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = senderInitials(msg.senderName),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        val bubbleShape = RoundedCornerShape(
            topStart = 20.dp,
            topEnd = 20.dp,
            bottomStart = if (isMine) 20.dp else 5.dp,
            bottomEnd = if (isMine) 5.dp else 20.dp
        )

        Surface(
            shape = bubbleShape,
            color = Color.Transparent,
            shadowElevation = if (isMine) 8.dp else 5.dp,
            border = BorderStroke(
                width = 1.dp,
                color = if (isMine) Color.White.copy(alpha = 0.42f) else Color(0xFFD5E9F8)
            ),
            modifier = Modifier.widthIn(min = 120.dp, max = 300.dp)
        ) {
            Column(
                modifier = Modifier
                    .background(
                        brush = if (isMine) {
                            Brush.linearGradient(listOf(ChatSentEmeraldStart, ChatSentBlueEnd))
                        } else {
                            Brush.verticalGradient(listOf(Color.White, Color(0xFFF6FBFF)))
                        }
                    )
                    .padding(horizontal = 13.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = msg.senderName,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isMine) Color.White else ChatDarkNavy,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (msg.senderRole == "DOCTOR" || msg.senderRole == "MAIN_ADMIN") {
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = "Verified clinical staff",
                            tint = if (isMine) Color(0xFFA7F3D0) else ChatHeaderBlueMid,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (isMine) Color.White.copy(alpha = 0.22f) else roleContainerColor(msg.senderRole)
                    ) {
                        Text(
                            text = msg.senderRole.replace("_", " "),
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isMine) Color.White else roleContentColor(msg.senderRole),
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (msg.pinned) {
                        Icon(
                            Icons.Filled.PushPin,
                            contentDescription = "Pinned",
                            tint = if (isMine) Color(0xFFFDE68A) else MediWarning,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = msg.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isMine) Color.White else ChatDarkNavy,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = timeStr,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = if (isMine) Color.White.copy(alpha = 0.82f) else ChatSubSlate
                        )
                        if (isMine) {
                            Icon(
                                imageVector = Icons.Filled.DoneAll,
                                contentDescription = "Synced",
                                tint = Color(0xFFA7F3D0),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        if (canPin) {
                            IconButton(
                                onClick = onTogglePin,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.PushPin,
                                    contentDescription = "Pin message",
                                    tint = if (isMine) Color.White else ChatHeaderBlueMid,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                        if (canDelete) {
                            IconButton(
                                onClick = onDelete,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.DeleteOutline,
                                    contentDescription = "Delete message",
                                    tint = if (isMine) Color.White.copy(alpha = 0.86f) else MediDanger,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun channelIcon(channel: ChatChannel) = when (channel) {
    ChatChannel.GENERAL -> Icons.Filled.Forum
    ChatChannel.PATIENT_DOCTOR -> Icons.Filled.MedicalServices
    ChatChannel.DOCTOR_NURSE -> Icons.Filled.LocalHospital
    ChatChannel.ADMIN_DESK -> Icons.Filled.AdminPanelSettings
    ChatChannel.EMERGENCY -> Icons.Filled.Emergency
}

private fun senderInitials(name: String): String {
    val clean = name.replace("Dr.", "", ignoreCase = true)
        .replace("Sr.", "", ignoreCase = true)
        .replace("Nurse", "", ignoreCase = true)
        .trim()
    val parts = clean.split(" ").filter { it.isNotBlank() }
    return when {
        parts.size >= 2 -> "${parts.first().first()}${parts.last().first()}".uppercase()
        parts.size == 1 -> parts.first().take(2).uppercase()
        else -> "MC"
    }
}

private fun quickRepliesForRole(role: String, channel: ChatChannel): List<String> {
    if (channel == ChatChannel.EMERGENCY) {
        return listOf(
            "Ambulance team ready at main gate",
            "Code Blue support requested in Ward B",
            "ER triage bed prepared",
            "Doctor en route to emergency"
        )
    }
    return when (role.uppercase()) {
        "PATIENT" -> listOf(
            "Expected wait time for my OPD token?",
            "Which room is my doctor in?",
            "Please share my prescription copy",
            "Can I reschedule my slot today?"
        )
        "DOCTOR" -> listOf(
            "Please call next OPD token now",
            "E-Prescription & follow-up uploaded",
            "Order CBC & Lipid profile lab",
            "Patient cleared for discharge"
        )
        "NURSE", "STAFF" -> listOf(
            "Patient vitals updated in ward",
            "OPD queue is moving smoothly",
            "Consultation fee updated at reception",
            "Ward bed prepared for admission"
        )
        else -> listOf(
            "All OPD counters active & synced",
            "Emergency desk on high standby",
            "Shift handover confirmed",
            "Billing clearance completed"
        )
    }
}

private fun roleContainerColor(role: String): Color = when (role) {
    "MAIN_ADMIN" -> MediWarningBg
    "CO_ADMIN" -> Color(0xFFF3E8FF)
    "DOCTOR" -> MediInfoBg
    "NURSE", "STAFF" -> MediSuccessBg
    else -> MediTealSoft
}

private fun roleContentColor(role: String): Color = when (role) {
    "MAIN_ADMIN" -> MediWarning
    "CO_ADMIN" -> Color(0xFF7E22CE)
    "DOCTOR" -> MediInfo
    "NURSE", "STAFF" -> MediSuccess
    else -> MediTealDark
}
