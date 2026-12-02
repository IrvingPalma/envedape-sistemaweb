// BookFragment.kt
package com.example.appenveda

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.example.appenveda.ApiConfig
import com.example.appenveda.R
import com.example.appenveda.adapters.AllSpeciesAdapter
import com.example.appenveda.adapters.FavoriteSpeciesPagerAdapter
import com.example.appenveda.models.EspecieDTO
import okhttp3.*
import org.json.JSONArray
import java.io.IOException

class BookFragment : Fragment() {

    private lateinit var viewPagerFavorites: ViewPager2
    private lateinit var ivArrowLeft: ImageView
    private lateinit var ivArrowRight: ImageView
    private lateinit var recyclerViewAllSpecies: RecyclerView
    private lateinit var tvNombreComun: TextView
    private lateinit var tvNombreCientifico: TextView
    private val client = ApiConfig.client

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_book, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (activity as MainTabsActivity).showTopBarAndBottomNavigation()
        viewPagerFavorites = view.findViewById(R.id.viewPagerFavorites)
        ivArrowLeft = view.findViewById(R.id.ivArrowLeft)
        ivArrowRight = view.findViewById(R.id.ivArrowRight)
        recyclerViewAllSpecies = view.findViewById(R.id.recyclerViewAllSpecies)
        tvNombreComun = view.findViewById(R.id.tvNombreComun)
        tvNombreCientifico = view.findViewById(R.id.tvNombreCientifico)

        recyclerViewAllSpecies.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)

        fetchFavoriteSpecies()
        fetchAllSpecies()

        ivArrowLeft.setOnClickListener {
            val previousItem = viewPagerFavorites.currentItem - 1
            if (previousItem >= 0) {
                viewPagerFavorites.currentItem = previousItem
            }
        }

        ivArrowRight.setOnClickListener {
            val nextItem = viewPagerFavorites.currentItem + 1
            if (nextItem < (viewPagerFavorites.adapter?.itemCount ?: 0)) {
                viewPagerFavorites.currentItem = nextItem
            }
        }

        viewPagerFavorites.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                val species = (viewPagerFavorites.adapter as FavoriteSpeciesPagerAdapter).speciesList[position]
                updateSpeciesInfo(species)
            }
        })

        tvNombreComun.setOnClickListener {
            val currentItem = viewPagerFavorites.currentItem
            val species = (viewPagerFavorites.adapter as FavoriteSpeciesPagerAdapter).speciesList[currentItem]
            navigateToSpeciesDetailFragment(species.id)
        }

        tvNombreCientifico.setOnClickListener {
            val currentItem = viewPagerFavorites.currentItem
            val species = (viewPagerFavorites.adapter as FavoriteSpeciesPagerAdapter).speciesList[currentItem]
            navigateToSpeciesDetailFragment(species.id)
        }
    }

    private fun updateSpeciesInfo(species: EspecieDTO) {
        tvNombreComun.text = species.nombreComun
        tvNombreCientifico.text = species.nombreCientifico
    }

    public fun navigateToSpeciesDetailFragment(speciesId: Int) {
        val fragment = SpeciesDetailFragment().apply {
            arguments = Bundle().apply {
                putInt("speciesId", speciesId)
            }
        }
        (activity as MainTabsActivity).supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
        (activity as MainTabsActivity).hideTopBarAndBottomNavigation()
    }

    private fun fetchFavoriteSpecies() {
        val sharedPreferences = activity?.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = sharedPreferences?.getString("token", "") ?: ""
        val inspectorId = sharedPreferences?.getLong("inspector_id", 0L) ?: 0L

        val url = "${ApiConfig.BASE_URL}/api/especies/favoritas/$inspectorId"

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
                val speciesList = mutableListOf<EspecieDTO>()

                for (i in 0 until json.length()) {
                    val item = json.getJSONObject(i)
                    val species = EspecieDTO(
                        id = item.getInt("id"),
                        nombreComun = item.getString("nombreComun"),
                        nombreCientifico = item.getString("nombreCientifico"),
                        urlFoto = item.getString("urlFoto")
                    )
                    speciesList.add(species)
                }

                activity?.runOnUiThread {
                    val adapter = FavoriteSpeciesPagerAdapter(speciesList) { species ->
                        updateSpeciesInfo(species)
                    }
                    viewPagerFavorites.adapter = adapter

                    // Configurar el nombre común y científico de la primera especie
                    if (speciesList.isNotEmpty()) {
                        updateSpeciesInfo(speciesList[0])
                    }
                }
            }
        })
    }

    private fun fetchAllSpecies() {
        val sharedPreferences = activity?.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = sharedPreferences?.getString("token", "") ?: ""

        val url = "${ApiConfig.BASE_URL}/api/especies/todas"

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
                val speciesList = mutableListOf<EspecieDTO>()

                for (i in 0 until json.length()) {
                    val item = json.getJSONObject(i)
                    val species = EspecieDTO(
                        id = item.getInt("id"),
                        nombreComun = item.getString("nombreComun"),
                        nombreCientifico = item.getString("nombreCientifico"),
                        urlFoto = item.getString("urlFoto")
                    )
                    speciesList.add(species)
                }

                activity?.runOnUiThread {
                    val adapter = AllSpeciesAdapter(speciesList, this@BookFragment)
                    recyclerViewAllSpecies.adapter = adapter
                }
            }
        })
    }
}
