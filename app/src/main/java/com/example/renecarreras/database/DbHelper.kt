package com.example.renecarreras.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DbHelper(context: Context) : SQLiteOpenHelper(context, "gestion_viajes", null, 8){

    override fun onCreate(db: SQLiteDatabase) {
        createTable(db)
        poblarBd(db)
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {

        val table = listOf(
            "clientes", "usuarios", "metodo_pago", "viajes", "pagos_viaje", "cargas_bencina"
        )

        table.forEach { tabla -> db.execSQL("DROP TABLE IF EXISTS $tabla") }
        onCreate(db)
    }

     fun createTable(db: SQLiteDatabase) {
         db.execSQL(
            """ CREATE TABLE clientes (
                    id_cliente  INTEGER PRIMARY KEY AUTOINCREMENT,
                    nombre      TEXT NOT NULL,
                    direccion   TEXT,
                    telefono    TEXT NOT NULL,
                    estado NOT NULL DEFAULT 1 CHECK (estado IN (0, 1))
        );
        """.trimIndent()
        )

         db.execSQL(
             """
                 CREATE TABLE usuarios (
                     id_usuario INTEGER PRIMARY KEY AUTOINCREMENT,
                     nombre TEXT NOT NULL UNIQUE,
                     password_hash TEXT NOT NULL,
                     email TEXT NOT NULL
                 )
             """.trimIndent()
         )

         db.execSQL(
             """
                 CREATE TABLE metodo_pago (
                     id_metodo       INTEGER PRIMARY KEY AUTOINCREMENT,
                     nombre_metodo   TEXT NOT NULL   
                 )
             """.trimIndent()
         )

        db.execSQL(
            """ CREATE TABLE viajes (
                    id_viaje         INTEGER PRIMARY KEY AUTOINCREMENT,
                    id_cliente       INTEGER NOT NULL,
                    km_inicio        REAL NOT NULL,
                    km_llegada       REAL,
                    horario_salida   TEXT NOT NULL,   -- 'YYYY-MM-DD HH:MM:SS'
                    horario_llegada  TEXT,   -- 'YYYY-MM-DD HH:MM:SS'
                    precio           INTEGER,
                FOREIGN KEY (id_cliente) REFERENCES clientes(id_cliente),
                CHECK (km_llegada >= km_inicio),
                CHECK (horario_llegada >= horario_salida)
        );
        """.trimIndent()
        )


         db.execSQL(
             """
                 CREATE TABLE pagos_viaje (
                    id_pago      INTEGER PRIMARY KEY AUTOINCREMENT,
                    id_viaje     INTEGER NOT NULL,
                    id_metodo    INTEGER NOT NULL,
                    fecha_pago   TEXT NOT NULL,       -- 'YYYY-MM-DD'
                    monto        INTEGER NOT NULL,
                FOREIGN KEY (id_viaje) REFERENCES viajes(id_viaje),
                FOREIGN KEY (id_metodo) REFERENCES metodo_pago(id_metodo)
                     )
             """.trimIndent()
         )

         db.execSQL(
             """ 
                CREATE TABLE cargas_bencina (
                    id_carga       INTEGER PRIMARY KEY AUTOINCREMENT,
                    fecha_hora     TEXT NOT NULL,     -- 'YYYY-MM-DD HH:MM:SS'
                    precio_litro   INTEGER NOT NULL,
                    monto_cargado  INTEGER NOT NULL
                );
        """.trimIndent()
        )

         db.execSQL("CREATE INDEX idx_viajes_cliente_fecha ON viajes (id_cliente, horario_salida)")
         db.execSQL("CREATE INDEX idx_pagos_viaje_viaje ON pagos_viaje (id_viaje)")
         db.execSQL("CREATE INDEX idx_pagos_viaje_fecha ON pagos_viaje (fecha_pago)")
         db.execSQL("CREATE INDEX idx_cargas_fecha ON cargas_bencina (fecha_hora)")



    }

    fun poblarBd(db: SQLiteDatabase) {
        db.execSQL(
            """
                INSERT INTO usuarios(nombre, password_hash, email) VALUES("rene", "admin1234", "rene_delgadom@hotmail.com");
            """.trimIndent()

        )
        db.execSQL(
            """
                INSERT INTO metodo_pago (nombre_metodo) VALUES ("Efectivo"), ("Transferencia");
            """.trimIndent())
    }

}