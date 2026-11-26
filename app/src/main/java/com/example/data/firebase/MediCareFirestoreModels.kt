package com.example.data.firebase

import androidx.annotation.Keep
import com.example.data.*
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class FirestoreUserProfile(
    @DocumentId val id: String = "",
    val patientId: String = "PAT-MC-2026-4819",
    val fullName: String = "",
    val mobile: String = "",
    val email: String = "",
    val dateOfBirth: String = "",
    val gender: String = "",
    val bloodGroup: String = "",
    val address: String = "",
    val emergencyContactName: String = "",
    val emergencyContactPhone: String = "",
    val darkMode: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toPatientProfile(fallback: PatientProfile): PatientProfile = fallback.copy(
        patientId = patientId.ifBlank { fallback.patientId },
        fullName = fullName.ifBlank { fallback.fullName },
        mobile = mobile.ifBlank { fallback.mobile },
        email = email.ifBlank { fallback.email },
        dateOfBirth = dateOfBirth.ifBlank { fallback.dateOfBirth },
        gender = gender.ifBlank { fallback.gender },
        bloodGroup = bloodGroup.ifBlank { fallback.bloodGroup },
        address = address.ifBlank { fallback.address },
        emergencyContactName = emergencyContactName.ifBlank { fallback.emergencyContactName },
        emergencyContactPhone = emergencyContactPhone.ifBlank { fallback.emergencyContactPhone }
    )
}

@Keep
@IgnoreExtraProperties
data class FirestoreAppointment(
    @DocumentId val id: String = "",
    val doctorId: String = "",
    val doctorName: String = "",
    val doctorSpecialization: String = "",
    val doctorDepartment: String = "",
    val doctorFemale: Boolean = false,
    val patientName: String = "",
    val patientRelation: String = "Self",
    val consultationType: String = "OPD",
    val date: String = "",
    val timeSlot: String = "",
    val tokenNumber: String = "",
    val reason: String = "",
    val feeInr: Long = 0L,
    val status: String = "UPCOMING",
    val currentServingToken: Long = 100L,
    val myTokenNumberInt: Long = 105L,
    val estimatedWaitMins: Long = 15L,
    val roomNumber: String = "OPD Room 104",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(): Appointment = Appointment(
        id = id,
        doctorId = doctorId,
        doctorName = doctorName,
        doctorSpecialization = doctorSpecialization,
        doctorDepartment = doctorDepartment,
        doctorIsFemale = doctorFemale,
        patientName = patientName,
        patientRelation = patientRelation,
        consultationType = ConsultationType.entries.firstOrNull { it.name == consultationType }
            ?: ConsultationType.OPD,
        date = date,
        timeSlot = timeSlot,
        tokenNumber = tokenNumber,
        reason = reason,
        feeInr = feeInr.toInt(),
        status = AppointmentStatus.entries.firstOrNull { it.name == status }
            ?: AppointmentStatus.UPCOMING,
        currentServingToken = currentServingToken.toInt(),
        myTokenNumberInt = myTokenNumberInt.toInt(),
        estimatedWaitMins = estimatedWaitMins.toInt(),
        roomNumber = roomNumber
    )
}

@Keep
@IgnoreExtraProperties
data class FirestoreFamilyMember(
    @DocumentId val id: String = "",
    val name: String = "",
    val relation: String = "",
    val age: Long = 0L,
    val gender: String = "",
    val bloodGroup: String = "",
    val phone: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(): FamilyMember = FamilyMember(
        id = id,
        name = name,
        relation = relation,
        age = age.toInt(),
        gender = gender,
        bloodGroup = bloodGroup,
        mobile = phone
    )
}

@Keep
@IgnoreExtraProperties
data class FirestoreHealthDocument(
    @DocumentId val id: String = "",
    val name: String = "",
    val docType: String = "",
    val uploadedDate: String = "",
    val fileSizeLabel: String = "",
    val localUri: String = "",
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(): HealthDocument = HealthDocument(
        id = id,
        name = name,
        documentType = docType,
        uploadDate = uploadedDate,
        fileSize = fileSizeLabel,
        uriString = localUri,
        summaryNote = notes
    )
}

@Keep
@IgnoreExtraProperties
data class FirestorePaymentRecord(
    @DocumentId val id: String = "",
    val invoiceId: String = "",
    val amountInr: Long = 0L,
    val method: String = "",
    val date: String = "",
    val status: String = "SUCCESS",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(): PaymentRecord = PaymentRecord(
        transactionId = id,
        invoiceId = invoiceId,
        invoiceTitle = "Hospital Invoice $invoiceId",
        amountInr = amountInr.toInt(),
        method = PaymentMethod.entries.firstOrNull {
            it.name.equals(method, ignoreCase = true) || it.label.equals(method, ignoreCase = true)
        } ?: PaymentMethod.UPI,
        date = date,
        status = status
    )
}

@Keep
@IgnoreExtraProperties
data class FirestoreSupportTicket(
    @DocumentId val id: String = "",
    val subject: String = "",
    val category: String = "",
    val message: String = "",
    val createdDate: String = "",
    val status: String = "OPEN",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(): SupportTicket = SupportTicket(
        id = id,
        subject = subject,
        category = category,
        message = message,
        createdDate = createdDate,
        status = status
    )
}

@Keep
@IgnoreExtraProperties
data class FirestoreClinicalRecord(
    @DocumentId val id: String = "",
    val recordType: String = "AUDIT_LOG",
    val title: String = "",
    val subtitle: String = "",
    val patientName: String = "",
    val department: String = "",
    val status: String = "ACTIVE",
    val priority: String = "NORMAL",
    val details: String = "",
    val amountInr: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
