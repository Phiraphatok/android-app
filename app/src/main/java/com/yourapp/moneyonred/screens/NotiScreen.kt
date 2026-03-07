package com.yourapp.moneyonred.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yourapp.moneyonred.ui.theme.MONEYONREDTheme
import com.yourapp.moneyonred.viewmodel.AuthViewModel
import com.yourapp.moneyonred.viewmodel.HomeViewModel
import com.yourapp.moneyonred.viewmodel.NotiType
import com.yourapp.moneyonred.viewmodel.TransferNotification

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotiScreen(
    authVm: AuthViewModel = viewModel(),
    homeVm: HomeViewModel = viewModel()           // ✅ รับ HomeViewModel สำหรับ notifications
) {
    val authState by authVm.uiState.collectAsStateWithLifecycle()
    val homeState by homeVm.uiState.collectAsStateWithLifecycle()
    val isLoggedIn = authState.isLoggedIn

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("การแจ้งเตือน", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color(0xFFFFD600))
            )
        }
    ) { paddingValues ->
        if (!isLoggedIn) {
            // ✅ ไม่มีปุ่ม Demo/Sign In แล้ว — บอกแค่ว่าให้ไปล็อคอินที่ Profile
            Box(
                modifier = Modifier.fillMaxSize().padding(paddingValues).background(Color(0xFFF5F5F5)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Notifications, null, tint = Color(0xFFCCCCCC), modifier = Modifier.size(64.dp))
                    Spacer(Modifier.height(16.dp))
                    Text("กรุณาเข้าสู่ระบบเพื่อดูการแจ้งเตือน", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF888888))
                    Spacer(Modifier.height(8.dp))
                    Text("ไปที่แท็บ Profile เพื่อเข้าสู่ระบบ", fontSize = 13.sp, color = Color(0xFFAAAAAA))
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(paddingValues).background(Color(0xFFF5F5F5)),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                if (homeState.notifications.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                            Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Notifications, null, tint = Color(0xFFCCCCCC), modifier = Modifier.size(56.dp))
                                Spacer(Modifier.height(12.dp))
                                Text("ยังไม่มีการแจ้งเตือน", color = Color(0xFFAAAAAA), fontSize = 15.sp)
                            }
                        }
                    }
                } else {
                    items(homeState.notifications) { noti -> SmartNotiCard(noti) }
                }
            }
        }
    }
}

data class NotificationItem(
    val title: String, val message: String, val time: String,
    val icon: ImageVector, val iconColor: Color
)

@Composable
fun NotificationCard(noti: NotificationItem) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(modifier = Modifier.size(48.dp), shape = CircleShape, color = noti.iconColor.copy(alpha = 0.15f)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(noti.icon, null, tint = noti.iconColor, modifier = Modifier.size(24.dp))
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(noti.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.Black)
                    Text(noti.time, fontSize = 12.sp, color = Color.Gray)
                }
                Spacer(Modifier.height(4.dp))
                Text(noti.message, fontSize = 14.sp, color = Color.DarkGray, lineHeight = 20.sp)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NotiScreenPreview() {
    MONEYONREDTheme { NotiScreen() }
}

// ✅ Transfer notification card — แสดงการย้ายเงินจริง
@Composable
fun TransferNotiCard(noti: TransferNotification) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(modifier = Modifier.size(48.dp), shape = CircleShape, color = Color(0xFF2196F3).copy(alpha = 0.15f)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.SwapHoriz, null, tint = Color(0xFF2196F3), modifier = Modifier.size(24.dp))
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("ย้ายเงินสำเร็จ", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(noti.time, fontSize = 12.sp, color = Color.Gray)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "ย้าย ฿%,.2f จาก ${noti.fromName} → ${noti.toName}".format(noti.amount),
                    fontSize = 13.sp, color = Color.DarkGray, lineHeight = 18.sp
                )
            }
        }
    }
}

// ✅ Smart card — แยกแสดงตาม type
@Composable
fun SmartNotiCard(noti: TransferNotification) {
    when (noti.type) {
        NotiType.TOPUP    -> TopUpNotiCard(noti)
        NotiType.WITHDRAW -> WithdrawNotiCard(noti)
        NotiType.TRANSFER -> TransferNotiCard(noti)
    }
}

@Composable
fun TopUpNotiCard(noti: TransferNotification) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(modifier = Modifier.size(48.dp), shape = CircleShape, color = Color(0xFFE8F5E9)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.AddCard, null, tint = Color(0xFF2E7D32), modifier = Modifier.size(24.dp))
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("เติมเงินสำเร็จ", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(noti.time, fontSize = 12.sp, color = Color.Gray)
                }
                Spacer(Modifier.height(4.dp))
                Text("เติมเงิน ฿%,.2f เข้า ${noti.toName}".format(noti.amount),
                    fontSize = 13.sp, color = Color.DarkGray)
            }
        }
    }
}

@Composable
fun WithdrawNotiCard(noti: TransferNotification) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(modifier = Modifier.size(48.dp), shape = CircleShape, color = Color(0xFFFFEBEE)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.AccountBalance, null, tint = Color(0xFFC62828), modifier = Modifier.size(24.dp))
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("ถอนเงินสำเร็จ", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(noti.time, fontSize = 12.sp, color = Color.Gray)
                }
                Spacer(Modifier.height(4.dp))
                Text("ถอน ฿%,.2f จาก ${noti.fromName}".format(noti.amount),
                    fontSize = 13.sp, color = Color.DarkGray)
            }
        }
    }
}
