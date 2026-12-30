package com.example.renecarreras.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.renecarreras.R
import com.example.renecarreras.utils.configurarBtnBack

class MenuReportesActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_menu_reportes)
        configurarBtnBack()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btnViajes = findViewById<Button>(R.id.btnInicioViajes)
        val btnClientes = findViewById<Button>(R.id.btnClientes)
        val btnBencina = findViewById<Button>(R.id.btnBencina)

        btnViajes.setOnClickListener {
            val intent = Intent(this, HistorialIngresosActivity::class.java)
            startActivity(intent)
        }

        btnClientes.setOnClickListener {
            val intent = Intent(this, DetalleClienteActivity::class.java)
            startActivity(intent)
        }

        btnBencina.setOnClickListener {
            val intent = Intent(this, HistorialBencinaActivity::class.java)
            startActivity(intent)
        }

    }
}