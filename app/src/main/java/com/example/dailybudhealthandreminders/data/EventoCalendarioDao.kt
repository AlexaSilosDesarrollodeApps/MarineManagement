package com.example.dailybudhealthandreminders.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface EventoCalendarioDao {
    @Insert
    suspend fun insertar(evento: EventoCalendario): Long

    @Query("DELETE FROM eventos_calendario WHERE id = :id")
    suspend fun eliminarPorId(id: Int)
}
