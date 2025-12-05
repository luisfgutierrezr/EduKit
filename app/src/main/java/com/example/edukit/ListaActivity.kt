package com.example.edukit

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.ActivityOptionsCompat
import com.example.edukit.databinding.ActivityListaBinding
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.IOException

class ListaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListaBinding
    private lateinit var recognizer: TextRecognizer

    // Launcher para solicitar múltiples permisos (cámara y galería).
    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            val cameraGranted = permissions[Manifest.permission.CAMERA] ?: false
            val galleryGranted = permissions[galleryPermission] ?: false

            when {
                cameraGranted -> cameraLauncher.launch(null)
                galleryGranted -> galleryLauncher.launch("image/*")
                else -> Toast.makeText(this, "Permisos denegados", Toast.LENGTH_SHORT).show()
            }
        }

    // Permiso dinámico para la galería según la versión de Android.
    private val galleryPermission: String = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_IMAGES
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    // Launcher para tomar una foto con la cámara.
    private val cameraLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap: Bitmap? ->
            bitmap?.let {
                binding.ivLista.setImageBitmap(it)
                processImageText(InputImage.fromBitmap(it, 0))
            }
        }

    // Launcher para elegir una imagen desde la galería.
    private val galleryLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri?.let {
                binding.ivLista.setImageURI(it)
                try {
                    val image = InputImage.fromFilePath(baseContext, uri)
                    processImageText(image)
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

        setuUpTabBar()
        binding.bottomNavMenu.setItemSelected(R.id.bottom_nav_lista)

        binding.btnCargarImagen.setOnClickListener {
            showPhotoOptions()
        }
    }

    private fun showPhotoOptions() {
        val options = arrayOf("Take Photo", "Choose from Gallery")
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Load Photo")
            .setItems(options) { dialog, which ->
                when (which) {
                    0 -> requestPermissions(Manifest.permission.CAMERA)
                    1 -> requestPermissions(galleryPermission)
                }
                dialog.dismiss()
            }
            .show()
    }

    private fun requestPermissions(vararg permissions: String) {
        permissionLauncher.launch(permissions as Array<String>)
    }

    private fun processImageText(inputImage: InputImage) {
        recognizer.process(inputImage)
            .addOnSuccessListener { visionText ->
                binding.TVTextoReconocido.text = visionText.text
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error en el reconocimiento de texto: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun setuUpTabBar() {
        binding.bottomNavMenu.setOnItemSelectedListener {
            when (it) {
                R.id.bottom_nav_menu -> {
                    val i1 = Intent(this, ResumeActivity::class.java)
                    val options = ActivityOptionsCompat.makeCustomAnimation(
                        this,
                        R.anim.slide_in_left,
                        R.anim.slide_out_right
                    )
                    startActivity(i1, options.toBundle())
                    finish()
                }
                R.id.bottom_nav_subastas -> {
                    val i1 = Intent(this, SubastasActivity::class.java)
                    val options = ActivityOptionsCompat.makeCustomAnimation(
                        this,
                        R.anim.slide_in_left,
                        R.anim.slide_out_right
                    )
                    startActivity(i1, options.toBundle())
                    finish()
                }
            }
        }
    }
}
