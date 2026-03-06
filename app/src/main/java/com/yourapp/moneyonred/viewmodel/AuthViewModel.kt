package com.yourapp.moneyonred.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.yourapp.moneyonred.database.AppDatabase
import com.yourapp.moneyonred.database.UserEntity
import com.yourapp.moneyonred.repository.AuthRepository
import com.yourapp.moneyonred.repository.AuthResult
import com.yourapp.moneyonred.util.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// ── Auth UI State ─────────────────────────────────────────
data class AuthUiState(
    val isLoggedIn: Boolean   = false,
    val isLoading: Boolean    = false,
    val errorMessage: String? = null,
    val currentUser: UserEntity? = null
)

// ── AuthViewModel ─────────────────────────────────────────
// ใช้ AndroidViewModel เพื่อเข้าถึง Context สำหรับ Room + SessionManager
class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val db             = AppDatabase.getInstance(application)
    private val repository     = AuthRepository(db)
    private val sessionManager = SessionManager(application)

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    // ── ตรวจ session ตอนเปิด app ─────────────────────────
    init {
        checkSession()
    }

    private fun checkSession() {
        if (sessionManager.isLoggedIn()) {
            viewModelScope.launch {
                var user = db.userDao().findById(sessionManager.getUserId())
                // ✅ fallback: ถ้า DB หาไม่เจอ (เช่น DB ถูก reset) ให้ใช้ข้อมูลจาก SessionManager
                if (user == null && sessionManager.getEmail().isNotBlank()) {
                    // ✅ fallback จาก SessionManager — ครบทุก field
                    user = UserEntity(
                        id       = sessionManager.getUserId(),
                        email    = sessionManager.getEmail(),
                        fullname = sessionManager.getFullname(),
                        phone    = sessionManager.getPhone(),
                        dob      = sessionManager.getDob(),
                        address  = sessionManager.getAddress()
                    )
                }
                _uiState.update { it.copy(isLoggedIn = true, currentUser = user) }
            }
        }
    }

    // ── Register ──────────────────────────────────────────
    fun register(
        email: String, password: String, fullname: String,
        phone: String, dob: String, address: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = repository.register(email, password, fullname, phone, dob, address)) {
                is AuthResult.Success -> {
                    // บันทึก session ทันทีหลัง register สำเร็จ
                    sessionManager.saveSession(
                        userId   = result.user.id,
                        email    = result.user.email,
                        fullname = result.user.fullname,
                        phone    = result.user.phone,
                        dob      = result.user.dob,
                        address  = result.user.address
                    )
                    _uiState.update { it.copy(
                        isLoading   = false,
                        isLoggedIn  = true,
                        currentUser = result.user
                    )}
                    onSuccess()
                }
                is AuthResult.Error -> {
                    _uiState.update { it.copy(
                        isLoading    = false,
                        errorMessage = result.message
                    )}
                }
            }
        }
    }

    // ── Login ─────────────────────────────────────────────
    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = repository.login(email, password)) {
                is AuthResult.Success -> {
                    sessionManager.saveSession(
                        userId   = result.user.id,
                        email    = result.user.email,
                        fullname = result.user.fullname,
                        phone    = result.user.phone,
                        dob      = result.user.dob,
                        address  = result.user.address
                    )
                    _uiState.update { it.copy(
                        isLoading   = false,
                        isLoggedIn  = true,
                        currentUser = result.user
                    )}
                    onSuccess()
                }
                is AuthResult.Error -> {
                    _uiState.update { it.copy(
                        isLoading    = false,
                        errorMessage = result.message
                    )}
                }
            }
        }
    }

    // ── Logout ────────────────────────────────────────────
    fun logout(onLogout: () -> Unit) {
        sessionManager.logout()
        _uiState.update { AuthUiState() }
        onLogout()

        // TODO: Firebase logout
        // Firebase.auth.signOut()
    }

    // ✅ แก้ไขข้อมูลโปรไฟล์
    fun updateProfile(fullname: String, phone: String, dob: String, address: String, onSuccess: () -> Unit) {
        val userId = sessionManager.getUserId()
        viewModelScope.launch {
            try {
                val existing = db.userDao().findById(userId)
                if (existing != null) {
                    db.userDao().update(existing.copy(
                        fullname = fullname, phone = phone, dob = dob, address = address
                    ))
                }
                sessionManager.updateProfile(fullname, phone, dob, address)
                _uiState.update { state ->
                    state.copy(currentUser = state.currentUser?.copy(
                        fullname = fullname, phone = phone, dob = dob, address = address
                    ))
                }
                onSuccess()
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "บันทึกไม่สำเร็จ: ${e.message}") }
            }
        }
    }

    // ✅ บันทึก photo URI
    fun updatePhotoUri(uri: String) {
        sessionManager.savePhotoUri(uri)
        _uiState.update { it.copy(currentUser = it.currentUser?.copy(photoUri = uri)) }
    }

    fun getPhotoUri(): String = sessionManager.getPhotoUri()

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
