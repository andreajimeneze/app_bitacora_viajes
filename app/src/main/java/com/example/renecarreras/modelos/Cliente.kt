package com.example.renecarreras.modelos

data class Cliente(
    var id: Long = 0,
    var nombre: String = "",
    var telefono: String = "",
    var direccion: String = "",
    var estado: Int = 1
) {
    override fun toString() = nombre
}
