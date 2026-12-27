package com.example.renecarreras.servicios

import com.example.renecarreras.modelos.Cliente
import com.example.renecarreras.modelos.DetalleCliente
import com.example.renecarreras.modelos.DetalleCobro
import com.example.renecarreras.modelos.ResumenDiario
import com.example.renecarreras.repositorios.IngresoRepositorio
import com.example.renecarreras.repositorios.Periodo

class IngresoServicio(private val repositorio: IngresoRepositorio) {
    fun obtenerIngresoAnual(anio: String) : DetalleCobro? {
        return repositorio.obtenerResumenIngresosRepo(Periodo.ANIO, anio)
    }

    fun obtenerIngresoMensual(mes: String) : DetalleCobro? {
        return repositorio.obtenerResumenIngresosRepo(Periodo.MES, mes)
    }

    fun obtenerResumenDiario(mes: String) : List<ResumenDiario> {
        return repositorio.obtenerResumenMensualRepo(mes)
    }

    fun obtenerIngresoDiario(dia: String) : DetalleCobro? {
        return repositorio.obtenerResumenIngresosRepo(Periodo.DIA, dia)
    }

    fun obtenerIngresosMesPorCliente(cliente: Cliente?, mes: String) : List<DetalleCliente> {
        return repositorio.obtenerIngresosClientesRepo(cliente, mes)
    }
}