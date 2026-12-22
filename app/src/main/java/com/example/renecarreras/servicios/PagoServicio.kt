package com.example.renecarreras.servicios

import com.example.renecarreras.modelos.PagoViaje
import com.example.renecarreras.modelos.Viaje
import com.example.renecarreras.repositorios.PagoRepositorio

class PagoServicio(private val repositorio : PagoRepositorio) {

    fun registrarPago(pagosViaje: List<PagoViaje>, viaje: Viaje) : List<Long> {
        require(pagosViaje.all { it.idViaje == viaje.idViaje} ) { "Hay pagos que no corresponden a este viaje"}
        require(pagosViaje.all { it.monto > 0 }) { "Cada pago debe ser mayor a 0"}

        viaje.precio?.let {
            precio ->
            val deuda = viaje.precio!! - repositorio.totalPagado(idViaje = viaje.idViaje)
            require(pagosViaje.sumOf { it.monto } <= deuda ) { "El monto supera la deuda ${deuda}" }
        }

        return repositorio.registrarPagoRepositorio(pagosViaje, viaje)
    }
}