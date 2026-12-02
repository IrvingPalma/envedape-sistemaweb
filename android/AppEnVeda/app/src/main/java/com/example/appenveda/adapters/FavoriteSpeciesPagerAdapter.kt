// src/main/java/com/example/appenveda/adapters/FavoriteSpeciesPagerAdapter.kt
package com.example.appenveda.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.appenveda.R
import com.example.appenveda.models.EspecieDTO

class FavoriteSpeciesPagerAdapter(
    val speciesList: List<EspecieDTO>,
    val onSpeciesSelected: (EspecieDTO) -> Unit
) : RecyclerView.Adapter<FavoriteSpeciesPagerAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_favorite_species, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val species = speciesList[position]
        Glide.with(holder.itemView)
            .load(species.urlFoto)
            .into(holder.ivSpeciesImage)

        holder.itemView.setOnClickListener {
            onSpeciesSelected(species)
        }
    }

    override fun getItemCount(): Int {
        return speciesList.size
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivSpeciesImage: ImageView = itemView.findViewById(R.id.ivSpeciesImage)
    }
}
