package com.example.dailybudhealthandreminders.ui.calendario

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.dailybudhealthandreminders.R
import com.example.dailybudhealthandreminders.ZonaTactil
import com.example.dailybudhealthandreminders.data.AppDatabase
import com.example.dailybudhealthandreminders.data.EventoCalendario
import com.example.dailybudhealthandreminders.ui.recordatorios.aviso
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

private val FuenteApp = FontFamily(Font(R.font.lovelystrike))

private val TickPositions = floatArrayOf(
    0.2093f,
    0.2753f,
    0.3582f,
    0.4417f,
    0.5337f,
    0.6264f,
    0.7100f,
    0.7942f
)

private const val DefaultPosition = 0.4417f

private const val PreviaIzquierda = 0.265f
private const val PreviaDerecha = 0.7687f
private const val PreviaArriba = 0.5900f
private const val PreviaSeparacion = 0.0303f
private const val PreviaRenglones = 6

private val FormatoFecha: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

private fun formatearFecha(fechaIso: String): String =
    LocalDate.parse(fechaIso, DateTimeFormatter.ofPattern("yyyy/MM/dd")).format(FormatoFecha)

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

@Composable
private fun BoxWithConstraintsScope.escalaSp(fraccion: Float): TextUnit =
    with(LocalDensity.current) { (maxWidth * fraccion).toSp() }

private fun programarNotificacionFeelings(
    context: Context,
    eventId: Int,
    nombreEvento: String,
    fecha: String,
    hora: Int,
    minuto: Int,
    esAm: Boolean
) {
    val hora24 = when {
        !esAm && hora < 12 -> hora + 12
        esAm && hora == 12 -> 0
        else -> hora
    }
    val localDate = LocalDate.parse(fecha, DateTimeFormatter.ofPattern("yyyy/MM/dd"))
    val localDateTime = localDate.atTime(hora24, minuto)
    val exactMillis = localDateTime.atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
    val targetTime = maxOf(exactMillis, System.currentTimeMillis() + 1000L)

    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    val intent = Intent(context, FeelingsNotificationReceiver::class.java).apply {
        putExtra("EXTRA_TITLE", nombreEvento)
        putExtra("EXTRA_MESSAGE", "ya llegó el momento.")
        putExtra("EXTRA_ID", eventId)
        putExtra("EXTRA_EVENT_ID", eventId)
    }
    val pendingIntent = PendingIntent.getBroadcast(
        context,
        eventId,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, targetTime, pendingIntent)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, targetTime, pendingIntent)
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, targetTime, pendingIntent)
        }
    } catch (_: Exception) {
        try {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, targetTime, pendingIntent)
        } catch (_: Exception) {
        }
    }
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

        val fos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalendarioDialog(
    fechaActual: String?,
    onDismiss: () -> Unit,
    onDateSelected: (String) -> Unit
) {
    val hoyUtc = LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    val initialMillis = fechaActual?.let {
        try {
            LocalDate.parse(it, DateTimeFormatter.ofPattern("yyyy/MM/dd"))
                .atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        } catch (_: Exception) {
            hoyUtc
        }
    } ?: hoyUtc

    val estado = rememberDatePickerState(
        initialSelectedDateMillis = initialMillis,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                utcTimeMillis >= hoyUtc
        }
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    estado.selectedDateMillis?.let { milis ->
                        val localDate = Instant.ofEpochMilli(milis)
                            .atZone(ZoneOffset.UTC)
                            .toLocalDate()
                        val formatted = localDate.format(DateTimeFormatter.ofPattern("yyyy/MM/dd"))
                        onDateSelected(formatted)
                    }
                }
            ) { Text("Aceptar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    ) {
        DatePicker(state = estado)
    }
}

@Composable
private fun SelectorHoraDialog(
    inicialHora: Int,
    inicialMinuto: Int,
    inicialEsAm: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int, Boolean) -> Unit
) {
    var horaTexto by rememberSaveable { mutableStateOf(if (inicialHora > 0) inicialHora.toString() else "12") }
    var minutoTexto by rememberSaveable { mutableStateOf(String.format(Locale.US, "%02d", inicialMinuto)) }
    var esAm by rememberSaveable { mutableStateOf(inicialEsAm) }
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Seleccionar hora y minutos", fontFamily = FuenteApp) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BasicTextField(
                        value = horaTexto,
                        onValueChange = { nuevo ->
                            val valido = nuevo.isEmpty() || (
                                nuevo.length <= 2 &&
                                    nuevo.all(Char::isDigit) &&
                                    nuevo.toInt() in 1..12
                                )
                            if (valido) horaTexto = nuevo
                        },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = Color.Black,
                            fontSize = 28.sp,
                            fontFamily = FuenteApp,
                            textAlign = TextAlign.Center
                        ),
                        modifier = Modifier.size(width = 60.dp, height = 40.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        )
                    )
                    Text(text = ":", fontSize = 28.sp, fontFamily = FuenteApp, color = Color.Black)
                    BasicTextField(
                        value = minutoTexto,
                        onValueChange = { nuevo ->
                            val valido = nuevo.isEmpty() || (
                                nuevo.length <= 2 &&
                                    nuevo.all(Char::isDigit) &&
                                    nuevo.toInt() in 0..59
                                )
                            if (valido) minutoTexto = nuevo
                        },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = Color.Black,
                            fontSize = 28.sp,
                            fontFamily = FuenteApp,
                            textAlign = TextAlign.Center
                        ),
                        modifier = Modifier.size(width = 60.dp, height = 40.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        )
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = { esAm = true }) {
                        Text("AM", color = if (esAm) Color.Blue else Color.Gray)
                    }
                    TextButton(onClick = { esAm = false }) {
                        Text("PM", color = if (!esAm) Color.Blue else Color.Gray)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val hora = horaTexto.toIntOrNull() ?: 0
                    val minuto = minutoTexto.toIntOrNull() ?: 0
                    if (hora in 1..12 && minuto in 0..59) {
                        onConfirm(hora, minuto, esAm)
                    } else {
                        aviso(context, "Escribe una hora válida (1-12) y minutos válidos (0-59)")
                    }
                }
            ) { Text("Aceptar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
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
    var horaSeleccionada by rememberSaveable { mutableStateOf(12) }
    var minutoSeleccionado by rememberSaveable { mutableStateOf(0) }
    var esAmSeleccionado by rememberSaveable { mutableStateOf(true) }
    var mostrarCalendario by rememberSaveable { mutableStateOf(false) }
    var mostrarSelectorHora by rememberSaveable { mutableStateOf(false) }

    var nombreCalendario by rememberSaveable { mutableStateOf("") }
    var tituloDiario by rememberSaveable { mutableStateOf("") }
    var contenidoDiario by rememberSaveable { mutableStateOf("") }
    var mostrandoDiario by rememberSaveable { mutableStateOf(false) }

    if (mostrarCalendario) {
        CalendarioDialog(
            fechaActual = fechaSeleccionada,
            onDismiss = { mostrarCalendario = false },
            onDateSelected = { fecha ->
                fechaSeleccionada = fecha
                mostrarCalendario = false
                mostrarSelectorHora = true
            }
        )
    }

    if (mostrarSelectorHora) {
        SelectorHoraDialog(
            inicialHora = horaSeleccionada,
            inicialMinuto = minutoSeleccionado,
            inicialEsAm = esAmSeleccionado,
            onDismiss = { mostrarSelectorHora = false },
            onConfirm = { hora, minuto, am ->
                horaSeleccionada = hora
                minutoSeleccionado = minuto
                esAmSeleccionado = am
                mostrarSelectorHora = false
            }
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        procesarListo(context, nombreCalendario, fechaSeleccionada, horaSeleccionada, minutoSeleccionado, esAmSeleccionado, tituloDiario, contenidoDiario, sliderPosition, onListo)
    }

    AnimatedContent(
        targetState = mostrandoDiario,
        transitionSpec = {
            fadeIn(tween(500)) togetherWith fadeOut(tween(500))
        },
        label = "transicionDiario"
    ) { showDiario ->
        if (showDiario) {
            DiaryScreen(
                initialTitle = tituloDiario,
                initialContent = contenidoDiario,
                onNombreChanged = { nuevoTitulo -> tituloDiario = nuevoTitulo },
                onAtras = { mostrandoDiario = false },
                onListo = { nuevoTitulo, nuevoContenido ->
                    tituloDiario = nuevoTitulo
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
                Image(
                    painter = painterResource(R.drawable.pantalla13),
                    contentDescription = "Pantalla 13",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds
                )

                Image(
                    painter = painterResource(R.drawable.agregar_nombre_de_calendario),
                    contentDescription = "Agregar nombre de calendario",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds
                )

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

                Image(
                    painter = painterResource(R.drawable.dia_seleccionado),
                    contentDescription = "Dia seleccionado",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds
                )

                val tamanoTextoFecha = escalaSp(0.045f)
                val fechaSel = fechaSeleccionada
                val textoFechaMostrado = if (fechaSel != null) {
                    val sufijo = if (esAmSeleccionado) "am" else "pm"
                    val minStr = String.format(Locale.US, "%02d", minutoSeleccionado)
                    "${formatearFecha(fechaSel)} $horaSeleccionada:$minStr $sufijo"
                } else {
                    "Seleccionar fecha..."
                }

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
                                mostrarCalendario = true
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = textoFechaMostrado,
                        color = Color.Black,
                        fontSize = tamanoTextoFecha,
                        fontFamily = FuenteApp,
                        textAlign = TextAlign.Center
                    )
                }

                Image(
                    painter = painterResource(R.drawable.diario_sentimientos),
                    contentDescription = "Diario sentimientos",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds
                )

                if (contenidoDiario.isNotEmpty()) {
                    val tamanoPrevia = escalaSp(0.032f)
                    val alturaRenglon = with(LocalDensity.current) {
                        (maxHeight * PreviaSeparacion).toSp()
                    }
                    val estiloPrevia = TextStyle(
                        color = Color.Black,
                        fontSize = tamanoPrevia,
                        fontFamily = FuenteApp,
                        lineHeight = alturaRenglon,
                        lineHeightStyle = LineHeightStyle(
                            alignment = LineHeightStyle.Alignment.Bottom,
                            trim = LineHeightStyle.Trim.None
                        ),
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    )
                    Box(
                        modifier = Modifier
                            .offset(
                                x = maxWidth * PreviaIzquierda,
                                y = maxHeight * PreviaArriba
                            )
                            .size(
                                width = maxWidth * (PreviaDerecha - PreviaIzquierda),
                                height = maxHeight * (PreviaSeparacion * PreviaRenglones)
                            ),
                        contentAlignment = Alignment.TopStart
                    ) {
                        Text(
                            text = contenidoDiario.take(150),
                            style = estiloPrevia,
                            maxLines = PreviaRenglones,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                ZonaTactil(
                    left = 0.143f, top = 0.553f, right = 0.848f, bottom = 0.788f,
                    onClick = {
                        focusManager.clearFocus()
                        mostrandoDiario = true
                    }
                )

                Image(
                    painter = painterResource(R.drawable.boton_atras_alt),
                    contentDescription = "Boton atras alt",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds
                )

                Image(
                    painter = painterResource(R.drawable.boton_listo_alt),
                    contentDescription = "Boton listo alt",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds
                )

                val lineOffsetX = maxWidth * (sliderPosition - DefaultPosition)

                Image(
                    painter = painterResource(R.drawable.linea_para_marcar_como_te_sientes),
                    contentDescription = "Linea para marcar como te sientes",
                    modifier = Modifier
                        .fillMaxSize()
                        .offset(x = lineOffsetX),
                    contentScale = ContentScale.FillBounds
                )

                ZonaTactilCapsulaSnapping(
                    currentPosition = sliderPosition,
                    onPositionChanged = { sliderPosition = nearestTick(it) }
                )

                ZonaTactil(
                    left = 0.0f, top = 0.74f, right = 0.50f, bottom = 0.95f,
                    onClick = {
                        focusManager.clearFocus()
                        onAtras()
                    }
                )

                ZonaTactil(
                    left = 0.50f, top = 0.74f, right = 1.0f, bottom = 0.95f,
                    onClick = {
                        focusManager.clearFocus()

                        val tieneFechaYNombre = !nombreCalendario.isBlank() && fechaSeleccionada != null
                        val tieneTituloNota = tituloDiario.isNotBlank()
                        val tieneDescripcion = contenidoDiario.isNotBlank()

                        if (tieneTituloNota && !tieneDescripcion) {
                            aviso(context, "Por favor completa el campo de descripción del diario")
                            return@ZonaTactil
                        }

                        if (tieneFechaYNombre) {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                            ) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                return@ZonaTactil
                            }
                        }

                        procesarListo(
                            context = context,
                            nombreCalendario = nombreCalendario,
                            fechaSeleccionada = fechaSeleccionada,
                            hora = horaSeleccionada,
                            minuto = minutoSeleccionado,
                            esAm = esAmSeleccionado,
                            tituloDiario = tituloDiario,
                            contenidoDiario = contenidoDiario,
                            sliderPosition = sliderPosition,
                            onListo = onListo
                        )
                    }
                )
            }
        }
    }
}

private fun procesarListo(
    context: Context,
    nombreCalendario: String,
    fechaSeleccionada: String?,
    hora: Int,
    minuto: Int,
    esAm: Boolean,
    tituloDiario: String,
    contenidoDiario: String,
    sliderPosition: Float,
    onListo: () -> Unit
) {
    val tieneFechaYNombre = !nombreCalendario.isBlank() && fechaSeleccionada != null
    if (tieneFechaYNombre) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val eventId = AppDatabase.obtener(context).eventoCalendarioDao().insertar(
                    EventoCalendario(
                        titulo = nombreCalendario,
                        fecha = fechaSeleccionada,
                        hora = hora,
                        minuto = minuto,
                        esAm = esAm
                    )
                ).toInt()
                programarNotificacionFeelings(context, eventId, nombreCalendario, fechaSeleccionada, hora, minuto, esAm)
            } catch (_: Exception) {
            }
        }
    }

    val tieneTituloYDesc = tituloDiario.isNotBlank() && contenidoDiario.isNotBlank()
    if (tieneTituloYDesc) {
        val tickIndex = TickPositions.indexOfFirst { abs(it - sliderPosition) < 0.001f }.coerceAtLeast(0)
        val estadosAnimoList = listOf(
            "Excelente",
            "Bien",
            "Ligeramente bien",
            "Neutral",
            "Ligeramente mal",
            "Medianamente mal",
            "Muy mal",
            "Pésimo"
        )
        val estadoAnimo = estadosAnimoList.getOrElse(tickIndex) { "Neutral" }
        guardarNotaEnDocuments(
            context = context,
            titulo = tituloDiario,
            descripcion = contenidoDiario,
            estadoAnimo = estadoAnimo,
            fecha = fechaSeleccionada ?: obtenerFechaHoy()
        )
    }

    onListo()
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
