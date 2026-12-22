package com.example.renecarreras.ui

import androidx.lifecycle.ViewModel
import com.example.renecarreras.modelos.Cliente

class ViajeViewModel : ViewModel() {

    var cliente = Cliente()
    var fechaHora: String = ""
    var kmInicio: Double = 0.0
}