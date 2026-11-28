package com.example.data

object HmsSeedData {

    val defaultDoctorProfile = DoctorAccountProfile(
        doctorId = "DOC-MC-104",
        fullName = "Dr. Rahul Sharma",
        qualification = "MBBS, MD (Internal Medicine), DM (Cardiology)",
        specialization = "Senior Consultant Cardiologist",
        registrationNumber = "KMC-48210",
        department = "Cardiology",
        hospitalName = "MediCare Multi-Speciality Hospital",
        consultationFeeInr = 900,
        opdTiming = "09:00 AM – 04:00 PM",
        mobile = "+91 98451 11220",
        email = "dr.rahul@medicarehospital.in"
    )

    val doctorOpdQueue = listOf(
        DoctorOpdItem(
            appointmentId = "APT-2026-9041",
            tokenNumber = "OPD-104",
            patientId = "PAT-MC-2026-4819",
            patientName = "Rohan Sharma",
            age = 32,
            gender = "Male",
            bloodGroup = "O+",
            allergies = "Penicillin (Mild Rash)",
            department = "Cardiology",
            date = "26 Nov 2026",
            timeSlot = "10:00 AM",
            consultationType = "OPD",
            reason = "Routine cardiac checkup & BP follow-up",
            waitingMins = 0,
            status = QueueStatus.IN_CONSULTATION,
            isToday = true,
            phone = "+91 98765 43210",
            lastBp = "118/76 mmHg",
            lastPulse = "72 bpm",
            lastSpo2 = "99%",
            lastTemp = "98.4°F",
            chronicConditions = "Borderline Dyslipidemia, Mild Vitamin D Insufficiency",
            currentMedications = "Rosuvas 5mg HS, Omega-3 Cardio 1000mg OD",
            lastVisitDate = "18 Oct 2026",
            followUpDate = "28 Dec 2026",
            clinicName = "HeartBeat Cardiac Clinic • OPD Room 204",
            paymentStatus = "Paid • ₹900 (UPI)"
        ),
        DoctorOpdItem(
            appointmentId = "APT-2026-9042",
            tokenNumber = "OPD-105",
            patientId = "PAT-MC-2026-4910",
            patientName = "Anjali Verma",
            age = 46,
            gender = "Female",
            bloodGroup = "B+",
            allergies = "None",
            department = "Cardiology",
            date = "26 Nov 2026",
            timeSlot = "10:20 AM",
            consultationType = "Follow-up",
            reason = "Post-ECG lipid review & mild evening palpitations",
            waitingMins = 12,
            status = QueueStatus.WAITING,
            isToday = true,
            phone = "+91 98860 32145",
            lastBp = "132/84 mmHg",
            lastPulse = "84 bpm",
            lastSpo2 = "98%",
            lastTemp = "98.6°F",
            chronicConditions = "Subclinical Hypothyroidism, Stage-1 Hypertension",
            currentMedications = "Thyronorm 50mcg OD, Metoprolol XL 25mg OD",
            lastVisitDate = "04 Nov 2026",
            followUpDate = "10 Dec 2026",
            clinicName = "HeartBeat Cardiac Clinic • OPD Room 204",
            paymentStatus = "Paid • ₹900 (Card)"
        ),
        DoctorOpdItem(
            appointmentId = "APT-2026-9043",
            tokenNumber = "OPD-106",
            patientId = "PAT-MC-2026-4922",
            patientName = "Mahesh Kulkarni",
            age = 58,
            gender = "Male",
            bloodGroup = "A+",
            allergies = "Sulfa drugs",
            department = "Cardiology",
            date = "26 Nov 2026",
            timeSlot = "10:45 AM",
            consultationType = "OPD",
            reason = "Mild exertional breathlessness while climbing stairs",
            waitingMins = 24,
            status = QueueStatus.WAITING,
            isToday = true,
            phone = "+91 98220 71450",
            lastBp = "144/90 mmHg",
            lastPulse = "88 bpm",
            lastSpo2 = "96%",
            lastTemp = "98.5°F",
            chronicConditions = "Type 2 Diabetes Mellitus, Essential Hypertension",
            currentMedications = "Metformin 500mg BD, Telmisartan 40mg OD, Ecosprin 75mg",
            lastVisitDate = "29 Sep 2026",
            followUpDate = "12 Dec 2026",
            clinicName = "HeartBeat Cardiac Clinic • OPD Room 204",
            paymentStatus = "Pending at Desk • ₹900"
        ),
        DoctorOpdItem(
            appointmentId = "APT-2026-9044",
            tokenNumber = "OPD-107",
            patientId = "PAT-MC-2026-4938",
            patientName = "Kavitha Menon",
            age = 39,
            gender = "Female",
            bloodGroup = "AB+",
            allergies = "None",
            department = "Cardiology",
            date = "26 Nov 2026",
            timeSlot = "11:15 AM",
            consultationType = "OPD",
            reason = "Hypertension medication titration & home BP log review",
            waitingMins = 35,
            status = QueueStatus.WAITING,
            isToday = true,
            phone = "+91 97415 66208",
            lastBp = "138/86 mmHg",
            lastPulse = "78 bpm",
            lastSpo2 = "99%",
            lastTemp = "98.2°F",
            chronicConditions = "Post-Gestational Hypertension",
            currentMedications = "Amlodipine 5mg OD",
            lastVisitDate = "01 Nov 2026",
            followUpDate = "18 Dec 2026",
            clinicName = "HeartBeat Cardiac Clinic • OPD Room 204",
            paymentStatus = "Paid • ₹900 (UPI)"
        ),
        DoctorOpdItem(
            appointmentId = "APT-2026-9039",
            tokenNumber = "OPD-103",
            patientId = "PAT-MC-2026-4801",
            patientName = "Pradeep Joshi",
            age = 52,
            gender = "Male",
            bloodGroup = "O-",
            allergies = "Aspirin (GI Upset)",
            department = "Cardiology",
            date = "26 Nov 2026",
            timeSlot = "09:30 AM",
            consultationType = "Follow-up",
            reason = "2D Echo report review & lipid follow-up",
            waitingMins = 0,
            status = QueueStatus.COMPLETED,
            isToday = true,
            phone = "+91 98451 90312",
            lastBp = "126/80 mmHg",
            lastPulse = "74 bpm",
            lastSpo2 = "99%",
            lastTemp = "98.4°F",
            chronicConditions = "Controlled Essential Hypertension, Mild Dyslipidemia",
            currentMedications = "Telmisartan 40mg OD, Atorvastatin 10mg HS",
            lastVisitDate = "26 Nov 2026",
            followUpDate = "26 Feb 2027",
            clinicName = "HeartBeat Cardiac Clinic • OPD Room 204",
            paymentStatus = "Paid • ₹900 (UPI)"
        ),
        DoctorOpdItem(
            appointmentId = "APT-2026-9055",
            tokenNumber = "OPD-112",
            patientId = "PAT-MC-2026-4951",
            patientName = "Deepak Nair",
            age = 44,
            gender = "Male",
            bloodGroup = "B-",
            allergies = "None",
            department = "Cardiology",
            date = "28 Nov 2026",
            timeSlot = "10:00 AM",
            consultationType = "OPD",
            reason = "Executive cardiac stress test (TMT) review",
            waitingMins = 0,
            status = QueueStatus.WAITING,
            isToday = false,
            phone = "+91 99004 51822",
            lastBp = "124/82 mmHg",
            lastPulse = "70 bpm",
            lastSpo2 = "99%",
            lastTemp = "98.3°F",
            chronicConditions = "Family History of CAD (Preventive Care)",
            currentMedications = "Multivitamin OD",
            lastVisitDate = "10 Aug 2026",
            followUpDate = "28 Nov 2026",
            clinicName = "HeartBeat Cardiac Clinic • OPD Room 204",
            paymentStatus = "Paid • ₹900 (UPI)"
        )
    )

    val consultations = listOf(
        ConsultationRecord(
            id = "CON-2026-711",
            patientId = "PAT-MC-2026-4801",
            patientName = "Pradeep Joshi",
            date = "26 Nov 2026",
            department = "Cardiology",
            chiefComplaint = "Routine 2D Echo follow-up",
            symptoms = "Asymptomatic, good exercise tolerance",
            bp = "126/80",
            pulse = "74",
            temp = "98.4",
            spo2 = "99%",
            primaryDiagnosis = "Controlled Essential Hypertension",
            secondaryDiagnosis = "Mild Dyslipidemia",
            clinicalNotes = "LVEF 62%, normal chambers. Continue Telmisartan 40mg OD.",
            treatmentPlan = "Continue current antihypertensive, repeat Lipid Profile in 3 months.",
            followUpDate = "26 Feb 2027"
        ),
        ConsultationRecord(
            id = "CON-2026-704",
            patientId = "PAT-MC-2026-4819",
            patientName = "Rohan Sharma",
            date = "18 Oct 2026",
            department = "Cardiology",
            chiefComplaint = "Preventive cardiac screening",
            symptoms = "Occasional stress fatigue",
            bp = "122/78",
            pulse = "72",
            temp = "98.2",
            spo2 = "99%",
            primaryDiagnosis = "Borderline Elevated LDL",
            secondaryDiagnosis = "None",
            clinicalNotes = "ECG normal sinus rhythm.",
            treatmentPlan = "Rosuvas 5mg HS + brisk walking 35 min/day.",
            followUpDate = "28 Nov 2026"
        )
    )

    val ipdCases = listOf(
        IpdPatientCase("IPD-2026-884", "PAT-MC-2026-4102", "Suresh Sharma", 63, "Male", "O+", "None", "Cardiac Deluxe Wing", "402", "B-02", "24 Nov 2026", "Hypertensive Urgency & Cardiac Telemetry", "Dr. Rahul Sharma", "Nurse Priya Nair", PatientCondition.STABLE, "Today, 08:30 AM", "Today, 05:00 PM", roundCompletedToday = true),
        IpdPatientCase("IPD-2026-889", "PAT-MC-2026-4550", "Meenakshi Iyer", 54, "Female", "B+", "Penicillin", "Cardiac ICU", "ICU-2", "Bed 04", "25 Nov 2026", "Unstable Angina Observation", "Dr. Rahul Sharma", "Nurse Priya Nair", PatientCondition.OBSERVATION, "Today, 07:45 AM", "Today, 02:00 PM", roundCompletedToday = false),
        IpdPatientCase("IPD-2026-892", "PAT-MC-2026-4608", "Rameshwar Patil", 71, "Male", "A+", "Contrast Dye", "Cardiac ICU", "ICU-1", "Bed 01", "26 Nov 2026", "Acute Decompensated Heart Failure", "Dr. Rahul Sharma", "Sr. Kavita Rao", PatientCondition.CRITICAL, "Today, 09:00 AM", "Today, 12:00 PM", roundCompletedToday = false),
        IpdPatientCase("IPD-2026-895", "PAT-MC-2026-4721", "Sunita Rao", 48, "Female", "AB+", "None", "General Medical Ward", "305", "B-01", "25 Nov 2026", "Dengue Fever with Thrombocytopenia", "Dr. Priya Deshmukh", "Nurse Anitha K.", PatientCondition.OBSERVATION, "Today, 08:15 AM", "Today, 04:00 PM", roundCompletedToday = true)
    )

    val progressNotes = listOf(
        ProgressNoteItem("PN-101", "PAT-MC-2026-4102", "Suresh Sharma", "26 Nov 2026, 08:45 AM", PatientCondition.STABLE, "No chest pain or dizziness", "BP steady at 124/78 mmHg, lungs clear", "Hypertensive urgency resolved", "Excellent response to oral titration", "Continue Amlodipine 5mg + Telmisartan 40mg", "Plan discharge tomorrow morning after BP check", "Dr. Rahul Sharma"),
        ProgressNoteItem("PN-102", "PAT-MC-2026-4608", "Rameshwar Patil", "26 Nov 2026, 09:10 AM", PatientCondition.CRITICAL, "Mild dyspnea at rest", "SpO2 93% on 2L O2, bilateral basal crepts", "Fluid overload improving gradually", "Urine output 1400 mL post IV Lasix", "IV Furosemide 40mg BD continued", "Repeat Serum Electrolytes & Renal Panel at 4 PM", "Dr. Rahul Sharma")
    )

    val labOrders = listOf(
        LabOrderItem("LAB-ORD-301", "Rameshwar Patil", "PAT-MC-2026-4608", "Dr. Rahul Sharma", "Biochemistry", "NT-proBNP & Serum Electrolytes", PriorityLevel.CRITICAL, "Urgent heart failure titration", "26 Nov 2026", "Completed", "NT-proBNP: 1840 pg/mL (High), K+: 3.4 mEq/L (Low)", isAbnormal = true, doctorRemarks = "", reviewed = false),
        LabOrderItem("LAB-ORD-302", "Meenakshi Iyer", "PAT-MC-2026-4550", "Dr. Rahul Sharma", "Blood Tests", "High-Sensitivity Troponin-I", PriorityLevel.URGENT, "Serial 6-hour cardiac marker", "26 Nov 2026", "Completed", "Troponin-I: 18 ng/L (Borderline High)", isAbnormal = true, doctorRemarks = "Repeat ECG & monitor telemetry", reviewed = false),
        LabOrderItem("LAB-ORD-303", "Suresh Sharma", "PAT-MC-2026-4102", "Dr. Rahul Sharma", "Biochemistry", "Renal Function & Fasting Lipid Panel", PriorityLevel.NORMAL, "Pre-discharge baseline", "25 Nov 2026", "Completed", "Creatinine 0.9 mg/dL, LDL 112 mg/dL — Stable", isAbnormal = false, doctorRemarks = "Cleared for discharge", reviewed = true),
        LabOrderItem("LAB-ORD-304", "Sunita Rao", "PAT-MC-2026-4721", "Dr. Priya Deshmukh", "Blood Tests", "Complete Blood Count (Platelet Serial)", PriorityLevel.URGENT, "Monitor platelet trend", "26 Nov 2026", "Processing", "Sample under automated analyzer review", isAbnormal = false)
    )

    val nurseInstructions = listOf(
        NurseInstructionItem("NI-501", "Rameshwar Patil", "Cardiac ICU • ICU-1 / Bed 01", "Dr. Rahul Sharma", "Vitals Monitoring", "Hourly SpO2, BP, and strict Intake/Output charting. Alert if SpO2 < 92%.", PriorityLevel.CRITICAL, "26 Nov 2026", "27 Nov 2026", "Acknowledged"),
        NurseInstructionItem("NI-502", "Meenakshi Iyer", "Cardiac ICU • ICU-2 / Bed 04", "Dr. Rahul Sharma", "Medicine Administration", "Administer Tab Clopidogrel 75mg after lunch & verify 12-lead ECG at 2 PM.", PriorityLevel.URGENT, "26 Nov 2026", "27 Nov 2026", "Pending"),
        NurseInstructionItem("NI-503", "Suresh Sharma", "Cardiac Deluxe • Room 402 / B-02", "Dr. Rahul Sharma", "Diet Instructions", "Provide low-salt DASH diet (<2g Na) and prepare discharge checklist.", PriorityLevel.NORMAL, "26 Nov 2026", "27 Nov 2026", "Completed", "Diet tray served & family briefed.")
    )

    val vitalsReadings = listOf(
        PatientVitalReading("V-1", "PAT-MC-2026-4102", "Suresh Sharma", 124, 78, 74, 98.4f, 99, 16, 112, 74.5f, "26 Nov 2026, 08:30 AM", "Nurse Priya Nair", "Resting comfortably"),
        PatientVitalReading("V-2", "PAT-MC-2026-4550", "Meenakshi Iyer", 142, 88, 86, 98.6f, 97, 18, 134, 64.0f, "26 Nov 2026, 08:15 AM", "Nurse Priya Nair", "Mildly elevated systolic BP"),
        PatientVitalReading("V-3", "PAT-MC-2026-4608", "Rameshwar Patil", 156, 94, 108, 99.1f, 93, 24, 192, 78.0f, "26 Nov 2026, 09:00 AM", "Sr. Kavita Rao", "On 2L O2 nasal cannula"),
        PatientVitalReading("V-4", "PAT-MC-2026-4102", "Suresh Sharma", 136, 84, 78, 98.5f, 98, 17, 118, 74.5f, "25 Nov 2026, 08:00 PM", "Nurse Anitha K.", "Evening check")
    )

    val medicationTasks = listOf(
        MedicationTask("MED-1", "PAT-MC-2026-4102", "Suresh Sharma", "Cardiac Deluxe Wing", "Telmisartan 40 mg", "1 Tablet", "Oral", "Morning", "08:00 AM", "After breakfast", MedAdminStatus.GIVEN, "Administered on time"),
        MedicationTask("MED-2", "PAT-MC-2026-4550", "Meenakshi Iyer", "Cardiac ICU", "Clopidogrel 75 mg", "1 Tablet", "Oral", "Afternoon", "01:30 PM", "After lunch", MedAdminStatus.PENDING),
        MedicationTask("MED-3", "PAT-MC-2026-4608", "Rameshwar Patil", "Cardiac ICU", "Inj. Furosemide (Lasix)", "40 mg", "IV Bolus", "Afternoon", "02:00 PM", "Monitor urine output", MedAdminStatus.PENDING),
        MedicationTask("MED-4", "PAT-MC-2026-4102", "Suresh Sharma", "Cardiac Deluxe Wing", "Rosuvastatin 10 mg", "1 Tablet", "Oral", "Night", "09:00 PM", "After dinner", MedAdminStatus.PENDING),
        MedicationTask("MED-5", "PAT-MC-2026-4721", "Sunita Rao", "General Medical Ward", "IV Normal Saline 500 mL", "75 mL/hr", "IV Infusion", "Evening", "06:00 PM", "Maintain hydration", MedAdminStatus.PENDING)
    )

    val nursingNotes = listOf(
        NursingNoteItem("NN-1", "Suresh Sharma", "26 Nov 2026, 08:40 AM", PatientCondition.STABLE, "Patient slept well, alert and oriented, no edema.", "Morning vitals logged, oral medications administered.", "Cooperative, tolerating soft DASH breakfast.", "Nurse Priya Nair"),
        NursingNoteItem("NN-2", "Rameshwar Patil", "26 Nov 2026, 09:15 AM", PatientCondition.CRITICAL, "Mild tachypnea, SpO2 93% on 2L O2.", "Head end elevated 45°, continuous telemetry checked, IV line patent.", "Breathing comfort slightly improved post diuretic.", "Sr. Kavita Rao")
    )

    val careChecklist = listOf(
        CareChecklistTask("CC-1", "Suresh Sharma", "Morning Hygiene & Bed Making", "08:30 AM", "Nurse Priya Nair", true),
        CareChecklistTask("CC-2", "Rameshwar Patil", "2-Hourly Repositioning & Pressure Care", "10:30 AM", "Sr. Kavita Rao", false),
        CareChecklistTask("CC-3", "Meenakshi Iyer", "Fluid Intake/Output Monitoring", "12:00 PM", "Nurse Priya Nair", false),
        CareChecklistTask("CC-4", "Suresh Sharma", "Assisted Corridor Mobility Walk", "04:00 PM", "Nurse Priya Nair", false),
        CareChecklistTask("CC-5", "Sunita Rao", "Nutrition & Oral Hydration Assistance", "01:00 PM", "Nurse Anitha K.", true)
    )

    val hospitalBeds = listOf(
        HospitalBedItem("BED-1", "Cardiac ICU", "ICU-1", "Bed 01", "ICU Ventilator", BedStatus.OCCUPIED, "Rameshwar Patil", "IPD-2026-892"),
        HospitalBedItem("BED-2", "Cardiac ICU", "ICU-1", "Bed 02", "ICU Monitor", BedStatus.AVAILABLE),
        HospitalBedItem("BED-3", "Cardiac ICU", "ICU-2", "Bed 04", "ICU Monitor", BedStatus.OCCUPIED, "Meenakshi Iyer", "IPD-2026-889"),
        HospitalBedItem("BED-4", "Cardiac Deluxe Wing", "402", "B-01", "Private Deluxe", BedStatus.RESERVED, "Upcoming Elective"),
        HospitalBedItem("BED-5", "Cardiac Deluxe Wing", "402", "B-02", "Private Deluxe", BedStatus.OCCUPIED, "Suresh Sharma", "IPD-2026-884"),
        HospitalBedItem("BED-6", "Cardiac Deluxe Wing", "403", "B-01", "Private Deluxe", BedStatus.CLEANING),
        HospitalBedItem("BED-7", "General Medical Ward", "305", "B-01", "Semi-Private", BedStatus.OCCUPIED, "Sunita Rao", "IPD-2026-895"),
        HospitalBedItem("BED-8", "General Medical Ward", "305", "B-02", "Semi-Private", BedStatus.AVAILABLE),
        HospitalBedItem("BED-9", "General Medical Ward", "306", "B-01", "General Bed", BedStatus.MAINTENANCE)
    )

    val transferRequests = listOf(
        TransferRequestItem("TRF-201", "Meenakshi Iyer", "Cardiac ICU • ICU-2 / Bed 04", "Cardiac Deluxe • 402 / B-01", "Step-down telemetry after stable 24-hr Troponin", true, "Pending Confirmation")
    )

    val emergencyAlerts = listOf(
        EmergencyAlertItem("EA-901", "Rameshwar Patil", "PAT-MC-2026-4608", "Cardiac ICU • ICU-1 / Bed 01", "SpO2 Drop Alert (92%)", PriorityLevel.CRITICAL, "09:05 AM", "Active"),
        EmergencyAlertItem("EA-902", "Meenakshi Iyer", "PAT-MC-2026-4550", "Cardiac ICU • ICU-2 / Bed 04", "Elevated BP Notification (148/92)", PriorityLevel.URGENT, "08:25 AM", "Acknowledged", "Dr. Rahul notified")
    )

    val doctorSchedule = listOf(
        ScheduleDayItem("Monday", "09:00 AM – 04:00 PM", "Cardiology OPD 204", 20, 16, true),
        ScheduleDayItem("Tuesday", "09:00 AM – 04:00 PM", "Cardiology OPD 204", 20, 18, true),
        ScheduleDayItem("Wednesday", "10:00 AM – 03:00 PM", "Echo & Cath Lab", 14, 11, true),
        ScheduleDayItem("Thursday", "09:00 AM – 04:00 PM", "Cardiology OPD 204", 20, 15, true),
        ScheduleDayItem("Friday", "09:00 AM – 04:00 PM", "Cardiology OPD 204", 20, 19, true),
        ScheduleDayItem("Saturday", "09:30 AM – 01:30 PM", "Cardiology OPD 204", 12, 10, true),
        ScheduleDayItem("Sunday", "Weekly Off", "On-Call Emergency Only", 0, 0, false)
    )

    val staffSchedule = listOf(
        ScheduleDayItem("Monday", "07:00 AM – 03:00 PM (Morning)", "Cardiac Deluxe Wing", 6, 4, true),
        ScheduleDayItem("Tuesday", "07:00 AM – 03:00 PM (Morning)", "Cardiac Deluxe Wing", 6, 5, true),
        ScheduleDayItem("Wednesday", "03:00 PM – 11:00 PM (Evening)", "Cardiac ICU", 4, 4, true),
        ScheduleDayItem("Thursday", "03:00 PM – 11:00 PM (Evening)", "Cardiac ICU", 4, 3, true),
        ScheduleDayItem("Friday", "07:00 AM – 03:00 PM (Morning)", "Cardiac Deluxe Wing", 6, 4, true),
        ScheduleDayItem("Saturday", "11:00 PM – 07:00 AM (Night)", "Cardiac ICU", 4, 4, true),
        ScheduleDayItem("Sunday", "Weekly Off", "Rest Day", 0, 0, false)
    )

    val leaveRequests = listOf(
        LeaveRequestItem("LV-401", "Dr. Rahul Sharma", "Doctor", "Conference Leave", "05 Dec 2026", "06 Dec 2026", "CSI National Cardiology Conference", "Approved"),
        LeaveRequestItem("LV-402", "Nurse Priya Nair", "Nurse", "Casual Leave", "02 Dec 2026", "03 Dec 2026", "Family function in Kochi", "Pending")
    )

    val staffDirectory = listOf(
        StaffMemberItem("EMP-N-201", "Nurse Priya Nair", "Senior Staff Nurse", "Cardiology", "B.Sc Nursing", "Cardiac Deluxe Wing", "Morning (7AM–3PM)", "+91 98452 77101", "12 Mar 2022", "Present", "06:54 AM", "—"),
        StaffMemberItem("EMP-N-102", "Sr. Kavita Rao", "Head Nurse / Manager", "Critical Care", "M.Sc Nursing", "Cardiac ICU", "Morning (7AM–3PM)", "+91 98450 33112", "01 Jun 2019", "Present", "06:48 AM", "—"),
        StaffMemberItem("EMP-N-214", "Nurse Anitha K.", "Staff Nurse", "General Medicine", "GNM, B.Sc Nursing", "General Medical Ward", "Evening (3PM–11PM)", "+91 98801 44519", "18 Aug 2023", "Present", "02:55 PM", "—"),
        StaffMemberItem("EMP-S-305", "Anil Deshmukh", "Front Desk Receptionist", "OPD Reception", "BBA Healthcare", "Ground Floor OPD", "Morning (8AM–4PM)", "+91 97412 66020", "10 Jan 2021", "Present", "07:58 AM", "—"),
        StaffMemberItem("EMP-S-318", "Rakesh Gupta", "Senior Lab Technician", "Pathology Lab", "DMLT, B.Sc MLT", "Central Diagnostics", "Morning (7AM–3PM)", "+91 99002 88211", "05 Apr 2020", "Late", "07:28 AM", "—"),
        StaffMemberItem("EMP-S-322", "Shalini Menon", "Chief Pharmacist", "Pharmacy", "B.Pharm", "Main Pharmacy", "Morning (8AM–4PM)", "+91 98455 10944", "15 Sep 2021", "Present", "07:55 AM", "—"),
        StaffMemberItem("EMP-S-340", "Vikram Hegde", "Hospital Accountant", "Accounts & Billing", "M.Com", "Admin Block", "General (9AM–6PM)", "+91 96111 23090", "01 Feb 2020", "Present", "09:02 AM", "—")
    )

    val departments = listOf(
        DepartmentItem("DEPT-1", "Cardiology", "Dr. Rahul Sharma", 5, 14),
        DepartmentItem("DEPT-2", "Neurology", "Dr. Siddharth Verma", 3, 9),
        DepartmentItem("DEPT-3", "Orthopedics", "Dr. Vikram Malhotra", 4, 11),
        DepartmentItem("DEPT-4", "Pediatrics", "Dr. Ananya Iyer", 4, 12),
        DepartmentItem("DEPT-5", "General Medicine", "Dr. Priya Deshmukh", 6, 18),
        DepartmentItem("DEPT-6", "General Surgery", "Dr. R. Subramanian", 4, 15),
        DepartmentItem("DEPT-7", "Gynecology", "Dr. Meera Krishnan", 3, 10),
        DepartmentItem("DEPT-8", "Emergency & Trauma", "Dr. Arjun Reddy", 6, 22),
        DepartmentItem("DEPT-9", "Radiology", "Dr. K. Sen", 3, 8),
        DepartmentItem("DEPT-10", "Laboratory", "Dr. N. Kulkarni", 2, 12)
    )

    val pharmacyStock = listOf(
        PharmacyItem("MED-P01", "Dolo 650 (Paracetamol)", "DL-2604A", "Micro Labs", 420, 18, 32, "Nov 2028"),
        PharmacyItem("MED-P02", "Telmisartan 40mg (Telma)", "TM-9912B", "Glenmark", 185, 84, 138, "Aug 2028"),
        PharmacyItem("MED-P03", "Inj. Furosemide 20mg/2mL", "FR-1102C", "Sanofi India", 14, 22, 40, "Jun 2027"),
        PharmacyItem("MED-P04", "Clopidogrel 75mg (Clopilet)", "CL-7710A", "Sun Pharma", 24, 62, 105, "Apr 2028"),
        PharmacyItem("MED-P05", "Augmentin 625 Duo", "AG-4001X", "GSK India", 8, 135, 220, "Sep 2026", isExpired = true)
    )

    val inventoryAssets = listOf(
        InventoryAssetItem("INV-E01", "Multipara Patient Monitor", "Hospital Equipment", 18, "Units", "Philips Healthcare India", "15 Jan 2025", "N/A"),
        InventoryAssetItem("INV-E02", "Nitrile Examination Gloves (L)", "Medical Supplies", 65, "Boxes", "Medline India", "02 Nov 2026", "Nov 2028"),
        InventoryAssetItem("INV-E03", "Sterile Surgical Suture Kit", "Surgical Equipment", 12, "Packs", "Ethicon India", "18 Oct 2026", "Oct 2028"),
        InventoryAssetItem("INV-E04", "Hospital Grade Surface Disinfectant", "Cleaning Supplies", 40, "Cans (5L)", "Diversey Care", "10 Nov 2026", "Nov 2027"),
        InventoryAssetItem("INV-E05", "Thermal OPD Token Rolls", "Office Supplies", 95, "Rolls", "PrintCare Supplies", "12 Nov 2026", "N/A")
    )

    val ambulances = listOf(
        AmbulanceItem("AMB-01", "KA-01-MC-108", "Suresh Gowda", "+91 98450 91108", "Hospital Gate 2 Ramp", "Available"),
        AmbulanceItem("AMB-02", "KA-01-MC-109", "Manjunath R.", "+91 98450 91109", "Indiranagar 100ft Rd", "Dispatched"),
        AmbulanceItem("AMB-03", "KA-01-MC-110", "Prakash Shetty", "+91 98450 91110", "Service Bay", "Maintenance")
    )

    val payrollList = listOf(
        PayrollEntry("PAY-01", "DOC-MC-104", "Dr. Rahul Sharma", "Cardiology", 240000, 45000, 28000, true),
        PayrollEntry("PAY-02", "EMP-N-102", "Sr. Kavita Rao", "Critical Care", 68000, 12000, 6500, true),
        PayrollEntry("PAY-03", "EMP-N-201", "Nurse Priya Nair", "Cardiology", 46000, 8500, 4200, false),
        PayrollEntry("PAY-04", "EMP-S-318", "Rakesh Gupta", "Pathology Lab", 38000, 6000, 3100, false),
        PayrollEntry("PAY-05", "EMP-S-305", "Anil Deshmukh", "OPD Reception", 32000, 4500, 2400, true)
    )

    val expenses = listOf(
        ExpenseEntry("EXP-01", "Central Oxygen & Medical Gas Refill", "Medical Supplies", 84500, "24 Nov 2026", "NEFT", "Monthly liquid oxygen manifold replenishment"),
        ExpenseEntry("EXP-02", "BESCOM Hospital Electricity Bill", "Electricity", 142000, "20 Nov 2026", "Net Banking", "Main building + ICU backup transformer"),
        ExpenseEntry("EXP-03", "2D Echo Probe Annual Calibration", "Equipment", 36000, "18 Nov 2026", "UPI Corporate", "Biomedical preventive maintenance")
    )

    val rolePermissions = listOf(
        RolePermissionRow("Admin", true, true, true, true, true),
        RolePermissionRow("Doctor", true, true, true, false, true),
        RolePermissionRow("Head Nurse", true, true, true, false, true),
        RolePermissionRow("Nurse", true, true, true, false, false),
        RolePermissionRow("Receptionist", true, true, false, false, false),
        RolePermissionRow("Pharmacist", true, true, true, false, false),
        RolePermissionRow("Lab Technician", true, true, true, false, false),
        RolePermissionRow("Accountant", true, true, false, false, true)
    )

    val auditLogs = listOf(
        AuditLogEntry("AUD-901", "Dr. Rahul Sharma", "DOC-MC-104", "Updated Progress Note for Suresh Sharma", "IPD Clinical", "26 Nov 2026, 08:45 AM", "10.24.8.14"),
        AuditLogEntry("AUD-902", "Nurse Priya Nair", "EMP-N-201", "Recorded Vitals for Meenakshi Iyer", "Nursing Vitals", "26 Nov 2026, 08:15 AM", "10.24.11.42"),
        AuditLogEntry("AUD-903", "Hospital Admin", "ADM-001", "Approved Conference Leave LV-401", "HR & Leave", "25 Nov 2026, 05:30 PM", "10.24.1.5"),
        AuditLogEntry("AUD-904", "Vikram Hegde", "EMP-S-340", "Recorded IPD Advance Payment ₹15,000", "Billing ERP", "24 Nov 2026, 09:42 AM", "10.24.2.19")
    )

    val adminPatients = listOf(
        AdminPatientRow("PAT-MC-2026-4819", "Rohan Sharma", 32, "Male", "+91 98765 43210", "O+", "14 Oct 2026", "OPD Active", "Penicillin"),
        AdminPatientRow("PAT-MC-2026-4102", "Suresh Sharma", 63, "Male", "+91 98221 67410", "O+", "24 Nov 2026", "IPD Admitted", "None"),
        AdminPatientRow("PAT-MC-2026-4550", "Meenakshi Iyer", 54, "Female", "+91 98455 78123", "B+", "25 Nov 2026", "IPD Observation", "Penicillin"),
        AdminPatientRow("PAT-MC-2026-4608", "Rameshwar Patil", 71, "Male", "+91 99001 44102", "A+", "26 Nov 2026", "ICU Critical", "Contrast Dye"),
        AdminPatientRow("PAT-MC-2026-4721", "Sunita Rao", 48, "Female", "+91 97400 81294", "AB+", "25 Nov 2026", "IPD Admitted", "None"),
        AdminPatientRow("PAT-MC-2026-4910", "Anjali Verma", 46, "Female", "+91 98860 32145", "B+", "26 Nov 2026", "OPD Waiting", "None")
    )
}
