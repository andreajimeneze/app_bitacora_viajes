package com.example.renecarreras.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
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
import org.w3c.dom.Text

class InicioViajeActivity : AppCompatActivity() {

    private val dbHelper by lazy { DbHelperObject.get(this) }
    private val servicioCliente by lazy { ClienteServicio(ClienteRepositorio(dbHelper)) }
    private val servicioViaje by lazy { ViajeServicio(ViajeRepositorio(dbHelper)) }
    var clienteSeleccionado = Cliente()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_inicio_viaje)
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
        val cajaMensaje = findViewById<LinearLayout>(R.id.cajaMensaje)
        val btnGuardar = findViewById<Button>(R.id.btnIniciarViaje)
        val fechaHora = formatearFechaHora()

        servicioViaje.obtenerKmOdometro().let { kmInicio.setText(it.toString()) }

        btnGuardar.setOnClickListener {
            val datoKmInicio = kmInicio.text.toString().trim().replace(',', '.').toDoubleOrNull()
            cajaMensaje.visibility = View.GONE

            if(clienteSeleccionado.id == 0L ) {
                cajaMensaje.visibility = View.VISIBLE
                return@setOnClickListener
            }

            if(datoKmInicio == null) {
                kmInicio.error = getString(R.string.error_km_inicio)
                kmInicio.requestFocus()
                return@setOnClickListener
            }

            val viaje = Viaje(
                cliente = clienteSeleccionado,
                kmInicio = datoKmInicio,
                horarioSalida = fechaHora
            )

            val idViaje = servicioViaje.crearNuevoViaje(viaje)

            Toast.makeText(this, getString(R.string.exito_inicio_viaje), Toast.LENGTH_SHORT).show()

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