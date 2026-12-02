package com.example.dailybudhealthandreminders.ui.recordatorios

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import com.example.dailybudhealthandreminders.R
import com.example.dailybudhealthandreminders.ZonaTactil
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

private fun LocalDate.aMillisUtc(): Long =
    atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PantallaDesde(
    inicialFecha: String?,
    inicialHora: Int,
    inicialEsAm: Boolean,
    onListo: (String, Int, Boolean) -> Unit,
    onAtras: () -> Unit
) {
    val context = LocalContext.current
    val focus = LocalFocusManager.current
    val ahora = remember { LocalTime.now() }

    var fecha by rememberSaveable { mutableStateOf(inicialFecha ?: LocalDate.now().toString()) }
    var horaTexto by rememberSaveable {
        mutableStateOf(
            if (inicialHora > 0) inicialHora.toString()
            else (((ahora.hour + 11) % 12) + 1).toString()
        )
    }
    var esAm by rememberSaveable {
        mutableStateOf(if (inicialHora > 0) inicialEsAm else ahora.hour < 12)
    }
    var mostrarCalendario by rememberSaveable { mutableStateOf(false) }

    if (mostrarCalendario) {
        val hoyUtc = LocalDate.now().aMillisUtc()
        val estado = rememberDatePickerState(
            initialSelectedDateMillis = LocalDate.parse(fecha).aMillisUtc(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis >= hoyUtc
            }
        )
        DatePickerDialog(
            onDismissRequest = { mostrarCalendario = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        estado.selectedDateMillis?.let { milis ->
                            fecha = Instant.ofEpochMilli(milis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                                .toString()
                        }
                        mostrarCalendario = false
                    }
                ) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarCalendario = false }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = estado)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        Capa(R.drawable.desde_panel, "Desde")

        Capa(R.drawable.desde_caja_fecha)
        TextoEn(
            left = 0.2388f, top = 0.3275f, right = 0.7654f, bottom = 0.3925f,
            texto = formatearFecha(fecha),
            tamano = 0.07f,
            color = ColorNegro
        )
        ZonaTactil(
            left = 0.2388f, top = 0.3275f, right = 0.7654f, bottom = 0.3925f,
            onClick = {
                focus.clearFocus()
                mostrarCalendario = true
            }
        )

        Capa(R.drawable.desde_caja_hora)
        CampoTexto(
            left = 0.236f, top = 0.4637f, right = 0.4874f, bottom = 0.5262f,
            valor = horaTexto,
            onCambio = { nuevo ->
                val valido = nuevo.isEmpty() || (
                    nuevo.length <= 2 &&
                        nuevo.all(Char::isDigit) &&
                        nuevo.first() != '0' &&
                        nuevo.toInt() <= 12
                    )
                if (valido) horaTexto = nuevo
            },
            tamano = 0.075f,
            color = ColorNegro,
            centrado = true,
            teclado = KeyboardType.Number
        )

        Capa(R.drawable.desde_flecha_abajo, "Cambiar am o pm")
        TextoEn(
            left = 0.57f, top = 0.463f, right = 0.75f, bottom = 0.5045f,
            texto = if (esAm) "am" else "pm",
            tamano = 0.07f,
            color = ColorAmPm
        )
        ZonaTactil(
            left = 0.57f, top = 0.455f, right = 0.76f, bottom = 0.545f,
            onClick = { esAm = !esAm }
        )

        Capa(R.drawable.boton_atras, "Atras")
        Capa(R.drawable.boton_listo, "Listo")

        ZonaTactil(
            left = 0.257f, top = 0.6637f, right = 0.9466f, bottom = 0.7419f,
            onClick = {
                val hora = horaTexto.toIntOrNull() ?: 0
                if (hora !in 1..12) {
                    aviso(context, "Escribe una hora del 1 al 12")
                } else {
                    focus.clearFocus()
                    onListo(fecha, hora, esAm)
                }
            }
        )
        ZonaTactil(
            left = 0.0463f, top = 0.6637f, right = 0.2584f, bottom = 0.74f,
            onClick = onAtras
        )
    }
}
