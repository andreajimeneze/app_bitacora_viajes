package com.example.renecarreras.ui


import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.renecarreras.R
import com.example.renecarreras.modelos.CargaBencina
import com.example.renecarreras.modelos.ResumenBencinaDia
import com.example.renecarreras.utils.formatearFecha
import com.example.renecarreras.utils.parsearFecha
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BencinaAdapter(
    private val dias: List<ResumenBencinaDia> = emptyList(),
    private val onItemClick: ((ResumenBencinaDia) -> Unit)? = null
) : RecyclerView.Adapter<BencinaAdapter.BencinaViewHolder>() {
    class BencinaViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        val tvFecha: TextView = itemView.findViewById(R.id.tvFecha)
        val tvMonto: TextView = itemView.findViewById(R.id.tvMonto)
        var tvDetalle: TextView = itemView.findViewById(R.id.tvDetalle)

    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): BencinaViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_historial_bencina, parent, false)

        return BencinaViewHolder(vista)
    }

    override fun onBindViewHolder(
        holder: BencinaViewHolder,
        position: Int
    ) {
        val dia = dias[position]
        val fechaFormateada = formatearFecha(dia.fechaHora)
        holder.tvFecha.text = fechaFormateada
        holder.tvMonto.text = dia.total.toString()
        holder.tvDetalle.text = "${dia.cantidad} cargas - ${dia.litros} litros"
        
        holder.itemView.setOnClickListener {
            onItemClick?.invoke(dia)
        }
    }

    override fun getItemCount(): Int {
        return dias.size
    }
}