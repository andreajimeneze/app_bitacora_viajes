package com.example.renecarreras.servicios

import com.example.renecarreras.modelos.Viaje
import com.example.renecarreras.repositorios.ViajeRepositorio

class ViajeServicio(private val repositorio: ViajeRepositorio) {

    fun crearNuevoViaje(viaje: Viaje) : Long {
        return repositorio.crearNuevoViaje(viaje)
    }

    fun finalizarViaje(idViaje: Long, kmLlegada: Double, horarioLlegada: String, precio: Int) {
        return repositorio.cerrarViaje(idViaje, kmLlegada, horarioLlegada, precio)
    }

    fun obtenerViaje(idViaje: Long) : Viaje? {
        return repositorio.obtenerViaje(idViaje)
    }
}