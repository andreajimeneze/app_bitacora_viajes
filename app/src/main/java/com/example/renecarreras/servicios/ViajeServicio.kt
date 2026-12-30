package com.example.renecarreras.servicios

import com.example.renecarreras.modelos.Cliente
import com.example.renecarreras.modelos.Viaje
import com.example.renecarreras.modelos.ViajeCliente
import com.example.renecarreras.repositorios.ViajeRepositorio

class ViajeServicio(private val repositorio: ViajeRepositorio) {

    fun crearNuevoViaje(viaje: Viaje) : Long? {
        val idViaje = repositorio.crearNuevoViajeRepositorio(viaje)

        if(idViaje < 0) return null
        return idViaje
    }

    fun finalizarViaje(idViaje: Long, kmLlegada: Double, horarioLlegada: String, precio: Int?) {
        return repositorio.cerrarViajeRepositorio(idViaje, kmLlegada, horarioLlegada, precio)
    }

    fun obtenerViaje(idViaje: Long) : Viaje? {
        return repositorio.obtenerViajeRepositorio(idViaje)
    }


    fun obtenerViajesDiariosCliente(cliente: Cliente) : List<ViajeCliente> {
        return repositorio.obtenerViajesDiariosPorClienteRepo(cliente)
    }

    fun obtenerKmOdometro() : Double? {
        return repositorio.obtenerUltimoKmRepo()
    }

    fun obtenerViajeEnCurso() : Viaje? {
        return repositorio.obtenerViajeEnCursoRepo()
    }
}