package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [MedicineBatch::class, DeletedBatch::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun medicineDao(): MedicineDao
    abstract fun undoStackDao(): UndoStackDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val SAMPLE_BATCHES = listOf(
            MedicineBatch(
                batchId = 101,
                name = "Paracetamol",
                quantity = 20,
                expiryDate = "2026-12-31",
                barcode = "101"
            ),
            MedicineBatch(
                batchId = 102,
                name = "Cetirizine",
                quantity = 15,
                expiryDate = "2027-05-15",
                barcode = "102"
            ),
            MedicineBatch(
                batchId = 103,
                name = "ORS Powder",
                quantity = 10,
                expiryDate = "2026-11-20",
                barcode = "103"
            ),
            MedicineBatch(
                batchId = 104,
                name = "Amoxicillin",
                quantity = 12,
                expiryDate = "2027-01-25",
                barcode = "104"
            )
        )

        fun getInstance(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "medicine_fefo_inventory.db"
                )
                    .addCallback(DatabaseCallback(scope))
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateInitialData(database.medicineDao())
                    }
                }
            }

            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                // Also ensure if table is empty, we populate initial data
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        val count = database.medicineDao().getBatchCount()
                        if (count == 0) {
                            populateInitialData(database.medicineDao())
                        }
                    }
                }
            }

            private suspend fun populateInitialData(dao: MedicineDao) {
                dao.insertBatches(SAMPLE_BATCHES)
            }
        }
    }
}
