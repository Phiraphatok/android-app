package com.yourapp.moneyonred.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.yourapp.moneyonred.R

// Set of Material typography styles to start with
val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage   = "com.google.android.gms",
    certificates      = R.array.com_google_android_gms_fonts_certs
)

val SarabunFont = FontFamily(
    Font(googleFont = GoogleFont("Sarabun"), fontProvider = provider, weight = FontWeight.Light),
    Font(googleFont = GoogleFont("Sarabun"), fontProvider = provider, weight = FontWeight.Normal),
    Font(googleFont = GoogleFont("Sarabun"), fontProvider = provider, weight = FontWeight.Medium),
    Font(googleFont = GoogleFont("Sarabun"), fontProvider = provider, weight = FontWeight.SemiBold),
    Font(googleFont = GoogleFont("Sarabun"), fontProvider = provider, weight = FontWeight.Bold),
    Font(googleFont = GoogleFont("Sarabun"), fontProvider = provider, weight = FontWeight.ExtraBold),
)

val Typography = Typography(
    displayLarge   = TextStyle(fontFamily = SarabunFont, fontWeight = FontWeight.Bold,     fontSize = 57.sp),
    displayMedium  = TextStyle(fontFamily = SarabunFont, fontWeight = FontWeight.Bold,     fontSize = 45.sp),
    headlineLarge  = TextStyle(fontFamily = SarabunFont, fontWeight = FontWeight.ExtraBold,fontSize = 32.sp),
    headlineMedium = TextStyle(fontFamily = SarabunFont, fontWeight = FontWeight.Bold,     fontSize = 28.sp),
    titleLarge     = TextStyle(fontFamily = SarabunFont, fontWeight = FontWeight.Bold,     fontSize = 22.sp),
    titleMedium    = TextStyle(fontFamily = SarabunFont, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
    bodyLarge      = TextStyle(fontFamily = SarabunFont, fontWeight = FontWeight.Normal,   fontSize = 16.sp),
    bodyMedium     = TextStyle(fontFamily = SarabunFont, fontWeight = FontWeight.Normal,   fontSize = 14.sp),
    bodySmall      = TextStyle(fontFamily = SarabunFont, fontWeight = FontWeight.Normal,   fontSize = 12.sp),
    labelLarge     = TextStyle(fontFamily = SarabunFont, fontWeight = FontWeight.Medium,   fontSize = 14.sp),
    labelMedium    = TextStyle(fontFamily = SarabunFont, fontWeight = FontWeight.Medium,   fontSize = 12.sp),
    labelSmall     = TextStyle(fontFamily = SarabunFont, fontWeight = FontWeight.Normal,   fontSize = 11.sp),
)