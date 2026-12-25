package com.example.renecarreras.utils

import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val PATRON_FECHA_HORA = "yyyy-MM-dd HH:mm:ss"
private const val PATRON_FECHA_ISO = "yyyy-MM-dd"
private const val PATRON_HORA = "HH:mm"
private const val PATRON_FECHA = "dd/MM/yyyy"

private fun formatear(patron: String, fecha: Date?): String =
    if(fecha != null) SimpleDateFormat(patron, Locale.US).format(fecha) else ""

private fun parsear(texto: String, patron: String): Date? {
    val sdf = SimpleDateFormat(patron, Locale.US).apply { isLenient = false }
    val pos = ParsePosition(0)
    val fecha = sdf.parse(texto, pos)
    return if (pos.index == texto.length) fecha else null
}

fun formatearFechaHora(fecha: Date = Date()): String = formatear(PATRON_FECHA_HORA, fecha)

fun formatearFechaIso(fecha: Date = Date()): String = formatear(PATRON_FECHA_ISO, fecha)

fun formatearHora(fecha: Date? = Date()): String = formatear(PATRON_HORA, fecha)


fun formatearFecha(fechaHora: String): String {
    val entrada = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val salida = SimpleDateFormat("dd/MM/yyyy", Locale.US)

    val fecha = entrada.parse(fechaHora) ?: return fechaHora
    return salida.format(fecha)
}
fun parsearFecha(texto: String): Date? {
    val limpio = texto.trim()
    if (limpio.isEmpty()) return null
    return listOf(PATRON_FECHA_HORA, PATRON_FECHA_ISO, PATRON_FECHA)
        .firstNotNullOfOrNull { parsear(limpio, it) }
}

fun mismoMinuto(a: Date, b: Date): Boolean = a.time / 60_000 == b.time / 60_000