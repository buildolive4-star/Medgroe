package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.MediCareUiState

// Screen 28: Patient Profile
@Composable
fun PatientProfileScreen(
    uiState: MediCareUiState,
    onOpenDrawer: (() -> Unit)?,
    onEditProfile: () -> Unit,
    onOpenFamily: () -> Unit,
    onOpenDocuments: () -> Unit,
    onOpenBilling: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenSettings: () -> Unit,
    onLogout: () -> Unit
) {
    val p = uiState.patientProfile
    var showLogoutConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            MediCareTopBar(
                title = "My Profile",
                subtitle = p.patientId,
                onMenuClick = onOpenDrawer,
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Outlined.Settings, contentDescription = "Settings")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PatientAvatar(p.fullName, size = 72.dp)
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(p.fullName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(p.patientId, style = MaterialTheme.typography.labelMedium, color = MediTeal, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusPill("Blood ${p.bloodGroup}", MediDangerBg, MediDanger)
                            StatusPill(p.gender, MediTealSoft, MediTealDark)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onEditProfile,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("profile_edit_button")
                ) {
                    Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Edit Profile")
                }
            }

            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Text("Personal & Contact Information", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                KeyValueRow("Mobile Number", p.mobile)
                KeyValueRow("Email", p.email)
                KeyValueRow("Date of Birth", p.dateOfBirth)
                KeyValueRow("Blood Group", p.bloodGroup, valueColor = MediDanger, boldValue = true)
                KeyValueRow("Allergies", p.allergies)
                KeyValueRow("Address", p.address)
                KeyValueRow("Emergency Contact", "${p.emergencyContactName}\n${p.emergencyContactPhone}")
            }

            MediCareCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(6.dp)) {
                ProfileMenuRow("Family Members", "${uiState.familyMembers.size} linked members", Icons.Outlined.People, onOpenFamily)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                ProfileMenuRow("Health Documents", "${uiState.healthDocuments.size} files in vault", Icons.Outlined.FolderShared, onOpenDocuments)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                ProfileMenuRow("Billing & Payments", "Invoices & transaction receipts", Icons.Outlined.ReceiptLong, onOpenBilling)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                ProfileMenuRow("Help & Support", "FAQs, hospital helpline & tickets", Icons.Outlined.SupportAgent, onOpenSupport)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                ProfileMenuRow("Settings", "Theme, alerts, language & privacy", Icons.Outlined.Settings, onOpenSettings)
            }

            OutlinedButton(
                onClick = { showLogoutConfirm = true },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MediDanger),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Outlined.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sign Out")
            }
        }
    }

    if (showLogoutConfirm) {
        ConfirmActionDialog(
            title = "Sign Out?",
            message = "Sign out of MediCare Patient Panel? Your demo records remain saved locally.",
            confirmLabel = "Sign Out",
            isDestructive = true,
            onDismiss = { showLogoutConfirm = false },
            onConfirm = {
                showLogoutConfirm = false
                onLogout()
            }
        )
    }
}

@Composable
private fun ProfileMenuRow(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Surface(onClick = onClick, color = Color.Transparent) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MediTealSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = MediTeal, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
        }
    }
}

// Screen 29: Edit Profile
@Composable
fun EditProfileScreen(
    profile: PatientProfile,
    gpsEnabled: Boolean = true,
    onBack: () -> Unit,
    onSaveProfile: (PatientProfile) -> Unit
) {
    var fullName by remember { mutableStateOf(profile.fullName) }
    var mobile by remember { mutableStateOf(profile.mobile) }
    var email by remember { mutableStateOf(profile.email) }
    var dob by remember { mutableStateOf(profile.dateOfBirth) }
    var gender by remember { mutableStateOf(profile.gender) }
    var bloodGroup by remember { mutableStateOf(profile.bloodGroup) }
    var address by remember { mutableStateOf(profile.address) }
    var emergencyName by remember { mutableStateOf(profile.emergencyContactName) }
    var emergencyPhone by remember { mutableStateOf(profile.emergencyContactPhone) }
    var allergies by remember { mutableStateOf(profile.allergies) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = { MediCareTopBar(title = "Edit Profile", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(value = fullName, onValueChange = { fullName = it; errorMsg = null }, label = { Text("Full Name *") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(value = mobile, onValueChange = { mobile = it }, label = { Text("Mobile Number *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email Address *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = dob, onValueChange = { dob = it }, label = { Text("Date of Birth") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp))
                    OutlinedTextField(value = bloodGroup, onValueChange = { bloodGroup = it }, label = { Text("Blood Group") }, modifier = Modifier.weight(0.7f), shape = RoundedCornerShape(12.dp))
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(value = gender, onValueChange = { gender = it }, label = { Text("Gender") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(value = allergies, onValueChange = { allergies = it }, label = { Text("Known Allergies") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                Spacer(modifier = Modifier.height(10.dp))
                AutoFetchAddressField(
                    value = address,
                    onValueChange = { address = it },
                    label = "Residential Address",
                    enabledByAdmin = gpsEnabled,
                    tagPrefix = "patient_edit_address"
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(value = emergencyName, onValueChange = { emergencyName = it }, label = { Text("Emergency Contact Name") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(value = emergencyPhone, onValueChange = { emergencyPhone = it }, label = { Text("Emergency Contact Phone") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))

                if (errorMsg != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = {
                        if (fullName.trim().length < 2) {
                            errorMsg = "Full name is required."
                        } else {
                            onSaveProfile(
                                profile.copy(
                                    fullName = fullName.trim(),
                                    mobile = mobile.trim(),
                                    email = email.trim(),
                                    dateOfBirth = dob.trim(),
                                    gender = gender.trim(),
                                    bloodGroup = bloodGroup.trim(),
                                    address = address.trim(),
                                    emergencyContactName = emergencyName.trim(),
                                    emergencyContactPhone = emergencyPhone.trim(),
                                    allergies = allergies.trim()
                                )
                            )
                            onBack()
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_profile_button")
                ) {
                    Text("Save Changes")
                }
            }
        }
    }
}

// Screen 30: Family Members
@Composable
fun FamilyMembersScreen(
    uiState: MediCareUiState,
    onBack: () -> Unit,
    onAddMember: () -> Unit,
    onEditMember: (String) -> Unit,
    onRemoveMember: (String) -> Unit,
    onBookForFamily: () -> Unit
) {
    var deleteTarget by remember { mutableStateOf<FamilyMember?>(null) }

    Scaffold(
        topBar = { MediCareTopBar(title = "Family Members", subtitle = "${uiState.familyMembers.size} linked profiles", onBack = onBack) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddMember,
                icon = { Icon(Icons.Filled.PersonAdd, contentDescription = null) },
                text = { Text("Add Member") },
                containerColor = MediTeal,
                contentColor = Color.White,
                modifier = Modifier.testTag("add_family_fab")
            )
        }
    ) { padding ->
        if (uiState.familyMembers.isEmpty()) {
            EmptyStateView(
                title = "No Family Members Added",
                subtitle = "Add parents, spouse, or children to quickly book appointments for them.",
                icon = Icons.Outlined.FamilyRestroom,
                actionLabel = "Add Family Member",
                onAction = onAddMember
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(MaterialTheme.colorScheme.background),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.familyMembers, key = { it.id }) { member ->
                    MediCareCard(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(MediTealSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    member.name.take(1).uppercase(),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MediTeal,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(member.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("${member.relation} • ${member.age} yrs • ${member.gender}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(member.mobile, style = MaterialTheme.typography.labelSmall, color = MediTeal)
                            }
                            StatusPill(member.bloodGroup, MediDangerBg, MediDanger)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = onBookForFamily,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) { Text("Book OPD") }
                            OutlinedButton(
                                onClick = { onEditMember(member.id) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(0.8f)
                            ) { Text("Edit") }
                            IconButton(onClick = { deleteTarget = member }) {
                                Icon(Icons.Outlined.Delete, contentDescription = "Remove family member", tint = MediDanger)
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(72.dp)) }
            }
        }
    }

    deleteTarget?.let { m ->
        ConfirmActionDialog(
            title = "Remove Family Member?",
            message = "Remove ${m.name} (${m.relation}) from your MediCare family list?",
            confirmLabel = "Remove",
            isDestructive = true,
            onDismiss = { deleteTarget = null },
            onConfirm = {
                onRemoveMember(m.id)
                deleteTarget = null
            }
        )
    }
}

// Screen 31: Add / Edit Family Member
@Composable
fun AddEditFamilyMemberScreen(
    existingMember: FamilyMember?,
    onBack: () -> Unit,
    onSave: (FamilyMember, Boolean) -> Unit
) {
    val isEdit = existingMember != null
    var name by remember { mutableStateOf(existingMember?.name ?: "") }
    var relation by remember { mutableStateOf(existingMember?.relation ?: "Spouse") }
    var age by remember { mutableStateOf(existingMember?.age?.toString() ?: "") }
    var gender by remember { mutableStateOf(existingMember?.gender ?: "Female") }
    var bloodGroup by remember { mutableStateOf(existingMember?.bloodGroup ?: "O+") }
    var mobile by remember { mutableStateOf(existingMember?.mobile ?: "+91 ") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val relations = listOf("Spouse", "Father", "Mother", "Son", "Daughter", "Sibling")

    Scaffold(
        topBar = { MediCareTopBar(title = if (isEdit) "Edit Family Member" else "Add Family Member", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(value = name, onValueChange = { name = it; errorMsg = null }, label = { Text("Full Name *") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                Spacer(modifier = Modifier.height(12.dp))
                Text("Relation", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(6.dp))
                relations.chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { rel ->
                            FilterChip(selected = relation == rel, onClick = { relation = rel }, label = { Text(rel) })
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = age,
                        onValueChange = { if (it.all(Char::isDigit) && it.length <= 3) age = it },
                        label = { Text("Age *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = bloodGroup,
                        onValueChange = { bloodGroup = it },
                        label = { Text("Blood Group") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Male", "Female", "Other").forEach { g ->
                        FilterChip(selected = gender == g, onClick = { gender = g }, label = { Text(g) })
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = mobile,
                    onValueChange = { mobile = it },
                    label = { Text("Mobile Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                if (errorMsg != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = {
                        val parsedAge = age.toIntOrNull()
                        when {
                            name.trim().length < 2 -> errorMsg = "Enter family member's full name."
                            parsedAge == null || parsedAge <= 0 -> errorMsg = "Enter a valid age."
                            else -> {
                                onSave(
                                    FamilyMember(
                                        id = existingMember?.id ?: "fam_${System.currentTimeMillis()}",
                                        name = name.trim(),
                                        relation = relation,
                                        age = parsedAge,
                                        gender = gender,
                                        bloodGroup = bloodGroup.ifBlank { "O+" },
                                        mobile = mobile.trim()
                                    ),
                                    isEdit
                                )
                                onBack()
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_family_member_button")
                ) {
                    Text(if (isEdit) "Update Member" else "Save Family Member")
                }
            }
        }
    }
}

// Screen 32: Health Documents (Zero-Permission SAF Picker + Demo Upload)
@Composable
fun HealthDocumentsScreen(
    uiState: MediCareUiState,
    onBack: () -> Unit,
    onAddDocument: (name: String, type: String, size: String, uri: String, note: String) -> Unit,
    onDeleteDocument: (String) -> Unit,
    onDownloadFeedback: (String) -> Unit
) {
    var showUploadDialog by remember { mutableStateOf(false) }
    var previewDoc by remember { mutableStateOf<HealthDocument?>(null) }
    var deleteTarget by remember { mutableStateOf<HealthDocument?>(null) }

    val safLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val fileName = uri.lastPathSegment?.substringAfterLast('/') ?: "Medical_Document.pdf"
            onAddDocument(fileName, "Uploaded File", "940 KB", uri.toString(), "Attached via Android document picker")
        }
    }

    Scaffold(
        topBar = { MediCareTopBar(title = "Health Documents", subtitle = "${uiState.healthDocuments.size} documents stored", onBack = onBack) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showUploadDialog = true },
                icon = { Icon(Icons.Filled.UploadFile, contentDescription = null) },
                text = { Text("Upload Doc") },
                containerColor = MediTeal,
                contentColor = Color.White,
                modifier = Modifier.testTag("upload_document_fab")
            )
        }
    ) { padding ->
        if (uiState.healthDocuments.isEmpty()) {
            EmptyStateView(
                title = "No Health Documents",
                subtitle = "Upload insurance policies, ABHA card, or scans safely.",
                icon = Icons.Outlined.FolderOpen,
                actionLabel = "Upload Document",
                onAction = { showUploadDialog = true }
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(MaterialTheme.colorScheme.background),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.healthDocuments, key = { it.id }) { doc ->
                    MediCareCard(
                        onClick = { previewDoc = doc },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MediTealSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.Description, contentDescription = null, tint = MediTeal)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(doc.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("${doc.documentType} • ${doc.uploadDate} • ${doc.fileSize}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { previewDoc = doc },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) { Text("Preview") }
                            OutlinedButton(
                                onClick = { onDownloadFeedback("Downloaded ${doc.name} (Demo)") },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) { Text("Download") }
                            IconButton(onClick = { deleteTarget = doc }) {
                                Icon(Icons.Outlined.Delete, contentDescription = "Delete document", tint = MediDanger)
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(72.dp)) }
            }
        }
    }

    if (showUploadDialog) {
        var docName by remember { mutableStateOf("") }
        var docType by remember { mutableStateOf("Diagnostic Scan") }
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showUploadDialog = false },
            title = { Text("Upload Health Document") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            showUploadDialog = false
                            safLauncher.launch(arrayOf("application/pdf", "image/*"))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.AttachFile, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pick File From Device")
                    }
                    HorizontalDivider()
                    Text("Or add a quick demo record:", style = MaterialTheme.typography.labelMedium)
                    OutlinedTextField(value = docName, onValueChange = { docName = it }, label = { Text("Document Name") }, placeholder = { Text("e.g., Chest X-Ray Report.pdf") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Insurance", "Diagnostic Scan", "Prescription").forEach { t ->
                            FilterChip(selected = docType == t, onClick = { docType = t }, label = { Text(t, style = MaterialTheme.typography.labelSmall) })
                        }
                    }
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Notes (Optional)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val safeName = docName.trim().ifBlank { "MediCare_Health_Record.pdf" }
                    onAddDocument(safeName, docType, "1.1 MB", "", note)
                    showUploadDialog = false
                }) { Text("Save Document") }
            },
            dismissButton = {
                TextButton(onClick = { showUploadDialog = false }) { Text("Cancel") }
            }
        )
    }

    previewDoc?.let { doc ->
        AlertDialog(
            onDismissRequest = { previewDoc = null },
            title = { Text(doc.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusPill(doc.documentType, MediTealSoft, MediTealDark)
                    KeyValueRow("Upload Date", doc.uploadDate)
                    KeyValueRow("File Size", doc.fileSize)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(doc.summaryNote, style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onDownloadFeedback("Downloaded ${doc.name} (Demo)")
                    previewDoc = null
                }) { Text("Download") }
            },
            dismissButton = {
                TextButton(onClick = { previewDoc = null }) { Text("Close") }
            }
        )
    }

    deleteTarget?.let { doc ->
        ConfirmActionDialog(
            title = "Delete Document?",
            message = "Delete ${doc.name} from your Health Documents?",
            confirmLabel = "Delete",
            isDestructive = true,
            onDismiss = { deleteTarget = null },
            onConfirm = {
                onDeleteDocument(doc.id)
                deleteTarget = null
            }
        )
    }
}
