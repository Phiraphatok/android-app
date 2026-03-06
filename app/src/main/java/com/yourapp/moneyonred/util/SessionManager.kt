package com.yourapp.moneyonred.util

import android.content.Context

class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREF_NAME     = "moneyonred_session"
        private const val KEY_IS_LOGGED = "is_logged_in"
        private const val KEY_USER_ID   = "user_id"
        private const val KEY_EMAIL     = "email"
        private const val KEY_FULLNAME  = "fullname"
        private const val KEY_PHONE     = "phone"       // ✅ เพิ่ม
        private const val KEY_DOB       = "dob"         // ✅ เพิ่ม
        private const val KEY_ADDRESS   = "address"     // ✅ เพิ่ม
        private const val KEY_PHOTO_URI = "photo_uri"   // ✅ เพิ่ม
    }

    fun saveSession(userId: Int, email: String, fullname: String,
                    phone: String = "", dob: String = "", address: String = "") {
        prefs.edit()
            .putBoolean(KEY_IS_LOGGED, true)
            .putInt(KEY_USER_ID, userId)
            .putString(KEY_EMAIL, email)
            .putString(KEY_FULLNAME, fullname)
            .putString(KEY_PHONE, phone)
            .putString(KEY_DOB, dob)
            .putString(KEY_ADDRESS, address)
            .apply()
    }

    fun updateProfile(fullname: String, phone: String, dob: String, address: String) {
        prefs.edit()
            .putString(KEY_FULLNAME, fullname)
            .putString(KEY_PHONE, phone)
            .putString(KEY_DOB, dob)
            .putString(KEY_ADDRESS, address)
            .apply()
    }

    fun savePhotoUri(uri: String) {
        prefs.edit().putString(KEY_PHOTO_URI, uri).apply()
    }

    fun isLoggedIn(): Boolean  = prefs.getBoolean(KEY_IS_LOGGED, false)
    fun getUserId(): Int        = prefs.getInt(KEY_USER_ID, -1)
    fun getEmail(): String      = prefs.getString(KEY_EMAIL, "") ?: ""
    fun getFullname(): String   = prefs.getString(KEY_FULLNAME, "") ?: ""
    fun getPhone(): String      = prefs.getString(KEY_PHONE, "") ?: ""
    fun getDob(): String        = prefs.getString(KEY_DOB, "") ?: ""
    fun getAddress(): String    = prefs.getString(KEY_ADDRESS, "") ?: ""
    fun getPhotoUri(): String   = prefs.getString(KEY_PHOTO_URI, "") ?: ""

    fun logout() {
        prefs.edit()
            .putBoolean(KEY_IS_LOGGED, false)
            .apply() }
}
