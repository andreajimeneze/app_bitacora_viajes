package com.example.renecarreras.utils

fun mayusculasIniciales(input: String) : String {

    return input.lowercase()
        .split(" ")
        .filter { it.isNotBlank() }
        .joinToString(" ") { palabra ->
            palabra.replaceFirstChar { it.uppercase() }
        }
}