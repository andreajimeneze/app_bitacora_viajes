package com.example.renecarreras.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.renecarreras.R
import com.example.renecarreras.R.id.tvError
import com.example.renecarreras.database.DbHelperObject
import com.example.renecarreras.repositorios.LoginRepositorio
import com.example.renecarreras.servicios.LoginServicio
import com.google.android.material.textfield.TextInputEditText

class MainActivity : AppCompatActivity() {
    private val dbHelper by lazy { DbHelperObject.get(this) }
    private val loginServicio by lazy { LoginServicio(LoginRepositorio(dbHelper)) }

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etNombre = findViewById<TextInputEditText>(R.id.etUser)
        val etPass = findViewById<TextInputEditText>(R.id.etPass)
        val mensajeError = findViewById<TextView>(R.id.tvError)
        val btnIngresar = findViewById<Button>(R.id.btnIngresar)

        btnIngresar.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val password = etPass.text.toString().trim()

            if(nombre.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Debe ingresar nombre y password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val usuario = loginServicio.loguearUsuario(nombre, password)

            if(usuario == null) {
                etNombre.text?.clear()
                etPass.text?.clear()
                mensajeError.text = "Usuario o contraseña incorrectos"
                mensajeError.visibility = View.VISIBLE
                return@setOnClickListener
            }

            if(usuario != null) {
                val intent = Intent(this, MenuActivity::class.java)
                startActivity(intent)
            }
        }
    }
}