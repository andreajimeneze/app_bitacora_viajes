package com.example.renecarreras.repositorios

import android.content.ContentValues
import com.example.renecarreras.database.DbHelper
import com.example.renecarreras.modelos.PagoViaje
import com.example.renecarreras.modelos.Viaje
import androidx.core.database.sqlite.transaction
import com.example.renecarreras.modelos.MetodoPago
import com.example.renecarreras.modelos.ViajePorPagar

class PagoRepositorio(private val dbHelper: DbHelper) {


    fun totalPagadoRepositorio(idViaje: Long): Int {
        val query = """
            SELECT COALESCE(SUM(monto), 0) FROM pagos_viaje WHERE id_viaje = ?
        """.trimIndent()

        val db = dbHelper.readableDatabase

        return db.rawQuery(query, arrayOf(idViaje.toString())).use { cursor ->
            cursor.moveToFirst()
            cursor.getInt(0)
        }
    }

    fun registrarPagoRepositorio(pagos: List<PagoViaje>, viaje: Viaje): List<Long> {

        val db = dbHelper.writableDatabase

        return db.transaction {
            pagos.map { pagoViaje ->
                val values = ContentValues().apply {
                    put("id_viaje", viaje.idViaje)
                    put("id_metodo", pagoViaje.metodo.id)
                    put("fecha_pago", pagoViaje.fechaPago)
                    put("monto", pagoViaje.monto)
                }
                insertOrThrow("pagos_viaje", null, values)
            }
        }
    }

    fun obtenerViajePorPagarRepositorio(idCliente: Long) : List<ViajePorPagar> {
        val query = """
            SELECT pv.id_viaje, SUM(pv.monto) AS total_pagado, v.precio 
            FROM pagos_viaje pv
            JOIN viaje v ON pv.id_viaje = v.id_viaje
            WHERE id_cliente = ?
            GROUP BY pv.id_viaje, v.precio
            HAVING total_pagado >= v.precio
            ORDER BY v.horario_salida, v.id_viaje
        """.trimIndent()

        val db = dbHelper.readableDatabase
        val viajes = mutableListOf<ViajePorPagar>()
        db.rawQuery(query, arrayOf(idCliente.toString())).use {
            c ->
            while (c.moveToNext()) {
                viajes.add(
                    ViajePorPagar(c.getLong(0), c.getInt(1), c.getInt(2))
                )
            }
        }
        return viajes
    }

    fun registrarPagoDeudaRepositorio(idCliente: Long, pagos: List<Pair<MetodoPago, Int>>, fechaPago: String) {
        val db = dbHelper.writableDatabase

            val viajesPorPagar = obtenerViajePorPagarRepositorio(idCliente)
            for ((metodo, monto) in pagos) {
                var disponible = monto
                for(viaje in viajesPorPagar) {
                    if (disponible <= 0) break
                    val abono = minOf(disponible, viaje.saldo)

                    val valores = ContentValues().apply {
                        put("id_viaje", viaje.idViaje)
                        put("id_metodo", metodo.id)
                        put("fecha_pago", fechaPago)
                        put("monto", abono)
                    }

                    db.insertOrThrow("pagos_viaje", null, valores)
                    disponible -= abono
                }
            }
    }
}