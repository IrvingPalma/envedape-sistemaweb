package com.example.appenveda

import android.content.Intent
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import android.graphics.Color
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainTabsActivity : AppCompatActivity() {

    private lateinit var bottomNavigationView: BottomNavigationView
    private lateinit var tvTitle: TextView
    private lateinit var ivProfile: ImageView
    private lateinit var ivMenu: ImageView
    private lateinit var topBar: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_tabs)

        supportActionBar?.hide()

        bottomNavigationView = findViewById(R.id.bottomNavigationView)
        topBar = findViewById(R.id.topBar)

        tvTitle = findViewById(R.id.tvTitle)
        ivProfile = findViewById(R.id.ivProfile)
        ivMenu = findViewById(R.id.ivMenu)

        // Aplicar la fuente Lexend programáticamente
        val typeface = ResourcesCompat.getFont(this, R.font.lexend)
        tvTitle.typeface = typeface

        // Cargar la imagen del perfil y el nombre
        val sharedPreferences = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val profileUrl = sharedPreferences.getString("url", "")
        val nombre = sharedPreferences.getString("nombre", "Usuario")
        Glide.with(this).load(profileUrl).circleCrop().into(ivProfile)

        // Configurar el título inicial
        tvTitle.text = "Bienvenido, $nombre"

        // Configurar la navegación inferior
        bottomNavigationView.setOnNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_home -> {
                    replaceFragment(HomeFragment())
                    updateTitle(0, nombre)
                }
                R.id.nav_search -> {
                    replaceFragment(SearchFragment())
                    updateTitle(1, nombre)
                }
                R.id.nav_camera -> {
                    replaceFragment(CameraFragment())
                    updateTitle(2, nombre)
                }
                R.id.nav_book -> {
                    replaceFragment(BookFragment())
                    updateTitle(3, nombre)
                }
                R.id.nav_event -> {
                    replaceFragment(EventFragment())
                    updateTitle(4, nombre)
                }
            }
            true
        }

        // Mostrar el fragmento inicial
        if (savedInstanceState == null) {
            replaceFragment(HomeFragment())
            updateTitle(0, nombre)
        }

        // Configurar el evento de toque en ivMenu
        ivMenu.setOnClickListener {
            showLogoutConfirmationDialog()
        }
    }
    fun selectHomeTab() {
        bottomNavigationView.selectedItemId = R.id.nav_home
    }
    public fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

    private fun updateTitle(position: Int, nombre: String?) {
        when (position) {
            0 -> tvTitle.text = "Bienvenido, $nombre"
            1 -> tvTitle.text = "Mis inspecciones"
            2 -> tvTitle.text = "Cámara"
            3 -> tvTitle.text = "Enciclopedia marina"
            4 -> tvTitle.text = "Calendario de veda"
        }
    }

    public fun showLogoutConfirmationDialog() {
        val builder = AlertDialog.Builder(this)
        val inflater = layoutInflater
        val dialogView = inflater.inflate(R.layout.dialog_logout_confirmation, null)
        builder.setView(dialogView)

        val btnYes = dialogView.findViewById<Button>(R.id.btnYes)
        val btnNo = dialogView.findViewById<Button>(R.id.btnNo)

        val dialog = builder.create()

        // Configurar el fondo del diálogo a transparente
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        btnYes.setOnClickListener {
            performLogout()
            dialog.dismiss()
        }

        btnNo.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }


    private fun performLogout() {
        val sharedPreferences = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        editor.clear()
        editor.apply()

        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    override fun onBackPressed() {
        if (supportFragmentManager.backStackEntryCount > 0) {
            supportFragmentManager.popBackStack()
        } else {
            super.onBackPressed()
        }
    }
    fun showTopBarAndBottomNavigation() {
        topBar.visibility = View.VISIBLE
        bottomNavigationView.visibility = View.VISIBLE
    }

    fun hideTopBarAndBottomNavigation() {
        topBar.visibility = View.GONE
        bottomNavigationView.visibility = View.GONE
    }
    fun showInspeccionDetalleFragment(inspeccionId: Long) {
        val fragment = InspeccionDetalleFragment().apply {
            arguments = Bundle().apply {
                putLong("inspeccionId", inspeccionId)
            }
        }
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
        topBar.visibility = View.GONE
        bottomNavigationView.visibility = View.GONE
    }

    fun hideDetailFragment() {
        supportFragmentManager.popBackStack()
        topBar.visibility = View.VISIBLE
        bottomNavigationView.visibility = View.VISIBLE
    }
}
