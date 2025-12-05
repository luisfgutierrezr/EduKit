package com.example.edukit

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.edukit.databinding.ActivityCrearSolictudBinding
import com.example.edukit.items.GeneralThings.Companion.user
import com.example.edukit.items.SolicitudItem
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class CrearSolictudActivity : AppCompatActivity() {
    lateinit var binding: ActivityCrearSolictudBinding
    private lateinit var database: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCrearSolictudBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = FirebaseDatabase.getInstance().getReference("Solicitudes")

        binding.btnCreateSolicitud.setOnClickListener{
            val tituloLibro = binding.etTitulolibro.text.toString().trim()
            val autorLibro = binding.etAutorlibro.text.toString().trim()
            val edicionLibro = binding.etEdicionlibro.text.toString().trim()
            val estadoLibro = binding.etEstadolibro.text.toString().trim()
            val solicitanteId = user.id

            if (tituloLibro.isNotEmpty() && autorLibro.isNotEmpty() && edicionLibro.isNotEmpty() && estadoLibro.isNotEmpty()) {
                val solicitudId = database.push().key ?: ""
                val solicitudData = SolicitudItem(
                    id = solicitudId,
                    tituloLibro = tituloLibro,
                    autorLibro = autorLibro,
                    edicionLibro = edicionLibro,
                    estadoLibro = estadoLibro,
                    solicitanteId = solicitanteId
                )

                database.child(solicitudId).setValue(solicitudData).addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Toast.makeText(this, "Solicitud creada con éxito", Toast.LENGTH_SHORT).show()
                        finish() // Return to the previous screen
                    } else {
                        Toast.makeText(this, "Error al crear la solicitud", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                Toast.makeText(this, "Por favor llena todos los campos", Toast.LENGTH_SHORT).show()
            }

            val i1 = Intent(this, SolicitudesActivity::class.java)
            startActivity(i1)
        }
    }
}