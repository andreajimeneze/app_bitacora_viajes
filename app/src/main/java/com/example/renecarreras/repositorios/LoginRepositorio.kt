package com.example.renecarreras.repositorios

import com.example.renecarreras.database.DbHelper
import com.example.renecarreras.modelos.Usuario

class LoginRepositorio(private val dbHelper: DbHelper) {
    fun loguearUsuarioRepositorio(nombre: String, passwordHash: String) : Usuario? {
        val sql =
            """
                SELECT id_usuario, nombre, email FROM usuarios
                WHERE nombre = ? AND password_hash = ?
            """.trimIndent()

        return dbHelper.readableDatabase.rawQuery(sql, arrayOf(nombre, passwordHash)).use { c ->
            if(!c.moveToFirst()) return null

            return Usuario (
                id = c.getInt(c.getColumnIndexOrThrow("id_usuario")),
                nombre = c.getString(c.getColumnIndexOrThrow("nombre")),
                email = c.getString(c.getColumnIndexOrThrow("email"))
            )
        }
    }
}