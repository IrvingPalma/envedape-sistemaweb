package com.example.appenveda.adapters

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.example.appenveda.R
import java.io.File

class ImageAdapter(private val images: MutableList<Uri>, private val onDeleteClick: (Uri) -> Unit) : RecyclerView.Adapter<ImageAdapter.ImageViewHolder>() {

    inner class ImageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageView: ImageView = itemView.findViewById(R.id.imageView)
        val deleteButton: ImageButton = itemView.findViewById(R.id.deleteButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_image, parent, false)
        return ImageViewHolder(view)
    }

    override fun onBindViewHolder(holder: ImageViewHolder, position: Int) {
        val imageUri = images[position]
        Log.d("ImageAdapter", "Loading image URI: $imageUri") // Log para verificar la URI
        Glide.with(holder.itemView.context).load(imageUri).into(holder.imageView)

        holder.imageView.setOnClickListener {
            Log.d("ImageAdapter", "Image clicked: $imageUri") // Log para verificar el clic
            showImageDialog(holder.itemView.context, imageUri)
        }

        holder.deleteButton.setOnClickListener {
            onDeleteClick(imageUri)
        }
    }

    override fun getItemCount(): Int = images.size

    private fun showImageDialog(context: Context, imageUri: Uri) {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_image_preview, null)
        val imageView = dialogView.findViewById<ImageView>(R.id.imageViewPreview)

        Log.d("ImageAdapter", "Dialog view created, image URI: $imageUri") // Log adicional

        // Verificar si el archivo existe
        val file = File(imageUri.path)
        if (file.exists()) {
            Log.d("ImageAdapter", "File exists: ${file.absolutePath}")
        } else {
            Log.e("ImageAdapter", "File does not exist: ${file.absolutePath}")
        }

        // Simplificar la carga de la imagen
        Glide.with(context)
            .load(imageUri)
            .into(imageView)

        val dialog = AlertDialog.Builder(context)
            .setView(dialogView)
            .create()

        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.setCancelable(true)
        dialog.setCanceledOnTouchOutside(true) // Habilitar cierre al tocar fuera del diálogo

        dialog.show()
        Log.d("ImageAdapter", "Dialog shown") // Log adicional
    }




}
