package com.example.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class LocalStorageRepository(context: Context) {

    private val prefs = context.getSharedPreferences("medicare_patient_local_v1", Context.MODE_PRIVATE)

    fun isLoggedIn(): Boolean = prefs.getBoolean("is_logged_in", false)

    fun setLoggedIn(loggedIn: Boolean) {
        prefs.edit().putBoolean("is_logged_in", loggedIn).apply()
    }

    fun loadProfile(): PatientProfile {
        val raw = prefs.getString("patient_profile", null) ?: return DemoSeedData.defaultPatient
        return runCatching {
            val o = JSONObject(raw)
            PatientProfile(
                patientId = o.optString("patientId", DemoSeedData.defaultPatient.patientId),
                fullName = o.optString("fullName", DemoSeedData.defaultPatient.fullName),
                mobile = o.optString("mobile", DemoSeedData.defaultPatient.mobile),
                email = o.optString("email", DemoSeedData.defaultPatient.email),
                dateOfBirth = o.optString("dateOfBirth", DemoSeedData.defaultPatient.dateOfBirth),
                gender = o.optString("gender", DemoSeedData.defaultPatient.gender),
                bloodGroup = o.optString("bloodGroup", DemoSeedData.defaultPatient.bloodGroup),
                address = o.optString("address", DemoSeedData.defaultPatient.address),
                emergencyContactName = o.optString("emergencyContactName", DemoSeedData.defaultPatient.emergencyContactName),
                emergencyContactPhone = o.optString("emergencyContactPhone", DemoSeedData.defaultPatient.emergencyContactPhone),
                allergies = o.optString("allergies", DemoSeedData.defaultPatient.allergies)
            )
        }.getOrDefault(DemoSeedData.defaultPatient)
    }

    fun saveProfile(profile: PatientProfile) {
        val o = JSONObject().apply {
            put("patientId", profile.patientId)
            put("fullName", profile.fullName)
            put("mobile", profile.mobile)
            put("email", profile.email)
            put("dateOfBirth", profile.dateOfBirth)
            put("gender", profile.gender)
            put("bloodGroup", profile.bloodGroup)
            put("address", profile.address)
            put("emergencyContactName", profile.emergencyContactName)
            put("emergencyContactPhone", profile.emergencyContactPhone)
            put("allergies", profile.allergies)
        }
        prefs.edit().putString("patient_profile", o.toString()).apply()
    }

    fun loadAppointments(): List<Appointment> {
        val raw = prefs.getString("appointments", null) ?: return DemoSeedData.initialAppointments
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                Appointment(
                    id = o.getString("id"),
                    doctorId = o.getString("doctorId"),
                    doctorName = o.getString("doctorName"),
                    doctorSpecialization = o.getString("doctorSpecialization"),
                    doctorDepartment = o.getString("doctorDepartment"),
                    doctorIsFemale = o.optBoolean("doctorIsFemale", false),
                    patientName = o.getString("patientName"),
                    patientRelation = o.optString("patientRelation", "Self"),
                    consultationType = runCatching { ConsultationType.valueOf(o.getString("consultationType")) }.getOrDefault(ConsultationType.OPD),
                    date = o.getString("date"),
                    timeSlot = o.getString("timeSlot"),
                    tokenNumber = o.getString("tokenNumber"),
                    reason = o.optString("reason", ""),
                    feeInr = o.optInt("feeInr", 600),
                    status = runCatching { AppointmentStatus.valueOf(o.getString("status")) }.getOrDefault(AppointmentStatus.UPCOMING),
                    currentServingToken = o.optInt("currentServingToken", 100),
                    myTokenNumberInt = o.optInt("myTokenNumberInt", 105),
                    estimatedWaitMins = o.optInt("estimatedWaitMins", 15),
                    roomNumber = o.optString("roomNumber", "OPD Room 201")
                )
            }
        }.getOrDefault(DemoSeedData.initialAppointments)
    }

    fun saveAppointments(items: List<Appointment>) {
        val arr = JSONArray()
        items.forEach { a ->
            arr.put(JSONObject().apply {
                put("id", a.id)
                put("doctorId", a.doctorId)
                put("doctorName", a.doctorName)
                put("doctorSpecialization", a.doctorSpecialization)
                put("doctorDepartment", a.doctorDepartment)
                put("doctorIsFemale", a.doctorIsFemale)
                put("patientName", a.patientName)
                put("patientRelation", a.patientRelation)
                put("consultationType", a.consultationType.name)
                put("date", a.date)
                put("timeSlot", a.timeSlot)
                put("tokenNumber", a.tokenNumber)
                put("reason", a.reason)
                put("feeInr", a.feeInr)
                put("status", a.status.name)
                put("currentServingToken", a.currentServingToken)
                put("myTokenNumberInt", a.myTokenNumberInt)
                put("estimatedWaitMins", a.estimatedWaitMins)
                put("roomNumber", a.roomNumber)
            })
        }
        prefs.edit().putString("appointments", arr.toString()).apply()
    }

    fun loadFamilyMembers(): List<FamilyMember> {
        val raw = prefs.getString("family_members", null) ?: return DemoSeedData.initialFamilyMembers
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                FamilyMember(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    relation = o.getString("relation"),
                    age = o.getInt("age"),
                    gender = o.getString("gender"),
                    bloodGroup = o.getString("bloodGroup"),
                    mobile = o.getString("mobile")
                )
            }
        }.getOrDefault(DemoSeedData.initialFamilyMembers)
    }

    fun saveFamilyMembers(items: List<FamilyMember>) {
        val arr = JSONArray()
        items.forEach { m ->
            arr.put(JSONObject().apply {
                put("id", m.id)
                put("name", m.name)
                put("relation", m.relation)
                put("age", m.age)
                put("gender", m.gender)
                put("bloodGroup", m.bloodGroup)
                put("mobile", m.mobile)
            })
        }
        prefs.edit().putString("family_members", arr.toString()).apply()
    }

    fun loadDocuments(): List<HealthDocument> {
        val raw = prefs.getString("health_documents", null) ?: return DemoSeedData.initialDocuments
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                HealthDocument(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    documentType = o.getString("documentType"),
                    uploadDate = o.getString("uploadDate"),
                    fileSize = o.getString("fileSize"),
                    uriString = o.optString("uriString", ""),
                    summaryNote = o.optString("summaryNote", "")
                )
            }
        }.getOrDefault(DemoSeedData.initialDocuments)
    }

    fun saveDocuments(items: List<HealthDocument>) {
        val arr = JSONArray()
        items.forEach { d ->
            arr.put(JSONObject().apply {
                put("id", d.id)
                put("name", d.name)
                put("documentType", d.documentType)
                put("uploadDate", d.uploadDate)
                put("fileSize", d.fileSize)
                put("uriString", d.uriString)
                put("summaryNote", d.summaryNote)
            })
        }
        prefs.edit().putString("health_documents", arr.toString()).apply()
    }

    fun loadNotifications(): List<AppNotification> {
        val raw = prefs.getString("notifications", null) ?: return DemoSeedData.initialNotifications
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                AppNotification(
                    id = o.getString("id"),
                    title = o.getString("title"),
                    message = o.getString("message"),
                    timeAgo = o.getString("timeAgo"),
                    type = runCatching { NotificationType.valueOf(o.getString("type")) }.getOrDefault(NotificationType.APPOINTMENT),
                    isRead = o.optBoolean("isRead", false)
                )
            }
        }.getOrDefault(DemoSeedData.initialNotifications)
    }

    fun saveNotifications(items: List<AppNotification>) {
        val arr = JSONArray()
        items.forEach { n ->
            arr.put(JSONObject().apply {
                put("id", n.id)
                put("title", n.title)
                put("message", n.message)
                put("timeAgo", n.timeAgo)
                put("type", n.type.name)
                put("isRead", n.isRead)
            })
        }
        prefs.edit().putString("notifications", arr.toString()).apply()
    }

    fun loadInvoicePaidAmounts(): Map<String, Int> {
        val raw = prefs.getString("invoice_paid_map", null) ?: return emptyMap()
        return runCatching {
            val o = JSONObject(raw)
            buildMap {
                o.keys().forEach { k -> put(k, o.getInt(k)) }
            }
        }.getOrDefault(emptyMap())
    }

    fun saveInvoicePaidAmounts(invoices: List<Invoice>) {
        val o = JSONObject()
        invoices.forEach { o.put(it.invoiceId, it.paidAmountInr) }
        prefs.edit().putString("invoice_paid_map", o.toString()).apply()
    }

    fun loadPayments(): List<PaymentRecord> {
        val raw = prefs.getString("payment_history", null) ?: return DemoSeedData.initialPayments
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                PaymentRecord(
                    transactionId = o.getString("transactionId"),
                    invoiceId = o.getString("invoiceId"),
                    invoiceTitle = o.getString("invoiceTitle"),
                    amountInr = o.getInt("amountInr"),
                    method = runCatching { PaymentMethod.valueOf(o.getString("method")) }.getOrDefault(PaymentMethod.UPI),
                    date = o.getString("date"),
                    status = o.optString("status", "Success")
                )
            }
        }.getOrDefault(DemoSeedData.initialPayments)
    }

    fun savePayments(items: List<PaymentRecord>) {
        val arr = JSONArray()
        items.forEach { p ->
            arr.put(JSONObject().apply {
                put("transactionId", p.transactionId)
                put("invoiceId", p.invoiceId)
                put("invoiceTitle", p.invoiceTitle)
                put("amountInr", p.amountInr)
                put("method", p.method.name)
                put("date", p.date)
                put("status", p.status)
            })
        }
        prefs.edit().putString("payment_history", arr.toString()).apply()
    }

    fun loadSupportTickets(): List<SupportTicket> {
        val raw = prefs.getString("support_tickets", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                SupportTicket(
                    id = o.getString("id"),
                    subject = o.getString("subject"),
                    category = o.getString("category"),
                    message = o.getString("message"),
                    createdDate = o.getString("createdDate"),
                    status = o.optString("status", "Open")
                )
            }
        }.getOrDefault(emptyList())
    }

    fun saveSupportTickets(items: List<SupportTicket>) {
        val arr = JSONArray()
        items.forEach { t ->
            arr.put(JSONObject().apply {
                put("id", t.id)
                put("subject", t.subject)
                put("category", t.category)
                put("message", t.message)
                put("createdDate", t.createdDate)
                put("status", t.status)
            })
        }
        prefs.edit().putString("support_tickets", arr.toString()).apply()
    }

    fun loadSettings(): AppSettings {
        val raw = prefs.getString("app_settings", null) ?: return AppSettings()
        return runCatching {
            val o = JSONObject(raw)
            AppSettings(
                darkMode = o.optBoolean("darkMode", false),
                appointmentAlerts = o.optBoolean("appointmentAlerts", true),
                labReportAlerts = o.optBoolean("labReportAlerts", true),
                billingAlerts = o.optBoolean("billingAlerts", true),
                smsUpdates = o.optBoolean("smsUpdates", true),
                language = o.optString("language", "English (India)"),
                shareRecordsWithDoctors = o.optBoolean("shareRecordsWithDoctors", true),
                biometricLockDemo = o.optBoolean("biometricLockDemo", false)
            )
        }.getOrDefault(AppSettings())
    }

    fun saveSettings(s: AppSettings) {
        val o = JSONObject().apply {
            put("darkMode", s.darkMode)
            put("appointmentAlerts", s.appointmentAlerts)
            put("labReportAlerts", s.labReportAlerts)
            put("billingAlerts", s.billingAlerts)
            put("smsUpdates", s.smsUpdates)
            put("language", s.language)
            put("shareRecordsWithDoctors", s.shareRecordsWithDoctors)
            put("biometricLockDemo", s.biometricLockDemo)
        }
        prefs.edit().putString("app_settings", o.toString()).apply()
    }

    fun loadSavedLocation(): com.example.util.FetchedAddressResult? {
        val raw = prefs.getString("saved_marked_area", null) ?: return null
        return runCatching {
            val o = JSONObject(raw)
            com.example.util.FetchedAddressResult(
                formattedAddress = o.getString("formattedAddress"),
                latitude = o.optDouble("latitude", 12.9716),
                longitude = o.optDouble("longitude", 77.5946),
                subLocality = o.optString("subLocality", ""),
                city = o.optString("city", ""),
                postalCode = o.optString("postalCode", ""),
                isManualPin = o.optBoolean("isManualPin", false)
            )
        }.getOrNull()
    }

    fun saveLocation(loc: com.example.util.FetchedAddressResult) {
        val o = JSONObject().apply {
            put("formattedAddress", loc.formattedAddress)
            put("latitude", loc.latitude)
            put("longitude", loc.longitude)
            put("subLocality", loc.subLocality)
            put("city", loc.city)
            put("postalCode", loc.postalCode)
            put("isManualPin", loc.isManualPin)
        }
        prefs.edit().putString("saved_marked_area", o.toString()).apply()
    }
}
