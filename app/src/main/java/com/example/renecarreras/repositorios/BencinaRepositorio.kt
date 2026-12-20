package com.example.renecarreras.repositorios

import android.content.ContentValues
import com.example.renecarreras.database.DbHelper
import com.example.renecarreras.modelos.CargaBencina
import kotlin.apply

class BencinaRepositorio(private val dbHelper: DbHelper) {

    fun guardarCarga(carga: CargaBencina) : Long {
        val value = ContentValues().apply {
            put("fecha_hora", carga.fechaHora)
            put("precio_litro", carga.precioLitro)
            put("monto_cargado", carga.montoCargado)
        }

        return dbHelper.writableDatabase.insertOrThrow("cargas_bencina", null, value)
    }

    fun obtenerCargasPorMes(fecha: String) : List<CargaBencina> {
        val listaCargas = mutableListOf<CargaBencina>()

        val query = """
            SELECT id_carga, fecha_hora, precio_litro, monto_cargado  
            FROM cargas_bencina 
            WHERE strftime('%Y-%m-%d-%H-M', fecha_hora) = ?
            ORDER BY fecha_hora
        """.trimIndent()

        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery(query, arrayOf(fecha))

        while(cursor.moveToNext()) {
            listaCargas.add(CargaBencina(
                id = cursor.getLong(0),
                fechaHora = cursor.getString(1),
                precioLitro = cursor.getInt(2),
                montoCargado = cursor.getInt(3)
            ))
        }
        return listaCargas
    }
}