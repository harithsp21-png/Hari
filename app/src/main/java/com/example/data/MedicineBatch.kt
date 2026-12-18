package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents an individual medicine inventory batch.
 *
 * @property batchId Unique numerical identifier for the batch (e.g. 101).
 * @property name Medicine name (max 40 characters).
 * @property quantity Current non-negative stock count.
 * @property expiryDate Expiry date stored in ISO format (YYYY-MM-DD) for clean sorting.
 * @property barcode Optional barcode or QR string for quick scanning.
 * @property createdAt Timestamp when the batch was recorded.
 */
@Entity(tableName = "medicine_batches")
data class MedicineBatch(
    @PrimaryKey
    val batchId: Int,
    val name: String,
    val quantity: Int,
    val expiryDate: String, // YYYY-MM-DD
    val barcode: String = batchId.toString(),
    val createdAt: Long = System.currentTimeMillis()
)
