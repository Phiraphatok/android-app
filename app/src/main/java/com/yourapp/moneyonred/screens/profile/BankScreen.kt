package com.yourapp.moneyonred.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yourapp.moneyonred.ui.theme.MONEYONREDTheme
import com.yourapp.moneyonred.viewmodel.AuthViewModel
import com.yourapp.moneyonred.viewmodel.HomeViewModel

@Composable
fun BankScreen(
    modifier: Modifier = Modifier,
    vm: HomeViewModel = viewModel(),
    authVm: AuthViewModel = viewModel(),
    onNavigateToTransfer: () -> Unit = {}
) {
    val uiState    by vm.uiState.collectAsStateWithLifecycle()
    val authState  by authVm.uiState.collectAsStateWithLifecycle()
    val isLoggedIn = authState.isLoggedIn

    var showTopUpDialog        by remember { mutableStateOf(false) }
    var showConfirmationDialog by remember { mutableStateOf(false) }
    var showLoginWarning       by remember { mutableStateOf(false) }
    var amount                 by remember { mutableStateOf("") }

    Surface(modifier = Modifier.fillMaxSize(), color = Color.White) {
        Column(
            modifier = modifier.fillMaxSize().background(
                Brush.verticalGradient(listOf(Color.White, Color(0xFFFFF9C4)))
            )
        ) {
            BankHeader()
            Spacer(Modifier.height(40.dp))
            BalanceCard(totalBalance = uiState.totalBalance)
            Spacer(Modifier.height(40.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                BankActionButton(Icons.Default.AddCircleOutline, "เติมเงิน",
                    Modifier.clickable { if (isLoggedIn) showTopUpDialog = true else showLoginWarning = true })
                BankActionButton(Icons.Default.AccountBalance, "ถอนเงิน",
                    Modifier.clickable { if (isLoggedIn) onNavigateToTransfer() else showLoginWarning = true })
            }
        }

        // ── เติมเงิน: กรอกจำนวน ────────────────────────────
        if (showTopUpDialog) {
            AlertDialog(
                onDismissRequest = { showTopUpDialog = false },
                title = { Text("เติมเงิน", fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Text("กรุณากรอกจำนวนเงินที่ต้องการเติม")
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = amount,
                            onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' } },
                            label = { Text("จำนวนเงิน (บาท)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        if (amount.isNotEmpty() && (amount.toDoubleOrNull() ?: 0.0) > 0) {
                            showTopUpDialog = false
                            showConfirmationDialog = true
                        }
                    }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD600))) {
                        Text("ถัดไป", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = { TextButton(onClick = { showTopUpDialog = false; amount = "" }) { Text("ยกเลิก") } }
            )
        }

        // ── ยืนยันเติมเงิน → อัปเดต Cashbox ทันที ─────────
        if (showConfirmationDialog) {
            AlertDialog(
                onDismissRequest = { showConfirmationDialog = false },
                title = { Text("ยืนยันการเติมเงิน", fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Text("คุณต้องการเติมเงินจำนวน")
                        Spacer(Modifier.height(4.dp))
                        Text("฿ $amount", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFFFD600))
                        Spacer(Modifier.height(4.dp))
                        Text("เข้า Cashbox ใช่หรือไม่?")
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            // ✅ เติมเงินเข้า Cashbox โดยตรง
                            val addAmount = amount.toDoubleOrNull() ?: 0.0
                            if (addAmount > 0) vm.topUpCashbox(addAmount)
                            showConfirmationDialog = false
                            amount = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD600))
                    ) { Text("ยืนยัน", color = Color.Black, fontWeight = FontWeight.Bold) }
                },
                dismissButton = {
                    TextButton(onClick = { showConfirmationDialog = false }) { Text("แก้ไข") }
                }
            )
        }

        if (showLoginWarning) {
            AlertDialog(
                onDismissRequest = { showLoginWarning = false },
                title = { Text("แจ้งเตือน", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                text  = { Text("กรุณาเข้าสู่ระบบก่อนทำรายการ", fontSize = 16.sp) },
                confirmButton = {
                    Button(onClick = { showLoginWarning = false },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4)),
                        shape  = RoundedCornerShape(20.dp)
                    ) { Text("ตกลง", color = Color.White) }
                },
                dismissButton = { TextButton(onClick = { showLoginWarning = false }) { Text("ปิด") } }
            )
        }
    }
}

@Composable
fun BankHeader() {
    Row(modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("MONEYONRED", fontSize = 24.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun BalanceCard(totalBalance: String = "0.00") {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(140.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFD600)),
        shape  = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
            Text("ยอดเงินรวมทั้งหมด", color = Color.Black, fontSize = 14.sp)
            Spacer(Modifier.height(8.dp))
            Text("฿ $totalBalance", color = Color.Black, fontSize = 32.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun BankActionButton(icon: ImageVector, label: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(shape = RoundedCornerShape(16.dp), color = Color.White,
            shadowElevation = 2.dp, modifier = Modifier.size(80.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = label, tint = Color.Black, modifier = Modifier.size(40.dp))
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(label, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Preview(showBackground = true)
@Composable
fun BankScreenPreview() {
    MONEYONREDTheme { BalanceCard(totalBalance = "3,550,619.00") }
}
