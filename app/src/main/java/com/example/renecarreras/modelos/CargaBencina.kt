package com.example.renecarreras.modelos

data class CargaBencina(
    val id: Long = 0,
    val fechaHora: String,
    val precioLitro: Int,
    val montoCargado: Int
) {
    val litrosCargados get() = montoCargado / precioLitro
}
