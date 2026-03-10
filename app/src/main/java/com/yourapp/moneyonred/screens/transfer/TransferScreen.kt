package com.yourapp.moneyonred.screens.transfer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yourapp.moneyonred.ui.theme.MONEYONREDTheme
import com.yourapp.moneyonred.viewmodel.HomeViewModel
import com.yourapp.moneyonred.viewmodel.PocketItemUi

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransferScreen(
    vm: HomeViewModel = viewModel(),
    initialPocketId: String? = null,   // ✅ pre-select pocket จาก PocketDetail
    onNavigateBack: () -> Unit = {}
) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    var showWithdrawSuccess by remember { mutableStateOf(false) }
    var lastWithdrawAmount  by remember { mutableStateOf(0.0) }
    var lastWithdrawPocket  by remember { mutableStateOf("") }

    // ✅ Success popup
    if (showWithdrawSuccess) {
        Dialog(onDismissRequest = { showWithdrawSuccess = false; onNavigateBack() }) {
            Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.size(64.dp).clip(CircleShape).background(Color(0xFFE8F5E9)),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Default.Check, null, tint = Color(0xFFE53935), modifier = Modifier.size(36.dp)) }
                    Spacer(Modifier.height(16.dp))
                    Text("ถอนเงินสำเร็จ", fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("฿%,.2f".format(lastWithdrawAmount), fontWeight = FontWeight.ExtraBold, fontSize = 32.sp, color = Color(0xFFE53935))
                    Spacer(Modifier.height(8.dp))
                    Text("จาก $lastWithdrawPocket", fontSize = 14.sp, color = Color.Gray)
                    Spacer(Modifier.height(24.dp))
                    Button(onClick = { showWithdrawSuccess = false; onNavigateBack() },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD600))
                    ) { Text("ตกลง", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
                }
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("ถอนเงิน", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color(0xFFFFD600))
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF5F5F5))
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // ✅ เหลือแค่ส่วนถอนเงินบัญชี Moneyonred
            val cashboxPocket = PocketItemUi(
                id = "cashbox",
                name = uiState.cashboxName,
                amount = uiState.cashboxAmount,
                emoji = "💰",
                bgColor = Color(0xFFFFF8E1)
            )
            WithdrawSection(
                pockets         = listOf(cashboxPocket) + uiState.myPockets + uiState.sharedPockets,
                initialPocketId = initialPocketId,
                onWithdraw      = { pocketId, amount, note, pocketName ->
                    vm.withdrawFromPocket(pocketId, amount, note)
                    lastWithdrawAmount = amount
                    lastWithdrawPocket = pocketName
                    showWithdrawSuccess = true
                }
            )
        }
    }
}

// ── ถอนเงินออกจาก pocket ──────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WithdrawSection(
    pockets: List<PocketItemUi>,
    initialPocketId: String? = null,
    onWithdraw: (pocketId: String, amount: Double, note: String, pocketName: String) -> Unit
) {
    var expandedPocket     by remember { mutableStateOf(false) }
    var selectedPocket     by remember {
        mutableStateOf(
            if (initialPocketId != null) pockets.find { it.id == initialPocketId } ?: pockets.firstOrNull()
            else pockets.firstOrNull()
        )
    }
    var amount             by remember { mutableStateOf("") }
    var note               by remember { mutableStateOf("") }
    var showConfirmDialog  by remember { mutableStateOf(false) }
    var errorMsg           by remember { mutableStateOf<String?>(null) }

    // อัปเดต selectedPocket ถ้า pockets เปลี่ยน
    LaunchedEffect(pockets) {
        if (selectedPocket == null && pockets.isNotEmpty()) selectedPocket = pockets.first()
    }

    // ── Confirm Dialog ────────────────────────────────────
    if (showConfirmDialog && selectedPocket != null) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("ยืนยันการถอนเงิน", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("ถอนเงินจาก: ${selectedPocket!!.name}")
                    Text("จำนวน: ฿ $amount", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFFE53935))
                    if (note.isNotBlank()) Text("Note: $note", fontSize = 13.sp, color = Color.Gray)
                    Spacer(Modifier.height(4.dp))
                    Text("เงินจะถูกหักออกจาก pocket และออกจากแอป", fontSize = 12.sp, color = Color.Gray)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onWithdraw(selectedPocket!!.id, amount.toDouble(), note, selectedPocket!!.name)
                        showConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("ยืนยันถอนเงิน", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) { Text("แก้ไข") }
            }
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {

            Text("ถอนเงินบัญชี Moneyonred", fontWeight = FontWeight.Bold, fontSize = 17.sp)

            // ── เลือก Pocket ─────────────────────────────
            if (pockets.isEmpty()) {
                Text("ไม่มี Cloud Pocket", color = Color.Gray, fontSize = 14.sp)
            } else {
                ExposedDropdownMenuBox(
                    expanded = expandedPocket,
                    onExpandedChange = { expandedPocket = !expandedPocket }
                ) {
                    OutlinedTextField(
                        value = selectedPocket?.let { "${it.emoji} ${it.name}  (${it.amount})" } ?: "เลือก pocket",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("เลือก Cloud Pocket ที่จะถอน") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedPocket) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = expandedPocket,
                        onDismissRequest = { expandedPocket = false }
                    ) {
                        pockets.forEach { pocket ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text("${pocket.emoji} ${pocket.name}", fontWeight = FontWeight.SemiBold)
                                        Text(pocket.amount, fontSize = 12.sp, color = Color.Gray)
                                    }
                                },
                                onClick = { selectedPocket = pocket; expandedPocket = false }
                            )
                        }
                    }
                }
            }

            // ── จำนวนเงิน ─────────────────────────────────
            val availBalance = selectedPocket?.amount
                ?.replace(",","")?.replace(" บาท","")?.replace("บาท","")
                ?.trim()?.toDoubleOrNull() ?: 0.0

            OutlinedTextField(
                value = amount,
                onValueChange = { input ->
                    val filtered = input.filter { c -> c.isDigit() || c == '.' }
                    val parsed = filtered.toDoubleOrNull()
                    if (selectedPocket != null && parsed != null && parsed > availBalance) {
                        amount   = "%.2f".format(availBalance)
                        errorMsg = "สูงสุด ฿%,.2f (ยอดทั้งหมดใน ${selectedPocket!!.name})".format(availBalance)
                    } else {
                        amount   = filtered
                        errorMsg = null
                    }
                },
                label = { Text("จำนวนเงินที่ต้องการถอน (บาท)") },
                placeholder = {
                    if (selectedPocket != null)
                        Text("สูงสุด ฿%,.2f".format(availBalance), color = Color(0xFFBBBBBB))
                    else
                        Text("0.00", color = Color(0xFFBBBBBB))
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = errorMsg != null,
                supportingText = {
                    if (errorMsg != null) {
                        Text(errorMsg!!, color = Color(0xFFE53935))
                    } else if (selectedPocket != null) {
                        Text("ยอดใน ${selectedPocket!!.name}: ฿%,.2f".format(availBalance), color = Color.Gray)
                    }
                },
                trailingIcon = {
                    if (selectedPocket != null) {
                        TextButton(onClick = {
                            amount   = "%.2f".format(availBalance)
                            errorMsg = null
                        }) {
                            Text("MAX", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF9A825))
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                leadingIcon = { Text("฿", fontWeight = FontWeight.Bold, color = Color(0xFF888888), modifier = Modifier.padding(start = 12.dp)) }
            )

            // ── Note ──────────────────────────────────────
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (ไม่บังคับ)") },
                placeholder = { Text("เช่น ค่าอาหาร, ค่าน้ำมัน", color = Color(0xFFBBBBBB)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                minLines = 2,
                maxLines = 3
            )

            // ── ปุ่มตรวจสอบข้อมูล ────────────────────────
            Button(
                onClick = {
                    val amt = amount.toDoubleOrNull()
                    val avail = selectedPocket?.amount
                        ?.replace(",","")?.replace(" บาท","")?.replace("บาท","")
                        ?.toDoubleOrNull() ?: 0.0
                    when {
                        selectedPocket == null -> errorMsg = "กรุณาเลือก Cloud Pocket"
                        amt == null || amt <= 0 -> errorMsg = "กรุณากรอกจำนวนเงินที่ถูกต้อง"
                        amt > avail -> errorMsg = "ยอดเงินใน pocket ไม่เพียงพอ (มี ฿%,.2f)".format(avail)
                        else -> showConfirmDialog = true
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD600)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("ตรวจสอบข้อมูล", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TransferScreenPreview() {
    MONEYONREDTheme { TransferScreen() }
}
