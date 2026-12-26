package com.example.renecarreras.modelos

data class DetalleCobro(
    val fechaCobro: String,
    //val numViajes: Int,
    //val kmRecorridos: Double,
    val facturado: Int,
    val cobrado: Int,
    val efectivo: Int,
    val transferencia: Int
)  {
    val porPagar: Int get() = facturado - cobrado
}
