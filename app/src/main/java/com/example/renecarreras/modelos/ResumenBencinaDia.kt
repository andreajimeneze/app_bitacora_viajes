package com.example.renecarreras.modelos

import com.example.renecarreras.ui.Interface.ItemAdapter

data class ResumenBencinaDia(
    val fechaHora: String,
    val total: Int,
    val cantidad: Int,
    val litros: Double
) : ItemAdapter {
    override val fecha: String
        get() = fechaHora
    override val monto: Int
        get() = total
    override val detalle: String
        get() = "Cargas: $cantidad - Litros: $litros"

}
