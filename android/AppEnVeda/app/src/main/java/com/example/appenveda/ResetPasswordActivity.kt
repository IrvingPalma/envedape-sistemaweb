package com.example.appenveda

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import org.json.JSONObject
import java.io.IOException

class ResetPasswordActivity : AppCompatActivity() {

    private val client = ApiConfig.client
    private var isRequestInProgress = false

    private lateinit var etNewPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var btnChangePassword: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var btnBack: ImageView
    private lateinit var ivToggleNewPassword: ImageView
    private lateinit var ivToggleConfirmPassword: ImageView

    private lateinit var loadingDialog: Dialog
    private lateinit var email: String
    private lateinit var codigo: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reset_password)

        email = intent.getStringExtra("email")!!
        codigo = intent.getStringExtra("codigo")!!

        etNewPassword = findViewById(R.id.etNewPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)
        btnChangePassword = findViewById(R.id.btnChangePassword)
        progressBar = findViewById(R.id.progressBar)
        btnBack = findViewById(R.id.btnBack)
        ivToggleNewPassword = findViewById(R.id.ivToggleNewPassword)
        ivToggleConfirmPassword = findViewById(R.id.ivToggleConfirmPassword)

        loadingDialog = Dialog(this)
        loadingDialog.setContentView(R.layout.dialog_loading)
        loadingDialog.setCancelable(false)

        btnBack.setOnClickListener {
            val intent = Intent(this@ResetPasswordActivity, RecoverPasswordActivity::class.java)
            startActivity(intent)
            finish()
        }

        ivToggleNewPassword.setOnClickListener {
            togglePasswordVisibility(etNewPassword, ivToggleNewPassword)
        }

        ivToggleConfirmPassword.setOnClickListener {
            togglePasswordVisibility(etConfirmPassword, ivToggleConfirmPassword)
        }

        btnChangePassword.setOnClickListener {
            val newPassword = etNewPassword.text.toString()
            val confirmPassword = etConfirmPassword.text.toString()
            if (newPassword.isNotEmpty() && confirmPassword.isNotEmpty()) {
                if (newPassword == confirmPassword) {
                    if (!isRequestInProgress) {
                        isRequestInProgress = true
                        progressBar.visibility = View.VISIBLE
                        loadingDialog.show()
                        changePassword(email, codigo, newPassword)
                    }
                } else {
                    Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun togglePasswordVisibility(editText: EditText, imageView: ImageView) {
        if (editText.transformationMethod is PasswordTransformationMethod) {
            editText.transformationMethod = HideReturnsTransformationMethod.getInstance()
            imageView.setImageResource(R.drawable.ic_eye_open)
        } else {
            editText.transformationMethod = PasswordTransformationMethod.getInstance()
            imageView.setImageResource(R.drawable.ic_eye_closed)
        }
        editText.setSelection(editText.text.length)
    }

    private fun changePassword(email: String, codigo: String, newPassword: String) {
        val json = JSONObject().apply {
            put("correo", email)
            put("codigo", codigo)
            put("nuevaContrasena", newPassword)
        }

        val body = RequestBody.create(
            "application/json; charset=utf-8".toMediaTypeOrNull(),
            json.toString()
        )

        val request = Request.Builder()
            .url("${ApiConfig.BASE_URL}/inspectores/cambiar-contrasena")
            .post(body)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    isRequestInProgress = false
                    progressBar.visibility = View.GONE
                    loadingDialog.dismiss()
                    Toast.makeText(this@ResetPasswordActivity, "Inspector no registrado", Toast.LENGTH_SHORT).show()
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
                            Toast.makeText(this@ResetPasswordActivity, "Contraseña cambiada con éxito", Toast.LENGTH_SHORT).show()
                            val intent = Intent(this@ResetPasswordActivity, LoginActivity::class.java)
                            startActivity(intent)
                            finish()
                        } else {
                            Toast.makeText(this@ResetPasswordActivity, "Código de recuperación inválido", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(this@ResetPasswordActivity, "Error en el servidor", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        })
    }
}
