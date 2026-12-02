package com.example.dailybudhealthandreminders.ui.recordatorios

import android.content.Context
import com.example.dailybudhealthandreminders.R
import androidx.compose.ui.text.font.Font
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.TextUnit
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

internal val ColorNegro = Color.Black
internal val ColorClaro = Color(0xFFE4F4D4)
internal val ColorAmPm = Color(0xFFEEEFD3)
internal val FuenteApp: FontFamily = FontFamily(Font(R.font.lovelystrike))

internal enum class Unidad(val plural: String, val singular: String) {
    Dias("dias", "dia"),
    Horas("horas", "hora"),
    Minutos("minutos", "minuto")
}

private val FormatoFecha: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

internal fun formatearFecha(fechaIso: String): String =
    LocalDate.parse(fechaIso).format(FormatoFecha)

internal fun textoCada(cantidad: Int, unidad: Unidad): String {
    val nombre = if (cantidad == 1) unidad.singular else unidad.plural
    return "Cada $cantidad $nombre"
}

internal fun textoDesde(fechaIso: String, hora: Int, esAm: Boolean): String {
    val sufijo = if (esAm) "am" else "pm"
    return "Desde ${formatearFecha(fechaIso)} a las $hora $sufijo"
}

internal fun aviso(context: Context, texto: String) {
    Toast.makeText(context, texto, Toast.LENGTH_SHORT).show()
}

@Composable
internal fun Capa(@DrawableRes id: Int, descripcion: String? = null) {
    Image(
        painter = painterResource(id),
        contentDescription = descripcion,
        modifier = Modifier.fillMaxSize(),
        contentScale = ContentScale.FillBounds
    )
}

@Composable
internal fun rememberRecorte(
    @DrawableRes id: Int,
    left: Float,
    top: Float,
    right: Float,
    bottom: Float
): Painter {
    val bitmap = ImageBitmap.imageResource(id)
    return remember(bitmap, left, top, right, bottom) {
        BitmapPainter(
            image = bitmap,
            srcOffset = IntOffset(
                (bitmap.width * left).roundToInt(),
                (bitmap.height * top).roundToInt()
            ),
            srcSize = IntSize(
                (bitmap.width * (right - left)).roundToInt(),
                (bitmap.height * (bottom - top)).roundToInt()
            )
        )
    }
}

@Composable
internal fun BoxWithConstraintsScope.escalaSp(fraccion: Float): TextUnit =
    with(LocalDensity.current) { (maxWidth * fraccion).toSp() }

@Composable
internal fun BoxWithConstraintsScope.TextoEn(
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    texto: String,
    tamano: Float,
    color: Color,
    alineacion: Alignment = Alignment.Center
) {
    val tamanoSp = escalaSp(tamano)
    Box(
        modifier = Modifier
            .offset(x = maxWidth * left, y = maxHeight * top)
            .size(width = maxWidth * (right - left), height = maxHeight * (bottom - top)),
        contentAlignment = alineacion
    ) {
        Text(
            text = texto,
            color = color,
            fontSize = tamanoSp,
            fontFamily = FuenteApp,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip
        )
    }
}

@Composable
internal fun BoxWithConstraintsScope.CampoTexto(
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    valor: String,
    onCambio: (String) -> Unit,
    tamano: Float,
    color: Color,
    centrado: Boolean = false,
    teclado: KeyboardType = KeyboardType.Text,
    placeholder: String = ""
) {
    val focus = LocalFocusManager.current
    val alineacion = if (centrado) Alignment.Center else Alignment.CenterStart
    val estilo = TextStyle(
        color = color,
        fontSize = escalaSp(tamano),
        fontFamily = FuenteApp,
        textAlign = if (centrado) TextAlign.Center else TextAlign.Start
    )

    Box(
        modifier = Modifier
            .offset(x = maxWidth * left, y = maxHeight * top)
            .size(width = maxWidth * (right - left), height = maxHeight * (bottom - top)),
        contentAlignment = alineacion
    ) {
        BasicTextField(
            value = valor,
            onValueChange = onCambio,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            textStyle = estilo,
            cursorBrush = SolidColor(color),
            keyboardOptions = KeyboardOptions(
                keyboardType = teclado,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { focus.clearFocus() }),
            decorationBox = { campo ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = alineacion
                ) {
                    if (valor.isEmpty() && placeholder.isNotEmpty()) {
                        Text(
                            text = placeholder,
                            style = estilo,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    campo()
                }
            }
        )
    }
}
