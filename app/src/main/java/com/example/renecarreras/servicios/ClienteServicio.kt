package com.example.renecarreras.servicios

import com.example.renecarreras.modelos.Cliente
import com.example.renecarreras.modelos.GastoCliente
import com.example.renecarreras.modelos.ResumenCliente
import com.example.renecarreras.repositorios.ClienteRepositorio

class ClienteServicio(private val repositorio: ClienteRepositorio) {

    fun registrarCliente(cliente: Cliente) : Long  {

        val clienteBd = repositorio.obtenerClientePorNombreRepo(cliente.nombre)

        if(clienteBd != null ) {
            throw IllegalArgumentException("Cliente ya existe")
        }
        return repositorio.crearClienteRepo(cliente)
    }

    fun obtenerClientes() : List<Cliente> {
        return repositorio.obtenerClientesRepo()
    }

    fun obtenerGastoCliente(cliente: Cliente?, mes: String) : List<GastoCliente> {
        return repositorio.obtenerGastosClientesRepo(cliente, mes)
    }

    fun obtenerViajesDiariosCliente(cliente: Cliente) : List<ResumenCliente> {
        return repositorio.obtenerViajesDiariosPorClienteRepo(cliente)
    }
}