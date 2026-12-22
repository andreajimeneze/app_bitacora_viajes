package com.example.renecarreras.repositorios

import android.content.ContentValues
import com.example.renecarreras.database.DbHelper
import com.example.renecarreras.modelos.PagoViaje
import com.example.renecarreras.modelos.Viaje
import androidx.core.database.sqlite.transaction

class PagoRepositorio(private val dbHelper: DbHelper) {


    fun totalPagado(idViaje: Long): Int {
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

        db.transaction {
            try {
                val ids = pagos.map { pagoViaje ->
                    val values = ContentValues().apply {
                        put("id_viaje", viaje.idViaje)
                        put("id_metodo", pagoViaje.metodo.id)
                        put("fecha_pago", pagoViaje.fechaPago)
                        put("monto", pagoViaje.monto)
                    }
                    insertOrThrow("pagos_viaje", null, values)
                }
                return ids

            } finally {
            }
        }
    }
}