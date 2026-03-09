package com.yourapp.moneyonred.service

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import com.yourapp.moneyonred.database.Users
import com.yourapp.moneyonred.database.Goods
import kotlinx.coroutines.tasks.await
import com.google.firebase.auth.FirebaseAuth
import com.yourapp.moneyonred.database.PocketModel
import com.yourapp.moneyonred.database.TransactionModel

object FirestoreService {
    private const val USERS_COLLECTION = "users"
    private const val GOODS_COLLECTION = "goods"
    private const val POCKETS_COLLECTION = "pockets"
    private const val TRANSACTIONS_COLLECTION = "transactions"

    private val auth: FirebaseAuth by lazy {
        FirebaseAuth.getInstance()
    }

    private val currentUserId: String? get() = auth.currentUser?.uid

    private val db: FirebaseFirestore by lazy {
        Firebase.firestore
    }

    suspend fun saveUser(user: Users): Boolean {
        return try {
            db.collection(USERS_COLLECTION).document(user.userid).set(user).await()
            true
        } catch (e: Exception) {
            Log.e("FirestoreService", "Error saving user: ", e)
            false
        }
    }

    suspend fun updateUserProfile(userId: String, updates: Map<String, Any?>): Boolean {
        return try {
            db.collection(USERS_COLLECTION).document(userId).update(updates).await()
            true
        } catch (e: Exception) {
            Log.e("FirestoreService", "Error updating user profile: ", e)
            false
        }
    }

    suspend fun getUser(userId: String): Users? {
        return try {
            val document = db.collection(USERS_COLLECTION).document(userId).get().await()
            document.toObject(Users::class.java)
        } catch (e: Exception) {
            Log.e("FirestoreService", "Error getting user: ", e)
            null
        }
    }

    /**
     * ลบข้อมูลผู้ใช้ทั้งหมด รวมถึง Pockets และ Transactions ใน Firestore
     */
    suspend fun deleteUserCompletely(userId: String): Boolean {
        return try {
            val userDocRef = db.collection(USERS_COLLECTION).document(userId)

            // 1. ลบข้อมูลใน sub-collection "pockets"
            val pockets = userDocRef.collection(POCKETS_COLLECTION).get().await()
            for (doc in pockets.documents) {
                doc.reference.delete().await()
            }

            // 2. ลบข้อมูลใน sub-collection "transactions"
            val transactions = userDocRef.collection(TRANSACTIONS_COLLECTION).get().await()
            for (doc in transactions.documents) {
                doc.reference.delete().await()
            }

            // 3. ลบเอกสารผู้ใช้หลัก
            userDocRef.delete().await()
            
            true
        } catch (e: Exception) {
            Log.e("FirestoreService", "Error deleting user completely: ", e)
            false
        }
    }

    suspend fun deleteUser(userId: String): Boolean {
        return try {
            db.collection(USERS_COLLECTION).document(userId).delete().await()
            true
        } catch (e: Exception) {
            Log.e("FirestoreService", "Error deleting user: ", e)
            false
        }
    }

    suspend fun savePocket(pocket: PocketModel): Boolean {
        val uid = currentUserId ?: return false
        return try {
            db.collection(USERS_COLLECTION).document(uid)
                .collection(POCKETS_COLLECTION).document(pocket.id)
                .set(pocket).await()
            true
        } catch (e: Exception) {
            Log.e("FirestoreService", "Error saving pocket", e)
            false
        }
    }

    suspend fun saveTransaction(tx: TransactionModel): Boolean {
        val uid = currentUserId ?: return false
        return try {
            db.collection(USERS_COLLECTION).document(uid)
                .collection(TRANSACTIONS_COLLECTION).document(tx.id)
                .set(tx).await()
            true
        } catch (e: Exception) {
            Log.e("FirestoreService", "Error saving transaction", e)
            false
        }
    }
}
