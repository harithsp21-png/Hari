package com.example.data

import kotlinx.coroutines.flow.Flow

class MedicineRepository(
    private val medicineDao: MedicineDao,
    private val undoStackDao: UndoStackDao
) {
    val allBatches: Flow<List<MedicineBatch>> = medicineDao.getAllBatches()
    val allBatchesFefo: Flow<List<MedicineBatch>> = medicineDao.getAllBatchesFefo()
    val undoStack: Flow<List<DeletedBatch>> = undoStackDao.getUndoStack()

    suspend fun getBatchById(batchId: Int): MedicineBatch? {
        return medicineDao.getBatchById(batchId)
    }

    suspend fun getBatchByBarcode(barcode: String): MedicineBatch? {
        val trimmed = barcode.trim()
        val directMatch = medicineDao.getBatchByBarcode(trimmed)
        if (directMatch != null) return directMatch

        // Also check if barcode is numeric and matches batchId
        val numericId = trimmed.toIntOrNull()
        if (numericId != null) {
            return medicineDao.getBatchById(numericId)
        }
        return null
    }

    suspend fun addBatch(batch: MedicineBatch): Result<Unit> {
        val existing = medicineDao.getBatchById(batch.batchId)
        if (existing != null) {
            return Result.failure(IllegalArgumentException("Batch ID #${batch.batchId} already exists in inventory."))
        }
        medicineDao.insertBatch(batch)
        return Result.success(Unit)
    }

    suspend fun updateBatch(batch: MedicineBatch) {
        medicineDao.updateBatch(batch)
    }

    suspend fun deleteBatch(batchId: Int): DeletedBatch? {
        val batch = medicineDao.getBatchById(batchId) ?: return null
        val deletedEntry = DeletedBatch(
            batchId = batch.batchId,
            name = batch.name,
            quantity = batch.quantity,
            expiryDate = batch.expiryDate,
            barcode = batch.barcode,
            deletedAt = System.currentTimeMillis()
        )
        // Delete from inventory
        medicineDao.deleteBatchById(batchId)
        // Push to undo stack
        undoStackDao.pushDeletedBatch(deletedEntry)
        // Keep max 20 items in stack
        undoStackDao.pruneExcessItems()
        return deletedEntry
    }

    suspend fun dispenseQuantity(batchId: Int, amount: Int): Pair<MedicineBatch?, DeletedBatch?> {
        val batch = medicineDao.getBatchById(batchId) ?: return Pair(null, null)
        val newQty = (batch.quantity - amount).coerceAtLeast(0)
        return if (newQty == 0) {
            val deleted = deleteBatch(batchId)
            Pair(null, deleted)
        } else {
            val updated = batch.copy(quantity = newQty)
            medicineDao.updateBatch(updated)
            Pair(updated, null)
        }
    }

    suspend fun undoLastRemoval(): MedicineBatch? {
        val topDeleted = undoStackDao.getTopDeletedBatch() ?: return null
        val restoredBatch = MedicineBatch(
            batchId = topDeleted.batchId,
            name = topDeleted.name,
            quantity = topDeleted.quantity,
            expiryDate = topDeleted.expiryDate,
            barcode = topDeleted.barcode
        )
        // Restore to inventory
        medicineDao.insertOrReplaceBatch(restoredBatch)
        // Pop from undo stack
        undoStackDao.deleteById(topDeleted.id)
        return restoredBatch
    }

    suspend fun restoreSpecificDeleted(deletedBatch: DeletedBatch): MedicineBatch {
        val restored = MedicineBatch(
            batchId = deletedBatch.batchId,
            name = deletedBatch.name,
            quantity = deletedBatch.quantity,
            expiryDate = deletedBatch.expiryDate,
            barcode = deletedBatch.barcode
        )
        medicineDao.insertOrReplaceBatch(restored)
        undoStackDao.deleteById(deletedBatch.id)
        return restored
    }

    suspend fun clearUndoStack() {
        undoStackDao.clearUndoStack()
    }

    suspend fun resetToSampleData() {
        medicineDao.deleteAllBatches()
        medicineDao.insertBatches(AppDatabase.SAMPLE_BATCHES)
        undoStackDao.clearUndoStack()
    }
}
