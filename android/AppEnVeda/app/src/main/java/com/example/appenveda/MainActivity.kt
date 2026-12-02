package com.example.appenveda

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    companion object {
        private const val REQUEST_CODE_PERMISSIONS = 10

        /**
         * Retorna los permisos que se deben solicitar según la versión de Android.
         *
         * - En Android 13 (API 33) o superior, se deben usar los permisos granulares
         *   (READ_MEDIA_IMAGES/VIDEO/AUDIO).
         * - En versiones anteriores, se puede usar READ_EXTERNAL_STORAGE / WRITE_EXTERNAL_STORAGE.
         */
        private fun getRequiredPermissions(): Array<String> {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                // Android 13 o superior: permisos granulares
                arrayOf(
                    Manifest.permission.CAMERA,
                    Manifest.permission.READ_MEDIA_IMAGES
                    // Si necesitas video: Manifest.permission.READ_MEDIA_VIDEO
                    // Si necesitas audio: Manifest.permission.READ_MEDIA_AUDIO
                )
            } else {
                // Android 12 o menor
                arrayOf(
                    Manifest.permission.CAMERA,
                    Manifest.permission.READ_EXTERNAL_STORAGE,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                )
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val requiredPermissions = getRequiredPermissions()

        // Pedimos permisos en tiempo de ejecución si no están concedidos
        if (!allPermissionsGranted(requiredPermissions)) {
            ActivityCompat.requestPermissions(
                this,
                requiredPermissions,
                REQUEST_CODE_PERMISSIONS
            )
        }

        // Ejemplo de manejo de SharedPreferences (opcional, no afecta los permisos)
        val sharedPreferences = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val isLoggedIn = sharedPreferences.getBoolean("is_logged_in", false)

        // Botón para ir a la pantalla de login
        val btnIngresar: Button = findViewById(R.id.btnIngresar)
        btnIngresar.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }
    }

    /**
     * Comprueba si TODOS los permisos en [permissions] están concedidos.
     */
    private fun allPermissionsGranted(permissions: Array<String>): Boolean {
        return permissions.all { perm ->
            ContextCompat.checkSelfPermission(this, perm) == PackageManager.PERMISSION_GRANTED
        }
    }

    /**
     * Resultado de la solicitud de permisos.
     */
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CODE_PERMISSIONS) {
            if (!allPermissionsGranted(permissions)) {
                Toast.makeText(this, "Permisos no concedidos por el usuario.", Toast.LENGTH_SHORT).show()
                finish() // Cierra la actividad si no se otorgaron permisos
            } else {
                // Aquí ya se concedieron los permisos solicitados
                Toast.makeText(this, "Permisos concedidos.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}