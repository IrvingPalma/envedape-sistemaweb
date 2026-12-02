package com.example.appenveda.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.appenveda.MainTabsActivity
import com.example.appenveda.R
import com.example.appenveda.models.InspeccionDTO

class InspeccionAdapter(private var inspecciones: List<InspeccionDTO>) : RecyclerView.Adapter<InspeccionAdapter.InspeccionViewHolder>() {

    var onItemClick: ((Long) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InspeccionViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_inspeccion, parent, false)
        return InspeccionViewHolder(view)
    }

    override fun onBindViewHolder(holder: InspeccionViewHolder, position: Int) {
        val inspeccion = inspecciones[position]
        holder.bind(inspeccion)
    }

    override fun getItemCount(): Int {
        return inspecciones.size
    }

    fun setInspecciones(inspecciones: List<InspeccionDTO>) {
        this.inspecciones = inspecciones
        notifyDataSetChanged()
    }

    inner class InspeccionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivFoto: ImageView = itemView.findViewById(R.id.ivFoto)
        private val ivResultadoIcon: ImageView = itemView.findViewById(R.id.ivResultadoIcon)
        private val tvNombreEmbarcacion: TextView = itemView.findViewById(R.id.tvNombreEmbarcacion)
        private val tvFecha: TextView = itemView.findViewById(R.id.tvFecha)
        private val tvResultado: TextView = itemView.findViewById(R.id.tvResultado)
        private val tvMatricula: TextView = itemView.findViewById(R.id.tvMatricula)
        private val btnVerDetalle: Button = itemView.findViewById(R.id.btnVerDetalle)

        fun bind(inspeccion: InspeccionDTO) {
            Glide.with(itemView.context).load(inspeccion.urlFoto).into(ivFoto)
            tvNombreEmbarcacion.text = inspeccion.nombreEmbarcacion
            tvFecha.text = "Inspeccionada el: ${inspeccion.fecha}"
            tvMatricula.text = "No. Matricula: ${inspeccion.matricula}"
            if (inspeccion.resultado) {
                tvResultado.text = "La embarcación presentó pesca de una especie en periodo de veda"
                tvResultado.setTextColor(itemView.context.getColor(R.color.red))
                ivResultadoIcon.setImageResource(R.drawable.ic_close)
                ivResultadoIcon.visibility = View.VISIBLE
            } else {
                tvResultado.text = "La embarcación no presentó capturas de especies en periodo de veda durante su última inspección"
                tvResultado.setTextColor(itemView.context.getColor(R.color.gray))
                ivResultadoIcon.setImageResource(R.drawable.ic_check)
                ivResultadoIcon.visibility = View.VISIBLE
            }

            btnVerDetalle.setOnClickListener {
                val activity = itemView.context as? MainTabsActivity
                activity?.showInspeccionDetalleFragment(inspeccion.id)
            }
        }
    }
}


