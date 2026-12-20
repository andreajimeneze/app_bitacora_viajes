package com.example.renecarreras.repositorios

import android.content.ContentValues
import com.example.renecarreras.database.DbHelper
import com.example.renecarreras.modelos.ResumenIngresoDiario
import com.example.renecarreras.modelos.Viaje

class ViajeRepositorio(private val dbHelper: DbHelper) {
    private val db get() = dbHelper.readableDatabase
    private val dbEscritura get() = dbHelper.writableDatabase

    fun obtenerResumenDiarioViajesRepo(dia: String) : ResumenIngresoDiario? {

        val ingresoDiario = mutableListOf<ResumenIngresoDiario>()

        val query = """
            SELECT date(horario_salida) AS dia,
            COUNT(*) AS viajes,
            SUM(precio) AS monto_diario,
            SUM(km_llegada - km_salida) AS km_recorridos
            FROM viajes
            WHERE dia = ?
            GROUP BY dia
            ORDER BY dia DESC
        """.trimIndent()

        return db.rawQuery(query, arrayOf(dia)).use { cursor ->
            if (cursor.moveToFirst()) {

                ResumenIngresoDiario(
                    dia = cursor.getString(cursor.getColumnIndexOrThrow("dia")),
                    numViajes = cursor.getInt(cursor.getColumnIndexOrThrow("viajes")),
                    montoIngreso = cursor.getInt(cursor.getColumnIndexOrThrow("monto_diario")),
                    kmRecorridos = cursor.getDouble(cursor.getColumnIndexOrThrow("km_recorridos"))
                )
            } else {
                 null
            }
        }
    }

    fun crearNuevoViaje(viaje: Viaje) : Long {
        val values = ContentValues().apply {
            put("id_cliente", viaje.cliente.id.toString())
            put("km_inicio", viaje.kmInicio.toString())
            put("horario_salida", viaje.horarioSalida)
        }

        return dbEscritura.insertOrThrow("viajes", null, values)
    }


fun cerrarViaje(viaje: Viaje) {
    val values = ContentValues().apply {
        put("km_llegada", viaje.kmLlegada)
        put("horario_llegada", viaje.horarioLlegada)
        put("precio", viaje.precio)
    }

    val filas = dbEscritura.update("viajes", values, "id_viaje = ?", arrayOf(viaje.id.toString()))
    check(filas < 0) { "Viaje no encontrado" }
}

}