package com.example.renecarreras.ui

import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.renecarreras.R
import com.example.renecarreras.database.DbHelperObject
import com.example.renecarreras.modelos.DetalleCobro
import com.example.renecarreras.modelos.ResumenDiario
import com.example.renecarreras.repositorios.IngresoRepositorio
import com.example.renecarreras.servicios.IngresoServicio
import com.example.renecarreras.ui.Interface.OnItemInterface
import com.example.renecarreras.utils.configurarBtnBack

class IngresoDiarioActivity : AppCompatActivity(), OnItemInterface<DetalleCobro> {

    private val dbHelper by lazy { DbHelperObject.get(this) }
    private val servicio by lazy { IngresoServicio(IngresoRepositorio(dbHelper)) }
    override var items: List<DetalleCobro> = emptyList()


    private lateinit var resumenDiario: RecyclerView
    private lateinit var dia: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_resumen_ingreso_dia)
        configurarBtnBack()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
    }
        dia = intent.getStringExtra("dia") ?: ""
        val fecha = findViewById<TextView>(R.id.tvFecha)
        val montoTotal = findViewById<TextView>(R.id.tvMonto)
        val efectivo = findViewById<TextView>(R.id.tvEfectivo)
        val transferencia = findViewById<TextView>(R.id.tvTransferencia)
        val porCobrar = findViewById<TextView>(R.id.tvPorCobrar)

        val diario = servicio.obtenerIngresoDiario(dia)

        fecha.text = dia
        montoTotal.mostrarMonto(diario?.facturado ?: 0)
        efectivo.mostrarMonto(diario?.efectivo ?: 0)
        transferencia.mostrarMonto(diario?.transferencia ?: 0)
        porCobrar.mostrarMonto(diario?.porCobrar ?: 0)
  }

    override fun onItemClick(item: DetalleCobro) {
        TODO("Not yet implemented")
    }

    override fun onActionClick(item: DetalleCobro) {
        TODO("Not yet implemented")
    }

    fun TextView.mostrarMonto(monto: Int) {
        text = "$monto"
    }
}