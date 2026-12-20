package com.example.renecarreras.repositorios

import com.example.renecarreras.database.DbHelper
import com.example.renecarreras.modelos.ResumenIngresoDiario

class ViajeRepositorio(private val dbHelper: DbHelper) {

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

        val db = dbHelper.readableDatabase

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
}