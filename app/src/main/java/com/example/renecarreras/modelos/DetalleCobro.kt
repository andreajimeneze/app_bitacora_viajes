package com.example.renecarreras.modelos

import com.example.renecarreras.ui.Interface.ItemAdapter

data class DetalleCobro(
    val fechaCobro: String,
    //val numViajes: Int,
    //val kmRecorridos: Double,
    val facturado: Int,
    val cobrado: Int,
    val efectivo: Int,
    val transferencia: Int
) : ItemAdapter  {
    val porCobrar: Int get() = facturado - cobrado
    override val fecha: String
        get() = fechaCobro
    override val monto: Int
        get() = facturado
    override val detalle: String
        get() = "Cobrado: $cobrado - Por cobrar: $porCobrar"
}
