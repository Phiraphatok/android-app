package com.yourapp.moneyonred.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.yourapp.moneyonred.viewmodel.AuthViewModel

@Composable
fun ProfileScreen(
    authVm: AuthViewModel = viewModel(),
    onLogout: () -> Unit = {}
) {
    val authState   by authVm.uiState.collectAsStateWithLifecycle()
    val user        = authState.currentUser
    val context     = LocalContext.current

    var showLogoutDialog  by remember { mutableStateOf(false) }
    var showEditDialog    by remember { mutableStateOf(false) }
    var photoUri          by remember { mutableStateOf(authVm.getPhotoUri()) }

    // ── Image picker ─────────────────────────────────────
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            // ✅ ขอสิทธิ์ persistent permission
            context.contentResolver.takePersistableUriPermission(
                it, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
            val uriString = it.toString()
            photoUri = uriString
            authVm.updatePhotoUri(uriString)
        }
    }

    // ── Logout Dialog ─────────────────────────────────────
    if (showLogoutDialog) {
        Dialog(onDismissRequest = { showLogoutDialog = false }) {
            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(modifier = Modifier.padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.size(56.dp).clip(CircleShape).background(Color(0xFFFFEBEE)),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.AutoMirrored.Filled.ExitToApp, null, tint = Color(0xFFE53935), modifier = Modifier.size(30.dp)) }
                    Spacer(Modifier.height(14.dp))
                    Text("ออกจากระบบ?", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("คุณต้องการออกจากระบบใช่หรือไม่?", fontSize = 14.sp, color = Color(0xFF888888),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    Spacer(Modifier.height(24.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        TextButton(onClick = { showLogoutDialog = false }, modifier = Modifier.weight(1f)) {
                            Text("ไว้ทีหลัง", color = Color(0xFF888888), fontWeight = FontWeight.SemiBold)
                        }
                        Button(onClick = { authVm.logout(onLogout) }, modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                        ) { Text("ออกจากระบบ", color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1) }
                    }
                }
            }
        }
    }

    // ── Edit Profile Dialog ───────────────────────────────
    if (showEditDialog) {
        EditProfileDialog(
            initialFullname = user?.fullname ?: "",
            initialPhone    = user?.phone    ?: "",
            initialDob      = user?.dob      ?: "",
            initialAddress  = user?.address  ?: "",
            onDismiss = { showEditDialog = false },
            onSave    = { fullname, phone, dob, address ->
                authVm.updateProfile(fullname, phone, dob, address) { showEditDialog = false }
            }
        )
    }

    // ── Main Screen ───────────────────────────────────────
    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFFFFDE7)) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(32.dp))

            // ── Avatar + เปลี่ยนรูป ───────────────────────
            Box(contentAlignment = Alignment.BottomEnd) {
                if (photoUri.isNotBlank()) {
                    AsyncImage(
                        model = Uri.parse(photoUri),
                        contentDescription = "Profile Photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(96.dp).clip(CircleShape)
                            .border(3.dp, Color(0xFFFFD600), CircleShape)
                    )
                } else {
                    Box(modifier = Modifier.size(96.dp).clip(CircleShape).background(Color(0xFFFFD600)),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Default.Person, null, tint = Color(0xFF4A3000), modifier = Modifier.size(52.dp)) }
                }
                // ปุ่มเปลี่ยนรูป
                Box(modifier = Modifier.size(30.dp).clip(CircleShape)
                    .background(Color(0xFF1A1A1A))
                    .clickable { imagePicker.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Default.CameraAlt, null, tint = Color.White, modifier = Modifier.size(16.dp)) }
            }

            Spacer(Modifier.height(16.dp))

            Text(user?.fullname ?: sessionName(authVm), fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(user?.email ?: authVm.getEmail(), fontSize = 14.sp, color = Color(0xFF888888))

            Spacer(Modifier.height(24.dp))

            // ── ข้อมูล ────────────────────────────────────
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    ProfileInfoRow("โทรศัพท์", user?.phone?.ifBlank { "-" }    ?: "-", Icons.Default.Phone)
                    ProfileInfoRow("วันเกิด",  user?.dob?.ifBlank { "-" }      ?: "-", Icons.Default.Cake)
                    ProfileInfoRow("ที่อยู่",  user?.address?.ifBlank { "-" }  ?: "-", Icons.Default.Home)
                }
            }

            Spacer(Modifier.height(16.dp))

            // ── ปุ่มแก้ไขข้อมูล ──────────────────────────
            OutlinedButton(
                onClick = { showEditDialog = true },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(25.dp),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFFFFD600))
            ) {
                Icon(Icons.Default.Edit, null, tint = Color(0xFF1A1A1A), modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("แก้ไขข้อมูลส่วนตัว", fontWeight = FontWeight.Bold, color = Color(0xFF1A1A1A))
            }

            Spacer(Modifier.weight(1f))
            Spacer(Modifier.height(24.dp))

            // ── ออกจากระบบ ────────────────────────────────
            Button(
                onClick = { showLogoutDialog = true },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Filled.ExitToApp, null, tint = Color.White, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("ออกจากระบบ", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

// ── helper: ดึงชื่อจาก SessionManager ถ้า currentUser ยังไม่ load
@Composable
private fun sessionName(authVm: AuthViewModel): String {
    val state by authVm.uiState.collectAsStateWithLifecycle()
    return state.currentUser?.fullname ?: "ผู้ใช้งาน"
}

private fun AuthViewModel.getEmail(): String {
    return uiState.value.currentUser?.email ?: ""
}

// ── Edit Dialog ───────────────────────────────────────────
@Composable
fun EditProfileDialog(
    initialFullname: String,
    initialPhone: String,
    initialDob: String,
    initialAddress: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    var fullname by remember { mutableStateOf(initialFullname) }
    var phone    by remember { mutableStateOf(initialPhone) }
    var dob      by remember { mutableStateOf(initialDob) }
    var address  by remember { mutableStateOf(initialAddress) }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(24.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("แก้ไขข้อมูลส่วนตัว", fontWeight = FontWeight.Bold, fontSize = 18.sp)

                OutlinedTextField(value = fullname, onValueChange = { fullname = it },
                    label = { Text("ชื่อ-นามสกุล") }, modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp), singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Person, null) })

                OutlinedTextField(value = phone, onValueChange = { phone = it },
                    label = { Text("โทรศัพท์") }, modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp), singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone),
                    leadingIcon = { Icon(Icons.Default.Phone, null) })

                OutlinedTextField(value = dob, onValueChange = { dob = it },
                    label = { Text("วันเกิด (DD/MM/YYYY)") }, modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp), singleLine = true,
                    placeholder = { Text("เช่น 01/01/2000", color = Color(0xFFBBBBBB)) },
                    leadingIcon = { Icon(Icons.Default.Cake, null) })

                OutlinedTextField(value = address, onValueChange = { address = it },
                    label = { Text("ที่อยู่") }, modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp), minLines = 2, maxLines = 3,
                    leadingIcon = { Icon(Icons.Default.Home, null) })

                Spacer(Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("ยกเลิก", color = Color(0xFF888888))
                    }
                    Button(onClick = { onSave(fullname, phone, dob, address) },
                        modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD600))
                    ) { Text("บันทึก", color = Color.Black, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
private fun ProfileInfoRow(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Color(0xFFFFD600), modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, fontSize = 11.sp, color = Color(0xFF888888))
            Text(value, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1A1A1A))
        }
    }
}
