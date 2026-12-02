package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.firebase.GoogleSignInButton
import com.example.data.firebase.PhoneOtpAuthHelper
import com.example.ui.components.MediCare3DAmbientShell
import com.example.ui.components.MediCareCard
import com.example.ui.components.StatusPill
import com.example.ui.components.hero3DShimmerGlow
import com.example.ui.theme.*
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.delay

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
                onAuthSuccess()
            },
            onError = { err ->
                isVerifyingOtp = false
                authError = err
            }
        )
    }

    MediCare3DAmbientShell(
        primaryGlow = MediAqua,
        secondaryGlow = MediInfo
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
    ) {
        // Hero Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(236.dp)
                .hero3DShimmerGlow(shimmerColor = Color.White, glowAccent = MediAqua)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_healthcare_1795682686498),
                contentDescription = "MediCare Hospital Suite",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                MediTealDark.copy(alpha = 0.94f),
                                MediTeal.copy(alpha = 0.82f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_medicare_logo_1795682684632),
                        contentDescription = "MediCare Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "MediCare HMS",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Smart OPD Queue & 4-Panel Cloud HMS",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                StatusPill(
                    text = "Instant Mobile OTP Login • Live OPD Queue",
                    containerColor = Color.White.copy(alpha = 0.20f),
                    contentColor = Color.White
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .align(Alignment.CenterHorizontally)
                .offset(y = (-22).dp)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Primary Card: Instant Mobile Number + OTP Login
            MediCareCard(contentPadding = PaddingValues(22.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (verificationId == null) "Mobile Number OTP Login" else "Enter 6-Digit OTP",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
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
                    Surface(
                        color = MediTealSoft,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (verificationId == null) Icons.Filled.PhoneAndroid else Icons.Filled.Sms,
                                contentDescription = null,
                                tint = MediTealDark,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (verificationId == null) {
                    // Country code chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(PhoneOtpAuthHelper.supportedCountryCodes) { code ->
                            FilterChip(
                                selected = selectedCountryCode == code,
                                onClick = { selectedCountryCode = code },
                                label = { Text(code, fontWeight = FontWeight.SemiBold) },
                                modifier = Modifier.testTag("otp_cc_$code")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = mobileInput,
                        onValueChange = { raw ->
                            val filtered = raw.filter { it.isDigit() || it == '+' || it == ' ' }.take(15)
                            mobileInput = filtered
                            authError = null
                        },
                        label = { Text("Mobile Number") },
                        placeholder = { Text("98765 43210") },
                        prefix = {
                            if (!mobileInput.trim().startsWith("+")) {
                                Text(
                                    "$selectedCountryCode ",
                                    fontWeight = FontWeight.Bold,
                                    color = MediTealDark
                                )
                            }
                        },
                        leadingIcon = { Icon(Icons.Outlined.Call, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("otp_mobile_input")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { requestOtp(isResend = false) },
                        enabled = !isSendingOtp,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MediTeal),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("otp_send_button")
                    ) {
                        if (isSendingOtp) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Sending OTP…", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Filled.SendToMobile, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Send OTP", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    // Step 2: 6-digit OTP verification
                    OutlinedTextField(
                        value = otpInput,
                        onValueChange = { raw ->
                            otpInput = raw.filter { it.isDigit() }.take(6)
                            authError = null
                        },
                        label = { Text("6-Digit OTP Code") },
                        placeholder = { Text("• • • • • •") },
                        leadingIcon = { Icon(Icons.Outlined.Password, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("otp_code_input")
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { verifyEnteredOtp() },
                        enabled = !isVerifyingOtp,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MediTeal),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("otp_verify_button")
                    ) {
                        if (isVerifyingOtp) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Verifying OTP…", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Filled.VerifiedUser, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Verify & Continue", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                    }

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
                    HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        text = "  OR ADMIN / STAFF GOOGLE LOGIN  ",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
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

            // Highlight the 4 Cloud-Synced Portals
            MediCareCard(contentPadding = PaddingValues(18.dp)) {
                Text(
                    text = "Included Cloud-Synced Hospital Panels",
                    style = MaterialTheme.typography.titleSmall,
                    color = MediTeal,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(12.dp))
                listOf(
                    Triple(Icons.Filled.Person, "Patient Portal", "Upfront OPD Queue, Smart Search, WhatsApp/SMS Token Alerts"),
                    Triple(Icons.Filled.MedicalServices, "Doctor EMR Panel", "Live Queue, Tap-Patient Full Clinical Sheet & E-Prescriptions"),
                    Triple(Icons.Filled.HealthAndSafety, "Nurse & Staff Panel", "Ward Beds, Vitals Entry, Medication MAR & Duty Shifts"),
                    Triple(Icons.Filled.AdminPanelSettings, "Admin ERP Console", "Alert Channel Controls (WhatsApp/SMS), Feature Matrix & ERP")
                ).forEach { (icon, title, desc) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MediTealSoft,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(icon, null, tint = MediTeal, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(title, style = MaterialTheme.typography.titleSmall)
                            Text(
                                desc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
