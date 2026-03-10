package com.yourapp.moneyonred.screens.auth

import android.app.DatePickerDialog
import android.widget.DatePicker
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yourapp.moneyonred.screens.AmberWarm
import com.yourapp.moneyonred.screens.TealAccent
import com.yourapp.moneyonred.screens.TextDark
import com.yourapp.moneyonred.screens.TextGray
import com.yourapp.moneyonred.screens.YellowBright
import com.yourapp.moneyonred.screens.YellowLight
import com.yourapp.moneyonred.screens.YellowPale
import com.yourapp.moneyonred.viewmodel.AuthViewModel
import java.util.Calendar

private val steps = listOf("บัญชี", "ข้อมูล", "ที่อยู่")

// ── Local form state ──────────────────────────────────────
data class RegisterFormState(
    val email: String           = "",
    val password: String        = "",
    val confirmPassword: String = "",
    val fullname: String        = "",
    val phone: String           = "",
    val dob: String             = "",
    val addressProvince: String = "",
    val addressDetail: String   = ""
)

// ── Helper Composables ────────────────────────────────────

@Composable
private fun StepTitle(title: String, icon: ImageVector) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(bottom = 12.dp)
    ) {
        Icon(icon, null, tint = YellowBright, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextDark)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RegField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    leadingIcon: ImageVector? = null,
    isPassword: Boolean = false,
    showPassword: Boolean = false,
    onTogglePassword: (() -> Unit)? = null,
    isError: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 13.sp) },
        placeholder = { Text(placeholder, fontSize = 13.sp, color = Color(0xFFBBBBBB)) },
        leadingIcon = leadingIcon?.let { { Icon(it, null, tint = TealAccent, modifier = Modifier.size(20.dp)) } },
        trailingIcon = if (isPassword && onTogglePassword != null) {
            {
                IconButton(onClick = onTogglePassword) {
                    Icon(
                        if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        null, tint = TextGray
                    )
                }
            }
        } else null,
        visualTransformation = if (isPassword && !showPassword) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = if (isPassword) KeyboardOptions(keyboardType = KeyboardType.Password) else KeyboardOptions(keyboardType = keyboardType),
        isError = isError,
        singleLine = true,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = TealAccent,
            unfocusedBorderColor = Color(0xFFDDDDDD),
            errorBorderColor = Color(0xFFE53935)
        )
    )
}

@Composable
private fun PasswordStrengthBar(password: String) {
    val strength = when {
        password.length >= 10 && password.any { it.isUpperCase() } && password.any { it.isDigit() } -> 3
        password.length >= 8  -> 2
        password.length >= 6  -> 1
        else -> 0
    }
    val (color, label) = when (strength) {
        3    -> Color(0xFF4CAF50) to "แข็งแกร่ง"
        2    -> Color(0xFFFF9800) to "ปานกลาง"
        1    -> Color(0xFFF44336) to "อ่อนแอ"
        else -> Color(0xFFDDDDDD) to ""
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(start = 4.dp, bottom = 4.dp)
    ) {
        repeat(3) { i ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .padding(end = if (i < 2) 4.dp else 0.dp)
                    .background(if (i < strength) color else Color(0xFFEEEEEE), RoundedCornerShape(2.dp))
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(label, fontSize = 11.sp, color = color, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 12.sp, color = TextGray)
        Text(value.ifBlank { "-" }, fontSize = 12.sp, color = TextDark, fontWeight = FontWeight.SemiBold)
    }
}

// ── Main RegisterScreen ───────────────────────────────────

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun RegisterScreen(
    authVm: AuthViewModel = viewModel(),
    onOtpSetupReq: () -> Unit = {},
    onBack: () -> Unit = {}
) {
    val authState  by authVm.uiState.collectAsStateWithLifecycle()
    var form       by remember { mutableStateOf(RegisterFormState()) }
    var currentStep         by remember { mutableStateOf(0) }
    var showPassword        by remember { mutableStateOf(false) }
    var showConfirmPassword by remember { mutableStateOf(false) }
    val isPreview  = LocalInspectionMode.current
    val context    = if (!isPreview) LocalContext.current else null
    val calendar   = Calendar.getInstance()

    val datePickerDialog = if (!isPreview && context != null) {
        remember {
            DatePickerDialog(context, { _: DatePicker, year: Int, month: Int, day: Int ->
                val thaiMonths = listOf("มกราคม","กุมภาพันธ์","มีนาคม","เมษายน",
                    "พฤษภาคม","มิถุนายน","กรกฎาคม","สิงหาคม",
                    "กันยายน","ตุลาคม","พฤศจิกายน","ธันวาคม")
                form = form.copy(dob = "$day/${thaiMonths[month]}/$year")
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
        }
    } else null

    fun isStepValid(): Boolean = when (currentStep) {
        0 -> form.email.isNotBlank() && form.email.contains("@")
                && form.password.length >= 6
                && form.password == form.confirmPassword
        1 -> form.fullname.isNotBlank() && form.phone.length == 10
        2 -> true
        else -> false
    }

    Box(modifier = Modifier.fillMaxSize()
        .background(Brush.verticalGradient(listOf(YellowPale, YellowLight, AmberWarm)))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            // Header
            Column(modifier = Modifier.fillMaxWidth()
                .padding(horizontal = 24.dp).padding(top = 56.dp, bottom = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(modifier = Modifier.size(64.dp).shadow(8.dp, CircleShape).clip(CircleShape).background(
                    YellowBright
                ),
                    contentAlignment = Alignment.Center) { Text("💰", fontSize = 28.sp) }
                Spacer(Modifier.height(12.dp))
                Text("MONEYONRED", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = TextDark, letterSpacing = 2.sp)
                Text("สร้างบัญชีใหม่", fontSize = 13.sp, color = TextGray)
            }

            // Step indicator
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
                horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
            ) {
                steps.forEachIndexed { index, label ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(
                            when { index < currentStep -> Color(0xFF4CAF50); index == currentStep -> YellowBright; else -> Color(0xFFDDDDDD) }
                        ), contentAlignment = Alignment.Center) {
                            if (index < currentStep) Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                            else Text("${index + 1}", fontSize = 13.sp, fontWeight = FontWeight.Bold,
                                color = if (index == currentStep) TextDark else Color(0xFFAAAAAA))
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(label, fontSize = 10.sp,
                            color = if (index <= currentStep) TextDark else Color(0xFFAAAAAA),
                            fontWeight = if (index == currentStep) FontWeight.Bold else FontWeight.Normal)
                    }
                    if (index < steps.size - 1)
                        Box(modifier = Modifier.weight(1f).height(2.dp).padding(horizontal = 4.dp)
                            .background(if (index < currentStep) Color(0xFF4CAF50) else Color(0xFFDDDDDD), RoundedCornerShape(1.dp)))
                }
            }

            Spacer(Modifier.height(20.dp))

            // Form Card
            Card(modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 16.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 24.dp)
                ) {
                    // Error banner
                    AnimatedVisibility(visible = authState.errorMessage != null) {
                        Card(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Error, null, tint = Color(0xFFE53935), modifier = Modifier.size(18.dp))
                                Text(authState.errorMessage ?: "", fontSize = 13.sp, color = Color(0xFFE53935))
                            }
                        }
                    }

                    // STEP 0: บัญชี
                    AnimatedVisibility(visible = currentStep == 0,
                        enter = fadeIn() + slideInHorizontally(), exit = fadeOut() + slideOutHorizontally()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            StepTitle("ข้อมูลเข้าสู่ระบบ", Icons.Default.Lock)
                            RegField("อีเมล", form.email, { form = form.copy(email = it); authVm.clearError() },
                                "example@email.com", KeyboardType.Email, Icons.Default.Email,
                                isError = form.email.isNotBlank() && !form.email.contains("@"))
                            RegField("รหัสผ่าน (อย่างน้อย 6 ตัวอักษร)", form.password, { form = form.copy(password = it) },
                                "••••••••", KeyboardType.Password, Icons.Default.Lock,
                                isPassword = true, showPassword = showPassword, onTogglePassword = { showPassword = !showPassword },
                                isError = form.password.isNotBlank() && form.password.length < 6)
                            if (form.password.isNotBlank()) PasswordStrengthBar(form.password)
                            RegField("ยืนยันรหัสผ่าน", form.confirmPassword, { form = form.copy(confirmPassword = it) },
                                "••••••••", KeyboardType.Password, Icons.Default.LockOpen,
                                isPassword = true, showPassword = showConfirmPassword, onTogglePassword = { showConfirmPassword = !showConfirmPassword },
                                isError = form.confirmPassword.isNotBlank() && form.password != form.confirmPassword)
                            if (form.confirmPassword.isNotBlank() && form.password != form.confirmPassword)
                                Text("รหัสผ่านไม่ตรงกัน", fontSize = 11.sp, color = Color(0xFFE53935), modifier = Modifier.padding(start = 4.dp))
                        }
                    }

                    // STEP 1: ข้อมูลส่วนตัว
                    AnimatedVisibility(visible = currentStep == 1,
                        enter = fadeIn() + slideInHorizontally { it }, exit = fadeOut() + slideOutHorizontally { -it }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            StepTitle("ข้อมูลส่วนตัว", Icons.Default.Person)
                            RegField("ชื่อ-นามสกุล", form.fullname, { form = form.copy(fullname = it) }, "นายสมพง คงคา", leadingIcon = Icons.Default.Badge)
                            val isPhoneError = form.phone.isNotBlank() && form.phone.length != 10
                            RegField("เบอร์โทรศัพท์", form.phone,
                                { if (it.length <= 10) form = form.copy(phone = it.filter { c -> c.isDigit() }) },
                                "08x-xxx-xxxx", KeyboardType.Phone, Icons.Default.Phone,
                                isError = isPhoneError)
                            if (isPhoneError) {
                                Text("กรุณากรอกเบอร์โทรศัพท์ให้ครบ 10 หลัก", fontSize = 11.sp, color = Color(0xFFE53935), modifier = Modifier.padding(start = 4.dp))
                            }
                            Box(modifier = Modifier.padding(vertical = 6.dp)) {
                                RegField("วัน/เดือน/ปีเกิด", form.dob, {}, "01/มกราคม/2000", leadingIcon = Icons.Default.CalendarMonth)
                                Box(modifier = Modifier.matchParentSize().clip(RoundedCornerShape(14.dp))
                                    .clickable(enabled = !isPreview) { datePickerDialog?.show() })
                            }
                        }
                    }

                    // STEP 2: ที่อยู่
                    AnimatedVisibility(visible = currentStep == 2,
                        enter = fadeIn() + slideInHorizontally { it }, exit = fadeOut() + slideOutHorizontally { -it }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            StepTitle("ที่อยู่", Icons.Default.Home)
                            RegField("จังหวัด/อำเภอ/ตำบล/รหัสไปรษณีย์", form.addressProvince,
                                { form = form.copy(addressProvince = it) }, "ตำบล, อำเภอ, จังหวัด, รหัสไปรษณีย์", leadingIcon = Icons.Default.LocationOn)
                            RegField("เลขที่/หมู่/ซอย/ถนน", form.addressDetail,
                                { form = form.copy(addressDetail = it) }, "เลขที่, หมู่, ซอย, ถนน", leadingIcon = Icons.Default.MapsHomeWork)
                            Spacer(Modifier.height(8.dp))
                            Card(modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDE7)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("สรุปข้อมูล", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextDark)
                                    SummaryRow("อีเมล",    form.email)
                                    SummaryRow("ชื่อ",     form.fullname)
                                    SummaryRow("โทรศัพท์", form.phone)
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(28.dp))

                    // Navigation Buttons
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (currentStep > 0) {
                            OutlinedButton(onClick = { currentStep-- },
                                modifier = Modifier.weight(1f).height(52.dp),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.5.dp, TealAccent)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = TealAccent, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("ย้อนกลับ", color = TealAccent, fontWeight = FontWeight.SemiBold)
                            }
                        } else {
                            OutlinedButton(onClick = onBack,
                                modifier = Modifier.weight(1f).height(52.dp),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.5.dp, Color.Gray)
                            ) {
                                Text("ยกเลิก", color = Color.Gray)
                            }
                        }

                        Button(
                            onClick = {
                                if (currentStep < steps.size - 1) currentStep++
                                else authVm.register(
                                    email    = form.email,
                                    password = form.password,
                                    fullname = form.fullname,
                                    phone    = form.phone,
                                    dob      = form.dob,
                                    address  = "${form.addressProvince} ${form.addressDetail}".trim(),
                                    onSuccess = { /* Navigation handled by isLoggedIn state */ }
                                )
                            },
                            enabled = isStepValid() && !authState.isLoading,
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = YellowBright, disabledContainerColor = Color(0xFFEEEEEE))
                        ) {
                            if (authState.isLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = TextDark, strokeWidth = 2.dp)
                            } else {
                                Text(if (currentStep < steps.size - 1) "ถัดไป" else "สมัครบัญชี",
                                    fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDark
                                )
                                Spacer(Modifier.width(6.dp))
                                Icon(if (currentStep < steps.size - 1) Icons.AutoMirrored.Filled.ArrowForward else Icons.Default.Check,
                                    null, tint = TextDark, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
