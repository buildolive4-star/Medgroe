package com.example.data

enum class ActivePortal(val title: String, val subtitle: String) {
    HUB("MediCare HMS", "Select Hospital Portal"),
    PATIENT("MediCare Patient", "Appointments, OPD, Records & IPD"),
    DOCTOR("MediCare Doctor", "EMR, OPD Queue, Prescriptions & Rounds"),
    STAFF("MediCare Staff", "Nursing Care, Vitals, Wards & Roster"),
    ADMIN("MediCare Admin", "Complete Hospital ERP Control")
}

enum class StaffRole(val label: String) {
    NURSE("Nurse"),
    HEAD_NURSE("Head Nurse"),
    HOSPITAL_STAFF("Receptionist / Staff")
}

enum class PatientCondition(val label: String) {
    STABLE("Stable"),
    OBSERVATION("Observation"),
    CRITICAL("Critical")
}

enum class BedStatus(val label: String) {
    AVAILABLE("Available"),
    OCCUPIED("Occupied"),
    RESERVED("Reserved"),
    CLEANING("Cleaning"),
    MAINTENANCE("Maintenance")
}

enum class QueueStatus(val label: String) {
    WAITING("Waiting"),
    CALLED("Called"),
    IN_CONSULTATION("In Consultation"),
    COMPLETED("Completed"),
    SKIPPED("Skipped"),
    CANCELLED("Cancelled")
}

enum class PriorityLevel(val label: String) {
    NORMAL("Normal"),
    URGENT("Urgent"),
    CRITICAL("Critical")
}

enum class MedAdminStatus(val label: String) {
    PENDING("Pending"),
    GIVEN("Given"),
    MISSED("Missed"),
    HELD("Held"),
    REFUSED("Refused")
}

data class DoctorAccountProfile(
    val doctorId: String,
    val fullName: String,
    val qualification: String,
    val specialization: String,
    val registrationNumber: String,
    val department: String,
    val hospitalName: String,
    val consultationFeeInr: Int,
    val opdTiming: String,
    val mobile: String,
    val email: String,
    val shiftStatus: String = "On Duty • Morning OPD",
    val clinicAddress: String = "MediCare Multi-Specialty Hospital, MG Road, Bengaluru"
)

data class DoctorOpdItem(
    val appointmentId: String,
    val tokenNumber: String,
    val patientId: String,
    val patientName: String,
    val age: Int,
    val gender: String,
    val bloodGroup: String,
    val allergies: String,
    val department: String,
    val date: String,
    val timeSlot: String,
    val consultationType: String,
    val reason: String,
    val waitingMins: Int,
    val status: QueueStatus,
    val isToday: Boolean = true,
    val phone: String = "+91 98765 43210",
    val lastBp: String = "124/80 mmHg",
    val lastPulse: String = "76 bpm",
    val lastSpo2: String = "99%",
    val lastTemp: String = "98.4°F",
    val chronicConditions: String = "Essential Hypertension (Managed)",
    val currentMedications: String = "Telmisartan 40mg OD • Vitamin D3 Weekly",
    val lastVisitDate: String = "18 Oct 2026",
    val followUpDate: String = "26 Dec 2026",
    val clinicName: String = "MediCare Heart & OPD Clinic",
    val paymentStatus: String = "Paid • ₹900"
)

data class ConsultationRecord(
    val id: String,
    val patientId: String,
    val patientName: String,
    val date: String,
    val department: String,
    val chiefComplaint: String,
    val symptoms: String,
    val bp: String,
    val pulse: String,
    val temp: String,
    val spo2: String,
    val primaryDiagnosis: String,
    val secondaryDiagnosis: String,
    val clinicalNotes: String,
    val treatmentPlan: String,
    val followUpDate: String
)

data class DoctorPrescriptionRecord(
    val id: String,
    val patientName: String,
    val patientId: String,
    val ageGender: String,
    val date: String,
    val diagnosis: String,
    val symptoms: String,
    val medicines: List<MedicineItem>,
    val labRecommendations: String,
    val advice: String,
    val followUpDate: String,
    val imagePath: String = "",
    val uploadedBy: String = ""
)

data class IpdPatientCase(
    val admissionId: String,
    val patientId: String,
    val patientName: String,
    val age: Int,
    val gender: String,
    val bloodGroup: String,
    val allergies: String,
    val ward: String,
    val roomNumber: String,
    val bedNumber: String,
    val admissionDate: String,
    val diagnosis: String,
    val assignedDoctor: String,
    val assignedNurse: String,
    val condition: PatientCondition,
    val lastExam: String,
    val nextReview: String,
    val roundCompletedToday: Boolean = false,
    val treatmentGoals: String = "Stabilize vitals, telemetry monitoring, step-down medication.",
    val dietAdvice: String = "Low-sodium DASH soft diet, 2L fluid monitoring.",
    val monitoringPlan: String = "4-hourly BP, SpO2, Pulse & ECG check."
)

data class ProgressNoteItem(
    val id: String,
    val patientId: String,
    val patientName: String,
    val dateTime: String,
    val condition: PatientCondition,
    val symptoms: String,
    val observations: String,
    val diagnosisUpdate: String,
    val treatmentResponse: String,
    val medicineChanges: String,
    val nextPlan: String,
    val author: String
)

data class LabOrderItem(
    val id: String,
    val patientName: String,
    val patientId: String,
    val doctorName: String,
    val category: String,
    val testName: String,
    val priority: PriorityLevel,
    val notes: String,
    val date: String,
    val status: String,
    val summary: String = "Pending lab verification",
    val isAbnormal: Boolean = false,
    val doctorRemarks: String = "",
    val reviewed: Boolean = false
)

data class NurseInstructionItem(
    val id: String,
    val patientName: String,
    val wardRoomBed: String,
    val doctorName: String,
    val category: String,
    val details: String,
    val priority: PriorityLevel,
    val startDate: String,
    val endDate: String,
    val status: String, // Pending, Acknowledged, Completed
    val completionNote: String = ""
)

data class PatientVitalReading(
    val id: String,
    val patientId: String,
    val patientName: String,
    val bpSystolic: Int,
    val bpDiastolic: Int,
    val pulse: Int,
    val tempF: Float,
    val spo2: Int,
    val respRate: Int,
    val bloodSugar: Int,
    val weightKg: Float,
    val recordedAt: String,
    val recordedBy: String,
    val notes: String = ""
) {
    val isAbnormal: Boolean
        get() = bpSystolic >= 140 || bpDiastolic >= 90 || spo2 < 95 || tempF >= 100.0f || pulse > 105 || bloodSugar > 180
}

data class MedicationTask(
    val id: String,
    val patientId: String,
    val patientName: String,
    val ward: String,
    val medicineName: String,
    val dosage: String,
    val route: String,
    val schedulePeriod: String, // Morning, Afternoon, Evening, Night
    val scheduledTime: String,
    val instructions: String,
    val status: MedAdminStatus,
    val statusNote: String = ""
)

data class NursingNoteItem(
    val id: String,
    val patientName: String,
    val dateTime: String,
    val condition: PatientCondition,
    val observations: String,
    val careProvided: String,
    val patientResponse: String,
    val author: String
)

data class CareChecklistTask(
    val id: String,
    val patientName: String,
    val taskName: String,
    val dueTime: String,
    val assignedNurse: String,
    val completed: Boolean,
    val note: String = ""
)

data class HospitalBedItem(
    val id: String,
    val ward: String,
    val roomNumber: String,
    val bedNumber: String,
    val bedType: String,
    val status: BedStatus,
    val patientName: String = "",
    val admissionId: String = ""
)

data class TransferRequestItem(
    val id: String,
    val patientName: String,
    val fromLocation: String,
    val toLocation: String,
    val reason: String,
    val doctorApproved: Boolean,
    val status: String
)

data class EmergencyAlertItem(
    val id: String,
    val patientName: String,
    val patientId: String,
    val location: String,
    val alertType: String,
    val priority: PriorityLevel,
    val time: String,
    val status: String, // Active, Acknowledged, Resolved
    val responseNote: String = ""
)

data class LeaveRequestItem(
    val id: String,
    val staffName: String,
    val roleLabel: String,
    val leaveType: String,
    val startDate: String,
    val endDate: String,
    val reason: String,
    val status: String
)

data class ScheduleDayItem(
    val day: String,
    val shiftOrOpdTime: String,
    val wardOrClinic: String,
    val totalSlots: Int,
    val bookedSlots: Int,
    val isAvailable: Boolean
)

data class StaffMemberItem(
    val employeeId: String,
    val name: String,
    val designation: String,
    val department: String,
    val qualification: String,
    val ward: String,
    val shift: String,
    val mobile: String,
    val joiningDate: String,
    val attendanceStatus: String,
    val checkIn: String,
    val checkOut: String,
    val active: Boolean = true
)

data class DepartmentItem(
    val id: String,
    val name: String,
    val headDoctor: String,
    val doctorCount: Int,
    val staffCount: Int,
    val active: Boolean = true
)

data class PharmacyItem(
    val id: String,
    val name: String,
    val batchNumber: String,
    val manufacturer: String,
    val stockQty: Int,
    val purchasePriceInr: Int,
    val sellingPriceInr: Int,
    val expiryDate: String,
    val isExpired: Boolean = false
)

data class InventoryAssetItem(
    val id: String,
    val name: String,
    val category: String,
    val stockQty: Int,
    val unit: String,
    val supplier: String,
    val purchaseDate: String,
    val expiryDate: String
)

data class AmbulanceItem(
    val id: String,
    val vehicleNumber: String,
    val driverName: String,
    val driverPhone: String,
    val location: String,
    val status: String // Available, Dispatched, Maintenance
)

data class PayrollEntry(
    val id: String,
    val employeeId: String,
    val employeeName: String,
    val department: String,
    val basicSalaryInr: Int,
    val allowancesInr: Int,
    val deductionsInr: Int,
    val paid: Boolean
) {
    val netSalaryInr: Int get() = basicSalaryInr + allowancesInr - deductionsInr
}

data class ExpenseEntry(
    val id: String,
    val title: String,
    val category: String,
    val amountInr: Int,
    val date: String,
    val paymentMethod: String,
    val description: String
)

data class RolePermissionRow(
    val roleName: String,
    val canView: Boolean,
    val canCreate: Boolean,
    val canEdit: Boolean,
    val canDelete: Boolean,
    val canApprove: Boolean
)

data class AuditLogEntry(
    val id: String,
    val userName: String,
    val employeeId: String,
    val action: String,
    val module: String,
    val timestamp: String,
    val ipAddress: String
)

data class AdminPatientRow(
    val patientId: String,
    val fullName: String,
    val age: Int,
    val gender: String,
    val mobile: String,
    val bloodGroup: String,
    val registrationDate: String,
    val status: String,
    val allergies: String = "None"
)

data class HospitalConfig(
    val hospitalName: String = "MediCare Multi-Speciality Hospital",
    val registrationNo: String = "KA-BLR-NABH-2026-441",
    val address: String = "100 Feet Road, Indiranagar, Bengaluru, Karnataka 560038",
    val contactNumber: String = "+91 80 4120 8800",
    val email: String = "admin@medicarehospital.in",
    val opdTiming: String = "08:30 AM – 07:30 PM",
    val currency: String = "INR (₹)",
    val gstNumber: String = "29AABCM4412K1Z5"
)
