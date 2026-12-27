package com.example.renecarreras.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import com.example.renecarreras.R
import com.example.renecarreras.R.array.meses
import com.example.renecarreras.database.DbHelperObject
import com.example.renecarreras.modelos.Cliente
import com.example.renecarreras.repositorios.ClienteRepositorio
import com.example.renecarreras.repositorios.IngresoRepositorio
import com.example.renecarreras.repositorios.PagoRepositorio
import com.example.renecarreras.servicios.ClienteServicio
import com.example.renecarreras.servicios.IngresoServicio
import com.example.renecarreras.servicios.PagoServicio
import com.example.renecarreras.utils.configurarBtnBack
import com.example.renecarreras.utils.formatearFechaHora
import com.google.android.material.textfield.TextInputEditText
import java.util.Calendar
import java.util.Locale

class DetalleClienteActivity : AppCompatActivity() {
    private val dbHelper by lazy { DbHelperObject.get(this) }
    private val servicioCliente by lazy { ClienteServicio(ClienteRepositorio(dbHelper)) }
    private val servicioPago by lazy { PagoServicio(PagoRepositorio(dbHelper)) }
    private val servicioIngreso = IngresoServicio(IngresoRepositorio(dbHelper))
    var clienteSeleccionado: Cliente? = null
    var mesSeleccionado: Int? = null

    @SuppressLint("ResourceType")
    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_resumen_cliente)
        configurarBtnBack()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Dropdown cliente
        val clientes = servicioCliente.obtenerClientes()

        val arrayAdapter = ArrayAdapter(this, R.layout.item_dropdown, clientes)
        val dropdownClientes = findViewById<AutoCompleteTextView>(R.id.acCliente)
        dropdownClientes.setAdapter(arrayAdapter)

        dropdownClientes.setOnItemClickListener { parent, _, position, _ ->
            clienteSeleccionado = parent.getItemAtPosition(position) as Cliente
            actualizarTotales()
        }

        // Dropdown mes
        val meses = resources.getStringArray(meses)

        val arrayAdapterMonth = ArrayAdapter(this, R.layout.item_dropdown, meses)
        val dropdownMeses = findViewById<AutoCompleteTextView>(R.id.acMes)
        dropdownMeses.setAdapter(arrayAdapterMonth)

        dropdownMeses.setOnItemClickListener { _, _, position, _ ->
            mesSeleccionado = position + 1
            actualizarTotales()
        }

        actualizarTotales()

        val checkEfectivo = findViewById<CheckBox>(R.id.cbEfectivo)
        val checkTransf = findViewById<CheckBox>(R.id.cbTransferencia)
        val opcionEfectivo = findViewById<LinearLayout>(R.id.llMontoEfectivo)
        val opcionTransf = findViewById<LinearLayout>(R.id.llMontoTransferencia)
        val datoEfectivo = findViewById<TextInputEditText>(R.id.etMontoEfectivo)
        val datoTransf = findViewById<TextInputEditText>(R.id.etMontoTransferencia)
        val btnRegistrarPago = findViewById<Button>(R.id.btnRegistrarPago)

        opcionEfectivo.isVisible = checkEfectivo.isChecked
        opcionTransf.isVisible = checkTransf.isChecked

        checkEfectivo.setOnCheckedChangeListener { _, marcado ->
            opcionEfectivo.isVisible = marcado
        }
        checkTransf.setOnCheckedChangeListener { _, marcado ->
            opcionTransf.isVisible = marcado
        }

        btnRegistrarPago.setOnClickListener {

            val idCliente = clienteSeleccionado?.id
            val fechaPago = formatearFechaHora()
            val efectivoOk = checkEfectivo.isChecked
            val transfOk = checkTransf.isChecked

            if (!efectivoOk || !transfOk) return@setOnClickListener

            val montoEfectivo = datoEfectivo.text.toString().trim().toInt()
            val montoTransf = datoTransf.text.toString().trim().toInt()


//            if (idCliente != null) {
//                try {
//                    servicioPago.registrarPagoDeuda(idCliente , metodoPago, fechaPago, monto )
//                } catch (e: IllegalArgumentException) {
//                    Toast.makeText(this, e.message, Toast.LENGTH_LONG).show()
//                    return@setOnClickListener
//                }
//            }
            val intent = Intent(this, MenuActivity::class.java)
            startActivity(intent)
            finish()

        }
    }

    private fun actualizarTotales() {

        val cliente = clienteSeleccionado
        val mesNum = mesSeleccionado

        val tvFacturado = findViewById<TextView>(R.id.tvFacturado)
        val tvCobrado = findViewById<TextView>(R.id.tvCobrado)
        val tvEfectivo =  findViewById<TextView>(R.id.tvEfectivo)
        val tvTransferencia = findViewById<TextView>(R.id.tvTransferencia)
        val tvPorPagar = findViewById<TextView>(R.id.tvPorPagar)
        val linearPorPagar = findViewById<LinearLayout>(R.id.llPorPagar)
        val linearFormaPago = findViewById<LinearLayout>(R.id.formaPago)


        if(cliente == null || mesNum == null) {
            listOf(tvFacturado, tvCobrado, tvEfectivo, tvTransferencia, tvPorPagar).forEach { it.text = "" }
        }

        val anio = Calendar.getInstance().get(Calendar.YEAR)
        val mes = "%d-%02d".format(Locale.US, anio, mesNum)

        val resultado = servicioIngreso.obtenerIngresosMesPorCliente(cliente, mes)

        if(resultado.sumOf { it.detalleCobro.porCobrar } == 0) {
            linearPorPagar.visibility = View.GONE
        } else {
            linearPorPagar.visibility = View.VISIBLE
            linearFormaPago.visibility = View.VISIBLE
        }

        tvFacturado.mostrarMonto(resultado.sumOf { it.detalleCobro.facturado })
        tvCobrado.mostrarMonto(resultado.sumOf { it.detalleCobro.cobrado })
        tvEfectivo.mostrarMonto(resultado.sumOf { it.detalleCobro.efectivo })
        tvTransferencia.mostrarMonto(resultado.sumOf { it.detalleCobro.transferencia })
        tvPorPagar.mostrarMonto(resultado.sumOf { it.detalleCobro.porCobrar })
    }

    private fun TextView.mostrarMonto(monto: Int) {
        text = "$ $monto"
    }


}
