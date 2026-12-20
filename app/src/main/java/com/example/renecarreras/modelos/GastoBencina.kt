package com.example.renecarreras.modelos

data class GastoBencina(
    val total: Int,
    val cantidad: Int
) {
    val hayCargas: Boolean get() = cantidad > 0
}
