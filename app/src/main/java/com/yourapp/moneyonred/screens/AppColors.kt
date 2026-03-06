package com.yourapp.moneyonred.screens

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// ══════════════════════════════════════════════════════════
//  AppColors.kt — ประกาศ color constants ที่นี่ที่เดียว
//  ไฟล์อื่นๆ ในpackage เดียวกันใช้ได้เลย ไม่ต้อง import เพิ่ม
// ══════════════════════════════════════════════════════════

val YellowBright = Color(0xFFFFD600)
val YellowLight  = Color(0xFFFFF9C4)
val YellowPale   = Color(0xFFFFFDE7)
val AmberWarm    = Color(0xFFFFECB3)
val CardYellow   = Color(0xFFFFF8E1)
val CardCream    = Color(0xFFFFFBF0)
val CardAmber    = Color(0xFFFFF3CD)
val TextDark     = Color(0xFF4A3000)
val TextGray     = Color(0xFF8D6E00)
val TealAccent   = Color(0xFFF9A825)
val White80      = Color(0xFFFFFFFF)
val BlackAll     = Color(0xFF000000)

val SkyGradient  = Brush.verticalGradient(listOf(YellowPale, YellowLight, AmberWarm, YellowBright))
