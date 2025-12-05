package com.example.edukit

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.edukit.adapters.configAdapter
import com.example.edukit.databinding.ActivityConfigBinding
import com.example.edukit.items.UserConfigItem

class ConfigActivity : AppCompatActivity() {

    private lateinit var binding: ActivityConfigBinding
    private lateinit var configItems: List<UserConfigItem>

    // Define the contacts permission constant.
    private val contactsPermission: String = Manifest.permission.READ_CONTACTS

    // Launcher for requesting contacts permission.
    private val contactsPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                Toast.makeText(this, "Permiso de Contactos concedido", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Permiso de Contactos denegado", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityConfigBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Create the configuration items.
        configItems = listOf(
            UserConfigItem(R.drawable.ic_user, "Contactos", "Permisos"),
            UserConfigItem(R.drawable.ic_notifications, "Modo Silencio", "Notificaciones"),
            UserConfigItem(R.drawable.ic_crown, "Licencias y más sobre la aplicación", "")
        )

        val adapter = configAdapter(this, configItems)
        binding.lvConfig.adapter = adapter

        // Click listener for configuration items.
        binding.lvConfig.setOnItemClickListener { _, _, position, _ ->
            val item = configItems[position]
            when (item.valor) { // 'valor' here contains the title, e.g. "Contactos", "Modo Silencio", etc.
                "Contactos" -> {
                    requestContactsPermission()
                }
                "Modo Silencio" -> {
                    showSilentModeDialog()
                }
                "Licencias y más sobre la aplicación" -> {
                    showLicensesDialog()
                }
            }
        }

        binding.btnInicio.setOnClickListener {
            startActivity(Intent(this, ResumeActivity::class.java))
        }

        binding.headerContainer.ivUser.setOnClickListener {
            startActivity(Intent(this, UserActivity::class.java))
        }

        binding.headerContainer.ivNotifications.setOnClickListener {
            startActivity(Intent(this, NotificationActivity::class.java))
        }
    }

    /**
     * Requests the READ_CONTACTS permission.
     */
    private fun requestContactsPermission() {
        if (ContextCompat.checkSelfPermission(this, contactsPermission)
            != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            if (ActivityCompat.shouldShowRequestPermissionRationale(this, contactsPermission)) {
                AlertDialog.Builder(this)
                    .setTitle("Permiso de Contactos")
                    .setMessage("Para acceder a tus contactos, otorga este permiso.")
                    .setPositiveButton("Aceptar") { dialog, _ ->
                        dialog.dismiss()
                        contactsPermissionLauncher.launch(contactsPermission)
                    }
                    .setNegativeButton("Cancelar") { dialog, _ ->
                        dialog.dismiss()
                    }
                    .show()
            } else {
                contactsPermissionLauncher.launch(contactsPermission)
            }
        } else {
            Toast.makeText(this, "El permiso de contactos ya está concedido.", Toast.LENGTH_SHORT)
                .show()
        }
    }

    /**
     * Displays an AlertDialog for Silent Mode.
     * If Notification Policy Access is not granted (required for Do Not Disturb management),
     * the dialog offers to send the user to the system settings.
     */
    private fun showSilentModeDialog() {
        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (!notificationManager.isNotificationPolicyAccessGranted) {
            AlertDialog.Builder(this)
                .setTitle("Permiso para Modo Silencio")
                .setMessage("Para activar el modo silencio, debes otorgar acceso para modificar el modo 'No molestar'. ¿Deseas configurarlo?")
                .setPositiveButton("Ir a configuración") { dialog, _ ->
                    dialog.dismiss()
                    val intent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
                    startActivity(intent)
                }
                .setNegativeButton("Cancelar") { dialog, _ ->
                    dialog.dismiss()
                }
                .show()
        } else {
            Toast.makeText(this, "El Modo Silencio ya está activado.", Toast.LENGTH_SHORT).show()
        }
    }


    /**
     * Displays an AlertDialog with the copyright message.
     */
    private fun showLicensesDialog() {
        AlertDialog.Builder(this)
            .setTitle("Licencias y más")
            .setMessage("©2025 Mapa Ruiz. All rights reserved")
            .setPositiveButton("Aceptar") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }
}
