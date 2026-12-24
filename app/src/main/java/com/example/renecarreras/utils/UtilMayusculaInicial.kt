package com.example.renecarreras.utils

import androidx.appcompat.app.AppCompatActivity

fun AppCompatActivity.mayusculasIniciales(input: String) : String {

    return input.lowercase()
        .split(" ")
        .filter { it.isNotBlank() }
        .joinToString(" ") { palabra ->
            palabra.replaceFirstChar { it.uppercase() }
        }
}