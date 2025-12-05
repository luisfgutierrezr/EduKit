package com.example.edukit

import android.Manifest
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import com.example.edukit.items.GeneralThings.Companion.user
import androidx.core.app.ActivityOptionsCompat
import androidx.core.content.ContextCompat
import com.example.edukit.databinding.ActivityResumeBinding
import androidx.core.app.ActivityCompat
import android.widget.ImageView

class ResumeActivity : AppCompatActivity() {
    private lateinit var binding: ActivityResumeBinding

    // Definir permisos según la versión de Android
    private val galleryPermission = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_IMAGES
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    // Launcher para tomar foto con la cámara
    private val cameraLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap: Bitmap? ->
            bitmap?.let { binding.ivProfilePhoto.setImageBitmap(it) }
        }

    // Launcher para seleccionar imagen desde la galería
    private val galleryLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri?.let { binding.ivProfilePhoto.setImageURI(it) }
        }

    // Launcher para solicitar múltiples permisos
    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            when {
                permissions[Manifest.permission.CAMERA] == true -> cameraLauncher.launch(null)
                permissions[galleryPermission] == true -> galleryLauncher.launch("image/*")
                else -> Toast.makeText(this, "Permiso denegado.", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResumeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        setuUpTabBar()
        binding.bottomNavMenu.setItemSelected(R.id.bottom_nav_menu)

        binding.tvWelcome.text = getString(R.string.TV_HelloUser, user.fullname)
        binding.ivProfilePhoto.setOnClickListener { showPhotoOptions() }
        
        // Configurar click listeners para los tres boxes/botones
        setupBoxClickListeners()
        
        // Configurar click listeners para los iconos
        setupIconsClickListeners()
    }

    private fun setupIconsClickListeners() {
        // Acceder al include para poder acceder a sus vistas
        val iconsBar = binding.includeIconsBar.root
        
        // Icono de ajustes
        iconsBar.findViewById<ImageView>(R.id.iv_settings).setOnClickListener {
            val intent = Intent(this, ConfigActivity::class.java)
            startActivity(intent)
        }
        
        // Icono de usuario
        iconsBar.findViewById<ImageView>(R.id.iv_user).setOnClickListener {
            val intent = Intent(this, UserActivity::class.java)
            startActivity(intent)
        }
        
        // Icono de notificaciones
        iconsBar.findViewById<ImageView>(R.id.iv_notifications).setOnClickListener {
            val intent = Intent(this, NotificationActivity::class.java)
            startActivity(intent)
        }
    }

    private fun setupBoxClickListeners() {
        // Box 1: Solicitudes / Ofertas recibidas
        binding.boxSolicitudes.setOnClickListener {
            val intent = Intent(this, SolicitudesActivity::class.java)
            startActivity(intent)
        }

        // Box 2: Ofertas publicadas / Aceptadas
        binding.boxOfertas.setOnClickListener {
            val intent = Intent(this, OfertasActivity::class.java)
            startActivity(intent)
        }

        // Box 3: Pedido en camino / ver el mapa
        binding.boxPedido.setOnClickListener {
            val intent = Intent(this, MapActivity::class.java)
            startActivity(intent)
        }
    }

    private fun showPhotoOptions() {
        val options = arrayOf("Tomar foto", "Elegir de galería")
        AlertDialog.Builder(this)
            .setTitle("Cambiar foto de perfil")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> requestPermission(Manifest.permission.CAMERA)
                    1 -> requestPermission(galleryPermission)
                }
            }
            .show()
    }

    private fun requestPermission(permission: String) {
        if (ContextCompat.checkSelfPermission(this, permission) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            when (permission) {
                Manifest.permission.CAMERA -> cameraLauncher.launch(null)
                galleryPermission -> galleryLauncher.launch("image/*")
            }
        } else {
            permissionLauncher.launch(arrayOf(permission))
        }
    }

    private fun setuUpTabBar() {
        binding.bottomNavMenu.setOnItemSelectedListener {
            when (it) {
                R.id.bottom_nav_subastas -> {
                    val i1 = Intent(this, SubastasActivity::class.java)
                    val options = ActivityOptionsCompat.makeCustomAnimation(
                        this, R.anim.slide_in_right, R.anim.slide_out_left
                    )
                    startActivity(i1, options.toBundle())
                    finish()
                }
                R.id.bottom_nav_lista -> {
                    val i1 = Intent(this, ListaActivity::class.java)
                    val options = ActivityOptionsCompat.makeCustomAnimation(
                        this, R.anim.slide_in_right, R.anim.slide_out_left
                    )
                    startActivity(i1, options.toBundle())
                    finish()
                }
            }
        }
    }
}
