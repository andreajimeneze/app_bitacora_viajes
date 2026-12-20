package com.example.renecarreras.servicios

import com.example.renecarreras.modelos.Cliente
import com.example.renecarreras.modelos.GastoCliente
import com.example.renecarreras.modelos.ResumenCliente
import com.example.renecarreras.repositorios.ClienteRepositorio

class ClienteServicio(private val repositorio: ClienteRepositorio) {

    fun obtenerGastoCliente(cliente: Cliente, mes: String) : List<GastoCliente> {
        return repositorio.obtenerGastosClientesRepo(cliente, mes)
    }

    fun obtenerViajesDiariosCliente(cliente: Cliente) : List<ResumenCliente> {
        return repositorio.obtenerViajesDiariosPorClienteRepo(cliente)
    }
}