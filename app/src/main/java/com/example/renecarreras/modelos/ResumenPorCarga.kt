package com.example.renecarreras.modelos

import com.example.renecarreras.ui.Interface.ItemAdapter
import java.math.RoundingMode

data class ResumenPorCarga(
    val fechaHora: String,
    val total: Int,
    val litros: Double,
    val precio: Int
) : ItemAdapter {
    val litrosTruncados = litros
        .toBigDecimal()
        .setScale(2, RoundingMode.DOWN)
        .toDouble()
    override val fecha: String
        get() = fechaHora
    override val monto: Int
        get() = total
    override val detalle: String
        get() = "Litros: $litrosTruncados - Precio por litro: $precio"
}
