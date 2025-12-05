package com.example.edukit

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.edukit.databinding.ActivityCrearOfertaBinding
import com.example.edukit.items.GeneralThings.Companion.user
import com.example.edukit.items.OfertaItem
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class CrearOfertaActivity : AppCompatActivity() {

    lateinit var binding: ActivityCrearOfertaBinding
    private lateinit var database: DatabaseReference

    // Define the gallery permission based on Android version.
    private val galleryPermission: String
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            Manifest.permission.READ_MEDIA_IMAGES
        else
            Manifest.permission.READ_EXTERNAL_STORAGE

    // Launcher for requesting gallery permission.
    private val galleryPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                Toast.makeText(this, "Permiso de galería concedido", Toast.LENGTH_SHORT).show()
                // Add functionality here to open the gallery or handle the image selection
                openGallery()
            } else {
                Toast.makeText(this, "Permiso de galería denegado", Toast.LENGTH_SHORT).show()
            }
        }

    // Launcher for choosing an image from the gallery.
    private val galleryLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri?.let {
                // Handle the chosen image URI
                Toast.makeText(this, "Imagen seleccionada: $uri", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCrearOfertaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = FirebaseDatabase.getInstance().getReference("Ofertas")

        binding.btnCreateOferta.setOnClickListener{
            val solicitudID = intent.getStringExtra("idSolicitud")
            val precioLibro = binding.etPrecio.text.toString().toDoubleOrNull()
            val ofertanteID = user.id

            if(precioLibro != null && solicitudID!!.isNotEmpty() && ofertanteID.isNotEmpty()) {
                val ofertaID = database.push().key ?: ""
                val ofertaItem = OfertaItem(
                    id = ofertaID,
                    solicitudId = solicitudID,
                    precioLibro = precioLibro,
                    ofertanteId = ofertanteID
                )

                database.child(ofertaID).setValue(ofertaItem).addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Toast.makeText(this, "Oferta creada con éxito", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this, "Error al crear la oferta", Toast.LENGTH_SHORT).show()
                    }
                }
            }else {
                Toast.makeText(this, "Por favor llena todos los campos", Toast.LENGTH_SHORT).show()
            }

            val i = Intent(this, SubastasActivity::class.java)
            startActivity(i)
        }

        binding.btnAdjuntar.setOnClickListener{
            requestGalleryPermission()
        }
    }
    /**
     * Requests the gallery permission.
     */
    private fun requestGalleryPermission() {
        if (ContextCompat.checkSelfPermission(this, galleryPermission)
            != PackageManager.PERMISSION_GRANTED
        ) {
            if (ActivityCompat.shouldShowRequestPermissionRationale(this, galleryPermission)) {
                AlertDialog.Builder(this)
                    .setTitle("Permiso de galería")
                    .setMessage("Para acceder a tus fotos, otorga este permiso.")
                    .setPositiveButton("Aceptar") { dialog, _ ->
                        dialog.dismiss()
                        galleryPermissionLauncher.launch(galleryPermission)
                    }
                    .setNegativeButton("Cancelar") { dialog, _ ->
                        dialog.dismiss()
                    }
                    .show()
            } else {
                galleryPermissionLauncher.launch(galleryPermission)
            }
        } else {
            Toast.makeText(this, "El permiso de galería ya está concedido.", Toast.LENGTH_SHORT).show()
            // Directly open the gallery if permission is already granted
            openGallery()
        }
    }

    /**
     * Opens the gallery to select an image.
     */
    private fun openGallery() {
        galleryLauncher.launch("image/*")
    }
}