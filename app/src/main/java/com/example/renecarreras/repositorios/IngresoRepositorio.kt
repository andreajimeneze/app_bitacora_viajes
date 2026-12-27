package com.example.renecarreras.repositorios

import com.example.renecarreras.database.DbHelper
import com.example.renecarreras.modelos.Cliente
import com.example.renecarreras.modelos.DetalleCliente
import com.example.renecarreras.modelos.DetalleCobro

class IngresoRepositorio(private val dbHelper: DbHelper) {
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

    fun obtenerIngresosClientesRepo(cliente: Cliente?, mes: String) : List<DetalleCliente> {

        if (cliente == null) return emptyList()
        val listaDetalle = mutableListOf<DetalleCliente>()

        val query = """
            SELECT cl.id_cliente, 
            cl.nombre AS nombre_cliente,  
            strftime('%Y-%m', v.horario_salida) AS mes, 
            SUM(v.precio) AS facturado,
            SUM(COALESCE(p.total, 0)) AS cobrado,
            SUM(COALESCE(p.efectivo, 0)) AS efectivo,
            SUM(COALESCE(p.transferencia, 0)) AS transferencia
            FROM viajes v
            JOIN clientes cl ON cl.id_cliente = v.id_cliente
            LEFT JOIN (
                SELECT pv.id_viaje,
                SUM(pv.monto) AS total,
                SUM(CASE WHEN m.nombre_metodo = 'Efectivo' THEN pv.monto END) AS efectivo,
                SUM(CASE WHEN m.nombre_metodo = 'Transferencia' THEN pv.monto END) AS transferencia
                FROM pagos_viaje pv
                JOIN metodo_pago m ON m.id_metodo = pv.id_metodo
                GROUP BY pv.id_viaje
            ) p ON p.id_viaje = v.id_viaje
            WHERE cl.id_cliente = ? 
            AND strftime('%Y-%m', v.horario_salida) = ?
                GROUP BY cl.id_cliente, strftime('%Y-%m', v.horario_salida)
        """.trimIndent()

        db.rawQuery(query, arrayOf(cliente.id.toString(), mes)).use{ cursor ->
            while (cursor.moveToNext()) {
                val cobro = DetalleCobro(
                    fechaCobro = mes,
                    facturado = cursor.getInt(cursor.getColumnIndexOrThrow("facturado")),
                    cobrado = cursor.getInt(cursor.getColumnIndexOrThrow("cobrado")),
                    efectivo = cursor.getInt(cursor.getColumnIndexOrThrow("efectivo")),
                    transferencia = cursor.getInt(cursor.getColumnIndexOrThrow("transferencia"))
                )
                listaDetalle.add(
                    DetalleCliente(
                        cliente = cliente,
                        detalleCobro = cobro
                    )
                )
            }
            return listaDetalle
        }
    }
}