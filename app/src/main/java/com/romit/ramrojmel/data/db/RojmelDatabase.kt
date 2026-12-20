package com.romit.ramrojmel.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.romit.ramrojmel.data.security.KeystoreManager
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory

@Database(
    entities = [TransactionEntity::class, WalletEntity::class, BudgetEntity::class, LoanEntity::class, ChitFundEntity::class],
    version = 1,
    exportSchema = false
)
abstract class RojmelDatabase : RoomDatabase() {
    abstract fun dao(): TransactionDao

    companion object {
        @Volatile private var INSTANCE: RojmelDatabase? = null

        fun getInstance(context: Context): RojmelDatabase {
            return INSTANCE ?: synchronized(this) {
                val passphrase = KeystoreManager.getDatabasePassphrase(context)
                val factory = SupportOpenHelperFactory(passphrase)
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RojmelDatabase::class.java,
                    "ram_rojmel_encrypted.db"
                ).openHelperFactory(factory).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
