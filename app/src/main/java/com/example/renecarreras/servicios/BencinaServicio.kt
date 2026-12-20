package com.example.renecarreras.servicios

import com.example.renecarreras.modelos.CargaBencina
import com.example.renecarreras.modelos.GastoBencina
import com.example.renecarreras.modelos.ResumenBencinaDia
import com.example.renecarreras.repositorios.BencinaRepositorio
import java.text.SimpleDateFormat
import java.util.*

class BencinaServicio(private val repositorio: BencinaRepositorio) {

    fun cargarBencinaRepo(precioLitro: Int?, montoCargado: Int?) : Boolean {

        // Validar que los valores no sean nulos y sean mayores a cero
        if (precioLitro == null || montoCargado == null || precioLitro <= 0 || montoCargado <= 0) return false

        val ahora = SimpleDateFormat("yyyy-MM-dd HH-mm-ss", Locale.US).format(Date())

        repositorio.guardarCarga(CargaBencina(fechaHora = ahora, precioLitro = precioLitro, montoCargado = montoCargado))
        return true
    }

    fun calcularGastoRepo(fecha: String) : GastoBencina {
        val cargas = repositorio.obtenerCargasPorMes(fecha)

        return GastoBencina(
            total = cargas.sumOf { it.montoCargado },
            cantidad = cargas.size
        )
    }

    fun obtenerGastosMesRepo(fecha: String) : List<CargaBencina> {
        return repositorio.obtenerCargasPorMes(fecha.take(7))
    }

    fun obtenerGastosDiaRepo(fecha: String) : List<CargaBencina> {
        return repositorio.obtenerCargasPorMes(fecha).filter { it.fechaHora.startsWith(fecha.take(10)) }
    }

    fun resumenDiarioRepo(fecha: String) : List<ResumenBencinaDia> {
        val cargas = repositorio.obtenerCargasPorMes(fecha)
        val dias = cargas.map { it.fechaHora.take(10) }.distinct()

        val resumen = mutableListOf<ResumenBencinaDia>()

        for(dia in dias) {
            val cargasDia = cargas.filter { it.fechaHora.startsWith(dia) }

            resumen.add(ResumenBencinaDia(
                fechaHora = dia,
                total = cargasDia.sumOf { it.montoCargado },
                cantidad = cargasDia.size,
                litros = cargasDia.sumOf { it.litrosCargados }.toDouble()
            )

            )
        }
        return resumen.reversed()
    }

}