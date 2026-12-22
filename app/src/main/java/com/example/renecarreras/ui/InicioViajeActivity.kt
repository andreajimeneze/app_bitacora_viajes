package com.example.renecarreras.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.LinearLayout
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.renecarreras.R
import com.example.renecarreras.database.DbHelperObject
import com.example.renecarreras.modelos.Cliente
import com.example.renecarreras.modelos.Viaje
import com.example.renecarreras.repositorios.ClienteRepositorio
import com.example.renecarreras.repositorios.ViajeRepositorio
import com.example.renecarreras.servicios.ClienteServicio
import com.example.renecarreras.servicios.ViajeServicio
import com.example.renecarreras.utils.configurarBtnBack
import com.example.renecarreras.utils.formatearFechaHora

class InicioViajeActivity : AppCompatActivity() {

    private val viewModel: ViajeViewModel by viewModels()
    private val dbHelper by lazy { DbHelperObject.get(this) }
    private val servicioCliente by lazy { ClienteServicio(ClienteRepositorio(dbHelper)) }
    private val servicio by lazy { ViajeServicio(ViajeRepositorio(dbHelper)) }
    var clienteSeleccionado = Cliente()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_viaje)
        configurarBtnBack()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val clientes = servicioCliente.obtenerClientes()

        val arrayAdapter = ArrayAdapter(this, R.layout.item_dropdown, clientes )
        val dropdownClientes = findViewById<AutoCompleteTextView>(R.id.autoClientes)
        dropdownClientes.setAdapter(arrayAdapter)

        dropdownClientes.setOnItemClickListener { parent, _, position, _ ->
            clienteSeleccionado = parent.getItemAtPosition(position) as Cliente
        }

        val kmInicio = findViewById<AutoCompleteTextView>(R.id.autoKmInicio)
        val cajaMensaje = findViewById<LinearLayout>(R.id.llCajaMensaje)
        val btnGuardar = findViewById<Button>(R.id.btnIniciarViaje)
        val fechaHora = formatearFechaHora()

        btnGuardar.setOnClickListener {
            val datoKmInicio = kmInicio.text.toString().trim().replace(',', '.').toDoubleOrNull()

            if(clienteSeleccionado.id == 0L || datoKmInicio == null) {
                cajaMensaje.visibility = View.VISIBLE
                return@setOnClickListener
            }

            val viaje = Viaje(
                cliente = clienteSeleccionado,
                kmInicio = datoKmInicio,
                horarioSalida = fechaHora
            )

            val idViaje = servicio.crearNuevoViaje(viaje)

            val intent = Intent(this, CierreViajeActivity::class.java).apply {
                putExtra("cliente", clienteSeleccionado.nombre)
                putExtra("fechaHora", fechaHora)
                putExtra("kmInicio", datoKmInicio)
                putExtra("idViaje", idViaje)
            }
            startActivity(intent)
        }
    }
}