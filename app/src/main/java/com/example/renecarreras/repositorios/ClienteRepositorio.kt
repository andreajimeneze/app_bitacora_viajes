package com.example.renecarreras.repositorios

import android.content.ContentValues
import com.example.renecarreras.database.DbHelper
import com.example.renecarreras.modelos.Cliente
import com.example.renecarreras.modelos.DetalleCliente
import com.example.renecarreras.modelos.DetalleCobro
import com.example.renecarreras.modelos.ViajeCliente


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
            SELECT cl.id_cliente, cl.nombre, cl.direccion, cl.telefono, COUNT(v.id_viaje) AS cantidad_viajes
            FROM clientes cl
            LEFT JOIN viajes v ON v.id_cliente = cl.id_cliente
            WHERE cl.estado = 1
            GROUP BY cl.id_cliente
            ORDER BY cantidad_viajes , cl.nombre
           
        """.trimIndent()

        db.rawQuery(query, null).use { cursor ->
            while (cursor.moveToNext()) {
                listaClientes.add(
                    Cliente(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow("id_cliente")),
                        nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                        direccion = cursor.getString(cursor.getColumnIndexOrThrow("direccion")),
                        telefono = cursor.getString(cursor.getColumnIndexOrThrow("telefono"))
                    )
                )
            }
            return listaClientes
        }
    }
}