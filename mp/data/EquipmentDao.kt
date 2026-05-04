package com.example.mp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EquipmentDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(list: List<Equipment>)

    @Query("SELECT * FROM equipment ORDER BY kks ASC")
    fun getAll(): Flow<List<Equipment>>

    @Query("""
        SELECT * FROM equipment WHERE (
            kks LIKE '%' || :query || '%' OR
            extraCode LIKE '%' || :query || '%' OR
            name LIKE '%' || :query || '%' OR
            control LIKE '%' || :query || '%' OR
            powerFrom LIKE '%' || :query || '%' OR
            location LIKE '%' || :query || '%' OR
            svgId LIKE '%' || :query || '%'
        )
        ORDER BY kks ASC
    """)
    fun search(query: String): Flow<List<Equipment>>
}