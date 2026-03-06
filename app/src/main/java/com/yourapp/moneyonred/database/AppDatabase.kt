package com.yourapp.moneyonred.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities  = [
        UserEntity::class,
        TransactionEntity::class,
        PocketEntity::class
    ],
    version   = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun transactionDao(): TransactionDao
    abstract fun pocketDao(): PocketDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // ── Migration 2 → 3: เพิ่ม column type ใน transactions ──
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE transactions ADD COLUMN type TEXT NOT NULL DEFAULT 'TRANSFER'"
                )
            }
        }

        // ── Migration 3 → 4: เพิ่ม column photoUri ใน users ────
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE users ADD COLUMN photoUri TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "moneyonred.db"
                )
                .addMigrations(MIGRATION_2_3, MIGRATION_3_4)  // ✅ ไม่ reset DB
                .build()
                .also { INSTANCE = it }
            }
        }
    }
}
