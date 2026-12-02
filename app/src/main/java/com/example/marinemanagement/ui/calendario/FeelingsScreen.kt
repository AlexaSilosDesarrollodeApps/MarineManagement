package com.example.marinemanagement.ui.calendario

import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxWithConstraintsScope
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.example.marinemanagement.R
import com.example.marinemanagement.ZonaTactil
import com.example.marinemanagement.ui.recordatorios.aviso
import com.example.marinemanagement.ui.recordatorios.escalaSp
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

private val FuenteApp = FontFamily(Font(R.font.lovelystrike))

// Posiciones X normalizadas de las 8 rayas blancas de la cápsula
private val TickPositions = floatArrayOf(
    0.2093f, // Raya 1 (Excelente)
    0.2753f, // Raya 2
    0.3582f, // Raya 3
    0.4417f, // Raya 4 (Centro)
    0.5337f, // Raya 5
    0.6264f, // Raya 6
    0.7100f, // Raya 7
    0.7942f  // Raya 8 (Pésimo)
)

private const val DefaultPosition = 0.4417f

private fun nearestTick(targetPos: Float): Float {
    return TickPositions.minBy { abs(it - targetPos) }
}

private fun obtenerFechaHoy(): String {
    val cal = Calendar.getInstance()
    val year = cal.get(Calendar.YEAR)
    val month = cal.get(Calendar.MONTH) + 1
    val day = cal.get(Calendar.DAY_OF_MONTH)
    return String.format(Locale.US, "%04d/%02d/%02d", year, month, day)
}

private fun guardarNotaEnDocuments(
    context: Context,
    titulo: String,
    descripcion: String,
    estadoAnimo: String,
    fecha: String
) {
    try {
        val fileName = "nota_${System.currentTimeMillis()}.txt"
        val content = """
            Título: $titulo
            Fecha: $fecha
            Estado de ánimo: $estadoAnimo
            
            Descripción:
            $descripcion
        """.trimIndent()

        val fos = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val contentValues = android.content.ContentValues().apply {
                put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "text/plain")
                put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH, android.os.Environment.DIRECTORY_DOWNLOADS)
            }
            val uri = resolver.insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
            uri?.let { resolver.openOutputStream(it) }
        } else {
            val documentsDir = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS)
            if (!documentsDir.exists()) documentsDir.mkdirs()
            val file = java.io.File(documentsDir, fileName)
            java.io.FileOutputStream(file)
        }

        fos?.use { it.write(content.toByteArray()) }
        aviso(context, "La nota fue guardada en el directorio de descargas (Download)")
    } catch (e: Exception) {
        aviso(context, "Error al guardar la nota: ${e.localizedMessage}")
    }
}

@Composable
fun FeelingsScreen(
    onAtras: () -> Unit = {},
    onListo: () -> Unit = {}
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    var sliderPosition by rememberSaveable { mutableFloatStateOf(DefaultPosition) }
    var fechaSeleccionada by rememberSaveable { mutableStateOf<String?>(null) }
    var nombreCalendario by rememberSaveable { mutableStateOf("") }
    var contenidoDiario by rememberSaveable { mutableStateOf("") }
    var mostrandoDiario by rememberSaveable { mutableStateOf(false) }

    AnimatedContent(
        targetState = mostrandoDiario,
        transitionSpec = {
            fadeIn(tween(500)) togetherWith fadeOut(tween(500))
        },
        label = "transicionDiario"
    ) { showDiario ->
        if (showDiario) {
            DiaryScreen(
                initialTitle = nombreCalendario,
                initialContent = contenidoDiario,
                onNombreChanged = { nuevoNombre -> nombreCalendario = nuevoNombre },
                onAtras = { mostrandoDiario = false },
                onListo = { nuevoTitulo, nuevoContenido ->
                    nombreCalendario = nuevoTitulo
                    contenidoDiario = nuevoContenido
                    mostrandoDiario = false
                }
            )
        } else {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures(onTap = { focusManager.clearFocus() })
                    }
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

                // Campo de texto para agregar nombre al centro de agregar_nombre_de_calendario
                val tamanoTextoNombre = escalaSp(0.045f)
                val estiloNombre = TextStyle(
                    color = Color.Black,
                    fontSize = tamanoTextoNombre,
                    fontFamily = FuenteApp,
                    textAlign = TextAlign.Center
                )

                Box(
                    modifier = Modifier
                        .offset(
                            x = maxWidth * 0.2486f,
                            y = maxHeight * 0.3181f
                        )
                        .size(
                            width = maxWidth * (0.7907f - 0.2486f),
                            height = maxHeight * (0.3506f - 0.3181f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    BasicTextField(
                        value = nombreCalendario,
                        onValueChange = { nombreCalendario = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        textStyle = estiloNombre,
                        cursorBrush = SolidColor(Color.Black),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                        decorationBox = { innerTextField ->
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                if (nombreCalendario.isEmpty()) {
                                    Text(
                                        text = "Agregar nombre...",
                                        style = estiloNombre,
                                        color = Color.Black.copy(alpha = 0.7f),
                                        maxLines = 1
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                }

                // Recurso 3: dia seleccionado
                Image(
                    painter = painterResource(R.drawable.dia_seleccionado),
                    contentDescription = "Dia seleccionado",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds
                )

                // Texto al centro de dia_seleccionado ("Seleccionar fecha..." / YYYY/MM/DD)
                val tamanoTextoFecha = escalaSp(0.045f)
                Box(
                    modifier = Modifier
                        .offset(
                            x = maxWidth * 0.1334f,
                            y = maxHeight * 0.1519f
                        )
                        .size(
                            width = maxWidth * 0.7725f,
                            height = maxHeight * 0.055f
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {
                                focusManager.clearFocus()
                                fechaSeleccionada = obtenerFechaHoy()
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = fechaSeleccionada ?: "Seleccionar fecha...",
                        color = Color.Black,
                        fontSize = tamanoTextoFecha,
                        fontFamily = FuenteApp,
                        textAlign = TextAlign.Center
                    )
                }

                // Recurso 4: diario sentimientos
                Image(
                    painter = painterResource(R.drawable.diario_sentimientos),
                    contentDescription = "Diario sentimientos",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds
                )

                // Si hay contenido en el diario, mostrar los primeros 150 caracteres por encima de diario_sentimientos siguiendo los renglones
                if (contenidoDiario.isNotEmpty()) {
                    val tamanoPrevia = escalaSp(0.032f)
                    val estiloPrevia = TextStyle(
                        color = Color.Black,
                        fontSize = tamanoPrevia,
                        fontFamily = FuenteApp,
                        lineHeight = tamanoPrevia * 3.0f,
                        platformStyle = androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = false)
                    )
                    Box(
                        modifier = Modifier
                            .offset(
                                x = maxWidth * 0.17f,
                                y = maxHeight * 0.58f
                            )
                            .size(
                                width = maxWidth * 0.65f,
                                height = maxHeight * 0.16f
                            ),
                        contentAlignment = Alignment.TopStart
                    ) {
                        Text(
                            text = contenidoDiario.take(150),
                            style = estiloPrevia,
                            maxLines = 5,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Zona táctil para abrir el diario al tocar diario_sentimientos
                ZonaTactil(
                    left = 0.143f, top = 0.553f, right = 0.848f, bottom = 0.788f,
                    onClick = {
                        focusManager.clearFocus()
                        mostrandoDiario = true
                    }
                )

                // Recurso 5: botón atrás alt
                Image(
                    painter = painterResource(R.drawable.boton_atras_alt),
                    contentDescription = "Boton atras alt",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds
                )

                // Recurso 6: botón listo alt
                Image(
                    painter = painterResource(R.drawable.boton_listo_alt),
                    contentDescription = "Boton listo alt",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds
                )

                // Recurso 7: línea para marcar cómo te sientes (deslizable únicamente entre las rayas blancas)
                val lineOffsetX = maxWidth * (sliderPosition - DefaultPosition)

                Image(
                    painter = painterResource(R.drawable.linea_para_marcar_como_te_sientes),
                    contentDescription = "Linea para marcar como te sientes",
                    modifier = Modifier
                        .fillMaxSize()
                        .offset(x = lineOffsetX),
                    contentScale = ContentScale.FillBounds
                )

                // Área interactiva de la cápsula para deslizar o tocar entre las rayas blancas
                ZonaTactilCapsulaSnapping(
                    currentPosition = sliderPosition,
                    onPositionChanged = { sliderPosition = nearestTick(it) }
                )

                // Zona táctil para botón atrás alt (regresar)
                ZonaTactil(
                    left = 0.0f, top = 0.74f, right = 0.50f, bottom = 0.95f,
                    onClick = {
                        focusManager.clearFocus()
                        onAtras()
                    }
                )

                // Zona táctil para botón listo alt -> Ocupa toda la imagen y guarda la nota
                ZonaTactil(
                    left = 0.50f, top = 0.74f, right = 1.0f, bottom = 0.95f,
                    onClick = {
                        focusManager.clearFocus()
                        if (fechaSeleccionada.isNullOrEmpty() || nombreCalendario.isBlank()) {
                            aviso(context, "Por favor completa la fecha y el título de la nota")
                            return@ZonaTactil
                        }

                        val tickIndex = TickPositions.indexOfFirst { abs(it - sliderPosition) < 0.001f }.coerceAtLeast(0)
                        val estadosAnimoList = listOf(
                            "Excelente",         // Raya 1
                            "Bien",              // Raya 2
                            "Ligeramente bien",  // Raya 3
                            "Neutral",           // Raya 4
                            "Ligeramente mal",   // Raya 5
                            "Medianamente mal",  // Raya 6
                            "Muy mal",           // Raya 7
                            "Pésimo"             // Raya 8
                        )
                        val estadoAnimo = estadosAnimoList.getOrElse(tickIndex) { "Neutral" }
                        guardarNotaEnDocuments(
                            context = context,
                            titulo = nombreCalendario,
                            descripcion = contenidoDiario,
                            estadoAnimo = estadoAnimo,
                            fecha = fechaSeleccionada!!
                        )
                        onListo()
                    }
                )
            }
        }
    }
}

@Composable
private fun BoxWithConstraintsScope.ZonaTactilCapsulaSnapping(
    currentPosition: Float,
    onPositionChanged: (Float) -> Unit
) {
    val minCapsulePos = 0.1475f
    val maxCapsulePos = 0.8820f
    val topCapsula = 0.42f
    val bottomCapsule = 0.49f

    Box(
        modifier = Modifier
            .offset(
                x = maxWidth * minCapsulePos,
                y = maxHeight * topCapsula
            )
            .size(
                width = maxWidth * (maxCapsulePos - minCapsulePos),
                height = maxHeight * (bottomCapsule - topCapsula)
            )
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val ratio = (offset.x / size.width).coerceIn(0f, 1f)
                    val rawPos = minCapsulePos + ratio * (maxCapsulePos - minCapsulePos)
                    onPositionChanged(rawPos)
                }
            }
            .pointerInput(currentPosition) {
                var accumulatedPos = currentPosition
                detectHorizontalDragGestures(
                    onDragStart = { accumulatedPos = currentPosition },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        val totalWidth = size.width
                        if (totalWidth > 0) {
                            val deltaRatio = dragAmount / totalWidth
                            val deltaPos = deltaRatio * (maxCapsulePos - minCapsulePos)
                            accumulatedPos = (accumulatedPos + deltaPos).coerceIn(minCapsulePos, maxCapsulePos)
                            onPositionChanged(accumulatedPos)
                        }
                    }
                )
            }
    )
}
