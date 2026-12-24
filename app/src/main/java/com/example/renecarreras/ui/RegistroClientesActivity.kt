package com.example.renecarreras.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.renecarreras.R
import com.example.renecarreras.database.DbHelperObject
import com.example.renecarreras.modelos.Cliente
import com.example.renecarreras.repositorios.ClienteRepositorio
import com.example.renecarreras.servicios.ClienteServicio
import com.example.renecarreras.utils.configurarBtnBack
import com.example.renecarreras.utils.mayusculasIniciales
import com.google.android.material.textfield.TextInputLayout

class RegistroClientesActivity : AppCompatActivity() {

    private val dbHelper by lazy { DbHelperObject.get(this) }
    private val servicio by lazy { ClienteServicio(ClienteRepositorio(dbHelper)) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registro_clientes)
        configurarBtnBack()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        val nombre = findViewById<AutoCompleteTextView>(R.id.datoNombreCliente)
        val direccion = findViewById<AutoCompleteTextView>(R.id.datoDireccion)
        val telefono = findViewById<AutoCompleteTextView>(R.id.datoTelefono)
        val cajaMensaje = findViewById<LinearLayout>(R.id.llCajaMensaje)
        val mensaje = findViewById<TextView>(R.id.tvMensaje)
        val btnRegistrar = findViewById<Button>(R.id.btnCarga)

        btnRegistrar.setOnClickListener {
            val inputNombreCliente = nombre.text.toString().trim()
            val nombreCliente = mayusculasIniciales(inputNombreCliente)
            val inputDireccion = direccion.text.toString().trim()
            val direccionCliente = mayusculasIniciales(inputDireccion)
            val telefonoCliente = telefono.text.toString().trim()

            if(nombreCliente.isBlank() || telefonoCliente.isBlank()) {
                cajaMensaje.visibility = View.VISIBLE
                return@setOnClickListener
            }

            val cliente = Cliente(nombre = nombreCliente, direccion = direccionCliente, telefono = telefonoCliente)


            try {
                cajaMensaje.visibility = View.GONE
                servicio.registrarCliente(cliente)
                val intent = Intent(this, MenuActivity::class.java)
                startActivity(intent)
            } catch (e: IllegalArgumentException) {
                mensaje.text = e.message
                cajaMensaje.visibility = View.VISIBLE
                return@setOnClickListener
            }
        }
    }
}