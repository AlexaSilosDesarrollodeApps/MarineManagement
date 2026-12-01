package com.example.marinemanagement.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.marinemanagement.R
import com.example.marinemanagement.ZonaTactil

@Composable
fun ReminderScreen(onAgregar: () -> Unit = {}) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.lista_recordatorios),
            contentDescription = "Recordatorios",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )
        Image(
            painter = painterResource(R.drawable.boton_agregar),
            contentDescription = "Agregar recordatorio",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )
        ZonaTactil(
            left = 0.07f, top = 0.645f, right = 0.26f, bottom = 0.74f,
            onClick = onAgregar
        )
    }
}