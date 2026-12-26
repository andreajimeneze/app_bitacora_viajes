package com.example.renecarreras.servicios

import com.example.renecarreras.modelos.DetalleCobro
import com.example.renecarreras.modelos.ResumenIngresoDiario
import com.example.renecarreras.modelos.Viaje
import com.example.renecarreras.repositorios.Periodo
import com.example.renecarreras.repositorios.ViajeRepositorio

class ViajeServicio(private val repositorio: ViajeRepositorio) {

    fun crearNuevoViaje(viaje: Viaje) : Long {
        return repositorio.crearNuevoViajeRepositorio(viaje)
    }

    fun finalizarViaje(idViaje: Long, kmLlegada: Double, horarioLlegada: String, precio: Int) {
        return repositorio.cerrarViajeRepositorio(idViaje, kmLlegada, horarioLlegada, precio)
    }

    fun obtenerViaje(idViaje: Long) : Viaje? {
        return repositorio.obtenerViajeRepositorio(idViaje)
    }

    fun obtenerIngresoAnual(anio: String) : DetalleCobro? {
        return repositorio.obtenerIngresosRepo(Periodo.ANIO, anio)
    }

    fun obtenerIngresoMensual(mes: String) : DetalleCobro? {
        return repositorio.obtenerIngresosRepo(Periodo.MES, mes)
    }

    fun obtenerIngresoDiario(dia: String) : DetalleCobro? {
        return repositorio.obtenerIngresosRepo(Periodo.DIA, dia)
    }
}