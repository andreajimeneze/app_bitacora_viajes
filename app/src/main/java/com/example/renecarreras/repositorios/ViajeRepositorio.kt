package com.example.renecarreras.repositorios

import android.content.ContentValues
import com.example.renecarreras.database.DbHelper
import com.example.renecarreras.modelos.Cliente
import com.example.renecarreras.modelos.Viaje
import com.example.renecarreras.modelos.ViajeCliente

enum class Periodo(val formato: String) {
    DIA("%Y-%m-%d"),
    MES("%Y-%m"),
    ANIO("%Y")
}

class ViajeRepositorio(private val dbHelper: DbHelper) {
    private val db get() = dbHelper.readableDatabase
    private val dbEscritura get() = dbHelper.writableDatabase

    fun crearNuevoViajeRepositorio(viaje: Viaje): Long {
        val values = ContentValues().apply {
            put("id_cliente", viaje.cliente?.id)
            put("km_inicio", viaje.kmInicio)
            put("horario_salida", viaje.horarioSalida)
        }

        return dbEscritura.insertOrThrow("viajes", null, values)
    }

    fun cerrarViajeRepositorio(
        idViaje: Long,
        kmLlegada: Double?,
        horarioLlegada: String?,
        precio: Int?
    ) {
        val values = ContentValues().apply {
            put("km_llegada", kmLlegada)
            put("horario_llegada", horarioLlegada)
            put("precio", precio)
        }
        val filas =
            dbEscritura.update("viajes", values, "id_viaje = ?", arrayOf(idViaje.toString()))
        check(filas > 0) { "Viaje no encontrado" }
    }

    fun obtenerViajeRepositorio(idViaje: Long): Viaje? {
        val query = """
            SELECT cl.id_cliente, cl.nombre, cl.telefono, v.km_inicio, v.km_llegada, v.horario_salida, v.horario_llegada, v.precio
            FROM viajes v
            JOIN clientes cl ON cl.id_cliente = v.id_cliente
            WHERE id_viaje = ?
        """.trimIndent()

        return db.rawQuery(query, arrayOf(idViaje.toString())).use { cursor ->
            if (!cursor.moveToFirst()) return@use null

            fun col(nombre: String) = cursor.getColumnIndexOrThrow(nombre)

            val cliente = Cliente(
                id = cursor.getLong(col("id_cliente")),
                nombre = cursor.getString(col("nombre")),
                telefono = cursor.getString(col("telefono"))
            )

            Viaje(
                idViaje = idViaje,
                cliente = cliente,
                kmInicio = cursor.getDouble(col("km_inicio")),
                kmLlegada = cursor.getDouble(col("km_llegada")),
                horarioSalida = cursor.getString(col("horario_salida")),
                horarioLlegada = cursor.getString(col("horario_llegada")),
                precio = cursor.getInt(col("precio"))
            )

        }
    }

    fun obtenerViajesDiariosPorClienteRepo(cliente: Cliente): List<ViajeCliente> {

        val viajesCliente = mutableListOf<ViajeCliente>()

        val query = """
            SELECT cl.id_cliente, 
            cl.nombre AS nombre_cliente, 
            v.id_viaje,
            date(v.horario_salida) AS dia,  
            time(v.horario_salida) AS hora,
            v.km_llegada - v.km_salida AS km_recorridos,
            v.precio
            FROM clientes cl
            JOIN viajes v ON cl.id_cliente = v.id_cliente
            WHERE cl.id_cliente = ?
            ORDER BY v.horario_salida DESC
        """.trimIndent()

        db.rawQuery(query, arrayOf(cliente.id.toString())).use { cursor ->
            while (cursor.moveToNext()) {
                viajesCliente.add(
                    ViajeCliente(
                        idCliente = cursor.getLong(cursor.getColumnIndexOrThrow("id_cliente")),
                        nombreCliente = cursor.getString(cursor.getColumnIndexOrThrow("nombre_cliente")),
                        dia = cursor.getString(cursor.getColumnIndexOrThrow("dia")),
                        hora = cursor.getString(cursor.getColumnIndexOrThrow("hora")),
                        kmRecorridos = cursor.getDouble(cursor.getColumnIndexOrThrow("km_recorridos")),
                        montoPagado = cursor.getInt(cursor.getColumnIndexOrThrow("precio"))
                    )
                )
            }
            return viajesCliente
        }
    }

    fun obtenerUltimoKmRepo(): Double? {
        val query = """
            SELECT km_llegada
            FROM viajes
            WHERE km_llegada IS NOT NULL
            ORDER BY id_viaje DESC
            LIMIT 1
        """.trimIndent()

        return db.rawQuery(query, null).use { cursor ->
            if(cursor.moveToFirst()) cursor.getDouble(0) else null
        }
    }

    fun obtenerViajeEnCursoRepo(): Viaje? {
        val query = """
                SELECT v.id_viaje, v.km_inicio, v.horario_salida, cl.id_cliente, cl.nombre
                FROM viajes v
                LEFT JOIN clientes cl ON cl.id_cliente = v.id_cliente
                WHERE km_llegada ISNULL
                ORDER BY v.id_viaje DESC
                LIMIT 1
            """.trimIndent()

        return db.rawQuery(query, null).use { cursor ->
            if(cursor.moveToFirst()) {
                val cliente = if(cursor.isNull(cursor.getColumnIndexOrThrow("id_cliente"))) null else Cliente(
                    nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre"))
                )

                Viaje(
                    idViaje = cursor.getLong(cursor.getColumnIndexOrThrow("id_viaje")),
                    cliente = cliente,
                    kmInicio = cursor.getDouble(cursor.getColumnIndexOrThrow("km_inicio")),
                    horarioSalida = cursor.getString(cursor.getColumnIndexOrThrow("horario_salida"))
                )
            } else { null }
        }
    }
}


