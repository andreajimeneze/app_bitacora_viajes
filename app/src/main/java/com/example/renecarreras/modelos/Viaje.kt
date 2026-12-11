package com.example.renecarreras.modelos

data class Viaje(
    val id: Long = 0,
    val cliente: Cliente,
    val kmInicio: Double,
    val kmLlegada: Double,
    val horarioSalida: String,
    val horarioLlegada: String,
    val precio: Int
) {
    val KmRecorridos get() = kmLlegada - kmInicio
}
