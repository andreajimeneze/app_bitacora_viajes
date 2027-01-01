package com.example.renecarreras.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import com.example.renecarreras.R
import com.example.renecarreras.database.DbHelperObject
import com.example.renecarreras.repositorios.BencinaRepositorio
import com.example.renecarreras.servicios.BencinaServicio
import com.example.renecarreras.utils.configurarBtnBack
import com.example.renecarreras.utils.configurarContenedorMensaje
import com.example.renecarreras.utils.mostrarMensaje
import androidx.core.content.edit

class CargaBencinaActivity : AppCompatActivity() {
    private val dbHelper by lazy { DbHelperObject.get(this) }
    private val servicio by lazy { BencinaServicio(BencinaRepositorio(dbHelper)) }
    private var proximaCarga: Double = 0.0

    @SuppressLint("ResourceAsColor")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_carga_bencina)
        configurarBtnBack()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        var litros = 0.0
        val datoPrecioLitro = findViewById<AutoCompleteTextView>(R.id.datoPrecioLitro)
        val datoMontoCarga = findViewById<AutoCompleteTextView>(R.id.datoMontoCarga)
        val datoKmPorLitro = findViewById<AutoCompleteTextView>(R.id.datoKmPorLitro)
        val cajaMensaje = findViewById<LinearLayout>(R.id.cajaMensaje)
        val mensaje = findViewById<TextView>(R.id.tvMensaje)
        val mensajeKmLt = findViewById<TextView>(R.id.tvMensajeKmLt)
        val btnCarga = findViewById<Button>(R.id.btnCarga)

        val calcular: () -> Unit = {

            val precio = datoPrecioLitro.text.toString().trim().toIntOrNull()
            val montoCarga = datoMontoCarga.text.toString().trim().toIntOrNull()
            var kmPorLitro = datoKmPorLitro.text.toString().trim().toDoubleOrNull()

            val hayDatos =
                datoPrecioLitro.text.isNotBlank() || datoMontoCarga.text.isNotBlank() || datoKmPorLitro.text.isNotBlank()

            if (!hayDatos) {
                cajaMensaje.visibility = View.GONE
                mensajeKmLt.visibility = View.GONE

            } else {
                if (montoCarga != null && montoCarga > 0 && precio != null && precio > 0 && kmPorLitro != null) {
                    litros = montoCarga.toDouble() / precio 
                    proximaCarga = litros  * kmPorLitro

                    mostrarMensaje(
                        mensajeKmLt,
                        "Próxima carga estimada: ${"%.2f".format(proximaCarga)} km \n(Odómetro).Puedes modificarlo."
                    )
                    mostrarMensaje(mensaje, "Recuerda volver el odómetro a 0.")
                    configurarContenedorMensaje(cajaMensaje, R.drawable.card_message_principal)
                }
            }
        }

        datoPrecioLitro.doAfterTextChanged { calcular() }
        datoMontoCarga.doAfterTextChanged { calcular() }
        datoKmPorLitro.doAfterTextChanged { calcular() }

        btnCarga.setOnClickListener {
            val precio = datoPrecioLitro.text.toString().trim().toIntOrNull()
            val montoCarga = datoMontoCarga.text.toString().trim().toIntOrNull()
            datoKmPorLitro.text.toString().trim().toFloat()

            if (precio == null && montoCarga == null) {
                mostrarMensaje(mensaje, "Debe ingresar precio y monto de carga")
                configurarContenedorMensaje(cajaMensaje, R.drawable.card_message_alert)

                return@setOnClickListener
            } else {
                val ok = servicio.cargarBencina(precio, montoCarga)

                if (ok) {
                    val prefs = getSharedPreferences("datos_carga", MODE_PRIVATE)

                    prefs.edit {
                        putFloat("proxima_carga", proximaCarga.toFloat())
                    }
                    Toast.makeText(this, "Carga registrada OK", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, MenuActivity::class.java)
                    startActivity(intent)
                }
            }
        }
    }
}