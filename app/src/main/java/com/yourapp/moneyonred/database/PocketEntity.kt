package com.yourapp.moneyonred.database

import androidx.room.*

// ── เก็บ pocket data (ชื่อ, ยอดเงิน) ────────────────────
@Entity(tableName = "pockets")
data class PocketEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val amount: Double,
    val emoji: String,
    val isShared: Boolean = false,
    val imageUri: String? = null,          // ✅ รูปภาพ pocket
    val updatedAt: Long = System.currentTimeMillis()
)

@Dao
interface PocketDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(pocket: PocketEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(pockets: List<PocketEntity>)

    @Query("SELECT * FROM pockets WHERE isShared = 0")
    suspend fun getMyPockets(): List<PocketEntity>

    @Query("SELECT * FROM pockets WHERE isShared = 1")
    suspend fun getSharedPockets(): List<PocketEntity>

    @Query("SELECT * FROM pockets WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): PocketEntity?

    @Query("DELETE FROM pockets WHERE id = :id")
    suspend fun deleteById(id: String)

    // เก็บ cashbox amount แยก (id = "cashbox")
    @Query("SELECT * FROM pockets WHERE id = 'cashbox' LIMIT 1")
    suspend fun getCashbox(): PocketEntity?
}
