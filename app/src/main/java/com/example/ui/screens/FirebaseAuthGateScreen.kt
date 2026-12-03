package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.firebase.GoogleSignInButton
import com.example.data.firebase.PhoneOtpAuthHelper
import com.example.ui.components.MediCare3DAmbientShell
import com.example.ui.components.MediCareCard
import com.example.ui.components.hero3DShimmerGlow
import com.example.ui.staff.*
import com.example.ui.theme.*
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.delay

/**
 * Auth / Sign-Up Gate Screen redesigned to match Image 1 + Image 2 (Doctor Sticker) + Image 3 (Hospital Sticker)
 * with the Patient hospital background (`img_hero_healthcare_1795682686498`).
 */
@Composable
fun FirebaseAuthGateScreen(
    onAuthSuccess: () -> Unit,
    onSendOtpOverride: ((e164Phone: String, onCodeSent: (String) -> Unit, onError: (String) -> Unit) -> Unit)? = null,
    onVerifyOtpOverride: ((verificationId: String, otp: String, onSuccess: () -> Unit, onError: (String) -> Unit) -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedCountryCode by remember { mutableStateOf("+91") }
    var mobileInput by remember { mutableStateOf("") }
    var otpInput by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf<String?>(null) }
    var resendToken by remember { mutableStateOf<PhoneAuthProvider.ForceResendingToken?>(null) }
    var verifiedPhoneLabel by remember { mutableStateOf("") }
    var isSendingOtp by remember { mutableStateOf(false) }
    var isVerifyingOtp by remember { mutableStateOf(false) }
    var resendSecondsLeft by remember { mutableIntStateOf(0) }
    var authError by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }
    var showAllPanels by remember { mutableStateOf(false) }

    LaunchedEffect(resendSecondsLeft) {
        if (resendSecondsLeft > 0) {
            delay(1000L)
            resendSecondsLeft -= 1
        }
    }

    fun requestOtp(isResend: Boolean) {
        val e164 = PhoneOtpAuthHelper.normalizeToE164(selectedCountryCode, mobileInput)
        if (e164 == null) {
            authError = "Please enter a valid 10-digit mobile number."
            return
        }
        authError = null
        infoMessage = null
        isSendingOtp = true

        if (onSendOtpOverride != null) {
            onSendOtpOverride(
                e164,
                { verId ->
                    isSendingOtp = false
                    verificationId = verId
                    verifiedPhoneLabel = PhoneOtpAuthHelper.maskPhone(e164)
                    resendSecondsLeft = 60
                    infoMessage = "6-digit OTP sent to ${PhoneOtpAuthHelper.maskPhone(e164)}"
                },
                { err ->
                    isSendingOtp = false
                    authError = err
                }
            )
            return
        }

        val activity = context.findActivity()
        if (activity == null) {
            isSendingOtp = false
            authError = "Unable to access host screen for SMS verification."
            return
        }

        PhoneOtpAuthHelper.startPhoneVerification(
            activity = activity,
            e164Phone = e164,
            scope = scope,
            forceResendingToken = if (isResend) resendToken else null,
            onCodeSent = { verId, token ->
                isSendingOtp = false
                verificationId = verId
                resendToken = token
                verifiedPhoneLabel = PhoneOtpAuthHelper.maskPhone(e164)
                resendSecondsLeft = 60
                infoMessage = "6-digit OTP sent via SMS to ${PhoneOtpAuthHelper.maskPhone(e164)}"
            },
            onAutoVerified = {
                isSendingOtp = false
                authError = null
                onAuthSuccess()
            },
            onError = { err ->
                isSendingOtp = false
                authError = err
            }
        )
    }

    fun verifyEnteredOtp() {
        val verId = verificationId ?: return
        if (!PhoneOtpAuthHelper.isValidOtp(otpInput)) {
            authError = "Please enter the complete 6-digit OTP."
            return
        }
        authError = null
        isVerifyingOtp = true

        if (onVerifyOtpOverride != null) {
            onVerifyOtpOverride(
                verId,
                otpInput.trim(),
                {
                    isVerifyingOtp = false
                    onAuthSuccess()
                },
                { err ->
                    isVerifyingOtp = false
                    authError = err
                }
            )
            return
        }

        PhoneOtpAuthHelper.verifyOtpCode(
            verificationId = verId,
            smsCode = otpInput.trim(),
            scope = scope,
            onSuccess = {
                isVerifyingOtp = false
                authError = null
                onAuthSuccess()
            },
            onError = { err ->
                isVerifyingOtp = false
                authError = err
            }
        )
    }

    MediCare3DAmbientShell(
        primaryGlow = GlossSkyBlue,
        secondaryGlow = GlossGreenBright
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFFE3F3FF), Color(0xFFF3FAFF), Color(0xFFE8FAF2))
                    )
                )
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
        ) {
            // Hero Banner matching Image 1 + Patient Background + Image 2 Doctor Sticker
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(258.dp)
                    .hero3DShimmerGlow(shimmerColor = Color.White, glowAccent = GlossSkyBlue)
            ) {
                // Patient panel hospital background image
                Image(
                    painter = painterResource(id = R.drawable.img_hero_healthcare_1795682686498),
                    contentDescription = "MediCare Hospital Background",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Vibrant luminous blue-to-teal-to-emerald gradient overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFF0A4BBF).copy(alpha = 0.88f),
                                    Color(0xFF0582A8).copy(alpha = 0.82f),
                                    Color(0xFF06A962).copy(alpha = 0.78f)
                                )
                            )
                        )
                )

                // Image 2: 3D Doctor Sticker anchored on the right of hero banner
                Image(
                    painter = painterResource(id = R.drawable.img_sticker_doctor),
                    contentDescription = "MediCare Doctor Sticker",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 4.dp)
                        .size(168.dp)
                )

                // Left Title + Glowing Shield Badge + Instant OTP Pill
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(start = 18.dp, end = 126.dp, top = 16.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .shadow(10.dp, RoundedCornerShape(14.dp), spotColor = GlossSkyBlue, ambientColor = GlossGreenBright)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.linearGradient(listOf(GlossGreenBright, GlossBrightBlue))
                                )
                                .border(1.5.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.MonitorHeart,
                                contentDescription = "MediCare Logo",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.ExtraBold)) {
                                        append("MediCare ")
                                    }
                                    withStyle(SpanStyle(color = Color(0xFF8CFF52), fontWeight = FontWeight.ExtraBold)) {
                                        append("HMS")
                                    }
                                },
                                style = MaterialTheme.typography.headlineSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Smart OPD Queue & 4-Panel Cloud HMS",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.94f),
                                maxLines = 2
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        color = Color(0xFF084B78).copy(alpha = 0.58f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, GlossSkyBlue.copy(alpha = 0.7f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                Icons.Filled.Bolt,
                                contentDescription = null,
                                tint = GlossGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Instant OTP • Live OPD",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Main Floating 3D Auth Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .align(Alignment.CenterHorizontally)
                    .offset(y = (-24).dp)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                MediCareCard(
                    contentPadding = PaddingValues(20.dp),
                    glowColor = GlossSkyBlue,
                    pulseGlow = true
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left glowing 3D phone-SMS icon badge (Image 1)
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .shadow(8.dp, CircleShape, spotColor = GlossSkyBlue)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(listOf(Color(0xFFD8F0FF), Color(0xFF93D5FF)))
                                )
                                .border(1.5.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (verificationId == null) Icons.Filled.PhoneAndroid else Icons.Filled.Sms,
                                contentDescription = null,
                                tint = GlossRoyalBlue,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = buildAnnotatedString {
                                    if (verificationId == null) {
                                        withStyle(SpanStyle(color = GlossNavy, fontWeight = FontWeight.ExtraBold)) {
                                            append("Mobile Number OTP ")
                                        }
                                        withStyle(SpanStyle(color = GlossGreenDeep, fontWeight = FontWeight.ExtraBold)) {
                                            append("Login")
                                        }
                                    } else {
                                        withStyle(SpanStyle(color = GlossNavy, fontWeight = FontWeight.ExtraBold)) {
                                            append("Enter 6-Digit ")
                                        }
                                        withStyle(SpanStyle(color = GlossGreenDeep, fontWeight = FontWeight.ExtraBold)) {
                                            append("OTP")
                                        }
                                    }
                                },
                                style = MaterialTheme.typography.titleLarge
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (verificationId == null) {
                                    "Fast, password-free sign in via SMS OTP for Patients, Doctors & Staff."
                                } else {
                                    "We sent a 6-digit verification code to $verifiedPhoneLabel"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Right verified shield badge (Image 1)
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(GlossMintSoft)
                                .border(1.dp, GlossGreenBright.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.VerifiedUser,
                                contentDescription = null,
                                tint = GlossGreenDeep,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (verificationId == null) {
                        // Glossy 3D Country Code Pills (Image 1)
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(PhoneOtpAuthHelper.supportedCountryCodes) { code ->
                                val selected = selectedCountryCode == code
                                val pillShape = RoundedCornerShape(50)
                                Box(
                                    modifier = Modifier
                                        .shadow(
                                            elevation = if (selected) 7.dp else 2.dp,
                                            shape = pillShape,
                                            spotColor = if (selected) GlossGreenBright else Color(0xFF94A3B8)
                                        )
                                        .clip(pillShape)
                                        .background(
                                            if (selected) {
                                                Brush.horizontalGradient(listOf(GlossGreenBright, GlossGreenDeep))
                                            } else {
                                                Brush.verticalGradient(listOf(Color.White, Color(0xFFF1F5F9)))
                                            }
                                        )
                                        .border(
                                            1.dp,
                                            if (selected) Color.White.copy(alpha = 0.8f) else Color(0xFFCBD5E1),
                                            pillShape
                                        )
                                        .clickable { selectedCountryCode = code }
                                        .padding(horizontal = 18.dp, vertical = 9.dp)
                                        .testTag("otp_cc_$code"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = code,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) Color.White else GlossNavy,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        OutlinedTextField(
                            value = mobileInput,
                            onValueChange = { raw ->
                                val filtered = raw.filter { it.isDigit() || it == '+' || it == ' ' }.take(15)
                                mobileInput = filtered
                                authError = null
                            },
                            label = { Text("Mobile Number", color = GlossNavy, fontWeight = FontWeight.SemiBold) },
                            placeholder = { Text("98765 43210") },
                            prefix = {
                                if (!mobileInput.trim().startsWith("+")) {
                                    Text(
                                        "$selectedCountryCode ",
                                        fontWeight = FontWeight.ExtraBold,
                                        color = GlossNavy
                                    )
                                }
                            },
                            leadingIcon = { Icon(Icons.Filled.Call, contentDescription = null, tint = GlossNavy) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GlossGreenDeep,
                                unfocusedBorderColor = MediTeal.copy(alpha = 0.65f),
                                focusedContainerColor = Color(0xFFF8FCFF),
                                unfocusedContainerColor = Color(0xFFF8FCFF)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("otp_mobile_input")
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Glossy 3D Green "Send OTP →" CTA Button (Image 1)
                        Glossy3DGreenButton(
                            text = if (isSendingOtp) "Sending OTP…" else "Send OTP",
                            icon = Icons.Filled.SendToMobile,
                            onClick = { requestOtp(isResend = false) },
                            enabled = !isSendingOtp,
                            isLoading = isSendingOtp,
                            showArrowCircle = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("otp_send_button")
                        )
                    } else {
                        OutlinedTextField(
                            value = otpInput,
                            onValueChange = { raw ->
                                otpInput = raw.filter { it.isDigit() }.take(6)
                                authError = null
                            },
                            label = { Text("6-Digit OTP Code") },
                            placeholder = { Text("• • • • • •") },
                            leadingIcon = { Icon(Icons.Outlined.Password, contentDescription = null, tint = GlossNavy) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("otp_code_input")
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Glossy3DGreenButton(
                            text = if (isVerifyingOtp) "Verifying OTP…" else "Verify & Continue",
                            icon = Icons.Filled.VerifiedUser,
                            onClick = { verifyEnteredOtp() },
                            enabled = !isVerifyingOtp,
                            isLoading = isVerifyingOtp,
                            showArrowCircle = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("otp_verify_button")
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = {
                                    verificationId = null
                                    otpInput = ""
                                    authError = null
                                    infoMessage = null
                                },
                                modifier = Modifier.testTag("otp_change_number_button")
                            ) {
                                Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Change Number")
                            }

                            TextButton(
                                onClick = { requestOtp(isResend = true) },
                                enabled = resendSecondsLeft == 0 && !isSendingOtp,
                                modifier = Modifier.testTag("otp_resend_button")
                            ) {
                                Text(
                                    text = if (resendSecondsLeft > 0) "Resend in ${resendSecondsLeft}s" else "Resend OTP",
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = infoMessage != null) {
                        Surface(
                            color = MediSuccessBg,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MediSuccess, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(infoMessage.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MediSuccess, fontWeight = FontWeight.Medium)
                            }
                        }
                    }

                    AnimatedVisibility(visible = authError != null) {
                        Surface(
                            color = MediDangerBg,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Filled.ErrorOutline,
                                    contentDescription = null,
                                    tint = MediDanger,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = authError ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MediDanger
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFFCBD5E1))
                        Text(
                            text = "  OR ADMIN / STAFF GOOGLE LOGIN  ",
                            style = MaterialTheme.typography.labelSmall,
                            color = GlossNavy,
                            fontWeight = FontWeight.Bold
                        )
                        HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFFCBD5E1))
                    }
                    Spacer(modifier = Modifier.height(14.dp))

                    GoogleSignInButton(
                        onAuthSuccess = {
                            authError = null
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            authError = msg
                        },
                        modifier = Modifier.testTag("secondary_google_signin_button")
                    )
                }

                // Bottom Hospital Card featuring Image 3 Hospital Sticker!
                MediCareCard(
                    containerColor = GlossMintSoft,
                    glowColor = GlossGreenBright,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_sticker_hospital),
                            contentDescription = "MediCare Hospital Sticker",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(width = 96.dp, height = 74.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = GlossGreenDeep,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Included Cloud-Synced Panels",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = GlossNavy,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Patient • Doctor EMR • Reception Desk • Admin ERP",
                                style = MaterialTheme.typography.bodySmall,
                                color = GlossGreenDeep,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedButton(
                                onClick = { showAllPanels = !showAllPanels },
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, GlossGreenBright),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text(
                                    if (showAllPanels) "Hide Details" else "Explore More >",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GlossGreenDeep,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = showAllPanels) {
                        Column(
                            modifier = Modifier.padding(top = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HorizontalDivider(color = GlossGreenBright.copy(alpha = 0.25f))
                            listOf(
                                Triple(Icons.Filled.Person, "Patient Portal", "Upfront OPD Queue, Smart Search & Token Alerts"),
                                Triple(Icons.Filled.MedicalServices, "Doctor EMR Panel", "Live Queue, Full Clinical Sheet & E-Prescriptions"),
                                Triple(Icons.Filled.Desk, "Reception & Staff Panel", "Patients, Fees Control, Prescriptions, Vitals & Ward"),
                                Triple(Icons.Filled.AdminPanelSettings, "Admin ERP Console", "Feature Matrix, Co-Admins, Broadcast & Analytics")
                            ).forEach { (icon, title, desc) ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        color = Color.White,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(icon, null, tint = GlossRoyalBlue, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(title, style = MaterialTheme.typography.labelLarge, color = GlossNavy, fontWeight = FontWeight.Bold)
                                        Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Curved Glowing Wave + Heartbeat Footer (Image 1)
            MedicalWaveEkgFooter(
                taglineFirst = "Your Health,",
                taglineSecond = "Our Priority",
                showTagline = false
            )
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
