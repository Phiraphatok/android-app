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
import com.yourapp.moneyonred.screens.auth.ForgotPasswordScreen
import com.yourapp.moneyonred.screens.auth.LoginScreen
import com.yourapp.moneyonred.screens.auth.RegisterScreen
import com.yourapp.moneyonred.screens.auth.SplashScreen
import com.yourapp.moneyonred.screens.home.DashBoardScreen
import com.yourapp.moneyonred.screens.home.HomeScreen
import com.yourapp.moneyonred.screens.home.MoneyOnRedBottomNav
import com.yourapp.moneyonred.screens.notification.NotiScreen
import com.yourapp.moneyonred.screens.profile.BankScreen
import com.yourapp.moneyonred.screens.profile.ProfileScreen
import com.yourapp.moneyonred.screens.transfer.TransferScreen
import com.yourapp.moneyonred.viewmodel.AuthViewModel
import com.yourapp.moneyonred.viewmodel.HomeViewModel

// ── App Navigation State (Simplified: No OTP) ────────────────
enum class AppScreen {
    SPLASH, LOGIN, REGISTER, FORGOT_PASSWORD, MAIN
}

// ── Root Composable ───────────────────────────────────────
@Composable
fun AppRoot(authVm: AuthViewModel = viewModel()) {
    val authState by authVm.uiState.collectAsStateWithLifecycle()

    when {
        authState.isLoggedIn -> {
            val homeVm: HomeViewModel = viewModel()
            MainAppScreen(
                authVm   = authVm,
                homeVm   = homeVm,
                onLogout = { authVm.logout {} }
            )
        }
        else -> {
            var currentScreen by remember { mutableStateOf(AppScreen.SPLASH) }

            when (currentScreen) {
                AppScreen.SPLASH -> SplashScreen(
                    onContinue = { currentScreen = AppScreen.LOGIN }
                )
                AppScreen.LOGIN -> LoginScreen(
                    authVm = authVm,
                    onLogin = { /* isLoggedIn becomes true, UI switches automatically */ },
                    onRegister = { currentScreen = AppScreen.REGISTER },
                    onForgotPassword = {
                        authVm.resetResetState()
                        currentScreen = AppScreen.FORGOT_PASSWORD
                    }
                )
                AppScreen.REGISTER -> RegisterScreen(
                    authVm = authVm,
                    onOtpSetupReq = { /* No longer used */ },
                    onBack = { currentScreen = AppScreen.LOGIN }
                )
                AppScreen.FORGOT_PASSWORD -> ForgotPasswordScreen(
                    viewModel = authVm,
                    onNavigateBack = { currentScreen = AppScreen.LOGIN },
                    onResetSuccess = { currentScreen = AppScreen.LOGIN }
                )
                AppScreen.MAIN -> { /* Handled by authState.isLoggedIn */ }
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
    var withdrawForPocketId  by remember { mutableStateOf<String?>(null) }

    if (showTransferScreen || withdrawForPocketId != null) {
        TransferScreen(
            vm = homeVm,
            initialPocketId = withdrawForPocketId,
            onNavigateBack = { showTransferScreen = false; withdrawForPocketId = null }
        )
        return
    }

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            MoneyOnRedBottomNav(
                selectedTab = currentTab,
                onNavigate = { currentTab = it }
            )
        }
    ) { innerPadding ->
        val authState by authVm.uiState.collectAsStateWithLifecycle()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            when (currentTab) {
                0 -> HomeScreen(
                    userName = authState.currentUser?.fullname ?: "",
                    userPhotoUri = authState.currentUser?.photoUri ?: authVm.getPhotoUri()
                )
                1 -> BankScreen(
                    authVm = authVm,
                    onNavigateToTransfer = { showTransferScreen = true })
                2 -> DashBoardScreen(authVm = authVm, homeVm = homeVm)
                3 -> NotiScreen(authVm = authVm, homeVm = homeVm)
                4 -> ProfileScreen(authVm = authVm, onLogout = onLogout)
                else -> HomeScreen(
                    userName = authState.currentUser?.fullname ?: "",
                    userPhotoUri = authState.currentUser?.photoUri ?: authVm.getPhotoUri()
                )
            }
        }
    }
}
