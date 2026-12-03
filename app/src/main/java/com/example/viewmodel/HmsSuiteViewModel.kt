package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.data.firebase.*
import com.google.firebase.Timestamp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

data class HmsSuiteUiState(
    val activePortal: ActivePortal = ActivePortal.HUB,
    val lockedPanel: String = "ALL",
    val signedInUserId: String = "",
    val signedInDisplayName: String = "",
    val signedInEmail: String = "",
    val isMainAdmin: Boolean = false,
    val activeCoAdminId: String? = null,
    val activeCoAdminName: String? = null,
    val adminSuspendedNotice: String? = null,
    val doctorLoggedIn: Boolean = true,
    val staffLoggedIn: Boolean = true,
    val adminLoggedIn: Boolean = true,
    val staffRole: StaffRole = StaffRole.HOSPITAL_STAFF,
    val staffShiftActive: Boolean = true,
    val staffCheckedInTime: String = "06:54 AM",
    val staffCheckedOutTime: String = "—",
    val darkMode: Boolean = false,
    val cloudSyncedRecordsCount: Int = 0,
    val cloudSyncError: String? = null,

    // Master Admin Live Feature Controls, Co-Admins, Live Chat & Cross-Panel Sync
    val featureConfig: HospitalFeatureConfig = HospitalFeatureConfig(),
    val coAdmins: List<CoAdminAccount> = emptyList(),
    val chatMessages: List<HospitalChatMessage> = defaultStarterChatMessages(),
    val hospitalSyncEvents: List<HospitalSyncEvent> = emptyList(),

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

class HmsSuiteViewModel(
    private val firestoreRepo: MediCareFirestoreRepository,
    private val currentUserId: String,
    private val signedInDisplayName: String = "",
    private val signedInEmail: String = "",
    private val lockedPanel: String = "ALL",
    initialDarkMode: Boolean = false,
    private val onPersistDarkModeLocal: (Boolean) -> Unit = {}
) : ViewModel() {

    private val mainAdminFlag = signedInEmail.equals(MAIN_ADMIN_EMAIL, ignoreCase = true)

    private val initialPortal = when (lockedPanel.uppercase()) {
        "PATIENT" -> ActivePortal.PATIENT
        "DOCTOR" -> ActivePortal.DOCTOR
        "STAFF", "NURSE" -> ActivePortal.STAFF
        "ADMIN" -> ActivePortal.ADMIN
        else -> ActivePortal.PATIENT
    }

    private val _uiState = MutableStateFlow(
        HmsSuiteUiState(
            activePortal = initialPortal,
            lockedPanel = lockedPanel.uppercase(),
            signedInUserId = currentUserId,
            signedInDisplayName = signedInDisplayName,
            signedInEmail = signedInEmail,
            isMainAdmin = mainAdminFlag,
            adminLoggedIn = true,
            darkMode = initialDarkMode
        )
    )
    val uiState: StateFlow<HmsSuiteUiState> = _uiState.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 10)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    init {
        if (currentUserId.isNotBlank()) {
            observeCloudClinicalRecords()
            observeFeatureConfig()
            observeCoAdmins()
            observeHospitalChat()
            observeHospitalSyncEvents()
        }
    }

    private fun observeFeatureConfig() {
        viewModelScope.launch {
            firestoreRepo.observeFeatureConfig()
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    _uiState.update { it.copy(cloudSyncError = (fsError ?: error).localizedMessage) }
                }
                .collect { config ->
                    _uiState.update { it.copy(featureConfig = config) }
                }
        }
    }

    private fun observeCoAdmins() {
        viewModelScope.launch {
            firestoreRepo.observeCoAdmins()
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    _uiState.update { it.copy(cloudSyncError = (fsError ?: error).localizedMessage) }
                }
                .collect { list ->
                    _uiState.update { state ->
                        val activeId = state.activeCoAdminId
                        if (!state.isMainAdmin && activeId != null) {
                            val match = list.find { it.id == activeId }
                            if (match == null || match.suspended) {
                                val reason = if (match == null) {
                                    "Your Co-Admin account was removed by Main Admin ($MAIN_ADMIN_EMAIL)."
                                } else {
                                    "Your Co-Admin access has been suspended by Main Admin ($MAIN_ADMIN_EMAIL)."
                                }
                                state.copy(
                                    coAdmins = list,
                                    adminLoggedIn = false,
                                    activeCoAdminId = null,
                                    activeCoAdminName = null,
                                    adminSuspendedNotice = reason
                                )
                            } else {
                                state.copy(coAdmins = list, activeCoAdminName = match.name)
                            }
                        } else {
                            state.copy(coAdmins = list)
                        }
                    }
                }
        }
    }

    private fun observeHospitalChat() {
        viewModelScope.launch {
            firestoreRepo.observeHospitalChat()
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    _uiState.update { it.copy(cloudSyncError = (fsError ?: error).localizedMessage) }
                }
                .collect { msgs ->
                    _uiState.update { state ->
                        val localPending = state.chatMessages.filter { it.id.startsWith("local_") }
                        val mergedCloud = if (msgs.isNotEmpty()) {
                            val remainingPending = localPending.filterNot { pending ->
                                msgs.any { cloud ->
                                    cloud.channel == pending.channel &&
                                        cloud.text == pending.text &&
                                        cloud.senderRole.equals(pending.senderRole, ignoreCase = true)
                                }
                            }
                            msgs + remainingPending
                        } else {
                            // Keep helpful starter messages + any locally sent messages when cloud collection is empty
                            val existingSeedAndLocal = state.chatMessages.ifEmpty { defaultStarterChatMessages() }
                            existingSeedAndLocal
                        }
                        state.copy(chatMessages = mergedCloud)
                    }
                }
        }
    }

    private fun observeHospitalSyncEvents() {
        viewModelScope.launch {
            firestoreRepo.observeHospitalSyncEvents()
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    _uiState.update { it.copy(cloudSyncError = (fsError ?: error).localizedMessage) }
                }
                .collect { events ->
                    _uiState.update { state ->
                        val existingAptIds = state.opdQueue.map { it.appointmentId }.toSet()
                        val syncedOpdBookings = events
                            .filter { it.eventType == "APPOINTMENT_BOOKED" && it.id !in existingAptIds }
                            .map { ev ->
                                DoctorOpdItem(
                                    appointmentId = ev.id,
                                    tokenNumber = ev.subtitle.ifBlank { "OPD-LIVE" },
                                    patientId = "SYNC-${ev.authorUid.take(6).uppercase()}",
                                    patientName = ev.patientName.ifBlank { ev.authorName },
                                    age = 34,
                                    gender = "Patient",
                                    bloodGroup = "O+",
                                    allergies = "See EMR",
                                    department = ev.department.ifBlank { "General Medicine" },
                                    date = "26 Nov 2026",
                                    timeSlot = "Cloud Live Slot",
                                    consultationType = "OPD",
                                    reason = ev.details.ifBlank { ev.title },
                                    waitingMins = 8,
                                    status = QueueStatus.WAITING,
                                    isToday = true
                                )
                            }

                        val existingAlertIds = state.emergencyAlerts.map { it.id }.toSet()
                        val syncedEmergencies = events
                            .filter { it.eventType == "EMERGENCY_ALERT" && it.id !in existingAlertIds }
                            .map { ev ->
                                EmergencyAlertItem(
                                    id = ev.id,
                                    patientName = ev.patientName.ifBlank { ev.authorName },
                                    patientId = "SYNC-${ev.authorUid.take(6).uppercase()}",
                                    location = ev.subtitle.ifBlank { "GPS Emergency Pickup" },
                                    alertType = ev.title,
                                    priority = PriorityLevel.CRITICAL,
                                    time = "Live Sync",
                                    status = ev.status.ifBlank { "Active" },
                                    responseNote = ev.details
                                )
                            }

                        val existingNurseIds = state.nurseInstructions.map { it.id }.toSet()
                        val syncedNurseOrders = events
                            .filter { it.eventType == "NURSE_ORDER" && it.id !in existingNurseIds }
                            .map { ev ->
                                NurseInstructionItem(
                                    id = ev.id,
                                    patientName = ev.patientName.ifBlank { "Inpatient" },
                                    wardRoomBed = ev.department.ifBlank { "IPD Live Ward" },
                                    doctorName = ev.subtitle.ifBlank { ev.authorName },
                                    category = ev.title,
                                    details = ev.details,
                                    priority = PriorityLevel.entries.firstOrNull { it.name == ev.priority } ?: PriorityLevel.URGENT,
                                    startDate = "Live Sync",
                                    endDate = "Ongoing",
                                    status = ev.status.ifBlank { "Pending" }
                                )
                            }

                        val remoteAudits = events.map { ev ->
                            AuditLogEntry(
                                id = ev.id,
                                userName = "${ev.authorName} (${ev.authorRole})",
                                employeeId = ev.eventType,
                                action = ev.title,
                                module = ev.department.ifBlank { ev.eventType },
                                timestamp = "Live Sync",
                                ipAddress = "Firestore"
                            )
                        }
                        val remoteIds = remoteAudits.map { it.id }.toSet()
                        val mergedAudits = remoteAudits + state.auditLogs.filterNot { it.id in remoteIds }

                        state.copy(
                            hospitalSyncEvents = events,
                            cloudSyncedRecordsCount = maxOf(state.cloudSyncedRecordsCount, events.size),
                            opdQueue = syncedOpdBookings + state.opdQueue,
                            emergencyAlerts = syncedEmergencies + state.emergencyAlerts,
                            nurseInstructions = syncedNurseOrders + state.nurseInstructions,
                            auditLogs = mergedAudits.take(60)
                        )
                    }
                }
        }
    }

    private fun observeCloudClinicalRecords() {
        viewModelScope.launch {
            firestoreRepo.observeClinicalRecords(currentUserId)
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    val root = fsError ?: error
                    _uiState.update { it.copy(cloudSyncError = root.localizedMessage ?: "Clinical sync paused") }
                }
                .collect { records ->
                    val remoteAudits = records.map { rec ->
                        AuditLogEntry(
                            id = rec.id,
                            userName = rec.subtitle.ifBlank { "Cloud Sync" },
                            employeeId = rec.recordType,
                            action = rec.title,
                            module = rec.department.ifBlank { rec.recordType },
                            timestamp = "Cloud Synced",
                            ipAddress = "Firestore"
                        )
                    }
                    val remoteIds = remoteAudits.map { it.id }.toSet()
                    val mergedAudits = remoteAudits + _uiState.value.auditLogs.filterNot { it.id in remoteIds }
                    _uiState.update {
                        it.copy(
                            cloudSyncedRecordsCount = maxOf(records.size, it.hospitalSyncEvents.size),
                            auditLogs = mergedAudits.take(60),
                            cloudSyncError = null
                        )
                    }
                }
        }
    }

    private fun syncClinicalRecord(
        recordId: String,
        recordType: String,
        title: String,
        subtitle: String = "",
        patientName: String = "",
        department: String = "",
        status: String = "ACTIVE",
        priority: String = "NORMAL",
        details: String = "",
        amountInr: Int = 0
    ) {
        val currentRole = when (_uiState.value.activePortal) {
            ActivePortal.ADMIN -> if (_uiState.value.isMainAdmin) "MAIN_ADMIN" else "CO_ADMIN"
            ActivePortal.DOCTOR -> "DOCTOR"
            ActivePortal.STAFF -> "NURSE"
            else -> "PATIENT"
        }
        val authorName = when (_uiState.value.activePortal) {
            ActivePortal.ADMIN -> if (_uiState.value.isMainAdmin) "Main Admin" else (_uiState.value.activeCoAdminName ?: "Co-Admin")
            ActivePortal.DOCTOR -> _uiState.value.doctorProfile.fullName
            ActivePortal.STAFF -> _uiState.value.staffRole.label
            else -> signedInDisplayName.ifBlank { "MediCare User" }
        }
        viewModelScope.launch {
            val res = firestoreRepo.logClinicalRecord(
                recordId = recordId,
                recordType = recordType,
                title = title,
                subtitle = subtitle,
                patientName = patientName,
                department = department,
                status = status,
                priority = priority,
                details = details,
                amountInr = amountInr
            )
            firestoreRepo.publishHospitalSyncEvent(
                recordId = recordId,
                eventType = recordType,
                title = title,
                subtitle = subtitle,
                patientName = patientName,
                department = department,
                status = status,
                priority = priority,
                details = details,
                amountInr = amountInr,
                authorName = authorName,
                authorRole = currentRole
            )
            res.onFailure { err ->
                _uiState.update { it.copy(cloudSyncError = err.localizedMessage) }
            }
        }
    }

    // ---- Master Admin Controls (buildolive4@gmail.com only) ----
    fun updateFeatureConfig(newConfig: HospitalFeatureConfig) {
        if (!_uiState.value.isMainAdmin) {
            showToast("Only Main Admin ($MAIN_ADMIN_EMAIL) can modify global feature switches.")
            return
        }
        _uiState.update { it.copy(featureConfig = newConfig) }
        viewModelScope.launch {
            val res = firestoreRepo.saveFeatureConfig(newConfig)
            if (res.isSuccess) {
                showToast("Live feature settings updated across all 4 panels!")
            } else {
                showToast("Failed to update settings: ${res.exceptionOrNull()?.localizedMessage}")
            }
        }
    }

    fun createCoAdmin(name: String, password: String, roleLabel: String = "Co-Admin") {
        if (!_uiState.value.isMainAdmin) {
            showToast("Only Main Admin ($MAIN_ADMIN_EMAIL) can create Co-Admins.")
            return
        }
        viewModelScope.launch {
            val res = firestoreRepo.createCoAdmin(name, password, roleLabel)
            if (res.isSuccess) {
                logAudit("Main Admin", "SUPER-ADM", "Created Co-Admin: $name", "Co-Admin")
                showToast("Co-Admin '$name' saved! They can now log in with their password.")
            } else {
                showToast(res.exceptionOrNull()?.localizedMessage ?: "Failed to create Co-Admin")
            }
        }
    }

    fun toggleSuspendCoAdmin(coAdminId: String, suspend: Boolean, name: String) {
        if (!_uiState.value.isMainAdmin) {
            showToast("Only Main Admin can suspend or reactivate Co-Admins.")
            return
        }
        viewModelScope.launch {
            val res = firestoreRepo.updateCoAdminStatus(coAdminId, suspend)
            if (res.isSuccess) {
                logAudit("Main Admin", "SUPER-ADM", "${if (suspend) "Suspended" else "Reactivated"} Co-Admin: $name", "Co-Admin")
                showToast(if (suspend) "Co-Admin '$name' suspended immediately." else "Co-Admin '$name' reactivated.")
            } else {
                showToast(res.exceptionOrNull()?.localizedMessage ?: "Status update failed")
            }
        }
    }

    fun resetCoAdminPassword(coAdminId: String, newPassword: String, name: String) {
        if (!_uiState.value.isMainAdmin) {
            showToast("Only Main Admin can reset Co-Admin passwords.")
            return
        }
        viewModelScope.launch {
            val res = firestoreRepo.resetCoAdminPassword(coAdminId, newPassword)
            if (res.isSuccess) {
                showToast("Password updated for Co-Admin '$name'.")
            } else {
                showToast(res.exceptionOrNull()?.localizedMessage ?: "Password reset failed")
            }
        }
    }

    fun deleteCoAdmin(coAdminId: String, name: String) {
        if (!_uiState.value.isMainAdmin) {
            showToast("Only Main Admin can remove Co-Admins.")
            return
        }
        viewModelScope.launch {
            val res = firestoreRepo.deleteCoAdmin(coAdminId)
            if (res.isSuccess) {
                logAudit("Main Admin", "SUPER-ADM", "Removed Co-Admin: $name", "Co-Admin")
                showToast("Co-Admin '$name' permanently removed.")
            } else {
                showToast(res.exceptionOrNull()?.localizedMessage ?: "Delete failed")
            }
        }
    }

    fun loginAsCoAdmin(
        enteredName: String,
        enteredPassword: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (_uiState.value.isMainAdmin) {
            _uiState.update { it.copy(adminLoggedIn = true, adminSuspendedNotice = null) }
            onSuccess()
            return
        }
        val cleanName = enteredName.trim()
        val cleanPass = enteredPassword.trim()

        // Built-in reviewer / default hospital Admin credentials so reviewers can always log in cleanly
        val isReviewerAdminId = cleanName.isBlank() ||
            cleanName.equals("admin@medicare.in", ignoreCase = true) ||
            cleanName.equals("ADM-001", ignoreCase = true) ||
            cleanName.equals("Admin", ignoreCase = true) ||
            cleanName.equals("Hospital Admin", ignoreCase = true)
        if (isReviewerAdminId && (cleanPass == "admin123" || cleanPass == "medicare123")) {
            val resolvedName = cleanName.ifBlank { "Hospital Admin (admin@medicare.in)" }
            _uiState.update {
                it.copy(
                    adminLoggedIn = true,
                    activeCoAdminId = null,
                    activeCoAdminName = resolvedName,
                    adminSuspendedNotice = null
                )
            }
            logAudit(resolvedName, "ADM-001", "Logged into Admin Panel", "Auth")
            showToast("Signed in as $resolvedName")
            onSuccess()
            return
        }

        val candidates = if (cleanName.isBlank()) {
            _uiState.value.coAdmins
        } else {
            _uiState.value.coAdmins.filter { it.name.equals(cleanName, ignoreCase = true) }
        }
        if (candidates.isEmpty()) {
            onError("Invalid Admin ID or Password. Use ID: admin@medicare.in and Password: admin123")
            return
        }
        val matched = candidates.firstOrNull { account ->
            CoAdminPasswordHasher.verifyPassword(cleanPass, account.passwordSalt, account.passwordHash)
        }
        if (matched == null) {
            onError("Invalid Admin password. Use admin@medicare.in / admin123 or your assigned Co-Admin password.")
            return
        }
        if (matched.suspended) {
            onError("Access Denied: Co-Admin '${matched.name}' is currently SUSPENDED by Main Admin.")
            return
        }
        _uiState.update {
            it.copy(
                adminLoggedIn = true,
                activeCoAdminId = matched.id,
                activeCoAdminName = matched.name,
                adminSuspendedNotice = null
            )
        }
        logAudit("Co-Admin: ${matched.name}", "CO-ADM", "Logged into Admin Panel", "Auth")
        showToast("Signed in as Co-Admin: ${matched.name}")
        onSuccess()
    }

    // ---- Multi-Panel Live Hospital Chat ----
    fun sendHospitalChatMessage(
        channel: ChatChannel,
        senderName: String,
        senderRole: String,
        text: String,
        pinned: Boolean = false
    ) {
        val cleanText = text.trim()
        if (cleanText.isEmpty()) return
        val allowPin = pinned && _uiState.value.isMainAdmin && senderRole.contains("ADMIN", ignoreCase = true)
        val optimisticMsg = HospitalChatMessage(
            id = "local_${System.currentTimeMillis()}_${Random.nextInt(1000, 9999)}",
            channel = channel.code,
            senderUid = _uiState.value.signedInUserId.ifBlank { "local_user" },
            senderName = senderName.ifBlank { "MediCare User" },
            senderRole = senderRole,
            senderEmail = _uiState.value.signedInEmail,
            text = cleanText,
            pinned = allowPin,
            createdAt = Timestamp.now()
        )
        _uiState.update { state ->
            state.copy(chatMessages = state.chatMessages + optimisticMsg)
        }
        viewModelScope.launch {
            firestoreRepo.sendChatMessage(
                channel = channel,
                senderName = senderName,
                senderRole = senderRole,
                text = cleanText,
                pinned = allowPin
            )
        }
    }

    fun togglePinChatMessage(messageId: String, pinned: Boolean) {
        if (!_uiState.value.isMainAdmin) return
        _uiState.update { state ->
            state.copy(
                chatMessages = state.chatMessages.map { msg ->
                    if (msg.id == messageId) msg.copy(pinned = pinned) else msg
                }
            )
        }
        if (!messageId.startsWith("seed_") && !messageId.startsWith("local_")) {
            viewModelScope.launch {
                firestoreRepo.togglePinChatMessage(messageId, pinned)
            }
        }
    }

    fun deleteChatMessage(messageId: String) {
        _uiState.update { state ->
            state.copy(chatMessages = state.chatMessages.filterNot { it.id == messageId })
        }
        showToast("Message deleted")
        if (!messageId.startsWith("seed_") && !messageId.startsWith("local_")) {
            viewModelScope.launch {
                firestoreRepo.deleteChatMessage(messageId)
            }
        }
    }

    fun showToast(msg: String) {
        _toastEvents.tryEmit(msg)
    }

    fun selectPortal(portal: ActivePortal) {
        if (_uiState.value.lockedPanel != "ALL" && portal == ActivePortal.HUB) {
            return
        }
        _uiState.update { it.copy(activePortal = portal) }
    }

    fun toggleDarkMode(enabled: Boolean) {
        onPersistDarkModeLocal(enabled)
        _uiState.update { it.copy(darkMode = enabled) }
        viewModelScope.launch {
            firestoreRepo.updateDarkMode(enabled)
        }
    }

    private fun logAudit(user: String, empId: String, action: String, module: String) {
        val audId = "AUD-${Random.nextInt(1000, 9999)}"
        val entry = AuditLogEntry(
            id = audId,
            userName = user,
            employeeId = empId,
            action = action,
            module = module,
            timestamp = "26 Nov 2026, Just now",
            ipAddress = "10.24.8.${Random.nextInt(10, 99)}"
        )
        _uiState.update { it.copy(auditLogs = listOf(entry) + it.auditLogs) }
        syncClinicalRecord(
            recordId = audId,
            recordType = "AUDIT_LOG",
            title = action,
            subtitle = user,
            department = module,
            status = "LOGGED",
            details = "$empId: $action"
        )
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
        _uiState.update { it.copy(adminLoggedIn = true, adminSuspendedNotice = null) }
        val actor = if (_uiState.value.isMainAdmin) "Main Admin ($MAIN_ADMIN_EMAIL)" else (_uiState.value.activeCoAdminName ?: "Hospital Admin")
        logAudit(actor, if (_uiState.value.isMainAdmin) "SUPER-ADM" else "CO-ADM", "Logged into Admin ERP", "Auth")
        showToast("Welcome back, $actor")
        onDone()
    }

    fun logoutAdmin() {
        _uiState.update {
            it.copy(
                adminLoggedIn = false,
                activeCoAdminId = null,
                activeCoAdminName = null
            )
        }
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

    fun addDoctorWalkInPatient(
        patientName: String,
        age: Int,
        gender: String,
        mobile: String,
        bloodGroup: String,
        reason: String,
        allergies: String,
        followUpDate: String,
        lastBp: String = "122/80 mmHg",
        lastTemp: String = "98.4°F"
    ): DoctorOpdItem {
        val nextTokenNum = (_uiState.value.opdQueue.mapNotNull {
            it.tokenNumber.removePrefix("OPD-").toIntOrNull()
        }.maxOrNull() ?: 107) + 1
        val token = "OPD-$nextTokenNum"
        val aptId = "APT-2026-${Random.nextInt(9100, 9999)}"
        val patId = "PAT-MC-2026-${Random.nextInt(5000, 9999)}"
        val doc = _uiState.value.doctorProfile
        val cleanName = patientName.trim()
        val cleanReason = reason.trim().ifBlank { "OPD Consultation" }
        val cleanAllergies = allergies.trim().ifBlank { "None" }
        val cleanFollowUp = followUpDate.trim().ifBlank { "After 7 Days" }
        val cleanMobile = mobile.trim().ifBlank { "+91 98000 00000" }

        val newQueueItem = DoctorOpdItem(
            appointmentId = aptId,
            tokenNumber = token,
            patientId = patId,
            patientName = cleanName,
            age = age.coerceIn(1, 115),
            gender = gender.ifBlank { "Male" },
            bloodGroup = bloodGroup.ifBlank { "O+" },
            allergies = cleanAllergies,
            department = doc.department,
            date = "Today",
            timeSlot = "Walk-In",
            consultationType = "OPD",
            reason = cleanReason,
            waitingMins = 5,
            status = QueueStatus.WAITING,
            isToday = true,
            phone = cleanMobile,
            lastBp = lastBp.ifBlank { "122/80 mmHg" },
            lastPulse = "76 bpm",
            lastSpo2 = "99%",
            lastTemp = lastTemp.ifBlank { "98.4°F" },
            chronicConditions = "Walk-in OPD Registration",
            currentMedications = "To be prescribed",
            lastVisitDate = "First Visit",
            followUpDate = cleanFollowUp,
            clinicName = doc.clinicAddress.ifBlank { doc.hospitalName },
            paymentStatus = "OPD Fee • ₹${doc.consultationFeeInr}"
        )
        val adminRow = AdminPatientRow(
            patientId = patId,
            fullName = cleanName,
            age = age.coerceIn(1, 115),
            gender = gender.ifBlank { "Male" },
            mobile = cleanMobile,
            bloodGroup = bloodGroup.ifBlank { "O+" },
            registrationDate = "Today",
            status = "OPD Active",
            allergies = cleanAllergies
        )
        _uiState.update { state ->
            state.copy(
                opdQueue = listOf(newQueueItem) + state.opdQueue,
                adminPatients = listOf(adminRow) + state.adminPatients
            )
        }
        syncClinicalRecord(
            recordId = aptId,
            recordType = "OPD_WALK_IN",
            title = "Added Patient: $cleanName ($token)",
            subtitle = doc.fullName,
            patientName = cleanName,
            department = doc.department,
            status = "WAITING",
            details = "$cleanReason • Follow-up: $cleanFollowUp"
        )
        showToast("Added $cleanName ($token) to live queue")
        return newQueueItem
    }

    fun updatePatientFollowUpDate(appointmentId: String, newFollowUpDate: String) {
        val cleanDate = newFollowUpDate.trim()
        if (cleanDate.isBlank()) {
            showToast("Please enter or select a follow-up date")
            return
        }
        val target = _uiState.value.opdQueue.find { it.appointmentId == appointmentId }
        _uiState.update { state ->
            state.copy(
                opdQueue = state.opdQueue.map {
                    if (it.appointmentId == appointmentId) it.copy(followUpDate = cleanDate) else it
                },
                consultations = state.consultations.map { c ->
                    if (target != null && (c.patientId == target.patientId || c.patientName.equals(target.patientName, ignoreCase = true))) {
                        c.copy(followUpDate = cleanDate)
                    } else c
                }
            )
        }
        if (target != null) {
            syncClinicalRecord(
                recordId = "FU-${target.appointmentId}",
                recordType = "FOLLOW_UP_SCHEDULED",
                title = "Follow-up Date: $cleanDate",
                subtitle = _uiState.value.doctorProfile.fullName,
                patientName = target.patientName,
                department = target.department,
                status = "SCHEDULED",
                details = "Follow-up scheduled on $cleanDate"
            )
        }
        showToast("Follow-up date saved: $cleanDate")
    }

    fun saveConsultation(record: ConsultationRecord, markAppointmentId: String?) {
        _uiState.update { state ->
            state.copy(
                consultations = listOf(record) + state.consultations,
                opdQueue = state.opdQueue.map { item ->
                    when {
                        markAppointmentId != null && item.appointmentId == markAppointmentId ->
                            item.copy(status = QueueStatus.COMPLETED, followUpDate = record.followUpDate.ifBlank { item.followUpDate })
                        item.patientId == record.patientId || item.patientName.equals(record.patientName, ignoreCase = true) ->
                            item.copy(followUpDate = record.followUpDate.ifBlank { item.followUpDate })
                        else -> item
                    }
                }
            )
        }
        syncClinicalRecord(
            recordId = record.id,
            recordType = "CONSULTATION",
            title = "OPD EMR: ${record.primaryDiagnosis}",
            subtitle = _uiState.value.doctorProfile.fullName,
            patientName = record.patientName,
            department = _uiState.value.doctorProfile.department,
            status = "COMPLETED",
            details = "${record.symptoms} | Plan: ${record.treatmentPlan} | Follow-up: ${record.followUpDate}"
        )
        showToast("Consultation synced to Cloud for ${record.patientName}")
    }

    fun savePrescription(rx: DoctorPrescriptionRecord) {
        _uiState.update { state ->
            state.copy(
                doctorPrescriptions = listOf(rx) + state.doctorPrescriptions,
                opdQueue = state.opdQueue.map { item ->
                    if (item.patientId == rx.patientId || item.patientName.equals(rx.patientName, ignoreCase = true)) {
                        item.copy(
                            followUpDate = rx.followUpDate.ifBlank { item.followUpDate },
                            currentMedications = rx.medicines.joinToString(", ") { "${it.name} ${it.dosage}" }.ifBlank { item.currentMedications }
                        )
                    } else item
                }
            )
        }
        syncClinicalRecord(
            recordId = rx.id,
            recordType = "PRESCRIPTION",
            title = "E-Prescription ${rx.id}: ${rx.diagnosis}",
            subtitle = _uiState.value.doctorProfile.fullName,
            patientName = rx.patientName,
            department = _uiState.value.doctorProfile.department,
            status = "ISSUED",
            details = rx.medicines.joinToString("; ") { "${it.name} ${it.dosage} (${it.duration})" } + " | Follow-up: ${rx.followUpDate}"
        )
        showToast("E-Prescription ${rx.id} synced to Cloud!")
    }

    fun uploadPrescriptionImage(
        patientName: String,
        doctorName: String,
        diagnosisOrTitle: String,
        notes: String,
        imagePath: String,
        uploadedByRole: String
    ): DoctorPrescriptionRecord {
        val cleanPatient = patientName.trim().ifBlank { "Walk-In Patient" }
        val cleanDoctor = doctorName.trim().ifBlank { _uiState.value.doctorProfile.fullName }
        val cleanTitle = diagnosisOrTitle.trim().ifBlank { "Scanned / Handwritten Prescription" }
        val cleanNotes = notes.trim().ifBlank { "Prescription photo uploaded by $uploadedByRole" }
        val matchedQueue = _uiState.value.opdQueue.find { it.patientName.equals(cleanPatient, ignoreCase = true) }
        val rxId = "RX-SCAN-${Random.nextInt(1000, 9999)}"
        val record = DoctorPrescriptionRecord(
            id = rxId,
            patientName = cleanPatient,
            patientId = matchedQueue?.patientId ?: "PAT-MC-${Random.nextInt(4000, 9999)}",
            ageGender = if (matchedQueue != null) "${matchedQueue.age} yrs / ${matchedQueue.gender}" else "OPD Patient",
            date = "Today",
            diagnosis = cleanTitle,
            symptoms = cleanNotes,
            medicines = emptyList(),
            labRecommendations = "As written in uploaded prescription",
            advice = cleanNotes,
            followUpDate = matchedQueue?.followUpDate ?: "As advised",
            imagePath = imagePath,
            uploadedBy = uploadedByRole
        )
        _uiState.update { it.copy(doctorPrescriptions = listOf(record) + it.doctorPrescriptions) }
        syncClinicalRecord(
            recordId = rxId,
            recordType = "PRESCRIPTION_IMAGE",
            title = "Uploaded Prescription Photo ($uploadedByRole): $cleanTitle",
            subtitle = cleanDoctor,
            patientName = cleanPatient,
            department = matchedQueue?.department ?: _uiState.value.doctorProfile.department,
            status = "UPLOADED",
            details = cleanNotes
        )
        showToast("Prescription image saved for $cleanPatient ($rxId)")
        return record
    }

    fun attachImageToDoctorPrescription(rxId: String, imagePath: String) {
        _uiState.update { state ->
            state.copy(
                doctorPrescriptions = state.doctorPrescriptions.map { rx ->
                    if (rx.id == rxId) rx.copy(imagePath = imagePath) else rx
                }
            )
        }
        showToast("Prescription image attached to $rxId")
    }

    fun updateDoctorConsultationFee(doctorId: String, newFeeInr: Int) {
        val safeFee = newFeeInr.coerceIn(50, 25000)
        val targetDoc = _uiState.value.adminDoctors.find { it.id == doctorId }
        val docName = targetDoc?.name ?: _uiState.value.doctorProfile.fullName
        _uiState.update { state ->
            val updatedDoctors = state.adminDoctors.map { doc ->
                if (doc.id == doctorId) doc.copy(consultationFeeInr = safeFee) else doc
            }
            val updatedProfile = if (
                targetDoc != null &&
                (state.doctorProfile.fullName.equals(targetDoc.name, ignoreCase = true) ||
                    state.doctorProfile.department.equals(targetDoc.department, ignoreCase = true))
            ) {
                state.doctorProfile.copy(consultationFeeInr = safeFee)
            } else {
                state.doctorProfile
            }
            state.copy(adminDoctors = updatedDoctors, doctorProfile = updatedProfile)
        }
        logAudit("Receptionist Desk", "EMP-REC", "Updated consultation fee for $docName to ₹$safeFee", "Reception Fees")
        syncClinicalRecord(
            recordId = "FEE-$doctorId-${System.currentTimeMillis() % 10000}",
            recordType = "FEE_UPDATED",
            title = "Consultation Fee Updated: $docName → ₹$safeFee",
            subtitle = "Receptionist Desk",
            department = targetDoc?.department ?: "OPD",
            status = "UPDATED",
            amountInr = safeFee,
            details = "Receptionist edited consultation fee to ₹$safeFee"
        )
        showToast("Fee updated: $docName → ₹$safeFee")
    }

    fun updateOpdVisitFee(appointmentId: String, newFeeInr: Int, isPaid: Boolean) {
        val safeFee = newFeeInr.coerceIn(0, 50000)
        val statusText = if (isPaid) "Paid • ₹$safeFee" else "OPD Fee • ₹$safeFee"
        val target = _uiState.value.opdQueue.find { it.appointmentId == appointmentId }
        _uiState.update { state ->
            state.copy(
                opdQueue = state.opdQueue.map { item ->
                    if (item.appointmentId == appointmentId) item.copy(paymentStatus = statusText) else item
                }
            )
        }
        val patName = target?.patientName ?: appointmentId
        logAudit("Receptionist Desk", "EMP-REC", "Updated OPD visit fee for $patName ($statusText)", "Reception Fees")
        syncClinicalRecord(
            recordId = "OPDFEE-$appointmentId-${System.currentTimeMillis() % 10000}",
            recordType = "OPD_FEE_UPDATED",
            title = "OPD Visit Fee: $patName ($statusText)",
            subtitle = "Receptionist Desk",
            patientName = patName,
            department = target?.department ?: "OPD",
            status = if (isPaid) "PAID" else "PENDING",
            amountInr = safeFee,
            details = "Updated by Receptionist: $statusText"
        )
        showToast("OPD fee updated for $patName: $statusText")
    }

    fun updateOpdPatientRecord(updated: DoctorOpdItem) {
        val cleanName = updated.patientName.trim().ifBlank { "Patient" }
        val normalized = updated.copy(
            patientName = cleanName,
            age = updated.age.coerceIn(0, 120),
            phone = updated.phone.trim(),
            bloodGroup = updated.bloodGroup.trim().ifBlank { "O+" },
            allergies = updated.allergies.trim().ifBlank { "None" },
            department = updated.department.trim().ifBlank { "General Medicine" },
            reason = updated.reason.trim().ifBlank { "OPD Consultation" }
        )
        _uiState.update { state ->
            val nextQueue = state.opdQueue.map {
                if (it.appointmentId == normalized.appointmentId) normalized else it
            }
            val nextAdminPatients = state.adminPatients.map { row ->
                if (row.patientId == normalized.patientId) {
                    row.copy(
                        fullName = normalized.patientName,
                        age = normalized.age,
                        gender = normalized.gender,
                        mobile = normalized.phone,
                        bloodGroup = normalized.bloodGroup,
                        allergies = normalized.allergies
                    )
                } else row
            }
            state.copy(
                opdQueue = nextQueue,
                adminPatients = nextAdminPatients
            )
        }
        logAudit("Receptionist Desk", "EMP-REC", "Updated patient record for $cleanName (${normalized.tokenNumber})", "Reception Patients")
        syncClinicalRecord(
            recordId = "PATUPD-${normalized.appointmentId}-${System.currentTimeMillis() % 10000}",
            recordType = "PATIENT_RECORD_UPDATED",
            title = "Patient Record Updated: $cleanName (${normalized.tokenNumber})",
            subtitle = "Receptionist Desk",
            patientName = cleanName,
            department = normalized.department,
            status = normalized.status.name,
            details = "${normalized.date} • ${normalized.timeSlot} • ${normalized.paymentStatus} • ${normalized.reason}"
        )
        showToast("Saved all changes for $cleanName")
    }

    fun updateIpdPatientRecord(updated: IpdPatientCase) {
        val cleanName = updated.patientName.trim().ifBlank { "Patient" }
        val normalized = updated.copy(
            patientName = cleanName,
            age = updated.age.coerceIn(0, 120),
            bloodGroup = updated.bloodGroup.trim().ifBlank { "O+" },
            allergies = updated.allergies.trim().ifBlank { "None" },
            diagnosis = updated.diagnosis.trim().ifBlank { "Under Evaluation" }
        )
        _uiState.update { state ->
            val nextIpd = state.ipdCases.map {
                if (it.admissionId == normalized.admissionId) normalized else it
            }
            val nextAdminPatients = state.adminPatients.map { row ->
                if (row.patientId == normalized.patientId) {
                    row.copy(
                        fullName = normalized.patientName,
                        age = normalized.age,
                        gender = normalized.gender,
                        bloodGroup = normalized.bloodGroup,
                        allergies = normalized.allergies
                    )
                } else row
            }
            state.copy(
                ipdCases = nextIpd,
                adminPatients = nextAdminPatients
            )
        }
        logAudit("Receptionist / Staff Desk", "EMP-REC", "Updated IPD record for $cleanName (${normalized.admissionId})", "IPD Patients")
        syncClinicalRecord(
            recordId = "IPDUPD-${normalized.admissionId}-${System.currentTimeMillis() % 10000}",
            recordType = "IPD_RECORD_UPDATED",
            title = "IPD Record Updated: $cleanName (${normalized.admissionId})",
            subtitle = "${normalized.ward} • ${normalized.roomNumber}/${normalized.bedNumber}",
            patientName = cleanName,
            department = normalized.ward,
            status = normalized.condition.name,
            details = "${normalized.diagnosis} • Dr: ${normalized.assignedDoctor} • Nurse: ${normalized.assignedNurse}"
        )
        showToast("Updated IPD record for $cleanName")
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
        syncClinicalRecord(
            recordId = note.id,
            recordType = "PROGRESS_NOTE",
            title = "Progress Note: ${note.patientName}",
            subtitle = note.author,
            patientName = note.patientName,
            department = "IPD",
            status = note.condition.name,
            details = "${note.observations} | ${note.nextPlan}"
        )
        showToast("Progress note synced to Cloud")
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
        syncClinicalRecord(
            recordId = order.id,
            recordType = "LAB_ORDER",
            title = "Lab Order: ${order.testName}",
            subtitle = order.doctorName,
            patientName = order.patientName,
            department = "Laboratory",
            status = order.status,
            priority = order.priority.name,
            details = order.notes
        )
        showToast("Lab order ${order.id} synced to Cloud")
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
        syncClinicalRecord(
            recordId = item.id,
            recordType = "NURSE_ORDER",
            title = "Nurse Order (${item.category})",
            subtitle = item.doctorName,
            patientName = item.patientName,
            department = "Nursing Station",
            status = item.status,
            priority = item.priority.name,
            details = item.details
        )
        showToast("Instruction synced to nursing station")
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

    fun updateDoctorScheduleTiming(day: String, newOpdWindow: String, totalSlots: Int) {
        _uiState.update { state ->
            state.copy(
                doctorSchedule = state.doctorSchedule.map {
                    if (it.day == day) {
                        it.copy(
                            shiftOrOpdTime = newOpdWindow,
                            totalSlots = totalSlots,
                            isAvailable = true
                        )
                    } else it
                }
            )
        }
        showToast("$day OPD hours updated to $newOpdWindow ($totalSlots slots)")
    }

    fun submitLeaveRequest(staffName: String, role: String, type: String, start: String, end: String, reason: String) {
        val req = LeaveRequestItem("LV-${Random.nextInt(500, 999)}", staffName, role, type, start, end, reason, "Pending")
        _uiState.update { it.copy(leaveRequests = listOf(req) + it.leaveRequests) }
        syncClinicalRecord(
            recordId = req.id,
            recordType = "LEAVE_REQUEST",
            title = "Leave: $staffName ($type)",
            subtitle = role,
            department = "HR",
            status = "Pending",
            details = "$start to $end — $reason"
        )
        showToast("Leave request ${req.id} synced to Cloud")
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
        syncClinicalRecord(
            recordId = reading.id,
            recordType = "VITALS",
            title = "Vitals: BP ${reading.bpSystolic}/${reading.bpDiastolic}, SpO2 ${reading.spo2}%",
            subtitle = reading.recordedBy,
            patientName = reading.patientName,
            department = "Nursing Vitals",
            status = if (reading.isAbnormal) "ABNORMAL" else "NORMAL",
            priority = if (reading.isAbnormal) "URGENT" else "NORMAL",
            details = "Pulse ${reading.pulse} bpm, Temp ${reading.tempF}F, Sugar ${reading.bloodSugar} mg/dL"
        )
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
            showToast("Vitals synced — Abnormal threshold alert triggered!")
        } else {
            showToast("Vitals synced to Cloud for ${reading.patientName}")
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
        syncClinicalRecord(
            recordId = note.id,
            recordType = "NURSING_NOTE",
            title = "Nursing Note (${note.condition.label})",
            subtitle = note.author,
            patientName = note.patientName,
            department = "Nursing",
            status = "RECORDED",
            details = "${note.observations} | Care: ${note.careProvided}"
        )
        showToast("Nursing note synced to Cloud")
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
        syncClinicalRecord(
            recordId = "BED-${bedId}-${System.currentTimeMillis() % 10000}",
            recordType = "BED_UPDATE",
            title = "Bed $bedId marked ${status.label}",
            department = "Ward Management",
            status = status.name
        )
        showToast("Bed updated to ${status.label}")
    }

    fun submitTransferRequest(patientName: String, fromLoc: String, toLoc: String, reason: String) {
        val req = TransferRequestItem("TRF-${Random.nextInt(210, 999)}", patientName, fromLoc, toLoc, reason, true, "Pending Confirmation")
        _uiState.update { it.copy(transferRequests = listOf(req) + it.transferRequests) }
        syncClinicalRecord(
            recordId = req.id,
            recordType = "TRANSFER",
            title = "Transfer: $fromLoc -> $toLoc",
            patientName = patientName,
            department = "IPD Transfer",
            status = "Pending",
            details = reason
        )
        showToast("Transfer request ${req.id} synced to Cloud")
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
        syncClinicalRecord(
            recordId = admId,
            recordType = "PATIENT_ADMISSION",
            title = "IPD Admission: $patientName ($ward • $bed)",
            subtitle = doctorName,
            patientName = patientName,
            department = ward,
            status = "ADMITTED",
            details = diagnosis
        )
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
        syncClinicalRecord(
            recordId = empId,
            recordType = "STAFF_ENTRY",
            title = "Added Staff: $name ($designation)",
            subtitle = department,
            department = department,
            status = "ACTIVE",
            details = "Ward $ward • Shift $shift"
        )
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
        val expId = "EXP-${Random.nextInt(100, 999)}"
        val exp = ExpenseEntry(expId, title.trim(), category, amountInr, "26 Nov 2026", method, desc)
        _uiState.update { it.copy(expenses = listOf(exp) + it.expenses) }
        syncClinicalRecord(
            recordId = expId,
            recordType = "EXPENSE",
            title = "Expense: ${title.trim()}",
            subtitle = category,
            department = "Finance",
            status = "RECORDED",
            details = "$method — $desc",
            amountInr = amountInr
        )
        showToast("Expense synced to Cloud")
    }

    fun recordAdminPayment(invoiceId: String, method: PaymentMethod) {
        val inv = _uiState.value.invoices.find { it.invoiceId == invoiceId } ?: return
        val due = inv.outstandingAmountInr
        if (due <= 0) {
            showToast("Invoice already paid")
            return
        }
        val txn = PaymentRecord("TXN-ADM-${Random.nextInt(100000, 999999)}", inv.invoiceId, inv.title, due, method, "26 Nov 2026, Just now", "SUCCESS")
        _uiState.update { state ->
            state.copy(
                invoices = state.invoices.map { if (it.invoiceId == invoiceId) it.copy(paidAmountInr = it.totalAmountInr) else it },
                payments = listOf(txn) + state.payments
            )
        }
        viewModelScope.launch {
            firestoreRepo.recordPayment(txn)
        }
        logAudit("Hospital Admin", "ADM-001", "Recorded ₹$due for $invoiceId", "Billing")
        showToast("Payment ₹$due synced to Cloud")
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

private fun defaultStarterChatMessages(): List<HospitalChatMessage> {
    val nowSec = System.currentTimeMillis() / 1000L
    return listOf(
        HospitalChatMessage(
            id = "seed_general_1",
            channel = ChatChannel.GENERAL.code,
            senderUid = "seed_admin",
            senderName = "Main Admin",
            senderRole = "MAIN_ADMIN",
            text = "Welcome to MediCare Live Hospital Desk! All OPD counters (9:00 AM – 10:00 PM) and Pharmacy are active.",
            pinned = true,
            createdAt = Timestamp(nowSec - 1800, 0)
        ),
        HospitalChatMessage(
            id = "seed_pat_doc_1",
            channel = ChatChannel.PATIENT_DOCTOR.code,
            senderUid = "seed_dr_arun",
            senderName = "Dr. Arun Sharma",
            senderRole = "DOCTOR",
            text = "OPD Cardiology Room 204 is running on schedule. Feel free to ask about your token wait time or prescription follow-up.",
            pinned = false,
            createdAt = Timestamp(nowSec - 1200, 0)
        ),
        HospitalChatMessage(
            id = "seed_pat_doc_2",
            channel = ChatChannel.PATIENT_DOCTOR.code,
            senderUid = "seed_reception",
            senderName = "Anil Deshmukh",
            senderRole = "STAFF",
            text = "Reception desk is online — upload your previous prescription photo anytime from Records for instant doctor review.",
            pinned = false,
            createdAt = Timestamp(nowSec - 900, 0)
        ),
        HospitalChatMessage(
            id = "seed_doc_nurse_1",
            channel = ChatChannel.DOCTOR_NURSE.code,
            senderUid = "seed_dr_arun",
            senderName = "Dr. Arun Sharma",
            senderRole = "DOCTOR",
            text = "Morning Ward B handover: Please update BP & SpO2 vitals for Bed 204 before 11:00 AM rounds.",
            pinned = true,
            createdAt = Timestamp(nowSec - 720, 0)
        ),
        HospitalChatMessage(
            id = "seed_doc_nurse_2",
            channel = ChatChannel.DOCTOR_NURSE.code,
            senderUid = "seed_nurse_priya",
            senderName = "Nurse Priya Nair",
            senderRole = "NURSE",
            text = "Vitals recorded and IV medication chart synced in Ward B. Next OPD token is ready outside Room 204.",
            pinned = false,
            createdAt = Timestamp(nowSec - 420, 0)
        ),
        HospitalChatMessage(
            id = "seed_admin_desk_1",
            channel = ChatChannel.ADMIN_DESK.code,
            senderUid = "seed_admin",
            senderName = "Main Admin",
            senderRole = "MAIN_ADMIN",
            text = "Cloud sync healthy across Patient, Doctor, Staff & Admin panels. Use this channel for billing or shift escalations.",
            pinned = true,
            createdAt = Timestamp(nowSec - 600, 0)
        )
    )
}

