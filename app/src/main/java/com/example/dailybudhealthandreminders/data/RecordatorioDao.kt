package com.example.dailybudhealthandreminders.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RecordatorioDao {

    @Query("SELECT * FROM recordatorios ORDER BY id")
    fun obtenerTodos(): Flow<List<Recordatorio>>

    @Insert
    suspend fun insertar(recordatorio: Recordatorio): Long

    @Update
    suspend fun actualizar(recordatorio: Recordatorio)

    @Delete
    suspend fun eliminar(recordatorio: Recordatorio)
}
