package com.example.dailybudhealthandreminders.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "eventos_calendario")
data class EventoCalendario(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titulo: String,
    val fecha: String,
    val hora: Int,
    val minuto: Int,
    val esAm: Boolean
)
