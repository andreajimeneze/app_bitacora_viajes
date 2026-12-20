package com.example.renecarreras.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import com.example.renecarreras.R
import com.example.renecarreras.database.DbHelperObject
import com.example.renecarreras.repositorios.BencinaRepositorio
import com.example.renecarreras.servicios.BencinaServicio
import com.example.renecarreras.utils.configurarBtnBack

class CargaBencinaActivity : AppCompatActivity() {
    private val viewModel: BencinaDiariaViewModel by viewModels()
    private val dbHelper by lazy { DbHelperObject.get(this) }
    private val servicio by lazy { BencinaServicio(BencinaRepositorio(dbHelper)) }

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
        val datoKmProximaCarga = findViewById<AutoCompleteTextView>(R.id.datoProximaCarga)
        val cajaMensaje = findViewById<LinearLayout>(R.id.llCajaMensaje)
        val mensaje = findViewById<TextView>(R.id.tvMensaje)
        val mensajeKmLt = findViewById<TextView>(R.id.tvMensajeKmLt)
        val btnCarga = findViewById<Button>(R.id.btnCarga)

        val calcular: () -> Unit = {
            val precio = datoPrecioLitro.text.toString().trim().toIntOrNull()
            val montoCarga = datoMontoCarga.text.toString().trim().toIntOrNull()
            var proximaCarga = datoKmProximaCarga.text.toString().trim().toIntOrNull()

            val hayDatos = datoPrecioLitro.text.isNotBlank() || datoMontoCarga.text.isNotBlank() || datoKmProximaCarga.text.isNotBlank()

            if (!hayDatos) {
                cajaMensaje.visibility = View.GONE
                mensajeKmLt.visibility = View.GONE

            } else {
                if (montoCarga != null && montoCarga > 0 && precio != null && precio > 0 && proximaCarga != null) {
                    val kmPorMil= proximaCarga.toDouble() /montoCarga * 1000
                    litros = montoCarga.toDouble() / precio

                    mostrarMensaje(mensajeKmLt, "Estimado: ${"%.2f".format(kmPorMil)} km por litro.\nPuedes modificarlo.")
                    mostrarMensaje(mensaje, "Recuerda volver el odómetro a 0." )
                    configurarContenedorMensaje(cajaMensaje, R.drawable.card_message_principal)
                }
            }
        }

        datoPrecioLitro.doAfterTextChanged { calcular() }
        datoMontoCarga.doAfterTextChanged { calcular() }
        datoKmProximaCarga.doAfterTextChanged { calcular() }

        btnCarga.setOnClickListener {
            val precio = datoPrecioLitro.text.toString().trim().toIntOrNull()
            val montoCarga = datoMontoCarga.text.toString().trim().toIntOrNull()
            val proximaCarga = datoKmProximaCarga.text.toString().trim().toIntOrNull()

            if (precio == null && montoCarga == null) {
                mostrarMensaje(mensaje, "Debe ingresar datos")
                configurarContenedorMensaje(cajaMensaje, R.drawable.card_message_alert)

                return@setOnClickListener
            } else {
                val ok = servicio.cargarBencinaRepo(precio, montoCarga)

                if (ok) {
                    viewModel.proximaCarga = proximaCarga ?: 0
                    viewModel.litros = litros
                    Toast.makeText(this, "Carga registrada exitosamente", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, MenuActivity::class.java)
                    intent.putExtra("proxima_carga", viewModel.proximaCarga)
                    intent.putExtra("litros", viewModel.litros)
                    startActivity(intent)
                }
            }
        }
    }
    private fun mostrarMensaje(caja: TextView, texto:String) {
        caja.text = texto
        caja.visibility = View.VISIBLE
    }

    fun configurarContenedorMensaje(caja:View, atributo:Int) {
        caja.setBackgroundResource(atributo)
        caja.visibility = View.VISIBLE
    }
}