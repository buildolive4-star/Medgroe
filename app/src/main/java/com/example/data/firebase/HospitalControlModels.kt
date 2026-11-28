package com.example.data.firebase

import android.util.Base64
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

const val MAIN_ADMIN_EMAIL = "buildolive4@gmail.com"

enum class ChatChannel(val code: String, val label: String, val description: String) {
    GENERAL("GENERAL", "General", "All-Hospital Announcements & Helpdesk"),
    PATIENT_DOCTOR("PATIENT_DOCTOR", "Patient ↔ Doctor", "OPD & Follow-Up Consultation Chat"),
    DOCTOR_NURSE("DOCTOR_NURSE", "Doctor ↔ Nurse", "Ward Handover & Clinical Orders"),
    ADMIN_DESK("ADMIN_DESK", "Admin Desk", "Operations, Billing & Control Room"),
    EMERGENCY("EMERGENCY", "Emergency", "Code Blue & Ambulance Coordination")
}

@Keep
@IgnoreExtraProperties
data class HospitalFeatureConfig(
    // Master Panel Switches
    val patientPanelEnabled: Boolean = true,
    val doctorPanelEnabled: Boolean = true,
    val staffPanelEnabled: Boolean = true,

    // Patient Panel Feature Flags
    val patientBookingEnabled: Boolean = true,
    val patientOpdQueueEnabled: Boolean = true,
    val patientRecordsEnabled: Boolean = true,
    val patientLabReportsEnabled: Boolean = true,
    val patientIpdEnabled: Boolean = true,
    val patientBillingEnabled: Boolean = true,
    val patientFamilyEnabled: Boolean = true,
    val patientEmergencyEnabled: Boolean = true,

    // Doctor Panel Feature Flags
    val doctorOpdQueueEnabled: Boolean = true,
    val doctorPrescriptionEnabled: Boolean = true,
    val doctorIpdRoundsEnabled: Boolean = true,
    val doctorLabOrdersEnabled: Boolean = true,
    val doctorNurseOrdersEnabled: Boolean = true,
    val doctorScheduleLeaveEnabled: Boolean = true,

    // Nurse & Staff Panel Feature Flags
    val staffVitalsEnabled: Boolean = true,
    val staffMedicationEnabled: Boolean = true,
    val staffBedManagementEnabled: Boolean = true,
    val staffEmergencyAlertsEnabled: Boolean = true,
    val staffHeadNurseEnabled: Boolean = true,

    // Cross-Panel Global Features
    val liveChatEnabled: Boolean = true,
    val gpsAutofetchEnabled: Boolean = true,
    val hospitalNoticeBanner: String = "",

    // Admin-Controlled Patient Alert & Messaging Channels (WhatsApp / SMS / In-App)
    val alertWhatsAppEnabled: Boolean = true,
    val alertSmsEnabled: Boolean = true,
    val alertInAppEnabled: Boolean = true,
    val autoSendTokenAlert: Boolean = true,
    val autoSendFollowUpReminders: Boolean = true,

    val updatedByEmail: String = MAIN_ADMIN_EMAIL,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CoAdminAccount(
    @DocumentId val id: String = "",
    val name: String = "",
    val roleLabel: String = "Co-Admin",
    val status: String = "ACTIVE", // ACTIVE or SUSPENDED
    val passwordSalt: String = "",
    val passwordHash: String = "",
    val createdByEmail: String = MAIN_ADMIN_EMAIL,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val active: Boolean get() = status.equals("ACTIVE", ignoreCase = true)
    val suspended: Boolean get() = status.equals("SUSPENDED", ignoreCase = true)
}

@Keep
@IgnoreExtraProperties
data class HospitalChatMessage(
    @DocumentId val id: String = "",
    val channel: String = ChatChannel.GENERAL.code,
    val senderUid: String = "",
    val senderName: String = "",
    val senderRole: String = "PATIENT", // MAIN_ADMIN, CO_ADMIN, DOCTOR, NURSE, STAFF, PATIENT
    val senderEmail: String = "",
    val text: String = "",
    val pinned: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HospitalSyncEvent(
    @DocumentId val id: String = "",
    val eventType: String = "AUDIT_LOG",
    val title: String = "",
    val subtitle: String = "",
    val patientName: String = "",
    val department: String = "",
    val status: String = "ACTIVE",
    val priority: String = "NORMAL",
    val details: String = "",
    val amountInr: Long = 0L,
    val authorUid: String = "",
    val authorName: String = "",
    val authorRole: String = "PATIENT",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

/**
 * Cryptographically strong salted PBKDF2-HMAC-SHA256 password hashing for Co-Admin access.
 * Passwords are NEVER stored or transmitted in plaintext in Firestore.
 */
object CoAdminPasswordHasher {
    private const val ITERATIONS = 12000
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_BYTES = 16

    fun hashPassword(plainPassword: String): Pair<String, String> {
        val salt = ByteArray(SALT_BYTES)
        SecureRandom().nextBytes(salt)
        val derived = deriveKey(plainPassword, salt)
        val saltB64 = Base64.encodeToString(salt, Base64.NO_WRAP)
        val hashB64 = Base64.encodeToString(derived, Base64.NO_WRAP)
        return saltB64 to hashB64
    }

    fun verifyPassword(plainPassword: String, saltB64: String, expectedHashB64: String): Boolean {
        return try {
            val salt = Base64.decode(saltB64, Base64.NO_WRAP)
            val expected = Base64.decode(expectedHashB64, Base64.NO_WRAP)
            val actual = deriveKey(plainPassword, salt)
            MessageDigest.isEqual(actual, expected)
        } catch (_: Exception) {
            false
        }
    }

    private fun deriveKey(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH_BITS)
        return try {
            val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            factory.generateSecret(spec).encoded
        } catch (_: Exception) {
            // Fallback for older JVMs without PBKDF2WithHmacSHA256
            val digest = MessageDigest.getInstance("SHA-256")
            var result = salt + password.toByteArray(Charsets.UTF_8)
            repeat(5000) {
                digest.reset()
                result = digest.digest(result)
            }
            result
        } finally {
            spec.clearPassword()
        }
    }
}
