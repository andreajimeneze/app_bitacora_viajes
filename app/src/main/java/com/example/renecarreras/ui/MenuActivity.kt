package com.example.renecarreras.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.renecarreras.R

class MenuActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_menu)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val proximaCarga = intent.getIntExtra("proxima_carga", 0)
        val litros = intent.getDoubleExtra("litros", 0.0)

        val btnIniciarViaje = findViewById<Button>(R.id.btnInicioViajes)
        val btnCerrarViaje = findViewById<Button>(R.id.btnCierreViaje)
        val btnClientes = findViewById<Button>(R.id.btnClientes)
        val btnBencina = findViewById<Button>(R.id.btnBencina)
        val btnReportes = findViewById<Button>(R.id.btnReportes)
        val mensajeBencina = findViewById<LinearLayout>(R.id.llAlertaBencina)



        btnIniciarViaje.setOnClickListener {
            val intent = Intent(this, InicioViajeActivity::class.java)
            startActivity(intent)
        }

        btnCerrarViaje.setOnClickListener {
            val intent = Intent(this, CierreViajeActivity::class.java)
            startActivity(intent)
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
}