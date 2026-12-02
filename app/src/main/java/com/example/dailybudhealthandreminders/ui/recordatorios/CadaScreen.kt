package com.example.dailybudhealthandreminders.ui.recordatorios

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import com.example.dailybudhealthandreminders.R
import com.example.dailybudhealthandreminders.ZonaTactil

@Composable
internal fun PantallaCada(
    inicialCantidad: Int,
    inicialUnidad: Unidad,
    onListo: (Int, Unidad) -> Unit,
    onAtras: () -> Unit
) {
    val context = LocalContext.current
    val focus = LocalFocusManager.current
    val unidades = Unidad.entries

    var cantidad by rememberSaveable {
        mutableStateOf(if (inicialCantidad > 0) inicialCantidad.toString() else "")
    }
    var unidadIndice by rememberSaveable { mutableStateOf(inicialUnidad.ordinal) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        Capa(R.drawable.cada_panel, "Cada")
        Capa(R.drawable.cada_caja_numero)

        CampoTexto(
            left = 0.2317f, top = 0.2762f, right = 0.7584f, bottom = 0.3412f,
            valor = cantidad,
            onCambio = { nuevo ->
                if (nuevo.length <= 4 && nuevo.all(Char::isDigit)) cantidad = nuevo
            },
            tamano = 0.072f,
            color = ColorNegro,
            centrado = true,
            teclado = KeyboardType.Number
        )

        when (unidades[unidadIndice]) {
            Unidad.Dias -> Capa(R.drawable.cada_unidad_dias, "Dias")
            Unidad.Horas -> Capa(R.drawable.cada_unidad_horas, "Horas")
            Unidad.Minutos -> Capa(R.drawable.cada_unidad_minutos, "Minutos")
        }

        Capa(R.drawable.cada_flecha_izquierda, "Anterior")
        Capa(R.drawable.cada_flecha_derecha, "Siguiente")

        ZonaTactil(
            left = 0.10f, top = 0.37f, right = 0.25f, bottom = 0.46f,
            onClick = { unidadIndice = (unidadIndice - 1 + unidades.size) % unidades.size }
        )
        ZonaTactil(
            left = 0.75f, top = 0.37f, right = 0.90f, bottom = 0.46f,
            onClick = { unidadIndice = (unidadIndice + 1) % unidades.size }
        )

        Capa(R.drawable.cada_listo, "Listo")
        Capa(R.drawable.boton_atras, "Atras")

        ZonaTactil(
            left = 0.2261f, top = 0.5513f, right = 0.7528f, bottom = 0.6181f,
            onClick = {
                val numero = cantidad.toIntOrNull() ?: 0
                if (numero <= 0) {
                    aviso(context, "Escribe un número mayor que 0")
                } else {
                    focus.clearFocus()
                    onListo(numero, unidades[unidadIndice])
                }
            }
        )
        ZonaTactil(
            left = 0.0463f, top = 0.6637f, right = 0.2584f, bottom = 0.74f,
            onClick = onAtras
        )
    }
}
