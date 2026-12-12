package com.example.renecarreras.utils

import com.example.renecarreras.R
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment


fun AppCompatActivity.configurarBtnBack() {
    findViewById<View>(R.id.btnBack)?.setOnClickListener {
        onBackPressedDispatcher.onBackPressed()
    }
}

fun Fragment.configurarBtnBack(view: View) {
    view.findViewById<View>(R.id.btnBack)?.setOnClickListener {
        requireActivity().onBackPressedDispatcher.onBackPressed()
    }
}

