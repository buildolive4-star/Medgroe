package com.example.util

import com.example.data.Doctor

enum class SearchSuggestionType(val badgeLabel: String) {
    DOCTOR("Doctor"),
    CLINIC("Clinic"),
    HOSPITAL("Hospital"),
    DEPARTMENT("Specialty")
}

data class SearchSuggestion(
    val id: String,
    val title: String,
    val subtitle: String,
    val type: SearchSuggestionType,
    val query: String,
    val doctorId: String? = null
)

object SmartSearchEngine {

    /**
     * Generates live autocomplete suggestions across Doctor Name, Clinic Name,
     * Hospital Name, and Department/Specialization for the Patient Search Bar.
     */
    fun buildSuggestions(
        doctors: List<Doctor>,
        rawQuery: String,
        maxSuggestions: Int = 8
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
            // Quick popular suggestions when search bar is focused with empty query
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

        // 1. Direct Doctor matches (Name or Specialization)
        doctors.filter {
            it.name.contains(query, ignoreCase = true) ||
                it.specialization.contains(query, ignoreCase = true)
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

        // 3. Hospital Name matches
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

        // 4. Department / Specialization matches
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
     * Filters doctors by Doctor Name, Clinic Name, Hospital Name, Specialization, or Department.
     */
    fun filterDoctors(
        doctors: List<Doctor>,
        query: String,
        selectedDepartment: String = "All",
        availableTodayOnly: Boolean = false,
        sortOption: String = "Default"
    ): List<Doctor> {
        val clean = query.trim()
        return doctors
            .filter { doc ->
                val matchesQuery = clean.isBlank() ||
                    doc.name.contains(clean, ignoreCase = true) ||
                    doc.specialization.contains(clean, ignoreCase = true) ||
                    doc.department.contains(clean, ignoreCase = true) ||
                    doc.clinicName.contains(clean, ignoreCase = true) ||
                    doc.hospitalName.contains(clean, ignoreCase = true)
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
