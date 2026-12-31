package com.example.renecarreras.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.renecarreras.R
import com.example.renecarreras.database.DbHelperObject
import com.example.renecarreras.modelos.ResumenDiario
import com.example.renecarreras.repositorios.IngresoRepositorio
import com.example.renecarreras.servicios.IngresoServicio
import com.example.renecarreras.ui.Interface.OnItemInterface
import com.example.renecarreras.utils.configurarBtnBack
import java.util.Calendar
import java.util.Locale

class HistorialIngresosActivity : AppCompatActivity(), OnItemInterface<ResumenDiario> {
    val dbHelper by lazy { DbHelperObject.get(this) }
    val servicio by lazy { IngresoServicio(IngresoRepositorio(dbHelper)) }
    var mesSeleccionado: Int = 0
    private lateinit var tvFacturado: TextView
    private lateinit var tvCobrado: TextView
    private lateinit var tvEfectivo: TextView
    private lateinit var tvTransferencia: TextView
    private lateinit var porCobrar: TextView
    override var items: List<ResumenDiario> = emptyList()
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
        porCobrar = findViewById(R.id.tvPorCobrar)
        resumenDiario = findViewById(R.id.rvResumen)
        sinData = findViewById(R.id.tvSinData)
        val tituloFacturado = findViewById<TextView>(R.id.tvTituloFacturado)
        val cajaPorCobrar = findViewById<LinearLayout>(R.id.cajaPorCobrar)
        resumenDiario.layoutManager = LinearLayoutManager(this)

        val meses = resources.getStringArray(R.array.meses)
        val arrayAdapterMonth = ArrayAdapter(this, R.layout.item_dropdown, meses)
        val dropdownMeses = findViewById<AutoCompleteTextView>(R.id.acMes)
        dropdownMeses.setAdapter(arrayAdapterMonth)


        val resultadoAnual = servicio.obtenerIngresoAnual(anio.toString())

        if(resultadoAnual != null) {
            tituloFacturado.setText("Facturado Año")
            tvFacturado.mostrarMonto(resultadoAnual.facturado)
            tvCobrado.text = resultadoAnual.textoCobrado
            tvEfectivo.mostrarMonto(resultadoAnual.efectivo)
            tvTransferencia.mostrarMonto(resultadoAnual.transferencia)
            porCobrar.mostrarMonto(resultadoAnual.porCobrar)
        }

        if(resultadoAnual?.porCobrar == 0) {
            cajaPorCobrar.visibility = View.GONE
        }

        dropdownMeses.setOnItemClickListener { _, _, position, _ ->
            mesSeleccionado = position + 1
            val mesNum = mesSeleccionado

            mes = "%d-%02d".format(Locale.US, anio, mesNum)

            val ingresoMensual = servicio.obtenerIngresoMensual(mes)

            if(ingresoMensual != null) {
                tituloFacturado.setText("Facturado Mes")
                tvFacturado.mostrarMonto(ingresoMensual.facturado)
                tvCobrado.mostrarMonto(ingresoMensual.cobrado)
                tvEfectivo.mostrarMonto(ingresoMensual.efectivo )
                tvTransferencia.mostrarMonto(ingresoMensual.transferencia )
                porCobrar.mostrarMonto(ingresoMensual.porCobrar )
            }

            ingresoMensual?.hayFacturacion?.let {
                if (!it) {
                    sinData.visibility = View.VISIBLE
                    resumenDiario.visibility = View.INVISIBLE
                } else {
                    sinData.visibility = View.GONE
                    resumenDiario.visibility = View.VISIBLE
                    mostrarIngresoDia()
                }
            }
        }
    }

    private fun mostrarIngresoDia() {

        items = servicio.obtenerResumenDiario(mes)
        resumenDiario.adapter = Adapter(this)
    }
    private fun TextView.mostrarMonto(monto: Int) {
        text = "$ $monto"
    }

    override fun onItemClick(item: ResumenDiario) {
        val intent = Intent(this, IngresoDiarioActivity:: class.java)
        intent.putExtra("dia", item.dia)
        startActivity(intent)
    }

    override fun onActionClick(item: ResumenDiario) {
        TODO("Not yet implemented")
    }


}