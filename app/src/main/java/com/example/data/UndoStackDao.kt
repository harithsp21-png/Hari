package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UndoStackDao {
    @Query("SELECT * FROM undo_stack ORDER BY deletedAt DESC LIMIT 20")
    fun getUndoStack(): Flow<List<DeletedBatch>>

    @Query("SELECT * FROM undo_stack ORDER BY deletedAt DESC LIMIT 1")
    suspend fun getTopDeletedBatch(): DeletedBatch?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun pushDeletedBatch(batch: DeletedBatch): Long

    @Query("DELETE FROM undo_stack WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM undo_stack WHERE id NOT IN (SELECT id FROM undo_stack ORDER BY deletedAt DESC LIMIT 20)")
    suspend fun pruneExcessItems()

    @Query("DELETE FROM undo_stack")
    suspend fun clearUndoStack()

    @Query("SELECT COUNT(*) FROM undo_stack")
    suspend fun getStackCount(): Int
}
