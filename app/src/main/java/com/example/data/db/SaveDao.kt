package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SaveDao {
    @Query("SELECT * FROM save_slots WHERE slotId = 1 LIMIT 1")
    fun observePrimarySave(): Flow<SaveSlotEntity?>

    @Query("SELECT * FROM save_slots WHERE slotId = 1 LIMIT 1")
    suspend fun getPrimarySave(): SaveSlotEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSave(save: SaveSlotEntity)

    @Query("DELETE FROM save_slots")
    suspend fun clearSaves()
}
