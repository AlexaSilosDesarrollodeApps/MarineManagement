package com.example.marinemanagement

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import android.os.Bundle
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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.marinemanagement.ui.theme.MarineManagementTheme
import androidx.compose.ui.unit.dp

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
            Pantalla.Calendario -> PantallaCalendario()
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
@Composable
fun PantallaRecordatorios(onCalendario: () -> Unit) {
    var mostrarEmergencia by rememberSaveable {
        mutableStateOf(false)
    }
    PantallaConFondo(R.drawable.pantalla2) {
        Image(
            painter = painterResource(R.drawable.titulo_recordatorios),
            contentDescription = "Recordatorios",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )
        Image(
            painter = painterResource(R.drawable.boton_emergencia),
            contentDescription = "Botón de emergencia",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )
        Image(
            painter = painterResource(R.drawable.boton_calendario),
            contentDescription = "Calendario",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )
        // Zona táctil sobre el texto "CALENDARIO"
        ZonaTactil(
            left = 0.15f, top = 0.10f, right = 0.85f, bottom = 0.22f,
            onClick = onCalendario
        )
        // Zona táctil del botón de emergencia
        ZonaTactil(
            left = 0.28f,
            top = 0.35f,
            right = 0.70f,
            bottom = 0.54f,
            onClick = {
                mostrarEmergencia = true
            }
        )
    }

    if (mostrarEmergencia) {
        EmergenciaDialog(
            onCerrar = {
                mostrarEmergencia = false
            }
        )
    }
}
@Composable
fun PantallaCalendario() {
    PantallaConFondo(R.drawable.pantalla3)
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

// Área táctil invisible definida como fracciones (0f..1f) del tamaño de la pantalla.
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

@Composable
fun EmergenciaDialog(onCerrar: () -> Unit) {

    val context = LocalContext.current

    val preferences = remember {
        context.getSharedPreferences(
            "emergency_contacts",
            Context.MODE_PRIVATE
        )
    }

    // Load the three saved contacts
    val contacts = remember {
        mutableStateListOf<EmergencyContact?>().apply {
            repeat(3) { index ->
                val name = preferences.getString("name_$index", null)
                val phone = preferences.getString("phone_$index", null)

                add(
                    if (name != null && phone != null)
                        EmergencyContact(name, phone)
                    else null
                )
            }
        }
    }

    var editingIndex by rememberSaveable {
        mutableStateOf(-1)
    }

    var contactName by rememberSaveable {
        mutableStateOf("")
    }

    var contactPhone by rememberSaveable {
        mutableStateOf("")
    }

    AlertDialog(
        onDismissRequest = onCerrar,

        title = {
            Text(
                if (editingIndex == -1)
                    "Emergency Contacts"
                else
                    "Contact Information"
            )
        },

        text = {
            if (editingIndex == -1) {

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Choose one of your three contacts:")

                    contacts.forEachIndexed { index, contact ->

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            TextButton(
                                onClick = {
                                    editingIndex = index
                                    contactName = contact?.name ?: ""
                                    contactPhone = contact?.phone ?: ""
                                }
                            ) {
                                Text(
                                    contact?.name
                                        ?: "Add Contact ${index + 1}"
                                )
                            }

                            if (contact != null) {
                                TextButton(
                                    onClick = {
                                        val intent = Intent(
                                            Intent.ACTION_DIAL,
                                            Uri.parse("tel:${contact.phone}")
                                        )
                                        context.startActivity(intent)
                                    }
                                ) {
                                    Text("Call")
                                }
                            }
                        }
                    }
                }

            } else {

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    OutlinedTextField(
                        value = contactName,
                        onValueChange = { contactName = it },
                        label = { Text("Contact name") },
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = contactPhone,
                        onValueChange = { contactPhone = it },
                        label = { Text("Phone number") },
                        singleLine = true
                    )
                }
            }
        },

        confirmButton = {

            TextButton(
                onClick = {

                    if (editingIndex == -1) {
                        onCerrar()
                    } else {

                        if (
                            contactName.isNotBlank() &&
                            contactPhone.isNotBlank()
                        ) {

                            val contact = EmergencyContact(
                                contactName.trim(),
                                contactPhone.trim()
                            )

                            contacts[editingIndex] = contact

                            preferences.edit()
                                .putString(
                                    "name_$editingIndex",
                                    contact.name
                                )
                                .putString(
                                    "phone_$editingIndex",
                                    contact.phone
                                )
                                .apply()

                            editingIndex = -1
                        }
                    }
                }
            ) {
                Text(
                    if (editingIndex == -1) "Close" else "Save"
                )
            }
        },

        dismissButton = {

            if (editingIndex != -1) {

                Row {

                    TextButton(
                        onClick = {
                            editingIndex = -1
                        }
                    ) {
                        Text("Cancel")
                    }

                    if (contacts[editingIndex] != null) {

                        TextButton(
                            onClick = {

                                contacts[editingIndex] = null

                                preferences.edit()
                                    .remove("name_$editingIndex")
                                    .remove("phone_$editingIndex")
                                    .apply()

                                editingIndex = -1
                            }
                        ) {
                            Text("Delete")
                        }
                    }
                }
            }
        }
    )
}
