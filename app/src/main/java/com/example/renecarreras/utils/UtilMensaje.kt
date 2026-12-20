package com.example.renecarreras.utils

import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

fun AppCompatActivity.mostrarMensaje(caja: TextView, texto:String) {
    caja.text = texto
    caja.visibility = View.VISIBLE
}

fun AppCompatActivity.configurarContenedorMensaje(caja:View, atributo:Int) {
    caja.setBackgroundResource(atributo)
    caja.visibility = View.VISIBLE
}