package com.example.renecarreras.servicios

import com.example.renecarreras.modelos.MetodoPago
import com.example.renecarreras.modelos.PagoViaje
import com.example.renecarreras.modelos.Viaje
import com.example.renecarreras.repositorios.PagoRepositorio

class PagoServicio(private val repositorio : PagoRepositorio) {

    fun registrarPago(pagosViaje: List<PagoViaje>, viaje: Viaje) : List<Long> {
        require(pagosViaje.isNotEmpty()) { "No hay pagos para registrar" }
        require(pagosViaje.all { it.idViaje == viaje.idViaje} ) { "Hay pagos que no corresponden a este viaje"}
        require(pagosViaje.all { it.monto > 0 }) { "Cada pago debe ser mayor a 0"}

        viaje.precio?.let { precio ->
            val pagado = repositorio.totalPagadoRepositorio(idViaje = viaje.idViaje)
            val nuevo = pagosViaje.sumOf { it.monto }
            val deuda = precio - pagado

            android.util.Log.d("PAGOS", pagosViaje.joinToString("\n"))
            require(nuevo <= deuda) {
                "Precio: $precio, ya pagado: $pagado, intentas pagar: $nuevo"
            }
        }

        return repositorio.registrarPagoRepositorio(pagosViaje, viaje)
    }

    fun registrarPagoDeuda(idCliente: Long, pagos: List<Pair<MetodoPago, Int>>, fechaPago: String) {

        return repositorio.registrarPagoDeudaRepositorio(idCliente, pagos, fechaPago)
    }
}