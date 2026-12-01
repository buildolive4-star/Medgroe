package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.firebase.HospitalFeatureConfig
import com.example.ui.theme.*
import com.example.util.PatientAlertDispatcher

private val WhatsAppGreen = Color(0xFF1B8A4B)
private val WhatsAppBg = Color(0xFFE7F6ED)
private val SmsBlue = Color(0xFF1565C0)
private val SmsBg = Color(0xFFE8F1FC)

/**
 * Reusable Admin-controlled WhatsApp & SMS alert action strip.
 * Dynamically shows/hides WhatsApp and SMS buttons according to Main Admin's HospitalFeatureConfig.
 */
@Composable
fun PatientAlertActionRow(
    featureConfig: HospitalFeatureConfig,
    recipientPhone: String,
    messageText: String,
    whatsAppLabel: String = "WhatsApp",
    smsLabel: String = "SMS Alert",
    tagPrefix: String = "alert",
    onFeedback: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val waOn = featureConfig.alertWhatsAppEnabled
    val smsOn = featureConfig.alertSmsEnabled

    if (!waOn && !smsOn) {
        Surface(
            color = MediWarningBg,
            shape = RoundedCornerShape(12.dp),
            modifier = modifier
                .fillMaxWidth()
                .testTag("${tagPrefix}_alerts_paused_banner")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.NotificationsOff,
                    contentDescription = null,
                    tint = MediWarning,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "WhatsApp & SMS alerts are currently paused by Hospital Admin.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MediNavy,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        return
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (waOn) {
            FilledTonalButton(
                onClick = {
                    val result = PatientAlertDispatcher.launchWhatsApp(
                        context = context,
                        phone = recipientPhone,
                        message = messageText,
                        config = featureConfig
                    )
                    onFeedback(result.getOrElse { it.message ?: "Unable to open WhatsApp" })
                },
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = WhatsAppBg,
                    contentColor = WhatsAppGreen
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("${tagPrefix}_whatsapp_btn")
            ) {
                Icon(Icons.Filled.Chat, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = whatsAppLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }
        }
        if (smsOn) {
            OutlinedButton(
                onClick = {
                    val result = PatientAlertDispatcher.launchSms(
                        context = context,
                        phone = recipientPhone,
                        message = messageText,
                        config = featureConfig
                    )
                    onFeedback(result.getOrElse { it.message ?: "Unable to open SMS" })
                },
                border = BorderStroke(1.dp, SmsBlue.copy(alpha = 0.45f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = SmsBg.copy(alpha = 0.6f),
                    contentColor = SmsBlue
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("${tagPrefix}_sms_btn")
            ) {
                Icon(Icons.Filled.Sms, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = smsLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }
        }
    }
}
