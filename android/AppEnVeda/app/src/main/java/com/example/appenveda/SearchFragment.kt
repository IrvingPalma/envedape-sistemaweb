package com.example.appenveda

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.appenveda.ApiConfig
import com.example.appenveda.MainTabsActivity
import com.example.appenveda.R
import com.example.appenveda.adapters.InspeccionAdapter
import com.example.appenveda.models.InspeccionDTO
import okhttp3.*
import org.json.JSONArray
import java.io.IOException
import java.time.LocalDate

class SearchFragment : Fragment() {

    private lateinit var btnMasRecientes: Button
    private lateinit var btnEmbarcacion: Button
    private lateinit var btnInfractores: Button
    private lateinit var recyclerView: RecyclerView
    private lateinit var inspeccionAdapter: InspeccionAdapter
    private val client = ApiConfig.client

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_search, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        btnMasRecientes = view.findViewById(R.id.btnMasRecientes)
        btnEmbarcacion = view.findViewById(R.id.btnEmbarcacion)
        btnInfractores = view.findViewById(R.id.btnInfractores)
        recyclerView = view.findViewById(R.id.recyclerView)

        inspeccionAdapter = InspeccionAdapter(emptyList())
        recyclerView.layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
        recyclerView.adapter = inspeccionAdapter

        inspeccionAdapter.onItemClick = { inspeccionId ->
            (activity as MainTabsActivity).showInspeccionDetalleFragment(inspeccionId)
        }

        selectFilter(btnMasRecientes)

        btnMasRecientes.setOnClickListener {
            selectFilter(btnMasRecientes)
            fetchInspecciones("mas_recientes")
        }

        btnEmbarcacion.setOnClickListener {
            selectFilter(btnEmbarcacion)
            fetchInspecciones("embarcacion")
        }

        btnInfractores.setOnClickListener {
            selectFilter(btnInfractores)
            fetchInspecciones("infractores")
        }

        fetchInspecciones("mas_recientes")
    }

    private fun selectFilter(selectedButton: Button) {
        btnMasRecientes.setBackgroundResource(R.drawable.unselected_filter_button)
        btnMasRecientes.setTextColor(resources.getColor(R.color.unselected_text_color))

        btnEmbarcacion.setBackgroundResource(R.drawable.unselected_filter_button)
        btnEmbarcacion.setTextColor(resources.getColor(R.color.unselected_text_color))

        btnInfractores.setBackgroundResource(R.drawable.unselected_filter_button)
        btnInfractores.setTextColor(resources.getColor(R.color.unselected_text_color))

        selectedButton.setBackgroundResource(R.drawable.selected_filter_button)
        selectedButton.setTextColor(resources.getColor(R.color.white))
    }

    private fun fetchInspecciones(filtro: String) {
        val sharedPreferences = activity?.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = sharedPreferences?.getString("token", "") ?: ""
        val inspectorId = sharedPreferences?.getLong("inspector_id", 0L) ?: 0L

        val url = "${ApiConfig.BASE_URL}/inspecciones/porInspector?inspectorId=$inspectorId&filtro=$filtro"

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
                val json = JSONArray(responseData)
                val inspecciones = mutableListOf<InspeccionDTO>()

                for (i in 0 until json.length()) {
                    val item = json.getJSONObject(i)
                    val inspeccion = InspeccionDTO(
                        id = item.getLong("id"),
                        nombreEmbarcacion = item.getString("nombreEmbarcacion"),
                        fecha = LocalDate.parse(item.getString("fecha")),
                        resultado = item.getBoolean("resultado"),
                        matricula = item.getString("matricula"),
                        urlFoto = item.getString("urlFoto")
                    )
                    inspecciones.add(inspeccion)
                }

                activity?.runOnUiThread {
                    inspeccionAdapter.setInspecciones(inspecciones)
                }
            }
        })
    }
}
