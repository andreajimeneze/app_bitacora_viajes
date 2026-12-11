package com.example.renecarreras.modelos

data class Usuario(
    val id: Int = 0,
    val nombre: String,
    val email: String,
    val passwordHash: String
) {
    override fun toString() ="Usuario(id=$id, nombre=$nombre)"
}
