package com.yourapp.moneyonred.screens.transfer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.SwapVert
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.yourapp.moneyonred.screens.AmberWarm
import com.yourapp.moneyonred.screens.TealAccent
import com.yourapp.moneyonred.screens.TextDark
import com.yourapp.moneyonred.screens.TextGray
import com.yourapp.moneyonred.screens.YellowBright
import com.yourapp.moneyonred.viewmodel.PocketItemUi

@Composable
fun TransferDialog(
    pockets: List<PocketItemUi>,
    onDismiss: () -> Unit,
    onConfirm: (fromId: String, toId: String, amount: Double) -> Unit
) {
    var selectedFromId by remember { mutableStateOf<String?>(null) }
    var selectedToId   by remember { mutableStateOf<String?>(null) }
    var amountText     by remember { mutableStateOf("") }
    var errorMsg       by remember { mutableStateOf<String?>(null) }
    var showFromPicker by remember { mutableStateOf(false) }
    var showToPicker   by remember { mutableStateOf(false) }

    val fromPocket = pockets.find { it.id == selectedFromId }
    val toPocket   = pockets.find { it.id == selectedToId }

    // ── Pocket Picker Dialog ──────────────────────────────
    if (showFromPicker || showToPicker) {
        Dialog(onDismissRequest = { showFromPicker = false; showToPicker = false }) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        if (showFromPicker) "เลือกกระเป๋าต้นทาง" else "เลือกกระเป๋าปลายทาง",
                        fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    pockets.forEach { pocket ->
                        val isDisabled = if (showFromPicker) pocket.id == selectedToId
                                         else pocket.id == selectedFromId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isDisabled) Color(0xFFF5F5F5)
                                    else pocket.bgColor.copy(alpha = 0.5f)
                                )
                                .clickable(enabled = !isDisabled) {
                                    if (showFromPicker) {
                                        selectedFromId = pocket.id
                                        showFromPicker = false
                                    } else {
                                        selectedToId = pocket.id
                                        showToPicker = false
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(pocket.emoji, fontSize = 22.sp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    pocket.name, fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isDisabled) Color(0xFFAAAAAA) else TextDark,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    pocket.amount, fontSize = 12.sp,
                                    color = if (isDisabled) Color(0xFFAAAAAA) else TextGray
                                )
                            }
                            if (isDisabled) {
                                Text("ใช้งานไม่ได้", fontSize = 10.sp, color = Color(0xFFAAAAAA))
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }
        }
    }

    // ── Main Transfer Dialog ──────────────────────────────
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
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(AmberWarm),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.SwapHoriz, null, tint = TextDark, modifier = Modifier.size(22.dp))
                    }
                    Text("ย้ายเงินข้ามกระเป๋า", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = TextDark)
                }

                Spacer(modifier = Modifier.height(20.dp))

                // ── From → To selector ───────────────────
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // FROM pocket
                    PocketSelectorBox(
                        label   = "จาก",
                        pocket  = fromPocket,
                        onClick = { showFromPicker = true },
                        modifier = Modifier.weight(1f)
                    )

                    // Arrow icon
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(YellowBright),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = TextDark, modifier = Modifier.size(18.dp))
                    }

                    // TO pocket
                    PocketSelectorBox(
                        label   = "ไปที่",
                        pocket  = toPocket,
                        onClick = { showToPicker = true },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Swap button
                if (fromPocket != null && toPocket != null) {
                    TextButton(
                        onClick = {
                            val tmp = selectedFromId
                            selectedFromId = selectedToId
                            selectedToId   = tmp
                        },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Icon(Icons.Default.SwapVert, null, tint = TealAccent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("สลับทิศทาง", fontSize = 12.sp, color = TealAccent)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // ── Amount input ─────────────────────────
                val fromBalance = fromPocket?.amount
                    ?.replace(",", "")?.replace(" บาท", "")?.replace("บาท", "")
                    ?.trim()?.toDoubleOrNull() ?: 0.0

                Text("จำนวนเงิน (บาท)", fontSize = 12.sp, color = TextGray, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { input ->
                        val filtered = input.filter { c -> c.isDigit() || c == '.' }
                        val parsed = filtered.toDoubleOrNull()
                        if (fromPocket != null && parsed != null && parsed > fromBalance) {
                            // ✅ cap ที่ยอดสูงสุด — ไม่ให้กรอกเกิน
                            amountText = "%.2f".format(fromBalance)
                            errorMsg = "สูงสุด ฿%,.2f (ยอดทั้งหมดใน ${fromPocket.name})".format(fromBalance)
                        } else {
                            amountText = filtered
                            errorMsg = null
                        }
                    },
                    placeholder = {
                        if (fromPocket != null)
                            Text("สูงสุด ฿%,.2f".format(fromBalance), color = Color(0xFFBBBBBB))
                        else
                            Text("0.00", color = Color(0xFFBBBBBB))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    isError = errorMsg != null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    leadingIcon = {
                        Text("฿", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TealAccent,
                            modifier = Modifier.padding(start = 12.dp))
                    },
                    trailingIcon = {
                        if (fromPocket != null) {
                            TextButton(
                                onClick = {
                                    amountText = "%.2f".format(fromBalance)
                                    errorMsg = null
                                },
                                modifier = Modifier.padding(end = 4.dp)
                            ) {
                                Text("MAX", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TealAccent)
                            }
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

                // แสดง error หรือ hint ยอดที่มี
                if (errorMsg != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(errorMsg!!, fontSize = 11.sp, color = Color(0xFFE53935))
                } else if (fromPocket != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("ยอดใน ${fromPocket.name}: ฿%,.2f".format(fromBalance),
                        fontSize = 11.sp, color = TextGray
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // ── Buttons ──────────────────────────────
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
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
                            val fromBalance = fromPocket?.amount
                                ?.replace(",", "")?.replace(" บาท", "")?.replace("บาท", "")
                                ?.trim()?.toDoubleOrNull() ?: 0.0
                            when {
                                selectedFromId == null -> errorMsg = "กรุณาเลือกกระเป๋าต้นทาง"
                                selectedToId   == null -> errorMsg = "กรุณาเลือกกระเป๋าปลายทาง"
                                amount == null || amount <= 0 -> errorMsg = "กรุณาระบุจำนวนเงินที่ถูกต้อง"
                                amount > fromBalance -> errorMsg = "ยอดเงินใน ${fromPocket?.name} ไม่เพียงพอ (มี ฿%,.2f)".format(fromBalance)
                                else -> {
                                    onConfirm(selectedFromId!!, selectedToId!!, amount)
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

// ── Pocket selector box ───────────────────────────────────
@Composable
fun PocketSelectorBox(
    label: String,
    pocket: PocketItemUi?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(label, fontSize = 11.sp, color = TextGray, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(pocket?.bgColor ?: Color(0xFFF5F5F5))
                .border(
                    1.5.dp,
                    if (pocket != null) TealAccent.copy(alpha = 0.4f) else Color(0xFFDDDDDD),
                    RoundedCornerShape(14.dp)
                )
                .clickable { onClick() }
                .padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            if (pocket != null) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(pocket.emoji, fontSize = 20.sp)
                    Text(
                        pocket.name, fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold, color = TextDark,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.AddCircleOutline, null, tint = Color(0xFFAAAAAA), modifier = Modifier.size(24.dp))
                    Text("เลือก", fontSize = 11.sp, color = Color(0xFFAAAAAA))
                }
            }
        }
    }
}
