package com.example.dailybudhealthandreminders.ui.recordatorios

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dailybudhealthandreminders.R
import com.example.dailybudhealthandreminders.ZonaTactil
import com.example.dailybudhealthandreminders.data.Recordatorio
import com.example.dailybudhealthandreminders.data.RecordatorioViewModel
import java.time.LocalDate

private enum class Paso { Lista, Nuevo, Cada, Desde }

private const val FadeAnimation = 500

private const val RectIzquierda = 0.0871f
private const val RectArriba = 0.2062f
private const val RectDerecha = 0.9087f
private const val RectAbajo = 0.3044f
private const val ListaLimiteInferior = 0.64f

private fun programarRecordatorio(
    context: Context,
    id: Int,
    titulo: String,
    cadaCantidad: Int,
    cadaUnidad: String,
    fecha: String,
    hora: Int,
    esAm: Boolean
) {
    val hora24 = when {
        !esAm && hora < 12 -> hora + 12
        esAm && hora == 12 -> 0
        else -> hora
    }
    val localDate = LocalDate.parse(fecha)
    val localDateTime = localDate.atTime(hora24, 0)
    val triggerMillis = localDateTime.atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
    val targetTime = maxOf(triggerMillis, System.currentTimeMillis() + 1000L)

    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val intent = Intent(context, ReminderReceiver::class.java).apply {
        putExtra("EXTRA_ID", id)
        putExtra("EXTRA_TITULO", titulo)
        putExtra("EXTRA_CADA_CANTIDAD", cadaCantidad)
        putExtra("EXTRA_CADA_UNIDAD", cadaUnidad)
        putExtra("EXTRA_TRIGGER_TIME", targetTime)
    }
    val pendingIntent = PendingIntent.getBroadcast(
        context,
        id,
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
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, targetTime, pendingIntent)
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, targetTime, pendingIntent)
        }
    } catch (_: Exception) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, targetTime, pendingIntent)
            } else {
                alarmManager.set(AlarmManager.RTC_WAKEUP, targetTime, pendingIntent)
            }
        } catch (_: Exception) {
        }
    }
}

private fun cancelarRecordatorio(context: Context, id: Int) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val intent = Intent(context, ReminderReceiver::class.java)
    val pendingIntent = PendingIntent.getBroadcast(
        context,
        id,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    alarmManager.cancel(pendingIntent)
}

private fun ejecutarGuardar(
    context: Context,
    viewModel: RecordatorioViewModel,
    recordatorioId: Int?,
    titulo: String,
    cadaCantidad: Int,
    cadaUnidadOrd: Int,
    fecha: String,
    hora: Int,
    esAm: Boolean,
    onComplete: () -> Unit
) {
    val unidadStr = Unidad.entries[cadaUnidadOrd].name
    val idActual = recordatorioId
    if (idActual != null) {
        cancelarRecordatorio(context, idActual)
        viewModel.actualizar(
            id = idActual,
            titulo = titulo,
            cadaCantidad = cadaCantidad,
            cadaUnidad = unidadStr,
            fecha = fecha,
            hora = hora,
            esAm = esAm
        )
        programarRecordatorio(context, idActual, titulo, cadaCantidad, unidadStr, fecha, hora, esAm)
        onComplete()
    } else {
        viewModel.agregar(
            titulo = titulo,
            cadaCantidad = cadaCantidad,
            cadaUnidad = unidadStr,
            fecha = fecha,
            hora = hora,
            esAm = esAm
        ) { newId ->
            programarRecordatorio(context, newId.toInt(), titulo, cadaCantidad, unidadStr, fecha, hora, esAm)
            onComplete()
        }
    }
}

@Composable
fun ReminderScreen(viewModel: RecordatorioViewModel = viewModel()) {
    val recordatorios by viewModel.recordatorios.collectAsState()
    val context = LocalContext.current
    val focus = LocalFocusManager.current

    var paso by rememberSaveable { mutableStateOf(Paso.Lista) }

    var recordatorioId by rememberSaveable { mutableStateOf<Int?>(null) }
    var titulo by rememberSaveable { mutableStateOf("") }
    var cadaCantidad by rememberSaveable { mutableStateOf(0) }
    var cadaUnidad by rememberSaveable { mutableStateOf(0) }
    var desdeFecha by rememberSaveable { mutableStateOf<String?>(null) }
    var desdeHora by rememberSaveable { mutableStateOf(0) }
    var desdeEsAm by rememberSaveable { mutableStateOf(true) }

    fun limpiarBorrador() {
        recordatorioId = null
        titulo = ""
        cadaCantidad = 0
        cadaUnidad = 0
        desdeFecha = null
        desdeHora = 0
        desdeEsAm = true
    }

    fun irA(destino: Paso) {
        focus.clearFocus()
        paso = destino
    }

    fun editar(recordatorio: Recordatorio) {
        recordatorioId = recordatorio.id
        titulo = recordatorio.titulo
        cadaCantidad = recordatorio.cadaCantidad
        cadaUnidad = Unidad.entries.indexOfFirst { it.name == recordatorio.cadaUnidad }.coerceAtLeast(0)
        desdeFecha = recordatorio.fecha
        desdeHora = recordatorio.hora
        desdeEsAm = recordatorio.esAm
        irA(Paso.Nuevo)
    }

    fun retroceder() {
        when (paso) {
            Paso.Cada, Paso.Desde -> irA(Paso.Nuevo)
            Paso.Nuevo -> {
                limpiarBorrador()
                irA(Paso.Lista)
            }
            Paso.Lista -> Unit
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        val tituloLimpio = titulo.trim()
        val fecha = desdeFecha
        if (fecha != null && desdeHora > 0 && cadaCantidad > 0 && tituloLimpio.isNotEmpty()) {
            ejecutarGuardar(context, viewModel, recordatorioId, tituloLimpio, cadaCantidad, cadaUnidad, fecha, desdeHora, desdeEsAm) {
                limpiarBorrador()
                irA(Paso.Lista)
            }
        }
    }

    fun guardar() {
        val tituloLimpio = titulo.trim()
        val fecha = desdeFecha
        when {
            tituloLimpio.isEmpty() -> aviso(context, "Escribe el título del recordatorio")
            cadaCantidad <= 0 -> aviso(context, "Elige cada cuánto quieres el recordatorio")
            fecha == null || desdeHora <= 0 -> aviso(context, "Elige desde cuándo quieres el recordatorio")
            else -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                ) {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    ejecutarGuardar(context, viewModel, recordatorioId, tituloLimpio, cadaCantidad, cadaUnidad, fecha, desdeHora, desdeEsAm) {
                        limpiarBorrador()
                        irA(Paso.Lista)
                    }
                }
            }
        }
    }

    BackHandler(enabled = paso != Paso.Lista) {
        retroceder()
    }

    AnimatedContent(
        targetState = paso,
        modifier = Modifier.fillMaxSize(),
        transitionSpec = {
            fadeIn(tween(FadeAnimation, delayMillis = FadeAnimation)) togetherWith
                    fadeOut(tween(FadeAnimation))
        },
        label = "transicionRecordatorios"
    ) { destino ->
        when (destino) {
            Paso.Lista -> PantallaLista(
                recordatorios = recordatorios,
                onAgregar = {
                    limpiarBorrador()
                    irA(Paso.Nuevo)
                },
                onEditar = { recordatorio ->
                    editar(recordatorio)
                },
                onEliminar = { recordatorio ->
                    cancelarRecordatorio(context, recordatorio.id)
                    viewModel.eliminar(recordatorio)
                }
            )

            Paso.Nuevo -> PantallaNuevo(
                titulo = titulo,
                onTituloCambio = { if (it.length <= 60) titulo = it },
                cadaTexto = if (cadaCantidad > 0) {
                    textoCada(cadaCantidad, Unidad.entries[cadaUnidad])
                } else null,
                desdeTexto = desdeFecha
                    ?.takeIf { desdeHora > 0 }
                    ?.let { textoDesde(it, desdeHora, desdeEsAm) },
                onCada = { irA(Paso.Cada) },
                onDesde = { irA(Paso.Desde) },
                onListo = { guardar() },
                onAtras = { retroceder() }
            )

            Paso.Cada -> PantallaCada(
                inicialCantidad = cadaCantidad,
                inicialUnidad = Unidad.entries[cadaUnidad],
                onListo = { cantidad, unidad ->
                    cadaCantidad = cantidad
                    cadaUnidad = unidad.ordinal
                    irA(Paso.Nuevo)
                },
                onAtras = { retroceder() }
            )

            Paso.Desde -> PantallaDesde(
                inicialFecha = desdeFecha,
                inicialHora = desdeHora,
                inicialEsAm = desdeEsAm,
                onListo = { fecha, hora, esAm ->
                    desdeFecha = fecha
                    desdeHora = hora
                    desdeEsAm = esAm
                    irA(Paso.Nuevo)
                },
                onAtras = { retroceder() }
            )
        }
    }
}

@Composable
private fun PantallaLista(
    recordatorios: List<Recordatorio>,
    onAgregar: () -> Unit,
    onEditar: (Recordatorio) -> Unit,
    onEliminar: (Recordatorio) -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        Capa(R.drawable.lista_recordatorios, "Recordatorios")

        val rectangulo = rememberRecorte(
            R.drawable.rectangulo_recordatorio,
            RectIzquierda, RectArriba, RectDerecha, RectAbajo
        )
        val alturaItem = maxHeight * (RectAbajo - RectArriba)
        val separacion = maxHeight * 0.009f
        val relleno = maxWidth * 0.04f
        val tamanoTitulo = escalaSp(0.055f)

        LazyColumn(
            modifier = Modifier
                .offset(x = maxWidth * RectIzquierda, y = maxHeight * RectArriba)
                .size(
                    width = maxWidth * (RectDerecha - RectIzquierda),
                    height = maxHeight * (ListaLimiteInferior - RectArriba)
                ),
            verticalArrangement = Arrangement.spacedBy(separacion)
        ) {
            items(recordatorios, key = { it.id }) { recordatorio ->
                val dismissState = rememberSwipeToDismissBoxState(
                    confirmValueChange = { dismissValue ->
                        if (dismissValue == SwipeToDismissBoxValue.EndToStart) {
                            onEliminar(recordatorio)
                            true
                        } else {
                            false
                        }
                    }
                )

                SwipeToDismissBox(
                    state = dismissState,
                    enableDismissFromStartToEnd = false,
                    enableDismissFromEndToStart = true,
                    backgroundContent = {
                        val colorAnimado by animateColorAsState(
                            targetValue = if (dismissState.targetValue == SwipeToDismissBoxValue.EndToStart) {
                                Color.Red.copy(alpha = 0.8f)
                            } else {
                                Color.Transparent
                            },
                            label = "colorFondoDeslizar"
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(8.dp))
                                .background(colorAnimado)
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            Text(
                                text = "Borrar",
                                color = Color.White,
                                fontSize = tamanoTitulo,
                                fontFamily = FuenteApp
                            )
                        }
                    }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(alturaItem)
                            .clickable { onEditar(recordatorio) },
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Image(
                            painter = rectangulo,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.FillBounds
                        )
                        Text(
                            text = recordatorio.titulo,
                            color = ColorClaro,
                            fontSize = tamanoTitulo,
                            fontFamily = FuenteApp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = relleno)
                        )
                    }
                }
            }
        }

        Capa(R.drawable.boton_agregar, "Agregar recordatorio")
        ZonaTactil(
            left = 0.07f, top = 0.645f, right = 0.26f, bottom = 0.74f,
            onClick = onAgregar
        )
    }
}

@Composable
private fun PantallaNuevo(
    titulo: String,
    onTituloCambio: (String) -> Unit,
    cadaTexto: String?,
    desdeTexto: String?,
    onCada: () -> Unit,
    onDesde: () -> Unit,
    onListo: () -> Unit,
    onAtras: () -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        Capa(R.drawable.nuevo_recordatorio_frecuencia, "Nuevo recordatorio")

        if (cadaTexto == null) {
            Capa(R.drawable.boton_cada, "Cada")
            ZonaTactil(
                left = 0.2247f, top = 0.325f, right = 0.7514f, bottom = 0.39f,
                onClick = onCada
            )
        } else {
            Capa(R.drawable.boton_frecuencia, "Cada")
            TextoEn(
                left = 0.2388f, top = 0.3287f, right = 0.764f, bottom = 0.3937f,
                texto = cadaTexto,
                tamano = 0.06f,
                color = ColorNegro
            )
            ZonaTactil(
                left = 0.2388f, top = 0.3287f, right = 0.764f, bottom = 0.3937f,
                onClick = onCada
            )
        }

        if (desdeTexto == null) {
            Capa(R.drawable.boton_desde, "Desde")
            ZonaTactil(
                left = 0.2261f, top = 0.4088f, right = 0.7528f, bottom = 0.4756f,
                onClick = onDesde
            )
        } else {
            Capa(R.drawable.boton_fecha, "Desde")
            TextoEn(
                left = 0.2008f, top = 0.415f, right = 0.7907f, bottom = 0.4681f,
                texto = desdeTexto,
                tamano = 0.04f,
                color = ColorNegro
            )
            ZonaTactil(
                left = 0.2008f, top = 0.415f, right = 0.7907f, bottom = 0.4681f,
                onClick = onDesde
            )
        }

        Capa(R.drawable.linea_recordatorio)
        CampoTexto(
            left = 0.119f, top = 0.507f, right = 0.722f, bottom = 0.538f,
            valor = titulo,
            onCambio = onTituloCambio,
            tamano = 0.045f,
            color = ColorClaro,
            placeholder = "Título del recordatorio"
        )

        Capa(R.drawable.boton_atras, "Atras")
        Capa(R.drawable.boton_listo, "Listo")

        ZonaTactil(
            left = 0.257f, top = 0.6637f, right = 0.9466f, bottom = 0.7419f,
            onClick = onListo
        )
        ZonaTactil(
            left = 0.0463f, top = 0.6637f, right = 0.2584f, bottom = 0.74f,
            onClick = onAtras
        )
    }
}
