package com.yourapp.moneyonred.database

import com.google.firebase.firestore.DocumentId

/**
 * Data class สำหรับ Firestore collection "users"
 * ต้องมี no-arg constructor (ค่า default ทุก field) เพื่อให้ toObject() ทำงานได้
 */
data class Users(
    @DocumentId
    val userid: String  = "",
    val email: String   = "",
    val fullname: String = "",
    val phone: String   = "",
    val dob: String     = "",
    val address: String = ""
)

/**
 * Data class สำหรับ Firestore collection "goods"
 */
data class Goods(
    val name: String        = "",
    val description: String = "",
    val price: Double       = 0.0,
    val ownerId: String     = ""
)
