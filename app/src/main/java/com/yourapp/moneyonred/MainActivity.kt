package com.yourapp.moneyonred

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.yourapp.moneyonred.screens.AppRoot
import com.yourapp.moneyonred.ui.theme.MONEYONREDTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MONEYONREDTheme(darkTheme = false, dynamicColor = false) {
                // AppRoot จัดการ navigation ทั้งหมด
                // และ AuthViewModel จะ checkSession() อัตโนมัติตอนเริ่ม
                AppRoot()
            }
        }
    }
}
