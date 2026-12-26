package com.example.renecarreras.modelos

import com.example.renecarreras.ui.Interface.ItemAdapter

data class ViajeCliente(
    val idCliente: Long = 0,
    val nombreCliente: String,
    val dia: String,
    val hora: String,
    val kmRecorridos: Double,
    val montoPagado: Int
) : ItemAdapter {
    override val detalle: String
        get() = nombreCliente
    override val fecha: String
        get() = "$dia horas - $kmRecorridos Km"
    override val monto: Int
        get() = montoPagado
}
