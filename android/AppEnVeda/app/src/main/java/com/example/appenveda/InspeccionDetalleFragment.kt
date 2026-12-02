package com.example.appenveda

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import okhttp3.*
import org.json.JSONObject
import java.io.IOException

class InspeccionDetalleFragment : Fragment() {

    private val client = ApiConfig.client

    private lateinit var ivFotoEmbarcacion: ImageView
    private lateinit var tvNombreEmbarcacion: TextView
    private lateinit var tvFechaInspeccion: TextView
    private lateinit var tvUbicacion: TextView
    private lateinit var tvEstadoVeda: TextView
    private lateinit var tvMatricula: TextView
    private lateinit var tvTripulacion: TextView
    private lateinit var tvCarga: TextView
    private lateinit var tvCelular: TextView
    private lateinit var multasContainer: ViewGroup

    private lateinit var ivMenu: ImageView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_inspeccion_detalle, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ivFotoEmbarcacion = view.findViewById(R.id.ivFotoEmbarcacion)
        tvNombreEmbarcacion = view.findViewById(R.id.tvNombreEmbarcacion)
        tvFechaInspeccion = view.findViewById(R.id.tvFechaInspeccion)
        tvUbicacion = view.findViewById(R.id.tvUbicacion)
        tvEstadoVeda = view.findViewById(R.id.tvEstadoVeda)
        tvMatricula = view.findViewById(R.id.tvMatricula)
        tvTripulacion = view.findViewById(R.id.tvTripulacion)
        tvCarga = view.findViewById(R.id.tvCarga)
        tvCelular = view.findViewById(R.id.tvCelular)
        multasContainer = view.findViewById(R.id.multasContainer)
        ivMenu = view.findViewById(R.id.ivMenu)

        val inspeccionId = arguments?.getLong("inspeccionId") ?: return

        fetchInspeccionDetalle(inspeccionId)

        // Manejar el botón de retroceso
        val btnBack = view.findViewById<ImageView>(R.id.btnBack)
        btnBack.setOnClickListener {
            val activity = requireActivity() as? MainTabsActivity
            activity?.hideDetailFragment()
        }

        ivMenu.setOnClickListener {
            (activity as MainTabsActivity).showLogoutConfirmationDialog()
        }


    }

    private fun fetchInspeccionDetalle(inspeccionId: Long) {
        val sharedPreferences = activity?.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = sharedPreferences?.getString("token", "") ?: ""

        val url = "${ApiConfig.BASE_URL}/inspecciones/detalle/$inspeccionId"

        val request = Request.Builder()
            .url(url)
            .addHeader("Authorization", "Bearer $token")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                e.printStackTrace()
            }

            override fun onResponse(call: Call, response: Response) {
                val responseData = response.body?.string()
                val json = JSONObject(responseData)

                activity?.runOnUiThread {
                    Glide.with(requireContext()).load(json.getString("urlFotoEmbarcacion")).into(ivFotoEmbarcacion)
                    tvNombreEmbarcacion.text = json.getString("nombreEmbarcacion")
                    tvFechaInspeccion.text = "Fecha de inspección: ${json.getString("fechaInspeccion")}"
                    tvUbicacion.text = "Ubicación: ${json.getString("ubicacion")}"
                    tvEstadoVeda.text = "Estado de veda: ${json.getString("estadoVeda")}"
                    tvMatricula.text = "No. Matricula: ${json.getString("matricula")}"
                    tvTripulacion.text = "${json.getInt("tripulacion")} tripulantes"
                    tvCarga.text = "${json.getDouble("carga")} Toneladas"
                    tvCelular.text = "+${json.getString("celular")}"

                    val multasArray = json.optJSONArray("multas")
                    if (multasArray != null) {
                        for (i in 0 until multasArray.length()) {
                            val multa = multasArray.getJSONObject(i)
                            val multaView = layoutInflater.inflate(R.layout.item_multa, multasContainer, false)
                            val tvNombreEspecie = multaView.findViewById<TextView>(R.id.tvNombreEspecie)
                            val tvPeso = multaView.findViewById<TextView>(R.id.tvPeso)
                            val tvPeriodoVeda = multaView.findViewById<TextView>(R.id.tvPeriodoVeda)
                            val ivEvidencia = multaView.findViewById<ImageView>(R.id.ivEvidencia)

                            tvNombreEspecie.text = multa.getString("nombreEspecie")
                            tvPeso.text = "${multa.getDouble("peso")} Toneladas halladas"
                            tvPeriodoVeda.text = "Periodo de veda: ${multa.getString("fechaInicioVeda")} al ${multa.getString("fechaFinVeda")}"
                            Glide.with(requireContext()).load(multa.getString("urlFotoEvidencia")).into(ivEvidencia)

                            multasContainer.addView(multaView)
                        }
                    }
                }
            }
        })
    }
}
