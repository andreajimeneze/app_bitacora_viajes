package com.example.renecarreras.modelos

data class GastoCliente(
    val idCliente: Long = 0,
    var nombreCliente: String,
    val mes: String,
    val facturado: Int,
    val cobrado: Int,
    val efectivo: Int,
    val transferencia: Int

) {
    val porPagar: Int get() = facturado - cobrado
}
