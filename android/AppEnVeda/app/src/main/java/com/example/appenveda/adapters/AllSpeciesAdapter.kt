// AllSpeciesAdapter.kt
package com.example.appenveda.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.appenveda.BookFragment
import com.example.appenveda.R
import com.example.appenveda.models.EspecieDTO

class AllSpeciesAdapter(private val speciesList: List<EspecieDTO>, private val bookFragment: BookFragment) :
    RecyclerView.Adapter<AllSpeciesAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_all_species, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val species = speciesList[position]
        holder.bind(species)
    }

    override fun getItemCount(): Int {
        return speciesList.size
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivSpeciesImage: ImageView = itemView.findViewById(R.id.ivSpeciesImage)
        private val tvNombreComun: TextView = itemView.findViewById(R.id.tvNombreComun)
        private val btnConocerMas: Button = itemView.findViewById(R.id.btnConocerMas)

        fun bind(species: EspecieDTO) {
            tvNombreComun.text = species.nombreComun

            Glide.with(itemView.context)
                .load(species.urlFoto)
                .into(ivSpeciesImage)

            btnConocerMas.setOnClickListener {
                bookFragment.navigateToSpeciesDetailFragment(species.id)
            }
        }
    }
}
