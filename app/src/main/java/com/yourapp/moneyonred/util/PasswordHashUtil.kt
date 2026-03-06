package com.yourapp.moneyonred.util

import java.security.MessageDigest

/**
 * PasswordHashUtil — SHA-256 password hashing utility
 *
 * ใช้ SHA-256 + Salt เพื่อความปลอดภัย
 * Production: ควรใช้ BCrypt หรือ Firebase Auth แทนครับ
 */
object PasswordHashUtil {

    // ── Hash password ด้วย SHA-256 + salt ────────────────
    fun hash(password: String, salt: String = "MONEYONRED_SALT_2024"): String {
        val input = "$salt$password$salt"
        val bytes = MessageDigest
            .getInstance("SHA-256")
            .digest(input.toByteArray(Charsets.UTF_8))
        // แปลง byte array เป็น hex string
        return bytes.joinToString("") { "%02x".format(it) }
    }

    // ── ตรวจสอบรหัสผ่านกับ hash ──────────────────────────
    fun verify(plainPassword: String, hashedPassword: String): Boolean {
        return hash(plainPassword) == hashedPassword
    }
}

/**
 * ── UserCredentialStore — เก็บ credentials ชั่วคราว ──────
 * Production: ใช้ Firebase Auth หรือ Room Database แทน
 *
 * ใช้ object เพื่อให้ state คงอยู่ตลอด app session
 */
object UserCredentialStore {
    // email → hashedPassword
    private val store = mutableMapOf<String, String>()

    fun register(email: String, plainPassword: String): Boolean {
        if (store.containsKey(email.lowercase())) return false // email ซ้ำ
        store[email.lowercase()] = PasswordHashUtil.hash(plainPassword)
        return true
    }

    fun login(email: String, plainPassword: String): Boolean {
        val storedHash = store[email.lowercase()] ?: return false
        return PasswordHashUtil.verify(plainPassword, storedHash)
    }

    fun isEmailTaken(email: String): Boolean {
        return store.containsKey(email.lowercase())
    }

    // ── สำหรับ Preview / Testing — เพิ่ม mock user ───────
    fun seedPreviewUser() {
        if (!store.containsKey("demo@test.com")) {
            store["demo@test.com"] = PasswordHashUtil.hash("password123")
        }
    }
}
