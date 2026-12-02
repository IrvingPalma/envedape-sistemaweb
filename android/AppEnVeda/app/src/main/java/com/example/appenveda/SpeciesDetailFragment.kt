package com.example.appenveda

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException

class SpeciesDetailFragment : Fragment() {
    private lateinit var ivSpeciesImage: ImageView
    private lateinit var tvNombreComun: TextView
    private lateinit var tvNombreCientifico: TextView
    private lateinit var tvDescripcion: TextView
    private lateinit var btnDescripcion: TextView
    private lateinit var btnHabitat: TextView
    private lateinit var btnAnatomia: TextView
    private lateinit var btnFavorite: ImageButton
    private lateinit var btnBack: ImageView
    private lateinit var ivMenu: ImageView
    private val client = ApiConfig.client

    private var speciesId: Int = 0
    private var inspectorId: Long = 0
    private var isFavorite: Boolean = false
    private lateinit var descripcion: String
    private lateinit var habitat: String
    private lateinit var anatomia: String

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_species_detail, container, false)

        (activity as MainTabsActivity).hideTopBarAndBottomNavigation()
        ivSpeciesImage = view.findViewById(R.id.ivSpeciesImage)
        tvNombreComun = view.findViewById(R.id.tvNombreComun)
        tvNombreCientifico = view.findViewById(R.id.tvNombreCientifico)
        tvDescripcion = view.findViewById(R.id.tvDescripcion)
        btnDescripcion = view.findViewById(R.id.btnDescripcion)
        btnHabitat = view.findViewById(R.id.btnHabitat)
        btnAnatomia = view.findViewById(R.id.btnAnatomia)
        btnFavorite = view.findViewById(R.id.btnFavorite)
        btnBack = view.findViewById(R.id.btnBack)
        ivMenu = view.findViewById(R.id.ivMenu)

        speciesId = arguments?.getInt("speciesId") ?: 0
        inspectorId = activity?.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)?.getLong("inspector_id", 0L) ?: 0L

        fetchSpeciesDetails()

        btnFavorite.setOnClickListener {
            toggleFavoriteStatus()
        }

        btnDescripcion.setOnClickListener { showSection("descripcion") }
        btnHabitat.setOnClickListener { showSection("habitat") }
        btnAnatomia.setOnClickListener { showSection("anatomia") }

        btnBack.setOnClickListener {
            (activity as MainTabsActivity).onBackPressed()
            (activity as MainTabsActivity).showTopBarAndBottomNavigation()
        }

        ivMenu.setOnClickListener {
            (activity as MainTabsActivity).showLogoutConfirmationDialog()
        }

        return view
    }

    private fun fetchSpeciesDetails() {
        val sharedPreferences = activity?.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = sharedPreferences?.getString("token", "") ?: ""

        val url = "${ApiConfig.BASE_URL}/api/especies/$speciesId?inspectorId=$inspectorId"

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
                    tvNombreComun.text = json.getString("nombreComun")
                    tvNombreCientifico.text = json.getString("nombreCientifico")
                    descripcion = json.getString("descripcion")
                    habitat = json.getString("habitat")
                    anatomia = json.getString("anatomia")
                    isFavorite = json.getBoolean("favorita")
                    Glide.with(requireContext()).load(json.getString("urlFoto")).into(ivSpeciesImage)
                    btnFavorite.setImageResource(if (isFavorite) R.drawable.ic_star_filled else R.drawable.ic_star_outline)
                    showSection("descripcion") // Mostrar la descripción por defecto
                }
            }
        })
    }

    private fun toggleFavoriteStatus() {
        val sharedPreferences = activity?.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = sharedPreferences?.getString("token", "") ?: ""

        val url = "${ApiConfig.BASE_URL}/api/especies/favoritas"
        val requestBody = JSONObject().apply {
            put("inspectorId", inspectorId)
            put("especieId", speciesId)
            put("favorita", !isFavorite)
        }.toString()

        val mediaType = "application/json; charset=utf-8".toMediaTypeOrNull()
        val body = requestBody.toRequestBody(mediaType)

        val request = Request.Builder()
            .url(url)
            .post(body)
            .addHeader("Authorization", "Bearer $token")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                e.printStackTrace()
            }

            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful) {
                    isFavorite = !isFavorite
                    activity?.runOnUiThread {
                        btnFavorite.setImageResource(if (isFavorite) R.drawable.ic_star_filled else R.drawable.ic_star_outline)
                    }
                }
            }
        })
    }

    private fun showSection(section: String) {
        btnDescripcion.setBackgroundResource(if (section == "descripcion") R.drawable.selected_button_background else R.drawable.unselected_button_background)
        btnHabitat.setBackgroundResource(if (section == "habitat") R.drawable.selected_button_background else R.drawable.unselected_button_background)
        btnAnatomia.setBackgroundResource(if (section == "anatomia") R.drawable.selected_button_background else R.drawable.unselected_button_background)

        tvDescripcion.text = when (section) {
            "descripcion" -> descripcion
            "habitat" -> habitat
            "anatomia" -> anatomia
            else -> ""
        }
    }
}
