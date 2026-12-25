package com.example.renecarreras.ui

import android.annotation.SuppressLint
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
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.renecarreras.R
import com.example.renecarreras.R.array.meses
import com.example.renecarreras.database.DbHelperObject
import com.example.renecarreras.modelos.ResumenBencinaDia
import com.example.renecarreras.repositorios.BencinaRepositorio
import com.example.renecarreras.servicios.BencinaServicio
import com.example.renecarreras.utils.configurarBtnBack
import com.example.renecarreras.utils.formatearFechaHora
import java.util.Calendar
import java.util.Locale

class HistorialBencinaActivity : AppCompatActivity() {
    private val dbHelper by lazy { DbHelperObject.get(this) }
    private val servicio by lazy { BencinaServicio(BencinaRepositorio(dbHelper)) }
    var mesSeleccionado: String = ""
    private lateinit var resumenDiario: RecyclerView
    private var cargaDia: ResumenBencinaDia? = null

    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_historial_bencina)
        configurarBtnBack()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val totalGastado = findViewById<TextView>(R.id.tvGastado)
        val transacciones = findViewById<TextView>(R.id.tvTransacciones)
        resumenDiario = findViewById<RecyclerView>(R.id.rvResumen)

        resumenDiario.layoutManager = LinearLayoutManager(this)

        val sinCargaMes = findViewById<TextView>(R.id.txtSinCargas)

        // Dropdown mes
        val meses = resources.getStringArray(meses)

        val arrayAdapterMonth = ArrayAdapter(this, R.layout.item_dropdown, meses)
        val dropdownMeses = findViewById<AutoCompleteTextView>(R.id.acMes)
        dropdownMeses.setAdapter(arrayAdapterMonth)

        dropdownMeses.setOnItemClickListener { _, _, position, _ ->
            val anio = Calendar.getInstance().get(Calendar.YEAR)
            mesSeleccionado = String.format(Locale.US, "%d-%02d", anio, position + 1)


            val gastosBencina = servicio.calcularGasto(mesSeleccionado)
            val total = gastosBencina.total
            val numTrans = gastosBencina.cantidad
            Toast.makeText(
                this,
                "mes: $mesSeleccionado, gastado: $total, transacciones: $numTrans",
                Toast.LENGTH_LONG
            ).show()

            totalGastado.text = "$ ${gastosBencina.total}"
            transacciones.text = gastosBencina.cantidad.toString()
        }

        cargarResumenDiario()
    }

    private fun cargarResumenDiario() {

        val resumen = servicio.resumenDiario()
        resumenDiario.adapter = BencinaAdapter(resumen) { seleccion ->
            cargaDia = seleccion
        }
    }
}