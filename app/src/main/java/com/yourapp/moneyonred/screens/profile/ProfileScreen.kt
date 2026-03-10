package com.yourapp.moneyonred.screens.profile

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
    var showDeleteDialog  by remember { mutableStateOf(false) }
    var showEditDialog    by remember { mutableStateOf(false) }
    var photoUri          by remember { mutableStateOf(authVm.getPhotoUri()) }

    // ── Image picker ─────────────────────────────────────
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            try {
                context.contentResolver.takePersistableUriPermission(
                    it, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: Exception) {}
            val uriString = it.toString()
            photoUri = uriString
            authVm.updatePhotoUri(uriString)
        }
    }

    // ── Logout Dialog ─────────────────────────────────────
    if (showLogoutDialog) {
        ConfirmActionDialog(
            title = "ออกจากระบบ?",
            message = "คุณต้องการออกจากระบบใช่หรือไม่?",
            icon = Icons.AutoMirrored.Filled.ExitToApp,
            iconColor = Color(0xFFE53935),
            onDismiss = { showLogoutDialog = false },
            onConfirm = { 
                showLogoutDialog = false
                authVm.logout(onLogout) 
            }
        )
    }

    // ── Delete Account Dialog ─────────────────────────────
    if (showDeleteDialog) {
        ConfirmActionDialog(
            title = "ลบบัญชีผู้ใช้?",
            message = "การลบบัญชีจะทำให้ข้อมูลทั้งหมดของคุณถูกลบถาวรและไม่สามารถกู้คืนได้ คุณแน่ใจหรือไม่?",
            icon = Icons.Default.DeleteForever,
            iconColor = Color(0xFFE53935),
            confirmText = "ลบบัญชีถาวร",
            onDismiss = { showDeleteDialog = false },
            onConfirm = { 
                showDeleteDialog = false
                authVm.deleteAccount(onLogout) 
            }
        )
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
            },
            onDeleteAccount = { 
                showEditDialog = false
                showDeleteDialog = true 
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

            // ── Avatar ───────────────────────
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
                Box(modifier = Modifier.size(30.dp).clip(CircleShape).background(Color(0xFF1A1A1A)).clickable { imagePicker.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Default.CameraAlt, null, tint = Color.White, modifier = Modifier.size(16.dp)) }
            }

            Spacer(Modifier.height(16.dp))
            Text(user?.fullname ?: "ผู้ใช้งาน", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(user?.email ?: "", fontSize = 14.sp, color = Color.Gray)

            Spacer(Modifier.height(24.dp))

            // Error banner
            AnimatedVisibility(visible = authState.errorMessage != null) {
                Card(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(authState.errorMessage ?: "",
                        modifier = Modifier.padding(12.dp),
                        fontSize = 13.sp, color = Color(0xFFE53935), textAlign = TextAlign.Center)
                }
            }

            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    ProfileInfoRow("โทรศัพท์", user?.phone?.ifBlank { "-" } ?: "-", Icons.Default.Phone)
                    ProfileInfoRow("วันเกิด", user?.dob?.ifBlank { "-" } ?: "-", Icons.Default.Cake)
                    ProfileInfoRow("ที่อยู่", user?.address?.ifBlank { "-" } ?: "-", Icons.Default.Home)
                }
            }

            Spacer(Modifier.height(16.dp))

            OutlinedButton(
                onClick = { 
                    authVm.clearError()
                    showEditDialog = true 
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(25.dp),
                border = BorderStroke(1.5.dp, Color(0xFFFFD600))
            ) {
                Icon(Icons.Default.Edit, null, tint = Color(0xFF1A1A1A), modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("แก้ไขข้อมูลส่วนตัว", fontWeight = FontWeight.Bold, color = Color(0xFF1A1A1A))
            }

            Spacer(Modifier.weight(1f))
            
            // ── Account Actions ──────────────────────────────
            Button(
                onClick = { 
                    authVm.clearError()
                    showLogoutDialog = true 
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
            ) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, null, tint = Color.White, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("ออกจากระบบ", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            
            TextButton(
                onClick = { 
                    authVm.clearError()
                    showDeleteDialog = true 
                },
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text("ลบบัญชีผู้ใช้", color = Color.Gray, fontSize = 14.sp)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
    
    // Loading overlay
    if (authState.isLoading) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.3f)), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color(0xFFFFD600))
        }
    }
}

@Composable
fun EditProfileDialog(
    initialFullname: String,
    initialPhone: String,
    initialDob: String,
    initialAddress: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit,
    onDeleteAccount: () -> Unit
) {
    var fullname by remember { mutableStateOf(initialFullname) }
    var phone    by remember { mutableStateOf(initialPhone) }
    var dob      by remember { mutableStateOf(initialDob) }
    var address  by remember { mutableStateOf(initialAddress) }
    var showConfirmSave by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(modifier = Modifier.padding(24.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("แก้ไขข้อมูลส่วนตัว", fontWeight = FontWeight.Bold, fontSize = 18.sp)

                OutlinedTextField(value = fullname, onValueChange = { fullname = it }, label = { Text("ชื่อ-นามสกุล") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("โทรศัพท์") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                OutlinedTextField(value = dob, onValueChange = { dob = it }, label = { Text("วันเกิด (DD/MM/YYYY)") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("ที่อยู่") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), minLines = 2)

                Spacer(Modifier.height(8.dp))

                Button(onClick = { showConfirmSave = true }, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD600))) {
                    Text("บันทึก", color = Color.Black, fontWeight = FontWeight.Bold)
                }
                
                TextButton(onClick = onDeleteAccount, modifier = Modifier.fillMaxWidth()) {
                    Text("ลบบัญชีผู้ใช้", color = Color(0xFFE53935), fontSize = 14.sp)
                }
                
                TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                    Text("ยกเลิก", color = Color.Gray)
                }
            }
        }
    }

    if (showConfirmSave) {
        AlertDialog(
            onDismissRequest = { showConfirmSave = false },
            title = { Text("ยืนยันการแก้ไข") },
            text = { Text("คุณต้องการบันทึกการเปลี่ยนแปลงใช่หรือไม่?") },
            confirmButton = {
                Button(onClick = { showConfirmSave = false; onSave(fullname, phone, dob, address) }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD600))) {
                    Text("ยืนยัน", color = Color.Black)
                }
            },
            dismissButton = { TextButton(onClick = { showConfirmSave = false }) { Text("ยกเลิก") } }
        )
    }
}

@Composable
fun ConfirmActionDialog(
    title: String,
    message: String,
    icon: ImageVector,
    iconColor: Color,
    confirmText: String = "ยืนยัน",
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(modifier = Modifier.padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = Modifier.size(56.dp).clip(CircleShape).background(iconColor.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = iconColor, modifier = Modifier.size(30.dp))
                }
                Spacer(Modifier.height(14.dp))
                Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(Modifier.height(8.dp))
                Text(message, fontSize = 14.sp, color = Color.Gray, textAlign = TextAlign.Center)
                Spacer(Modifier.height(24.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("ยกเลิก", color = Color.Gray) }
                    Button(onClick = onConfirm, modifier = Modifier.weight(1f), shape = RoundedCornerShape(50.dp), colors = ButtonDefaults.buttonColors(containerColor = iconColor)) {
                        Text(confirmText, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileInfoRow(label: String, value: String, icon: ImageVector) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Color(0xFFFFD600), modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Column {
            Text(label, fontSize = 11.sp, color = Color.Gray)
            Text(value, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
