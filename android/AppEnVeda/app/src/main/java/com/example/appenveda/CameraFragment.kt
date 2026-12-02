package com.example.appenveda

import android.app.Activity
import android.app.ProgressDialog
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.lifecycle.LifecycleOwner
import com.bumptech.glide.Glide
import com.example.appenveda.adapters.ImageAdapter
import com.example.appenveda.databinding.FragmentCameraBinding
import com.google.common.util.concurrent.ListenableFuture
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class CameraFragment : Fragment() {
    private val GALLERY_REQUEST_CODE = 101
    private lateinit var cameraExecutor: ExecutorService
    private var _binding: FragmentCameraBinding? = null
    private val binding get() = _binding!!
    private val client = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.MINUTES)
        .writeTimeout(5, TimeUnit.MINUTES)
        .readTimeout(5, TimeUnit.MINUTES)
        .build()
    private lateinit var embarcacionAdapter: EmbarcacionAdapter
    private var cameraProvider: ProcessCameraProvider? = null
    private lateinit var imageCapture: ImageCapture
    private lateinit var preview: Preview
    private lateinit var cameraSelector: CameraSelector
    private val capturedImages = mutableListOf<Uri>()
    private lateinit var imageAdapter: ImageAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCameraBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        cameraExecutor = Executors.newSingleThreadExecutor()
        imageAdapter = ImageAdapter(capturedImages) { uri ->
            capturedImages.remove(uri)
            imageAdapter.notifyDataSetChanged()
        }

        binding.recyclerViewImages.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = imageAdapter
        }

        showInitialInspectionDialog() // Mostrar diálogo inicial al abrir la cámara

        binding.captureButton.setOnClickListener {
            takePhoto()
        }

        binding.selectFromGalleryButton.setOnClickListener {
            selectFromGallery()
        }

        binding.submitButton.setOnClickListener {
            submitPhotos()
        }
    }

    private fun startCamera() {
        val cameraProviderFuture: ListenableFuture<ProcessCameraProvider> = ProcessCameraProvider.getInstance(requireContext())

        cameraProviderFuture.addListener(Runnable {
            cameraProvider = cameraProviderFuture.get()

            preview = Preview.Builder()
                .build()
                .also {
                    it.setSurfaceProvider(binding.viewFinder.surfaceProvider)
                }

            imageCapture = ImageCapture.Builder()
                .build()

            cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            try {
                cameraProvider?.unbindAll()
                cameraProvider?.bindToLifecycle(
                    this as LifecycleOwner, cameraSelector, preview, imageCapture)
            } catch(exc: Exception) {
                Toast.makeText(context, "Error al iniciar la cámara", Toast.LENGTH_SHORT).show()
            }

        }, ContextCompat.getMainExecutor(requireContext()))
    }

    private fun takePhoto() {
        val context = context ?: return

        if (capturedImages.size >= 5) {
            Toast.makeText(context, "No se pueden capturar más de 5 fotos por pesca.", Toast.LENGTH_SHORT).show()
            return
        }

        val photoFile = File(
            context.externalCacheDir,
            "${System.currentTimeMillis()}.jpg"
        )

        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

        imageCapture.takePicture(
            outputOptions, ContextCompat.getMainExecutor(context), object : ImageCapture.OnImageSavedCallback {
                override fun onError(exc: ImageCaptureException) {
                    activity?.runOnUiThread {
                        context?.let {
                            Toast.makeText(it, "Error al capturar la foto: ${exc.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }

                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    val savedUri = Uri.fromFile(photoFile)
                    capturedImages.add(savedUri)
                    activity?.runOnUiThread {
                        context?.let {
                            imageAdapter.notifyDataSetChanged()
                            Toast.makeText(it, "Foto capturada: $savedUri", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        )
    }

    private fun selectFromGallery() {
        if (capturedImages.size >= 5) {
            Toast.makeText(context, "No se pueden capturar más de 5 fotos por pesca.", Toast.LENGTH_SHORT).show()
            return
        }

        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
        startActivityForResult(intent, GALLERY_REQUEST_CODE)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == GALLERY_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            data?.let {
                if (it.clipData != null) {
                    for (i in 0 until it.clipData!!.itemCount) {
                        if (capturedImages.size >= 5) {
                            Toast.makeText(context, "No se pueden capturar más de 5 fotos por pesca.", Toast.LENGTH_SHORT).show()
                            break
                        }
                        val imageUri = it.clipData!!.getItemAt(i).uri
                        capturedImages.add(imageUri)
                    }
                } else if (it.data != null) {
                    if (capturedImages.size < 5) {
                        val imageUri = it.data!!
                        capturedImages.add(imageUri)
                    } else {
                        Toast.makeText(context, "No se pueden capturar más de 5 fotos por pesca.", Toast.LENGTH_SHORT).show()
                    }
                }
                imageAdapter.notifyDataSetChanged()
                Toast.makeText(context, "Imágenes seleccionadas", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun submitPhotos() {
        val progressDialog = ProgressDialog(requireContext())
        progressDialog.setMessage("Cargando...")
        progressDialog.setCancelable(false)
        progressDialog.show()

        val sharedPreferences = activity?.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val pescaId = sharedPreferences?.getLong("idPesca", 0L) ?: 0L
        val inspeccionId = sharedPreferences?.getLong("idInspeccion", 0L) ?: 0L
        val token = sharedPreferences?.getString("token", "") ?: ""

        val requestBody = MultipartBody.Builder().setType(MultipartBody.FORM)
            .addFormDataPart("pescaId", pescaId.toString())
            .addFormDataPart("inspeccionId", inspeccionId.toString())

        capturedImages.forEachIndexed { index, uri ->
            val file = getFileFromUri(requireContext(), uri)
            if (file.exists()) {
                val fileBody = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
                requestBody.addFormDataPart("files", file.name, fileBody)
            } else {
                Toast.makeText(context, "El archivo no existe: ${file.absolutePath}", Toast.LENGTH_SHORT).show()
            }
        }

        val request = Request.Builder()
            .url("${ApiConfig.BASE_URL}/pescas/subir")
            .addHeader("Authorization", "Bearer $token")
            .post(requestBody.build())
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                progressDialog.dismiss()
                e.printStackTrace()
                activity?.runOnUiThread {
                    Toast.makeText(context, "Error al enviar las fotos: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                progressDialog.dismiss()
                if (response.isSuccessful) {
                    val responseBody = response.body?.string()
                    val jsonResponse = JSONObject(responseBody)
                    val result = jsonResponse.optBoolean("result", false)
                    val species = jsonResponse.optString("species")
                    val count = jsonResponse.optInt("count")
                    val fotoUrl = jsonResponse.optString("foto_url")

                    activity?.runOnUiThread {
                        showResultDialog(result, species, count, fotoUrl)
                        capturedImages.clear() // Limpiar las imágenes capturadas
                        imageAdapter.notifyDataSetChanged()
                        Toast.makeText(context, "Fotos enviadas con éxito", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    activity?.runOnUiThread {
                        Toast.makeText(context, "Error al enviar las fotos: ${response.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        })
    }

    private fun showResultDialog(result: Boolean, species: String, count: Int, fotoUrl: String) {
        val modalView = LayoutInflater.from(context).inflate(R.layout.modal_result, null)
        val alertTextView = modalView.findViewById<TextView>(R.id.alertTextView)
        val speciesTextView = modalView.findViewById<TextView>(R.id.speciesTextView)
        val countTextView = modalView.findViewById<TextView>(R.id.countTextView)
        val imageView = modalView.findViewById<ImageView>(R.id.imageView)
        val btnAccept = modalView.findViewById<TextView>(R.id.btnAccept)

        if (result) {
            alertTextView.text = "ALERTA"
            alertTextView.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.holo_red_dark))
            speciesTextView.text = "Especie: $species"
            countTextView.text = "Cantidad: $count"
            Glide.with(this).load(fotoUrl).into(imageView)

            // Mostrar las vistas
            imageView.visibility = View.VISIBLE
            speciesTextView.visibility = View.VISIBLE
            countTextView.visibility = View.VISIBLE
        } else {
            alertTextView.text = "SIN INFRACCIONES"
            alertTextView.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.holo_blue_dark))
            imageView.visibility = View.GONE
            speciesTextView.visibility = View.GONE
            countTextView.visibility = View.GONE
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setView(modalView)
            .setCancelable(false) // Para evitar que se cierre accidentalmente
            .create()

        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        btnAccept.setOnClickListener {
            dialog.dismiss()
            showInspectAnotherPescaDialog() // Preguntar si desea inspeccionar otra pesca
        }

        dialog.show()
    }

    private fun showInspectAnotherPescaDialog() {
        val modalView = LayoutInflater.from(context).inflate(R.layout.modal_inspect_another_pesca, null)
        val dialog = AlertDialog.Builder(requireContext())
            .setView(modalView)
            .setCancelable(false) // Para evitar que se cierre accidentalmente
            .create()

        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        modalView.findViewById<TextView>(R.id.btnYes).setOnClickListener {
            dialog.dismiss()
            showPesoModal() // Mostrar el modal para ingresar el peso de la nueva pesca
        }

        modalView.findViewById<TextView>(R.id.btnNo).setOnClickListener {
            dialog.dismiss()
            showInitialInspectionDialog() // Volver al modal inicial de inspección
        }

        dialog.show()
    }


    private fun showInitialInspectionDialog() {
        val modalView = LayoutInflater.from(context).inflate(R.layout.modal_initial_inspection, null)
        val dialog = AlertDialog.Builder(requireContext())
            .setView(modalView)
            .setCancelable(false) // Para evitar que se cierre accidentalmente
            .create()

        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        modalView.findViewById<TextView>(R.id.btnYes).setOnClickListener {
            dialog.dismiss()
            fetchEmbarcaciones() // Mostrar el modal de selección de embarcación
        }

        modalView.findViewById<TextView>(R.id.btnNo).setOnClickListener {
            dialog.dismiss()
            (activity as MainTabsActivity).selectHomeTab() // Simular tab al HomeFragment
        }

        dialog.show()
    }


    private fun showPesoModal() {
        val modalView = LayoutInflater.from(context).inflate(R.layout.modal_peso, null)
        val etPeso = modalView.findViewById<EditText>(R.id.etPeso)
        val sharedPreferences = activity?.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val inspeccionId = sharedPreferences?.getLong("idInspeccion", 0L) ?: 0L
        val token = sharedPreferences?.getString("token", "") ?: ""
        val dialog = AlertDialog.Builder(requireContext())
            .setView(modalView)
            .setCancelable(false) // Para evitar que se cierre accidentalmente
            .create()

        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        modalView.findViewById<TextView>(R.id.btnAccept).setOnClickListener {
            val peso = etPeso.text.toString().toDouble()

            val json = JSONObject().apply {
                put("inspeccionId", inspeccionId)
                put("peso", peso)
                put("veda", null)
                put("activo", 1)
            }

            val body = RequestBody.create(
                "application/json; charset=utf-8".toMediaTypeOrNull(),
                json.toString()
            )

            val request = Request.Builder()
                .url("${ApiConfig.BASE_URL}/pescas")
                .addHeader("Authorization", "Bearer $token")
                .post(body)
                .build()

            client.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    e.printStackTrace()
                }

                override fun onResponse(call: Call, response: Response) {
                    val responseData = response.body?.string()
                    val jsonResponse = JSONObject(responseData)
                    val idPesca = jsonResponse.getLong("id")

                    sharedPreferences?.edit()?.putLong("idPesca", idPesca)?.apply()

                    activity?.runOnUiThread {
                        Toast.makeText(context, "Pesca registrada", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                        startCamera() // Restart the camera
                    }
                }
            })
        }

        modalView.findViewById<TextView>(R.id.btnCancel).setOnClickListener {
            dialog.dismiss()
            startCamera()
        }

        dialog.show()
    }

    private fun getFileFromUri(context: Context, uri: Uri): File {
        val isContentUri = uri.scheme == "content"
        val isFileUri = uri.scheme == "file"

        return when {
            isContentUri -> {
                val filePathColumn = arrayOf(MediaStore.Images.Media.DATA)
                val cursor: Cursor? = context.contentResolver.query(uri, filePathColumn, null, null, null)
                cursor?.use {
                    if (it.moveToFirst()) {
                        val columnIndex = it.getColumnIndex(filePathColumn[0])
                        val filePath = it.getString(columnIndex)
                        return File(filePath)
                    }
                }
                createTempFileFromUri(context, uri)
            }
            isFileUri -> {
                File(uri.path)
            }
            else -> {
                throw IllegalArgumentException("Invalid URI: $uri")
            }
        }
    }

    fun createTempFileFromUri(context: Context, uri: Uri): File {
        val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
        val tempFile = File(context.cacheDir, "temp_file_${System.currentTimeMillis()}.jpg")
        tempFile.createNewFile()
        val outputStream: OutputStream = FileOutputStream(tempFile)
        inputStream?.use { input ->
            outputStream.use { output ->
                val buffer = ByteArray(4 * 1024)
                var read: Int
                while (input.read(buffer).also { read = it } != -1) {
                    output.write(buffer, 0, read)
                    output.flush()
                }
            }
        }
        return tempFile
    }

    private fun stopCamera() {
        cameraProvider?.unbindAll()
    }

    private fun fetchEmbarcaciones() {
        val sharedPreferences = activity?.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = sharedPreferences?.getString("token", "") ?: ""
        val inspectorId = sharedPreferences?.getLong("inspector_id", 0L) ?: 0L

        val url = "${ApiConfig.BASE_URL}/embarcaciones/informacion/inspector/$inspectorId"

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
                println("DEBUG JSON EMBARCACIONES => $responseData")
                val json = JSONArray(responseData)
                val embarcaciones = mutableListOf<Embarcacion>()

                for (i in 0 until json.length()) {
                    val item = json.getJSONObject(i)
                    val embarcacion = Embarcacion(
                        idEmbarcacion = item.getLong("idEmbarcacion"),
                        nombre = item.getString("nombre"),
                        matricula = item.getString("matricula"),
                        urlFoto = item.getString("urlFoto")
                    )
                    embarcaciones.add(embarcacion)
                }

                activity?.runOnUiThread {
                    if (isAdded && isVisible && userVisibleHint) {
                        showEmbarcacionesModal(embarcaciones)
                    }
                }
            }
        })
    }

    private fun showEmbarcacionesModal(embarcaciones: List<Embarcacion>) {
        stopCamera()
        val modalView = LayoutInflater.from(context).inflate(R.layout.dialog_embarcaciones, null)
        val recyclerView = modalView.findViewById<RecyclerView>(R.id.rvEmbarcaciones)
        recyclerView.layoutManager = LinearLayoutManager(context)
        embarcacionAdapter = EmbarcacionAdapter(embarcaciones) { embarcacion ->
            val sharedPreferences = activity?.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
            sharedPreferences?.edit()?.putLong("selected_embarcacion_id", embarcacion.idEmbarcacion)?.apply()
        }
        recyclerView.adapter = embarcacionAdapter

        val dialog = AlertDialog.Builder(requireContext())
            .setView(modalView)
            .setCancelable(false) // Para evitar que se cierre accidentalmente
            .create()

        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        modalView.findViewById<TextView>(R.id.btnAceptar).setOnClickListener {
            dialog.dismiss()
            showUbicacionPesoModal()
        }

        dialog.show()
    }

    private fun showUbicacionPesoModal() {
        val modalView = LayoutInflater.from(context).inflate(R.layout.modal_ubicacion_peso, null)
        val etUbicacion = modalView.findViewById<EditText>(R.id.etUbicacion)
        val etPeso = modalView.findViewById<EditText>(R.id.etPeso)
        val sharedPreferences = activity?.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val inspectorId = sharedPreferences?.getLong("inspector_id", 0L) ?: 0L
        val embarcacionId = sharedPreferences?.getLong("selected_embarcacion_id", 0L) ?: 0L
        val token = sharedPreferences?.getString("token", "") ?: ""
        val dialog = AlertDialog.Builder(requireContext())
            .setView(modalView)
            .setCancelable(false) // Para evitar que se cierre accidentalmente
            .create()

        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        modalView.findViewById<TextView>(R.id.btnAccept).setOnClickListener {
            val ubicacion = etUbicacion.text.toString()
            val peso = etPeso.text.toString().toDouble()

            val json = JSONObject().apply {
                put("idEmbarcacion", embarcacionId)
                put("idInspector", inspectorId)
                put("ubicacion", ubicacion)
                put("pesoPesca", peso)
            }

            val body = RequestBody.create(
                "application/json; charset=utf-8".toMediaTypeOrNull(),
                json.toString()
            )

            val request = Request.Builder()
                .url("${ApiConfig.BASE_URL}/inspecciones/registrar")
                .addHeader("Authorization", "Bearer $token")
                .post(body)
                .build()

            client.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    e.printStackTrace()
                }

                override fun onResponse(call: Call, response: Response) {
                    val responseData = response.body?.string()
                    val jsonResponse = JSONObject(responseData)
                    val idInspeccion = jsonResponse.getLong("idInspeccion")
                    val idPesca = jsonResponse.getLong("idPesca")

                    sharedPreferences?.edit()?.putLong("idInspeccion", idInspeccion)?.apply()
                    sharedPreferences?.edit()?.putLong("idPesca", idPesca)?.apply()

                    activity?.runOnUiThread {
                        Toast.makeText(context, "Inspección registrada", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                        startCamera() // Restart the camera
                    }
                }
            })
        }

        modalView.findViewById<TextView>(R.id.btnCancel).setOnClickListener {
            dialog.dismiss()
            startCamera()
        }

        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }
}
