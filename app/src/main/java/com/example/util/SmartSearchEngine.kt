package com.example.util

import com.example.data.Doctor

enum class SearchSuggestionType(val badgeLabel: String) {
    DOCTOR("Doctor"),
    CLINIC("Clinic"),
    HOSPITAL("Hospital"),
    DEPARTMENT("Specialty"),
    MEDICINE("Medicine")
}

data class MedicineCatalogEntry(
    val id: String,
    val name: String,
    val genericName: String,
    val defaultDosage: String,
    val morning: Boolean,
    val afternoon: Boolean,
    val night: Boolean,
    val timingNote: String,
    val defaultDuration: String,
    val relatedDepartment: String,
    val commonUse: String
)

data class SearchSuggestion(
    val id: String,
    val title: String,
    val subtitle: String,
    val type: SearchSuggestionType,
    val query: String,
    val doctorId: String? = null,
    val medicineEntry: MedicineCatalogEntry? = null
)

object SmartSearchEngine {

    val clinicalMedicines: List<MedicineCatalogEntry> = listOf(
        MedicineCatalogEntry("med_dolo650", "Dolo 650 (Paracetamol)", "Paracetamol 650 mg", "1 Tab", true, true, true, "After food", "3 Days", "General Medicine", "Fever & body ache"),
        MedicineCatalogEntry("med_telma40", "Telma 40 (Telmisartan)", "Telmisartan 40 mg", "1 Tab", true, false, false, "After breakfast", "30 Days", "Cardiology", "Blood pressure control"),
        MedicineCatalogEntry("med_rosuvas5", "Rosuvas 5 (Rosuvastatin)", "Rosuvastatin 5 mg", "1 Tab", false, false, true, "After dinner", "30 Days", "Cardiology", "Cholesterol management"),
        MedicineCatalogEntry("med_ecosprin75", "Ecosprin 75 (Aspirin)", "Aspirin 75 mg", "1 Tab", false, true, false, "After lunch", "30 Days", "Cardiology", "Cardiac blood thinner"),
        MedicineCatalogEntry("med_amlong5", "Amlong 5 (Amlodipine)", "Amlodipine 5 mg", "1 Tab", true, false, false, "After breakfast", "30 Days", "Cardiology", "Hypertension care"),
        MedicineCatalogEntry("med_atorva10", "Atorva 10 (Atorvastatin)", "Atorvastatin 10 mg", "1 Tab", false, false, true, "After dinner", "30 Days", "Cardiology", "Lipid lowering"),
        MedicineCatalogEntry("med_clopilet75", "Clopilet 75 (Clopidogrel)", "Clopidogrel 75 mg", "1 Tab", false, true, false, "After lunch", "30 Days", "Cardiology", "Antiplatelet cardiac care"),
        MedicineCatalogEntry("med_metolar25", "Metolar XR 25 (Metoprolol)", "Metoprolol 25 mg", "1 Tab", true, false, false, "After breakfast", "30 Days", "Cardiology", "Heart rate & BP"),
        MedicineCatalogEntry("med_pan40", "Pan 40 (Pantoprazole)", "Pantoprazole 40 mg", "1 Tab", true, false, false, "Before breakfast", "10 Days", "General Medicine", "Acidity & gastritis"),
        MedicineCatalogEntry("med_augmentin625", "Augmentin 625 Duo", "Amoxicillin + Clavulanate", "1 Tab", true, false, true, "After food", "5 Days", "General Medicine", "Bacterial infections"),
        MedicineCatalogEntry("med_azee500", "Azee 500 (Azithromycin)", "Azithromycin 500 mg", "1 Tab", true, false, false, "After breakfast", "3 Days", "ENT", "Throat & respiratory infection"),
        MedicineCatalogEntry("med_montairlc", "Montair LC", "Montelukast + Levocetirizine", "1 Tab", false, false, true, "After dinner", "7 Days", "Pulmonology", "Allergy & sinus relief"),
        MedicineCatalogEntry("med_cetirizine", "Cetzine 10 (Cetirizine)", "Cetirizine 10 mg", "1 Tab", false, false, true, "After dinner", "5 Days", "Dermatology", "Skin & nasal allergy"),
        MedicineCatalogEntry("med_glycomet500", "Glycomet 500 (Metformin)", "Metformin 500 mg", "1 Tab", true, false, true, "After food", "30 Days", "General Medicine", "Blood sugar control"),
        MedicineCatalogEntry("med_amaryl1", "Amaryl 1mg (Glimepiride)", "Glimepiride 1 mg", "1 Tab", true, false, false, "Before breakfast", "30 Days", "General Medicine", "Type 2 diabetes"),
        MedicineCatalogEntry("med_zerodolp", "Zerodol-P", "Aceclofenac + Paracetamol", "1 Tab", true, false, true, "After food", "5 Days", "Orthopedics", "Joint & muscle pain"),
        MedicineCatalogEntry("med_shelcal500", "Shelcal 500 (Calcium + D3)", "Calcium 500mg + Vit D3", "1 Tab", false, true, false, "After lunch", "30 Days", "Orthopedics", "Bone strength"),
        MedicineCatalogEntry("med_uprise60k", "Uprise-D3 60K", "Cholecalciferol 60,000 IU", "1 Cap", true, false, false, "Weekly after milk", "8 Weeks", "Orthopedics", "Vitamin D supplementation"),
        MedicineCatalogEntry("med_omez20", "Omez 20 (Omeprazole)", "Omeprazole 20 mg", "1 Cap", true, false, false, "Before breakfast", "7 Days", "General Medicine", "Acid reflux"),
        MedicineCatalogEntry("med_emeset4", "Emeset 4 (Ondansetron)", "Ondansetron 4 mg", "1 Tab", true, false, true, "Before food", "3 Days", "General Medicine", "Nausea & vomiting"),
        MedicineCatalogEntry("med_calpol250", "Calpol 250 Syrup", "Paracetamol Paediatric", "5 ml", true, true, true, "After food", "3 Days", "Pediatrics", "Child fever & pain"),
        MedicineCatalogEntry("med_asthalin", "Asthalin Inhaler", "Salbutamol 100 mcg", "2 Puffs", true, false, true, "SOS / wheezing", "30 Days", "Pulmonology", "Asthma & breathlessness"),
        MedicineCatalogEntry("med_budecort", "Budecort 200 Inhaler", "Budesonide 200 mcg", "1 Puff", true, false, true, "Rinse mouth after", "30 Days", "Pulmonology", "Airway inflammation"),
        MedicineCatalogEntry("med_tbact", "T-Bact Ointment", "Mupirocin 2% topical", "Apply thin", true, false, true, "External use", "7 Days", "Dermatology", "Skin infection ointment"),
        MedicineCatalogEntry("med_candid", "Candid Cream", "Clotrimazole 1%", "Apply thin", true, false, true, "External use", "14 Days", "Dermatology", "Antifungal skin care"),
        MedicineCatalogEntry("med_folvite", "Folvite 5mg (Folic Acid)", "Folic Acid 5 mg", "1 Tab", true, false, false, "After breakfast", "30 Days", "Gynecology", "Prenatal & anemia support"),
        MedicineCatalogEntry("med_orozinc", "Zincovit Tablet", "Multivitamin + Zinc", "1 Tab", true, false, false, "After breakfast", "30 Days", "General Medicine", "Immunity & recovery"),
        MedicineCatalogEntry("med_gabapin", "Gabapin NT 100", "Gabapentin + Nortriptyline", "1 Tab", false, false, true, "At bedtime", "15 Days", "Neurology", "Nerve pain management")
    )

    /**
     * Generates live autocomplete suggestions across Doctor Name, Clinic Name,
     * Hospital Name, Department/Specialization, AND Clinical Medicines.
     */
    fun buildSuggestions(
        doctors: List<Doctor>,
        rawQuery: String,
        maxSuggestions: Int = 10,
        includeMedicines: Boolean = true
    ): List<SearchSuggestion> {
        val query = rawQuery.trim()
        val results = mutableListOf<SearchSuggestion>()
        val seenKeys = mutableSetOf<String>()

        fun addUnique(suggestion: SearchSuggestion) {
            val key = "${suggestion.type.name}:${suggestion.title.lowercase()}"
            if (seenKeys.add(key)) {
                results.add(suggestion)
            }
        }

        if (query.isBlank()) {
            // Instant popular suggestions across Doctors, Clinics, Hospitals, and Medicines when focused
            doctors.take(3).forEach { doc ->
                addUnique(
                    SearchSuggestion(
                        id = "doc_${doc.id}",
                        title = doc.name,
                        subtitle = "${doc.specialization} • ${doc.clinicName.ifBlank { doc.hospitalName }}",
                        type = SearchSuggestionType.DOCTOR,
                        query = doc.name,
                        doctorId = doc.id
                    )
                )
            }
            doctors.mapNotNull { it.clinicName.takeIf { name -> name.isNotBlank() } }
                .distinct()
                .take(2)
                .forEach { clinic ->
                    val hospital = doctors.firstOrNull { it.clinicName == clinic }?.hospitalName.orEmpty()
                    addUnique(
                        SearchSuggestion(
                            id = "clinic_${clinic.hashCode()}",
                            title = clinic,
                            subtitle = hospital.ifBlank { "OPD Specialty Clinic" },
                            type = SearchSuggestionType.CLINIC,
                            query = clinic
                        )
                    )
                }
            if (includeMedicines) {
                clinicalMedicines.take(3).forEach { med ->
                    addUnique(
                        SearchSuggestion(
                            id = med.id,
                            title = med.name,
                            subtitle = "${med.commonUse} • ${med.relatedDepartment}",
                            type = SearchSuggestionType.MEDICINE,
                            query = med.relatedDepartment,
                            medicineEntry = med
                        )
                    )
                }
            }
            doctors.map { it.hospitalName }
                .distinct()
                .take(2)
                .forEach { hospital ->
                    val count = doctors.count { it.hospitalName == hospital }
                    addUnique(
                        SearchSuggestion(
                            id = "hosp_${hospital.hashCode()}",
                            title = hospital,
                            subtitle = "$count Doctors Available",
                            type = SearchSuggestionType.HOSPITAL,
                            query = hospital
                        )
                    )
                }
            return results.take(maxSuggestions)
        }

        // 1. Direct Doctor matches (Name, Specialization, Locality)
        doctors.filter {
            it.name.contains(query, ignoreCase = true) ||
                it.specialization.contains(query, ignoreCase = true) ||
                it.locality.contains(query, ignoreCase = true)
        }.forEach { doc ->
            addUnique(
                SearchSuggestion(
                    id = "doc_${doc.id}",
                    title = doc.name,
                    subtitle = "${doc.specialization} • ${doc.clinicName.ifBlank { doc.hospitalName }}",
                    type = SearchSuggestionType.DOCTOR,
                    query = doc.name,
                    doctorId = doc.id
                )
            )
        }

        // 2. Clinic Name matches
        doctors.filter { it.clinicName.isNotBlank() && it.clinicName.contains(query, ignoreCase = true) }
            .forEach { doc ->
                addUnique(
                    SearchSuggestion(
                        id = "clinic_${doc.clinicName.hashCode()}",
                        title = doc.clinicName,
                        subtitle = "${doc.hospitalName} • ${doc.department}",
                        type = SearchSuggestionType.CLINIC,
                        query = doc.clinicName
                    )
                )
            }

        // 3. Medicine & Symptom matches (Doctor medicine suggestions!)
        if (includeMedicines) {
            buildMedicineSuggestions(query, maxResults = 4).forEach { med ->
                addUnique(
                    SearchSuggestion(
                        id = med.id,
                        title = med.name,
                        subtitle = "${med.commonUse} • Consult ${med.relatedDepartment}",
                        type = SearchSuggestionType.MEDICINE,
                        query = med.relatedDepartment,
                        medicineEntry = med
                    )
                )
            }
        }

        // 4. Hospital Name matches
        doctors.filter { it.hospitalName.contains(query, ignoreCase = true) }
            .forEach { doc ->
                val count = doctors.count { it.hospitalName == doc.hospitalName }
                addUnique(
                    SearchSuggestion(
                        id = "hosp_${doc.hospitalName.hashCode()}",
                        title = doc.hospitalName,
                        subtitle = "$count Specialists • OPD & Emergency",
                        type = SearchSuggestionType.HOSPITAL,
                        query = doc.hospitalName
                    )
                )
            }

        // 5. Department / Specialization matches
        doctors.filter {
            it.department.contains(query, ignoreCase = true) ||
                it.specialization.contains(query, ignoreCase = true)
        }.forEach { doc ->
            val count = doctors.count { it.department == doc.department }
            addUnique(
                SearchSuggestion(
                    id = "dept_${doc.department.hashCode()}",
                    title = doc.department,
                    subtitle = "$count Doctors in ${doc.department}",
                    type = SearchSuggestionType.DEPARTMENT,
                    query = doc.department
                )
            )
        }

        return results.take(maxSuggestions)
    }

    /**
     * Generates live medicine autocomplete suggestions for Doctor E-Prescription Builder & Search Bars.
     */
    fun buildMedicineSuggestions(
        rawQuery: String,
        maxResults: Int = 8
    ): List<MedicineCatalogEntry> {
        val q = rawQuery.trim()
        if (q.isBlank()) return clinicalMedicines.take(maxResults)
        return clinicalMedicines.filter { med ->
            med.name.contains(q, ignoreCase = true) ||
                med.genericName.contains(q, ignoreCase = true) ||
                med.commonUse.contains(q, ignoreCase = true) ||
                med.relatedDepartment.contains(q, ignoreCase = true)
        }.take(maxResults)
    }

    /**
     * Filters doctors by Doctor Name, Clinic Name, Hospital Name, Specialization, Department,
     * Locality, OR matching Medicine's related specialty department.
     */
    fun filterDoctors(
        doctors: List<Doctor>,
        query: String,
        selectedDepartment: String = "All",
        availableTodayOnly: Boolean = false,
        sortOption: String = "Default"
    ): List<Doctor> {
        val clean = query.trim()
        val matchedMedicineDepts = if (clean.length >= 2) {
            clinicalMedicines.filter {
                it.name.contains(clean, ignoreCase = true) ||
                    it.genericName.contains(clean, ignoreCase = true) ||
                    it.commonUse.contains(clean, ignoreCase = true)
            }.map { it.relatedDepartment.lowercase() }.toSet()
        } else {
            emptySet()
        }

        return doctors
            .filter { doc ->
                val matchesQuery = clean.isBlank() ||
                    doc.name.contains(clean, ignoreCase = true) ||
                    doc.specialization.contains(clean, ignoreCase = true) ||
                    doc.department.contains(clean, ignoreCase = true) ||
                    doc.clinicName.contains(clean, ignoreCase = true) ||
                    doc.hospitalName.contains(clean, ignoreCase = true) ||
                    doc.locality.contains(clean, ignoreCase = true) ||
                    doc.department.lowercase() in matchedMedicineDepts
                val matchesDept = selectedDepartment == "All" ||
                    doc.department.equals(selectedDepartment, ignoreCase = true)
                val matchesToday = !availableTodayOnly || doc.availableToday
                matchesQuery && matchesDept && matchesToday
            }
            .let { list ->
                when (sortOption) {
                    "Experience" -> list.sortedByDescending { it.experienceYears }
                    "Fee: Low to High" -> list.sortedBy { it.consultationFeeInr }
                    else -> list
                }
            }
    }
}
