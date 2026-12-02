package com.example.appenveda

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import org.json.JSONObject
import java.io.IOException

class LoginActivity : AppCompatActivity() {

    private val client = OkHttpClient()
    private var isRequestInProgress = false

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var ivTogglePassword: ImageView
    private lateinit var progressBar: ProgressBar
    private lateinit var btnBack: ImageView
    private lateinit var tvForgotPassword: TextView

    private lateinit var loadingDialog: Dialog

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        ivTogglePassword = findViewById(R.id.ivTogglePassword)
        progressBar = findViewById(R.id.progressBar)
        btnBack = findViewById(R.id.btnBack)
        tvForgotPassword = findViewById(R.id.tvForgotPassword)

        loadingDialog = Dialog(this)
        loadingDialog.setContentView(R.layout.dialog_loading)
        loadingDialog.setCancelable(false)

        ivTogglePassword.setOnClickListener {
            if (etPassword.transformationMethod is PasswordTransformationMethod) {
                etPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
                ivTogglePassword.setImageResource(R.drawable.ic_eye_open)
            } else {
                etPassword.transformationMethod = PasswordTransformationMethod.getInstance()
                ivTogglePassword.setImageResource(R.drawable.ic_eye_closed)
            }
            etPassword.setSelection(etPassword.text.length)
        }

        btnBack.setOnClickListener {
            finish()
        }

        tvForgotPassword.setOnClickListener {
            val intent = Intent(this@LoginActivity, RecoverPasswordActivity::class.java)
            startActivity(intent)
            finish()  // Termina LoginActivity para que el usuario no pueda volver a ella



        }

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString()
            val password = etPassword.text.toString()
            if (email.isNotEmpty() && password.isNotEmpty()) {
                if (!isRequestInProgress) {
                    isRequestInProgress = true
                    progressBar.visibility = View.VISIBLE
                    loadingDialog.show()
                    loginUser(email, password)
                }
            } else {
                Toast.makeText(this, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setDrawableRight(button: Button, drawableId: Int, size: Int) {
        val drawable = getDrawable(drawableId)
        drawable?.setBounds(0, 0, size, size)
        button.setCompoundDrawables(null, null, drawable, null)
    }

    private fun loginUser(email: String, password: String) {
        Log.d("LoginActivity", "Attempting login for email: $email")

        val json = JSONObject()
        json.put("username", email)
        json.put("password", password)

        val body = RequestBody.create(
            "application/json; charset=utf-8".toMediaTypeOrNull(),
            json.toString()
        )

        val request = Request.Builder()
            .url("${ApiConfig.BASE_URL}/api/login/inspector")
            .post(body)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                Log.e("LoginActivity", "Error al conectar con el servidor", e)
                runOnUiThread {
                    isRequestInProgress = false
                    progressBar.visibility = View.GONE
                    loadingDialog.dismiss()
                    Toast.makeText(this@LoginActivity, "Error al conectar con el servidor", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                Log.d("LoginActivity", "Respuesta recibida del servidor")
                val responseData = response.body?.string()
                Log.d("LoginActivity", "Response Data: $responseData")

                runOnUiThread {
                    isRequestInProgress = false
                    progressBar.visibility = View.GONE
                    loadingDialog.dismiss()
                    if (response.isSuccessful) {
                        val jsonResponse = JSONObject(responseData)
                        if (jsonResponse.getBoolean("success")) {
                            // Guardar el estado de autenticación
                            val sharedPreferences = getSharedPreferences("app_prefs", MODE_PRIVATE)
                            val editor = sharedPreferences.edit()
                            editor.putBoolean("is_logged_in", true)
                            editor.putString("nombre", jsonResponse.getString("nombre"))
                            editor.putString("url", jsonResponse.getString("url"))
                            editor.putString("token", jsonResponse.getString("token"))
                            editor.putLong("inspector_id", jsonResponse.getLong("inspectorId"))
                            editor.apply()

                            // Navegar a MainTabsActivity
                            val intent = Intent(this@LoginActivity, MainTabsActivity::class.java)
                            startActivity(intent)
                            finish()  // Termina LoginActivity para que el usuario no pueda volver a ella
                        } else {
                            Toast.makeText(this@LoginActivity, "Credenciales incorrectas", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Log.d("LoginActivity", "Credenciales incorrectas: ${response.code}")
                        Toast.makeText(this@LoginActivity, "Credenciales incorrectas", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        })
    }
}
