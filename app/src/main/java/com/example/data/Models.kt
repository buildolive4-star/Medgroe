package com.example.data

enum class AppointmentStatus { UPCOMING, COMPLETED, CANCELLED }

enum class ConsultationType(val label: String) {
    OPD("OPD Consultation"),
    FOLLOW_UP("Follow-up Visit")
}

enum class LabResultFlag { NORMAL, HIGH, LOW }

enum class NotificationType(val label: String) {
    APPOINTMENT("Appointment"),
    DOCTOR("Doctor Update"),
    LAB_REPORT("Lab Report"),
    PAYMENT("Payment"),
    ADMISSION("Admission"),
    DISCHARGE("Discharge")
}

enum class PaymentMethod(val label: String, val subtitle: String) {
    UPI("UPI", "GPay, PhonePe, Paytm, BHIM"),
    DEBIT_CARD("Debit Card", "Visa, Mastercard, RuPay"),
    CREDIT_CARD("Credit Card", "Instant EMI & Rewards"),
    NET_BANKING("Net Banking", "HDFC, ICICI, SBI, Axis & more")
}

data class PatientProfile(
    val patientId: String,
    val fullName: String,
    val mobile: String,
    val email: String,
    val dateOfBirth: String,
    val gender: String,
    val bloodGroup: String,
    val address: String,
    val emergencyContactName: String,
    val emergencyContactPhone: String,
    val allergies: String = "No known drug allergies"
)

data class FamilyMember(
    val id: String,
    val name: String,
    val relation: String,
    val age: Int,
    val gender: String,
    val bloodGroup: String,
    val mobile: String
)

data class DoctorReview(
    val id: String,
    val patientName: String,
    val rating: Float,
    val date: String,
    val comment: String
)

data class Doctor(
    val id: String,
    val name: String,
    val specialization: String,
    val department: String,
    val qualification: String,
    val experienceYears: Int,
    val consultationFeeInr: Int,
    val hospitalName: String,
    val clinicName: String = "",
    val availableTime: String,
    val availableToday: Boolean,
    val isFemale: Boolean,
    val rating: Float,
    val reviewCount: Int,
    val about: String,
    val services: List<String>,
    val timeSlots: List<String>,
    val reviews: List<DoctorReview>,
    val locality: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val liveQueueCount: Int = 4
)

data class Appointment(
    val id: String,
    val doctorId: String,
    val doctorName: String,
    val doctorSpecialization: String,
    val doctorDepartment: String,
    val doctorIsFemale: Boolean,
    val patientName: String,
    val patientRelation: String,
    val consultationType: ConsultationType,
    val date: String,
    val timeSlot: String,
    val tokenNumber: String,
    val reason: String,
    val feeInr: Int,
    val status: AppointmentStatus,
    val currentServingToken: Int,
    val myTokenNumberInt: Int,
    val estimatedWaitMins: Int,
    val roomNumber: String
)

data class MedicineItem(
    val name: String,
    val dosage: String,
    val morning: Boolean,
    val afternoon: Boolean,
    val night: Boolean,
    val timingNote: String,
    val duration: String
)

data class Prescription(
    val id: String,
    val title: String,
    val date: String,
    val doctorName: String,
    val doctorQualification: String,
    val department: String,
    val patientName: String,
    val patientId: String,
    val diagnosis: String,
    val symptoms: String,
    val medicines: List<MedicineItem>,
    val labRecommendations: List<String>,
    val followUpDate: String,
    val advice: String,
    val imagePath: String = "",
    val uploadedBy: String = ""
)

data class LabParameter(
    val name: String,
    val result: String,
    val unit: String,
    val referenceRange: String,
    val flag: LabResultFlag
)

data class LabReport(
    val id: String,
    val testName: String,
    val testDate: String,
    val status: String,
    val labName: String,
    val orderedBy: String,
    val sampleType: String,
    val parameters: List<LabParameter>,
    val doctorRemarks: String
)

data class DischargeSummary(
    val id: String,
    val title: String,
    val admissionId: String,
    val admissionDate: String,
    val dischargeDate: String,
    val doctorName: String,
    val department: String,
    val diagnosis: String,
    val summaryNotes: String,
    val followUpInstructions: String
)

data class MedicalHistoryItem(
    val id: String,
    val condition: String,
    val diagnosedDate: String,
    val doctorName: String,
    val status: String,
    val notes: String
)

data class VitalSummary(
    val label: String,
    val value: String,
    val unit: String,
    val status: String,
    val updatedAt: String
)

data class IpdAdmission(
    val admissionId: String,
    val patientName: String,
    val admissionType: String,
    val admissionDate: String,
    val department: String,
    val wardName: String,
    val roomNumber: String,
    val bedNumber: String,
    val roomType: String,
    val dailyChargeInr: Int,
    val roomFacilities: List<String>,
    val assignedDoctor: String,
    val assignedNurse: String,
    val diagnosis: String,
    val status: String
)

data class IpdTimelineEvent(
    val id: String,
    val date: String,
    val time: String,
    val category: String,
    val title: String,
    val description: String,
    val staffName: String
)

data class IpdBillItem(
    val id: String,
    val category: String,
    val description: String,
    val quantityLabel: String,
    val amountInr: Int
)

data class Invoice(
    val invoiceId: String,
    val title: String,
    val date: String,
    val dueDate: String,
    val department: String,
    val items: List<IpdBillItem>,
    val totalAmountInr: Int,
    val paidAmountInr: Int
) {
    val outstandingAmountInr: Int get() = (totalAmountInr - paidAmountInr).coerceAtLeast(0)
    val isPaid: Boolean get() = outstandingAmountInr == 0
}

data class PaymentRecord(
    val transactionId: String,
    val invoiceId: String,
    val invoiceTitle: String,
    val amountInr: Int,
    val method: PaymentMethod,
    val date: String,
    val status: String
)

data class HealthDocument(
    val id: String,
    val name: String,
    val documentType: String,
    val uploadDate: String,
    val fileSize: String,
    val uriString: String = "",
    val summaryNote: String = ""
)

data class AppNotification(
    val id: String,
    val title: String,
    val message: String,
    val timeAgo: String,
    val type: NotificationType,
    val isRead: Boolean
)

data class SupportTicket(
    val id: String,
    val subject: String,
    val category: String,
    val message: String,
    val createdDate: String,
    val status: String
)

data class FaqItem(
    val question: String,
    val answer: String
)

data class AppSettings(
    val darkMode: Boolean = false,
    val appointmentAlerts: Boolean = true,
    val labReportAlerts: Boolean = true,
    val billingAlerts: Boolean = true,
    val smsUpdates: Boolean = true,
    val language: String = "English (India)",
    val shareRecordsWithDoctors: Boolean = true,
    val biometricLockDemo: Boolean = false
)
