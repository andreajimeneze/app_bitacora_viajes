package com.example.renecarreras.utils

import android.view.View
import android.widget.TextView

fun mostrarMensaje(caja: TextView, texto:String) {
    caja.text = texto
    caja.visibility = View.VISIBLE
}

fun configurarContenedorMensaje(caja:View, atributo:Int) {
    caja.setBackgroundResource(atributo)
    caja.visibility = View.VISIBLE
}