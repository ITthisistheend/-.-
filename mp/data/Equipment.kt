package com.example.mp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "equipment")
data class Equipment(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val kks: String,
    val extraCode: String,
    val name: String,
    val control: String,
    val powerFrom: String,
    val motor: String,
    val location: String,
    val svgId: String,
    val mapFile: String = "floor_0m.svg"
)
{
    val hasPhoto: Boolean
        get() = svgId.isNotBlank() && svgId != "nan"
}