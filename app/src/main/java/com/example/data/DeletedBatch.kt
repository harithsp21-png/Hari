package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a removed/dispensed batch stored in the LIFO Undo Stack.
 *
 * @property id Auto-generated primary key for stack ordering.
 * @property batchId Original batch ID.
 * @property name Medicine name.
 * @property quantity Quantity at time of removal.
 * @property expiryDate Expiry date string (YYYY-MM-DD).
 * @property barcode Scannable barcode string.
 * @property deletedAt Timestamp of deletion (used for LIFO ordering).
 */
@Entity(tableName = "undo_stack")
data class DeletedBatch(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val batchId: Int,
    val name: String,
    val quantity: Int,
    val expiryDate: String,
    val barcode: String,
    val deletedAt: Long = System.currentTimeMillis()
)
