package com.yourapp.moneyonred.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yourapp.moneyonred.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    authVm: AuthViewModel = viewModel(),
    onLogin: () -> Unit,
    onRegister: () -> Unit
) {
    val authState by authVm.uiState.collectAsStateWithLifecycle()
    var email        by remember { mutableStateOf("") }
    var password     by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF2F2F2))
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("MONEYONRED", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold,
            color = YellowBright, letterSpacing = 2.sp)

        Spacer(Modifier.height(48.dp))

        // Error banner
        if (authState.errorMessage != null) {
            Card(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(authState.errorMessage ?: "",
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    fontSize = 13.sp, color = Color(0xFFE53935))
            }
        }

        // Email
        Text("อีเมล", modifier = Modifier.fillMaxWidth(), fontSize = 14.sp, color = Color(0xFF1A1A1A))
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = email,
            onValueChange = { email = it; authVm.clearError() },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(8.dp), singleLine = true,
            leadingIcon = { Icon(Icons.Default.Email, null, tint = Color(0xFF888888), modifier = Modifier.size(20.dp)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = Color(0xFFCCCCCC), focusedBorderColor = YellowBright,
                unfocusedContainerColor = Color.White, focusedContainerColor = Color.White
            )
        )

        Spacer(Modifier.height(20.dp))

        // Password + ลูกตา
        Text("รหัสผ่าน", modifier = Modifier.fillMaxWidth(), fontSize = 14.sp, color = Color(0xFF1A1A1A))
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it; authVm.clearError() },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(8.dp), singleLine = true,
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            leadingIcon  = { Icon(Icons.Default.Lock, null, tint = Color(0xFF888888), modifier = Modifier.size(20.dp)) },
            trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                    Icon(if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = if (showPassword) "ซ่อน" else "แสดง",
                        tint = Color(0xFF888888), modifier = Modifier.size(22.dp))
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = Color(0xFFCCCCCC), focusedBorderColor = YellowBright,
                unfocusedContainerColor = Color.White, focusedContainerColor = Color.White
            )
        )

        Spacer(Modifier.height(28.dp))

        // Login Button
        Button(
            onClick = { authVm.login(email, password, onSuccess = onLogin) },
            enabled = !authState.isLoading && email.isNotBlank() && password.isNotBlank(),
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(26.dp),
            colors = ButtonDefaults.buttonColors(containerColor = YellowBright)
        ) {
            if (authState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = YellowBright, strokeWidth = 2.dp)
            } else {
                Text("ลงชื่อเข้าใช้", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A1A))
            }
        }

        Spacer(Modifier.height(20.dp))
        Text("ยังไม่มีบัญชีใช่ไหม?", fontSize = 14.sp, color = Color(0xFF1565C0),
            modifier = Modifier.clickable { onRegister() })
        Spacer(Modifier.height(8.dp))
        Text("ลืมรหัสผ่าน", fontSize = 14.sp, color = Color(0xFF1565C0), modifier = Modifier.clickable { })
    }
}

@Preview(showBackground = true, device = "id:pixel_5")
@Composable
fun LoginScreenPreview() {
    LoginScreen(onLogin = {}, onRegister = {})
}
