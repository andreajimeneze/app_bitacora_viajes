package com.example.renecarreras.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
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
import com.example.renecarreras.ui.Interface.ItemAdapter
import com.example.renecarreras.ui.Interface.OnItemInterface
import com.example.renecarreras.utils.configurarBtnBack
import java.util.Calendar
import java.util.Locale

class HistorialBencinaActivity : AppCompatActivity(), OnItemInterface<ResumenBencinaDia> {
    private val dbHelper by lazy { DbHelperObject.get(this) }
    private val servicio by lazy { BencinaServicio(BencinaRepositorio(dbHelper)) }
    var mesSeleccionado: String = ""
    private lateinit var resumenDiario: RecyclerView
    private lateinit var sinCargaMes: TextView
    override var items: List<ResumenBencinaDia> = emptyList()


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
        resumenDiario = findViewById(R.id.rvResumen)

        resumenDiario.layoutManager = LinearLayoutManager(this)

        sinCargaMes = findViewById(R.id.txtSinCargas)

        // Dropdown mes
        val meses = resources.getStringArray(meses)

        val arrayAdapterMonth = ArrayAdapter(this, R.layout.item_dropdown, meses)
        val dropdownMeses = findViewById<AutoCompleteTextView>(R.id.acMes)
        dropdownMeses.setAdapter(arrayAdapterMonth)

        // Muestra gasto anual al abrir pantalla
        val gastoAnual = servicio.resumenAnioActual()
        if (gastoAnual != null) {
            totalGastado.text = "$ ${gastoAnual.total}"
            transacciones.text = gastoAnual.cantidad.toString()
        }

        // Muestra gasto en el el mes
        dropdownMeses.setOnItemClickListener { _, _, position, _ ->
            val anio = Calendar.getInstance().get(Calendar.YEAR)
            mesSeleccionado = String.format(Locale.US, "%d-%02d", anio, position + 1)


            val gastosBencina = servicio.calcularGasto(mesSeleccionado)

            totalGastado.text = "$ ${gastosBencina.total}"
            transacciones.text = gastosBencina.cantidad.toString()

            if (!gastosBencina.hayCargas) {
                sinCargaMes.visibility = View.VISIBLE
                resumenDiario.visibility = View.INVISIBLE
            } else {
                sinCargaMes.visibility = View.GONE
                resumenDiario.visibility = View.VISIBLE
                cargarResumenDiario()
            }
        }
    }

    private fun cargarResumenDiario() {

        items = servicio.resumenDiario()
        resumenDiario.adapter = BencinaAdapter(this)
    }

    override fun onItemClick(item: ResumenBencinaDia) {
        val intent = Intent(this, BencinaDiariaActivity::class.java)
        intent.putExtra("fecha", item.fechaHora)
        startActivity(intent)
    }

    override fun onActionClick(item: ResumenBencinaDia) {
        Toast.makeText(this, "RESUMEN CARGADO CORRECTAMENTE", Toast.LENGTH_LONG).show()
    }
}

