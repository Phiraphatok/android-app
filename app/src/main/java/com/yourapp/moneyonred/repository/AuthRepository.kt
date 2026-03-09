package com.yourapp.moneyonred.repository

import android.util.Log
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.yourapp.moneyonred.database.AppDatabase
import com.yourapp.moneyonred.database.UserEntity
import com.yourapp.moneyonred.database.Users
import com.yourapp.moneyonred.service.FirestoreService
import com.yourapp.moneyonred.util.PasswordHashUtil
import kotlinx.coroutines.tasks.await

sealed class AuthResult {
    data class Success(val user: UserEntity) : AuthResult()
    data class Error(val message: String)    : AuthResult()
}

class AuthRepository(private val db: AppDatabase) {

    private val auth = FirebaseAuth.getInstance()

    suspend fun register(
        email: String,
        password: String,
        fullname: String,
        phone: String,
        dob: String,
        address: String
    ): AuthResult {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val uid = result.user?.uid ?: throw Exception("ไม่สามารถสร้างบัญชีได้")

            val firestoreUser = Users(
                userid = uid,
                email = email.lowercase(),
                fullname = fullname,
                phone = phone,
                dob = dob,
                address = address
            )
            FirestoreService.saveUser(firestoreUser)

            val newUser = UserEntity(
                email        = email.lowercase(),
                passwordHash = PasswordHashUtil.hash(password),
                fullname     = fullname,
                phone        = phone,
                dob          = dob,
                address      = address,
                photoUri     = ""
            )
            val newLocalId = db.userDao().insert(newUser)
            val saved = db.userDao().findById(newLocalId.toInt()) 
                ?: throw Exception("ไม่สามารถดึงข้อมูลผู้ใช้จากฐานข้อมูลท้องถิ่นได้")

            AuthResult.Success(saved)
        } catch (e: FirebaseAuthUserCollisionException) {
            AuthResult.Error("อีเมลนี้ถูกใช้งานไปแล้ว")
        } catch (e: Exception) {
            AuthResult.Error(e.message ?: "เกิดข้อผิดพลาดในการลงทะเบียน")
        }
    }

    suspend fun login(email: String, password: String): AuthResult {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val uid = result.user?.uid ?: throw Exception("Login failed")

            return syncUserWithRoom(uid, email, password)
        } catch (e: FirebaseAuthInvalidUserException) {
            AuthResult.Error("ไม่พบอีเมลนี้ในระบบ")
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            AuthResult.Error("รหัสผ่านไม่ถูกต้อง")
        } catch (e: Exception) {
            AuthResult.Error(e.message ?: "เข้าสู่ระบบล้มเหลว")
        }
    }

    suspend fun signInWithGoogle(credential: AuthCredential): AuthResult {
        return try {
            val result = auth.signInWithCredential(credential).await()
            val firebaseUser = result.user ?: throw Exception("Google sign in failed")
            val uid = firebaseUser.uid
            val email = firebaseUser.email ?: ""

            var firestoreUser = FirestoreService.getUser(uid)
            if (firestoreUser == null) {
                firestoreUser = Users(
                    userid = uid,
                    email = email.lowercase(),
                    fullname = firebaseUser.displayName ?: "User",
                    phone = firebaseUser.phoneNumber ?: "",
                    photoUri = firebaseUser.photoUrl?.toString() ?: ""
                )
                FirestoreService.saveUser(firestoreUser)
            }

            var localUser = db.userDao().findByEmail(email.lowercase())
            if (localUser == null) {
                val newUser = UserEntity(
                    email = email.lowercase(),
                    passwordHash = "", 
                    fullname = firestoreUser.fullname,
                    phone = firestoreUser.phone,
                    photoUri = firestoreUser.photoUri
                )
                db.userDao().insert(newUser)
                localUser = db.userDao().findByEmail(email.lowercase())
            }

            if (localUser != null) AuthResult.Success(localUser)
            else AuthResult.Error("ไม่สามารถสร้างบัญชีผู้ใช้ในเครื่องได้")
        } catch (e: Exception) {
            Log.e("AuthRepository", "Google Sign-In Error", e)
            AuthResult.Error(e.message ?: "Google Sign-In failed")
        }
    }

    suspend fun sendPasswordResetEmail(email: String): AuthResult {
        return try {
            auth.sendPasswordResetEmail(email).await()
            AuthResult.Success(UserEntity(email = email))
        } catch (e: Exception) {
            AuthResult.Error(e.message ?: "ไม่สามารถส่งอีเมลรีเซ็ตรหัสผ่านได้")
        }
    }

    /**
     * ฟังก์ชันสำหรับยืนยันการเปลี่ยนรหัสผ่านใหม่ (ใช้ร่วมกับ Deep Link oobCode)
     */
    suspend fun confirmPasswordReset(code: String, newPassword: String): AuthResult {
        return try {
            auth.confirmPasswordReset(code, newPassword).await()
            AuthResult.Success(UserEntity())
        } catch (e: Exception) {
            AuthResult.Error("รหัสยืนยันหมดอายุหรือรหัสผ่านใหม่ไม่ถูกต้อง: ${e.message}")
        }
    }

    private suspend fun syncUserWithRoom(uid: String, email: String, password: String): AuthResult {
        var localUser = db.userDao().findByEmail(email.lowercase())
        if (localUser == null) {
            val firestoreUser = FirestoreService.getUser(uid)
            if (firestoreUser != null) {
                val newUser = UserEntity(
                    email = firestoreUser.email,
                    passwordHash = if (password.isNotEmpty()) PasswordHashUtil.hash(password) else "",
                    fullname = firestoreUser.fullname,
                    phone = firestoreUser.phone,
                    photoUri = firestoreUser.photoUri
                )
                db.userDao().insert(newUser)
                localUser = db.userDao().findByEmail(email.lowercase())
            } else return AuthResult.Error("ไม่พบข้อมูลโปรไฟล์ในระบบ (UID: $uid)")
        }
        return if (localUser != null) AuthResult.Success(localUser)
        else AuthResult.Error("ไม่พบข้อมูลผู้ใช้ในเครื่อง")
    }
}
