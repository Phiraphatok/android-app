package com.yourapp.moneyonred.screens.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.yourapp.moneyonred.screens.AmberWarm
import com.yourapp.moneyonred.screens.BlackAll
import com.yourapp.moneyonred.screens.CardYellow
import com.yourapp.moneyonred.screens.pocket.CreatePocketScreen
import com.yourapp.moneyonred.screens.pocket.PocketDetailScreen
import com.yourapp.moneyonred.screens.SkyGradient
import com.yourapp.moneyonred.screens.TealAccent
import com.yourapp.moneyonred.screens.TextDark
import com.yourapp.moneyonred.screens.TextGray
import com.yourapp.moneyonred.screens.pocket.TransferConfirmDialog
import com.yourapp.moneyonred.screens.transfer.TransferDialog
import com.yourapp.moneyonred.screens.White80
import com.yourapp.moneyonred.screens.YellowBright
import com.yourapp.moneyonred.viewmodel.HomeViewModel
import com.yourapp.moneyonred.viewmodel.NotiType
import com.yourapp.moneyonred.viewmodel.PocketItemUi
import kotlin.math.roundToInt

// ── Palette ──────────────────────────────────────────────

data class NavItemData(val icon: ImageVector, val label: String, val index: Int)
enum class CardSize { SMALL, LARGE }

// ── Shared drag state ─────────────────────────────────────
class GlobalDragState {
    var draggingId   by mutableStateOf<String?>(null)
    var dragOffset   by mutableStateOf(Offset.Zero)
    var dragStartPos by mutableStateOf(Offset.Zero)
    var isDragging   by mutableStateOf(false)
    var hoveredId    by mutableStateOf<String?>(null)
    val cardBounds   = mutableMapOf<String, Pair<Offset, IntSize>>()

    fun startDrag(id: String, startPos: Offset) {
        draggingId = id; dragOffset = Offset.Zero
        dragStartPos = startPos; isDragging = true; hoveredId = null
    }
    fun updateDrag(delta: Offset) {
        dragOffset += delta
        val cur = dragStartPos + dragOffset
        hoveredId = cardBounds.entries.firstOrNull { (id, b) ->
            id != draggingId &&
            cur.x >= b.first.x && cur.x <= b.first.x + b.second.width &&
            cur.y >= b.first.y && cur.y <= b.first.y + b.second.height
        }?.key
    }
    fun endDrag(): Pair<String, String>? {
        val from = draggingId; val to = hoveredId
        isDragging = false; draggingId = null
        dragOffset = Offset.Zero; hoveredId = null
        return if (from != null && to != null) from to to else null
    }
}

// ─────────────────────────────────────────────────────────
// HomeScreen ไม่รับ nav params อีกต่อไป — Navbar อยู่ใน MainAppScreen
@Composable
fun HomeScreen(vm: HomeViewModel = viewModel(), userName: String = "", userPhotoUri: String = "") {
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    var showMenuDialog     by remember { mutableStateOf(false) }
    var showWithdrawFor      by remember { mutableStateOf<String?>(null) }
    var showWithdrawSuccess  by remember { mutableStateOf(false) }
    var lastWithdrawAmount   by remember { mutableStateOf(0.0) }
    var lastWithdrawPocket   by remember { mutableStateOf("") }
    var lastWithdrawEmoji    by remember { mutableStateOf("💰") }
    var isSharedSection    by remember { mutableStateOf(false) }
    var showCreateScreen   by remember { mutableStateOf(false) }
    var showTransferDialog by remember { mutableStateOf(false) }
    var transferFrom       by remember { mutableStateOf<String?>(null) }
    var transferTo         by remember { mutableStateOf<String?>(null) }
    var lastTransferAmount by remember { mutableStateOf<Double?>(null) }
    var lastTransferName   by remember { mutableStateOf("") }
    var showSuccessPopup   by remember { mutableStateOf(false) }
    var selectedPocketId   by remember { mutableStateOf<String?>(null) }
    val dragState          = remember { GlobalDragState() }
    val cardSize           = if (uiState.cardSizeIsLarge) CardSize.LARGE else CardSize.SMALL

    val cashboxPocket = remember(uiState.cashboxAmount, uiState.cashboxName) {
        PocketItemUi("cashbox", uiState.cashboxName, uiState.cashboxAmount, "💰", CardYellow)
    }
    val allPockets = remember(uiState.cashboxAmount, uiState.myPockets, uiState.sharedPockets) {
        listOf(cashboxPocket) + uiState.myPockets + uiState.sharedPockets
    }

    // Withdraw Dialog
    showWithdrawFor?.let { pid ->
        val allP = listOf(PocketItemUi("cashbox", uiState.cashboxName, uiState.cashboxAmount, "💰",
            CardYellow
        )) +
                   uiState.myPockets + uiState.sharedPockets
        val pocket = allP.find { it.id == pid }
        if (pocket != null) {
            WithdrawDialog(
                pocket    = pocket,
                onDismiss = { showWithdrawFor = null },
                onConfirm = { amount, note ->
                    vm.withdrawFromPocket(pid, amount, note)
                    lastWithdrawAmount = amount
                    lastWithdrawPocket = pocket.name
                    lastWithdrawEmoji  = pocket.emoji
                    showWithdrawFor    = null
                    showWithdrawSuccess = true
                }
            )
        }
    }

    // Transfer confirm dialog
    if (transferFrom != null && transferTo != null) {
        val fp = allPockets.find { it.id == transferFrom }
        val tp = allPockets.find { it.id == transferTo }
        if (fp != null && tp != null) {
            TransferConfirmDialog(
                fromPocket = fp, toPocket = tp,
                onDismiss = { transferFrom = null; transferTo = null },
                onConfirm = { amount ->
                    vm.transferFromAny(fp.id, tp.id, amount)
                    lastTransferAmount = amount
                    lastTransferName = tp.name
                    showSuccessPopup = true
                    transferFrom = null; transferTo = null
                }
            )
        }
    }

    if (showTransferDialog) {
        TransferDialog(
            pockets = allPockets,
            onDismiss = { showTransferDialog = false },
            onConfirm = { fromId, toId, amount -> vm.transferFromAny(fromId, toId, amount) }
        )
    }

    // Create pocket screen (full-screen overlay)
    if (showCreateScreen) {
        CreatePocketScreen(
            onBack = { showCreateScreen = false },
            onCreate = { item ->
                if (isSharedSection) {
                    // เพิ่มใน sharedPockets
                    vm.addSharedPocketWithData(item)
                } else {
                    vm.addMyPocketWithData(item)
                }
            }
        )
        return
    }

    // ✅ Pocket Detail Screen
    selectedPocketId?.let { pid ->
        PocketDetailScreen(
            pocketId = pid,
            vm = vm,
            onBack = { selectedPocketId = null },
            onNavigateToWithdraw = { pocketId ->
                // แสดง withdraw dialog inline
                showWithdrawFor = pocketId
                selectedPocketId = null
            }
        )
        return
    }

    // ✅ Transfer Success Popup
    // ✅ Withdraw Success Popup
    if (showWithdrawSuccess) {
        Dialog(onDismissRequest = { showWithdrawSuccess = false }) {
            Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.size(64.dp).clip(CircleShape).background(Color(0xFFE8F5E9)),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Default.Check, null, tint = Color(0xFF2E7D32), modifier = Modifier.size(36.dp)) }
                    Spacer(Modifier.height(16.dp))
                    Text("ถอนเงินสำเร็จ", fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = TextDark)
                    Spacer(Modifier.height(8.dp))
                    Text("฿%,.2f".format(lastWithdrawAmount), fontWeight = FontWeight.ExtraBold, fontSize = 32.sp, color = Color(0xFF43A047))
                    Spacer(Modifier.height(16.dp))
                    Box(modifier = Modifier.size(72.dp).clip(RoundedCornerShape(16.dp)).background(
                        AmberWarm
                    ),
                        contentAlignment = Alignment.Center
                    ) { Text(lastWithdrawEmoji, fontSize = 32.sp) }
                    Spacer(Modifier.height(8.dp))
                    Text(lastWithdrawPocket, fontSize = 14.sp, color = TextGray, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(24.dp))
                    Button(onClick = { showWithdrawSuccess = false }, modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = YellowBright)
                    ) { Text("ตกลง", color = TextDark, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
                }
            }
        }
    }

    // ✅ Transfer Success Popup
    if (showSuccessPopup && lastTransferAmount != null) {
        Dialog(onDismissRequest = { showSuccessPopup = false }) {
            Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.size(64.dp).clip(CircleShape).background(Color(0xFFE8F5E9)),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Default.Check, null, tint = Color(0xFF2E7D32), modifier = Modifier.size(36.dp)) }
                    Spacer(Modifier.height(16.dp))
                    Text("ย้ายเงินสำเร็จ", fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = TextDark)
                    Spacer(Modifier.height(8.dp))
                    Text("฿%,.2f".format(lastTransferAmount), fontWeight = FontWeight.ExtraBold, fontSize = 32.sp, color = TealAccent)
                    Spacer(Modifier.height(16.dp))
                    Box(modifier = Modifier.size(72.dp).clip(RoundedCornerShape(16.dp)).background(
                        AmberWarm
                    ),
                        contentAlignment = Alignment.Center
                    ) { Text("💰", fontSize = 32.sp) }
                    Spacer(Modifier.height(8.dp))
                    Text(lastTransferName, fontSize = 14.sp, color = TextGray, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(24.dp))
                    Button(onClick = { showSuccessPopup = false }, modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TealAccent)
                    ) { Text("ตกลง", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
                }
            }
        }
    }

    // Menu dialog
    if (showMenuDialog) {
        Dialog(onDismissRequest = { showMenuDialog = false }) {
            Card(
                shape  = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth(0.85f).shadow(8.dp, RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    MenuDialogRow(
                        icon    = Icons.Default.Add,
                        label   = "สร้าง Cloud Pocket",
                        onClick = { showMenuDialog = false; showCreateScreen = true }
                    )
                    HorizontalDivider(color = Color(0xFFF0F0F0), modifier = Modifier.padding(horizontal = 16.dp))
                    MenuDialogRow(
                        icon      = Icons.Default.GridView,
                        label     = "จัดลำดับ / ขนาดกล่อง",
                        sublabel  = if (uiState.cardSizeIsLarge) "สลับเป็น: กล่องเล็ก (3 คอลัมน์)"
                                    else "สลับเป็น: กล่องใหญ่ (2 คอลัมน์)",
                        onClick   = { vm.toggleCardSize(); showMenuDialog = false }
                    )
                }
            }
        }
    }

    // ── Main UI ───────────────────────────────────────────
    Box(modifier = Modifier.fillMaxSize().background(SkyGradient)) {
        Column(modifier = Modifier.fillMaxSize()) {

            // SCROLLABLE BODY (รวม HEADER ไว้ใน scroll เดียวกัน)
            Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(bottom = 8.dp)) {

                // HEADER (อยู่ใน scroll แล้ว — เลื่อนขึ้นได้)
                Column(modifier = Modifier.fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 52.dp, bottom = 12.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("MONEYONRED", fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, color = TextDark)
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // ✅ แสดงรูปโปรไฟล์จริง หรือ default icon
                                if (userPhotoUri.isNotBlank()) {
                                    AsyncImage(
                                        model = userPhotoUri,
                                        contentDescription = "Profile",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(32.dp).clip(CircleShape)
                                            .border(1.5.dp, YellowBright, CircleShape)
                                    )
                                } else {
                                    Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(Color(0xFFFF8A65)),
                                        contentAlignment = Alignment.Center
                                    ) { Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.size(20.dp)) }
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    userName.ifBlank { uiState.userName },
                                    fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark
                                )
                            }
                        }
                        Button(onClick = { showTransferDialog = true }, shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Icon(Icons.Default.SwapHoriz, null, tint = TextDark, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("ย้ายเงิน", fontSize = 13.sp, color = TextDark, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                DraggableCashboxCard(pocket = cashboxPocket, dragState = dragState,
                    onDrop = { f, t -> transferFrom = f; transferTo = t },
                    onCardClick = { selectedPocketId = "cashbox" })

                Spacer(Modifier.height(20.dp))
                SectionHeader("Cloud Pocket", "ของฉัน") { isSharedSection = false; showMenuDialog = true }
                SharedDragDropGrid(uiState.myPockets, cardSize, dragState, onCardClick = { selectedPocketId = it }) { f, t -> transferFrom = f; transferTo = t }

                Spacer(Modifier.height(20.dp))
                Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = White80),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("ยอดเงินในบัญชี", fontSize = 14.sp, color = TextDark, fontWeight = FontWeight.SemiBold)

                        // ✅ ย้ายมาขวา + ใหญ่ขึ้น
                        val totalTopUp = uiState.notifications
                            .filter { it.type == NotiType.TOPUP }
                            .sumOf { it.amount }
                        val totalWithdraw = uiState.notifications
                            .filter { it.type == NotiType.WITHDRAW }
                            .sumOf { it.amount }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatPill(Color(0xFF43A047), "เติม",  "%,.0f".format(totalTopUp),  large = true)
                            StatPill(Color(0xFFE53935), "ถอน",   "%,.0f".format(totalWithdraw), large = true)
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))
                SectionHeader("Cloud Pocket", "ร่วม") { showMenuDialog = true; isSharedSection = true }
                SharedDragDropGrid(uiState.sharedPockets, cardSize, dragState, onCardClick = { selectedPocketId = it }) { f, t -> transferFrom = f; transferTo = t }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

// ── Bottom Nav (Shared component ใช้ใน MainAppScreen) ────
@Composable
fun MoneyOnRedBottomNav(selectedTab: Int, onNavigate: (Int) -> Unit) {
    val items = listOf(
        NavItemData(Icons.Default.Home,           "Home",         0),
        NavItemData(Icons.Default.AccountBalance, "Bank",         1),
        NavItemData(Icons.Default.Dashboard,      "Dashboard",    2),
        NavItemData(Icons.Default.Notifications,  "Notification", 3),
        NavItemData(Icons.Default.AccountCircle,  "Profile",      4)
    )
    Row(
        modifier = Modifier.fillMaxWidth().background(YellowBright).padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { item ->
            CloudNavItem(item.icon, item.label, selectedTab == item.index) { onNavigate(item.index) }
        }
    }
}

// ── Helper composables ────────────────────────────────────

@Composable
private fun MenuDialogRow(icon: ImageVector, label: String, sublabel: String? = null, onClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(Color(0xFFF5F5F5)),
            contentAlignment = Alignment.Center
        ) { Icon(icon, null, tint = Color(0xFF444444)) }
        Column {
            Text(label, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1A1A1A))
            if (sublabel != null) Text(sublabel, fontSize = 12.sp, color = Color(0xFF888888))
        }
    }
}

// ── Draggable Cashbox Card ────────────────────────────────
@Composable
fun DraggableCashboxCard(pocket: PocketItemUi, dragState: GlobalDragState, onDrop: (String, String) -> Unit, onCardClick: () -> Unit = {}) {
    val isDragging = dragState.draggingId == pocket.id
    val isHovered  = dragState.hoveredId  == pocket.id
    val scale by animateFloatAsState(if (isDragging) 1.04f else 1f, tween(150), label = "cx_scale")

    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
        .scale(scale).zIndex(if (isDragging) 10f else 1f)
        .graphicsLayer { if (isDragging) { translationX = dragState.dragOffset.x; translationY = dragState.dragOffset.y } }
        .onGloballyPositioned { coords ->
            val b = coords.boundsInWindow()
            dragState.cardBounds[pocket.id] = Offset(b.left, b.top) to IntSize(b.width.roundToInt(), b.height.roundToInt())
        }
        .shadow(if (isDragging) 12.dp else 2.dp, RoundedCornerShape(20.dp))
        .clip(RoundedCornerShape(20.dp))
        .background(if (isHovered) YellowBright.copy(alpha = 0.5f) else Color.White)
        .clickable(enabled = !dragState.isDragging) { onCardClick() }
        .pointerInput(pocket.id) {
            detectDragGesturesAfterLongPress(
                onDragStart = { offset ->
                    dragState.cardBounds[pocket.id]?.let {
                        dragState.startDrag(pocket.id, Offset(it.first.x + offset.x, it.first.y + offset.y))
                    }
                },
                onDrag = { _, delta -> dragState.updateDrag(delta) },
                onDragEnd = { dragState.endDrag()?.let { onDrop(it.first, it.second) } },
                onDragCancel = { dragState.endDrag() }
            )
        }
    ) {
        Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFE3F2FD)),
                contentAlignment = Alignment.Center
            ) { Text("💰", fontSize = 22.sp) }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(pocket.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextDark)
                Text(pocket.amount, fontSize = 13.sp, color = TextGray)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(if (isDragging) Icons.Default.OpenWith else Icons.Default.ChevronRight,
                    null, tint = TextGray, modifier = Modifier.size(22.dp))
                if (!isDragging) Text("กดค้างเพื่อย้าย", fontSize = 8.sp, color = TextGray)
            }
        }
        if (isHovered) {
            Box(modifier = Modifier.matchParentSize().clip(RoundedCornerShape(20.dp))
                .background(YellowBright.copy(alpha = 0.3f)), contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.SwapHoriz, null, tint = TextDark, modifier = Modifier.size(20.dp))
                    Text("วางที่นี่", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextDark)
                }
            }
        }
    }
}

// ── Shared DragDrop Grid ──────────────────────────────────
@Composable
fun SharedDragDropGrid(pockets: List<PocketItemUi>, cardSize: CardSize, dragState: GlobalDragState, onCardClick: (String) -> Unit = {}, onDrop: (String, String) -> Unit) {
    val cols   = if (cardSize == CardSize.LARGE) 2 else 3
    val height = if (cardSize == CardSize.LARGE) 150.dp else 110.dp
    Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        pockets.chunked(cols).forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { pocket ->
                    SharedDragCard(pocket, height, dragState, onDrop, onCardClick, Modifier.weight(1f))
                }
                repeat(cols - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
fun SharedDragCard(pocket: PocketItemUi, height: Dp, dragState: GlobalDragState, onDrop: (String, String) -> Unit, onCardClick: (String) -> Unit = {}, modifier: Modifier = Modifier) {
    val isDragging = dragState.draggingId == pocket.id
    val isHovered  = dragState.hoveredId  == pocket.id
    val scale by animateFloatAsState(
        when { isDragging -> 1.08f; isHovered -> 0.94f; else -> 1f },
        tween(150), label = "card_scale"
    )
    Box(modifier = modifier.height(height).scale(scale).zIndex(if (isDragging) 10f else 1f)
        .graphicsLayer { if (isDragging) { translationX = dragState.dragOffset.x; translationY = dragState.dragOffset.y } }
        .onGloballyPositioned { coords ->
            val b = coords.boundsInWindow()
            dragState.cardBounds[pocket.id] = Offset(b.left, b.top) to IntSize(b.width.roundToInt(), b.height.roundToInt())
        }
        .shadow(if (isDragging) 12.dp else 0.dp, RoundedCornerShape(20.dp))
        .clip(RoundedCornerShape(20.dp))
        .background(if (isHovered) YellowBright.copy(alpha = 0.5f) else pocket.bgColor)
        .clickable(enabled = !dragState.isDragging) { onCardClick(pocket.id) }
        .pointerInput(pocket.id) {
            detectDragGesturesAfterLongPress(
                onDragStart = { offset ->
                    dragState.cardBounds[pocket.id]?.let {
                        dragState.startDrag(pocket.id, Offset(it.first.x + offset.x, it.first.y + offset.y))
                    }
                },
                onDrag = { _, delta -> dragState.updateDrag(delta) },
                onDragEnd = { dragState.endDrag()?.let { onDrop(it.first, it.second) } },
                onDragCancel = { dragState.endDrag() }
            )
        }
    ) {
        // ✅ แสดงรูปภาพถ้ามี imageUri
        if (pocket.imageUri != null) {
            AsyncImage(
                model = pocket.imageUri,
                contentDescription = pocket.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(20.dp))
            )
            // overlay กึ่งโปร่งใสเพื่อให้ข้อความอ่านง่าย
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.25f)))
        }
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(pocket.emoji, fontSize = if (height >= 150.dp) 36.sp else 24.sp)
                if (isDragging) Icon(Icons.Default.OpenWith, null, tint = TextDark.copy(alpha = 0.5f), modifier = Modifier.size(16.dp))
            }
            Column {
                val textColor = if (pocket.imageUri != null) Color.White else TextDark
                val subColor  = if (pocket.imageUri != null) Color.White.copy(alpha = 0.85f) else BlackAll
                Text(pocket.name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                    color = textColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(2.dp))
                Text(pocket.amount, fontSize = if (height >= 150.dp) 18.sp else 13.sp,
                    fontWeight = FontWeight.Bold, color = subColor)
            }
        }
        if (isHovered) {
            Box(modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(20.dp)).background(
                YellowBright.copy(alpha = 0.35f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.SwapHoriz, null, tint = TextDark, modifier = Modifier.size(28.dp))
                    Text("วางที่นี่", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextDark)
                }
            }
        }
    }
}

// ── Reusable sub-components ───────────────────────────────
@Composable
fun ActionChip(icon: ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(White80), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = TextDark, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.height(2.dp))
        Text(label, fontSize = 9.sp, color = TextDark, lineHeight = 11.sp,
            textAlign = TextAlign.Center)
    }
}

@Composable
fun SectionHeader(title: String, subtitle: String, onAdd: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(title, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = TextDark)
            Text(subtitle, fontSize = 13.sp, color = TextGray)
        }
        TextButton(onClick = onAdd, contentPadding = PaddingValues(horizontal = 4.dp)) {
            Text("สร้าง/จัดลำดับ", fontSize = 12.sp, color = TealAccent, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.width(4.dp))
            Icon(Icons.Default.GridView, null, tint = TealAccent, modifier = Modifier.size(18.dp))
        }
    }
    Spacer(Modifier.height(10.dp))
}

@Composable
fun CloudPocketCard(pocket: PocketItemUi, height: Dp, modifier: Modifier = Modifier) {
    Card(modifier = modifier.height(height), shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = pocket.bgColor), elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(pocket.emoji, fontSize = if (height >= 150.dp) 36.sp else 24.sp)
            Column {
                Text(pocket.name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                    color = TextDark, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(2.dp))
                Text(pocket.amount, fontSize = if (height >= 150.dp) 18.sp else 13.sp,
                    fontWeight = FontWeight.Bold, color = BlackAll
                )
            }
        }
    }
}

@Composable
fun StatPill(color: Color, label: String, value: String, large: Boolean = false) {
    val hPad  = if (large) 14.dp else 10.dp
    val vPad  = if (large) 7.dp  else 4.dp
    val dot   = if (large) 10.dp else 8.dp
    val lSp   = if (large) 13.sp else 11.sp
    val vSp   = if (large) 13.sp else 11.sp
    Row(modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(color.copy(alpha = 0.15f))
            .padding(horizontal = hPad, vertical = vPad),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(modifier = Modifier.size(dot).clip(CircleShape).background(color))
        Text(label, fontSize = lSp, color = color, fontWeight = FontWeight.SemiBold)
        Text(value,  fontSize = vSp, color = TextDark, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun CloudNavItem(icon: ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    val tint = if (selected) Color(0xFFC0392B) else Color(0xFF1A1A1A)
    Column(horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.background(Color.Transparent).padding(horizontal = 6.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.Center
    ) {
        IconButton(onClick = onClick, modifier = Modifier.size(34.dp)) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(28.dp))
        }
        Text(label, fontSize = if (label.length > 8) 7.sp else 9.sp, color = tint,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Preview(showBackground = true, device = "id:pixel_5")
@Composable
fun HomeScreenPreview() {
    HomeScreen()
}

// ── Withdraw Dialog ───────────────────────────────────────
@Composable
fun WithdrawDialog(
    pocket: PocketItemUi,
    onDismiss: () -> Unit,
    onConfirm: (Double, String) -> Unit   // ✅ เพิ่ม note parameter
) {
    var amountText by remember { mutableStateOf("") }
    var noteText   by remember { mutableStateOf("") }
    var errorMsg   by remember { mutableStateOf<String?>(null) }
    val maxAmount  = pocket.amount
        .replace(",", "").replace(" บาท", "").replace("บาท", "").trim().toDoubleOrNull() ?: 0.0

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = Modifier.size(56.dp).clip(CircleShape).background(Color(0xFFFFEBEE)),
                    contentAlignment = Alignment.Center
                ) { Text(pocket.emoji, fontSize = 26.sp) }
                Spacer(Modifier.height(12.dp))
                Text("ถอนเงินจาก ${pocket.name}", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = TextDark)
                Text("ยอดปัจจุบัน: ${pocket.amount}", fontSize = 13.sp, color = TextGray)
                Spacer(Modifier.height(20.dp))

                // ── ช่องกรอกจำนวนเงิน + MAX cap ────────────
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { input ->
                        val filtered = input.filter { c -> c.isDigit() || c == '.' }
                        val parsed = filtered.toDoubleOrNull()
                        if (parsed != null && parsed > maxAmount) {
                            amountText = "%.2f".format(maxAmount)
                            errorMsg = "สูงสุด ฿%,.2f".format(maxAmount)
                        } else {
                            amountText = filtered
                            errorMsg = null
                        }
                    },
                    label = { Text("จำนวนเงินที่ถอน") },
                    placeholder = { Text("สูงสุด ฿%,.2f".format(maxAmount), color = Color(0xFFBBBBBB)) },
                    singleLine = true,
                    isError = errorMsg != null,
                    supportingText = {
                        if (errorMsg != null)
                            Text(errorMsg!!, color = Color(0xFFE53935))
                        else
                            Text("ถอนได้สูงสุด ฿%,.2f".format(maxAmount), color = TextGray)
                    },
                    trailingIcon = {
                        TextButton(
                            onClick = { amountText = "%.2f".format(maxAmount); errorMsg = null }
                        ) { Text("MAX", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TealAccent) }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    )
                )

                Spacer(Modifier.height(12.dp))

                // ── Note field ───────────────────────────────
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Note (ไม่บังคับ)") },
                    placeholder = { Text("เช่น ค่าอาหาร, ค่าน้ำมัน", color = Color(0xFFBBBBBB)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    minLines = 2,
                    maxLines = 3
                )

                Spacer(Modifier.height(20.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("ยกเลิก", color = TextGray)
                    }
                    Button(
                        onClick = {
                            val amt = amountText.toDoubleOrNull()
                            when {
                                amt == null || amt <= 0 -> errorMsg = "กรุณากรอกจำนวนที่ถูกต้อง"
                                amt > maxAmount         -> errorMsg = "สูงสุด ฿%,.2f".format(maxAmount)
                                else -> onConfirm(amt, noteText)
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                    ) { Text("ถอนเงิน", color = Color.White, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}