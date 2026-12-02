package com.example.appenveda

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.appenveda.adapters.EspecieCalAdapter
import com.example.appenveda.models.EspecieVedaDTO
import okhttp3.*
import org.json.JSONArray
import java.io.IOException
import java.util.Calendar
import java.util.Locale

class EventFragment : Fragment() {

    private lateinit var calendarContainer: LinearLayout
    private lateinit var recyclerViewEspecies: RecyclerView
    private lateinit var especieAdapter: EspecieCalAdapter
    private lateinit var tvNoEspecies: TextView
    private val client = ApiConfig.client

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_event, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        calendarContainer = view.findViewById(R.id.calendarContainer)
        recyclerViewEspecies = view.findViewById(R.id.recyclerViewEspecies)
        tvNoEspecies = view.findViewById(R.id.tvNoEspecies)

        recyclerViewEspecies.layoutManager = LinearLayoutManager(context)

        val currentMonth = Calendar.getInstance().get(Calendar.MONTH) + 1
        setupCalendar(currentMonth)
        fetchEspeciesByMonth(currentMonth)
    }

    private fun setupCalendar(month: Int) {
        calendarContainer.removeAllViews()

        // Crear las flechas de navegación y el TextView del mes
        val prevButton = createButton("<")
        val nextButton = createButton(">")
        val monthTextView = createTextView(getMonthName(month))

        prevButton.setOnClickListener {
            val newMonth = if (month - 1 < 1) 12 else month - 1
            setupCalendar(newMonth)
            fetchEspeciesByMonth(newMonth)
        }

        nextButton.setOnClickListener {
            val newMonth = if (month + 1 > 12) 1 else month + 1
            setupCalendar(newMonth)
            fetchEspeciesByMonth(newMonth)
        }

        calendarContainer.addView(prevButton)
        calendarContainer.addView(monthTextView)
        calendarContainer.addView(nextButton)
    }

    private fun createButton(text: String): TextView {
        val button = TextView(context)
        button.text = text
        button.textSize = 24f
        button.setPadding(16, 16, 16, 16)
        return button
    }

    private fun createTextView(text: String): TextView {
        val textView = TextView(context)
        textView.text = text
        textView.textSize = 24f
        textView.setPadding(16, 16, 16, 16)
        return textView
    }

    private fun getMonthName(month: Int): String {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.MONTH, month - 1)
        return calendar.getDisplayName(Calendar.MONTH, Calendar.LONG, Locale("es", "ES")) ?: "Unknown"
    }


    private fun fetchEspeciesByMonth(month: Int) {
        val sharedPreferences = activity?.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = sharedPreferences?.getString("token", "") ?: ""

        val url = "${ApiConfig.BASE_URL}/api/especies/mes/$month"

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
                val especies = mutableListOf<EspecieVedaDTO>()

                for (i in 0 until json.length()) {
                    val item = json.getJSONObject(i)
                    val especie = EspecieVedaDTO(
                        nombreComun = item.getString("nombreComun"),
                        urlFoto = item.getString("urlFoto"),
                        fechaInicio = item.getString("fechaInicio"),
                        fechaFin = item.getString("fechaFin")
                    )
                    especies.add(especie)
                }

                activity?.runOnUiThread {
                    if (especies.isEmpty()) {
                        tvNoEspecies.visibility = View.VISIBLE
                        recyclerViewEspecies.visibility = View.GONE
                    } else {
                        tvNoEspecies.visibility = View.GONE
                        recyclerViewEspecies.visibility = View.VISIBLE
                        especieAdapter = EspecieCalAdapter(especies)
                        recyclerViewEspecies.adapter = especieAdapter
                    }
                }
            }
        })
    }
}
