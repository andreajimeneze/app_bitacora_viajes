package com.example.renecarreras.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import com.example.renecarreras.R
import com.example.renecarreras.database.DbHelperObject
import com.example.renecarreras.modelos.MetodoPago
import com.example.renecarreras.modelos.PagoViaje
import com.example.renecarreras.repositorios.PagoRepositorio
import com.example.renecarreras.repositorios.ViajeRepositorio
import com.example.renecarreras.servicios.PagoServicio
import com.example.renecarreras.servicios.ViajeServicio
import com.example.renecarreras.utils.configurarBtnBack
import com.example.renecarreras.utils.formatearFechaHora
import com.example.renecarreras.utils.formatearHora
import com.example.renecarreras.utils.parsearFecha
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText

class CierreViajeActivity : AppCompatActivity() {

    private val dbHelper by lazy { DbHelperObject.get(this) }
    private val servicio by lazy { ViajeServicio(ViajeRepositorio(dbHelper)) }
    private val servicioPago by lazy { PagoServicio(PagoRepositorio(dbHelper)) }
    private var idViaje: Long = 0L
    private var kmInicio: Double = 0.0
    private var horaSalida: String = ""
    private var esPersonal: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cierre_viaje)
        configurarBtnBack()

        val datosViaje = findViewById<TextView>(R.id.tvDatosViaje)
        val kmLlegada = findViewById<TextInputEditText>(R.id.etKmLlegada)
        val precio = findViewById<TextInputEditText>(R.id.etPrecio)
        val formaPago = findViewById<LinearLayout>(R.id.formaPago)
        val cajaMensaje = findViewById<LinearLayout>(R.id.cajaMensaje)
        val btnFinalizar = findViewById<Button>(R.id.btnFinalizar)

        val nuevoViaje = servicio.obtenerViajeEnCurso()
        esPersonal = nuevoViaje?.cliente == null

        if (nuevoViaje != null) {
            idViaje = nuevoViaje.idViaje
            kmInicio = nuevoViaje.kmInicio
            horaSalida = formatearHora(parsearFecha(nuevoViaje.horarioSalida))

            datosViaje.text =
                "${nuevoViaje.cliente?.nombre ?: "Viaje Personal"}  - Salida: ${horaSalida} \n Km Inicio: ${kmInicio}"

            if (esPersonal) {
                precio.setText("0")
                precio.isEnabled = false
            }
        }

        val cambiar: () -> Unit = {

            val hayDatos =
                kmLlegada.text.toString().isNotBlank() || precio.text.toString().isNotBlank()

            when {
                esPersonal -> {
                    formaPago.visibility = View.GONE
                    cajaMensaje.visibility = View.GONE
                }

                hayDatos -> {
                    formaPago.visibility = View.VISIBLE
                    cajaMensaje.visibility = View.GONE
                }

                else -> {
                    formaPago.visibility = View.GONE
                    cajaMensaje.visibility = View.VISIBLE
                }
            }
        }

        kmLlegada.doAfterTextChanged { cambiar() }
        precio.doAfterTextChanged { cambiar() }

        val checkEfectivo = findViewById<CheckBox>(R.id.cbEfectivo)
        val checkTransf = findViewById<CheckBox>(R.id.cbTransferencia)
        val opcionEfectivo = findViewById<LinearLayout>(R.id.llMontoEfectivo)
        val opcionTransf = findViewById<LinearLayout>(R.id.llMontoTransferencia)
        val datoEfectivo = findViewById<TextInputEditText>(R.id.etMontoEfectivo)
        val datoTransf = findViewById<TextInputEditText>(R.id.etMontoTransferencia)

        opcionEfectivo.isVisible = checkEfectivo.isChecked
        opcionTransf.isVisible = checkTransf.isChecked


        fun actualizarBoton() {
            btnFinalizar.text =
                if (checkEfectivo.isChecked || checkTransf.isChecked) "Pagar Viaje"
                else "Finalizar Viaje"
        }

        checkEfectivo.setOnCheckedChangeListener { _, marcado ->
            opcionEfectivo.isVisible = marcado
            actualizarBoton()
        }
        checkTransf.setOnCheckedChangeListener { _, marcado ->
            opcionTransf.isVisible = marcado
            actualizarBoton()
        }

        btnFinalizar.setOnClickListener {
            val km = kmLlegada.text.toString().trim().toDoubleOrNull()
            val valor = if (esPersonal) 0 else precio.text.toString().trim().toIntOrNull()

            if (km == null || valor == null) {
                cajaMensaje.visibility = View.VISIBLE
                return@setOnClickListener
            }
            if (km <= kmInicio) {
                kmLlegada.error = "El km de llegada debe ser mayor al de salida"
                return@setOnClickListener
            }

            val pagos = mutableListOf<PagoViaje>()

            fun agregarPago(
                check: CheckBox,
                campo: TextInputEditText,
                metodo: MetodoPago
            ): Boolean {
                campo.error = null
                if (!check.isChecked) return true

                val monto = campo.text.toString().trim().toIntOrNull()
                if (monto == null || monto <= 0) {
                    campo.error = "Debes ingresar un monto mayor a 0"
                    return false
                }
                pagos.add(
                    PagoViaje(
                        idViaje = idViaje, metodo = metodo,
                        fechaPago = formatearFechaHora(), monto = monto
                    )
                )
                return true
            }

            if (!esPersonal) {
                val efectivoOk = agregarPago(checkEfectivo, datoEfectivo, MetodoPago(1, "Efectivo"))
                val transfOk = agregarPago(checkTransf, datoTransf, MetodoPago(2, "Transferencia"))
                if (!efectivoOk || !transfOk) return@setOnClickListener
            }

            fun cerrarViaje() {
                servicio.finalizarViaje(
                    idViaje = idViaje,
                    kmLlegada = km,
                    horarioLlegada = formatearFechaHora(),
                    precio = valor
                )

                if (pagos.isNotEmpty()) {
                    try {
                        val viaje = servicio.obtenerViaje(idViaje)
                        if (viaje == null) {
                            Toast.makeText(this, "No hay viaje", Toast.LENGTH_SHORT).show()
                            return
                        }
                        servicioPago.registrarPago(pagos, viaje)
                    } catch (e: IllegalArgumentException) {
                        Toast.makeText(this, e.message, Toast.LENGTH_LONG).show()
                        return
                    }
                }

                if (esPersonal) {
                    Toast.makeText(this, "Viaje personal registrado, precio $0", Toast.LENGTH_LONG)
                        .show()
                }
                startActivity(Intent(this, MenuActivity::class.java))
                finish()
            }

            if (!esPersonal && pagos.isEmpty()) {
                MaterialAlertDialogBuilder(
                    this,
                    R.style.ThemeOverlay_App_MaterialAlertDialog_FullWidthButtons
                )
                    .setMessage("¿El viaje quedará pendiente de pago (por cobrar)?")
                    .setNegativeButton("Cancelar", null)
                    .setPositiveButton("Queda pendiente") { _, _ -> cerrarViaje() }
                    .show()
            } else {
                cerrarViaje()
            }
        }
    }
}