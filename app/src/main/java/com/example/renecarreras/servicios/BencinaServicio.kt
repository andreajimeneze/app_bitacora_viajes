package com.example.renecarreras.servicios

import com.example.renecarreras.modelos.CargaBencina
import com.example.renecarreras.repositorios.BencinaRepositorio
import java.text.SimpleDateFormat
import java.util.*

class BencinaServicio(private val repositorio: BencinaRepositorio) {

    fun cargarBencina(precioLitro: Int?, montoCargado: Int?) : Boolean {

        // Validar que los valores no sean nulos y sean mayores a cero
        if (precioLitro == null || montoCargado == null || precioLitro <= 0 || montoCargado <= 0) return false

        val ahora = SimpleDateFormat("yyyy-MM-dd HH-mm-ss", Locale.US).format(Date())

        repositorio.guardarCarga(CargaBencina(fechaHora = ahora, precioLitro = precioLitro, montoCargado = montoCargado))
        return true
    }
}