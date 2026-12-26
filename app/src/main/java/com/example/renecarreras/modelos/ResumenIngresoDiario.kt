package com.example.renecarreras.modelos

import com.example.renecarreras.ui.Interface.ItemAdapter

data class ResumenIngresoDiario(
    val dia: String,
    val numViajes: Int,
    val kmRecorridos: Double,
    val montoIngreso: Int
) : ItemAdapter {
    override val detalle: String
        get() = TODO("Not yet implemented")
    override val fecha: String
        get() = TODO("Not yet implemented")
    override val monto: Int
        get() = TODO("Not yet implemented")
}
