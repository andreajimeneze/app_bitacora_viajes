package com.example.renecarreras.repositorios

import android.content.ContentValues
import android.database.Cursor
import android.util.Log
import com.example.renecarreras.database.DbHelper
import com.example.renecarreras.modelos.CargaBencina
import com.example.renecarreras.modelos.GastoBencina
import kotlin.apply

class BencinaRepositorio(private val dbHelper: DbHelper) {

    fun guardarCargaRepo(carga: CargaBencina): Long {
        val value = ContentValues().apply {
            put("fecha_hora", carga.fechaHora)
            put("precio_litro", carga.precioLitro)
            put("monto_cargado", carga.montoCargado)
        }

        return dbHelper.writableDatabase.insertOrThrow("cargas_bencina", null, value)
    }

    fun obtenerCargasPorMesRepo(): List<CargaBencina> {
        val listaCargas = mutableListOf<CargaBencina>()

        val query = """
            SELECT id_carga, fecha_hora, precio_litro, monto_cargado  
            FROM cargas_bencina 
            ORDER BY fecha_hora
        """.trimIndent()

        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery(query, null)

        while (cursor.moveToNext()) {
            listaCargas.add(
                CargaBencina(
                    id = cursor.getLong(0),
                    fechaHora = cursor.getString(1),
                    precioLitro = cursor.getInt(2),
                    montoCargado = cursor.getInt(3)
                )
            )
        }
        return listaCargas
    }

    fun obtenerCargaAnual(anio: String): GastoBencina? {
        val query = """
            SELECT SUM(monto_cargado) AS monto_anual, COUNT(*) AS cantidad_cargas
            FROM cargas_bencina
            WHERE strftime('%Y', fecha_hora) = ?
        """.trimIndent()

        val db = dbHelper.readableDatabase
        db.rawQuery("SELECT fecha_hora FROM cargas_bencina LIMIT 1", null).use { c ->
            if (c.moveToFirst()) Log.d("BENCINA", "fecha=${c.getString(0)}")
            else Log.d("BENCINA", "la tabla está vacía")
        }

        db.rawQuery(query, arrayOf(anio)).use { cursor ->

            if (!cursor.moveToFirst()) return null

            return GastoBencina(
                total = cursor.getInt(cursor.getColumnIndexOrThrow("monto_anual")),
                cantidad = cursor.getInt(cursor.getColumnIndexOrThrow("cantidad_cargas"))
            )
        }

    }


}
