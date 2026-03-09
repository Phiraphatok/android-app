package com.yourapp.moneyonred.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseAuth
import com.yourapp.moneyonred.database.AppDatabase
import com.yourapp.moneyonred.database.UserEntity
import com.yourapp.moneyonred.repository.AuthRepository
import com.yourapp.moneyonred.repository.AuthResult
import com.yourapp.moneyonred.service.FirestoreService
import com.yourapp.moneyonred.util.PasswordHashUtil
import com.yourapp.moneyonred.util.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

// ── Auth UI State ─────────────────────────────────────────
data class AuthUiState(
    val isLoggedIn: Boolean   = false,
    val isLoading: Boolean    = false,
    val errorMessage: String? = null,
    val currentUser: UserEntity? = null,
    val isPasswordResetEmailSent: Boolean = false,
    val isPasswordResetSuccess: Boolean = false
)

// ── AuthViewModel ─────────────────────────────────────────
class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val db             = AppDatabase.getInstance(application)
    private val repository     = AuthRepository(db)
    private val sessionManager = SessionManager(application)
    private val auth           = FirebaseAuth.getInstance()

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        checkSession()
    }

    private fun checkSession() {
        if (sessionManager.isLoggedIn()) {
            viewModelScope.launch {
                var user = db.userDao().findById(sessionManager.getUserId())
                if (user == null && sessionManager.getEmail().isNotBlank()) {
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

    fun register(
        email: String, password: String, fullname: String,
        phone: String, dob: String, address: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = repository.register(email, password, fullname, phone, dob, address)) {
                is AuthResult.Success -> {
                    completeLogin(result.user)
                    onSuccess()
                }
                is AuthResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = repository.login(email, password)) {
                is AuthResult.Success -> {
                    completeLogin(result.user)
                    onSuccess()
                }
                is AuthResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun signInWithGoogle(credential: AuthCredential, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.signInWithGoogle(credential)) {
                is AuthResult.Success -> {
                    completeLogin(result.user)
                    onSuccess()
                }
                is AuthResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    private fun completeLogin(user: UserEntity) {
        sessionManager.saveSession(
            userId   = user.id,
            email    = user.email,
            fullname = user.fullname,
            phone    = user.phone,
            dob      = user.dob,
            address  = user.address
        )
        _uiState.update { it.copy(
            isLoading   = false,
            isLoggedIn  = true,
            currentUser = user
        )}
    }

    // ── Reset Password Logic (Firebase Method) ─────────────

    fun sendPasswordResetEmail(email: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            
            when (val result = repository.sendPasswordResetEmail(email)) {
                is AuthResult.Success -> {
                    _uiState.update { it.copy(
                        isLoading = false,
                        isPasswordResetEmailSent = true
                    )}
                }
                is AuthResult.Error -> {
                    _uiState.update { it.copy(
                        isLoading = false,
                        errorMessage = result.message
                    )}
                }
            }
        }
    }

    fun confirmPasswordReset(oobCode: String, newPw: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.confirmPasswordReset(oobCode, newPw)) {
                is AuthResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, isPasswordResetSuccess = true) }
                    onSuccess()
                }
                is AuthResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun resetResetState() {
        _uiState.update { it.copy(
            isPasswordResetEmailSent = false,
            isPasswordResetSuccess = false,
            errorMessage = null
        )}
    }

    // ────────────────────────────────────────────────────────

    fun logout(onLogout: () -> Unit) {
        auth.signOut()
        sessionManager.logout()
        _uiState.update { AuthUiState() }
        onLogout()
    }

    fun updateProfile(fullname: String, phone: String, dob: String, address: String, onSuccess: () -> Unit) {
        val userId = sessionManager.getUserId()
        val firebaseUid = auth.currentUser?.uid

        viewModelScope.launch {
            try {
                val existing = db.userDao().findById(userId)
                if (existing != null) {
                    db.userDao().update(existing.copy(
                        fullname = fullname, phone = phone, dob = dob, address = address
                    ))
                }

                if (firebaseUid != null) {
                    val updates = mapOf(
                        "fullname" to fullname,
                        "phone" to phone,
                        "dob" to dob,
                        "address" to address
                    )
                    FirestoreService.updateUserProfile(firebaseUid, updates)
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

    fun updatePhotoUri(uri: String) {
        sessionManager.savePhotoUri(uri)
        _uiState.update { it.copy(currentUser = it.currentUser?.copy(photoUri = uri)) }
    }

    fun deleteAccount(onSuccess: () -> Unit) {
        val firebaseUser = auth.currentUser ?: return
        
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                firebaseUser.delete().await()
                FirestoreService.deleteUserCompletely(firebaseUser.uid)
                withContext(Dispatchers.IO) {
                    db.clearAllTables()
                }
                sessionManager.logout()
                _uiState.update { AuthUiState() }
                onSuccess()
            } catch (e: Exception) {
                Log.e("AuthViewModel", "Delete account failed", e)
                val errMsg = e.message ?: ""
                val msg = if (errMsg.contains("recent-login") || errMsg.contains("recent authentication")) {
                    "เพื่อความปลอดภัย โปรดออกจากระบบแล้วเข้าสู่ระบบใหม่อีกครั้งก่อนทำการลบบัญชี"
                } else {
                    "ลบบัญชีไม่สำเร็จ: ${e.message}"
                }
                _uiState.update { it.copy(isLoading = false, errorMessage = msg) }
            }
        }
    }

    fun getPhotoUri(): String = sessionManager.getPhotoUri()

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun setErrorMessage(message: String) {
        _uiState.update { it.copy(errorMessage = message, isLoading = false) }
    }
}
