package com.example.renecarreras.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Rect
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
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
            val espacio = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(espacio.left, espacio.top, espacio.right, espacio.bottom)
            v.post {
                currentFocus?.let {
                    it.requestRectangleOnScreen(Rect(0, 0, it.width, it.height))
                }
            }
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
        val mensaje = findViewById<TextView>(R.id.tvMensaje)
        val btnGuardar = findViewById<Button>(R.id.btnIniciarViaje)
        val fechaHora = formatearFechaHora()
        cajaMensaje.visibility = View.GONE

        kmInicio.setOnEditorActionListener { v, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                WindowCompat.getInsetsController(window, v)
                    .hide(WindowInsetsCompat.Type.ime())
                v.clearFocus()
                true
            } else false
        }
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

            if(idViaje == null) {
                mensaje.text = getString(R.string.error_inicio_viaje)
                cajaMensaje.visibility = View.VISIBLE
                return@setOnClickListener
            }

            Toast.makeText(this, getString(R.string.exito_inicio_viaje), Toast.LENGTH_SHORT).show()

            val intent = Intent(this, CierreViajeActivity::class.java)
            startActivity(intent)
        }
    }
}