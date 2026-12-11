package com.example.renecarreras.modelos

data class PagoViaje(
    val id: Long = 0,
    val idViaje: Long,
    val metodo: MetodoPago,
    val fechaPago: String,
    val monto: Int
)
