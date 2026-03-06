package com.yourapp.moneyonred.repository

import com.yourapp.moneyonred.database.AppDatabase
import com.yourapp.moneyonred.database.UserEntity
import com.yourapp.moneyonred.util.PasswordHashUtil

/**
 * AuthResult — ผลลัพธ์จากทุก auth operation
 */
sealed class AuthResult {
    data class Success(val user: UserEntity) : AuthResult()
    data class Error(val message: String)    : AuthResult()
}

/**
 * AuthRepository — logic การ auth ทั้งหมดอยู่ที่นี่
 *
 * ตอนนี้: ใช้ Room (local database)
 * อนาคต: เพิ่ม Firebase branch โดยไม่กระทบ ViewModel และ UI
 */
class AuthRepository(private val db: AppDatabase) {

    // ── Register ──────────────────────────────────────────
    suspend fun register(
        email: String,
        password: String,
        fullname: String,
        phone: String,
        dob: String,
        address: String
    ): AuthResult {
        // 1. ตรวจสอบ email ซ้ำ
        if (db.userDao().isEmailTaken(email.lowercase())) {
            return AuthResult.Error("อีเมลนี้ถูกใช้งานแล้ว")
        }

        // 2. Hash รหัสผ่านก่อนเก็บ
        val hashed = PasswordHashUtil.hash(password)

        // 3. สร้าง UserEntity แล้ว insert ลง Room
        val newUser = UserEntity(
            email        = email.lowercase(),
            passwordHash = hashed,
            fullname     = fullname,
            phone        = phone,
            dob          = dob,
            address      = address
        )

        return try {
            val newId = db.userDao().insert(newUser)
            val saved = db.userDao().findById(newId.toInt())!!
            AuthResult.Success(saved)
        } catch (e: Exception) {
            AuthResult.Error("เกิดข้อผิดพลาด: ${e.message}")
        }

        // ── TODO: Firebase Auth (อนาคต) ──────────────────
        // return try {
        //     val result = Firebase.auth
        //         .createUserWithEmailAndPassword(email, password)
        //         .await()
        //     val uid = result.user?.uid ?: throw Exception("No UID")
        //     // บันทึกข้อมูลเพิ่มเติมลง Firestore
        //     Firebase.firestore.collection("users").document(uid)
        //         .set(mapOf("fullname" to fullname, "phone" to phone))
        //         .await()
        //     AuthResult.Success(...)
        // } catch (e: Exception) {
        //     AuthResult.Error(e.message ?: "Register failed")
        // }
    }

    // ── Login ─────────────────────────────────────────────
    suspend fun login(email: String, password: String): AuthResult {
        val user = db.userDao().findByEmail(email.lowercase())
            ?: return AuthResult.Error("ไม่พบบัญชีนี้ในระบบ")

        val isValid = PasswordHashUtil.verify(password, user.passwordHash)
        return if (isValid) {
            AuthResult.Success(user)
        } else {
            AuthResult.Error("รหัสผ่านไม่ถูกต้อง")
        }

        // ── TODO: Firebase Auth (อนาคต) ──────────────────
        // return try {
        //     Firebase.auth.signInWithEmailAndPassword(email, password).await()
        //     val firebaseUser = Firebase.auth.currentUser!!
        //     AuthResult.Success(...)
        // } catch (e: Exception) {
        //     AuthResult.Error("อีเมลหรือรหัสผ่านไม่ถูกต้อง")
        // }
    }

    // ── Login with Google (เตรียมไว้สำหรับอนาคต) ──────────
    // suspend fun loginWithGoogle(idToken: String): AuthResult {
    //     val credential = GoogleAuthProvider.getCredential(idToken, null)
    //     return try {
    //         val result = Firebase.auth.signInWithCredential(credential).await()
    //         AuthResult.Success(...)
    //     } catch (e: Exception) {
    //         AuthResult.Error(e.message ?: "Google login failed")
    //     }
    // }
}
