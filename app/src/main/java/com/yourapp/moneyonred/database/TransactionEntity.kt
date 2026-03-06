package com.yourapp.moneyonred.database

import androidx.room.*

// ── เก็บประวัติการโอน/ถอนเงิน ────────────────────────────
@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey
    val id: String,
    val fromId: String,
    val toId: String,
    val fromName: String,
    val toName: String,
    val amount: Double,
    val time: String,
    val type: String = "TRANSFER",   // TRANSFER / TOPUP / WITHDRAW
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface TransactionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(tx: TransactionEntity)

    @Query("SELECT * FROM transactions ORDER BY createdAt DESC")
    suspend fun getAll(): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE fromId = :id OR toId = :id ORDER BY createdAt DESC")
    suspend fun getByPocketId(id: String): List<TransactionEntity>
}
