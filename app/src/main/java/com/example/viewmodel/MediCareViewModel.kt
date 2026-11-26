package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

data class PendingRegistration(
    val fullName: String = "",
    val mobile: String = "",
    val email: String = ""
)

data class MediCareUiState(
    val isLoggedIn: Boolean = false,
    val isLoading: Boolean = false,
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
    val ambulanceDispatched: Boolean = false
) {
    val unreadNotificationCount: Int get() = notifications.count { !it.isRead }
    val nextUpcomingAppointment: Appointment?
        get() = appointments.firstOrNull { it.status == AppointmentStatus.UPCOMING }
}

class MediCareViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = LocalStorageRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(buildInitialState())
    val uiState: StateFlow<MediCareUiState> = _uiState.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    private fun buildInitialState(): MediCareUiState {
        val paidMap = repo.loadInvoicePaidAmounts()
        val hydratedInvoices = DemoSeedData.initialInvoices.map { inv ->
            val savedPaid = paidMap[inv.invoiceId]
            if (savedPaid != null) inv.copy(paidAmountInr = savedPaid) else inv
        }
        return MediCareUiState(
            isLoggedIn = repo.isLoggedIn(),
            patientProfile = repo.loadProfile(),
            appointments = repo.loadAppointments(),
            invoices = hydratedInvoices,
            payments = repo.loadPayments(),
            familyMembers = repo.loadFamilyMembers(),
            healthDocuments = repo.loadDocuments(),
            notifications = repo.loadNotifications(),
            supportTickets = repo.loadSupportTickets(),
            settings = repo.loadSettings()
        )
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
            delay(450)
            repo.setLoggedIn(true)
            _uiState.update { it.copy(isLoading = false, isLoggedIn = true) }
            showMessage("Welcome back, ${_uiState.value.patientProfile.fullName}!")
            onSuccess()
        }
    }

    fun demoQuickLogin(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            delay(300)
            repo.setLoggedIn(true)
            _uiState.update { it.copy(isLoading = false, isLoggedIn = true) }
            showMessage("Signed in as demo patient ${_uiState.value.patientProfile.fullName}")
            onSuccess()
        }
    }

    fun startRegistration(fullName: String, mobile: String, email: String, onNext: () -> Unit) {
        _uiState.update {
            it.copy(pendingRegistration = PendingRegistration(fullName.trim(), mobile.trim(), email.trim()))
        }
        showMessage("Demo OTP 123456 sent to ${mobile.trim()}")
        onNext()
    }

    fun verifyOtp(otp: String, onSuccess: () -> Unit) {
        if (otp.length != 6) {
            showMessage("Enter the 6-digit OTP (Demo OTP: 123456).")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            delay(400)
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
        repo.saveProfile(updated)
        repo.setLoggedIn(true)
        _uiState.update { it.copy(patientProfile = updated, isLoggedIn = true) }
        showMessage("Patient profile setup completed!")
        onComplete()
    }

    fun logout(onLoggedOut: () -> Unit) {
        repo.setLoggedIn(false)
        _uiState.update { it.copy(isLoggedIn = false) }
        showMessage("Signed out of MediCare Patient Panel")
        onLoggedOut()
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
            delay(500)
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
                patientName = patientName,
                patientRelation = patientRelation,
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
            val updatedList = listOf(newApt) + _uiState.value.appointments
            val newNotif = AppNotification(
                id = "notif_${System.currentTimeMillis()}",
                title = "Appointment Confirmed ($tokenStr)",
                message = "Booked with ${doctor.name} for $patientName on $date at $timeSlot.",
                timeAgo = "Just now",
                type = NotificationType.APPOINTMENT,
                isRead = false
            )
            val updatedNotifs = listOf(newNotif) + _uiState.value.notifications
            repo.saveAppointments(updatedList)
            repo.saveNotifications(updatedNotifs)
            _uiState.update {
                it.copy(
                    isLoading = false,
                    appointments = updatedList,
                    notifications = updatedNotifs
                )
            }
            showMessage("Appointment $appointmentId confirmed! Token: $tokenStr")
            onBooked(appointmentId)
        }
    }

    fun cancelAppointment(appointmentId: String) {
        val updated = _uiState.value.appointments.map {
            if (it.id == appointmentId) it.copy(status = AppointmentStatus.CANCELLED) else it
        }
        repo.saveAppointments(updated)
        _uiState.update { it.copy(appointments = updated) }
        showMessage("Appointment $appointmentId has been cancelled.")
    }

    fun rescheduleAppointment(appointmentId: String, newDate: String, newSlot: String) {
        val updated = _uiState.value.appointments.map {
            if (it.id == appointmentId) {
                it.copy(date = newDate, timeSlot = newSlot, status = AppointmentStatus.UPCOMING)
            } else it
        }
        repo.saveAppointments(updated)
        _uiState.update { it.copy(appointments = updated) }
        showMessage("Rescheduled to $newDate at $newSlot")
    }

    fun refreshOpdQueue(appointmentId: String) {
        val updated = _uiState.value.appointments.map { apt ->
            if (apt.id == appointmentId && apt.currentServingToken < apt.myTokenNumberInt) {
                val nextServing = apt.currentServingToken + 1
                val remaining = (apt.myTokenNumberInt - nextServing).coerceAtLeast(0)
                apt.copy(
                    currentServingToken = nextServing,
                    estimatedWaitMins = remaining * 4
                )
            } else apt
        }
        repo.saveAppointments(updated)
        _uiState.update { it.copy(appointments = updated) }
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
            delay(700)
            val txnId = "TXN-MC-${Random.nextInt(100000, 999999)}"
            val record = PaymentRecord(
                transactionId = txnId,
                invoiceId = invoice.invoiceId,
                invoiceTitle = invoice.title,
                amountInr = amountInr,
                method = method,
                date = "26 Nov 2026, Just now",
                status = "Success (Demo)"
            )
            val updatedInvoices = _uiState.value.invoices.map {
                if (it.invoiceId == invoiceId) {
                    it.copy(paidAmountInr = (it.paidAmountInr + amountInr).coerceAtMost(it.totalAmountInr))
                } else it
            }
            val updatedPayments = listOf(record) + _uiState.value.payments
            val notif = AppNotification(
                id = "pay_${System.currentTimeMillis()}",
                title = "Payment Successful",
                message = "Demo payment of ₹$amountInr received for ${invoice.invoiceId} via ${method.label}. Ref: $txnId",
                timeAgo = "Just now",
                type = NotificationType.PAYMENT,
                isRead = false
            )
            val updatedNotifs = listOf(notif) + _uiState.value.notifications
            repo.saveInvoicePaidAmounts(updatedInvoices)
            repo.savePayments(updatedPayments)
            repo.saveNotifications(updatedNotifs)
            _uiState.update {
                it.copy(
                    isLoading = false,
                    invoices = updatedInvoices,
                    payments = updatedPayments,
                    notifications = updatedNotifs
                )
            }
            showMessage("Demo payment successful! Ref: $txnId")
            onPaid(txnId)
        }
    }

    fun updateProfile(profile: PatientProfile) {
        repo.saveProfile(profile)
        _uiState.update { it.copy(patientProfile = profile) }
        showMessage("Patient profile updated successfully.")
    }

    fun saveFamilyMember(member: FamilyMember, isEdit: Boolean) {
        val updated = if (isEdit) {
            _uiState.value.familyMembers.map { if (it.id == member.id) member else it }
        } else {
            _uiState.value.familyMembers + member
        }
        repo.saveFamilyMembers(updated)
        _uiState.update { it.copy(familyMembers = updated) }
        showMessage(if (isEdit) "Updated ${member.name}" else "Added ${member.name} to Family Members")
    }

    fun removeFamilyMember(memberId: String) {
        val updated = _uiState.value.familyMembers.filterNot { it.id == memberId }
        repo.saveFamilyMembers(updated)
        _uiState.update { it.copy(familyMembers = updated) }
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
        repo.saveDocuments(updated)
        _uiState.update { it.copy(healthDocuments = updated) }
        showMessage("Uploaded $name")
    }

    fun deleteHealthDocument(docId: String) {
        val updated = _uiState.value.healthDocuments.filterNot { it.id == docId }
        repo.saveDocuments(updated)
        _uiState.update { it.copy(healthDocuments = updated) }
        showMessage("Health document deleted.")
    }

    fun markNotificationRead(id: String) {
        val updated = _uiState.value.notifications.map {
            if (it.id == id) it.copy(isRead = true) else it
        }
        repo.saveNotifications(updated)
        _uiState.update { it.copy(notifications = updated) }
    }

    fun markAllNotificationsRead() {
        val updated = _uiState.value.notifications.map { it.copy(isRead = true) }
        repo.saveNotifications(updated)
        _uiState.update { it.copy(notifications = updated) }
        showMessage("All notifications marked as read")
    }

    fun createSupportTicket(subject: String, category: String, message: String) {
        val ticket = SupportTicket(
            id = "TKT-${Random.nextInt(1000, 9999)}",
            subject = subject.trim(),
            category = category,
            message = message.trim(),
            createdDate = "26 Nov 2026",
            status = "Submitted — Desk Assigned"
        )
        val updated = listOf(ticket) + _uiState.value.supportTickets
        repo.saveSupportTickets(updated)
        _uiState.update { it.copy(supportTickets = updated) }
        showMessage("Support ticket ${ticket.id} created!")
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        val updated = transform(_uiState.value.settings)
        repo.saveSettings(updated)
        _uiState.update { it.copy(settings = updated) }
    }

    fun requestAmbulance(pickupAddress: String) {
        _uiState.update { it.copy(ambulanceDispatched = true) }
        showMessage("Emergency ALS Ambulance dispatched to $pickupAddress (Demo ETA: 8 mins)")
    }
}
