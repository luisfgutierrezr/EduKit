package com.example.edukit

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.edukit.adapters.notifAdapter
import com.example.edukit.databinding.ActivityNotificationBinding
import com.example.edukit.items.NotificationItem

class NotificationActivity : AppCompatActivity() {

    lateinit var binding: ActivityNotificationBinding

    // Define the notification permission. For Android 13 and up, we need POST_NOTIFICATIONS.
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private val notificationPermission: String = Manifest.permission.POST_NOTIFICATIONS

    // Launcher for requesting notification permission.
    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                Toast.makeText(this, "Permission for notifications granted", Toast.LENGTH_SHORT)
                    .show()
            } else {
                Toast.makeText(this, "Permission for notifications denied", Toast.LENGTH_SHORT)
                    .show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNotificationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Check for notification permission if the device is on API 33+.
        checkNotificationPermission()

        val notificaciones = listOf(
            NotificationItem(
                R.drawable.ic_clock,
                "Quedan menos de 24 horas para que finalice tu solicitud!"
            ),
            NotificationItem(
                R.drawable.ic_cancel,
                "Han rechazado tu oferta del libro: Calculo varias variables"
            ),
            NotificationItem(
                R.drawable.ic_menu_subastas,
                "Ojo! Alguien ha creado una oferta con un precio más bajo"
            ),
            NotificationItem(
                R.drawable.ic_check,
                "Han aceptado tu oferta del libro: Persona normal"
            )
        )

        // Configure the adapter and assign it to the ListView
        val adapter = notifAdapter(this, notificaciones)
        binding.lvNotifications.adapter = adapter

        binding.btnInicio.setOnClickListener {
            startActivity(Intent(this, ResumeActivity::class.java))
        }

        binding.headerContainer.ivUser.setOnClickListener {
            startActivity(Intent(this, UserActivity::class.java))
        }

        binding.headerContainer.ivSettings.setOnClickListener {
            startActivity(Intent(this, ConfigActivity::class.java))
        }
    }

    /**
     * Checks if notification permission is granted. If not and if running on API 33 or higher,
     * displays an AlertDialog to request the permission.
     */
    private fun checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    notificationPermission
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                AlertDialog.Builder(this)
                    .setTitle("Permiso de notificaciones")
                    .setMessage("Para enviarte notificaciones necesitamos que aceptes este permiso.")
                    .setPositiveButton("Aceptar") { dialog, _ ->
                        dialog.dismiss()
                        notificationPermissionLauncher.launch(notificationPermission)
                    }
                    .setNegativeButton("Cancelar") { dialog, _ ->
                        dialog.dismiss()
                    }
                    .show()
            }
        }
    }
}
