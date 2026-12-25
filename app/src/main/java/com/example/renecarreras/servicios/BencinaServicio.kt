package com.example.renecarreras.servicios

import android.util.Log
import com.example.renecarreras.modelos.CargaBencina
import com.example.renecarreras.modelos.GastoBencina
import com.example.renecarreras.modelos.ResumenBencinaDia
import com.example.renecarreras.repositorios.BencinaRepositorio
import com.example.renecarreras.utils.formatearFecha
import java.text.SimpleDateFormat
import java.util.*

class BencinaServicio(private val repositorio: BencinaRepositorio) {

    fun cargarBencina(precioLitro: Int?, montoCargado: Int?) : Boolean {

        // Validar que los valores no sean nulos y sean mayores a cero
        if (precioLitro == null || montoCargado == null || precioLitro <= 0 || montoCargado <= 0) return false

        val ahora = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())

        repositorio.guardarCargaRepo(CargaBencina(fechaHora = ahora, precioLitro = precioLitro, montoCargado = montoCargado))
        return true
    }

    fun calcularGasto(mes: String) : GastoBencina {
        val cargas = repositorio.obtenerCargasPorMesRepo().filter { it.fechaHora.startsWith(mes) }

        return GastoBencina(
            total = cargas.sumOf { it.montoCargado },
            cantidad = cargas.size
        )
    }

    fun obtenerGastosMes(mes: String) : List<CargaBencina> {
        return repositorio.obtenerCargasPorMesRepo().filter { it.fechaHora.startsWith(mes) }
    }

    fun obtenerGastosDia(fecha: String) : List<CargaBencina> {
        return repositorio.obtenerCargasPorMesRepo().filter { it.fechaHora.startsWith(fecha.take(10)) }
    }

    fun resumenDiario() : List<ResumenBencinaDia> {
        val cargas = repositorio.obtenerCargasPorMesRepo()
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

    fun resumenAnioActual() : GastoBencina? {
        val anioActual = Calendar.getInstance().get(Calendar.YEAR).toString()
        Log.d("BENCINA", "anio=$anioActual resultado=${repositorio.obtenerCargaAnual(anioActual)}")
        return repositorio.obtenerCargaAnual(anioActual)
    }
}