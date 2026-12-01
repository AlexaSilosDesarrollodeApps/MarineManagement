package com.example.marinemanagement.ui.calendario

import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.marinemanagement.R
import com.example.marinemanagement.ZonaTactil

@Composable
fun FeelingsScreen(
    onAtras: () -> Unit = {},
    onListo: () -> Unit = {}
) {
    // Limites horizontales dentro de la capsula de pantalla13 (normalizados)
    val minPosition = 0.1475f
    val maxPosition = 0.8820f
    val defaultPosition = 0.437f

    var sliderPosition by rememberSaveable { mutableFloatStateOf(defaultPosition) }

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        // Recurso 1: panel principal pantalla13
        Image(
            painter = painterResource(R.drawable.pantalla13),
            contentDescription = "Pantalla 13",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )

        // Recurso 2: agregar nombre de calendario
        Image(
            painter = painterResource(R.drawable.agregar_nombre_de_calendario),
            contentDescription = "Agregar nombre de calendario",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )

        // Recurso 3: botón para reemplazar título
        Image(
            painter = painterResource(R.drawable.boton_para_reemplazar_titulo),
            contentDescription = "Boton reemplazar titulo",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )

        // Recurso 4: día seleccionado
        Image(
            painter = painterResource(R.drawable.dia_seleccionado),
            contentDescription = "Dia seleccionado",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )

        // Recurso 5: botón atrás de calendario
        Image(
            painter = painterResource(R.drawable.boton_atras_de_calendario),
            contentDescription = "Boton atras de calendario",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )

        // Recurso 6: botón atrás alt
        Image(
            painter = painterResource(R.drawable.boton_atras_alt),
            contentDescription = "Boton atras alt",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )

        // Recurso 7: botón listo de calendario
        Image(
            painter = painterResource(R.drawable.boton_listo_de_calendario),
            contentDescription = "Boton listo de calendario",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )

        // Recurso 8: botón listo alt
        Image(
            painter = painterResource(R.drawable.boton_listo_alt),
            contentDescription = "Boton listo alt",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )

        // Recurso 9: línea para marcar cómo te sientes (deslizable sin salirse de la cápsula)
        val lineOffsetX = maxWidth * (sliderPosition - defaultPosition)

        Image(
            painter = painterResource(R.drawable.linea_para_marcar_como_te_sientes),
            contentDescription = "Linea para marcar como te sientes",
            modifier = Modifier
                .fillMaxSize()
                .offset(x = lineOffsetX),
            contentScale = ContentScale.FillBounds
        )

        // Área interactiva de la cápsula para deslizar o tocar
        ZonaTactilCapsula(
            minPosition = minPosition,
            maxPosition = maxPosition,
            currentPosition = sliderPosition,
            onPositionChanged = { sliderPosition = it }
        )

        // Zona táctil para botón atrás (regresar)
        ZonaTactil(
            left = 0.03f, top = 0.79f, right = 0.30f, bottom = 0.89f,
            onClick = onAtras
        )

        // Zona táctil para botón listo
        ZonaTactil(
            left = 0.70f, top = 0.79f, right = 0.97f, bottom = 0.89f,
            onClick = onListo
        )
    }
}

@Composable
private fun BoxWithConstraintsScope.ZonaTactilCapsula(
    minPosition: Float,
    maxPosition: Float,
    currentPosition: Float,
    onPositionChanged: (Float) -> Unit
) {
    val topCapsula = 0.42f
    val bottomCapsula = 0.49f

    Box(
        modifier = Modifier
            .offset(
                x = maxWidth * minPosition,
                y = maxHeight * topCapsula
            )
            .size(
                width = maxWidth * (maxPosition - minPosition),
                height = maxHeight * (bottomCapsula - topCapsula)
            )
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val ratio = (offset.x / size.width).coerceIn(0f, 1f)
                    val newPos = minPosition + ratio * (maxPosition - minPosition)
                    onPositionChanged(newPos)
                }
            }
            .pointerInput(currentPosition) {
                detectHorizontalDragGestures { change, dragAmount ->
                    change.consume()
                    val totalWidth = size.width
                    if (totalWidth > 0) {
                        val deltaRatio = dragAmount / totalWidth
                        val deltaPos = deltaRatio * (maxPosition - minPosition)
                        onPositionChanged((currentPosition + deltaPos).coerceIn(minPosition, maxPosition))
                    }
                }
            }
    )
}
