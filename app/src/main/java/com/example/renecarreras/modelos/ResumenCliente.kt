package com.example.renecarreras.modelos

data class ResumenCliente(
    val idCliente: Long = 0,
    val nombreCliente: String,
    val dia: String,
    val hora: String,
    val kmRecorridos: Double,
    val montoPagado: Int
)
