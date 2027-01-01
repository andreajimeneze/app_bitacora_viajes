package com.example.renecarreras.modelos

import com.example.renecarreras.ui.Interface.ItemAdapter
import java.math.RoundingMode

data class CargaBencina(
    val id: Long = 0,
    val fechaHora: String,
    val precioLitro: Int,
    val montoCargado: Int
) : ItemAdapter {
    val litrosCargados: Double get() = (montoCargado.toDouble() / precioLitro)
        .toBigDecimal()
        .setScale(2, RoundingMode.DOWN)
        .toDouble()

    override val fecha: String
        get() = fechaHora
    override val monto: Int
        get() = montoCargado
    override val detalle: String
        get() = "$litrosCargados litros -  $ $precioLitro p/lt"

}

