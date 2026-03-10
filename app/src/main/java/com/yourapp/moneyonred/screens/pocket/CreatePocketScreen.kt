package com.yourapp.moneyonred.screens.pocket

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.yourapp.moneyonred.screens.AmberWarm
import com.yourapp.moneyonred.screens.CardAmber
import com.yourapp.moneyonred.screens.CardCream
import com.yourapp.moneyonred.screens.CardYellow
import com.yourapp.moneyonred.screens.TealAccent
import com.yourapp.moneyonred.screens.TextDark
import com.yourapp.moneyonred.screens.YellowBright
import com.yourapp.moneyonred.screens.YellowLight
import com.yourapp.moneyonred.screens.YellowPale
import com.yourapp.moneyonred.viewmodel.PocketItemUi

// ── Preset category chips ─────────────────────────────────
val presetCategories = listOf(
    "เงินใช้รายเดือน", "เติมเงิน", "จ่ายบิล", "ค่ากิน",
    "แผนออมเงิน 🤑", "เก็บตามเลขท้าย", "ลงทุน", "ค่าที่อยู่",
    "ท่องเที่ยว", "สุขภาพ", "ช้อปปิ้ง", "การศึกษา"
)

@Composable
fun CreatePocketScreen(
    onBack: () -> Unit,
    onCreate: (PocketItemUi) -> Unit
) {
    var pocketName   by remember { mutableStateOf("") }
    var selectedCat  by remember { mutableStateOf<String?>(null) }
    var goalEnabled  by remember { mutableStateOf(false) }
    var goalAmount   by remember { mutableStateOf("") }
    var imageUri     by remember { mutableStateOf<Uri?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> imageUri = uri }

    // Card preview color cycles
    val previewGradient = Brush.verticalGradient(listOf(YellowLight, Color(0xFFFFFFFF)))

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(YellowPale, YellowLight, AmberWarm)))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            // ── Top Bar ──────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 48.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = TextDark)
                }
                Text(
                    "สร้าง Cloud Pocket",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = TextDark,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.size(36.dp))
            }

            // ── Card Preview ─────────────────────────────
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .width(220.dp)
                        .height(160.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(previewGradient)
                ) {
                    // แสดงรูปที่เลือก หรือ default gradient
                    if (imageUri != null) {
                        AsyncImage(
                            model = imageUri,
                            contentDescription = "pocket image",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(20.dp))
                        )
                    }
                    Text(
                        "฿ 0.00",
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = Color.Black,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    )
                }
                // Camera button — กดแล้วเปิด image picker
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 72.dp, bottom = 0.dp)
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF00BCD4))
                        .clickable { imagePickerLauncher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    Text("📷", fontSize = 18.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Form Section ─────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .background(Color.White)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {

                // Name field
                Text("ชื่อ Cloud Pocket", fontSize = 12.sp, color = Color(0xFF78909C))
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = pocketName,
                    onValueChange = { pocketName = it },
                    placeholder = {
                        Text("ตั้งชื่อ Cloud Pocket ของฉัน",
                            fontSize = 18.sp, color = Color(0xFFBBBBBB), fontWeight = FontWeight.Bold)
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = Color.Transparent,
                        focusedBorderColor = TealAccent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedContainerColor   = Color.Transparent
                    ),
                    textStyle = LocalTextStyle.current.copy(
                        fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A237E)
                    )
                )

                HorizontalDivider(color = Color(0xFFEEEEEE))
                Spacer(modifier = Modifier.height(16.dp))

                // Category chips
                val rows = presetCategories.chunked(4)
                rows.forEach { rowItems ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                    ) {
                        rowItems.forEach { cat ->
                            val isSelected = selectedCat == cat
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(if (isSelected) TealAccent else Color.Transparent)
                                    .border(1.dp, if (isSelected) TealAccent else Color(0xFFCCCCCC), RoundedCornerShape(20.dp))
                                    .clickable {
                                        if (selectedCat == cat) {
                                            selectedCat = null
                                        } else {
                                            selectedCat = cat
                                            pocketName  = cat  // ✅ ใส่ชื่อลงช่องอัตโนมัติ
                                        }
                                    }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    cat,
                                    fontSize = 13.sp,
                                    color = if (isSelected) Color.White else Color(0xFF444444),
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = Color(0xFFEEEEEE))
                Spacer(modifier = Modifier.height(16.dp))

                // Goal toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF5F5F5)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.TrackChanges, null, tint = Color(0xFF78909C), modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("ตั้งเป้าหมาย", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark)
                        Text("ยอดเงินที่แสดงตามจำนวนเงินเป้าหมาย",
                            fontSize = 12.sp, color = Color(0xFF78909C))
                    }
                    Switch(
                        checked = goalEnabled,
                        onCheckedChange = { goalEnabled = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = TealAccent)
                    )
                }

                // Goal amount input (shows when toggle on)
                if (goalEnabled) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = goalAmount,
                        onValueChange = { goalAmount = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("จำนวนเงินเป้าหมาย (บาท)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(start = 52.dp),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }

            // ── Create Button ─────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AmberWarm)
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                Button(
                    onClick = {
                        val name = pocketName.ifBlank { selectedCat ?: "Pocket ใหม่" }
                        val emoji = when {
                            selectedCat?.contains("กิน") == true   -> "🍜"
                            selectedCat?.contains("ช้อป") == true  -> "🛍️"
                            selectedCat?.contains("ท่อง") == true  -> "✈️"
                            selectedCat?.contains("ออม") == true   -> "💰"
                            selectedCat?.contains("ลงทุน") == true -> "📈"
                            selectedCat?.contains("สุขภาพ") == true-> "💊"
                            else -> "🎯"
                        }
                        val colors = listOf(CardYellow, CardCream, CardAmber)
                        onCreate(
                            PocketItemUi(
                                id       = System.currentTimeMillis().toString(),
                                name     = name,
                                amount   = if (goalEnabled && goalAmount.isNotBlank()) "0 / $goalAmount บาท" else "0.00 บาท",
                                emoji    = emoji,
                                bgColor  = colors.random(),
                                imageUri = imageUri?.toString()
                            )
                        )
                        onBack()
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = YellowBright)
                ) {
                    Text("สร้าง", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark)
                }
            }
        }
    }
}

@Preview(showBackground = true, device = "id:pixel_5")
@Composable
fun CreatePocketScreenPreview() {
    // ถ้ามี Theme ครอบไว้ ให้ใช้ครอบด้วยเพื่อให้สีตรงกับแอปจริง
    // MONEYONREDTheme {
    CreatePocketScreen(
        onBack = {},
        onCreate = {}
    )
    // }
}