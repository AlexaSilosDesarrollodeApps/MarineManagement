package com.example.dailybudhealthandreminders.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recordatorios")
data class Recordatorio(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titulo: String,
    val cadaCantidad: Int,
    val cadaUnidad: String,
    val fecha: String,
    val hora: Int,
    val esAm: Boolean
)
