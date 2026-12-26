package com.example.renecarreras.ui

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.renecarreras.R
import com.example.renecarreras.database.DbHelperObject
import com.example.renecarreras.modelos.CargaBencina
import com.example.renecarreras.utils.formatearFecha
import com.example.renecarreras.repositorios.BencinaRepositorio
import com.example.renecarreras.servicios.BencinaServicio
import com.example.renecarreras.ui.Interface.OnItemInterface
import com.example.renecarreras.utils.configurarBtnBack

class BencinaDiariaActivity : AppCompatActivity(), OnItemInterface<CargaBencina> {
    private lateinit var cargaBencina: RecyclerView
    private val dbHelper by lazy { DbHelperObject.get(this) }
    private val servicio by lazy { BencinaServicio(BencinaRepositorio(dbHelper)) }
    private lateinit var fecha: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bencina_diaria)
        configurarBtnBack()

        fecha = intent.getStringExtra("fecha") ?: ""
        cargaBencina = findViewById(R.id.rvResumen)
        val tvFecha = findViewById<TextView>(R.id.tvFechaCarga)
        val tvMontoCarga = findViewById<TextView>(R.id.tvMontoCarga)

        cargaBencina.layoutManager = LinearLayoutManager(this)
        cargarCompraBencina()
        tvFecha.text = formatearFecha(fecha)
        tvMontoCarga.text = "$ ${items.sumOf { it.montoCargado }}"
    }

    override var items: List<CargaBencina> = emptyList()

    override fun onItemClick(item: CargaBencina) {

    }

    override fun onActionClick(item: CargaBencina) {

    }

    private fun cargarCompraBencina() {
        items = servicio.obtenerGastosDia(fecha)
        cargaBencina.adapter = BencinaAdapter(this)
    }
}