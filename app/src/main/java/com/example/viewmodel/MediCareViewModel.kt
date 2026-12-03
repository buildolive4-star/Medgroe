package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.data.firebase.MediCareFirestoreRepository
import com.example.data.firebase.unwrapFirestoreError
import com.example.util.FetchedAddressResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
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

data class PendingRegistration(
    val fullName: String = "",
    val mobile: String = "",
    val email: String = ""
)

data class MediCareUiState(
    val isLoggedIn: Boolean = true,
    val isLoading: Boolean = false,
    val cloudSyncError: String? = null,
    val pendingRegistration: PendingRegistration = PendingRegistration(),
    val patientProfile: PatientProfile = DemoSeedData.defaultPatient,
    val vitals: List<VitalSummary> = DemoSeedData.vitals,
    val doctors: List<Doctor> = DemoSeedData.doctors,
    val appointments: List<Appointment> = DemoSeedData.initialAppointments,
    val prescriptions: List<Prescription> = DemoSeedData.prescriptions,
    val labReports: List<LabReport> = DemoSeedData.labReports,
    val dischargeSummaries: List<DischargeSummary> = DemoSeedData.dischargeSummaries,
    val medicalHistory: List<MedicalHistoryItem> = DemoSeedData.medicalHistory,
    val ipdAdmission: IpdAdmission = DemoSeedData.currentIpdAdmission,
    val ipdTimeline: List<IpdTimelineEvent> = DemoSeedData.ipdTimeline,
    val invoices: List<Invoice> = DemoSeedData.initialInvoices,
    val payments: List<PaymentRecord> = DemoSeedData.initialPayments,
    val familyMembers: List<FamilyMember> = DemoSeedData.initialFamilyMembers,
    val healthDocuments: List<HealthDocument> = DemoSeedData.initialDocuments,
    val notifications: List<AppNotification> = DemoSeedData.initialNotifications,
    val supportTickets: List<SupportTicket> = emptyList(),
    val faqs: List<FaqItem> = DemoSeedData.faqs,
    val settings: AppSettings = AppSettings(),
    val ambulanceDispatched: Boolean = false,
    val detectedLocation: FetchedAddressResult? = null,
    val isDetectingLocation: Boolean = false,
    val locationError: String? = null,
    val recentlyVisitedDoctorIds: List<String> = listOf("doc_2", "doc_1", "doc_4")
) {
    val unreadNotificationCount: Int get() = notifications.count { !it.isRead }
    val nextUpcomingAppointment: Appointment?
        get() = appointments.firstOrNull { it.status == AppointmentStatus.UPCOMING }

    val lastVisitedDoctors: List<Pair<Doctor, String>>
        get() {
            val completedByDoc = appointments
                .filter { it.status == AppointmentStatus.COMPLETED }
                .associateBy { it.doctorId }
            val anyAptByDoc = appointments.associateBy { it.doctorId }
            val orderedIds = (
                appointments.filter { it.status == AppointmentStatus.COMPLETED }.map { it.doctorId } +
                recentlyVisitedDoctorIds +
                appointments.map { it.doctorId }
            ).distinct()
            return orderedIds.mapNotNull { docId ->
                val doc = doctors.find { it.id == docId } ?: return@mapNotNull null
                val apt = completedByDoc[docId] ?: anyAptByDoc[docId]
                val label = when {
                    apt?.status == AppointmentStatus.COMPLETED -> "Last visited: ${apt.date}"
                    apt != null -> "Booked: ${apt.date} • ${apt.timeSlot}"
                    else -> "Recently viewed"
                }
                doc to label
            }.take(4)
        }
}

class MediCareViewModel(
    private val firestoreRepo: MediCareFirestoreRepository,
    private val localRepo: LocalStorageRepository,
    private val currentUserId: String,
    private val signedInDisplayName: String = "",
    private val signedInEmail: String = ""
) : ViewModel() {

    private val _uiState = MutableStateFlow(buildInitialState())
    val uiState: StateFlow<MediCareUiState> = _uiState.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    init {
        if (currentUserId.isNotBlank()) {
            initializeCloudSync()
        }
    }

    private fun buildInitialState(): MediCareUiState {
        val paidMap = localRepo.loadInvoicePaidAmounts()
        val hydratedInvoices = DemoSeedData.initialInvoices.map { inv ->
            val savedPaid = paidMap[inv.invoiceId]
            if (savedPaid != null) inv.copy(paidAmountInr = savedPaid) else inv
        }
        val baseProfile = localRepo.loadProfile()
        val initialProfile = baseProfile.copy(
            fullName = signedInDisplayName.ifBlank { baseProfile.fullName },
            email = signedInEmail.ifBlank { baseProfile.email }
        )
        return MediCareUiState(
            isLoggedIn = true,
            patientProfile = initialProfile,
            appointments = localRepo.loadAppointments(),
            invoices = hydratedInvoices,
            payments = localRepo.loadPayments(),
            familyMembers = localRepo.loadFamilyMembers(),
            healthDocuments = localRepo.loadDocuments(),
            notifications = localRepo.loadNotifications(),
            supportTickets = localRepo.loadSupportTickets(),
            settings = localRepo.loadSettings(),
            detectedLocation = localRepo.loadSavedLocation()
        )
    }

    private fun initializeCloudSync() {
        viewModelScope.launch {
            val result = firestoreRepo.ensureUserProfile(
                defaultProfile = _uiState.value.patientProfile,
                darkMode = _uiState.value.settings.darkMode
            )
            result.onFailure { err ->
                _uiState.update { it.copy(cloudSyncError = err.localizedMessage ?: "Cloud profile sync paused") }
            }
        }

        // 1. Observe User Profile
        viewModelScope.launch {
            firestoreRepo.observeUserProfile(currentUserId)
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    val root = fsError ?: error
                    _uiState.update { it.copy(cloudSyncError = root.localizedMessage ?: "Profile sync failed") }
                }
                .collect { remote ->
                    if (remote != null) {
                        val merged = remote.toPatientProfile(_uiState.value.patientProfile)
                        localRepo.saveProfile(merged)
                        _uiState.update {
                            it.copy(
                                patientProfile = merged,
                                settings = it.settings.copy(darkMode = remote.darkMode),
                                cloudSyncError = null
                            )
                        }
                    }
                }
        }

        // 2. Observe Appointments
        viewModelScope.launch {
            firestoreRepo.observeAppointments(currentUserId)
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    val root = fsError ?: error
                    _uiState.update { it.copy(cloudSyncError = root.localizedMessage ?: "Appointments sync failed") }
                }
                .collect { remoteList ->
                    if (remoteList.isNotEmpty()) {
                        val remoteIds = remoteList.map { it.id }.toSet()
                        val merged = remoteList + DemoSeedData.initialAppointments.filterNot { it.id in remoteIds }
                        localRepo.saveAppointments(merged)
                        _uiState.update { it.copy(appointments = merged, cloudSyncError = null) }
                    }
                }
        }

        // 3. Observe Family Members
        viewModelScope.launch {
            firestoreRepo.observeFamilyMembers(currentUserId)
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    val root = fsError ?: error
                    _uiState.update { it.copy(cloudSyncError = root.localizedMessage ?: "Family sync failed") }
                }
                .collect { remoteList ->
                    if (remoteList.isNotEmpty()) {
                        localRepo.saveFamilyMembers(remoteList)
                        _uiState.update { it.copy(familyMembers = remoteList, cloudSyncError = null) }
                    }
                }
        }

        // 4. Observe Health Documents
        viewModelScope.launch {
            firestoreRepo.observeHealthDocuments(currentUserId)
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    val root = fsError ?: error
                    _uiState.update { it.copy(cloudSyncError = root.localizedMessage ?: "Documents sync failed") }
                }
                .collect { remoteList ->
                    if (remoteList.isNotEmpty()) {
                        val remoteIds = remoteList.map { it.id }.toSet()
                        val merged = remoteList + DemoSeedData.initialDocuments.filterNot { it.id in remoteIds }
                        localRepo.saveDocuments(merged)
                        _uiState.update { it.copy(healthDocuments = merged, cloudSyncError = null) }
                    }
                }
        }

        // 5. Observe Payments
        viewModelScope.launch {
            firestoreRepo.observePayments(currentUserId)
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    val root = fsError ?: error
                    _uiState.update { it.copy(cloudSyncError = root.localizedMessage ?: "Payments sync failed") }
                }
                .collect { remoteList ->
                    if (remoteList.isNotEmpty()) {
                        val remoteIds = remoteList.map { it.transactionId }.toSet()
                        val merged = remoteList + DemoSeedData.initialPayments.filterNot { it.transactionId in remoteIds }
                        localRepo.savePayments(merged)
                        _uiState.update { it.copy(payments = merged, cloudSyncError = null) }
                    }
                }
        }

        // 6. Observe Support Tickets
        viewModelScope.launch {
            firestoreRepo.observeSupportTickets(currentUserId)
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    val root = fsError ?: error
                    _uiState.update { it.copy(cloudSyncError = root.localizedMessage ?: "Tickets sync failed") }
                }
                .collect { remoteList ->
                    if (remoteList.isNotEmpty()) {
                        localRepo.saveSupportTickets(remoteList)
                        _uiState.update { it.copy(supportTickets = remoteList, cloudSyncError = null) }
                    }
                }
        }
    }

    fun showMessage(message: String) {
        _toastEvents.tryEmit(message)
    }

    fun loginWithCredentials(phoneOrEmail: String, password: String, onSuccess: () -> Unit) {
        if (phoneOrEmail.isBlank() || password.length < 4) {
            showMessage("Please enter valid mobile/email and password (min 4 chars).")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            delay(250)
            localRepo.setLoggedIn(true)
            _uiState.update { it.copy(isLoading = false, isLoggedIn = true) }
            showMessage("Welcome back, ${_uiState.value.patientProfile.fullName}!")
            onSuccess()
        }
    }

    fun demoQuickLogin(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            delay(200)
            localRepo.setLoggedIn(true)
            _uiState.update { it.copy(isLoading = false, isLoggedIn = true) }
            showMessage("Signed in as ${_uiState.value.patientProfile.fullName}")
            onSuccess()
        }
    }

    fun startRegistration(fullName: String, mobile: String, email: String, onNext: () -> Unit) {
        _uiState.update {
            it.copy(pendingRegistration = PendingRegistration(fullName.trim(), mobile.trim(), email.trim()))
        }
        showMessage("Verification code 123456 sent to ${mobile.trim()}")
        onNext()
    }

    fun verifyOtp(otp: String, onSuccess: () -> Unit) {
        if (otp.length != 6) {
            showMessage("Enter the 6-digit verification code (123456).")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            delay(300)
            _uiState.update { it.copy(isLoading = false) }
            showMessage("Mobile number verified!")
            onSuccess()
        }
    }

    fun completeProfileSetup(
        dob: String,
        gender: String,
        bloodGroup: String,
        address: String,
        emergencyName: String,
        emergencyPhone: String,
        onComplete: () -> Unit
    ) {
        val pending = _uiState.value.pendingRegistration
        val current = _uiState.value.patientProfile
        val updated = current.copy(
            fullName = pending.fullName.ifBlank { current.fullName },
            mobile = pending.mobile.ifBlank { current.mobile },
            email = pending.email.ifBlank { current.email },
            dateOfBirth = dob.ifBlank { current.dateOfBirth },
            gender = gender.ifBlank { current.gender },
            bloodGroup = bloodGroup.ifBlank { current.bloodGroup },
            address = address.ifBlank { current.address },
            emergencyContactName = emergencyName.ifBlank { current.emergencyContactName },
            emergencyContactPhone = emergencyPhone.ifBlank { current.emergencyContactPhone }
        )
        localRepo.saveProfile(updated)
        localRepo.setLoggedIn(true)
        _uiState.update { it.copy(patientProfile = updated, isLoggedIn = true) }
        viewModelScope.launch {
            firestoreRepo.updateUserProfile(updated)
        }
        showMessage("Patient profile saved to MediCare Cloud!")
        onComplete()
    }

    fun logout(onLoggedOut: () -> Unit) {
        localRepo.setLoggedIn(false)
        _uiState.update { it.copy(isLoggedIn = false) }
        showMessage("Signed out of MediCare Patient Panel")
        onLoggedOut()
    }

    fun setLocationDetecting(detecting: Boolean) {
        _uiState.update {
            it.copy(
                isDetectingLocation = detecting,
                locationError = if (detecting) null else it.locationError
            )
        }
    }

    fun onLocationDetected(result: FetchedAddressResult) {
        localRepo.saveLocation(result)
        _uiState.update {
            it.copy(
                detectedLocation = result,
                isDetectingLocation = false,
                locationError = null
            )
        }
    }

    fun saveManualArea(result: FetchedAddressResult) {
        localRepo.saveLocation(result)
        _uiState.update {
            it.copy(
                detectedLocation = result,
                isDetectingLocation = false,
                locationError = null
            )
        }
        showMessage("Area marked & saved: ${result.shortLocalityLabel}")
    }

    fun onLocationDetectionFailed(message: String) {
        _uiState.update {
            it.copy(
                isDetectingLocation = false,
                locationError = message
            )
        }
    }

    fun recordDoctorVisit(doctorId: String) {
        _uiState.update { state ->
            val updated = (listOf(doctorId) + state.recentlyVisitedDoctorIds.filterNot { it == doctorId }).take(6)
            state.copy(recentlyVisitedDoctorIds = updated)
        }
    }

    fun bookAppointment(
        doctor: Doctor,
        patientName: String,
        patientRelation: String,
        consultationType: ConsultationType,
        date: String,
        timeSlot: String,
        reason: String,
        onBooked: (String) -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val idSuffix = Random.nextInt(1000, 9999)
            val tokenInt = Random.nextInt(120, 290)
            val appointmentId = "APT-2026-$idSuffix"
            val tokenStr = "OPD-$tokenInt"
            val newApt = Appointment(
                id = appointmentId,
                doctorId = doctor.id,
                doctorName = doctor.name,
                doctorSpecialization = doctor.specialization,
                doctorDepartment = doctor.department,
                doctorIsFemale = doctor.isFemale,
                patientName = patientName.trim().ifBlank { _uiState.value.patientProfile.fullName },
                patientRelation = patientRelation.trim().ifBlank { "Self" },
                consultationType = consultationType,
                date = date,
                timeSlot = timeSlot,
                tokenNumber = tokenStr,
                reason = reason.ifBlank { "General clinical consultation" },
                feeInr = doctor.consultationFeeInr,
                status = AppointmentStatus.UPCOMING,
                currentServingToken = (tokenInt - 4).coerceAtLeast(100),
                myTokenNumberInt = tokenInt,
                estimatedWaitMins = 16,
                roomNumber = "OPD Room ${Random.nextInt(102, 315)}"
            )
            val cloudResult = firestoreRepo.createAppointment(newApt)
            firestoreRepo.publishHospitalSyncEvent(
                recordId = appointmentId,
                eventType = "APPOINTMENT_BOOKED",
                title = "OPD Booking: ${newApt.patientName} → ${doctor.name}",
                subtitle = tokenStr,
                patientName = newApt.patientName,
                department = doctor.department,
                status = "WAITING",
                priority = "NORMAL",
                details = "${newApt.date} • ${newApt.timeSlot} • ${newApt.reason}",
                amountInr = doctor.consultationFeeInr,
                authorName = newApt.patientName,
                authorRole = "PATIENT"
            )
            val updatedList = listOf(newApt) + _uiState.value.appointments
            val newNotif = AppNotification(
                id = "notif_${System.currentTimeMillis()}",
                title = "Appointment Confirmed ($tokenStr)",
                message = "Booked with ${doctor.name} for ${newApt.patientName} on $date at $timeSlot.",
                timeAgo = "Just now",
                type = NotificationType.APPOINTMENT,
                isRead = false
            )
            val updatedNotifs = listOf(newNotif) + _uiState.value.notifications
            localRepo.saveAppointments(updatedList)
            localRepo.saveNotifications(updatedNotifs)
            _uiState.update {
                it.copy(
                    isLoading = false,
                    appointments = updatedList,
                    notifications = updatedNotifs,
                    recentlyVisitedDoctorIds = (listOf(doctor.id) + it.recentlyVisitedDoctorIds.filterNot { id -> id == doctor.id }).take(6),
                    cloudSyncError = cloudResult.exceptionOrNull()?.localizedMessage
                )
            }
            showMessage(
                if (cloudResult.isSuccess) "Appointment $appointmentId synced to Cloud! Token: $tokenStr"
                else "Appointment $appointmentId saved locally (Cloud sync pending)"
            )
            onBooked(appointmentId)
        }
    }

    fun cancelAppointment(appointmentId: String) {
        val updated = _uiState.value.appointments.map {
            if (it.id == appointmentId) it.copy(status = AppointmentStatus.CANCELLED) else it
        }
        localRepo.saveAppointments(updated)
        _uiState.update { it.copy(appointments = updated) }
        viewModelScope.launch {
            firestoreRepo.updateAppointmentStatus(appointmentId, AppointmentStatus.CANCELLED)
        }
        showMessage("Appointment $appointmentId cancelled & synced.")
    }

    fun rescheduleAppointment(appointmentId: String, newDate: String, newSlot: String) {
        val target = _uiState.value.appointments.find { it.id == appointmentId } ?: return
        val slotMins = DemoSeedData.slotStartMinutes(newSlot)
        val slotIndex = ((slotMins - 9 * 60).coerceAtLeast(0) / 15)
        val dateShift = (newDate.hashCode().and(0x7FFFFFFF)) % 3
        val newTokenInt = 104 + (slotIndex * 2) + dateShift
        val patientsAhead = when {
            slotMins < 12 * 60 -> 2 + (slotIndex % 3)
            slotMins < 17 * 60 -> 1 + (slotIndex % 3)
            else -> 2 + (slotIndex % 4)
        }
        val newServing = (newTokenInt - patientsAhead).coerceAtLeast(100)
        val newWaitMins = (newTokenInt - newServing).coerceAtLeast(1) * 4
        val newTokenStr = "OPD-$newTokenInt"

        val updated = _uiState.value.appointments.map {
            if (it.id == appointmentId) {
                it.copy(
                    date = newDate,
                    timeSlot = newSlot,
                    tokenNumber = newTokenStr,
                    myTokenNumberInt = newTokenInt,
                    currentServingToken = newServing,
                    estimatedWaitMins = newWaitMins,
                    status = AppointmentStatus.UPCOMING
                )
            } else it
        }
        localRepo.saveAppointments(updated)
        _uiState.update { it.copy(appointments = updated) }
        viewModelScope.launch {
            firestoreRepo.updateAppointmentSchedule(
                appointmentId = appointmentId,
                newDate = newDate,
                newSlot = newSlot,
                tokenNumber = newTokenStr,
                myTokenNumberInt = newTokenInt,
                currentServingToken = newServing,
                estimatedWaitMins = newWaitMins
            )
            firestoreRepo.publishHospitalSyncEvent(
                recordId = appointmentId,
                eventType = "APPOINTMENT_MODIFIED",
                title = "Timing Modified: ${target.patientName} → ${target.doctorName}",
                subtitle = "$newTokenStr • $newSlot",
                patientName = target.patientName,
                department = target.doctorDepartment,
                status = "WAITING",
                priority = "NORMAL",
                details = "Queue auto-adjusted on the fly to $newDate • $newSlot (Token $newTokenStr, Wait ~$newWaitMins mins)",
                amountInr = target.feeInr,
                authorName = target.patientName,
                authorRole = "PATIENT"
            )
        }
        showMessage("Timing updated to $newDate • $newSlot — Queue adjusted (Token $newTokenStr, ~$newWaitMins min wait)")
    }

    fun refreshOpdQueue(appointmentId: String) {
        var nextServing = 0
        var nextWait = 0
        val updated = _uiState.value.appointments.map { apt ->
            if (apt.id == appointmentId && apt.currentServingToken < apt.myTokenNumberInt) {
                nextServing = apt.currentServingToken + 1
                val remaining = (apt.myTokenNumberInt - nextServing).coerceAtLeast(0)
                nextWait = remaining * 4
                apt.copy(
                    currentServingToken = nextServing,
                    estimatedWaitMins = nextWait
                )
            } else apt
        }
        localRepo.saveAppointments(updated)
        _uiState.update { it.copy(appointments = updated) }
        if (nextServing > 0) {
            viewModelScope.launch {
                firestoreRepo.updateAppointmentQueue(appointmentId, nextServing, nextWait)
            }
        }
        showMessage("OPD Queue status refreshed")
    }

    fun processDemoPayment(
        invoiceId: String,
        amountInr: Int,
        method: PaymentMethod,
        onPaid: (String) -> Unit
    ) {
        val invoice = _uiState.value.invoices.find { it.invoiceId == invoiceId } ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val txnId = "TXN-MC-${Random.nextInt(100000, 999999)}"
            val record = PaymentRecord(
                transactionId = txnId,
                invoiceId = invoice.invoiceId,
                invoiceTitle = invoice.title,
                amountInr = amountInr.coerceAtLeast(1),
                method = method,
                date = "26 Nov 2026, Just now",
                status = "SUCCESS"
            )
            val cloudResult = firestoreRepo.recordPayment(record)
            val updatedInvoices = _uiState.value.invoices.map {
                if (it.invoiceId == invoiceId) {
                    it.copy(paidAmountInr = (it.paidAmountInr + amountInr).coerceAtMost(it.totalAmountInr))
                } else it
            }
            val updatedPayments = listOf(record) + _uiState.value.payments
            val notif = AppNotification(
                id = "pay_${System.currentTimeMillis()}",
                title = "Payment Successful",
                message = "Payment of ₹$amountInr received for ${invoice.invoiceId} via ${method.label}. Ref: $txnId",
                timeAgo = "Just now",
                type = NotificationType.PAYMENT,
                isRead = false
            )
            val updatedNotifs = listOf(notif) + _uiState.value.notifications
            localRepo.saveInvoicePaidAmounts(updatedInvoices)
            localRepo.savePayments(updatedPayments)
            localRepo.saveNotifications(updatedNotifs)
            _uiState.update {
                it.copy(
                    isLoading = false,
                    invoices = updatedInvoices,
                    payments = updatedPayments,
                    notifications = updatedNotifs,
                    cloudSyncError = cloudResult.exceptionOrNull()?.localizedMessage
                )
            }
            showMessage("Payment synced to Cloud! Ref: $txnId")
            onPaid(txnId)
        }
    }

    fun updateProfile(profile: PatientProfile) {
        localRepo.saveProfile(profile)
        _uiState.update { it.copy(patientProfile = profile) }
        viewModelScope.launch {
            val result = firestoreRepo.updateUserProfile(profile)
            result.onFailure { err ->
                _uiState.update { it.copy(cloudSyncError = err.localizedMessage) }
            }
        }
        showMessage("Patient profile updated & synced to Cloud.")
    }

    fun saveFamilyMember(member: FamilyMember, isEdit: Boolean) {
        val updated = if (isEdit) {
            _uiState.value.familyMembers.map { if (it.id == member.id) member else it }
        } else {
            _uiState.value.familyMembers + member
        }
        localRepo.saveFamilyMembers(updated)
        _uiState.update { it.copy(familyMembers = updated) }
        viewModelScope.launch {
            firestoreRepo.saveFamilyMember(member, isEdit)
        }
        showMessage(if (isEdit) "Updated ${member.name}" else "Added ${member.name} to Family Members")
    }

    fun removeFamilyMember(memberId: String) {
        val updated = _uiState.value.familyMembers.filterNot { it.id == memberId }
        localRepo.saveFamilyMembers(updated)
        _uiState.update { it.copy(familyMembers = updated) }
        viewModelScope.launch {
            firestoreRepo.deleteFamilyMember(memberId)
        }
        showMessage("Family member removed.")
    }

    fun addHealthDocument(name: String, docType: String, fileSize: String, uriString: String, note: String) {
        val newDoc = HealthDocument(
            id = "doc_${System.currentTimeMillis()}",
            name = name.trim(),
            documentType = docType,
            uploadDate = "26 Nov 2026",
            fileSize = fileSize,
            uriString = uriString,
            summaryNote = note.ifBlank { "Uploaded to MediCare Patient Vault" }
        )
        val updated = listOf(newDoc) + _uiState.value.healthDocuments
        localRepo.saveDocuments(updated)
        _uiState.update { it.copy(healthDocuments = updated) }
        viewModelScope.launch {
            firestoreRepo.addHealthDocument(newDoc)
        }
        showMessage("Uploaded $name to Cloud Vault")
    }

    fun deleteHealthDocument(docId: String) {
        val updated = _uiState.value.healthDocuments.filterNot { it.id == docId }
        localRepo.saveDocuments(updated)
        _uiState.update { it.copy(healthDocuments = updated) }
        viewModelScope.launch {
            firestoreRepo.deleteHealthDocument(docId)
        }
        showMessage("Health document deleted.")
    }

    fun uploadPatientPrescriptionImage(
        title: String,
        doctorName: String,
        notes: String,
        imagePath: String
    ): Prescription {
        val profile = _uiState.value.patientProfile
        val cleanTitle = title.trim().ifBlank { "Uploaded Prescription Photo" }
        val cleanDoctor = doctorName.trim().ifBlank { "Attending Physician" }
        val cleanNotes = notes.trim().ifBlank { "Uploaded by patient from camera or gallery" }
        val rxId = "PRES-IMG-${Random.nextInt(1000, 9999)}"
        val newRx = Prescription(
            id = rxId,
            title = cleanTitle,
            date = "Today",
            doctorName = cleanDoctor,
            doctorQualification = "Uploaded Prescription Record",
            department = "OPD / Clinic",
            patientName = profile.fullName,
            patientId = profile.patientId,
            diagnosis = cleanTitle,
            symptoms = cleanNotes,
            medicines = emptyList(),
            labRecommendations = emptyList(),
            followUpDate = "As advised",
            advice = cleanNotes,
            imagePath = imagePath,
            uploadedBy = "Patient (${profile.fullName})"
        )
        _uiState.update { it.copy(prescriptions = listOf(newRx) + it.prescriptions) }
        viewModelScope.launch {
            firestoreRepo.publishHospitalSyncEvent(
                recordId = rxId,
                eventType = "PRESCRIPTION_IMAGE",
                title = "Patient Uploaded Prescription: $cleanTitle",
                subtitle = cleanDoctor,
                patientName = profile.fullName,
                department = "OPD",
                status = "UPLOADED",
                details = cleanNotes,
                authorName = profile.fullName,
                authorRole = "PATIENT"
            )
        }
        showMessage("Prescription image uploaded & saved ($rxId)")
        return newRx
    }

    fun attachImageToPrescription(prescriptionId: String, imagePath: String) {
        _uiState.update { state ->
            state.copy(
                prescriptions = state.prescriptions.map { rx ->
                    if (rx.id == prescriptionId) {
                        rx.copy(imagePath = imagePath, uploadedBy = rx.uploadedBy.ifBlank { "Patient" })
                    } else rx
                }
            )
        }
        showMessage("Prescription image attached to $prescriptionId")
    }

    fun syncDoctorFeesFromReception(updatedDoctors: List<Doctor>) {
        if (updatedDoctors.isEmpty()) return
        val feeById = updatedDoctors.associate { it.id to it.consultationFeeInr }
        val feeByName = updatedDoctors.associate { it.name.lowercase() to it.consultationFeeInr }
        _uiState.update { state ->
            var changed = false
            val synced = state.doctors.map { doc ->
                val newFee = feeById[doc.id] ?: feeByName[doc.name.lowercase()]
                if (newFee != null && newFee != doc.consultationFeeInr) {
                    changed = true
                    doc.copy(consultationFeeInr = newFee)
                } else doc
            }
            if (changed) state.copy(doctors = synced) else state
        }
    }

    fun markNotificationRead(id: String) {
        val updated = _uiState.value.notifications.map {
            if (it.id == id) it.copy(isRead = true) else it
        }
        localRepo.saveNotifications(updated)
        _uiState.update { it.copy(notifications = updated) }
    }

    fun markAllNotificationsRead() {
        val updated = _uiState.value.notifications.map { it.copy(isRead = true) }
        localRepo.saveNotifications(updated)
        _uiState.update { it.copy(notifications = updated) }
        showMessage("All notifications marked as read")
    }

    fun createSupportTicket(subject: String, category: String, message: String) {
        val ticket = SupportTicket(
            id = "TKT-${Random.nextInt(1000, 9999)}",
            subject = subject.trim().ifBlank { "Support Inquiry" },
            category = category.trim().ifBlank { "General" },
            message = message.trim().ifBlank { "Please assist." },
            createdDate = "26 Nov 2026",
            status = "OPEN"
        )
        val updated = listOf(ticket) + _uiState.value.supportTickets
        localRepo.saveSupportTickets(updated)
        _uiState.update { it.copy(supportTickets = updated) }
        viewModelScope.launch {
            firestoreRepo.createSupportTicket(ticket)
        }
        showMessage("Support ticket ${ticket.id} synced to Cloud!")
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        val updated = transform(_uiState.value.settings)
        localRepo.saveSettings(updated)
        _uiState.update { it.copy(settings = updated) }
        viewModelScope.launch {
            firestoreRepo.updateDarkMode(updated.darkMode)
        }
    }

    fun requestAmbulance(pickupAddress: String) {
        _uiState.update { it.copy(ambulanceDispatched = true) }
        viewModelScope.launch {
            val alertId = "AMB-${System.currentTimeMillis()}"
            firestoreRepo.logClinicalRecord(
                recordId = alertId,
                recordType = "EMERGENCY_ALERT",
                title = "ALS Ambulance Dispatched",
                subtitle = pickupAddress,
                patientName = _uiState.value.patientProfile.fullName,
                department = "Emergency",
                status = "DISPATCHED",
                priority = "CRITICAL",
                details = "Pickup location: $pickupAddress"
            )
            firestoreRepo.publishHospitalSyncEvent(
                recordId = alertId,
                eventType = "EMERGENCY_ALERT",
                title = "Patient Ambulance Request (GPS)",
                subtitle = pickupAddress,
                patientName = _uiState.value.patientProfile.fullName,
                department = "Emergency",
                status = "Active",
                priority = "CRITICAL",
                details = "Pickup: $pickupAddress • Contact: ${_uiState.value.patientProfile.mobile}",
                authorName = _uiState.value.patientProfile.fullName,
                authorRole = "PATIENT"
            )
        }
        showMessage("Emergency ALS Ambulance dispatched to $pickupAddress (ETA: 8 mins)")
    }
}
