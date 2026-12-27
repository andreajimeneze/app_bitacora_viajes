package com.example.renecarreras.ui

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.renecarreras.R
import com.example.renecarreras.database.DbHelperObject
import com.example.renecarreras.modelos.DetalleCobro
import com.example.renecarreras.repositorios.IngresoRepositorio
import com.example.renecarreras.repositorios.ViajeRepositorio
import com.example.renecarreras.servicios.IngresoServicio
import com.example.renecarreras.servicios.ViajeServicio
import com.example.renecarreras.ui.Interface.OnItemInterface
import com.example.renecarreras.utils.configurarBtnBack
import java.util.Calendar
import java.util.Locale

class HistorialIngresosActivity : AppCompatActivity(), OnItemInterface<DetalleCobro> {
    val dbHelper by lazy { DbHelperObject.get(this) }
    val servicio by lazy { IngresoServicio(IngresoRepositorio(dbHelper)) }
    var mesSeleccionado: Int = 0
    private lateinit var tvFacturado: TextView
    private lateinit var tvCobrado: TextView
    private lateinit var tvEfectivo: TextView
    private lateinit var tvTransferencia: TextView
    private lateinit var tvPorPagar: TextView
    override var items: List<DetalleCobro> = emptyList()
    private lateinit var resumenDiario: RecyclerView
    private lateinit var sinData: TextView
    val anio = Calendar.getInstance().get(Calendar.YEAR)
    var mes: String = ""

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
        resumenDiario = findViewById(R.id.rvResumen)
        sinData = findViewById(R.id.tvSinData)
        resumenDiario.layoutManager = LinearLayoutManager(this)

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
            tvPorPagar.mostrarMonto(resultadoAnual.porCobrar)
        }


        dropdownMeses.setOnItemClickListener { _, _, position, _ ->
            mesSeleccionado = position + 1
            actualizarMensual()

        }
    }

    private fun actualizarMensual() {

        val mesNum = mesSeleccionado

        mes = "%d-%02d".format(Locale.US, anio, mesNum)

        val ingresoMensual = servicio.obtenerIngresoMensual(mes)

        if(ingresoMensual != null) {
            tvFacturado.mostrarMonto(ingresoMensual.facturado)
            tvCobrado.mostrarMonto(ingresoMensual.cobrado)
            tvEfectivo.mostrarMonto(ingresoMensual.efectivo )
            tvTransferencia.mostrarMonto(ingresoMensual.transferencia )
            tvPorPagar.mostrarMonto(ingresoMensual.porCobrar )
        }
    }

//    private fun mostrarIngresoDia() {
//        val dia = "%d-%02d".format(Locale.US, anio, mes)
//        items = servicio.obtenerIngresoDiario()
//        resumenDiario.adapter = BencinaAdapter(this)
//    }
    private fun TextView.mostrarMonto(monto: Int) {
        text = "$ $monto"
    }


    override fun onItemClick(item: DetalleCobro) {
        TODO("Not yet implemented")
    }

    override fun onActionClick(item: DetalleCobro) {
        TODO("Not yet implemented")
    }

}