package com.example.renecarreras.servicios

import com.example.renecarreras.modelos.Usuario
import com.example.renecarreras.repositorios.LoginRepositorio

class LoginServicio(private val repositorio: LoginRepositorio) {

    fun loguearUsuario(nombre: String, password: String) : Usuario? {
        if(nombre.isNullOrEmpty() && password.isNullOrEmpty()) {
            return null
        }

        return repositorio.loguearUsuarioRepositorio(nombre, password)
    }
}