package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicineDao {
    @Query("SELECT * FROM medicine_batches ORDER BY batchId ASC")
    fun getAllBatches(): Flow<List<MedicineBatch>>

    @Query("SELECT * FROM medicine_batches ORDER BY expiryDate ASC, batchId ASC")
    fun getAllBatchesFefo(): Flow<List<MedicineBatch>>

    @Query("SELECT * FROM medicine_batches WHERE batchId = :batchId LIMIT 1")
    suspend fun getBatchById(batchId: Int): MedicineBatch?

    @Query("SELECT * FROM medicine_batches WHERE barcode = :barcode LIMIT 1")
    suspend fun getBatchByBarcode(barcode: String): MedicineBatch?

    @Query("SELECT COUNT(*) FROM medicine_batches")
    suspend fun getBatchCount(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertBatch(batch: MedicineBatch)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrReplaceBatch(batch: MedicineBatch)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBatches(batches: List<MedicineBatch>)

    @Update
    suspend fun updateBatch(batch: MedicineBatch)

    @Query("DELETE FROM medicine_batches WHERE batchId = :batchId")
    suspend fun deleteBatchById(batchId: Int)

    @Query("DELETE FROM medicine_batches")
    suspend fun deleteAllBatches()
}
