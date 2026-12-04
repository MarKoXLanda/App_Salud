package com.example.myapp.util

import androidx.compose.ui.graphics.Color
import com.example.myapp.ui.theme.NivelAlerta
import com.example.myapp.ui.theme.NivelBajo
import com.example.myapp.ui.theme.NivelNormal
import com.example.myapp.ui.theme.NivelPeligro
import com.example.myapp.ui.theme.NivelPrecaucion
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// Hoy a las 00:00 UTC (misma convención que el DatePicker de Material 3)
fun hoyUtc(): Long {
    val local = Calendar.getInstance()
    val y = local.get(Calendar.YEAR)
    val m = local.get(Calendar.MONTH)
    val d = local.get(Calendar.DAY_OF_MONTH)
    return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(y, m, d)
    }.timeInMillis
}

// Fecha como texto dd/MM/yy; siempre en UTC para no cambiar de día
fun formatFecha(millis: Long): String =
    SimpleDateFormat("dd/MM/yy", Locale.getDefault()).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }.format(Date(millis))

// Promedio sin decimales; si no hay datos muestra "--"
fun formatPromedio(valor: Double?): String =
    valor?.let { String.format(Locale.getDefault(), "%.0f", it) } ?: "--"

// Resultado del semáforo: texto + color
data class Nivel(val etiqueta: String, val color: Color)

// Glucosa en ayunas (ADA)
fun nivelGlucosa(g: Double): Nivel = when {
    g < 70 -> Nivel("Baja", NivelPeligro)
    g < 100 -> Nivel("Normal", NivelNormal)
    g < 126 -> Nivel("Prediabetes", NivelPrecaucion)
    else -> Nivel("Alta", NivelPeligro)
}

// Presión arterial (AHA); el orden importa, va de lo más grave a lo normal
fun nivelPresion(s: Double, d: Double): Nivel = when {
    s > 180 || d > 120 -> Nivel("Crisis", NivelPeligro)
    s >= 140 || d >= 90 -> Nivel("Hipertensión 2", NivelPeligro)
    s >= 130 || d >= 80 -> Nivel("Hipertensión 1", NivelAlerta)
    s >= 120 -> Nivel("Elevada", NivelPrecaucion)
    s < 90 || d < 60 -> Nivel("Baja", NivelBajo)
    else -> Nivel("Normal", NivelNormal)
}

// Oxigenación SpO2
fun nivelOxigeno(o: Double): Nivel = when {
    o >= 95 -> Nivel("Normal", NivelNormal)
    o >= 90 -> Nivel("Baja", NivelPrecaucion)
    else -> Nivel("Muy baja", NivelPeligro)
}
