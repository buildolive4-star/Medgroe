package com.example.navigation

object MediCareRoutes {
    // Auth & Onboarding (Screens 1-4)
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val OTP_VERIFICATION = "otp_verification"
    const val PROFILE_SETUP = "profile_setup"

    // Core Tabs & Dashboard (Screen 5)
    const val DASHBOARD = "dashboard"

    // Doctors & Booking (Screens 6-13)
    const val DOCTOR_SEARCH = "doctor_search"
    const val DOCTOR_DETAILS = "doctor_details/{doctorId}"
    const val APPOINTMENT_BOOKING = "appointment_booking/{doctorId}"
    const val APPOINTMENT_CONFIRMATION = "appointment_confirmation/{appointmentId}"
    const val MY_APPOINTMENTS = "my_appointments"
    const val APPOINTMENT_DETAILS = "appointment_details/{appointmentId}"
    const val OPD_TOKEN = "opd_token/{appointmentId}"
    const val OPD_QUEUE = "opd_queue/{appointmentId}"

    // Records & Labs (Screens 14-17)
    const val MEDICAL_RECORDS = "medical_records"
    const val PRESCRIPTION_DETAILS = "prescription_details/{prescriptionId}"
    const val LAB_REPORTS = "lab_reports"
    const val LAB_REPORT_DETAILS = "lab_report_details/{reportId}"

    // IPD (Screens 18-21)
    const val IPD_DASHBOARD = "ipd_dashboard"
    const val IPD_ADMISSION_DETAILS = "ipd_admission_details"
    const val ROOM_BED_DETAILS = "room_bed_details"
    const val IPD_TREATMENT_TIMELINE = "ipd_treatment_timeline"

    // Billing & Payments (Screens 22-26)
    const val IPD_BILLING = "ipd_billing"
    const val INVOICE_DETAILS = "invoice_details/{invoiceId}"
    const val PAYMENT_PAGE = "payment_page/{invoiceId}"
    const val PAYMENT_SUCCESS = "payment_success/{txnId}"
    const val PAYMENT_HISTORY = "payment_history"

    // Notifications, Profile, Family, Documents, Support, Settings, Emergency (Screens 27-35)
    const val NOTIFICATIONS = "notifications"
    const val PATIENT_PROFILE = "patient_profile"
    const val EDIT_PROFILE = "edit_profile"
    const val FAMILY_MEMBERS = "family_members"
    const val ADD_FAMILY_MEMBER = "add_family_member/{memberId}"
    const val HEALTH_DOCUMENTS = "health_documents"
    const val HELP_SUPPORT = "help_support"
    const val SETTINGS = "settings"
    const val EMERGENCY_SERVICES = "emergency_services"
    const val LIVE_CHAT = "live_chat"

    fun doctorDetails(doctorId: String) = "doctor_details/$doctorId"
    fun appointmentBooking(doctorId: String = "doc_1") = "appointment_booking/$doctorId"
    fun appointmentConfirmation(appointmentId: String) = "appointment_confirmation/$appointmentId"
    fun appointmentDetails(appointmentId: String) = "appointment_details/$appointmentId"
    fun opdToken(appointmentId: String) = "opd_token/$appointmentId"
    fun opdQueue(appointmentId: String) = "opd_queue/$appointmentId"
    fun prescriptionDetails(prescriptionId: String) = "prescription_details/$prescriptionId"
    fun labReportDetails(reportId: String) = "lab_report_details/$reportId"
    fun invoiceDetails(invoiceId: String) = "invoice_details/$invoiceId"
    fun paymentPage(invoiceId: String) = "payment_page/$invoiceId"
    fun paymentSuccess(txnId: String) = "payment_success/$txnId"
    fun addFamilyMember(memberId: String = "new") = "add_family_member/$memberId"
}
