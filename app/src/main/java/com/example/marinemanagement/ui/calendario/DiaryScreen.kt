package com.example.marinemanagement.ui.calendario

import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import com.example.marinemanagement.R
import com.example.marinemanagement.ZonaTactil
import com.example.marinemanagement.ui.recordatorios.escalaSp

private val FuenteApp = FontFamily(Font(R.font.lovelystrike))

@Composable
fun DiaryScreen(
    initialTitle: String,
    initialContent: String,
    onNombreChanged: (String) -> Unit,
    onAtras: () -> Unit,
    onListo: (String, String) -> Unit
) {
    val focusManager = LocalFocusManager.current

    var titulo by rememberSaveable { mutableStateOf(initialTitle) }
    var contenido by rememberSaveable { mutableStateOf(initialContent) }
    var isEditingTitulo by rememberSaveable { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(onTap = {
                    focusManager.clearFocus()
                    isEditingTitulo = false
                })
            }
    ) {
        // Fondo principal pantalla13
        Image(
            painter = painterResource(R.drawable.pantalla13),
            contentDescription = "Pantalla 13",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )

        // Imagen diario
        Image(
            painter = painterResource(R.drawable.diario),
            contentDescription = "Diario",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )

        // Botón para reemplazar título (se oculta al editar o empezar a escribir)
        val tamanoTexto = escalaSp(0.045f)
        val estiloTitulo = TextStyle(
            color = Color.Black,
            fontSize = tamanoTexto,
            fontFamily = FuenteApp,
            textAlign = TextAlign.Start,
            lineHeight = tamanoTexto * 3.0f,
            platformStyle = PlatformTextStyle(includeFontPadding = false)
        )

        val leftMargin = 0.1615f
        val rightMargin = 0.8385f

        if (!isEditingTitulo && titulo.isEmpty()) {
            Image(
                painter = painterResource(R.drawable.boton_para_reemplazar_titulo),
                contentDescription = "Boton para reemplazar titulo",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds
            )
            ZonaTactil(
                left = leftMargin,
                top = 0.1343f,
                right = rightMargin,
                bottom = 0.1556f,
                onClick = { isEditingTitulo = true }
            )
        } else {
            // Campo de texto para el título
            Box(
                modifier = Modifier
                    .offset(
                        x = maxWidth * leftMargin,
                        y = maxHeight * 0.1343f
                    )
                    .size(
                        width = maxWidth * (rightMargin - leftMargin),
                        height = maxHeight * 0.035f
                    ),
                contentAlignment = Alignment.CenterStart
            ) {
                BasicTextField(
                    value = titulo,
                    onValueChange = {
                        titulo = it
                        onNombreChanged(it)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    textStyle = estiloTitulo,
                    cursorBrush = SolidColor(Color.Black),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = {
                        focusManager.clearFocus()
                        isEditingTitulo = false
                    }),
                    decorationBox = { innerTextField ->
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (titulo.isEmpty()) {
                                Text(
                                    text = "Reemplazar título...",
                                    style = estiloTitulo,
                                    color = Color.Black.copy(alpha = 0.7f),
                                    maxLines = 1
                                )
                            }
                            innerTextField()
                        }
                    }
                )
            }
        }

        // Texto editable debajo del título: "¿Cómo ha ido tu día?" (máximo 450 caracteres)
        val tamanoContenido = escalaSp(0.04f)
        val estiloContenido = TextStyle(
            color = Color.Black,
            fontSize = tamanoContenido,
            fontFamily = FuenteApp,
            textAlign = TextAlign.Start,
            lineHeight = tamanoContenido * 3.0f,
            platformStyle = PlatformTextStyle(includeFontPadding = false)
        )

        Box(
            modifier = Modifier
                .offset(
                    x = maxWidth * leftMargin,
                    y = maxHeight * 0.22f
                )
                .size(
                    width = maxWidth * (rightMargin - leftMargin),
                    height = maxHeight * 0.52f
                ),
            contentAlignment = Alignment.TopStart
        ) {
            BasicTextField(
                value = contenido,
                onValueChange = { if (it.length <= 450) contenido = it },
                modifier = Modifier.fillMaxSize(),
                textStyle = estiloContenido,
                cursorBrush = SolidColor(Color.Black),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Default
                ),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopStart
                    ) {
                        if (contenido.isEmpty()) {
                            Text(
                                text = "¿Cómo ha ido tu día?",
                                style = estiloContenido,
                                color = Color.Black.copy(alpha = 0.7f)
                            )
                        }
                        innerTextField()
                    }
                }
            )
        }

        // Botón atrás de calendario
        Image(
            painter = painterResource(R.drawable.boton_atras_de_calendario),
            contentDescription = "Boton atras de calendario",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )
        ZonaTactil(
            left = 0.05f, top = 0.795f, right = 0.29f, bottom = 0.875f,
            onClick = {
                focusManager.clearFocus()
                onAtras()
            }
        )

        // Botón listo de calendario
        Image(
            painter = painterResource(R.drawable.boton_listo_de_calendario),
            contentDescription = "Boton listo de calendario",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )
        ZonaTactil(
            left = 0.233f, top = 0.795f, right = 0.966f, bottom = 0.875f,
            onClick = {
                focusManager.clearFocus()
                onListo(titulo, contenido)
            }
        )
    }
}
