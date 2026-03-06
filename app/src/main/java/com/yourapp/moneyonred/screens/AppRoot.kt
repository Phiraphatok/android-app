package com.yourapp.moneyonred.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yourapp.moneyonred.screen.BankScreen
import com.yourapp.moneyonred.screen.DashBoardScreen
import com.yourapp.moneyonred.screen.NotiScreen
import com.yourapp.moneyonred.screen.TransferScreen
import com.yourapp.moneyonred.viewmodel.AuthViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yourapp.moneyonred.viewmodel.HomeViewModel

// ── App Navigation State ──────────────────────────────────
enum class AppScreen {
    SPLASH, LOGIN, REGISTER, MAIN
}

// ── Root Composable ───────────────────────────────────────
@Composable
fun AppRoot(authVm: AuthViewModel = viewModel()) {
    val authState by authVm.uiState.collectAsStateWithLifecycle()

    // ✅ KEY: ใช้ authState.isLoggedIn โดยตรง (reactive StateFlow)
    // AuthViewModel.init → checkSession() → SessionManager.isLoggedIn()
    // ถ้ามี session → _uiState.update { isLoggedIn = true } → Compose re-render ข้ามไป MAIN ทันที
    // ถ้าไม่มี session → แสดง SPLASH → LOGIN ตามปกติ
    when {
        authState.isLoggedIn -> {
            val homeVm: HomeViewModel = viewModel()
            MainAppScreen(
                authVm   = authVm,
                homeVm   = homeVm,
                onLogout = { authVm.logout {} }
                // logout() จะ clear session → isLoggedIn = false → กลับมา else branch อัตโนมัติ
            )
        }
        else -> {
            var currentScreen by remember { mutableStateOf(AppScreen.SPLASH) }

            when (currentScreen) {
                AppScreen.SPLASH -> SplashScreen(
                    onContinue = { currentScreen = AppScreen.LOGIN }
                )
                AppScreen.LOGIN -> LoginScreen(
                    authVm     = authVm,
                    onLogin    = { /* authState.isLoggedIn → true → when branch เปลี่ยนเอง */ },
                    onRegister = { currentScreen = AppScreen.REGISTER }
                )
                AppScreen.REGISTER -> RegisterScreen(
                    authVm       = authVm,
                    onRegistered = { /* authState.isLoggedIn → true → when branch เปลี่ยนเอง */ },
                    onBack       = { currentScreen = AppScreen.LOGIN }
                )
                AppScreen.MAIN -> { /* ไม่มีทางมาถึงนี้ */ }
            }
        }
    }
}

// ── MainAppScreen ─────────────────────────────────────────
@Composable
fun MainAppScreen(
    authVm: AuthViewModel = viewModel(),
    homeVm: HomeViewModel = viewModel(),
    onLogout: () -> Unit = {}
) {
    var currentTab           by remember { mutableStateOf(0) }
    var showTransferScreen   by remember { mutableStateOf(false) }
    var withdrawForPocketId  by remember { mutableStateOf<String?>(null) }  // ✅ ถอนจาก pocket นี้

    if (showTransferScreen || withdrawForPocketId != null) {
        TransferScreen(
            vm              = homeVm,
            initialPocketId = withdrawForPocketId,
            onNavigateBack  = { showTransferScreen = false; withdrawForPocketId = null }
        )
        return
    }

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            MoneyOnRedBottomNav(
                selectedTab = currentTab,
                onNavigate  = { currentTab = it }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            when (currentTab) {
                0 -> HomeScreen(
                        userName = authVm.uiState.value.currentUser?.fullname ?: ""
                     )
                1 -> BankScreen(authVm = authVm, onNavigateToTransfer = { showTransferScreen = true })
                2 -> DashBoardScreen(authVm = authVm, homeVm = homeVm)
                3 -> NotiScreen(authVm = authVm, homeVm = homeVm)
                4 -> ProfileScreen(authVm = authVm, onLogout = onLogout)
                else -> HomeScreen(
                        userName = authVm.uiState.value.currentUser?.fullname ?: ""
                     )
            }
        }
    }
}
