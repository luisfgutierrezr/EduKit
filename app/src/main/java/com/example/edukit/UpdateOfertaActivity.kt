package com.example.edukit

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.edukit.databinding.ActivityUpdateOfertaBinding
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class UpdateOfertaActivity : AppCompatActivity() {

    lateinit var binding : ActivityUpdateOfertaBinding
    private lateinit var database: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUpdateOfertaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val id = intent.getStringExtra("IdOferta")

        binding.btnUpdateOferta.setOnClickListener{
            val precionuevo = binding.etPrecio.text.toString().toDouble()
            database = FirebaseDatabase.getInstance().getReference("Ofertas")
            val oferta = mapOf<String, Any>("precioLibro" to precionuevo)
            if (id != null) {
                database.child(id).updateChildren(oferta).addOnSuccessListener {
                    Toast.makeText(this, "Oferta actualizada", Toast.LENGTH_SHORT).show()
                    finish()
                }.addOnFailureListener{
                    Toast.makeText(this, "Error al actualizar", Toast.LENGTH_SHORT).show()
                }
            }
        }

    }
}