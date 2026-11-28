package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.DemoSeedData
import com.example.data.HmsSeedData
import com.example.data.firebase.CoAdminPasswordHasher
import com.example.data.firebase.HospitalFeatureConfig
import com.example.ui.admin.AdminFeatureControlScreen
import com.example.ui.doctor.DoctorOpdQueueScreen
import com.example.ui.screens.FirebaseAuthGateScreen
import com.example.ui.screens.PatientDashboardScreen
import com.example.ui.theme.MediCareTheme
import com.example.util.PatientAlertDispatcher
import com.example.viewmodel.HmsSuiteUiState
import com.example.viewmodel.MediCareUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Robolectric + Jetpack Compose End-to-End Integration Test Suite
 * Tests all 5 Critical User Journeys (CUJs) + Password Hashing & Admin Alert Gating:
 *
 * CUJ 1: Mobile Number + 6-Digit OTP Primary Login + Secondary Google Sign-In
 * CUJ 2: Patient Dashboard Upfront OPD Queue + Smart Search Autocomplete (Doctor/Clinic/Hospital)
 * CUJ 3: Doctor OPD Queue Tap Patient -> Full Patient Clinical Details Sheet + WhatsApp/SMS Buttons
 * CUJ 4: Admin Pauses WhatsApp & SMS Alerts -> Buttons Hidden & Admin-Paused Banner Shown
 * CUJ 5: Admin Feature Control Center -> Live WhatsApp & SMS Alert Channel Toggles
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-xxhdpi")
class MediCareIntegrationRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    // =========================================================================
    // CUJ 1: Mobile Number OTP Login Flow + Secondary Google Sign-In
    // =========================================================================

    @Test
    fun `cuj1 mobile otp login validates phone sends otp verifies 6 digits and authenticates`() {
        var authSucceeded = false
        var sentPhone = ""
        var verifiedOtp = ""

        composeTestRule.setContent {
            MediCareTheme {
                FirebaseAuthGateScreen(
                    onAuthSuccess = { authSucceeded = true },
                    onSendOtpOverride = { e164Phone, onCodeSent, _ ->
                        sentPhone = e164Phone
                        onCodeSent("test-ver-id-999")
                    },
                    onVerifyOtpOverride = { _, otp, onSuccess, _ ->
                        verifiedOtp = otp
                        onSuccess()
                    }
                )
            }
        }
        composeTestRule.waitForIdle()

        // Secondary Google Sign-In button must still be available underneath
        composeTestRule.onNodeWithTag("secondary_google_signin_button")
            .performScrollTo()
            .assertIsDisplayed()

        // Invalid short phone shows error
        composeTestRule.onNodeWithTag("otp_mobile_input")
            .performScrollTo()
            .performTextInput("12345")
        composeTestRule.onNodeWithTag("otp_send_button")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()
        assertEquals("", sentPhone)
        assertFalse(authSucceeded)

        // Complete valid 10-digit mobile number -> Send OTP
        composeTestRule.onNodeWithTag("otp_mobile_input").performTextInput("67890")
        composeTestRule.onNodeWithTag("otp_send_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals("+911234567890", sentPhone)

        // Enter 6-digit OTP and verify
        composeTestRule.onNodeWithTag("otp_code_input")
            .performScrollTo()
            .performTextInput("654321")
        composeTestRule.onNodeWithTag("otp_verify_button")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()

        assertEquals("654321", verifiedOtp)
        assertTrue("Expected OTP login to invoke onAuthSuccess", authSucceeded)
    }

    // =========================================================================
    // CUJ 2: Patient Dashboard Upfront OPD Queue + Smart Search Autocomplete
    // =========================================================================

    @Test
    fun `cuj2 patient dashboard shows upfront live opd queue and smart search clinic hospital suggestions`() {
        var searchedQuery = ""
        val patientState = MediCareUiState()

        composeTestRule.setContent {
            MediCareTheme {
                PatientDashboardScreen(
                    uiState = patientState,
                    featureConfig = HospitalFeatureConfig(
                        alertWhatsAppEnabled = true,
                        alertSmsEnabled = true
                    ),
                    onOpenDrawer = null,
                    onOpenNotifications = {},
                    onOpenProfile = {},
                    onBookDoctor = {},
                    onSearchDoctorsWithQuery = { searchedQuery = it },
                    onSelectDoctorFromSearch = {},
                    onOpenOpdToken = {},
                    onOpenLabReports = {},
                    onOpenIpdDashboard = {},
                    onOpenAppointmentDetails = {},
                    onOpenAllAppointments = {},
                    onOpenPrescription = {},
                    onOpenLabReportDetails = {},
                    onOpenMedicalRecords = {},
                    onOpenBilling = {},
                    onOpenEmergency = {},
                    onPharmacyHint = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        // 1. Upfront Live OPD & Queue card visible immediately with token OPD-108
        composeTestRule.onNodeWithTag("upfront_opd_queue_card").assertIsDisplayed()
        composeTestRule.onNodeWithText("OPD-108", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("dashboard_opd_whatsapp_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dashboard_opd_sms_btn").assertIsDisplayed()

        // 2. Smart Search Bar autocomplete by Clinic Name ("HeartBeat")
        val clinicTitle = "HeartBeat Cardiac Clinic • Indiranagar"
        val clinicSuggestionTag = "search_suggestion_clinic_${clinicTitle.hashCode()}"
        composeTestRule.onNodeWithTag("patient_smart_search_input").performTextInput("HeartBeat")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("patient_search_suggestions_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag(clinicSuggestionTag).assertIsDisplayed()

        // 3. Clicking the clinic suggestion routes with clinic query
        composeTestRule.onNodeWithTag(clinicSuggestionTag).performClick()
        composeTestRule.waitForIdle()
        assertTrue(
            "Expected searchedQuery to contain HeartBeat Cardiac Clinic, got: $searchedQuery",
            searchedQuery.contains("HeartBeat Cardiac Clinic", ignoreCase = true)
        )
    }

    // =========================================================================
    // CUJ 3: Doctor OPD Queue Tap Patient -> Full Info Sheet + WhatsApp/SMS
    // =========================================================================

    @Test
    fun `cuj3 tapping patient in doctor opd queue opens full clinical details sheet with alerts`() {
        val hmsState = HmsSuiteUiState(
            opdQueue = HmsSeedData.doctorOpdQueue,
            featureConfig = HospitalFeatureConfig(
                alertWhatsAppEnabled = true,
                alertSmsEnabled = true
            )
        )

        composeTestRule.setContent {
            MediCareTheme {
                DoctorOpdQueueScreen(
                    uiState = hmsState,
                    onOpenDrawer = null,
                    onCallPatient = {},
                    onStartConsult = {},
                    onSkipPatient = {},
                    onMarkCompleted = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        // Banner confirms Admin alert channels are active
        composeTestRule.onNodeWithTag("doctor_queue_alert_channel_banner").assertIsDisplayed()

        // Tap first patient card (Rohan Sharma - APT-2026-9041)
        composeTestRule.onNodeWithTag("queue_patient_card_APT-2026-9041").performClick()
        composeTestRule.waitForIdle()

        // Full Patient Details ModalBottomSheet opens with complete clinical data
        composeTestRule.onNodeWithTag("patient_queue_full_details_sheet").assertIsDisplayed()
        assertTrue(composeTestRule.onAllNodesWithText("Penicillin (Mild Rash)", substring = true).fetchSemanticsNodes().isNotEmpty())
        assertTrue(composeTestRule.onAllNodesWithText("118/76 mmHg", substring = true).fetchSemanticsNodes().isNotEmpty())
        assertTrue(composeTestRule.onAllNodesWithText("Rosuvas 5mg HS", substring = true).fetchSemanticsNodes().isNotEmpty())
        assertTrue(composeTestRule.onAllNodesWithText("Paid • ₹900 (UPI)", substring = true).fetchSemanticsNodes().isNotEmpty())

        // Admin-enabled WhatsApp and SMS Token Alert buttons exist
        composeTestRule.onNodeWithTag("sheet_token_whatsapp_btn").assertExists()
        composeTestRule.onNodeWithTag("sheet_token_sms_btn").assertExists()
        composeTestRule.onNodeWithTag("sheet_followup_whatsapp_btn").assertExists()
        composeTestRule.onNodeWithTag("sheet_followup_sms_btn").assertExists()
    }

    // =========================================================================
    // CUJ 4: Admin Pauses WhatsApp & SMS -> Buttons Hidden & Banner Shown
    // =========================================================================

    @Test
    fun `cuj4 when admin disables whatsapp and sms alerts sheet hides dispatch buttons and shows paused banner`() {
        val pausedConfig = HospitalFeatureConfig(
            alertWhatsAppEnabled = false,
            alertSmsEnabled = false,
            alertInAppEnabled = true
        )
        val hmsState = HmsSuiteUiState(
            opdQueue = HmsSeedData.opdQueue,
            featureConfig = pausedConfig
        )

        composeTestRule.setContent {
            MediCareTheme {
                DoctorOpdQueueScreen(
                    uiState = hmsState,
                    onOpenDrawer = null,
                    onCallPatient = {},
                    onStartConsult = {},
                    onSkipPatient = {},
                    onMarkCompleted = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("queue_patient_card_APT-2026-9041").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("patient_queue_full_details_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithTag("sheet_token_whatsapp_btn").assertDoesNotExist()
        composeTestRule.onNodeWithTag("sheet_token_sms_btn").assertDoesNotExist()
        composeTestRule.onNodeWithTag("sheet_token_alerts_paused_banner").assertExists()

        // Also verify Dispatcher itself enforces Admin policy at runtime
        val context = ApplicationProvider.getApplicationContext<Context>()
        val waResult = PatientAlertDispatcher.launchWhatsApp(context, "+919820411223", "Test", pausedConfig)
        val smsResult = PatientAlertDispatcher.launchSms(context, "+919820411223", "Test", pausedConfig)
        assertTrue(waResult.isFailure)
        assertTrue(smsResult.isFailure)
    }

    // =========================================================================
    // CUJ 5: Admin Feature Control Center Toggles WhatsApp & SMS Live
    // =========================================================================

    @Test
    fun `cuj5 main admin toggles whatsapp and sms alert channels in feature control screen`() {
        var latestSavedConfig: HospitalFeatureConfig? = null
        val adminState = HmsSuiteUiState(
            isMainAdmin = true,
            featureConfig = HospitalFeatureConfig(
                alertWhatsAppEnabled = true,
                alertSmsEnabled = true
            )
        )

        composeTestRule.setContent {
            MediCareTheme {
                AdminFeatureControlScreen(
                    uiState = adminState,
                    onBack = {},
                    onSaveFeatureConfig = { latestSavedConfig = it }
                )
            }
        }
        composeTestRule.waitForIdle()

        // Toggle WhatsApp OFF
        composeTestRule.onNodeWithTag("admin_toggle_whatsapp")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()
        val afterWhatsapp = latestSavedConfig
        assertNotNull(afterWhatsapp)
        assertFalse("Expected Admin toggle to turn WhatsApp OFF", afterWhatsapp!!.alertWhatsAppEnabled)
        assertTrue("Expected SMS to remain ON", afterWhatsapp.alertSmsEnabled)

        // Toggle SMS OFF
        composeTestRule.onNodeWithTag("admin_toggle_sms")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()
        val afterSms = latestSavedConfig
        assertNotNull(afterSms)
        assertFalse("Expected Admin toggle to turn SMS OFF", afterSms!!.alertSmsEnabled)
    }

    // =========================================================================
    // Security Helper Integration Test: PBKDF2 Co-Admin Password Hashing
    // =========================================================================

    @Test
    fun `coAdminPasswordHasher verifies valid password and rejects wrong password`() {
        val (salt, hash) = CoAdminPasswordHasher.hashPassword("MediCare#2026")
        assertTrue(salt.isNotBlank())
        assertTrue(hash.isNotBlank())
        assertTrue(CoAdminPasswordHasher.verifyPassword("MediCare#2026", salt, hash))
        assertFalse(CoAdminPasswordHasher.verifyPassword("WrongPass123", salt, hash))
        assertFalse(CoAdminPasswordHasher.verifyPassword("MediCare#2026", "invalid-base64", hash))
    }
}
