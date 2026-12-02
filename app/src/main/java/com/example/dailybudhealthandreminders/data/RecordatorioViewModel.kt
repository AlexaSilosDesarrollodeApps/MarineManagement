package com.example.dailybudhealthandreminders.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RecordatorioViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.obtener(app).recordatorioDao()

    val recordatorios: StateFlow<List<Recordatorio>> = dao.obtenerTodos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun agregar(
        titulo: String,
        cadaCantidad: Int,
        cadaUnidad: String,
        fecha: String,
        hora: Int,
        esAm: Boolean,
        onInserted: (Long) -> Unit = {}
    ) {
        viewModelScope.launch {
            val id = dao.insertar(
                Recordatorio(
                    titulo = titulo,
                    cadaCantidad = cadaCantidad,
                    cadaUnidad = cadaUnidad,
                    fecha = fecha,
                    hora = hora,
                    esAm = esAm
                )
            )
            onInserted(id)
        }
    }

    fun actualizar(
        id: Int,
        titulo: String,
        cadaCantidad: Int,
        cadaUnidad: String,
        fecha: String,
        hora: Int,
        esAm: Boolean
    ) {
        viewModelScope.launch {
            dao.actualizar(
                Recordatorio(
                    id = id,
                    titulo = titulo,
                    cadaCantidad = cadaCantidad,
                    cadaUnidad = cadaUnidad,
                    fecha = fecha,
                    hora = hora,
                    esAm = esAm
                )
            )
        }
    }

    fun eliminar(recordatorio: Recordatorio) {
        viewModelScope.launch { dao.eliminar(recordatorio) }
    }
}
