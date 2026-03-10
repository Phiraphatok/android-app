package com.yourapp.moneyonred.screens.pocket

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.zIndex
import com.yourapp.moneyonred.screens.AmberWarm
import com.yourapp.moneyonred.screens.BlackAll
import com.yourapp.moneyonred.screens.TealAccent
import com.yourapp.moneyonred.screens.TextDark
import com.yourapp.moneyonred.screens.TextGray
import com.yourapp.moneyonred.screens.YellowBright
import com.yourapp.moneyonred.screens.home.CardSize
import com.yourapp.moneyonred.viewmodel.PocketItemUi
import kotlin.math.roundToInt

// ── Drag state ────────────────────────────────────────────
class DragDropState {
    var draggingId     by mutableStateOf<String?>(null)
    var dragOffset     by mutableStateOf(Offset.Zero)
    var dragStartPos   by mutableStateOf(Offset.Zero)
    var isDragging     by mutableStateOf(false)
    var hoveredId      by mutableStateOf<String?>(null)

    // Card bounds map: id → (position, size)
    val cardBounds = mutableMapOf<String, Pair<Offset, IntSize>>()

    fun startDrag(id: String, startPos: Offset) {
        draggingId   = id
        dragOffset   = Offset.Zero
        dragStartPos = startPos
        isDragging   = true
        hoveredId    = null
    }

    fun updateDrag(delta: Offset) {
        dragOffset += delta
        val currentPos = dragStartPos + dragOffset
        // Check which card we're hovering over
        hoveredId = cardBounds.entries
            .firstOrNull { (id, bounds) ->
                id != draggingId &&
                currentPos.x >= bounds.first.x &&
                currentPos.x <= bounds.first.x + bounds.second.width &&
                currentPos.y >= bounds.first.y &&
                currentPos.y <= bounds.first.y + bounds.second.height
            }?.key
    }

    fun endDrag(): Pair<String, String>? {
        val from = draggingId
        val to   = hoveredId
        isDragging   = false
        draggingId   = null
        dragOffset   = Offset.Zero
        hoveredId    = null
        return if (from != null && to != null) Pair(from, to) else null
    }
}

// ── Drag-enabled Pocket Grid ──────────────────────────────
@Composable
fun DragDropPocketGrid(
    pockets: List<PocketItemUi>,
    cardSize: CardSize,
    onTransfer: (fromId: String, toId: String) -> Unit
) {
    val dragState = remember { DragDropState() }
    val cols      = if (cardSize == CardSize.LARGE) 2 else 3
    val height    = if (cardSize == CardSize.LARGE) 150.dp else 110.dp
    val rows      = pockets.chunked(cols)

    Box(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { pocket ->
                        DraggablePocketCard(
                            pocket    = pocket,
                            height    = height,
                            dragState = dragState,
                            onDrop    = { fromId, toId -> onTransfer(fromId, toId) },
                            modifier  = Modifier.weight(1f)
                        )
                    }
                    repeat(cols - rowItems.size) { Spacer(modifier = Modifier.weight(1f)) }
                }
            }
        }
    }
}

// ── Individual draggable card ─────────────────────────────
@Composable
fun DraggablePocketCard(
    pocket: PocketItemUi,
    height: Dp,
    dragState: DragDropState,
    onDrop: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDraggingThis = dragState.draggingId == pocket.id
    val isHovered      = dragState.hoveredId  == pocket.id

    val scale by animateFloatAsState(
        targetValue = when {
            isDraggingThis -> 1.08f
            isHovered      -> 0.95f
            else           -> 1f
        },
        animationSpec = tween(150),
        label = "card_scale"
    )

    val elevation = if (isDraggingThis) 12.dp else 0.dp

    Box(
        modifier = modifier
            .height(height)
            .scale(scale)
            .zIndex(if (isDraggingThis) 10f else 1f)
            .graphicsLayer {
                if (isDraggingThis) {
                    translationX = dragState.dragOffset.x
                    translationY = dragState.dragOffset.y
                }
            }
            .onGloballyPositioned { coords ->
                val bounds = coords.boundsInWindow()
                dragState.cardBounds[pocket.id] = Pair(
                    Offset(bounds.left, bounds.top),
                    IntSize(bounds.width.roundToInt(), bounds.height.roundToInt())
                )
            }
            .shadow(elevation, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(
                when {
                    isHovered      -> YellowBright.copy(alpha = 0.6f)
                    isDraggingThis -> pocket.bgColor
                    else           -> pocket.bgColor
                }
            )
            .pointerInput(pocket.id) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { offset ->
                        val bounds = dragState.cardBounds[pocket.id]
                        if (bounds != null) {
                            dragState.startDrag(
                                pocket.id,
                                Offset(bounds.first.x + offset.x, bounds.first.y + offset.y)
                            )
                        }
                    },
                    onDrag = { _, delta ->
                        dragState.updateDrag(delta)
                    },
                    onDragEnd = {
                        val result = dragState.endDrag()
                        if (result != null) onDrop(result.first, result.second)
                    },
                    onDragCancel = { dragState.endDrag() }
                )
            }
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Drag hint icon (แสดงเมื่อกดค้าง)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(pocket.emoji, fontSize = if (height >= 150.dp) 36.sp else 24.sp)
                if (isDraggingThis) {
                    Icon(
                        Icons.Default.OpenWith, null,
                        tint = TextDark.copy(alpha = 0.5f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Column {
                Text(
                    pocket.name, fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextDark, maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    pocket.amount,
                    fontSize = if (height >= 150.dp) 18.sp else 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = BlackAll
                )
            }
        }

        // Hover overlay — แสดง drop zone
        if (isHovered) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(20.dp))
                    .background(YellowBright.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.SwapHoriz, null,
                        tint = TextDark,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        "วางที่นี่",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                }
            }
        }
    }
}

// ── Transfer Confirm Dialog (เปิดหลัง drop) ──────────────
@Composable
fun TransferConfirmDialog(
    fromPocket: PocketItemUi,
    toPocket: PocketItemUi,
    onDismiss: () -> Unit,
    onConfirm: (amount: Double) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var errorMsg   by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(24.dp)) {

                // Title
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier.size(40.dp).clip(CircleShape).background(AmberWarm),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.SwapHoriz, null, tint = TextDark, modifier = Modifier.size(22.dp))
                    }
                    Text("ย้ายเงิน", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = TextDark)
                }

                Spacer(modifier = Modifier.height(20.dp))

                // From → To display
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // From card
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(fromPocket.bgColor)
                            .padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(fromPocket.emoji, fontSize = 24.sp)
                        Text(fromPocket.name, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                            color = TextDark, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(fromPocket.amount, fontSize = 10.sp, color = TextGray)
                    }

                    // Arrow
                    Box(
                        modifier = Modifier.size(32.dp).clip(CircleShape).background(YellowBright),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = TextDark, modifier = Modifier.size(16.dp))
                    }

                    // To card
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(toPocket.bgColor)
                            .padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(toPocket.emoji, fontSize = 24.sp)
                        Text(toPocket.name, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                            color = TextDark, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(toPocket.amount, fontSize = 10.sp, color = TextGray)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Amount input
                val maxAmount = fromPocket.amount
                    .replace(",", "").replace(" บาท", "").replace("บาท", "").trim().toDoubleOrNull() ?: 0.0

                Text("จำนวนเงินที่ต้องการย้าย (บาท)", fontSize = 12.sp, color = TextGray, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { input ->
                        val filtered = input.filter { c -> c.isDigit() || c == '.' }
                        val parsed = filtered.toDoubleOrNull()
                        if (parsed != null && parsed > maxAmount) {
                            amountText = "%.2f".format(maxAmount)
                            errorMsg = "สูงสุด ฿%,.2f (ยอดทั้งหมดใน ${fromPocket.name})".format(maxAmount)
                        } else {
                            amountText = filtered
                            errorMsg = null
                        }
                    },
                    placeholder = { Text("สูงสุด ฿%,.2f".format(maxAmount), color = Color(0xFFBBBBBB)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    isError = errorMsg != null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    leadingIcon = {
                        Text("฿", fontSize = 16.sp, fontWeight = FontWeight.Bold,
                            color = TealAccent, modifier = Modifier.padding(start = 12.dp))
                    },
                    trailingIcon = {
                        TextButton(
                            onClick = { amountText = "%.2f".format(maxAmount); errorMsg = null },
                            modifier = Modifier.padding(end = 4.dp)
                        ) {
                            Text("MAX", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TealAccent)
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor    = Color(0xFFE0E0E0),
                        focusedBorderColor      = YellowBright,
                        errorBorderColor        = Color(0xFFE53935),
                        unfocusedContainerColor = Color(0xFFFAFAFA),
                        focusedContainerColor   = Color.White
                    )
                )
                if (errorMsg != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(errorMsg!!, fontSize = 11.sp, color = Color(0xFFE53935))
                } else {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("ยอดใน ${fromPocket.name}: ฿%,.2f".format(maxAmount), fontSize = 11.sp, color = TextGray)
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Buttons
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, Color(0xFFDDDDDD))
                    ) {
                        Text("ยกเลิก", color = TextGray, fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = {
                            val amount = amountText.toDoubleOrNull()
                            when {
                                amount == null || amount <= 0 ->
                                    errorMsg = "กรุณาระบุจำนวนเงินที่ถูกต้อง"
                                amount > maxAmount ->
                                    errorMsg = "สูงสุด ฿%,.2f (ยอดทั้งหมดใน ${fromPocket.name})".format(maxAmount)
                                else -> {
                                    onConfirm(amount)
                                    onDismiss()
                                }
                            }
                        },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = YellowBright)
                    ) {
                        Icon(Icons.Default.SwapHoriz, null, tint = TextDark, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ย้ายเงิน", color = TextDark, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
