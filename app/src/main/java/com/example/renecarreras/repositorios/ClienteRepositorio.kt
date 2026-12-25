package com.example.renecarreras.repositorios

import android.content.ContentValues
import com.example.renecarreras.database.DbHelper
import com.example.renecarreras.modelos.Cliente
import com.example.renecarreras.modelos.GastoCliente
import com.example.renecarreras.modelos.ResumenCliente


class ClienteRepositorio(private val dbHelper: DbHelper) {

    private val db get() = dbHelper.readableDatabase
    private val dbEscritura get() = dbHelper.writableDatabase

    fun crearClienteRepo(cliente: Cliente) : Long {
        val values = ContentValues().apply {
            put("nombre", cliente.nombre)
            put("direccion", cliente.direccion)
            put("telefono", cliente.telefono)
        }

        return dbEscritura.insertOrThrow("clientes", null, values)
    }


    fun obtenerClientePorNombreRepo(nombreCliente: String) : Cliente? {
        val query = """
            SELECT id_cliente, nombre, direccion, telefono FROM clientes
            WHERE nombre = ?
        """.trimIndent()

        return db.rawQuery(query, arrayOf(nombreCliente)).use { cursor ->
            if(cursor.moveToFirst()) {
                 Cliente(
                     id = cursor.getLong(cursor.getColumnIndexOrThrow("id_cliente")),
                     nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                     direccion = cursor.getString(cursor.getColumnIndexOrThrow("direccion")),
                     telefono = cursor.getString(cursor.getColumnIndexOrThrow("telefono"))
                 )
            } else {
                null
            }
        }
    }
    fun obtenerClientesRepo() : List<Cliente> {

        val listaClientes = mutableListOf<Cliente>()

        val query = """
            SELECT id_cliente, nombre, direccion, telefono
            FROM clientes
            WHERE estado = 1
        """.trimIndent()

        db.rawQuery(query, null).use { cursor ->
            while (cursor.moveToNext()) {
                listaClientes.add(
                    Cliente(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow("id_cliente")),
                        nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                        direccion = cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                        telefono = cursor.getString(cursor.getColumnIndexOrThrow("telefono"))
                    )
                )
            }
            return listaClientes
        }
    }
    fun obtenerGastosClientesRepo(cliente: Cliente?, mes: String) : List<GastoCliente> {
        if (cliente == null) return emptyList()
        val listasGastosClientes = mutableListOf<GastoCliente>()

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
                listasGastosClientes.add(
                    GastoCliente(
                        idCliente = cursor.getLong(cursor.getColumnIndexOrThrow("id_cliente")),
                        nombreCliente = cursor.getString(cursor.getColumnIndexOrThrow("nombre_cliente")),
                        mes = cursor.getString(cursor.getColumnIndexOrThrow("mes")),
                        facturado = cursor.getInt(cursor.getColumnIndexOrThrow("facturado")),
                        cobrado = cursor.getInt(cursor.getColumnIndexOrThrow("cobrado")),
                        efectivo = cursor.getInt(cursor.getColumnIndexOrThrow("efectivo")),
                        transferencia = cursor.getInt(cursor.getColumnIndexOrThrow("transferencia"))
                    )
                )
            }
            return listasGastosClientes
        }
    }

    fun obtenerViajesDiariosPorClienteRepo(cliente: Cliente) : List<ResumenCliente> {

        val viajesCliente = mutableListOf<ResumenCliente>()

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
            while(cursor.moveToNext()) {
                viajesCliente.add(
                    ResumenCliente(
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
}