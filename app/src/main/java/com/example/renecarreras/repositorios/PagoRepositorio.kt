package com.example.renecarreras.repositorios

import android.content.ContentValues
import androidx.core.database.sqlite.transaction
import com.example.renecarreras.database.DbHelper
import com.example.renecarreras.modelos.MetodoPago
import com.example.renecarreras.modelos.PagoViaje
import com.example.renecarreras.modelos.Viaje

class PagoRepositorio(private val dbHelper: DbHelper) {

    private val viajeRepo by lazy { ViajeRepositorio(dbHelper) }

    fun registrarPago(pagoViaje: PagoViaje) : Long {
        val values = ContentValues().apply {
            put("id_viaje", pagoViaje.idViaje)
            put("id_metodo", pagoViaje.metodo.id)
            put("fecha_pago", pagoViaje.fechaPago)
            put("monto", pagoViaje.monto)
        }

        val db = dbHelper.writableDatabase

        return db.insertOrThrow("pagos_viaje", null, values)
    }

    fun pagarViaje(viaje: Viaje, pagosViaje: List<PagoViaje>) {

        val db = dbHelper.writableDatabase
        db.beginTransaction()

        try {
            viajeRepo.cerrarViaje(viaje)
            pagosViaje.forEach { registrarPago(it) }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }
}