package com.example.data

object DemoSeedData {

    fun generateFifteenMinSlots(vararg windows: Pair<Int, Int>): List<String> {
        val result = mutableListOf<String>()
        for ((startMin, endMin) in windows) {
            var cur = startMin
            while (cur + 15 <= endMin) {
                result.add(formatSlotRange(cur, cur + 15))
                cur += 15
            }
        }
        return result
    }

    private fun formatSlotRange(startMin: Int, endMin: Int): String {
        val sh24 = startMin / 60
        val sm = startMin % 60
        val eh24 = endMin / 60
        val em = endMin % 60
        val sPeriod = if (sh24 < 12) "AM" else "PM"
        val ePeriod = if (eh24 < 12) "AM" else "PM"
        val sh12 = when {
            sh24 == 0 -> 12
            sh24 > 12 -> sh24 - 12
            else -> sh24
        }
        val eh12 = when {
            eh24 == 0 -> 12
            eh24 > 12 -> eh24 - 12
            else -> eh24
        }
        val startStr = "$sh12:${sm.toString().padStart(2, '0')}"
        val endStr = "$eh12:${em.toString().padStart(2, '0')}"
        return if (sPeriod == ePeriod) "$startStr - $endStr $ePeriod" else "$startStr $sPeriod - $endStr $ePeriod"
    }

    fun slotStartMinutes(slot: String): Int {
        return try {
            val cleaned = slot.trim().uppercase()
            val startPart = cleaned.substringBefore("-").trim()
            val overallPeriod = when {
                startPart.endsWith("AM") -> "AM"
                startPart.endsWith("PM") -> "PM"
                cleaned.endsWith("AM") -> "AM"
                else -> "PM"
            }
            val timeDigits = startPart.replace("AM", "").replace("PM", "").trim()
            val parts = timeDigits.split(":")
            var h = parts.getOrNull(0)?.toIntOrNull() ?: 9
            val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
            if (overallPeriod == "PM" && h < 12) h += 12
            if (overallPeriod == "AM" && h == 12) h = 0
            h * 60 + m
        } catch (_: Exception) {
            9 * 60
        }
    }

    fun slotSessionOf(slot: String): String {
        val startMin = slotStartMinutes(slot)
        return when {
            startMin < 12 * 60 -> "Morning"
            startMin < 17 * 60 -> "Afternoon"
            else -> "Evening"
        }
    }

    val defaultFifteenMinSlots: List<String> = generateFifteenMinSlots(
        (9 * 60) to (13 * 60),
        (14 * 60) to (22 * 60)
    )

    val defaultPatient = PatientProfile(
        patientId = "PAT-MC-2026-4819",
        fullName = "Rohan Sharma",
        mobile = "+91 98765 43210",
        email = "rohan.sharma@medicare.in",
        dateOfBirth = "14 Aug 1994",
        gender = "Male",
        bloodGroup = "O+",
        address = "Flat 402, Greenview Residency, Indiranagar, Bengaluru, Karnataka 560038",
        emergencyContactName = "Meera Sharma (Spouse)",
        emergencyContactPhone = "+91 98450 22190",
        allergies = "Penicillin (Mild Rash)"
    )

    val vitals = listOf(
        VitalSummary("Blood Pressure", "118/76", "mmHg", "Normal", "Today, 08:30 AM"),
        VitalSummary("Heart Rate", "72", "bpm", "Normal", "Today, 08:30 AM"),
        VitalSummary("Temperature", "98.4", "°F", "Normal", "Today, 08:30 AM"),
        VitalSummary("Blood Sugar", "104", "mg/dL", "Fasting OK", "Yesterday, 07:45 AM")
    )

    val doctors = listOf(
        Doctor(
            id = "doc_1",
            name = "Dr. Arun Sharma",
            specialization = "Cardiologist",
            department = "Cardiology",
            qualification = "MBBS, MD (Medicine), DM (Cardiology)",
            experienceYears = 16,
            consultationFeeInr = 900,
            clinicName = "HeartBeat Cardiac Clinic • Indiranagar",
            hospitalName = "MediCare Multi-Speciality Hospital",
            availableTime = "09:00 AM – 09:00 PM",
            availableToday = true,
            isFemale = false,
            rating = 4.9f,
            reviewCount = 248,
            about = "Senior Interventional Cardiologist with 16+ years of expertise in preventive cardiology, echocardiography, heart failure management, and hypertension care.",
            services = listOf("ECG & 2D Echo Review", "Preventive Cardiac Screening", "Hypertension Care", "Angiography Consultation", "Post-Cardiac Follow-up"),
            timeSlots = generateFifteenMinSlots((9 * 60) to (13 * 60), (15 * 60) to (21 * 60)),
            reviews = listOf(
                DoctorReview("r1", "Rajesh Kulkarni", 5.0f, "18 Nov 2026", "Very calm and explains every ECG parameter clearly. Never rushes the consultation."),
                DoctorReview("r2", "Sunita Menon", 4.8f, "05 Nov 2026", "Helped stabilize my father's blood pressure with minimal medication.")
            ),
            locality = "Indiranagar",
            latitude = 12.9784,
            longitude = 77.6408,
            liveQueueCount = 4
        ),
        Doctor(
            id = "doc_2",
            name = "Dr. Priya Deshmukh",
            specialization = "General Physician",
            department = "General Medicine",
            qualification = "MBBS, MD (Internal Medicine)",
            experienceYears = 12,
            consultationFeeInr = 600,
            clinicName = "Deshmukh Family & Diabetes Clinic • Koramangala",
            hospitalName = "MediCare Multi-Speciality Hospital",
            availableTime = "09:00 AM – 10:00 PM",
            availableToday = true,
            isFemale = true,
            rating = 4.8f,
            reviewCount = 312,
            about = "Consultant Internal Medicine specialist focusing on diabetes management, viral infections, thyroid disorders, and preventive annual health checkups.",
            services = listOf("General OPD Consultation", "Diabetes & Thyroid Care", "Fever & Infection Clinic", "Annual Health Check Review"),
            timeSlots = generateFifteenMinSlots((9 * 60) to (13 * 60), (16 * 60) to (22 * 60)),
            reviews = listOf(
                DoctorReview("r3", "Karan Patel", 5.0f, "21 Nov 2026", "Accurate diagnosis and very empathetic approach. Highly recommended."),
                DoctorReview("r4", "Neha Joshi", 4.7f, "10 Nov 2026", "Follow-up plan for my thyroid was super clear and easy to follow.")
            ),
            locality = "Koramangala",
            latitude = 12.9352,
            longitude = 77.6245,
            liveQueueCount = 3
        ),
        Doctor(
            id = "doc_3",
            name = "Dr. Vikram Malhotra",
            specialization = "Orthopedic Surgeon",
            department = "Orthopedics",
            qualification = "MBBS, MS (Orthopedics)",
            experienceYears = 19,
            consultationFeeInr = 1000,
            clinicName = "Malhotra Joint & Spine Clinic • HSR Layout",
            hospitalName = "Apex Ortho & Spine Hospital",
            availableTime = "10:00 AM – 09:00 PM",
            availableToday = true,
            isFemale = false,
            rating = 4.9f,
            reviewCount = 195,
            about = "Renowned joint replacement and sports injury specialist known for minimally invasive arthroscopy and rapid physiotherapy rehabilitation.",
            services = listOf("Sports Injury Evaluation", "Knee & Hip Joint Care", "Spine & Back Pain Clinic", "Fracture Management"),
            timeSlots = generateFifteenMinSlots((10 * 60) to (13 * 60), (16 * 60) to (21 * 60)),
            reviews = listOf(
                DoctorReview("r5", "Amitabh Sen", 5.0f, "14 Nov 2026", "My knee pain improved tremendously with his conservative rehab plan.")
            ),
            locality = "HSR Layout",
            latitude = 12.9121,
            longitude = 77.6446,
            liveQueueCount = 5
        ),
        Doctor(
            id = "doc_4",
            name = "Dr. Ananya Iyer",
            specialization = "Pediatrician",
            department = "Pediatrics",
            qualification = "MBBS, MD (Pediatrics)",
            experienceYears = 10,
            consultationFeeInr = 650,
            clinicName = "LittleSteps Child Care Clinic • Whitefield",
            hospitalName = "Rainbow Children & MediCare Wing",
            availableTime = "10:00 AM – 10:00 PM",
            availableToday = true,
            isFemale = true,
            rating = 4.9f,
            reviewCount = 276,
            about = "Compassionate pediatrician specializing in child immunization, newborn nutrition, pediatric respiratory care, and growth monitoring.",
            services = listOf("Child Vaccination", "Newborn Wellness Check", "Pediatric Allergy Care", "Growth & Nutrition Counseling"),
            timeSlots = generateFifteenMinSlots((10 * 60) to (13 * 60), (16 * 60) to (22 * 60)),
            reviews = listOf(
                DoctorReview("r6", "Deepika Rao", 5.0f, "19 Nov 2026", "My son is never scared visiting Dr. Ananya. Extremely gentle and thorough.")
            ),
            locality = "Whitefield",
            latitude = 12.9698,
            longitude = 77.7500,
            liveQueueCount = 2
        ),
        Doctor(
            id = "doc_5",
            name = "Dr. Rajeshwari Nair",
            specialization = "Dermatologist",
            department = "Dermatology",
            qualification = "MBBS, MD (Dermatology, Venereology)",
            experienceYears = 14,
            consultationFeeInr = 800,
            clinicName = "Radiant Clinical Skin & Hair Clinic • Jayanagar",
            hospitalName = "MediCare Multi-Speciality Hospital",
            availableTime = "10:30 AM – 09:30 PM",
            availableToday = true,
            isFemale = true,
            rating = 4.7f,
            reviewCount = 164,
            about = "Clinical dermatologist treating eczema, acne, hair fall disorders, and skin allergies with evidence-based medical protocols.",
            services = listOf("Clinical Skin Allergy Care", "Acne & Scar Treatment", "Hair & Scalp Clinic", "Pediatric Dermatology"),
            timeSlots = generateFifteenMinSlots((10 * 60 + 30) to (13 * 60 + 30), (16 * 60 + 30) to (21 * 60 + 30)),
            reviews = listOf(
                DoctorReview("r7", "Pooja Bansal", 4.8f, "02 Nov 2026", "Honest advice without unnecessary cosmetic prescriptions.")
            ),
            locality = "Jayanagar",
            latitude = 12.9308,
            longitude = 77.5838,
            liveQueueCount = 6
        ),
        Doctor(
            id = "doc_6",
            name = "Dr. Siddharth Verma",
            specialization = "Neurologist",
            department = "Neurology",
            qualification = "MBBS, MD, DM (Neurology)",
            experienceYears = 15,
            consultationFeeInr = 1200,
            clinicName = "NeuroCare Migraine & Spine Clinic • MG Road",
            hospitalName = "NeuroPlus Specialty Hospital",
            availableTime = "09:30 AM – 09:00 PM",
            availableToday = true,
            isFemale = false,
            rating = 4.8f,
            reviewCount = 142,
            about = "Consultant Neurologist experienced in migraine clinics, stroke rehabilitation, nerve conduction diagnostics, and sleep neurology.",
            services = listOf("Migraine & Headache Clinic", "EEG & Nerve Study Review", "Vertigo Evaluation", "Stroke Follow-up"),
            timeSlots = generateFifteenMinSlots((9 * 60 + 30) to (13 * 60), (16 * 60) to (21 * 60)),
            reviews = listOf(
                DoctorReview("r8", "Vivek Chawla", 4.9f, "08 Nov 2026", "Finally found lasting relief from chronic migraines under his care.")
            ),
            locality = "MG Road",
            latitude = 12.9756,
            longitude = 77.6066,
            liveQueueCount = 3
        ),
        Doctor(
            id = "doc_7",
            name = "Dr. Kavita Deshpande",
            specialization = "Gynecologist & Obstetrician",
            department = "Gynecology",
            qualification = "MBBS, MS (OBG), DNB",
            experienceYears = 14,
            consultationFeeInr = 750,
            clinicName = "MatruCare Women's Clinic • Pimpri-Chinchwad",
            hospitalName = "MediCare Multi-Speciality Hospital",
            availableTime = "09:30 AM – 10:00 PM",
            availableToday = true,
            isFemale = true,
            rating = 4.9f,
            reviewCount = 228,
            about = "Senior Gynecologist specializing in maternity care, PCOS/hormonal management, preventive women's health, and high-risk obstetrics.",
            services = listOf("Antenatal & Maternity Care", "PCOS & Hormonal Clinic", "Preventive Screening", "Postnatal Consultation"),
            timeSlots = generateFifteenMinSlots((9 * 60 + 30) to (13 * 60), (17 * 60) to (22 * 60)),
            reviews = listOf(
                DoctorReview("r9", "Snehal Patil", 5.0f, "20 Nov 2026", "Very supportive doctor and flexible evening OPD hours.")
            ),
            locality = "Pimpri-Chinchwad",
            latitude = 18.6298,
            longitude = 73.7997,
            liveQueueCount = 3
        ),
        Doctor(
            id = "doc_8",
            name = "Dr. Manish Kulkarni",
            specialization = "ENT Specialist",
            department = "ENT",
            qualification = "MBBS, MS (ENT & Head-Neck)",
            experienceYears = 11,
            consultationFeeInr = 650,
            clinicName = "ClearTone ENT & Sinus Clinic • Pune",
            hospitalName = "MediCare Multi-Speciality Hospital",
            availableTime = "10:00 AM – 10:00 PM",
            availableToday = true,
            isFemale = false,
            rating = 4.8f,
            reviewCount = 179,
            about = "Specialist in sinusitis, vertigo, ear endoscopy, pediatric tonsils, allergy immunotherapy, and voice disorders.",
            services = listOf("Sinus & Allergy Clinic", "Ear & Hearing Evaluation", "Vertigo & Balance Care", "Throat Endoscopy"),
            timeSlots = generateFifteenMinSlots((10 * 60) to (13 * 60), (17 * 60) to (22 * 60)),
            reviews = listOf(
                DoctorReview("r10", "Prasad Joshi", 4.8f, "17 Nov 2026", "Quick diagnosis and effective sinus treatment.")
            ),
            locality = "Pune",
            latitude = 18.5204,
            longitude = 73.8567,
            liveQueueCount = 2
        ),
        Doctor(
            id = "doc_9",
            name = "Dr. Sneha Joshi",
            specialization = "Dental Surgeon",
            department = "Dentistry",
            qualification = "BDS, MDS (Endodontics)",
            experienceYears = 9,
            consultationFeeInr = 500,
            clinicName = "BrightSmile Dental Care • Indiranagar",
            hospitalName = "MediCare Dental Wing",
            availableTime = "09:30 AM – 10:00 PM",
            availableToday = true,
            isFemale = true,
            rating = 4.9f,
            reviewCount = 214,
            about = "Painless root canal, dental implants, cosmetic smile design, and pediatric preventive dentistry.",
            services = listOf("Root Canal & Crown", "Scaling & Polishing", "Dental Implants", "Wisdom Tooth Care"),
            timeSlots = generateFifteenMinSlots((9 * 60 + 30) to (13 * 60 + 30), (16 * 60) to (22 * 60)),
            reviews = listOf(
                DoctorReview("r11", "Ritu Sharma", 5.0f, "22 Nov 2026", "Completely painless root canal with evening slot convenience.")
            ),
            locality = "Indiranagar",
            latitude = 12.9719,
            longitude = 77.6412,
            liveQueueCount = 2
        ),
        Doctor(
            id = "doc_10",
            name = "Dr. Arvind Menon",
            specialization = "Eye Specialist",
            department = "Ophthalmology",
            qualification = "MBBS, MS (Ophthalmology)",
            experienceYears = 17,
            consultationFeeInr = 700,
            clinicName = "VisionPlus Eye & Laser Clinic • Koramangala",
            hospitalName = "MediCare Eye Institute",
            availableTime = "09:00 AM – 09:30 PM",
            availableToday = true,
            isFemale = false,
            rating = 4.8f,
            reviewCount = 188,
            about = "Cataract micro-surgery, LASIK evaluation, diabetic retina screening, and computer vision strain clinic.",
            services = listOf("Comprehensive Eye Check", "Retina & Glaucoma Care", "Cataract Consultation", "Pediatric Vision Check"),
            timeSlots = generateFifteenMinSlots((9 * 60) to (13 * 60), (16 * 60) to (21 * 60 + 30)),
            reviews = listOf(
                DoctorReview("r12", "Suresh Iyer", 4.9f, "15 Nov 2026", "Very thorough retina check and clear explanation.")
            ),
            locality = "Koramangala",
            latitude = 12.9345,
            longitude = 77.6266,
            liveQueueCount = 4
        ),
        Doctor(
            id = "doc_11",
            name = "Dr. Meera Banerjee",
            specialization = "Psychiatrist",
            department = "Psychiatry",
            qualification = "MBBS, MD (Psychiatry)",
            experienceYears = 13,
            consultationFeeInr = 950,
            clinicName = "MindWell Wellness Clinic • MG Road",
            hospitalName = "MediCare Behavioral Health Wing",
            availableTime = "10:00 AM – 09:30 PM",
            availableToday = true,
            isFemale = true,
            rating = 4.9f,
            reviewCount = 156,
            about = "Empathetic psychiatrist treating stress, anxiety, sleep disorders, adolescent counseling, and mood management.",
            services = listOf("Anxiety & Stress Care", "Sleep Disorder Clinic", "Counseling & CBT", "Wellness Follow-up"),
            timeSlots = generateFifteenMinSlots((10 * 60) to (13 * 60), (16 * 60 + 30) to (21 * 60 + 30)),
            reviews = listOf(
                DoctorReview("r13", "Ankit Verma", 5.0f, "11 Nov 2026", "Safe, non-judgmental space and very practical guidance.")
            ),
            locality = "MG Road",
            latitude = 12.9762,
            longitude = 77.6033,
            liveQueueCount = 1
        ),
        Doctor(
            id = "doc_12",
            name = "Dr. Sameer Shaikh",
            specialization = "Pulmonologist",
            department = "Pulmonology",
            qualification = "MBBS, MD (Pulmonary Medicine)",
            experienceYears = 12,
            consultationFeeInr = 850,
            clinicName = "BreatheEasy Chest & Asthma Clinic • Pimpri-Chinchwad",
            hospitalName = "MediCare Multi-Speciality Hospital",
            availableTime = "09:00 AM – 10:00 PM",
            availableToday = true,
            isFemale = false,
            rating = 4.8f,
            reviewCount = 167,
            about = "Chest & respiratory specialist for asthma, chronic cough, allergy testing, COPD management, and sleep apnea.",
            services = listOf("Asthma & Allergy Care", "Pulmonary Function Test", "Chronic Cough Clinic", "Sleep Apnea Care"),
            timeSlots = generateFifteenMinSlots((9 * 60) to (13 * 60), (17 * 60) to (22 * 60)),
            reviews = listOf(
                DoctorReview("r14", "Deepak Varpe", 4.9f, "25 Nov 2026", "Evening OPD till 10 PM made it very easy after office hours.")
            ),
            locality = "Pimpri-Chinchwad",
            latitude = 18.6279,
            longitude = 73.8009,
            liveQueueCount = 3
        )
    )

    val initialAppointments = listOf(
        Appointment(
            id = "APT-2026-9041",
            doctorId = "doc_1",
            doctorName = "Dr. Arun Sharma",
            doctorSpecialization = "Cardiologist",
            doctorDepartment = "Cardiology",
            doctorIsFemale = false,
            patientName = "Rohan Sharma",
            patientRelation = "Self",
            consultationType = ConsultationType.OPD,
            date = "28 Nov 2026",
            timeSlot = "10:15 - 10:30 AM",
            tokenNumber = "OPD-108",
            reason = "Routine cardiac checkup and BP review",
            feeInr = 900,
            status = AppointmentStatus.UPCOMING,
            currentServingToken = 104,
            myTokenNumberInt = 108,
            estimatedWaitMins = 18,
            roomNumber = "OPD Room 204, 2nd Floor"
        ),
        Appointment(
            id = "APT-2026-9012",
            doctorId = "doc_4",
            doctorName = "Dr. Ananya Iyer",
            doctorSpecialization = "Pediatrician",
            doctorDepartment = "Pediatrics",
            doctorIsFemale = true,
            patientName = "Aarav Sharma",
            patientRelation = "Son",
            consultationType = ConsultationType.FOLLOW_UP,
            date = "30 Nov 2026",
            timeSlot = "11:15 - 11:30 AM",
            tokenNumber = "OPD-214",
            reason = "Seasonal flu vaccination & growth check",
            feeInr = 650,
            status = AppointmentStatus.UPCOMING,
            currentServingToken = 210,
            myTokenNumberInt = 214,
            estimatedWaitMins = 15,
            roomNumber = "OPD Room 112, 1st Floor"
        ),
        Appointment(
            id = "APT-2026-8834",
            doctorId = "doc_2",
            doctorName = "Dr. Priya Deshmukh",
            doctorSpecialization = "General Physician",
            doctorDepartment = "General Medicine",
            doctorIsFemale = true,
            patientName = "Rohan Sharma",
            patientRelation = "Self",
            consultationType = ConsultationType.OPD,
            date = "12 Nov 2026",
            timeSlot = "9:30 - 9:45 AM",
            tokenNumber = "OPD-042",
            reason = "Mild viral fever & fatigue evaluation",
            feeInr = 600,
            status = AppointmentStatus.COMPLETED,
            currentServingToken = 42,
            myTokenNumberInt = 42,
            estimatedWaitMins = 0,
            roomNumber = "OPD Room 105, 1st Floor"
        ),
        Appointment(
            id = "APT-2026-8720",
            doctorId = "doc_3",
            doctorName = "Dr. Vikram Malhotra",
            doctorSpecialization = "Orthopedic Surgeon",
            doctorDepartment = "Orthopedics",
            doctorIsFemale = false,
            patientName = "Suresh Sharma",
            patientRelation = "Father",
            consultationType = ConsultationType.OPD,
            date = "02 Nov 2026",
            timeSlot = "12:30 - 12:45 PM",
            tokenNumber = "OPD-119",
            reason = "Lower back stiffness consultation",
            feeInr = 1000,
            status = AppointmentStatus.CANCELLED,
            currentServingToken = 119,
            myTokenNumberInt = 119,
            estimatedWaitMins = 0,
            roomNumber = "OPD Room 302, 3rd Floor"
        )
    )

    val prescriptions = listOf(
        Prescription(
            id = "RX-2026-5102",
            title = "General Medicine Prescription",
            date = "12 Nov 2026",
            doctorName = "Dr. Priya Deshmukh",
            doctorQualification = "MBBS, MD (Internal Medicine)",
            department = "General Medicine",
            patientName = "Rohan Sharma",
            patientId = "PAT-MC-2026-4819",
            diagnosis = "Acute Viral Upper Respiratory Infection & Mild Vitamin D Deficiency",
            symptoms = "Low-grade fever (100.2°F), sore throat, mild fatigue for 2 days",
            medicines = listOf(
                MedicineItem("Dolo 650 (Paracetamol)", "650 mg", true, true, true, "After food (SOS for fever)", "3 Days"),
                MedicineItem("Montair LC", "10 mg / 5 mg", false, false, true, "After dinner", "5 Days"),
                MedicineItem("Pan-D Capsule", "40 mg", true, false, false, "Before breakfast", "5 Days"),
                MedicineItem("Uprise-D3 60K", "60,000 IU", true, false, false, "After lunch (Once weekly)", "8 Weeks")
            ),
            labRecommendations = listOf("Complete Blood Count (CBC)", "Serum Vitamin D (25-OH)", "Fasting Blood Sugar"),
            followUpDate = "28 Nov 2026",
            advice = "Stay hydrated (3L warm fluids/day), warm saline gargles twice daily, and avoid cold beverages."
        ),
        Prescription(
            id = "RX-2026-4988",
            title = "Cardiology Preventive Review",
            date = "18 Oct 2026",
            doctorName = "Dr. Arun Sharma",
            doctorQualification = "MBBS, MD, DM (Cardiology)",
            department = "Cardiology",
            patientName = "Rohan Sharma",
            patientId = "PAT-MC-2026-4819",
            diagnosis = "Borderline Dyslipidemia — Lifestyle & Preventive Care",
            symptoms = "Routine executive cardiac screening, asymptomatic",
            medicines = listOf(
                MedicineItem("Rosuvas 5", "5 mg", false, false, true, "After dinner", "30 Days"),
                MedicineItem("Omega-3 Cardio Softgel", "1000 mg", true, false, false, "After breakfast", "30 Days")
            ),
            labRecommendations = listOf("Fasting Lipid Profile (after 6 weeks)", "HbA1c"),
            followUpDate = "28 Nov 2026",
            advice = "Brisk walk 35 minutes daily, limit saturated oils & refined sugar, maintain sodium < 2g/day."
        )
    )

    val labReports = listOf(
        LabReport(
            id = "LAB-2026-7712",
            testName = "Complete Blood Count (CBC)",
            testDate = "15 Nov 2026",
            status = "Verified & Ready",
            labName = "MediCare NABL Central Diagnostics",
            orderedBy = "Dr. Priya Deshmukh",
            sampleType = "Whole Blood (EDTA)",
            parameters = listOf(
                LabParameter("Hemoglobin (Hb)", "14.6", "g/dL", "13.5 – 17.5", LabResultFlag.NORMAL),
                LabParameter("Total WBC Count", "7,400", "/µL", "4,000 – 11,000", LabResultFlag.NORMAL),
                LabParameter("Platelet Count", "2.45", "Lakh/µL", "1.50 – 4.10", LabResultFlag.NORMAL),
                LabParameter("RBC Count", "5.1", "million/µL", "4.5 – 5.9", LabResultFlag.NORMAL),
                LabParameter("ESR (1st Hour)", "22", "mm/hr", "0 – 15", LabResultFlag.HIGH)
            ),
            doctorRemarks = "Blood counts are well within normal physiological range. Mildly elevated ESR is consistent with recent viral recovery. No antibiotics needed."
        ),
        LabReport(
            id = "LAB-2026-7685",
            testName = "Fasting Lipid Profile",
            testDate = "15 Nov 2026",
            status = "Verified & Ready",
            labName = "MediCare NABL Central Diagnostics",
            orderedBy = "Dr. Arun Sharma",
            sampleType = "Fasting Serum (12 hrs)",
            parameters = listOf(
                LabParameter("Total Cholesterol", "194", "mg/dL", "< 200", LabResultFlag.NORMAL),
                LabParameter("LDL Cholesterol", "118", "mg/dL", "< 100", LabResultFlag.HIGH),
                LabParameter("HDL Cholesterol", "46", "mg/dL", "> 40", LabResultFlag.NORMAL),
                LabParameter("Triglycerides", "142", "mg/dL", "< 150", LabResultFlag.NORMAL),
                LabParameter("VLDL Cholesterol", "28", "mg/dL", "5 – 40", LabResultFlag.NORMAL)
            ),
            doctorRemarks = "Marked improvement from last quarter. Continue regular cardio exercise and current preventive regimen; review in upcoming OPD."
        ),
        LabReport(
            id = "LAB-2026-7510",
            testName = "Vitamin D & HbA1c Wellness Panel",
            testDate = "20 Oct 2026",
            status = "Verified & Ready",
            labName = "MediCare NABL Central Diagnostics",
            orderedBy = "Dr. Priya Deshmukh",
            sampleType = "Serum & EDTA Blood",
            parameters = listOf(
                LabParameter("Vitamin D (25-OH)", "21.4", "ng/mL", "30.0 – 100.0", LabResultFlag.LOW),
                LabParameter("HbA1c", "5.4", "%", "4.0 – 5.6", LabResultFlag.NORMAL),
                LabParameter("Estimated Avg Glucose", "108", "mg/dL", "70 – 126", LabResultFlag.NORMAL)
            ),
            doctorRemarks = "Excellent glycemic control. Weekly Vitamin D3 supplementation started for 8 weeks to restore optimal levels."
        )
    )

    val dischargeSummaries = listOf(
        DischargeSummary(
            id = "DSC-2026-319",
            title = "Day-Care Cardiac Observation Summary",
            admissionId = "IPD-2025-612",
            admissionDate = "10 Dec 2025",
            dischargeDate = "11 Dec 2025",
            doctorName = "Dr. Arun Sharma",
            department = "Cardiology",
            diagnosis = "Stress-Induced Palpitations (Benign Sinus Tachycardia)",
            summaryNotes = "Patient was admitted for 24-hour Holter telemetry monitoring and echocardiography. Structural heart function normal (LVEF 62%). Discharged in stable hemodynamic condition.",
            followUpInstructions = "Avoid excess caffeine, maintain 7+ hours sleep, review with 2D Echo after 6 months."
        )
    )

    val medicalHistory = listOf(
        MedicalHistoryItem("mh_1", "Mild Vitamin D Insufficiency", "Oct 2026", "Dr. Priya Deshmukh", "Improving", "On weekly Cholecalciferol 60K IU."),
        MedicalHistoryItem("mh_2", "Borderline Elevated LDL", "Oct 2026", "Dr. Arun Sharma", "Managed", "Controlled with diet, daily walks, and low-dose statin."),
        MedicalHistoryItem("mh_3", "Appendectomy (Laparoscopic)", "Mar 2019", "Dr. R. Subramanian", "Resolved", "Uncomplicated laparoscopic procedure, full recovery.")
    )

    val currentIpdAdmission = IpdAdmission(
        admissionId = "IPD-2026-884",
        patientName = "Suresh Sharma (Father — Linked Care)",
        admissionType = "Planned Inpatient Care",
        admissionDate = "24 Nov 2026, 09:15 AM",
        department = "Cardiology & Internal Medicine",
        wardName = "Deluxe Cardiac Care Wing (4th Floor)",
        roomNumber = "Room 402",
        bedNumber = "Bed B-02",
        roomType = "Single Private Deluxe Suite",
        dailyChargeInr = 4500,
        roomFacilities = listOf(
            "Central Oxygen & Multipara Monitor",
            "Dedicated Attendant Recliner Sofa",
            "Split AC & HEPA Air Filtration",
            "24x7 Nurse Call Intercom",
            "En-suite Accessible Washroom",
            "Complimentary Dietician Meals & Wi-Fi"
        ),
        assignedDoctor = "Dr. Arun Sharma",
        assignedNurse = "Sr. Nurse Kavita Rao",
        diagnosis = "Hypertensive Urgency Monitoring & Cardiac Telemetry Stabilization",
        status = "Admitted — Stable"
    )

    val ipdTimeline = listOf(
        IpdTimelineEvent("tl_1", "24 Nov 2026", "09:15 AM", "Patient Admission", "IPD Admission & Room Allocation", "Admitted to Deluxe Cardiac Wing, Room 402, Bed B-02. Baseline vitals recorded: BP 162/98 mmHg.", "Admission Desk & Nurse Kavita Rao"),
        IpdTimelineEvent("tl_2", "24 Nov 2026", "10:00 AM", "Doctor Examination", "Initial Cardiology Assessment", "Comprehensive physical exam and 12-lead ECG performed. No acute ischemic changes observed.", "Dr. Arun Sharma (Cardiology)"),
        IpdTimelineEvent("tl_3", "24 Nov 2026", "11:30 AM", "Lab Tests", "Cardiac Biomarkers & Renal Panel", "Troponin-I, Serum Electrolytes, and Creatinine samples collected by bedside phlebotomy.", "MediCare Diagnostics Team"),
        IpdTimelineEvent("tl_4", "24 Nov 2026", "02:00 PM", "Medicine Administration", "Antihypertensive Titration Dose", "Oral Amlodipine 5mg and Telmisartan 40mg administered under telemetry monitoring.", "Sr. Nurse Kavita Rao"),
        IpdTimelineEvent("tl_5", "25 Nov 2026", "08:30 AM", "Doctor Rounds", "Morning Consultant Ward Round", "BP improved significantly to 132/82 mmHg. Patient slept comfortably with zero chest discomfort.", "Dr. Arun Sharma (Cardiology)"),
        IpdTimelineEvent("tl_6", "25 Nov 2026", "01:15 PM", "Medical Procedures", "Bedside 2D Echocardiography", "Normal LV systolic function (LVEF 60%), mild concentric LVH. No pericardial effusion.", "Dr. Arun Sharma & Echo Tech"),
        IpdTimelineEvent("tl_7", "26 Nov 2026", "08:00 AM", "Progress Notes", "Stable Vitals — Ready for Step-Down", "24-hour BP readings steady at 124/78 mmHg. Dietician briefed family on DASH low-sodium plan.", "Dr. Priya Deshmukh & Nurse Kavita Rao"),
        IpdTimelineEvent("tl_8", "27 Nov 2026", "11:00 AM (Est.)", "Discharge", "Planned Discharge & Summary Prep", "Pending final morning BP check and IPD bill settlement before issuing discharge certificate.", "IPD Care Coordinator")
    )

    val initialInvoices = listOf(
        Invoice(
            invoiceId = "INV-IPD-2026-884",
            title = "IPD Interim Hospital Bill (Room 402)",
            date = "26 Nov 2026",
            dueDate = "27 Nov 2026",
            department = "IPD — Cardiology Wing",
            items = listOf(
                IpdBillItem("b1", "Room Charges", "Single Private Deluxe Suite (Room 402)", "3 Days × ₹4,500", 13500),
                IpdBillItem("b2", "Doctor Charges", "Consultant & Specialist Ward Rounds", "4 Visits × ₹1,200", 4800),
                IpdBillItem("b3", "Nursing Charges", "24x7 Cardiac Telemetry Nursing Care", "3 Days × ₹950", 2850),
                IpdBillItem("b4", "Medicine Charges", "IPD Pharmacy & Cardiac Medications", "12 Items", 3240),
                IpdBillItem("b5", "Lab Charges", "Troponin-I, Electrolytes, CBC & Renal Panel", "4 Panels", 2900),
                IpdBillItem("b6", "Procedure Charges", "Bedside 2D Echocardiography & 12-Lead ECG", "2 Procedures", 3600),
                IpdBillItem("b7", "Other Charges", "Dietician Plan, Consumables & Medical Records", "Lump Sum", 1110)
            ),
            totalAmountInr = 32000,
            paidAmountInr = 15000
        ),
        Invoice(
            invoiceId = "INV-OPD-2026-9041",
            title = "OPD Cardiology Consultation",
            date = "26 Nov 2026",
            dueDate = "28 Nov 2026",
            department = "OPD — Cardiology",
            items = listOf(
                IpdBillItem("o1", "Doctor Charges", "Dr. Arun Sharma — Specialist OPD Fee", "1 Visit", 900),
                IpdBillItem("o2", "Other Charges", "Digital Registration & Token Convenience", "1 Unit", 50)
            ),
            totalAmountInr = 950,
            paidAmountInr = 0
        )
    )

    val initialPayments = listOf(
        PaymentRecord(
            transactionId = "TXN-MC-948210",
            invoiceId = "INV-IPD-2026-884",
            invoiceTitle = "IPD Admission Advance Deposit",
            amountInr = 15000,
            method = PaymentMethod.UPI,
            date = "24 Nov 2026, 09:40 AM",
            status = "Success"
        ),
        PaymentRecord(
            transactionId = "TXN-MC-912044",
            invoiceId = "INV-LAB-2026-7712",
            invoiceTitle = "CBC & Fasting Lipid Profile Package",
            amountInr = 1450,
            method = PaymentMethod.DEBIT_CARD,
            date = "15 Nov 2026, 08:15 AM",
            status = "Success"
        ),
        PaymentRecord(
            transactionId = "TXN-MC-908521",
            invoiceId = "INV-OPD-2026-8834",
            invoiceTitle = "Dr. Priya Deshmukh — General OPD",
            amountInr = 600,
            method = PaymentMethod.UPI,
            date = "12 Nov 2026, 09:10 AM",
            status = "Success"
        )
    )

    val initialFamilyMembers = listOf(
        FamilyMember("fam_1", "Meera Sharma", "Spouse", 30, "Female", "B+", "+91 98450 22190"),
        FamilyMember("fam_2", "Aarav Sharma", "Son", 5, "Male", "O+", "+91 98765 43210"),
        FamilyMember("fam_3", "Suresh Sharma", "Father", 63, "Male", "O+", "+91 98221 67410")
    )

    val initialDocuments = listOf(
        HealthDocument("doc_h1", "Star Health Family Floater Policy.pdf", "Insurance Policy", "10 Nov 2026", "1.4 MB", summaryNote = "Cashless policy #SH-IND-884120 valid till Mar 2027."),
        HealthDocument("doc_h2", "ABHA Digital Health ID Card.pdf", "Health ID", "04 Oct 2026", "420 KB", summaryNote = "ABHA Number: 91-4820-6619-3012."),
        HealthDocument("doc_h3", "2D Echo & ECG Scan — Oct 2026.pdf", "Diagnostic Scan", "18 Oct 2026", "3.1 MB", summaryNote = "Normal sinus rhythm, LVEF 62%."),
        HealthDocument("doc_h4", "COVID & Flu Immunization Record.pdf", "Vaccination", "14 Jan 2026", "680 KB", summaryNote = "Annual quadrivalent influenza vaccine completed.")
    )

    val initialNotifications = listOf(
        AppNotification("n1", "Appointment Reminder", "Your OPD visit with Dr. Arun Sharma (Token OPD-108) is scheduled for 28 Nov 2026 at 10:15 AM.", "15 mins ago", NotificationType.APPOINTMENT, false),
        AppNotification("n2", "Lab Report Ready", "Your Complete Blood Count (CBC) and Lipid Profile reports are verified and available to view.", "2 hours ago", NotificationType.LAB_REPORT, false),
        AppNotification("n3", "IPD Ward Round Update", "Dr. Arun Sharma updated morning vitals for Suresh Sharma (Room 402): BP 124/78 mmHg — Stable.", "5 hours ago", NotificationType.ADMISSION, false),
        AppNotification("n4", "Pending IPD Interim Balance", "Outstanding balance of ₹17,000 on Invoice INV-IPD-2026-884. Pay online anytime via UPI or Card.", "Yesterday", NotificationType.PAYMENT, true),
        AppNotification("n5", "Doctor Schedule Note", "Dr. Priya Deshmukh added evening OPD slots from 4:00 PM to 6:00 PM this week.", "2 days ago", NotificationType.DOCTOR, true),
        AppNotification("n6", "Discharge Preparation", "Estimated discharge checklist initiated for Admission IPD-2026-884 on 27 Nov 2026.", "3 days ago", NotificationType.DISCHARGE, true)
    )

    val faqs = listOf(
        FaqItem("How does the Digital OPD Token work?", "Once you book an appointment, MediCare assigns a live queue token (e.g., OPD-108). You can track the currently serving token in real time from the OPD Queue Status screen."),
        FaqItem("Can I book an appointment for my family members?", "Yes! Add your parents, spouse, or children under Family Members and select them directly on the single-page Appointment Booking screen."),
        FaqItem("How do I reschedule or cancel an appointment?", "Open My Appointments, go to the Upcoming tab, and tap Reschedule or Cancel on any appointment card. Changes take effect immediately."),
        FaqItem("Are payments made in this prototype real?", "No. This app is currently in testing prototype mode — all UPI, Card, and Net Banking checkouts use safe demo simulation without charging any account."),
        FaqItem("How can I download my prescriptions and lab reports?", "Open Medical Records or Lab Reports, select any document, and use the Download PDF or Print buttons.")
    )
}
