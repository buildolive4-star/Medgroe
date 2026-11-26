package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.data.*
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.random.Random

data class HmsSuiteUiState(
    val activePortal: ActivePortal = ActivePortal.HUB,
    val doctorLoggedIn: Boolean = false,
    val staffLoggedIn: Boolean = false,
    val adminLoggedIn: Boolean = false,
    val staffRole: StaffRole = StaffRole.NURSE,
    val staffShiftActive: Boolean = true,
    val staffCheckedInTime: String = "06:54 AM",
    val staffCheckedOutTime: String = "—",
    val darkMode: Boolean = false,

    // Doctor Data
    val doctorProfile: DoctorAccountProfile = HmsSeedData.defaultDoctorProfile,
    val opdQueue: List<DoctorOpdItem> = HmsSeedData.doctorOpdQueue,
    val consultations: List<ConsultationRecord> = HmsSeedData.consultations,
    val doctorPrescriptions: List<DoctorPrescriptionRecord> = listOf(
        DoctorPrescriptionRecord(
            id = "ERX-2026-801",
            patientName = "Rohan Sharma",
            patientId = "PAT-MC-2026-4819",
            ageGender = "32 yrs / Male",
            date = "26 Nov 2026",
            diagnosis = "Borderline Dyslipidemia & Preventive Cardiac Care",
            symptoms = "Routine checkup, stable BP 118/76",
            medicines = DemoSeedData.prescriptions.last().medicines,
            labRecommendations = "Fasting Lipid Profile, HbA1c",
            advice = "Brisk walk 35 mins daily, low saturated fat diet.",
            followUpDate = "28 Dec 2026"
        )
    ),

    // Shared Clinical Data (Doctor + Nurse/Staff + Admin)
    val ipdCases: List<IpdPatientCase> = HmsSeedData.ipdCases,
    val progressNotes: List<ProgressNoteItem> = HmsSeedData.progressNotes,
    val labOrders: List<LabOrderItem> = HmsSeedData.labOrders,
    val nurseInstructions: List<NurseInstructionItem> = HmsSeedData.nurseInstructions,
    val vitalsReadings: List<PatientVitalReading> = HmsSeedData.vitalsReadings,
    val medicationTasks: List<MedicationTask> = HmsSeedData.medicationTasks,
    val nursingNotes: List<NursingNoteItem> = HmsSeedData.nursingNotes,
    val careChecklist: List<CareChecklistTask> = HmsSeedData.careChecklist,
    val hospitalBeds: List<HospitalBedItem> = HmsSeedData.hospitalBeds,
    val transferRequests: List<TransferRequestItem> = HmsSeedData.transferRequests,
    val emergencyAlerts: List<EmergencyAlertItem> = HmsSeedData.emergencyAlerts,
    val doctorSchedule: List<ScheduleDayItem> = HmsSeedData.doctorSchedule,
    val staffSchedule: List<ScheduleDayItem> = HmsSeedData.staffSchedule,
    val leaveRequests: List<LeaveRequestItem> = HmsSeedData.leaveRequests,
    val dischargeChecklistState: Map<String, Boolean> = mapOf(
        "Confirm discharge order" to true,
        "Verify patient identity" to true,
        "Prepare patient documents" to true,
        "Confirm final prescription" to false,
        "Confirm billing clearance" to false,
        "Provide discharge instructions" to false,
        "Arrange patient transport" to false
    ),
    val admissionChecklistState: Map<String, Boolean> = mapOf(
        "Verify patient identity" to true,
        "Confirm admission details" to true,
        "Record initial vitals" to true,
        "Confirm allergies" to false,
        "Prepare patient bed" to false,
        "Notify assigned nurse" to false
    ),

    // Admin ERP Data
    val adminPatients: List<AdminPatientRow> = HmsSeedData.adminPatients,
    val adminDoctors: List<Doctor> = DemoSeedData.doctors,
    val staffDirectory: List<StaffMemberItem> = HmsSeedData.staffDirectory,
    val departments: List<DepartmentItem> = HmsSeedData.departments,
    val invoices: List<Invoice> = DemoSeedData.initialInvoices,
    val payments: List<PaymentRecord> = DemoSeedData.initialPayments,
    val pharmacyStock: List<PharmacyItem> = HmsSeedData.pharmacyStock,
    val inventoryAssets: List<InventoryAssetItem> = HmsSeedData.inventoryAssets,
    val ambulances: List<AmbulanceItem> = HmsSeedData.ambulances,
    val payrollList: List<PayrollEntry> = HmsSeedData.payrollList,
    val expenses: List<ExpenseEntry> = HmsSeedData.expenses,
    val rolePermissions: List<RolePermissionRow> = HmsSeedData.rolePermissions,
    val auditLogs: List<AuditLogEntry> = HmsSeedData.auditLogs,
    val notifications: List<AppNotification> = DemoSeedData.initialNotifications,
    val hospitalConfig: HospitalConfig = HospitalConfig(),
    val generatedDischargeSummary: String = ""
)

class HmsSuiteViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("medicare_hms_suite_v1", android.content.Context.MODE_PRIVATE)
    private val _uiState = MutableStateFlow(
        HmsSuiteUiState(
            darkMode = prefs.getBoolean("dark_mode", false)
        )
    )
    val uiState: StateFlow<HmsSuiteUiState> = _uiState.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 10)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    fun showToast(msg: String) {
        _toastEvents.tryEmit(msg)
    }

    fun selectPortal(portal: ActivePortal) {
        _uiState.update { it.copy(activePortal = portal) }
    }

    fun toggleDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean("dark_mode", enabled).apply()
        _uiState.update { it.copy(darkMode = enabled) }
    }

    private fun logAudit(user: String, empId: String, action: String, module: String) {
        val entry = AuditLogEntry(
            id = "AUD-${Random.nextInt(1000, 9999)}",
            userName = user,
            employeeId = empId,
            action = action,
            module = module,
            timestamp = "26 Nov 2026, Just now",
            ipAddress = "10.24.8.${Random.nextInt(10, 99)}"
        )
        _uiState.update { it.copy(auditLogs = listOf(entry) + it.auditLogs) }
    }

    // ---- Auth per Panel ----
    fun loginDoctor(onDone: () -> Unit = {}) {
        _uiState.update { it.copy(doctorLoggedIn = true) }
        logAudit(_uiState.value.doctorProfile.fullName, _uiState.value.doctorProfile.doctorId, "Logged into Doctor Panel", "Auth")
        showToast("Signed in as ${_uiState.value.doctorProfile.fullName}")
        onDone()
    }

    fun logoutDoctor() {
        _uiState.update { it.copy(doctorLoggedIn = false) }
        showToast("Signed out of Doctor Panel")
    }

    fun updateDoctorProfile(profile: DoctorAccountProfile) {
        _uiState.update { it.copy(doctorProfile = profile) }
        logAudit(profile.fullName, profile.doctorId, "Updated Doctor Profile", "Doctor Profile")
        showToast("Doctor profile saved")
    }

    fun loginStaff(role: StaffRole, onDone: () -> Unit = {}) {
        _uiState.update { it.copy(staffLoggedIn = true, staffRole = role) }
        logAudit(role.label, "EMP-N-201", "Logged into Staff Panel (${role.label})", "Auth")
        showToast("Signed in to MediCare Staff (${role.label})")
        onDone()
    }

    fun switchStaffRole(role: StaffRole) {
        _uiState.update { it.copy(staffRole = role) }
        showToast("Switched Staff view to ${role.label}")
    }

    fun logoutStaff() {
        _uiState.update { it.copy(staffLoggedIn = false) }
        showToast("Signed out of Staff Panel")
    }

    fun loginAdmin(onDone: () -> Unit = {}) {
        _uiState.update { it.copy(adminLoggedIn = true) }
        logAudit("Hospital Admin", "ADM-001", "Logged into Admin ERP", "Auth")
        showToast("Welcome back, Hospital Admin")
        onDone()
    }

    fun logoutAdmin() {
        _uiState.update { it.copy(adminLoggedIn = false) }
        showToast("Signed out of Admin ERP")
    }

    // ---- Doctor Clinical Actions ----
    fun updateQueueStatus(appointmentId: String, newStatus: QueueStatus) {
        _uiState.update { state ->
            state.copy(
                opdQueue = state.opdQueue.map {
                    if (it.appointmentId == appointmentId) it.copy(status = newStatus) else it
                }
            )
        }
        showToast("Queue status updated to ${newStatus.label}")
    }

    fun startNextOpdPatient(): DoctorOpdItem? {
        val next = _uiState.value.opdQueue.firstOrNull { it.isToday && it.status == QueueStatus.WAITING }
        if (next != null) {
            _uiState.update { state ->
                state.copy(
                    opdQueue = state.opdQueue.map {
                        when {
                            it.status == QueueStatus.IN_CONSULTATION -> it.copy(status = QueueStatus.COMPLETED)
                            it.appointmentId == next.appointmentId -> it.copy(status = QueueStatus.IN_CONSULTATION, waitingMins = 0)
                            else -> it
                        }
                    }
                )
            }
            showToast("Called ${next.patientName} (${next.tokenNumber}) for consultation")
        } else {
            showToast("No waiting patients remaining in today's queue")
        }
        return next
    }

    fun saveConsultation(record: ConsultationRecord, markAppointmentId: String?) {
        _uiState.update { state ->
            state.copy(
                consultations = listOf(record) + state.consultations,
                opdQueue = if (markAppointmentId != null) {
                    state.opdQueue.map { if (it.appointmentId == markAppointmentId) it.copy(status = QueueStatus.COMPLETED) else it }
                } else state.opdQueue
            )
        }
        logAudit(_uiState.value.doctorProfile.fullName, _uiState.value.doctorProfile.doctorId, "Saved EMR Consultation for ${record.patientName}", "OPD EMR")
        showToast("Consultation saved for ${record.patientName}")
    }

    fun savePrescription(rx: DoctorPrescriptionRecord) {
        _uiState.update { it.copy(doctorPrescriptions = listOf(rx) + it.doctorPrescriptions) }
        logAudit(_uiState.value.doctorProfile.fullName, _uiState.value.doctorProfile.doctorId, "Issued E-Prescription ${rx.id}", "E-Prescription")
        showToast("E-Prescription ${rx.id} saved!")
    }

    fun updateTreatmentPlan(admissionId: String, diagnosis: String, goals: String, diet: String, monitoring: String) {
        _uiState.update { state ->
            state.copy(
                ipdCases = state.ipdCases.map {
                    if (it.admissionId == admissionId) {
                        it.copy(diagnosis = diagnosis, treatmentGoals = goals, dietAdvice = diet, monitoringPlan = monitoring)
                    } else it
                }
            )
        }
        logAudit(_uiState.value.doctorProfile.fullName, _uiState.value.doctorProfile.doctorId, "Updated Treatment Plan ($admissionId)", "IPD Plan")
        showToast("Treatment plan updated")
    }

    fun addProgressNote(note: ProgressNoteItem) {
        _uiState.update { state ->
            state.copy(
                progressNotes = listOf(note) + state.progressNotes,
                ipdCases = state.ipdCases.map {
                    if (it.patientId == note.patientId) it.copy(condition = note.condition, lastExam = "Just now") else it
                }
            )
        }
        logAudit(note.author, _uiState.value.doctorProfile.doctorId, "Added Progress Note for ${note.patientName}", "Progress Notes")
        showToast("Progress note saved")
    }

    fun markRoundCompleted(admissionId: String) {
        _uiState.update { state ->
            state.copy(
                ipdCases = state.ipdCases.map {
                    if (it.admissionId == admissionId) it.copy(roundCompletedToday = true, lastExam = "Today, Just now") else it
                }
            )
        }
        showToast("Doctor round marked completed")
    }

    fun submitLabOrder(order: LabOrderItem) {
        _uiState.update { it.copy(labOrders = listOf(order) + it.labOrders) }
        logAudit(order.doctorName, _uiState.value.doctorProfile.doctorId, "Ordered ${order.testName} for ${order.patientName}", "Lab Orders")
        showToast("Lab order ${order.id} submitted")
    }

    fun reviewLabReport(orderId: String, remarks: String) {
        _uiState.update { state ->
            state.copy(
                labOrders = state.labOrders.map {
                    if (it.id == orderId) it.copy(doctorRemarks = remarks, reviewed = true) else it
                }
            )
        }
        showToast("Lab report marked reviewed")
    }

    fun updateLabOrderStatus(orderId: String, newStatus: String) {
        _uiState.update { state ->
            state.copy(
                labOrders = state.labOrders.map {
                    if (it.id == orderId) it.copy(status = newStatus) else it
                }
            )
        }
        showToast("Lab test status updated to $newStatus")
    }

    fun addNurseInstruction(item: NurseInstructionItem) {
        _uiState.update { it.copy(nurseInstructions = listOf(item) + it.nurseInstructions) }
        logAudit(item.doctorName, _uiState.value.doctorProfile.doctorId, "Sent Nurse Instruction (${item.category})", "Nurse Instructions")
        showToast("Instruction sent to nursing station")
    }

    fun updateNurseInstructionStatus(id: String, status: String, note: String = "") {
        _uiState.update { state ->
            state.copy(
                nurseInstructions = state.nurseInstructions.map {
                    if (it.id == id) it.copy(status = status, completionNote = note.ifBlank { it.completionNote }) else it
                }
            )
        }
        showToast("Instruction marked $status")
    }

    fun toggleDoctorScheduleDay(day: String) {
        _uiState.update { state ->
            state.copy(
                doctorSchedule = state.doctorSchedule.map {
                    if (it.day == day) it.copy(isAvailable = !it.isAvailable) else it
                }
            )
        }
        showToast("Updated availability for $day")
    }

    fun submitLeaveRequest(staffName: String, role: String, type: String, start: String, end: String, reason: String) {
        val req = LeaveRequestItem("LV-${Random.nextInt(500, 999)}", staffName, role, type, start, end, reason, "Pending")
        _uiState.update { it.copy(leaveRequests = listOf(req) + it.leaveRequests) }
        showToast("Leave request ${req.id} submitted")
    }

    fun saveDischargeSummaryText(summary: String) {
        _uiState.update { it.copy(generatedDischargeSummary = summary) }
        logAudit(_uiState.value.doctorProfile.fullName, _uiState.value.doctorProfile.doctorId, "Generated Discharge Summary", "Discharge")
        showToast("Discharge summary generated")
    }

    // ---- Staff / Nurse Actions ----
    fun toggleShiftActive() {
        val next = !_uiState.value.staffShiftActive
        _uiState.update {
            it.copy(
                staffShiftActive = next,
                staffCheckedOutTime = if (!next) "03:02 PM" else "—"
            )
        }
        showToast(if (next) "Shift started — On Duty" else "Shift ended & handed over")
    }

    fun recordVitals(reading: PatientVitalReading) {
        _uiState.update { it.copy(vitalsReadings = listOf(reading) + it.vitalsReadings) }
        if (reading.isAbnormal) {
            val alert = EmergencyAlertItem(
                id = "EA-${Random.nextInt(910, 999)}",
                patientName = reading.patientName,
                patientId = reading.patientId,
                location = "Inpatient Ward",
                alertType = "Abnormal Vitals (BP ${reading.bpSystolic}/${reading.bpDiastolic}, SpO2 ${reading.spo2}%)",
                priority = PriorityLevel.URGENT,
                time = "Just now",
                status = "Active"
            )
            _uiState.update { it.copy(emergencyAlerts = listOf(alert) + it.emergencyAlerts) }
            showToast("Vitals saved — Abnormal threshold alert triggered!")
        } else {
            showToast("Vitals recorded for ${reading.patientName}")
        }
    }

    fun updateMedicationStatus(medId: String, status: MedAdminStatus, note: String = "") {
        _uiState.update { state ->
            state.copy(
                medicationTasks = state.medicationTasks.map {
                    if (it.id == medId) it.copy(status = status, statusNote = note) else it
                }
            )
        }
        showToast("Medication marked ${status.label}")
    }

    fun addNursingNote(note: NursingNoteItem) {
        _uiState.update { it.copy(nursingNotes = listOf(note) + it.nursingNotes) }
        showToast("Nursing note submitted")
    }

    fun toggleCareChecklist(taskId: String) {
        _uiState.update { state ->
            state.copy(
                careChecklist = state.careChecklist.map {
                    if (it.id == taskId) it.copy(completed = !it.completed) else it
                }
            )
        }
    }

    fun toggleDischargeChecklistItem(label: String) {
        _uiState.update { state ->
            val current = state.dischargeChecklistState[label] ?: false
            state.copy(dischargeChecklistState = state.dischargeChecklistState + (label to !current))
        }
    }

    fun toggleAdmissionChecklistItem(label: String) {
        _uiState.update { state ->
            val current = state.admissionChecklistState[label] ?: false
            state.copy(admissionChecklistState = state.admissionChecklistState + (label to !current))
        }
    }

    fun updateBedStatus(bedId: String, status: BedStatus) {
        _uiState.update { state ->
            state.copy(
                hospitalBeds = state.hospitalBeds.map {
                    if (it.id == bedId) {
                        it.copy(
                            status = status,
                            patientName = if (status == BedStatus.AVAILABLE || status == BedStatus.CLEANING || status == BedStatus.MAINTENANCE) "" else it.patientName
                        )
                    } else it
                }
            )
        }
        showToast("Bed updated to ${status.label}")
    }

    fun submitTransferRequest(patientName: String, fromLoc: String, toLoc: String, reason: String) {
        val req = TransferRequestItem("TRF-${Random.nextInt(210, 999)}", patientName, fromLoc, toLoc, reason, true, "Pending Confirmation")
        _uiState.update { it.copy(transferRequests = listOf(req) + it.transferRequests) }
        showToast("Transfer request ${req.id} submitted")
    }

    fun confirmTransfer(transferId: String) {
        _uiState.update { state ->
            state.copy(
                transferRequests = state.transferRequests.map {
                    if (it.id == transferId) it.copy(status = "Transferred") else it
                }
            )
        }
        showToast("Patient transfer confirmed")
    }

    fun updateEmergencyAlert(alertId: String, newStatus: String, note: String = "") {
        _uiState.update { state ->
            state.copy(
                emergencyAlerts = state.emergencyAlerts.map {
                    if (it.id == alertId) it.copy(status = newStatus, responseNote = note.ifBlank { it.responseNote }) else it
                }
            )
        }
        showToast("Alert $alertId marked $newStatus")
    }

    fun staffCheckInOut(checkIn: Boolean) {
        _uiState.update {
            if (checkIn) it.copy(staffCheckedInTime = "07:01 AM", staffShiftActive = true)
            else it.copy(staffCheckedOutTime = "03:04 PM", staffShiftActive = false)
        }
        showToast(if (checkIn) "Attendance Check-In recorded" else "Attendance Check-Out recorded")
    }

    fun assignNurseWardShift(empId: String, ward: String, shift: String) {
        _uiState.update { state ->
            state.copy(
                staffDirectory = state.staffDirectory.map {
                    if (it.employeeId == empId) it.copy(ward = ward, shift = shift) else it
                }
            )
        }
        showToast("Assigned to $ward ($shift)")
    }

    // ---- Admin ERP Actions ----
    fun addAdminPatient(fullName: String, age: Int, gender: String, mobile: String, blood: String, allergies: String) {
        val pid = "PAT-MC-2026-${Random.nextInt(5000, 9999)}"
        val row = AdminPatientRow(pid, fullName.trim(), age, gender, mobile.trim(), blood, "26 Nov 2026", "Registered", allergies.ifBlank { "None" })
        _uiState.update { it.copy(adminPatients = listOf(row) + it.adminPatients) }
        logAudit("Hospital Admin", "ADM-001", "Registered Patient $pid ($fullName)", "Patients")
        showToast("Registered $fullName ($pid)")
    }

    fun addAdminDoctor(name: String, qual: String, spec: String, dept: String, fee: Int, timing: String) {
        val doc = Doctor(
            id = "doc_${System.currentTimeMillis()}",
            name = name.trim(),
            specialization = spec.trim(),
            department = dept,
            qualification = qual.trim(),
            experienceYears = 10,
            consultationFeeInr = fee,
            hospitalName = _uiState.value.hospitalConfig.hospitalName,
            availableTime = timing.ifBlank { "09:00 AM – 04:00 PM" },
            availableToday = true,
            isFemale = false,
            rating = 4.8f,
            reviewCount = 12,
            about = "MediCare specialist consultant.",
            services = listOf("OPD Consultation", "IPD Rounds"),
            timeSlots = listOf("09:30 AM", "11:00 AM", "02:30 PM"),
            reviews = emptyList()
        )
        _uiState.update { it.copy(adminDoctors = listOf(doc) + it.adminDoctors) }
        logAudit("Hospital Admin", "ADM-001", "Added Doctor $name ($dept)", "Doctors")
        showToast("Added $name to $dept")
    }

    fun registerOpdWalkIn(patientName: String, doctorName: String, dept: String, type: String) {
        val token = "OPD-${Random.nextInt(120, 299)}"
        val item = DoctorOpdItem(
            appointmentId = "APT-2026-${Random.nextInt(9100, 9999)}",
            tokenNumber = token,
            patientId = "PAT-MC-2026-${Random.nextInt(5000, 8999)}",
            patientName = patientName.trim(),
            age = 35,
            gender = "Male",
            bloodGroup = "O+",
            allergies = "None",
            department = dept,
            date = "26 Nov 2026",
            timeSlot = "Walk-in Now",
            consultationType = type,
            reason = "OPD Walk-in ($doctorName)",
            waitingMins = 10,
            status = QueueStatus.WAITING,
            isToday = true
        )
        _uiState.update { it.copy(opdQueue = listOf(item) + it.opdQueue) }
        logAudit("Hospital Admin", "ADM-001", "Issued Walk-in Token $token for $patientName", "OPD")
        showToast("OPD Token $token generated for $patientName")
    }

    fun admitNewIpdPatient(patientName: String, doctorName: String, ward: String, room: String, bed: String, diagnosis: String) {
        val admId = "IPD-2026-${Random.nextInt(900, 999)}"
        val caseItem = IpdPatientCase(
            admissionId = admId,
            patientId = "PAT-MC-2026-${Random.nextInt(5000, 9999)}",
            patientName = patientName.trim(),
            age = 45,
            gender = "Male",
            bloodGroup = "B+",
            allergies = "None",
            ward = ward,
            roomNumber = room,
            bedNumber = bed,
            admissionDate = "26 Nov 2026",
            diagnosis = diagnosis.trim(),
            assignedDoctor = doctorName,
            assignedNurse = "Nurse Priya Nair",
            condition = PatientCondition.OBSERVATION,
            lastExam = "Just admitted",
            nextReview = "Today, 06:00 PM"
        )
        _uiState.update { it.copy(ipdCases = listOf(caseItem) + it.ipdCases) }
        logAudit("Hospital Admin", "ADM-001", "Admitted $patientName ($admId)", "IPD")
        showToast("Admitted $patientName — ID: $admId")
    }

    fun dischargeIpdPatient(admissionId: String) {
        val target = _uiState.value.ipdCases.find { it.admissionId == admissionId }
        _uiState.update { state ->
            state.copy(
                ipdCases = state.ipdCases.filterNot { it.admissionId == admissionId },
                hospitalBeds = state.hospitalBeds.map {
                    if (it.admissionId == admissionId) it.copy(status = BedStatus.CLEANING, patientName = "", admissionId = "") else it
                }
            )
        }
        logAudit("Hospital Admin", "ADM-001", "Discharged ${target?.patientName ?: admissionId}", "IPD")
        showToast("Patient discharged & bed marked for cleaning")
    }

    fun addDepartment(name: String, headDoctor: String) {
        val dept = DepartmentItem("DEPT-${Random.nextInt(20, 99)}", name.trim(), headDoctor.trim(), 2, 6, true)
        _uiState.update { it.copy(departments = it.departments + dept) }
        showToast("Department $name added")
    }

    fun addStaffMember(name: String, designation: String, department: String, ward: String, shift: String, mobile: String) {
        val empId = "EMP-${Random.nextInt(400, 999)}"
        val m = StaffMemberItem(empId, name.trim(), designation, department, "Certified", ward, shift, mobile, "26 Nov 2026", "Present", "09:00 AM", "—")
        _uiState.update { it.copy(staffDirectory = listOf(m) + it.staffDirectory) }
        showToast("Added $name ($empId)")
    }

    fun updatePharmacyStock(id: String, delta: Int) {
        _uiState.update { state ->
            state.copy(
                pharmacyStock = state.pharmacyStock.map {
                    if (it.id == id) it.copy(stockQty = (it.stockQty + delta).coerceAtLeast(0)) else it
                }
            )
        }
        showToast("Pharmacy stock updated")
    }

    fun addPharmacyMedicine(name: String, batch: String, mfr: String, qty: Int, priceInr: Int, expiry: String) {
        val item = PharmacyItem("MED-P${Random.nextInt(10, 99)}", name.trim(), batch.trim(), mfr.trim(), qty, (priceInr * 0.65).toInt(), priceInr, expiry)
        _uiState.update { it.copy(pharmacyStock = listOf(item) + it.pharmacyStock) }
        showToast("Added $name to Pharmacy")
    }

    fun updateInventoryQty(id: String, delta: Int) {
        _uiState.update { state ->
            state.copy(
                inventoryAssets = state.inventoryAssets.map {
                    if (it.id == id) it.copy(stockQty = (it.stockQty + delta).coerceAtLeast(0)) else it
                }
            )
        }
        showToast("Inventory updated")
    }

    fun addInventoryItem(name: String, category: String, qty: Int, unit: String, supplier: String) {
        val item = InventoryAssetItem("INV-E${Random.nextInt(10, 99)}", name.trim(), category, qty, unit, supplier, "26 Nov 2026", "Nov 2028")
        _uiState.update { it.copy(inventoryAssets = listOf(item) + it.inventoryAssets) }
        showToast("Added $name to Inventory")
    }

    fun updateAmbulanceStatus(id: String, status: String) {
        _uiState.update { state ->
            state.copy(
                ambulances = state.ambulances.map { if (it.id == id) it.copy(status = status) else it }
            )
        }
        showToast("Ambulance status updated to $status")
    }

    fun markPayrollPaid(id: String) {
        _uiState.update { state ->
            state.copy(
                payrollList = state.payrollList.map { if (it.id == id) it.copy(paid = true) else it }
            )
        }
        showToast("Salary disbursement marked Paid")
    }

    fun addHospitalExpense(title: String, category: String, amountInr: Int, method: String, desc: String) {
        val exp = ExpenseEntry("EXP-${Random.nextInt(10, 99)}", title.trim(), category, amountInr, "26 Nov 2026", method, desc)
        _uiState.update { it.copy(expenses = listOf(exp) + it.expenses) }
        logAudit("Hospital Admin", "ADM-001", "Logged Expense ₹$amountInr ($category)", "Expenses")
        showToast("Expense logged")
    }

    fun recordAdminPayment(invoiceId: String, method: PaymentMethod) {
        val inv = _uiState.value.invoices.find { it.invoiceId == invoiceId } ?: return
        val due = inv.outstandingAmountInr
        if (due <= 0) {
            showToast("Invoice already paid")
            return
        }
        val txn = PaymentRecord("TXN-ADM-${Random.nextInt(100000, 999999)}", inv.invoiceId, inv.title, due, method, "26 Nov 2026, Just now", "Success")
        _uiState.update { state ->
            state.copy(
                invoices = state.invoices.map { if (it.invoiceId == invoiceId) it.copy(paidAmountInr = it.totalAmountInr) else it },
                payments = listOf(txn) + state.payments
            )
        }
        logAudit("Hospital Admin", "ADM-001", "Recorded ₹$due for $invoiceId", "Billing")
        showToast("Payment ₹$due recorded")
    }

    fun togglePermission(roleName: String, perm: String) {
        _uiState.update { state ->
            state.copy(
                rolePermissions = state.rolePermissions.map { row ->
                    if (row.roleName != roleName) row else when (perm) {
                        "view" -> row.copy(canView = !row.canView)
                        "create" -> row.copy(canCreate = !row.canCreate)
                        "edit" -> row.copy(canEdit = !row.canEdit)
                        "delete" -> row.copy(canDelete = !row.canDelete)
                        "approve" -> row.copy(canApprove = !row.canApprove)
                        else -> row
                    }
                }
            )
        }
        logAudit("Hospital Admin", "ADM-001", "Modified $perm permission for $roleName", "RBAC")
    }

    fun updateHospitalConfig(config: HospitalConfig) {
        _uiState.update { it.copy(hospitalConfig = config) }
        logAudit("Hospital Admin", "ADM-001", "Updated Hospital Settings", "Settings")
        showToast("Hospital settings saved")
    }

    fun markAllNotificationsRead() {
        _uiState.update { state ->
            state.copy(notifications = state.notifications.map { it.copy(isRead = true) })
        }
        showToast("All notifications marked read")
    }
}
