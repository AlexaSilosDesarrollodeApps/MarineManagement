package com.example.dailybudhealthandreminders

import android.content.Context
import com.example.dailybudhealthandreminders.ui.recordatorios.ReminderScreen
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.compose.ui.text.font.FontFamily.Companion.Monospace
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dailybudhealthandreminders.ui.calendario.FeelingsScreen
import com.example.dailybudhealthandreminders.ui.theme.MarineManagementTheme


enum class Pantalla { Inicio, Principal, Calendario }
// Estas son las tres pantallas de la aplicación
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MarineManagementTheme {
                MarineManagementApp()
            }
        }
    }
}

@Composable
fun MarineManagementApp() {
    var pantalla by rememberSaveable { mutableStateOf(Pantalla.Inicio) }

    // Para ir hacia la pantalla anterior, se usa el botón de retroceso del dispositivo
    BackHandler(enabled = pantalla != Pantalla.Inicio) {
        pantalla = when (pantalla) {
            Pantalla.Calendario -> Pantalla.Principal
            else -> Pantalla.Inicio
        }
    }

    AnimatedContent(
        targetState = pantalla,
        modifier = Modifier.fillMaxSize(),
        transitionSpec = {
            // Desvanece la pantalla actual, y aparece la siguiente
            fadeIn(tween(durationMillis = 500, delayMillis = 500)) togetherWith
                    fadeOut(tween(durationMillis = 500))
        },
        label = "transicionPantallas"
    ) { destino ->
        when (destino) {
            Pantalla.Inicio -> PantallaInicio(
                onIniciar = { pantalla = Pantalla.Principal }
            )
            Pantalla.Principal -> PantallaRecordatorios(
                onCalendario = { pantalla = Pantalla.Calendario }
            )
            Pantalla.Calendario -> PantallaCalendario(
                onAtras = { pantalla = Pantalla.Principal }
            )
        }
    }
}


@Composable
fun PantallaInicio(onIniciar: () -> Unit) {
    PantallaConFondo(R.drawable.pantalla1) {
        // Texto "Toca para iniciar .." (PNG transparente del mismo tamaño que la pantalla)
        Image(
            painter = painterResource(R.drawable.toca_iniciar),
            contentDescription = "Toca para iniciar",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )
        // Zona táctil sobre el texto
        ZonaTactil(
            left = 0.08f, top = 0.37f, right = 0.92f, bottom = 0.46f,
            onClick = onIniciar
        )
    }
}

private enum class Vista { Menu, Emergencia, Recordatorios, Calendarios }
@Composable
fun PantallaRecordatorios(onCalendario: () -> Unit) {
    var vista by rememberSaveable {
        mutableStateOf(Vista.Menu)
    }

    BackHandler(enabled = vista != Vista.Menu) {
        vista = Vista.Menu
    }

    PantallaConFondo(R.drawable.pantalla2) {
        AnimatedContent(
            targetState = vista,
            modifier = Modifier.fillMaxSize(),
            transitionSpec = {
                fadeIn(tween(durationMillis = 500, delayMillis = 500)) togetherWith
                        fadeOut(tween(durationMillis = 500))
            },
            label = "transicionVistas"
        ) { destino ->
            when (destino) {
                Vista.Menu -> BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(R.drawable.titulo_recordatorios),
                        contentDescription = "Recordatorios",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.FillBounds
                    )

                    Image(
                        painter = painterResource(R.drawable.boton_emergencia),
                        contentDescription = "Botón de emergencia",
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.84f)
                            .align(Alignment.TopCenter)
                            .offset(y = maxHeight * 0.42f),
                        contentScale = ContentScale.Fit
                    )

                    Image(
                        painter = painterResource(R.drawable.boton_calendario),
                        contentDescription = "Calendario",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.FillBounds
                    )

                    ZonaTactil(
                        left = 0.15f, top = 0.10f, right = 0.85f, bottom = 0.22f,
                        onClick = onCalendario
                    )

                    ZonaTactil(
                        left = 0.05f, top = 0.22f, right = 0.96f, bottom = 0.35f,
                        onClick = { vista = Vista.Recordatorios }
                    )

                    ZonaTactil(
                        left = 0.28f, top = 0.45f, right = 0.70f, bottom = 0.60f,
                        onClick = { vista = Vista.Emergencia }
                    )
                }

                Vista.Emergencia -> EmergenciaPanel(
                    onCerrar = { vista = Vista.Menu }
                )

                Vista.Recordatorios -> ReminderScreen()

                Vista.Calendarios -> FeelingsScreen()
            }
        }
    }
}

@Composable
fun PantallaCalendario(onAtras: () -> Unit = {}) {
    PantallaConFondo(R.drawable.pantalla2) {
        FeelingsScreen(
            onAtras = onAtras,
            onListo = onAtras
        )
    }
}

@Composable
fun PantallaConFondo(
    @DrawableRes fondo: Int,
    contenido: @Composable BoxWithConstraintsScope.() -> Unit = {}
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(fondo),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )
        contenido()
    }
}

// Definiendo el área táctil
@Composable
fun BoxWithConstraintsScope.ZonaTactil(
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .offset(x = maxWidth * left, y = maxHeight * top)
            .size(width = maxWidth * (right - left), height = maxHeight * (bottom - top))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null, // sin efecto ripple
                onClick = onClick
            )
    )
}


data class EmergencyContact(
    val name: String,
    val phone: String
)
private const val SlotLeft = 0.087f
private const val SlotRight = 0.90f

private val SlotsVertical = listOf(
    0.378f to 0.468f,
    0.490f to 0.580f,
    0.601f to 0.691f
)
@Composable
fun EmergenciaPanel(onCerrar: () -> Unit) {

    val context = LocalContext.current

    val preferences = remember {
        context.getSharedPreferences(
            "emergency_contacts",
            Context.MODE_PRIVATE
        )
    }

    val contacts = remember {
        mutableStateListOf<EmergencyContact?>().apply {
            repeat(3) { index ->
                val name = preferences.getString("name_$index", null)
                val phone = preferences.getString("phone_$index", null)

                add(
                    if (name != null && phone != null) {
                        EmergencyContact(name, phone)
                    } else {
                        null
                    }
                )
            }
        }
    }

    var editingIndex by rememberSaveable {
        mutableStateOf(-1)
    }

    var selectedIndex by rememberSaveable {
        mutableStateOf(-1)
    }

    var contactName by rememberSaveable {
        mutableStateOf("")
    }

    var contactPhone by rememberSaveable {
        mutableStateOf("")
    }

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        // Cuadro de emergencia
        Image(
            painter = painterResource(R.drawable.contactos_cuadro),
            contentDescription = "Contactos de emergencia",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )

        // Los tres slots de los contactos
        Image(
            painter = painterResource(R.drawable.contacto1),
            contentDescription = "Contacto 1",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )

        Image(
            painter = painterResource(R.drawable.contacto2),
            contentDescription = "Contacto 2",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )

        Image(
            painter = painterResource(R.drawable.contacto3),
            contentDescription = "Contacto 3",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )

        // Aquí se muestra la info guardada de cada contacto
        contacts.forEachIndexed { index, contact ->

            if (contact != null) {
                val (slotTop, slotBottom) = SlotsVertical[index]

                Box(
                    modifier = Modifier
                        .offset(
                            x = maxWidth * SlotLeft,
                            y = maxHeight * slotTop
                        )
                        .size(
                            width = maxWidth * (SlotRight - SlotLeft),
                            height = maxHeight * (slotBottom - slotTop)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = contact.name,
                            fontSize = 18.sp,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )

                        Text(
                            text = contact.phone,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // áreas clickeables
        val slotPositions = listOf(
            0.35f to 0.48f,
            0.52f to 0.64f,
            0.68f to 0.80f
        )

        SlotsVertical.forEachIndexed { index, (top, bottom) ->

            ZonaTactil(
                left = SlotLeft,
                top = top,
                right = SlotRight,
                bottom = bottom,
                onClick = {
                    if (contacts[index] == null) {
                        contactName = ""
                        contactPhone = ""
                        editingIndex = index
                    } else {
                        selectedIndex = index
                    }
                }
            )
        }

        // Cerrar botón xdxd
        TextButton(
            onClick = onCerrar,
            modifier = Modifier.offset(
                x = maxWidth * 0.72f,
                y = maxHeight * 0.30f
            )
        ) {
            Text("Cerrar", fontFamily = Monospace)
        }
    }

    // Opciones de editar, llamar o cancelar a cada contacto
    if (selectedIndex != -1) {

        val contact = contacts[selectedIndex]

        AlertDialog(
            onDismissRequest = {
                selectedIndex = -1
            },
            title = {
                Text(contact?.name ?: "Contacto", fontFamily = Monospace)
            },
            text = {
                Text("¿Qué deseas hacer?", fontFamily = Monospace)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val index = selectedIndex

                        contactName = contacts[index]?.name ?: ""
                        contactPhone = contacts[index]?.phone ?: ""

                        selectedIndex = -1
                        editingIndex = index
                    }
                ) {
                    Text("Editar", fontFamily = Monospace)
                }
            },
            dismissButton = {
                Row {
                    TextButton(
                        onClick = {
                            contact?.let {
                                val intent = Intent(
                                    Intent.ACTION_DIAL,
                                    Uri.parse("tel:${it.phone}")
                                )
                                context.startActivity(intent)
                            }

                            selectedIndex = -1
                        }
                    ) {
                        Text("Llamar", fontFamily = Monospace)
                    }

                    TextButton(
                        onClick = {
                            selectedIndex = -1
                        }
                    ) {
                        Text("Cancelar", fontFamily = Monospace)
                    }
                }
            }
        )
    }

    // Editar contacto
    if (editingIndex != -1) {

        AlertDialog(
            onDismissRequest = {
                editingIndex = -1
            },
            title = {
                Text("Información del contacto")
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = contactName,
                        onValueChange = {
                            contactName = it
                        },
                        label = {
                            Text("Nombre")
                        },
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = contactPhone,
                        onValueChange = {
                            contactPhone = it
                        },
                        label = {
                            Text("Número telefónico")
                        },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (
                            contactName.isNotBlank() &&
                            contactPhone.isNotBlank()
                        ) {
                            val index = editingIndex

                            val contact = EmergencyContact(
                                contactName.trim(),
                                contactPhone.trim()
                            )

                            contacts[index] = contact

                            preferences.edit()
                                .putString("name_$index", contact.name)
                                .putString("phone_$index", contact.phone)
                                .apply()

                            editingIndex = -1
                        }
                    }
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                Row {
                    TextButton(
                        onClick = {
                            editingIndex = -1
                        }
                    ) {
                        Text("Cancelar")
                    }

                    if (contacts[editingIndex] != null) {
                        TextButton(
                            onClick = {
                                val index = editingIndex

                                contacts[index] = null

                                preferences.edit()
                                    .remove("name_$index")
                                    .remove("phone_$index")
                                    .apply()

                                editingIndex = -1
                            }
                        ) {
                            Text("Eliminar")
                        }
                    }
                }
            }
        )
    }
}