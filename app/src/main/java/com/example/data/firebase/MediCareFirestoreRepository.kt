package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.*
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class MediCareFirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(resolveFirestore(context))

    companion object {
        fun resolveFirestore(context: Context): FirebaseFirestore {
            val databaseId = context.applicationContext
                .getString(R.string.firestore_database_id)
                .trim()
            return if (databaseId.isBlank() || databaseId == "(default)") {
                FirebaseFirestore.getInstance()
            } else {
                FirebaseFirestore.getInstance(databaseId)
            }
        }
    }

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in before accessing Firestore.")

    private fun sanitizeDocId(raw: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        return cleaned.ifBlank { "doc_${System.currentTimeMillis()}" }
    }

    // ---- 1. User Profile ----
    fun observeUserProfile(userId: String): Flow<FirestoreUserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            FirestoreUserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsError ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(
        defaultProfile: PatientProfile,
        darkMode: Boolean
    ): Result<Unit> {
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val user = auth.currentUser
            val docRef = db.collection("users").document(uid)
            path = docRef.path
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val resolvedName = user?.displayName?.takeIf { it.isNotBlank() }
                    ?: user?.phoneNumber?.takeIf { it.isNotBlank() }
                    ?: defaultProfile.fullName
                val resolvedMobile = user?.phoneNumber?.takeIf { it.isNotBlank() }
                    ?: defaultProfile.mobile
                val resolvedEmail = user?.email?.takeIf { it.isNotBlank() } ?: ""
                val payload = mapOf<String, Any?>(
                    "patientId" to defaultProfile.patientId.take(64),
                    "fullName" to resolvedName.take(120),
                    "mobile" to resolvedMobile.take(32),
                    "email" to resolvedEmail.take(160),
                    "dateOfBirth" to defaultProfile.dateOfBirth.take(40),
                    "gender" to defaultProfile.gender.take(32),
                    "bloodGroup" to defaultProfile.bloodGroup.take(16),
                    "address" to defaultProfile.address.take(300),
                    "emergencyContactName" to defaultProfile.emergencyContactName.take(120),
                    "emergencyContactPhone" to defaultProfile.emergencyContactPhone.take(32),
                    "darkMode" to darkMode,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(profile: PatientProfile, darkMode: Boolean? = null): Result<Unit> {
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            path = docRef.path
            val updates = mutableMapOf<String, Any>(
                "fullName" to profile.fullName.trim().ifBlank { "Patient" }.take(120),
                "mobile" to profile.mobile.trim().take(32),
                "email" to profile.email.trim().take(160),
                "dateOfBirth" to profile.dateOfBirth.trim().take(40),
                "gender" to profile.gender.trim().take(32),
                "bloodGroup" to profile.bloodGroup.trim().take(16),
                "address" to profile.address.trim().take(300),
                "emergencyContactName" to profile.emergencyContactName.trim().take(120),
                "emergencyContactPhone" to profile.emergencyContactPhone.trim().take(32),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (darkMode != null) {
                updates["darkMode"] = darkMode
            }
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateDarkMode(enabled: Boolean): Result<Unit> {
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            path = docRef.path
            docRef.update(
                mapOf(
                    "darkMode" to enabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // ---- 2. Appointments ----
    fun observeAppointments(userId: String): Flow<List<Appointment>> = flow {
        val path = "users/$userId/appointments"
        emitAll(
            db.collection("users").document(userId).collection("appointments")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreAppointment::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                        .map { it.toDomain() }
                }
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createAppointment(appointment: Appointment): Result<Unit> {
        var path = "users/unauthenticated/appointments"
        return try {
            val uid = requireUserId()
            val docId = sanitizeDocId(appointment.id)
            val docRef = db.collection("users").document(uid).collection("appointments").document(docId)
            path = docRef.path
            val payload = mapOf<String, Any?>(
                "doctorId" to appointment.doctorId.take(64),
                "doctorName" to appointment.doctorName.take(120),
                "doctorSpecialization" to appointment.doctorSpecialization.take(100),
                "doctorDepartment" to appointment.doctorDepartment.take(100),
                "doctorFemale" to appointment.doctorIsFemale,
                "patientName" to appointment.patientName.take(120),
                "patientRelation" to appointment.patientRelation.take(64),
                "consultationType" to appointment.consultationType.name,
                "date" to appointment.date.take(40),
                "timeSlot" to appointment.timeSlot.take(40),
                "tokenNumber" to appointment.tokenNumber.take(32),
                "reason" to appointment.reason.take(500),
                "feeInr" to appointment.feeInr.coerceIn(0, 500000),
                "status" to appointment.status.name,
                "currentServingToken" to appointment.currentServingToken.coerceIn(0, 10000),
                "myTokenNumberInt" to appointment.myTokenNumberInt.coerceIn(0, 10000),
                "estimatedWaitMins" to appointment.estimatedWaitMins.coerceIn(0, 1440),
                "roomNumber" to appointment.roomNumber.take(64),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateAppointmentSchedule(
        appointmentId: String,
        newDate: String,
        newSlot: String,
        tokenNumber: String? = null,
        myTokenNumberInt: Int? = null,
        currentServingToken: Int? = null,
        estimatedWaitMins: Int? = null
    ): Result<Unit> {
        var path = "users/unauthenticated/appointments/$appointmentId"
        return try {
            val uid = requireUserId()
            val docId = sanitizeDocId(appointmentId)
            val docRef = db.collection("users").document(uid).collection("appointments").document(docId)
            path = docRef.path
            val updates = mutableMapOf<String, Any>(
                "date" to newDate.take(40),
                "timeSlot" to newSlot.take(40),
                "status" to AppointmentStatus.UPCOMING.name,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!tokenNumber.isNullOrBlank()) updates["tokenNumber"] = tokenNumber.take(30)
            if (myTokenNumberInt != null) updates["myTokenNumberInt"] = myTokenNumberInt
            if (currentServingToken != null) updates["currentServingToken"] = currentServingToken
            if (estimatedWaitMins != null) updates["estimatedWaitMins"] = estimatedWaitMins
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateAppointmentStatus(
        appointmentId: String,
        status: AppointmentStatus
    ): Result<Unit> {
        var path = "users/unauthenticated/appointments/$appointmentId"
        return try {
            val uid = requireUserId()
            val docId = sanitizeDocId(appointmentId)
            val docRef = db.collection("users").document(uid).collection("appointments").document(docId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "status" to status.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateAppointmentQueue(
        appointmentId: String,
        servingToken: Int,
        waitMins: Int
    ): Result<Unit> {
        var path = "users/unauthenticated/appointments/$appointmentId"
        return try {
            val uid = requireUserId()
            val docId = sanitizeDocId(appointmentId)
            val docRef = db.collection("users").document(uid).collection("appointments").document(docId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "currentServingToken" to servingToken.coerceIn(0, 10000),
                    "estimatedWaitMins" to waitMins.coerceIn(0, 1440),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // ---- 3. Family Members ----
    fun observeFamilyMembers(userId: String): Flow<List<FamilyMember>> = flow {
        val path = "users/$userId/family_members"
        emitAll(
            db.collection("users").document(userId).collection("family_members")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreFamilyMember::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                        .map { it.toDomain() }
                }
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveFamilyMember(member: FamilyMember, isEdit: Boolean): Result<Unit> {
        var path = "users/unauthenticated/family_members"
        return try {
            val uid = requireUserId()
            val docId = sanitizeDocId(member.id)
            val docRef = db.collection("users").document(uid).collection("family_members").document(docId)
            path = docRef.path
            if (isEdit && docRef.get().await().exists()) {
                docRef.update(
                    mapOf(
                        "name" to member.name.trim().ifBlank { "Member" }.take(120),
                        "relation" to member.relation.trim().ifBlank { "Family" }.take(60),
                        "age" to member.age.coerceIn(0, 130),
                        "gender" to member.gender.trim().ifBlank { "Other" }.take(32),
                        "bloodGroup" to member.bloodGroup.trim().ifBlank { "O+" }.take(16),
                        "phone" to member.mobile.trim().take(32),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val payload = mapOf<String, Any?>(
                    "name" to member.name.trim().ifBlank { "Member" }.take(120),
                    "relation" to member.relation.trim().ifBlank { "Family" }.take(60),
                    "age" to member.age.coerceIn(0, 130),
                    "gender" to member.gender.trim().ifBlank { "Other" }.take(32),
                    "bloodGroup" to member.bloodGroup.trim().ifBlank { "O+" }.take(16),
                    "phone" to member.mobile.trim().take(32),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isEdit) OperationType.UPDATE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteFamilyMember(memberId: String): Result<Unit> {
        var path = "users/unauthenticated/family_members/$memberId"
        return try {
            val uid = requireUserId()
            val docId = sanitizeDocId(memberId)
            val docRef = db.collection("users").document(uid).collection("family_members").document(docId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // ---- 4. Health Documents ----
    fun observeHealthDocuments(userId: String): Flow<List<HealthDocument>> = flow {
        val path = "users/$userId/health_documents"
        emitAll(
            db.collection("users").document(userId).collection("health_documents")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreHealthDocument::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                        .map { it.toDomain() }
                }
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addHealthDocument(doc: HealthDocument): Result<Unit> {
        var path = "users/unauthenticated/health_documents"
        return try {
            val uid = requireUserId()
            val docId = sanitizeDocId(doc.id)
            val docRef = db.collection("users").document(uid).collection("health_documents").document(docId)
            path = docRef.path
            val payload = mapOf<String, Any?>(
                "name" to doc.name.trim().ifBlank { "Document" }.take(160),
                "docType" to doc.documentType.trim().ifBlank { "Medical Record" }.take(64),
                "uploadedDate" to doc.uploadDate.trim().ifBlank { "Today" }.take(40),
                "fileSizeLabel" to doc.fileSize.trim().ifBlank { "1.0 MB" }.take(32),
                "localUri" to doc.uriString.trim().take(500),
                "notes" to doc.summaryNote.trim().take(500),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteHealthDocument(documentId: String): Result<Unit> {
        var path = "users/unauthenticated/health_documents/$documentId"
        return try {
            val uid = requireUserId()
            val docId = sanitizeDocId(documentId)
            val docRef = db.collection("users").document(uid).collection("health_documents").document(docId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // ---- 5. Payments ----
    fun observePayments(userId: String): Flow<List<PaymentRecord>> = flow {
        val path = "users/$userId/payments"
        emitAll(
            db.collection("users").document(userId).collection("payments")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestorePaymentRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                        .map { it.toDomain() }
                }
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun recordPayment(payment: PaymentRecord): Result<Unit> {
        var path = "users/unauthenticated/payments"
        return try {
            val uid = requireUserId()
            val docId = sanitizeDocId(payment.transactionId)
            val docRef = db.collection("users").document(uid).collection("payments").document(docId)
            path = docRef.path
            val normalizedStatus = if (payment.status in setOf("SUCCESS", "PENDING", "FAILED")) {
                payment.status
            } else "SUCCESS"
            val payload = mapOf<String, Any?>(
                "invoiceId" to payment.invoiceId.take(64),
                "amountInr" to payment.amountInr.coerceIn(1, 50000000),
                "method" to payment.method.name.take(64),
                "date" to payment.date.ifBlank { "Today" }.take(64),
                "status" to normalizedStatus,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // ---- 6. Support Tickets ----
    fun observeSupportTickets(userId: String): Flow<List<SupportTicket>> = flow {
        val path = "users/$userId/support_tickets"
        emitAll(
            db.collection("users").document(userId).collection("support_tickets")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreSupportTicket::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                        .map { it.toDomain() }
                }
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createSupportTicket(ticket: SupportTicket): Result<Unit> {
        var path = "users/unauthenticated/support_tickets"
        return try {
            val uid = requireUserId()
            val docId = sanitizeDocId(ticket.id)
            val docRef = db.collection("users").document(uid).collection("support_tickets").document(docId)
            path = docRef.path
            val normalizedStatus = if (ticket.status in setOf("OPEN", "IN_PROGRESS", "CLOSED")) {
                ticket.status
            } else "OPEN"
            val payload = mapOf<String, Any?>(
                "subject" to ticket.subject.trim().ifBlank { "Hospital Support" }.take(160),
                "category" to ticket.category.trim().ifBlank { "General" }.take(64),
                "message" to ticket.message.trim().ifBlank { "Request details" }.take(1000),
                "createdDate" to ticket.createdDate.ifBlank { "Today" }.take(40),
                "status" to normalizedStatus,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // ---- 7. Unified Clinical & ERP Operational Records (Doctor / Staff / Admin) ----
    fun observeClinicalRecords(userId: String): Flow<List<FirestoreClinicalRecord>> = flow {
        val path = "users/$userId/clinical_records"
        emitAll(
            db.collection("users").document(userId).collection("clinical_records")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreClinicalRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun logClinicalRecord(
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
    ): Result<Unit> {
        var path = "users/unauthenticated/clinical_records"
        return try {
            val uid = requireUserId()
            val docId = sanitizeDocId(recordId)
            val docRef = db.collection("users").document(uid).collection("clinical_records").document(docId)
            path = docRef.path
            val payload = mapOf<String, Any?>(
                "recordType" to recordType,
                "title" to title.trim().ifBlank { recordType }.take(180),
                "subtitle" to subtitle.trim().take(200),
                "patientName" to patientName.trim().take(120),
                "department" to department.trim().take(100),
                "status" to status.trim().ifBlank { "ACTIVE" }.take(64),
                "priority" to priority.trim().ifBlank { "NORMAL" }.take(40),
                "details" to details.trim().take(2000),
                "amountInr" to amountInr.coerceIn(0, 100000000),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // ---- 8. Master Admin Live Feature Control & Broadcast Banner ----
    fun observeFeatureConfig(): Flow<HospitalFeatureConfig> = flow {
        val path = "hospital_system/control_config"
        emitAll(
            db.collection("hospital_system").document("control_config")
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            HospitalFeatureConfig::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ) ?: HospitalFeatureConfig()
                    } else {
                        HospitalFeatureConfig()
                    }
                }
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser != null) {
                        handleFirestoreError(fsError ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveFeatureConfig(config: HospitalFeatureConfig): Result<Unit> {
        val path = "hospital_system/control_config"
        return try {
            requireUserId()
            val email = auth.currentUser?.email?.takeIf { it.isNotBlank() } ?: MAIN_ADMIN_EMAIL
            val payload = mapOf<String, Any?>(
                "patientPanelEnabled" to config.patientPanelEnabled,
                "doctorPanelEnabled" to config.doctorPanelEnabled,
                "staffPanelEnabled" to config.staffPanelEnabled,
                "patientBookingEnabled" to config.patientBookingEnabled,
                "patientOpdQueueEnabled" to config.patientOpdQueueEnabled,
                "patientRecordsEnabled" to config.patientRecordsEnabled,
                "patientLabReportsEnabled" to config.patientLabReportsEnabled,
                "patientIpdEnabled" to config.patientIpdEnabled,
                "patientBillingEnabled" to config.patientBillingEnabled,
                "patientFamilyEnabled" to config.patientFamilyEnabled,
                "patientEmergencyEnabled" to config.patientEmergencyEnabled,
                "doctorOpdQueueEnabled" to config.doctorOpdQueueEnabled,
                "doctorPrescriptionEnabled" to config.doctorPrescriptionEnabled,
                "doctorIpdRoundsEnabled" to config.doctorIpdRoundsEnabled,
                "doctorLabOrdersEnabled" to config.doctorLabOrdersEnabled,
                "doctorNurseOrdersEnabled" to config.doctorNurseOrdersEnabled,
                "doctorScheduleLeaveEnabled" to config.doctorScheduleLeaveEnabled,
                "staffVitalsEnabled" to config.staffVitalsEnabled,
                "staffMedicationEnabled" to config.staffMedicationEnabled,
                "staffBedManagementEnabled" to config.staffBedManagementEnabled,
                "staffEmergencyAlertsEnabled" to config.staffEmergencyAlertsEnabled,
                "staffHeadNurseEnabled" to config.staffHeadNurseEnabled,
                "liveChatEnabled" to config.liveChatEnabled,
                "gpsAutofetchEnabled" to config.gpsAutofetchEnabled,
                "alertWhatsAppEnabled" to config.alertWhatsAppEnabled,
                "alertSmsEnabled" to config.alertSmsEnabled,
                "alertInAppEnabled" to config.alertInAppEnabled,
                "autoSendTokenAlert" to config.autoSendTokenAlert,
                "autoSendFollowUpReminders" to config.autoSendFollowUpReminders,
                "hospitalNoticeBanner" to config.hospitalNoticeBanner.trim().take(400),
                "updatedByEmail" to email.take(160),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            db.collection("hospital_system").document("control_config").set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // ---- 9. Co-Admin Registry (Managed exclusively by Main Admin buildolive4@gmail.com) ----
    fun observeCoAdmins(): Flow<List<CoAdminAccount>> = flow {
        val path = "co_admins"
        emitAll(
            db.collection("co_admins")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CoAdminAccount::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser != null) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createCoAdmin(name: String, plainPassword: String, roleLabel: String = "Co-Admin"): Result<Unit> {
        var path = "co_admins"
        return try {
            requireUserId()
            val cleanName = name.trim().take(80)
            if (cleanName.length < 2) {
                return Result.failure(IllegalArgumentException("Co-Admin name must be at least 2 characters."))
            }
            if (plainPassword.length < 4) {
                return Result.failure(IllegalArgumentException("Password must be at least 4 characters."))
            }
            val docId = sanitizeDocId("coadmin_${System.currentTimeMillis()}_${cleanName.take(12)}")
            val docRef = db.collection("co_admins").document(docId)
            path = docRef.path
            val (salt, hash) = CoAdminPasswordHasher.hashPassword(plainPassword)
            val creatorEmail = auth.currentUser?.email?.takeIf { it.isNotBlank() } ?: MAIN_ADMIN_EMAIL
            val payload = mapOf<String, Any?>(
                "name" to cleanName,
                "roleLabel" to roleLabel.trim().ifBlank { "Co-Admin" }.take(60),
                "status" to "ACTIVE",
                "passwordSalt" to salt,
                "passwordHash" to hash,
                "createdByEmail" to creatorEmail.take(160),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCoAdminStatus(coAdminId: String, suspend: Boolean): Result<Unit> {
        var path = "co_admins/$coAdminId"
        return try {
            requireUserId()
            val docId = sanitizeDocId(coAdminId)
            val docRef = db.collection("co_admins").document(docId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "status" to if (suspend) "SUSPENDED" else "ACTIVE",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun resetCoAdminPassword(coAdminId: String, newPassword: String): Result<Unit> {
        var path = "co_admins/$coAdminId"
        return try {
            requireUserId()
            if (newPassword.length < 4) {
                return Result.failure(IllegalArgumentException("Password must be at least 4 characters."))
            }
            val docId = sanitizeDocId(coAdminId)
            val docRef = db.collection("co_admins").document(docId)
            path = docRef.path
            val (salt, hash) = CoAdminPasswordHasher.hashPassword(newPassword)
            docRef.update(
                mapOf(
                    "passwordSalt" to salt,
                    "passwordHash" to hash,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCoAdmin(coAdminId: String): Result<Unit> {
        var path = "co_admins/$coAdminId"
        return try {
            requireUserId()
            val docId = sanitizeDocId(coAdminId)
            val docRef = db.collection("co_admins").document(docId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // ---- 10. Multi-Panel Live Hospital Chat ----
    fun observeHospitalChat(): Flow<List<HospitalChatMessage>> = flow {
        val path = "hospital_chat"
        emitAll(
            db.collection("hospital_chat")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        HospitalChatMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser != null) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun sendChatMessage(
        channel: ChatChannel,
        senderName: String,
        senderRole: String,
        text: String,
        pinned: Boolean = false
    ): Result<Unit> {
        var path = "hospital_chat"
        return try {
            val uid = requireUserId()
            val cleanText = text.trim().take(1500)
            if (cleanText.isEmpty()) {
                return Result.failure(IllegalArgumentException("Message cannot be empty."))
            }
            val docId = sanitizeDocId("msg_${System.currentTimeMillis()}_${uid.take(6)}")
            val docRef = db.collection("hospital_chat").document(docId)
            path = docRef.path
            val normalizedRole = if (senderRole in setOf("MAIN_ADMIN", "CO_ADMIN", "DOCTOR", "NURSE", "STAFF", "PATIENT")) {
                senderRole
            } else "PATIENT"
            val payload = mapOf<String, Any?>(
                "channel" to channel.code,
                "senderUid" to uid.take(128),
                "senderName" to senderName.trim().ifBlank { "MediCare User" }.take(120),
                "senderRole" to normalizedRole,
                "senderEmail" to (auth.currentUser?.email ?: "").take(160),
                "text" to cleanText,
                "pinned" to pinned,
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun togglePinChatMessage(messageId: String, pinned: Boolean): Result<Unit> {
        var path = "hospital_chat/$messageId"
        return try {
            requireUserId()
            val docId = sanitizeDocId(messageId)
            val docRef = db.collection("hospital_chat").document(docId)
            path = docRef.path
            docRef.update(mapOf("pinned" to pinned)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteChatMessage(messageId: String): Result<Unit> {
        var path = "hospital_chat/$messageId"
        return try {
            requireUserId()
            val docId = sanitizeDocId(messageId)
            val docRef = db.collection("hospital_chat").document(docId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // ---- 11. Cross-Panel Real-Time Hospital Sync Stream ----
    fun observeHospitalSyncEvents(): Flow<List<HospitalSyncEvent>> = flow {
        val path = "hospital_sync"
        emitAll(
            db.collection("hospital_sync")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        HospitalSyncEvent::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser != null) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun publishHospitalSyncEvent(
        recordId: String,
        eventType: String,
        title: String,
        subtitle: String = "",
        patientName: String = "",
        department: String = "",
        status: String = "ACTIVE",
        priority: String = "NORMAL",
        details: String = "",
        amountInr: Int = 0,
        authorName: String = "",
        authorRole: String = "PATIENT"
    ): Result<Unit> {
        var path = "hospital_sync"
        return try {
            val uid = requireUserId()
            val docId = sanitizeDocId(recordId)
            val docRef = db.collection("hospital_sync").document(docId)
            path = docRef.path
            val allowedTypes = setOf(
                "APPOINTMENT_BOOKED", "CONSULTATION", "PRESCRIPTION", "LAB_ORDER",
                "NURSE_ORDER", "VITALS", "BED_UPDATE", "PATIENT_ADMISSION",
                "EMERGENCY_ALERT", "TRANSFER", "ANNOUNCEMENT", "AUDIT_LOG"
            )
            val safeType = if (eventType in allowedTypes) eventType else "AUDIT_LOG"
            val safeRole = if (authorRole in setOf("MAIN_ADMIN", "CO_ADMIN", "DOCTOR", "NURSE", "STAFF", "PATIENT")) {
                authorRole
            } else "PATIENT"
            val payload = mapOf<String, Any?>(
                "eventType" to safeType,
                "title" to title.trim().ifBlank { safeType }.take(180),
                "subtitle" to subtitle.trim().take(200),
                "patientName" to patientName.trim().take(120),
                "department" to department.trim().take(100),
                "status" to status.trim().ifBlank { "ACTIVE" }.take(64),
                "priority" to priority.trim().ifBlank { "NORMAL" }.take(40),
                "details" to details.trim().take(2000),
                "amountInr" to amountInr.coerceIn(0, 100000000),
                "authorUid" to uid.take(128),
                "authorName" to authorName.trim().ifBlank { auth.currentUser?.displayName ?: "MediCare Staff" }.take(120),
                "authorRole" to safeRole,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }
}

