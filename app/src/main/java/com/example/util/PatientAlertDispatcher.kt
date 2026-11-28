package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.firebase.HospitalFeatureConfig
import java.net.URLEncoder

enum class AlertChannel(val label: String) {
    WHATSAPP("WhatsApp"),
    SMS("SMS"),
    IN_APP("In-App")
}

object PatientAlertDispatcher {

    fun getEnabledChannels(config: HospitalFeatureConfig): List<AlertChannel> = buildList {
        if (config.alertWhatsAppEnabled) add(AlertChannel.WHATSAPP)
        if (config.alertSmsEnabled) add(AlertChannel.SMS)
        if (config.alertInAppEnabled) add(AlertChannel.IN_APP)
    }

    fun normalizeWhatsAppNumber(rawPhone: String, defaultCountryDigits: String = "91"): String {
        val digits = rawPhone.filter { it.isDigit() }
        return when {
            digits.length == 10 -> "$defaultCountryDigits$digits"
            digits.length > 10 -> digits
            else -> digits
        }
    }

    fun buildTokenAlertMessage(
        patientName: String,
        tokenNumber: String,
        doctorName: String,
        clinicOrHospital: String,
        date: String,
        timeSlot: String,
        estimatedWaitMins: Int = 0
    ): String {
        val waitLine = if (estimatedWaitMins > 0) "\nEst. Wait: ~$estimatedWaitMins mins" else ""
        return buildString {
            append("MediCare OPD Token Update\n")
            append("Hello $patientName,\n")
            append("Token Number: $tokenNumber\n")
            append("Doctor: $doctorName\n")
            append("Clinic/Hospital: $clinicOrHospital\n")
            append("Slot: $date • $timeSlot")
            append(waitLine)
            append("\nPlease arrive 10 mins early at the OPD desk.")
        }
    }

    fun buildQueueCallMessage(
        patientName: String,
        tokenNumber: String,
        doctorName: String,
        roomOrClinic: String
    ): String = buildString {
        append("MediCare LIVE OPD Queue Alert\n")
        append("Hello $patientName, Token $tokenNumber is now CALLED!\n")
        append("Please proceed to $doctorName ($roomOrClinic).")
    }

    fun buildFollowUpReminderMessage(
        patientName: String,
        doctorName: String,
        followUpDate: String,
        clinicOrHospital: String,
        notes: String = ""
    ): String = buildString {
        append("MediCare Follow-Up Reminder\n")
        append("Hello $patientName,\n")
        append("Your follow-up with $doctorName at $clinicOrHospital is scheduled for $followUpDate.")
        if (notes.isNotBlank()) {
            append("\nNotes: $notes")
        }
        append("\nReply or open MediCare app to confirm your OPD token.")
    }

    fun buildWhatsAppUriString(rawPhone: String, message: String): String {
        val digits = normalizeWhatsAppNumber(rawPhone)
        val encoded = URLEncoder.encode(message, "UTF-8").replace("+", "%20")
        return if (digits.isNotBlank()) {
            "https://wa.me/$digits?text=$encoded"
        } else {
            "https://wa.me/?text=$encoded"
        }
    }

    fun buildSmsUriString(rawPhone: String): String {
        val clean = rawPhone.filter { it.isDigit() || it == '+' }
        return "smsto:$clean"
    }

    /**
     * Play-policy compliant WhatsApp launch via standard ACTION_VIEW intent (no extra permissions).
     */
    fun launchWhatsApp(
        context: Context,
        phone: String,
        message: String,
        config: HospitalFeatureConfig
    ): Result<String> {
        if (!config.alertWhatsAppEnabled) {
            return Result.failure(IllegalStateException("WhatsApp alerts are currently disabled by Admin."))
        }
        return try {
            val uri = Uri.parse(buildWhatsAppUriString(phone, message))
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            Result.success("WhatsApp message prepared for $phone")
        } catch (e: Exception) {
            Result.failure(IllegalStateException("WhatsApp not available on device: ${e.localizedMessage ?: "error"}"))
        }
    }

    /**
     * Play-policy compliant SMS launch via standard ACTION_SENDTO smsto: intent (ZERO SEND_SMS permission required).
     */
    fun launchSms(
        context: Context,
        phone: String,
        message: String,
        config: HospitalFeatureConfig
    ): Result<String> {
        if (!config.alertSmsEnabled) {
            return Result.failure(IllegalStateException("SMS alerts are currently disabled by Admin."))
        }
        return try {
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse(buildSmsUriString(phone))).apply {
                putExtra("sms_body", message)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            Result.success("SMS message prepared for $phone")
        } catch (e: Exception) {
            Result.failure(IllegalStateException("SMS app not available on device: ${e.localizedMessage ?: "error"}"))
        }
    }
}
