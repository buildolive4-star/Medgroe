const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_patient_123";
const BOB_UID = "bob_patient_456";
const ADMIN_UID = "admin_medicare_001";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user: denied all reads and writes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("appointments").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      patientId: "PAT-MC-2026-1001",
      fullName: "Unauthorized",
      email: "unauth@example.com",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("User profile: owner create, partial update, shadow-field rejection, and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const created = new Date(Date.now() - 5000);

  // Valid create
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      patientId: "PAT-MC-2026-4819",
      fullName: "Rohan Sharma",
      mobile: "+91 98765 43210",
      email: "alice@example.com",
      bloodGroup: "O+",
      darkMode: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Owner partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fullName: "Rohan K. Sharma",
      darkMode: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject shadow field (privilege escalation attempt)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable patientId change
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      patientId: "PAT-HACKED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fullName: "Future Edit",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user PII read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ fullName: "Hijacked", updatedAt: new Date(Date.now() - 500) }));

  // Listing /users is forbidden
  await assertFails(aliceDb.collection("users").get());
});

test("Phone OTP user profile: authenticated phone user without email can create and update own profile", async () => {
  const phoneUid = "phone_otp_patient_789";
  const phoneDb = testEnv.authenticatedContext(phoneUid, {
    phone_number: "+919876543210",
  }).firestore();
  const created = new Date(Date.now() - 3000);

  await assertSucceeds(
    phoneDb.collection("users").doc(phoneUid).set({
      patientId: "PAT-MC-2026-9901",
      fullName: "+919876543210",
      mobile: "+919876543210",
      email: "",
      darkMode: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    phoneDb.collection("users").doc(phoneUid).update({
      fullName: "Deepak Varpe",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Appointments: create, reschedule, cancel terminal lock, and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Mirror Kotlin create payload (no @DocumentId `id` field)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("appointments").doc("APT-2026-9101").set({
      doctorId: "doc_1",
      doctorName: "Dr. Rajesh Verma",
      doctorSpecialization: "Cardiologist",
      doctorDepartment: "Cardiology",
      doctorFemale: false,
      patientName: "Rohan Sharma",
      patientRelation: "Self",
      consultationType: "OPD",
      date: "27 Nov 2026",
      timeSlot: "10:30 AM",
      tokenNumber: "OPD-145",
      reason: "Routine follow-up",
      feeInr: 800,
      status: "UPCOMING",
      currentServingToken: 141,
      myTokenNumberInt: 145,
      estimatedWaitMins: 16,
      roomNumber: "OPD Room 204",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject `@DocumentId` id leak in payload
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("appointments").doc("APT-2026-9102").set({
      id: "APT-2026-9102",
      doctorId: "doc_1",
      doctorName: "Dr. Rajesh Verma",
      patientName: "Rohan Sharma",
      consultationType: "OPD",
      date: "27 Nov 2026",
      timeSlot: "10:30 AM",
      tokenNumber: "OPD-146",
      feeInr: 800,
      status: "UPCOMING",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Owner list query succeeds; cross-user list fails
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("appointments").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("appointments").get());

  // Reschedule succeeds while UPCOMING
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("appointments").doc("APT-2026-9101").update({
      date: "28 Nov 2026",
      timeSlot: "11:00 AM",
      status: "UPCOMING",
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Cancel transitions to terminal CANCELLED state
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("appointments").doc("APT-2026-9101").update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Further owner update after terminal CANCELLED is blocked
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("appointments").doc("APT-2026-9101").update({
      status: "UPCOMING",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Family members, health documents, payments, support tickets & clinical records CRUD", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  // Family member
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("family_members").doc("fam_101").set({
      name: "Meera Sharma",
      relation: "Mother",
      age: 58,
      gender: "Female",
      bloodGroup: "A+",
      phone: "+91 98111 22233",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("family_members").doc("fam_101").update({
      age: 59,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("family_members").doc("fam_101").delete());

  // Health document
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("health_documents").doc("doc_101").set({
      name: "Lipid Profile.pdf",
      docType: "Lab Report",
      uploadedDate: "26 Nov 2026",
      fileSizeLabel: "1.4 MB",
      notes: "Fasting report",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Payment record (immutable once SUCCESS)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("payments").doc("TXN-MC-9910").set({
      invoiceId: "INV-IPD-2026-884",
      amountInr: 12000,
      method: "UPI",
      date: "26 Nov 2026",
      status: "SUCCESS",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("payments").doc("TXN-MC-9910").update({
      status: "FAILED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("payments").doc("TXN-MC-9910").delete()
  );

  // Support ticket
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("support_tickets").doc("TKT-1001").set({
      subject: "Insurance TPA query",
      category: "Billing & Insurance",
      message: "Please share cashless pre-auth status.",
      createdDate: "26 Nov 2026",
      status: "OPEN",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Clinical / ERP record
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("clinical_records").doc("REC-1001").set({
      recordType: "PRESCRIPTION",
      title: "E-Prescription ERX-2026-901",
      subtitle: "Rohan Sharma",
      patientName: "Rohan Sharma",
      department: "Cardiology",
      status: "ISSUED",
      priority: "NORMAL",
      details: "Atorvastatin 10mg OD x 30 days",
      amountInr: 0,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("clinical_records").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("clinical_records").get()
  );
});

test("Email spoofing check: unverified admin email is rejected; verified admin succeeds", async () => {
  const now = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(ALICE_UID).set({
      patientId: "PAT-MC-2026-4819",
      fullName: "Rohan Sharma",
      email: "alice@example.com",
      createdAt: now,
      updatedAt: now,
    });
  });

  // Spoofed unverified admin email MUST fail
  const spoofedAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: "buildolive4@gmail.com",
    email_verified: false,
  }).firestore();
  await assertFails(spoofedAdminDb.collection("users").doc(ALICE_UID).get());

  // Verified admin email succeeds
  const realAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "buildolive4@gmail.com",
    email_verified: true,
  }).firestore();
  await assertSucceeds(realAdminDb.collection("users").doc(ALICE_UID).get());
});

test("Hospital Master Feature Control (/hospital_system/control_config): only verified buildolive4@gmail.com can write; signed-in users can read", async () => {
  const mainAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "buildolive4@gmail.com",
    email_verified: true,
  }).firestore();
  const spoofAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: "buildolive4@gmail.com",
    email_verified: false,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 2000);

  const validConfig = {
    patientPanelEnabled: true,
    doctorPanelEnabled: true,
    staffPanelEnabled: true,
    liveChatEnabled: true,
    gpsAutofetchEnabled: true,
    alertWhatsAppEnabled: true,
    alertSmsEnabled: false,
    alertInAppEnabled: true,
    autoSendTokenAlert: true,
    autoSendFollowUpReminders: true,
    hospitalNoticeBanner: "OPD timings extended to 7 PM today.",
    updatedByEmail: "buildolive4@gmail.com",
    updatedAt: now,
  };

  // Non-admin & unverified admin cannot write
  await assertFails(aliceDb.collection("hospital_system").doc("control_config").set(validConfig));
  await assertFails(spoofAdminDb.collection("hospital_system").doc("control_config").set(validConfig));

  // Main Admin write succeeds
  await assertSucceeds(mainAdminDb.collection("hospital_system").doc("control_config").set(validConfig));

  // Signed-in users can read control_config, unauthenticated cannot, listing is blocked
  await assertSucceeds(aliceDb.collection("hospital_system").doc("control_config").get());
  await assertFails(unauthDb.collection("hospital_system").doc("control_config").get());
  await assertFails(aliceDb.collection("hospital_system").get());

  // Delete is always denied
  await assertFails(mainAdminDb.collection("hospital_system").doc("control_config").delete());
});

test("Co-Admin Registry (/co_admins): Main Admin full CRUD with salted hash validation; regular user read-only", async () => {
  const mainAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "buildolive4@gmail.com",
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 3000);

  const validCoAdmin = {
    name: "Manager Amit",
    roleLabel: "Co-Admin",
    status: "ACTIVE",
    passwordSalt: "c2FsdGVkMTZieXRlc3JhbmRvbQ==",
    passwordHash: "aGFzaGVkcGJrZGYyMzJieXRlc2xvbmdoYXNoc3RyaW5nMTIz",
    createdByEmail: "buildolive4@gmail.com",
    createdAt: now,
    updatedAt: now,
  };

  // Regular user cannot create Co-Admin
  await assertFails(aliceDb.collection("co_admins").doc("COADM-101").set(validCoAdmin));

  // Main Admin creates Co-Admin
  await assertSucceeds(mainAdminDb.collection("co_admins").doc("COADM-101").set(validCoAdmin));

  // Signed-in user can read to verify salted PBKDF2 password locally
  await assertSucceeds(aliceDb.collection("co_admins").get());

  // Main Admin can suspend Co-Admin
  await assertSucceeds(
    mainAdminDb.collection("co_admins").doc("COADM-101").update({
      status: "SUSPENDED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Regular user cannot unsuspend or delete Co-Admin
  await assertFails(
    aliceDb.collection("co_admins").doc("COADM-101").update({
      status: "ACTIVE",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(aliceDb.collection("co_admins").doc("COADM-101").delete());

  // Main Admin can permanently delete Co-Admin
  await assertSucceeds(mainAdminDb.collection("co_admins").doc("COADM-101").delete());
});

test("Multi-Panel Hospital Chat (/hospital_chat): authenticated messaging, author ownership, and Main Admin moderation", async () => {
  const mainAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "buildolive4@gmail.com",
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 2000);

  // Alice sends unpinned message
  await assertSucceeds(
    aliceDb.collection("hospital_chat").doc("MSG-101").set({
      channel: "PATIENT_DOCTOR",
      senderUid: ALICE_UID,
      senderName: "Rohan Sharma",
      senderRole: "PATIENT",
      senderEmail: "alice@example.com",
      text: "Hello Doctor, I am waiting at OPD Room 204.",
      pinned: false,
      createdAt: now,
    })
  );

  // Non-admin cannot post pinned official notice
  await assertFails(
    aliceDb.collection("hospital_chat").doc("MSG-102").set({
      channel: "GENERAL",
      senderUid: ALICE_UID,
      senderName: "Rohan Sharma",
      senderRole: "PATIENT",
      text: "Fake pinned notice",
      pinned: true,
      createdAt: now,
    })
  );

  // Spoofing another senderUid fails
  await assertFails(
    bobDb.collection("hospital_chat").doc("MSG-103").set({
      channel: "GENERAL",
      senderUid: ALICE_UID,
      senderName: "Spoof",
      senderRole: "DOCTOR",
      text: "Impersonation attempt",
      pinned: false,
      createdAt: now,
    })
  );

  // Bob cannot pin or delete Alice's message
  await assertFails(bobDb.collection("hospital_chat").doc("MSG-101").update({ pinned: true }));
  await assertFails(bobDb.collection("hospital_chat").doc("MSG-101").delete());

  // Main Admin can pin and moderate/delete any message
  await assertSucceeds(mainAdminDb.collection("hospital_chat").doc("MSG-101").update({ pinned: true }));
  await assertSucceeds(mainAdminDb.collection("hospital_chat").doc("MSG-101").delete());
});

test("Cross-Panel Sync Stream (/hospital_sync): authenticated publish/read, status update, and ownership rules", async () => {
  const mainAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "buildolive4@gmail.com",
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("hospital_sync").doc("SYNC-APT-1").set({
      eventType: "APPOINTMENT_BOOKED",
      title: "OPD Booking: Rohan Sharma",
      subtitle: "OPD-201",
      patientName: "Rohan Sharma",
      department: "Cardiology",
      status: "WAITING",
      priority: "NORMAL",
      details: "10:30 AM • Routine checkup",
      amountInr: 800,
      authorUid: ALICE_UID,
      authorName: "Rohan Sharma",
      authorRole: "PATIENT",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Doctor/Nurse (Bob) can read and advance clinical status only
  await assertSucceeds(bobDb.collection("hospital_sync").get());
  await assertSucceeds(
    bobDb.collection("hospital_sync").doc("SYNC-APT-1").update({
      status: "IN_CONSULTATION",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob cannot overwrite immutable eventType or delete Alice's event
  await assertFails(
    bobDb.collection("hospital_sync").doc("SYNC-APT-1").update({
      eventType: "EMERGENCY_ALERT",
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertFails(bobDb.collection("hospital_sync").doc("SYNC-APT-1").delete());

  // Main Admin can delete any sync record
  await assertSucceeds(mainAdminDb.collection("hospital_sync").doc("SYNC-APT-1").delete());
});

