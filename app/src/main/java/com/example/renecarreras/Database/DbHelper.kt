package com.example.renecarreras.Database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DbHelper(context: Context) : SQLiteOpenHelper(context, "rene_carreras", null, 1){

    override fun onCreate(db: SQLiteDatabase) {
        createTable(db)
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {

        val table = listOf(
            "clientes", "viajes", "pagos", "cargas_bencina"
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
            telefono    TEXT
        );
        """.trimIndent()
        )

        db.execSQL(
            """ CREATE TABLE viajes (
            id_viaje         INTEGER PRIMARY KEY AUTOINCREMENT,
            id_cliente       INTEGER NOT NULL,
            km_inicio        REAL NOT NULL,
            km_llegada       REAL NOT NULL,
            horario_salida   TEXT NOT NULL,   -- 'YYYY-MM-DD HH:MM:SS'
            horario_llegada  TEXT NOT NULL,   -- 'YYYY-MM-DD HH:MM:SS'
            valor            INTEGER NOT NULL,
            FOREIGN KEY (id_cliente) REFERENCES clientes(id_cliente),
            CHECK (km_llegada >= km_inicio),
            CHECK (horario_llegada >= horario_salida)
        );
        """.trimIndent()
        )

         db.execSQL(
             """  
        CREATE TABLE pagos (
            id_pago      INTEGER PRIMARY KEY AUTOINCREMENT,
            id_cliente   INTEGER NOT NULL,
            fecha_pago   TEXT NOT NULL,       -- 'YYYY-MM-DD'
                    monto        INTEGER NOT NULL,
            FOREIGN KEY (id_cliente) REFERENCES clientes(id_cliente)
        );
        """.trimIndent()
        )

         db.execSQL(
             """ 
        CREATE TABLE cargas_bencina (
            id_carga       INTEGER PRIMARY KEY AUTOINCREMENT,
            fecha_hora     TEXT NOT NULL,     -- 'YYYY-MM-DD HH:MM:SS'
            precio_litro   INTEGER NOT NULL,
            valor_cargado  INTEGER NOT NULL
        );
        """.trimIndent()
        )

         db.execSQL(
             """ 
            CREATE INDEX idx_viajes_cliente_fecha ON viajes (id_cliente, horario_salida);
             """.trimIndent()
         )

         db.execSQL(
             """ 
            CREATE INDEX idx_pagos_cliente_fecha  ON pagos (id_cliente, fecha_pago);
             """.trimIndent()
         )

         db.execSQL(
             """ 
            CREATE INDEX idx_cargas_fecha         ON cargas_bencina (fecha_hora);
             """.trimIndent()
         )

    }

}