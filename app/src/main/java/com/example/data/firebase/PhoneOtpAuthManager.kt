package com.example.data.firebase

import android.app.Activity
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.FirebaseException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

private const val PHONE_AUTH_TAG = "PhoneOtpAuth"

object PhoneOtpAuthHelper {
    val supportedCountryCodes = listOf("+91", "+1", "+44", "+971")

    /**
     * Normalizes user-entered mobile input + selected country code into strict E.164 format.
     * Returns null when the phone number is invalid.
     */
    fun normalizeToE164(countryCode: String, rawMobile: String): String? {
        val trimmed = rawMobile.trim()
        if (trimmed.isEmpty()) return null
        if (trimmed.startsWith("+")) {
            val digits = trimmed.drop(1).filter { it.isDigit() }
            return if (digits.length in 10..15) "+$digits" else null
        }
        val ccDigits = countryCode.filter { it.isDigit() }.ifBlank { "91" }
        val localDigits = trimmed.filter { it.isDigit() }.trimStart('0')
        return if (localDigits.length in 7..12) "+$ccDigits$localDigits" else null
    }

    fun isValidOtp(otp: String): Boolean {
        val clean = otp.trim()
        return clean.length == 6 && clean.all { it.isDigit() }
    }

    fun maskPhone(e164: String): String {
        if (e164.length <= 6) return e164
        return e164.take(4) + " •••• " + e164.takeLast(4)
    }

    fun startPhoneVerification(
        activity: Activity,
        e164Phone: String,
        scope: CoroutineScope,
        forceResendingToken: PhoneAuthProvider.ForceResendingToken? = null,
        onCodeSent: (verificationId: String, resendToken: PhoneAuthProvider.ForceResendingToken) -> Unit,
        onAutoVerified: () -> Unit,
        onError: (String) -> Unit
    ) {
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                scope.launch {
                    try {
                        Firebase.auth.signInWithCredential(credential).await()
                        onAutoVerified()
                    } catch (e: Exception) {
                        Log.e(PHONE_AUTH_TAG, "Auto phone sign-in failed", e)
                        onError(friendlyPhoneError(e))
                    }
                }
            }

            override fun onVerificationFailed(e: FirebaseException) {
                Log.w(PHONE_AUTH_TAG, "Phone verification failed: ${e.message}", e)
                onError(friendlyPhoneError(e))
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                onCodeSent(verificationId, token)
            }
        }

        try {
            val builder = PhoneAuthOptions.newBuilder(Firebase.auth)
                .setPhoneNumber(e164Phone)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(activity)
                .setCallbacks(callbacks)
            if (forceResendingToken != null) {
                builder.setForceResendingToken(forceResendingToken)
            }
            PhoneAuthProvider.verifyPhoneNumber(builder.build())
        } catch (e: Exception) {
            Log.e(PHONE_AUTH_TAG, "Unable to initiate phone OTP", e)
            onError(friendlyPhoneError(e))
        }
    }

    fun verifyOtpCode(
        verificationId: String,
        smsCode: String,
        scope: CoroutineScope,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (!isValidOtp(smsCode)) {
            onError("Please enter a valid 6-digit OTP code.")
            return
        }
        scope.launch {
            try {
                val credential = PhoneAuthProvider.getCredential(verificationId, smsCode.trim())
                val result = Firebase.auth.signInWithCredential(credential).await()
                if (result.user != null) {
                    onSuccess()
                } else {
                    onError("Could not complete OTP login. Please try again.")
                }
            } catch (e: Exception) {
                Log.w(PHONE_AUTH_TAG, "OTP verification failed", e)
                onError(friendlyPhoneError(e))
            }
        }
    }

    fun friendlyPhoneError(e: Exception): String {
        val raw = e.localizedMessage.orEmpty()
        return when {
            raw.contains("OPERATION_NOT_ALLOWED", ignoreCase = true) ||
                raw.contains("not enabled", ignoreCase = true) ->
                "Phone OTP is not yet enabled in Firebase Console. Enable Authentication → Sign-in method → Phone (or use Google Sign-In below)."
            raw.contains("INVALID_VERIFICATION_CODE", ignoreCase = true) ->
                "Incorrect OTP code. Please check the 6-digit SMS code and try again."
            raw.contains("SESSION_EXPIRED", ignoreCase = true) ->
                "OTP expired. Please tap Resend OTP for a fresh code."
            raw.contains("TOO_MANY_REQUESTS", ignoreCase = true) ->
                "Too many OTP attempts. Please wait a minute or add a Test Phone Number in Firebase Console."
            raw.contains("BILLING_NOT_ENABLED", ignoreCase = true) ->
                "Real SMS requires Blaze plan or Test Phone Numbers in Firebase Console → Authentication → Phone → Phone numbers for testing."
            else -> raw.ifBlank { "OTP verification failed. Please check your mobile number and try again." }
        }
    }
}
