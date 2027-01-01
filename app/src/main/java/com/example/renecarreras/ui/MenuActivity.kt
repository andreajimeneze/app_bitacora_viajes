package com.example.renecarreras.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.renecarreras.R
import com.example.renecarreras.database.DbHelperObject
import com.example.renecarreras.repositorios.ViajeRepositorio
import com.example.renecarreras.servicios.ViajeServicio
import java.math.RoundingMode

class MenuActivity : AppCompatActivity() {
    private val dbHelper by lazy { DbHelperObject.get(this) }
    private val servicio by lazy { ViajeServicio(ViajeRepositorio(dbHelper)) }
    private var paraCarga:Double = 0.0
    private lateinit var btnCerrarViaje: Button

    @SuppressLint("SetTextI18n", "MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_menu)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val prefs = getSharedPreferences("datos_carga", MODE_PRIVATE)
        val proximaCarga = prefs.getFloat("proxima_carga", 0f)

        val tvOdometro = findViewById<TextView>(R.id.tvOdometro)
        val tvParaCarga = findViewById<TextView>(R.id.tvParaCarga)
        val btnIniciarViaje = findViewById<Button>(R.id.btnInicioViajes)
        btnCerrarViaje = findViewById(R.id.btnCierreViaje)
        val btnClientes = findViewById<Button>(R.id.btnClientes)
        val btnBencina = findViewById<Button>(R.id.btnBencina)
        val btnReportes = findViewById<Button>(R.id.btnReportes)
        val cajaBencina = findViewById<LinearLayout>(R.id.cajaAlertaBencina)

        cajaBencina.visibility = View.GONE
        val kmOdometro = servicio.obtenerKmOdometro()

        if(kmOdometro != null) {
            paraCarga = proximaCarga - kmOdometro

            if(paraCarga < 10.0) {
                tvOdometro.text = kmOdometro.toString()
                tvParaCarga.text = paraCarga.toBigDecimal().setScale(2, RoundingMode.DOWN).toString()
                cajaBencina.visibility = View.VISIBLE
            }
        }

        btnIniciarViaje.setOnClickListener {
            val intent = Intent(this, InicioViajeActivity::class.java)
            startActivity(intent)
        }

        val viajeEnCurso = servicio.obtenerViajeEnCurso()

        if(viajeEnCurso != null ) {
            btnCerrarViaje.visibility = View.VISIBLE
            btnCerrarViaje.setOnClickListener {
                val intent = Intent(this, CierreViajeActivity::class.java)
                startActivity(intent)

            }
        } else {
            btnCerrarViaje.visibility = View.GONE
        }


        btnClientes.setOnClickListener {
            val intent = Intent(this, RegistroClientesActivity::class.java)
            startActivity(intent)
        }

        btnBencina.setOnClickListener {
            val intent = Intent(this, CargaBencinaActivity::class.java)
            startActivity(intent)
        }

        btnReportes.setOnClickListener {
            val intent = Intent(this, MenuReportesActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()

        val viajeEnCurso = servicio.obtenerViajeEnCurso()
        btnCerrarViaje.visibility =
            if (viajeEnCurso != null) View.VISIBLE else View.GONE
    }
}