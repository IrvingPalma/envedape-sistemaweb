// EmbarcacionAdapter.kt
package com.example.appenveda

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

data class Embarcacion(
    val idEmbarcacion: Long,
    val nombre: String,
    val matricula: String,
    val urlFoto: String
)

class EmbarcacionAdapter(
    private val embarcaciones: List<Embarcacion>,
    private val onEmbarcacionSelected: (Embarcacion) -> Unit
) : RecyclerView.Adapter<EmbarcacionAdapter.ViewHolder>() {

    private var selectedPosition = RecyclerView.NO_POSITION

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_embarcacion, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val embarcacion = embarcaciones[position]
        holder.tvNombre.text = embarcacion.nombre
        holder.tvMatricula.text = embarcacion.matricula
        Glide.with(holder.itemView.context).load(embarcacion.urlFoto).into(holder.ivEmbarcacion)

        holder.itemView.isSelected = position == selectedPosition
        holder.itemView.setOnClickListener {
            notifyItemChanged(selectedPosition)
            selectedPosition = holder.bindingAdapterPosition
            notifyItemChanged(selectedPosition)
            onEmbarcacionSelected(embarcacion)
        }

        holder.itemView.background = if (position == selectedPosition) {
            holder.itemView.context.getDrawable(R.drawable.card_selected_background)
        } else {
            holder.itemView.context.getDrawable(R.drawable.card_background)
        }
    }

    override fun getItemCount(): Int = embarcaciones.size

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivEmbarcacion: ImageView = view.findViewById(R.id.ivEmbarcacion)
        val tvNombre: TextView = view.findViewById(R.id.tvNombre)
        val tvMatricula: TextView = view.findViewById(R.id.tvMatricula)
    }
}
