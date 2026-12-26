package com.example.renecarreras.repositorios

import android.content.ContentValues
import com.example.renecarreras.database.DbHelper
import com.example.renecarreras.modelos.Cliente
import com.example.renecarreras.modelos.DetalleCobro
import com.example.renecarreras.modelos.ResumenIngresoDiario
import com.example.renecarreras.modelos.Viaje

enum class Periodo(val formato: String) {
    DIA("%Y-%m-%d"),
    MES("%Y-%m"),
    ANIO("%Y")
}

class ViajeRepositorio(private val dbHelper: DbHelper) {
    private val db get() = dbHelper.readableDatabase
    private val dbEscritura get() = dbHelper.writableDatabase


    fun obtenerIngresosRepo(periodo: Periodo, valor: String): DetalleCobro? {

        val query = """
            SELECT SUM(v.precio) AS facturado,
            SUM(COALESCE(p.total, 0)) AS cobrado,
            SUM(COALESCE(p.efectivo, 0)) AS efectivo,
            SUM(COALESCE(p.transferencia, 0)) AS transferencia
            FROM viajes v
            LEFT JOIN (
                SELECT pv.id_viaje,
                SUM(pv.monto) AS total,
                SUM(CASE WHEN m.nombre_metodo = 'Efectivo' THEN pv.monto END) AS efectivo,
                SUM(CASE WHEN m.nombre_metodo = 'Transferencia' THEN pv.monto END) AS transferencia
                FROM pagos_viaje pv
                JOIN metodo_pago m ON m.id_metodo = pv.id_metodo
                GROUP BY pv.id_viaje
            ) p ON p.id_viaje = v.id_viaje
            WHERE strftime(?, horario_salida) = ?
        """.trimIndent()

        return db.rawQuery(query, arrayOf(periodo.formato, valor)).use { cursor ->
            if (!cursor.moveToFirst()) return@use null

            DetalleCobro(
                fechaCobro = periodo.formato,
                facturado = cursor.getInt(cursor.getColumnIndexOrThrow("facturado")),
                cobrado = cursor.getInt(cursor.getColumnIndexOrThrow("cobrado")),
                efectivo = cursor.getInt(cursor.getColumnIndexOrThrow("efectivo")),
                transferencia = cursor.getInt(cursor.getColumnIndexOrThrow("transferencia"))
            )

        }
    }

    fun crearNuevoViajeRepositorio(viaje: Viaje): Long {
        val values = ContentValues().apply {
            put("id_cliente", viaje.cliente.id.toString())
            put("km_inicio", viaje.kmInicio.toString())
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
}
