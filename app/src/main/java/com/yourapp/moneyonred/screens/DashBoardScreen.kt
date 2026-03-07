package com.yourapp.moneyonred.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yourapp.moneyonred.ui.theme.MONEYONREDTheme
import com.yourapp.moneyonred.viewmodel.AuthUiState
import com.yourapp.moneyonred.viewmodel.AuthViewModel
import com.yourapp.moneyonred.viewmodel.HomeUiState
import com.yourapp.moneyonred.viewmodel.HomeViewModel
import com.yourapp.moneyonred.viewmodel.NotiType

@Composable
fun DashBoardScreen(
    authVm: AuthViewModel = viewModel(),
    homeVm: HomeViewModel = viewModel()
) {
    val authState by authVm.uiState.collectAsStateWithLifecycle()
    val homeState by homeVm.uiState.collectAsStateWithLifecycle()
    DashBoardScreenContent(authState = authState, homeState = homeState)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashBoardScreenContent(
    authState: AuthUiState,
    homeState: HomeUiState
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Financial Report", fontWeight = FontWeight.Bold) },
                // ✅ ลบลูกศรย้อนกลับออก
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color(0xFFFFFDE7))
            )
        },
        containerColor = Color(0xFFFFFDE7)
    ) { paddingValues ->
        if (!authState.isLoggedIn) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                Text("กรุณาเข้าสู่ระบบเพื่อดูสรุปค่าใช้จ่าย", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            }
        } else {
            DashboardContent(paddingValues, homeState)
        }
    }
}

@Composable
fun DashboardContent(
    paddingValues: PaddingValues,
    homeState: HomeUiState
) {
    // ✅ คำนวณจาก notifications จริง
    val transactions = homeState.notifications
    val totalIncome   = transactions.filter { it.type == NotiType.TOPUP  }.sumOf { it.amount }
    val totalWithdraw = transactions.filter { it.type == NotiType.WITHDRAW }.sumOf { it.amount }
    val totalTransfer = transactions.filter { it.type == NotiType.TRANSFER }.sumOf { it.amount }
    val totalBalance  = homeState.totalBalance.replace(",","").toDoubleOrNull() ?: 0.0

    // pocket breakdown
    val allPockets = homeState.myPockets + homeState.sharedPockets
    val topPockets = allPockets.sortedByDescending {
        it.amount.replace(",","").replace(" บาท","").replace("บาท","").trim().toDoubleOrNull() ?: 0.0
    }.take(5)

    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier.fillMaxSize().padding(paddingValues)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(8.dp))

        // ── ยอดรวม card ──────────────────────────────────
        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFD600))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("ยอดเงินรวมทั้งหมด", fontSize = 13.sp, color = Color(0xFF5A4000))
                Spacer(Modifier.height(4.dp))
                Text("฿ %,.2f".format(totalBalance), fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1A1A1A))
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    SummaryChip("เติมเงิน", "+฿%,.0f".format(totalIncome), Color(0xFF2E7D32))
                    SummaryChip("ถอนออก",  "-฿%,.0f".format(totalWithdraw), Color(0xFFC62828))
                    SummaryChip("โอน",      "฿%,.0f".format(totalTransfer), Color(0xFF1565C0))
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // ── Donut chart — สัดส่วน pocket ────────────────
        if (allPockets.isNotEmpty()) {
            val pocketTotal = allPockets.sumOf {
                it.amount.replace(",","").replace(" บาท","").replace("บาท","").toDoubleOrNull() ?: 0.0
            }
            Box(modifier = Modifier.size(200.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(180.dp)) {
                    val strokeWidth = 28.dp.toPx()
                    var startAngle  = -90f
                    val colors = listOf(Color(0xFFFFB300), Color(0xFF7C4DFF), Color(0xFFFF5252), Color(0xFF00BCD4), Color(0xFF4CAF50))
                    topPockets.forEachIndexed { i, pocket ->
                        val amt  = pocket.amount.replace(",","").replace(" บาท","").replace("บาท","").toDoubleOrNull() ?: 0.0
                        val sweep = if (pocketTotal > 0) (amt / pocketTotal * 340f).toFloat() else 0f
                        if (sweep > 0f) {
                            drawArc(color = colors[i % colors.size], startAngle = startAngle,
                                sweepAngle = sweep, useCenter = false,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
                            startAngle += sweep + 2f
                        }
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("฿%,.0f".format(pocketTotal), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    Text("ใน Pocket", fontSize = 10.sp, color = Color.Gray)
                }
            }

            Spacer(Modifier.height(16.dp))

            // ── Expense / Income Switcher ─────────────────
            Surface(
                modifier = Modifier.fillMaxWidth(0.9f).height(44.dp),
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFFF1F1F5)
            ) {
                Row {
                    TabButton("Pocket",   selectedTab == 0, { selectedTab = 0 }, Modifier.weight(1f))
                    TabButton("รายการ", selectedTab == 1, { selectedTab = 1 }, Modifier.weight(1f))
                }
            }

            Spacer(Modifier.height(16.dp))

            val dotColors = listOf(Color(0xFFFFB300), Color(0xFF7C4DFF), Color(0xFFFF5252), Color(0xFF00BCD4), Color(0xFF4CAF50))
            if (selectedTab == 0) {
                // Pocket breakdown
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    topPockets.forEachIndexed { i, pocket ->
                        val amt = pocket.amount.replace(",","").replace(" บาท","").replace("บาท","").toDoubleOrNull() ?: 0.0
                        val progress = if (pocketTotal > 0) (amt / pocketTotal).toFloat() else 0f
                        CategoryItem(
                            title    = "${pocket.emoji} ${pocket.name}",
                            amount   = "฿%,.0f".format(amt),
                            color    = dotColors[i % dotColors.size],
                            progress = progress,
                            isExpense = false
                        )
                    }
                }
            } else {
                // ประวัติรายการล่าสุด
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (transactions.isEmpty()) {
                        Text("ยังไม่มีรายการ", color = Color.Gray, fontSize = 14.sp,
                            modifier = Modifier.align(Alignment.CenterHorizontally).padding(24.dp))
                    } else {
                        transactions.take(10).forEach { noti ->
                            val (label, color) = when (noti.type) {
                                NotiType.TOPUP    -> "เติมเงิน" to Color(0xFF2E7D32)
                                NotiType.WITHDRAW -> "ถอนเงิน" to Color(0xFFC62828)
                                NotiType.TRANSFER -> "โอนเงิน" to Color(0xFF1565C0)
                            }
                            Card(modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(label, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = color)
                                        Text("${noti.fromName} → ${noti.toName}", fontSize = 11.sp, color = Color.Gray)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("฿%,.2f".format(noti.amount), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = color)
                                        Text(noti.time, fontSize = 10.sp, color = Color.Gray)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // ยังไม่มี pocket
            Box(modifier = Modifier.height(200.dp), contentAlignment = Alignment.Center) {
                Text("ยังไม่มีข้อมูล Cloud Pocket", color = Color.Gray, fontSize = 14.sp)
            }
        }

        Spacer(Modifier.height(32.dp))
    }
}

@Composable
fun SummaryChip(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 10.sp, color = Color(0xFF5A4000))
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
fun TabButton(text: String, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(onClick = onClick, modifier = modifier.fillMaxHeight(),
        shape = RoundedCornerShape(22.dp),
        color = if (isSelected) Color(0xFFFF5252) else Color.Transparent
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text, color = if (isSelected) Color.White else Color.Gray, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}

@Composable
fun CategoryItem(title: String, amount: String, color: Color, progress: Float, isExpense: Boolean = true) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = RoundedCornerShape(12.dp), color = Color.White, modifier = Modifier.height(32.dp)) {
                Row(modifier = Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).background(color, CircleShape))
                    Spacer(Modifier.width(8.dp))
                    Text(title, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
            Text(amount, color = if (isExpense) Color(0xFFFF5252) else Color(0xFF2E7D32),
                fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(7.dp),
            color = color,
            trackColor = Color(0xFFF1F1F5),
            strokeCap = StrokeCap.Round
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DashBoardScreenPreview() {
    MONEYONREDTheme {
        DashBoardScreenContent(authState = AuthUiState(isLoggedIn = true), homeState = HomeUiState())
    }
}
