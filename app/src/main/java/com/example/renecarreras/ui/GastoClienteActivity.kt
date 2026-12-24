package com.example.renecarreras.ui

import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.renecarreras.R
import com.example.renecarreras.R.array.meses
import com.example.renecarreras.database.DbHelperObject
import com.example.renecarreras.modelos.Cliente
import com.example.renecarreras.repositorios.ClienteRepositorio
import com.example.renecarreras.servicios.ClienteServicio
import com.example.renecarreras.utils.configurarBtnBack
import java.util.Calendar
import java.util.Locale

class GastoClienteActivity : AppCompatActivity() {
    private val dbHelper by lazy { DbHelperObject.get(this) }
    private val servicioCliente by lazy { ClienteServicio(ClienteRepositorio(dbHelper)) }
    var clienteSeleccionado:Cliente? = null
    var mesSeleccionado: Int? = null

    @SuppressLint("ResourceType")
    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_gasto_cliente)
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



    }

        private fun actualizarTotales() {
            val anio = Calendar.getInstance().get(Calendar.YEAR)
            val mes = "%d-%02d".format(Locale.US, anio, mesSeleccionado)
            val cliente = clienteSeleccionado ?: return

            val resultado = servicioCliente.obtenerGastoCliente(cliente, mes)

            findViewById<TextView>(R.id.tvFacturado).text = "${resultado.sumOf { it.facturado }}"
            findViewById<TextView>(R.id.tvEfectivo).text = "${resultado.sumOf { it.efectivo }}"
            findViewById<TextView>(R.id.tvTransferencia).text = "${resultado.sumOf { it.transferencia }}"
            findViewById<TextView>(R.id.tvPorPagar).text = "${resultado.sumOf { it.porPagar }}"
        }
    }
