package com.example.renecarreras.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.renecarreras.R
import com.example.renecarreras.utils.configurarBtnBack

class BencinaDiariaActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bencina_diaria)
        configurarBtnBack()
    }
}