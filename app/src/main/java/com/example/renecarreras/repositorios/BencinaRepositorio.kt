package com.example.renecarreras.repositorios

import android.content.ContentValues
import com.example.renecarreras.database.DbHelper
import com.example.renecarreras.modelos.CargaBencina

class BencinaRepositorio(private val dbHelper: DbHelper) {

    fun guardarCarga(carga: CargaBencina) : Long {
        val value = ContentValues().apply {
            put("fecha_hora", carga.fechaHora)
            put("precio_litro", carga.precioLitro)
            put("monto_cargado", carga.montoCargado)
        }

        return dbHelper.writableDatabase.insertOrThrow("cargas_bencina", null, value)
    }
}