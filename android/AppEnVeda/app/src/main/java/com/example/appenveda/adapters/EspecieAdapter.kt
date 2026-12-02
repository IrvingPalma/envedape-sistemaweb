package com.example.appenveda.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.appenveda.R
import com.example.appenveda.models.EspecieConPeriodoVeda

class EspecieAdapter(private var especies: List<EspecieConPeriodoVeda>) :
    RecyclerView.Adapter<EspecieAdapter.EspecieViewHolder>() {

    class EspecieViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivEspecie: ImageView = view.findViewById(R.id.ivEspecie)
        val tvNombreComun: TextView = view.findViewById(R.id.tvNombreComun)
        val tvNombreCientifico: TextView = view.findViewById(R.id.tvNombreCientifico)
        val tvFechaInicio: TextView = view.findViewById(R.id.tvFechaInicio)
        val tvUbicacion: TextView = view.findViewById(R.id.tvUbicacion)
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EspecieViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_especie, parent, false)
        return EspecieViewHolder(view)
    }

    override fun onBindViewHolder(holder: EspecieViewHolder, position: Int) {
        val especie = especies[position]
        holder.tvNombreComun.text = especie.nombreComun
        holder.tvNombreCientifico.text = especie.nombreCientifico
        holder.tvFechaInicio.text = especie.fechaInicio.toString()
        holder.tvUbicacion.text = especie.ubicacion

        Glide.with(holder.itemView.context)
            .load(especie.urlFoto)
            .into(holder.ivEspecie)
    }

    override fun getItemCount(): Int = especies.size

    fun setEspecies(especies: List<EspecieConPeriodoVeda>) {
        this.especies = especies
        notifyDataSetChanged()
    }
}
