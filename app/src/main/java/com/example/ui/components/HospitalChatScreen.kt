package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.firebase.ChatChannel
import com.example.data.firebase.HospitalChatMessage
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun AdminBroadcastBanner(
    noticeText: String,
    modifier: Modifier = Modifier
) {
    if (noticeText.isBlank()) return
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MediWarningBg,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(MediWarning.copy(alpha = 0.18f)),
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
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = noticeText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MediNavy,
                    fontWeight = FontWeight.Medium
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

    var selectedChannel by remember { mutableStateOf(initialChannel) }
    var draftText by remember { mutableStateOf("") }
    var pinNextMessage by remember { mutableStateOf(false) }

    val channelMessages = remember(messages, selectedChannel) {
        messages.filter { it.channel == selectedChannel.code }
    }
    val pinnedMessages = remember(channelMessages) {
        channelMessages.filter { it.pinned }
    }
    val listState = rememberLazyListState()
    val timeFormatter = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }

    LaunchedEffect(channelMessages.size) {
        if (channelMessages.isNotEmpty()) {
            listState.animateScrollToItem(channelMessages.lastIndex)
        }
    }

    Scaffold(
        topBar = {
            MediCareTopBar(
                title = "MediCare Live Chat",
                subtitle = "${selectedChannel.label} • Real-Time Firebase Sync",
                onBack = onBack,
                onMenuClick = onOpenDrawer,
                actions = {
                    StatusPill(
                        text = senderRole.replace("_", " "),
                        containerColor = roleContainerColor(senderRole),
                        contentColor = roleContentColor(senderRole)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .imePadding()
                .navigationBarsPadding()
        ) {
            // Channel Switcher Strip
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ChatChannel.entries) { ch ->
                    val count = messages.count { it.channel == ch.code }
                    FilterChip(
                        selected = selectedChannel == ch,
                        onClick = { selectedChannel = ch },
                        label = {
                            Text(
                                text = if (count > 0) "${ch.label} ($count)" else ch.label,
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        leadingIcon = if (ch == ChatChannel.EMERGENCY) {
                            { Icon(Icons.Filled.Emergency, null, tint = MediDanger, modifier = Modifier.size(16.dp)) }
                        } else null,
                        modifier = Modifier.testTag("chat_channel_${ch.code.lowercase()}")
                    )
                }
            }

            // Pinned Announcements Banner
            if (pinnedMessages.isNotEmpty()) {
                val latestPinned = pinnedMessages.last()
                Surface(
                    color = MediTealSoft,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.PushPin, contentDescription = null, tint = MediTeal, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Pinned (${latestPinned.senderName}): ${latestPinned.text}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MediTealDark,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Chat Messages Stream
            if (channelMessages.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(listOf(MediTealSoft, MediInfoBg))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Forum, contentDescription = null, tint = MediTeal, modifier = Modifier.size(30.dp))
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "${selectedChannel.label} Channel",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${selectedChannel.description}\nMessages sync instantly across Patient, Doctor, Nurse & Admin APKs.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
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
                    items(channelMessages, key = { it.id }) { msg ->
                        val isMine = msg.senderUid == currentUid
                        val timeStr = msg.createdAt?.toDate()?.let { timeFormatter.format(it) } ?: "Just now"
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
                        ) {
                            Surface(
                                shape = RoundedCornerShape(
                                    topStart = 18.dp,
                                    topEnd = 18.dp,
                                    bottomStart = if (isMine) 18.dp else 4.dp,
                                    bottomEnd = if (isMine) 4.dp else 18.dp
                                ),
                                color = if (isMine) MediTeal else MaterialTheme.colorScheme.surface,
                                tonalElevation = if (isMine) 0.dp else 2.dp,
                                modifier = Modifier.widthIn(max = 310.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = msg.senderName,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (isMine) Color.White.copy(alpha = 0.22f) else roleContainerColor(msg.senderRole)
                                        ) {
                                            Text(
                                                text = msg.senderRole.replace("_", " "),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isMine) Color.White else roleContentColor(msg.senderRole),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        if (msg.pinned) {
                                            Icon(
                                                Icons.Filled.PushPin,
                                                contentDescription = "Pinned",
                                                tint = if (isMine) Color.White else MediWarning,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = msg.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = timeStr,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isMine) Color.White.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Row {
                                            if (isMainAdmin) {
                                                IconButton(
                                                    onClick = { onTogglePin(msg.id, !msg.pinned) },
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Outlined.PushPin,
                                                        contentDescription = "Pin message",
                                                        tint = if (isMine) Color.White else MediTeal,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                            if (isMine || isMainAdmin) {
                                                IconButton(
                                                    onClick = { onDeleteMessage(msg.id) },
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Outlined.DeleteOutline,
                                                        contentDescription = "Delete message",
                                                        tint = if (isMine) Color.White.copy(alpha = 0.85f) else MediDanger,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Message Composer Bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    if (isMainAdmin) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 6.dp)
                        ) {
                            FilterChip(
                                selected = pinNextMessage,
                                onClick = { pinNextMessage = !pinNextMessage },
                                label = { Text("Pin as Official Admin Notice", style = MaterialTheme.typography.labelSmall) },
                                leadingIcon = { Icon(Icons.Filled.PushPin, null, modifier = Modifier.size(14.dp)) }
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = draftText,
                            onValueChange = { draftText = it },
                            placeholder = { Text("Message as $senderDisplayName...") },
                            singleLine = false,
                            maxLines = 3,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chat_message_input")
                        )
                        FilledIconButton(
                            onClick = {
                                if (draftText.isNotBlank()) {
                                    onSendMessage(selectedChannel, draftText.trim(), isMainAdmin && pinNextMessage)
                                    draftText = ""
                                    pinNextMessage = false
                                }
                            },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = MediTeal,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .size(50.dp)
                                .testTag("chat_send_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send chat message")
                        }
                    }
                }
            }
        }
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
