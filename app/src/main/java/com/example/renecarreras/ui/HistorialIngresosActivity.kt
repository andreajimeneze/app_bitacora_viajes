package com.example.renecarreras.ui

import android.content.res.Resources
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.renecarreras.R
import com.example.renecarreras.database.DbHelperObject
import com.example.renecarreras.repositorios.ViajeRepositorio
import com.example.renecarreras.servicios.ViajeServicio
import com.example.renecarreras.ui.Interface.OnItemInterface
import com.example.renecarreras.utils.configurarBtnBack
import java.util.Calendar
import java.util.Locale

class HistorialIngresosActivity : AppCompatActivity(), OnItemInterface<> {
    val dbHelper by lazy { DbHelperObject.get(this) }
    val servicio by lazy { ViajeServicio(ViajeRepositorio(dbHelper)) }
    var mesSeleccionado: Int = 0
    private lateinit var tvFacturado: TextView
    private lateinit var tvCobrado: TextView
    private lateinit var tvEfectivo: TextView
    private lateinit var tvTransferencia: TextView
    private lateinit var tvPorPagar: TextView
    val anio = Calendar.getInstance().get(Calendar.YEAR)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_historial_ingresos)
        configurarBtnBack()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvFacturado = findViewById(R.id.tvFacturado)
        tvCobrado = findViewById(R.id.tvCobrado)
        tvEfectivo =  findViewById(R.id.tvEfectivo)
        tvTransferencia = findViewById(R.id.tvTransferencia)
        tvPorPagar = findViewById(R.id.tvPorPagar)

        val meses = resources.getStringArray(R.array.meses)
        val arrayAdapterMonth = ArrayAdapter(this, R.layout.item_dropdown, meses)
        val dropdownMeses = findViewById<AutoCompleteTextView>(R.id.acMes)
        dropdownMeses.setAdapter(arrayAdapterMonth)


        val resultadoAnual = servicio.obtenerIngresoAnual(anio.toString())

        if(resultadoAnual != null) {
            tvFacturado.mostrarMonto(resultadoAnual.facturado)
            tvCobrado.mostrarMonto(resultadoAnual.cobrado)
            tvEfectivo.mostrarMonto(resultadoAnual.efectivo)
            tvTransferencia.mostrarMonto(resultadoAnual.transferencia)
            tvPorPagar.mostrarMonto(resultadoAnual.porPagar)
        }


        dropdownMeses.setOnItemClickListener { _, _, position, _ ->
            mesSeleccionado = position + 1
            actualizarTotales()


        }
    }

    private fun actualizarTotales() {

        val mesNum = mesSeleccionado

        val mes = "%d-%02d".format(Locale.US, anio, mesNum)

        val resultado = servicio.obtenerIngresoMensual(mes)

        if(resultado != null) {
            tvFacturado.mostrarMonto(resultado.facturado)
            tvCobrado.mostrarMonto(resultado.cobrado)
            tvEfectivo.mostrarMonto(resultado.efectivo )
            tvTransferencia.mostrarMonto(resultado.transferencia )
            tvPorPagar.mostrarMonto(resultado.porPagar )
        }
    }

    private fun TextView.mostrarMonto(monto: Int) {
        text = "$ $monto"
    }

}