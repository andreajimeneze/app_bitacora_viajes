package com.example.renecarreras.modelos

import com.example.renecarreras.ui.Interface.ItemAdapter

data class ResumenDiario(
    val dia: String,
    val numViajes: Int,
    val kmRecorridos: Double,
    val detalleCobro: DetalleCobro
) : ItemAdapter {
    override val fecha: String
        get() = detalleCobro.fechaCobro
    override val monto: Int
        get() = detalleCobro.facturado
    override val detalle: String
        get() = "Cobrado: $ ${detalleCobro.cobrado} - Por cobrar: $ ${detalleCobro.porCobrar}"
}
