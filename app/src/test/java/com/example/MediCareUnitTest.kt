package com.example

import com.example.data.DemoSeedData
import com.example.data.HmsSeedData
import com.example.data.firebase.HospitalFeatureConfig
import com.example.data.firebase.PhoneOtpAuthHelper
import com.example.util.AlertChannel
import com.example.util.PatientAlertDispatcher
import com.example.util.SearchSuggestionType
import com.example.util.SmartSearchEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pure JVM Unit Test Suite covering MediCare HMS Core Business Logic:
 * 1. Mobile OTP Phone Number Normalization & Validation (PhoneOtpAuthHelper)
 * 2. Smart Autocomplete Search Engine across Doctor / Clinic / Hospital / Department (SmartSearchEngine)
 * 3. Admin-Controlled WhatsApp / SMS Alert Builder & Channel Gating (PatientAlertDispatcher)
 * 4. Seed Clinical Dataset Integrity (DemoSeedData & HmsSeedData)
 */
class MediCareUnitTest {

    // =========================================================================
    // 1. Mobile OTP Auth Helper Tests
    // =========================================================================

    @Test
    fun `normalizeToE164 formats standard 10-digit Indian mobile number`() {
        assertEquals("+919876543210", PhoneOtpAuthHelper.normalizeToE164("+91", "9876543210"))
    }

    @Test
    fun `normalizeToE164 strips spaces dashes and leading zero`() {
        assertEquals("+919876543210", PhoneOtpAuthHelper.normalizeToE164("+91", "098765-43210"))
        assertEquals("+14155552671", PhoneOtpAuthHelper.normalizeToE164("+1", "415 555 2671"))
    }

    @Test
    fun `normalizeToE164 preserves already valid E164 input`() {
        assertEquals("+919820411223", PhoneOtpAuthHelper.normalizeToE164("+1", "+91 98204 11223"))
    }

    @Test
    fun `normalizeToE164 rejects empty or too short numbers`() {
        assertNull(PhoneOtpAuthHelper.normalizeToE164("+91", ""))
        assertNull(PhoneOtpAuthHelper.normalizeToE164("+91", "12345"))
        assertNull(PhoneOtpAuthHelper.normalizeToE164("+91", "+911234"))
    }

    @Test
    fun `isValidOtp accepts exactly 6 numeric digits only`() {
        assertTrue(PhoneOtpAuthHelper.isValidOtp("123456"))
        assertTrue(PhoneOtpAuthHelper.isValidOtp(" 009876 "))
        assertFalse(PhoneOtpAuthHelper.isValidOtp("12345"))
        assertFalse(PhoneOtpAuthHelper.isValidOtp("1234567"))
        assertFalse(PhoneOtpAuthHelper.isValidOtp("12a456"))
        assertFalse(PhoneOtpAuthHelper.isValidOtp(""))
    }

    @Test
    fun `maskPhone hides middle digits cleanly`() {
        assertEquals("+919 •••• 3210", PhoneOtpAuthHelper.maskPhone("+919876543210"))
        assertEquals("12345", PhoneOtpAuthHelper.maskPhone("12345"))
    }

    @Test
    fun `friendlyPhoneError maps known Firebase auth errors cleanly`() {
        val opNotAllowed = PhoneOtpAuthHelper.friendlyPhoneError(Exception("OPERATION_NOT_ALLOWED"))
        assertTrue(opNotAllowed.contains("Firebase Console", ignoreCase = true))

        val invalidCode = PhoneOtpAuthHelper.friendlyPhoneError(Exception("INVALID_VERIFICATION_CODE"))
        assertTrue(invalidCode.contains("Incorrect OTP", ignoreCase = true))

        val expired = PhoneOtpAuthHelper.friendlyPhoneError(Exception("SESSION_EXPIRED"))
        assertTrue(expired.contains("expired", ignoreCase = true))

        val billing = PhoneOtpAuthHelper.friendlyPhoneError(Exception("BILLING_NOT_ENABLED"))
        assertTrue(billing.contains("Test Phone Numbers", ignoreCase = true))
    }

    // =========================================================================
    // 2. Smart Search Engine Tests (Doctor + Clinic + Hospital + Department)
    // =========================================================================

    @Test
    fun `buildSuggestions returns popular doctor clinic and hospital suggestions on blank query`() {
        val suggestions = SmartSearchEngine.buildSuggestions(DemoSeedData.doctors, "")
        assertTrue(suggestions.isNotEmpty())
        assertTrue(suggestions.any { it.type == SearchSuggestionType.DOCTOR })
        assertTrue(suggestions.any { it.type == SearchSuggestionType.CLINIC })
        assertTrue(suggestions.any { it.type == SearchSuggestionType.HOSPITAL })
    }

    @Test
    fun `buildSuggestions matches clinic name accurately`() {
        val suggestions = SmartSearchEngine.buildSuggestions(DemoSeedData.doctors, "HeartBeat")
        val clinicMatch = suggestions.firstOrNull { it.type == SearchSuggestionType.CLINIC }
        assertNotNull("Expected Clinic suggestion for HeartBeat", clinicMatch)
        assertTrue(clinicMatch!!.title.contains("HeartBeat Cardiac Clinic", ignoreCase = true))
    }

    @Test
    fun `buildSuggestions matches hospital name accurately`() {
        val suggestions = SmartSearchEngine.buildSuggestions(DemoSeedData.doctors, "Apex Ortho")
        val hospitalMatch = suggestions.firstOrNull { it.type == SearchSuggestionType.HOSPITAL }
        assertNotNull("Expected Hospital suggestion for Apex Ortho", hospitalMatch)
        assertTrue(hospitalMatch!!.title.contains("Apex Ortho", ignoreCase = true))
    }

    @Test
    fun `buildSuggestions matches doctor name and deduplicates results`() {
        val suggestions = SmartSearchEngine.buildSuggestions(DemoSeedData.doctors, "Deshmukh")
        val docMatches = suggestions.filter { it.type == SearchSuggestionType.DOCTOR }
        assertEquals(1, docMatches.size)
        assertEquals("Dr. Priya Deshmukh", docMatches.first().title)
        assertEquals("doc_2", docMatches.first().doctorId)
    }

    @Test
    fun `filterDoctors supports searching by clinic name and hospital name`() {
        val byClinic = SmartSearchEngine.filterDoctors(DemoSeedData.doctors, "LittleSteps")
        assertEquals(1, byClinic.size)
        assertEquals("Dr. Ananya Iyer", byClinic.first().name)

        val byHospital = SmartSearchEngine.filterDoctors(DemoSeedData.doctors, "NeuroPlus")
        assertEquals(1, byHospital.size)
        assertEquals("Dr. Siddharth Verma", byHospital.first().name)
    }

    @Test
    fun `filterDoctors applies department availability and sorting`() {
        val sortedByFee = SmartSearchEngine.filterDoctors(
            doctors = DemoSeedData.doctors,
            query = "",
            availableTodayOnly = true,
            sortOption = "Fee: Low to High"
        )
        assertTrue(sortedByFee.isNotEmpty())
        assertTrue(sortedByFee.all { it.availableToday })
        assertTrue(sortedByFee.zipWithNext().all { (a, b) -> a.consultationFeeInr <= b.consultationFeeInr })

        val sortedByExp = SmartSearchEngine.filterDoctors(
            doctors = DemoSeedData.doctors,
            query = "",
            sortOption = "Experience"
        )
        assertTrue(sortedByExp.zipWithNext().all { (a, b) -> a.experienceYears >= b.experienceYears })
    }

    // =========================================================================
    // 3. Patient Alert Dispatcher & Admin Channel Control Tests
    // =========================================================================

    @Test
    fun `getEnabledChannels respects Admin feature config flags`() {
        val allOn = HospitalFeatureConfig(
            alertWhatsAppEnabled = true,
            alertSmsEnabled = true,
            alertInAppEnabled = true
        )
        assertEquals(
            listOf(AlertChannel.WHATSAPP, AlertChannel.SMS, AlertChannel.IN_APP),
            PatientAlertDispatcher.getEnabledChannels(allOn)
        )

        val whatsappOnly = HospitalFeatureConfig(
            alertWhatsAppEnabled = true,
            alertSmsEnabled = false,
            alertInAppEnabled = false
        )
        assertEquals(listOf(AlertChannel.WHATSAPP), PatientAlertDispatcher.getEnabledChannels(whatsappOnly))

        val allOff = HospitalFeatureConfig(
            alertWhatsAppEnabled = false,
            alertSmsEnabled = false,
            alertInAppEnabled = false
        )
        assertTrue(PatientAlertDispatcher.getEnabledChannels(allOff).isEmpty())
    }

    @Test
    fun `normalizeWhatsAppNumber formats 10-digit and country-coded phone numbers`() {
        assertEquals("919820411223", PatientAlertDispatcher.normalizeWhatsAppNumber("9820411223"))
        assertEquals("919820411223", PatientAlertDispatcher.normalizeWhatsAppNumber("+91 98204 11223"))
    }

    @Test
    fun `token queue and follow-up messages include all critical details`() {
        val tokenMsg = PatientAlertDispatcher.buildTokenAlertMessage(
            patientName = "Rohan Sharma",
            tokenNumber = "OPD-108",
            doctorName = "Dr. Rajesh Kulkarni",
            clinicOrHospital = "HeartBeat Cardiac Clinic",
            date = "Today",
            timeSlot = "10:30 AM",
            estimatedWaitMins = 12
        )
        assertTrue(tokenMsg.contains("Rohan Sharma"))
        assertTrue(tokenMsg.contains("OPD-108"))
        assertTrue(tokenMsg.contains("Dr. Rajesh Kulkarni"))
        assertTrue(tokenMsg.contains("HeartBeat Cardiac Clinic"))
        assertTrue(tokenMsg.contains("~12 mins"))

        val callMsg = PatientAlertDispatcher.buildQueueCallMessage(
            patientName = "Rohan Sharma",
            tokenNumber = "OPD-108",
            doctorName = "Dr. Rajesh Kulkarni",
            roomOrClinic = "OPD Room 304"
        )
        assertTrue(callMsg.contains("OPD-108"))
        assertTrue(callMsg.contains("CALLED"))

        val followUpMsg = PatientAlertDispatcher.buildFollowUpReminderMessage(
            patientName = "Rohan Sharma",
            doctorName = "Dr. Rajesh Kulkarni",
            followUpDate = "28 Nov 2026",
            clinicOrHospital = "HeartBeat Cardiac Clinic",
            notes = "Bring fasting lipid report"
        )
        assertTrue(followUpMsg.contains("28 Nov 2026"))
        assertTrue(followUpMsg.contains("Bring fasting lipid report"))
    }

    @Test
    fun `buildWhatsAppUriString and buildSmsUriString construct Play-compliant URIs`() {
        val waUri = PatientAlertDispatcher.buildWhatsAppUriString("+91 98204 11223", "Token OPD-108 Ready")
        assertTrue(waUri.startsWith("https://wa.me/919820411223?text="))
        assertTrue(waUri.contains("OPD-108"))

        val smsUri = PatientAlertDispatcher.buildSmsUriString("+91 98204 11223")
        assertEquals("smsto:+919820411223", smsUri)
    }

    // =========================================================================
    // 4. Clinical Seed Data Completeness Tests
    // =========================================================================

    @Test
    fun `all seeded doctors have clinicName and hospitalName populated`() {
        assertTrue(DemoSeedData.doctors.size >= 6)
        assertTrue(DemoSeedData.doctors.all { it.clinicName.isNotBlank() && it.hospitalName.isNotBlank() })
    }

    @Test
    fun `all seeded OPD queue patients contain full clinical details for instant inspection`() {
        assertTrue(HmsSeedData.doctorOpdQueue.isNotEmpty())
        HmsSeedData.doctorOpdQueue.forEach { item ->
            assertTrue("Missing phone for ${item.patientName}", item.phone.isNotBlank())
            assertTrue("Missing BP for ${item.patientName}", item.lastBp.isNotBlank())
            assertTrue("Missing pulse for ${item.patientName}", item.lastPulse.isNotBlank())
            assertTrue("Missing SpO2 for ${item.patientName}", item.lastSpo2.isNotBlank())
            assertTrue("Missing clinicName for ${item.patientName}", item.clinicName.isNotBlank())
            assertTrue("Missing followUpDate for ${item.patientName}", item.followUpDate.isNotBlank())
            assertTrue("Missing paymentStatus for ${item.patientName}", item.paymentStatus.isNotBlank())
        }
    }
}
