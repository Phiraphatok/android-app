package com.yourapp.moneyonred.database

import com.google.firebase.firestore.PropertyName

/**
 * Firestore User Model
 */
data class Users(
    val userid: String = "",
    val email: String = "",
    val fullname: String = "",
    val phone: String = "",
    val dob: String = "",
    val address: String = "",
    val photoUri: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Firestore Goods Model
 */
data class Goods(
    val id: String = "",
    val name: String = "",
    val price: Double = 0.0,
    val imageUrl: String = "",
    val description: String = ""
)

/**
 * Firestore Pocket Model
 */
data class PocketModel(
    val id: String = "",
    val name: String = "",
    val amount: Double = 0.0,
    val emoji: String = "",
    val isShared: Boolean = false,
    val imageUri: String? = null,
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Firestore Transaction Model
 */
data class TransactionModel(
    val id: String = "",
    val fromId: String = "",
    val toId: String = "",
    val fromName: String = "",
    val toName: String = "",
    val amount: Double = 0.0,
    val time: String = "",
    val type: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
