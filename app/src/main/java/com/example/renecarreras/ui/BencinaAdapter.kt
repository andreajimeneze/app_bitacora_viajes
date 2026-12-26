package com.example.renecarreras.ui


import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.renecarreras.R
import com.example.renecarreras.ui.Interface.ItemAdapter
import com.example.renecarreras.ui.Interface.OnItemInterface
import com.example.renecarreras.utils.formatearFecha

class BencinaAdapter<T: ItemAdapter>(private val pantalla: OnItemInterface<T>) :
    RecyclerView.Adapter<BencinaAdapter.BencinaViewHolder>() {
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
            .inflate(R.layout.item_recycler_view, parent, false)

        return BencinaViewHolder(vista)
    }

    override fun onBindViewHolder(
        holder: BencinaViewHolder,
        position: Int
    ) {
        val item = pantalla.items[position]
        val fechaFormateada = formatearFecha(item.fecha)
        holder.tvFecha.text = fechaFormateada
        holder.tvMonto.text = item.monto.toString()
        holder.tvDetalle.text = item.detalle

        holder.itemView.setOnClickListener {
            pantalla.onItemClick(item)
        }
    }

    override fun getItemCount(): Int {
        return pantalla.items.size
    }
}