package com.zencard.app.data

import android.content.Context
import androidx.room.*
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [CardEntity::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cardDao(): CardDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "zencard_db"
                )
                .fallbackToDestructiveMigration()
                .addCallback(SeedDatabaseCallback(context.applicationContext))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    /**
     * Pre-populate the database with built-in theories.csv on first creation.
     */
    private class SeedDatabaseCallback(
        private val context: Context
    ) : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            seedData()
        }

        override fun onDestructiveMigration(db: SupportSQLiteDatabase) {
            super.onDestructiveMigration(db)
            seedData()
        }

        private fun seedData() {
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    seedFromAssets(database.cardDao())
                }
            }
        }

        private suspend fun seedFromAssets(cardDao: CardDao) {
            try {
                val csvContent = context.assets.open("theories.csv")
                    .bufferedReader()
                    .use { it.readText() }
                val result = CsvParser.parseBuiltInCsv(csvContent)
                if (result.success.isNotEmpty()) {
                    cardDao.insertCards(result.success)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
