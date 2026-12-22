package com.example.renecarreras.modelos

data class ResumenPago(
    val id: Long = 0,
    val idViaje: Long,
    var efectivo: Int,
    var transferencia: Int,
    var fechaPago: String,
    var precio: Int
) {
    val deuda: Int
        get() = (precio - (efectivo + transferencia)).coerceAtLeast(0)
}
