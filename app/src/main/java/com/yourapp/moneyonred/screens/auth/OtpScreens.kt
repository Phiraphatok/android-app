package com.yourapp.moneyonred.screens.auth

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

// OTP Screens are currently disabled in this version of the app.

@Composable
fun OtpSetupScreen(onSuccess: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("OTP Setup is disabled")
    }
}

@Composable
fun OtpVerifyScreen(onSuccess: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("OTP Verify is disabled")
    }
}
