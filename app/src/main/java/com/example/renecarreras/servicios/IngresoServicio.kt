package com.example.renecarreras.servicios

import com.example.renecarreras.modelos.Cliente
import com.example.renecarreras.modelos.DetalleCliente
import com.example.renecarreras.modelos.DetalleCobro
import com.example.renecarreras.repositorios.IngresoRepositorio
import com.example.renecarreras.repositorios.Periodo

class IngresoServicio(private val repositorio: IngresoRepositorio) {
    fun obtenerIngresoAnual(anio: String) : DetalleCobro? {
        return repositorio.obtenerIngresosRepo(Periodo.ANIO, anio)
    }

    fun obtenerIngresoMensual(mes: String) : DetalleCobro? {
        return repositorio.obtenerIngresosRepo(Periodo.MES, mes)
    }

//    fun obtenerIngresoDiario(mes: String) : DetalleCobro? {
//        val  repositorio.obtenerIngresosRepo(Periodo.MES, mes)
//    }

    fun obtenerIngresosMesPorCliente(cliente: Cliente?, mes: String) : List<DetalleCliente> {
        return repositorio.obtenerIngresosClientesRepo(cliente, mes)
    }
}