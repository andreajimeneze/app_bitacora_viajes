package com.example.renecarreras.modelos

data class ViajePorPagar(
    val idViaje: Long,
    val precio: Int,
    val totalPagado: Int
) {
    val saldo: Int get() = precio - totalPagado
}
