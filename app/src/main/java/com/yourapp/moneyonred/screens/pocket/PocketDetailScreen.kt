package com.yourapp.moneyonred.screens.pocket

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yourapp.moneyonred.screens.TealAccent
import com.yourapp.moneyonred.screens.TextDark
import com.yourapp.moneyonred.screens.YellowBright
import com.yourapp.moneyonred.viewmodel.HomeViewModel
import com.yourapp.moneyonred.viewmodel.PocketItemUi
import com.yourapp.moneyonred.viewmodel.TransferNotification

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PocketDetailScreen(
    pocketId: String,
    vm: HomeViewModel = viewModel(),
    onBack: () -> Unit = {},
    onNavigateToWithdraw: (String) -> Unit = {}  // ✅ ส่ง pocketId ไปหน้าถอนเงิน
) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val allPockets = listOf(
        PocketItemUi("cashbox", "Cashbox", uiState.cashboxAmount, "💰", YellowBright)
    ) + uiState.myPockets + uiState.sharedPockets

    // ถ้าเป็น cashbox ให้ใช้ชื่อจาก uiState.cashboxName (รองรับ rename)
    val rawPocket = allPockets.find { it.id == pocketId } ?: return
    val isCashbox = pocketId == "cashbox"
    val pocket = if (isCashbox) rawPocket.copy(name = uiState.cashboxName) else rawPocket

    // ประวัติเฉพาะ pocket นี้
    // ✅ filter ด้วย id ไม่ใช่ชื่อ → ไม่หายเมื่อเปลี่ยนชื่อ
    val myHistory = uiState.notifications.filter {
        it.fromId == pocketId || it.toId == pocketId
    }

    var showMenuDialog    by remember { mutableStateOf(false) }
    var showRenameDialog  by remember { mutableStateOf(false) }
    var showDeleteDialog  by remember { mutableStateOf(false) }
    var newName           by remember { mutableStateOf(pocket.name) }
    var showWithdrawSuccess by remember { mutableStateOf(false) }
    var lastWithdrawAmount  by remember { mutableStateOf(0.0) }

    // ── Rename Dialog ─────────────────────────────────────
    if (showRenameDialog) {
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("แก้ไขชื่อ Cloud Pocket", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("ชื่อ Cloud Pocket") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newName.isNotBlank()) {
                            if (isCashbox) vm.renameCashbox(newName)
                            else vm.renamePocket(pocketId, newName)
                            showRenameDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TealAccent)
                ) { Text("บันทึก", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) { Text("ยกเลิก") }
            }
        )
    }

    // ── Delete Confirm Dialog ─────────────────────────────
    if (showDeleteDialog) {
        Dialog(onDismissRequest = { showDeleteDialog = false }) {
            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.DeleteOutline, null, tint = Color(0xFFAAAAAA), modifier = Modifier.size(52.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("ต้องการลบ Cloud Pocket นี้?", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "บันทึกรายการใน Cloud Pocket นี้ จะยังคงอยู่ในคลัง Cloud Pocket ของคุณ",
                        fontSize = 13.sp, color = Color(0xFF888888),
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                    Spacer(Modifier.height(24.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        TextButton(
                            onClick = { showDeleteDialog = false },
                            modifier = Modifier.weight(1f)
                        ) { Text("ไว้ทีหลัง", color = Color(0xFF888888), fontWeight = FontWeight.SemiBold) }
                        Button(
                            onClick = { vm.deletePocket(pocketId); showDeleteDialog = false; onBack() },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = TealAccent)
                        ) { Text("ลบ", color = Color.White, fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    }

    // ── Settings Menu Dialog ──────────────────────────────
    if (showMenuDialog) {
        Dialog(onDismissRequest = { showMenuDialog = false }) {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    // Header: ชื่อ pocket
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(modifier = Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(pocket.bgColor),
                            contentAlignment = Alignment.Center
                        ) { Text(pocket.emoji, fontSize = 24.sp) }
                        Column {
                            Text("ชื่อ Cloud Pocket", fontSize = 11.sp, color = Color(0xFF888888))
                            Text(pocket.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        Spacer(Modifier.weight(1f))
                        IconButton(onClick = { showMenuDialog = false; showRenameDialog = true }) {
                            Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(
                                TealAccent
                            ),
                                contentAlignment = Alignment.Center
                            ) { Icon(Icons.Default.Edit, null, tint = Color.White, modifier = Modifier.size(18.dp)) }
                        }
                    }
                    HorizontalDivider(color = Color(0xFFF0F0F0))

                    // ลบ (ซ่อนสำหรับ Cashbox)
                    if (!isCashbox) {
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .clickable { showMenuDialog = false; showDeleteDialog = true }
                                .padding(horizontal = 20.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Icon(Icons.Default.Delete, null, tint = Color(0xFFE53935), modifier = Modifier.size(22.dp))
                            Text("ลบ Cloud Pocket นี้", fontSize = 15.sp, color = Color(0xFFE53935), fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }

    // ── Main Screen ───────────────────────────────────────
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(pocket.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(pocket.amount, fontSize = 13.sp, color = Color(0xFF555555))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = TextDark)
                    }
                },
                actions = {
                    IconButton(onClick = { showMenuDialog = true }) {
                        Icon(Icons.Default.MoreVert, null, tint = TextDark)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = pocket.bgColor)
            )
        },
        containerColor = Color(0xFFF5F5F5),
        bottomBar = {
            Surface(shadowElevation = 8.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { onNavigateToWithdraw(pocketId) },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(25.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                    ) {
                        Text("ถอนเงิน", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }
    ) { padding ->
        if (myHistory.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.SwapHoriz, null, tint = Color(0xFFCCCCCC), modifier = Modifier.size(56.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("ยังไม่มีประวัติการโอนเงิน", color = Color(0xFFAAAAAA), fontSize = 15.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(myHistory) { noti ->
                    TransferHistoryCard(noti, pocket.id)
                }
            }
        }
    }
}

// ── รายการโอนเงิน ─────────────────────────────────────────
@Composable
fun TransferHistoryCard(noti: TransferNotification, currentPocketId: String) {
    val isIncoming = noti.toId == currentPocketId
    val amountColor = if (isIncoming) Color(0xFF2E7D32) else Color(0xFFC62828)
    val amountText  = if (isIncoming) "+฿%,.2f".format(noti.amount) else "-฿%,.2f".format(noti.amount)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.size(36.dp).clip(CircleShape)
                        .background(if (isIncoming) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.SwapHoriz, null,
                            tint = if (isIncoming) Color(0xFF2E7D32) else Color(0xFFC62828),
                            modifier = Modifier.size(20.dp))
                    }
                    Column {
                        Text(
                            if (isIncoming) "ย้ายเงินเข้า" else "ย้ายเงินออก",
                            fontWeight = FontWeight.Bold, fontSize = 14.sp
                        )
                        Text(noti.time, fontSize = 11.sp, color = Color(0xFF888888))
                    }
                }
                Text(amountText, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = amountColor)
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = Color(0xFFF0F0F0))
            Spacer(Modifier.height(10.dp))

            // จาก → ถึง
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("จาก:", fontSize = 11.sp, color = Color(0xFF888888))
                    Text(noti.fromName, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("Cloud Pocket", fontSize = 10.sp, color = Color(0xFFAAAAAA))
                }
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = TealAccent, modifier = Modifier.size(20.dp))
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                    Text("ถึง:", fontSize = 11.sp, color = Color(0xFF888888))
                    Text(noti.toName, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("Cloud Pocket", fontSize = 10.sp, color = Color(0xFFAAAAAA))
                }
            }
        }
    }
}
