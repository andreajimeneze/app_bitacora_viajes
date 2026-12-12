package com.example.renecarreras.utils

import com.example.renecarreras.R
import android.view.View
import androidx.appcompat.app.AppCompatActivity


fun AppCompatActivity.configurarBtnBack() {
    findViewById<View>(R.id.btnBack)?.setOnClickListener {
        onBackPressedDispatcher.onBackPressed()
    }
}
