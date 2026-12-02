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

class VerifyCodeActivity : AppCompatActivity() {

    private val client = ApiConfig.client
    private var isRequestInProgress = false

    private lateinit var etCode: EditText
    private lateinit var btnVerify: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var btnBack: ImageView

    private lateinit var loadingDialog: Dialog
    private lateinit var email: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_verify_code)

        email = intent.getStringExtra("email")!!

        etCode = findViewById(R.id.etCode)
        btnVerify = findViewById(R.id.btnVerify)
        progressBar = findViewById(R.id.progressBar)
        btnBack = findViewById(R.id.btnBack)

        loadingDialog = Dialog(this)
        loadingDialog.setContentView(R.layout.dialog_loading)
        loadingDialog.setCancelable(false)

        btnBack.setOnClickListener {
            val intent = Intent(this@VerifyCodeActivity, RecoverPasswordActivity::class.java)
            startActivity(intent)
            finish()
        }

        btnVerify.setOnClickListener {
            val code = etCode.text.toString()
            if (code.isNotEmpty() && code.length == 6) {
                if (!isRequestInProgress) {
                    isRequestInProgress = true
                    progressBar.visibility = View.VISIBLE
                    loadingDialog.show()
                    verifyCode(email, code)
                }
            } else {
                Toast.makeText(this, "Por favor, ingresa el código de 6 dígitos", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun verifyCode(email: String, code: String) {
        val json = JSONObject()
        json.put("correo", email)
        json.put("codigo", code)

        val body = RequestBody.create(
            "application/json; charset=utf-8".toMediaTypeOrNull(),
            json.toString()
        )

        val request = Request.Builder()
            .url("${ApiConfig.BASE_URL}/inspectores/validar-codigo")
            .post(body)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    isRequestInProgress = false
                    progressBar.visibility = View.GONE
                    loadingDialog.dismiss()
                    Toast.makeText(this@VerifyCodeActivity, "Error al conectar con el servidor", Toast.LENGTH_SHORT).show()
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
                            val intent = Intent(this@VerifyCodeActivity, ResetPasswordActivity::class.java)
                            intent.putExtra("email", email)
                            intent.putExtra("codigo", code)
                            startActivity(intent)
                            finish()
                        } else {
                            Toast.makeText(this@VerifyCodeActivity, "Código de recuperación inválido", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(this@VerifyCodeActivity, "Error en el servidor", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        })
    }
}
