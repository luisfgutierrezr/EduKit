package com.example.edukit

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.edukit.adapters.configAdapter
import com.example.edukit.databinding.ActivityUserBinding
import com.example.edukit.items.GeneralThings.Companion.user
import com.example.edukit.items.UserConfigItem
import com.google.firebase.database.FirebaseDatabase

class UserActivity : AppCompatActivity() {

    lateinit var binding: ActivityUserBinding
    // Usamos una lista mutable para que podamos actualizar el valor y refrescar la vista
    lateinit var configItems: MutableList<UserConfigItem>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Se crea la lista de items de configuración basados en el objeto user
        configItems = mutableListOf(
            UserConfigItem(R.drawable.ic_user, user.fullname ?: "Desconocido", "Usuario"),
            UserConfigItem(R.drawable.ic_mail, user.email, "Correo"),
            UserConfigItem(R.drawable.ic_menu_lista, user.phone ?: "Desconocido", "Teléfono"),
            UserConfigItem(R.drawable.ic_menu_home, user.address ?: "Desconocida", "Dirección")
        )

        val adapter = configAdapter(this, configItems)
        binding.lvConfig.adapter = adapter

        // Al hacer click en un item, mostramos el diálogo para actualizar ese campo
        binding.lvConfig.setOnItemClickListener { _, _, position, _ ->
            val selectedItem = configItems[position]
            showUpdateDialog(selectedItem, adapter, position)
        }

        binding.btnInicio.setOnClickListener {
            startActivity(Intent(this, ResumeActivity::class.java))
        }

        binding.btnCerrar.setOnClickListener {
            mostrarPopUp()
        }

        binding.btnEliminar.setOnClickListener {
            confirmDeleteAccount()
        }

        binding.headerContainer.ivSettings.setOnClickListener {
            startActivity(Intent(this, ConfigActivity::class.java))
        }

        binding.headerContainer.ivNotifications.setOnClickListener {
            startActivity(Intent(this, NotificationActivity::class.java))
        }
    }

    /**
     * Muestra un AlertDialog con un EditText para actualizar el valor del item.
     * Se determina, según el 'label' del item, qué campo del nodo del usuario actualizar en Firebase.
     */
    private fun showUpdateDialog(item: UserConfigItem, adapter: configAdapter, position: Int) {
        // Determinamos el nombre del campo en Firebase según el label del item.
        // Asumimos que:
        // "Usuario" corresponde a "fullname"
        // "Correo" a "email"
        // "Teléfono" a "phone"
        // "Dirección" a "address"
        val field = when (item.tipo) {
            "Usuario" -> "fullname"
            "Correo" -> "email"
            "Teléfono" -> "phone"
            "Dirección" -> "address"
            else -> ""
        }
        if (field.isEmpty()) return

        val builder = AlertDialog.Builder(this)
        builder.setTitle("Actualizar ${item.tipo}")

        // Creamos un EditText y pre-cargamos el valor actual del item.
        val input = EditText(this)
        input.setText(item.valor)
        input.hint = "Ingrese nuevo ${item.tipo}"
        builder.setView(input)

        builder.setPositiveButton("Actualizar") { dialog, _ ->
            val newValue = input.text.toString().trim()
            if (newValue.isNotEmpty()) {
                // Referencia al nodo del usuario en Firebase Realtime Database
                val userRef = FirebaseDatabase.getInstance()
                    .getReference("Users")
                    .child(user.id)
                userRef.child(field).setValue(newValue)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            Toast.makeText(this, "${item.tipo} actualizado", Toast.LENGTH_SHORT).show()
                            // Actualizamos el objeto local user según el campo
                            when (field) {
                                "fullname" -> user.fullname = newValue
                                "email" -> user.email = newValue
                                "phone" -> user.phone = newValue
                                "address" -> user.address = newValue
                            }
                            // Actualizamos el item de la lista y refrescamos el adapter
                            configItems[position] = item.copy(valor = newValue)
                            adapter.notifyDataSetChanged()
                        } else {
                            Toast.makeText(this, "Error al actualizar ${item.tipo}", Toast.LENGTH_SHORT).show()
                        }
                    }
            } else {
                Toast.makeText(this, "El valor no puede estar vacío", Toast.LENGTH_SHORT).show()
            }
            dialog.dismiss()
        }
        builder.setNegativeButton("Cancelar") { dialog, _ ->
            dialog.dismiss()
        }
        builder.show()
    }

    fun mostrarPopUp() {
        val options = arrayOf("Confirmar", "Cancelar")
        AlertDialog.Builder(this)
            .setTitle("Seguro desea cerrar sesión?")
            .setItems(options) { dialog, which ->
                when (which) {
                    0 -> {
                        dialog.dismiss()
                        startActivity(Intent(this, LoginActivity::class.java))
                        finish()
                    }
                    1 -> {
                        dialog.dismiss()
                    }
                }
            }
            .show()
    }

    /**
     * Shows a confirmation AlertDialog to verify if the user really wants to delete their account.
     * If confirmed, the account is removed from the Firebase Realtime Database.
     */
    private fun confirmDeleteAccount() {
        AlertDialog.Builder(this)
            .setTitle("Eliminar cuenta")
            .setMessage("¿Seguro que desea eliminar su cuenta? Esta acción es irreversible.")
            .setPositiveButton("Sí") { dialog, _ ->
                dialog.dismiss()
                deleteAccount()
            }
            .setNegativeButton("No") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    /**
     * Deletes the user's account from the Firebase Realtime Database.
     * On success, navigates back to the LoginActivity.
     */
    private fun deleteAccount() {
        val userRef = FirebaseDatabase.getInstance()
            .getReference("Users")
            .child(user.id)
        userRef.removeValue().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Toast.makeText(this, "Cuenta eliminada correctamente.", Toast.LENGTH_SHORT).show()
                // Optionally, sign out from FirebaseAuth here if needed.
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            } else {
                Toast.makeText(this, "Error al eliminar la cuenta.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
