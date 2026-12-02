package com.example.appenveda.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.appenveda.R
import com.example.appenveda.models.EspecieVedaDTO

class EspecieCalAdapter(private val especies: List<EspecieVedaDTO>) : RecyclerView.Adapter<EspecieCalAdapter.EspecieViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EspecieViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_especie2, parent, false)
        return EspecieViewHolder(view)
    }

    override fun onBindViewHolder(holder: EspecieViewHolder, position: Int) {
        val especie = especies[position]
        holder.tvNombreComun.text = especie.nombreComun
        holder.tvFechas.text = "${especie.fechaInicio} - ${especie.fechaFin}"
        Glide.with(holder.itemView.context).load(especie.urlFoto).into(holder.ivEspecie)
    }

    override fun getItemCount(): Int = especies.size

    class EspecieViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNombreComun: TextView = itemView.findViewById(R.id.tvNombreComun)
        val tvFechas: TextView = itemView.findViewById(R.id.tvFechas)
        val ivEspecie: ImageView = itemView.findViewById(R.id.ivEspecie)
    }
}
