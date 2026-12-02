package com.example.appenveda

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.appenveda.models.EspecieDTO

class FavoritosAdapter(private val listaFavoritos: List<EspecieDTO>) :
    RecyclerView.Adapter<FavoritosAdapter.FavoritosViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FavoritosViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_favorito, parent, false)
        return FavoritosViewHolder(view)
    }

    override fun onBindViewHolder(holder: FavoritosViewHolder, position: Int) {
        val especie = listaFavoritos[position]
        holder.tvNombreComun.text = especie.nombreComun
        holder.tvNombreCientifico.text = especie.nombreCientifico
        Glide.with(holder.itemView.context).load(especie.urlFoto).into(holder.ivFotoEspecie)
    }

    override fun getItemCount(): Int {
        return listaFavoritos.size
    }

    class FavoritosViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivFotoEspecie: ImageView = itemView.findViewById(R.id.ivFotoEspecie)
        val tvNombreComun: TextView = itemView.findViewById(R.id.tvNombreComun)
        val tvNombreCientifico: TextView = itemView.findViewById(R.id.tvNombreCientifico)
    }
}
