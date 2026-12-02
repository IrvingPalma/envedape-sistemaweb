package com.example.appenveda

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import org.json.JSONObject
import java.io.IOException

class RecoverPasswordActivity : AppCompatActivity() {

    private val client = ApiConfig.client
    private var isRequestInProgress = false

    private lateinit var etEmail: EditText
    private lateinit var btnSend: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var btnBack: ImageView

    private lateinit var loadingDialog: Dialog

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recover_password)

        etEmail = findViewById(R.id.etEmail)
        btnSend = findViewById(R.id.btnSend)
        progressBar = findViewById(R.id.progressBar)
        btnBack = findViewById(R.id.btnBack)

        loadingDialog = Dialog(this)
        loadingDialog.setContentView(R.layout.dialog_loading)
        loadingDialog.setCancelable(false)

        btnBack.setOnClickListener {
            val intent = Intent(this@RecoverPasswordActivity, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }

        btnSend.setOnClickListener {
            val email = etEmail.text.toString()
            if (email.isNotEmpty()) {
                if (!isRequestInProgress) {
                    isRequestInProgress = true
                    progressBar.visibility = View.VISIBLE
                    loadingDialog.show()
                    sendRecoveryEmail(email)
                }
            } else {
                Toast.makeText(this, "Por favor, ingresa tu correo", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun sendRecoveryEmail(email: String) {
        val json = JSONObject()
        json.put("correo", email)

        val body = RequestBody.create(
            "application/json; charset=utf-8".toMediaTypeOrNull(),
            json.toString()
        )

        val request = Request.Builder()
            .url("${ApiConfig.BASE_URL}/inspectores/recuperar")
            .post(body)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    isRequestInProgress = false
                    progressBar.visibility = View.GONE
                    loadingDialog.dismiss()
                    Toast.makeText(this@RecoverPasswordActivity, "Error al conectar con el servidor", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val responseData = response.body?.string()
                runOnUiThread {
                    isRequestInProgress = false
                    progressBar.visibility = View.GONE
                    loadingDialog.dismiss()
                    if (response.isSuccessful) {
                        val jsonResponse = JSONObject(responseData)
                        if (jsonResponse.getBoolean("success")) {
                            val intent = Intent(this@RecoverPasswordActivity, VerifyCodeActivity::class.java)
                            intent.putExtra("email", email)
                            startActivity(intent)
                            finish()
                        } else {
                            Toast.makeText(this@RecoverPasswordActivity, "Usuario no encontrado", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(this@RecoverPasswordActivity, "Error en el servidor", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        })
    }
}
