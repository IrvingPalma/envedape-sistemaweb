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
import com.example.appenveda.R
import com.example.appenveda.adapters.EspecieAdapter
import com.example.appenveda.models.EspecieConPeriodoVeda
import okhttp3.*
import org.json.JSONArray
import java.io.IOException
import java.time.LocalDate

class HomeFragment : Fragment() {

    private lateinit var btnMasCercanas: Button
    private lateinit var btnMasAntiguas: Button
    private lateinit var btnUbicacion: Button
    private lateinit var recyclerView: RecyclerView
    private lateinit var especieAdapter: EspecieAdapter
    private val client = ApiConfig.client

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        btnMasCercanas = view.findViewById(R.id.btnMasCercanas)
        btnMasAntiguas = view.findViewById(R.id.btnMasAntiguas)
        btnUbicacion = view.findViewById(R.id.btnUbicacion)
        recyclerView = view.findViewById(R.id.recyclerView)

        especieAdapter = EspecieAdapter(emptyList())
        recyclerView.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        recyclerView.adapter = especieAdapter

        selectFilter(btnMasCercanas)

        btnMasCercanas.setOnClickListener {
            selectFilter(btnMasCercanas)
            fetchEspecies("mas_cercanas")
        }

        btnMasAntiguas.setOnClickListener {
            selectFilter(btnMasAntiguas)
            fetchEspecies("mas_antiguas")
        }

        btnUbicacion.setOnClickListener {
            selectFilter(btnUbicacion)
            fetchEspecies("ubicacion")
        }

        fetchEspecies("mas_cercanas")
    }

    private fun selectFilter(selectedButton: Button) {
        btnMasCercanas.setBackgroundResource(R.drawable.unselected_filter_button)
        btnMasCercanas.setTextColor(resources.getColor(R.color.unselected_text_color))

        btnMasAntiguas.setBackgroundResource(R.drawable.unselected_filter_button)
        btnMasAntiguas.setTextColor(resources.getColor(R.color.unselected_text_color))

        btnUbicacion.setBackgroundResource(R.drawable.unselected_filter_button)
        btnUbicacion.setTextColor(resources.getColor(R.color.unselected_text_color))

        selectedButton.setBackgroundResource(R.drawable.selected_filter_button)
        selectedButton.setTextColor(resources.getColor(R.color.white))
    }

    private fun fetchEspecies(filtro: String) {
        val sharedPreferences = activity?.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = sharedPreferences?.getString("token", "") ?: ""

        val url = "${ApiConfig.BASE_URL}/api/especies?filtro=$filtro"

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
                val especies = mutableListOf<EspecieConPeriodoVeda>()

                for (i in 0 until json.length()) {
                    val item = json.getJSONObject(i)
                    val especie = EspecieConPeriodoVeda(
                        nombreComun = item.getString("nombreComun"),
                        nombreCientifico = item.getString("nombreCientifico"),
                        fechaInicio = LocalDate.parse(item.getString("fechaInicioVeda")),
                        ubicacion = item.getString("ubicacion"),
                        urlFoto = item.getString("urlFoto")
                    )
                    especies.add(especie)
                }

                activity?.runOnUiThread {
                    especieAdapter.setEspecies(especies)
                }
            }
        })
    }
}
