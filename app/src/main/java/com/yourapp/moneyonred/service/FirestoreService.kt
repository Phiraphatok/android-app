package com.yourapp.moneyonred.service

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import com.yourapp.moneyonred.database.Users
import com.yourapp.moneyonred.database.Goods
import kotlinx.coroutines.tasks.await

object FirestoreService {
    private const val USERS_COLLECTION = "users"
    private const val GOODS_COLLECTION = "goods"

    private val db: FirebaseFirestore by lazy {
        Firebase.firestore
    }

    /**
     * Adds or updates a user in the Firestore 'users' collection.
     */
    suspend fun saveUser(user: Users): Boolean {
        return try {
            db.collection(USERS_COLLECTION).document(user.userid).set(user).await()
            true
        } catch (e: Exception) {
            Log.e("FirestoreService", "Error saving user: ", e)
            false
        }
    }

    /**
     * Adds a new good to the Firestore 'goods' collection.
     */
    suspend fun addGood(good: Goods): String? {
        return try {
            val documentReference = db.collection(GOODS_COLLECTION).add(good).await()
            documentReference.id
        } catch (e: Exception) {
            Log.e("FirestoreService", "Error adding good: ", e)
            null
        }
    }

    /**
     * Retrieves a user from the 'users' collection by their ID.
     */
    suspend fun getUser(userId: String): Users? {
        return try {
            val document = db.collection(USERS_COLLECTION).document(userId).get().await()
            // ✅ แก้ type mismatch: ใช้ toObject(Class<T>) แทน toObject(KClass)
            document.toObject(Users::class.java)
        } catch (e: Exception) {
            Log.e("FirestoreService", "Error getting user: ", e)
            null
        }
    }
}
