package com.example.renecarreras.modelos

data class Viaje(
    var idViaje: Long = 0,
    var cliente: Cliente,
    var kmInicio: Double,
    var kmLlegada: Double? = null,
    var horarioSalida: String,
    var horarioLlegada: String? = null,
    var precio: Int? = null
) {
    val KmRecorridos: Double?
        get() = kmLlegada?.let {
            it - kmInicio
        }
}
