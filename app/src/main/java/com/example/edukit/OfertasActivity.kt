package com.example.edukit

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.edukit.adapters.miOfertasAdapter
import com.example.edukit.databinding.ActivityOfertasBinding
import com.example.edukit.items.OfertaItem
import com.example.edukit.items.GeneralThings
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class OfertasActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOfertasBinding
    private lateinit var database: DatabaseReference
    private val misOfertas = mutableListOf<OfertaItem>()
    private lateinit var adapter: miOfertasAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOfertasBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Reference the "Ofertas" node
        database = FirebaseDatabase.getInstance().getReference("Ofertas")
        adapter = miOfertasAdapter(this, misOfertas)
        binding.lvOfertas.adapter = adapter

        fetchMisOfertas()
    }

    private fun fetchMisOfertas() {
        val currentUserId = GeneralThings.user.id
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                misOfertas.clear()
                for (dataSnapshot in snapshot.children) {
                    val oferta = dataSnapshot.getValue(OfertaItem::class.java)
                    // Only add the ofertas if it does belong to the current user
                    if (oferta != null && oferta.ofertanteId == currentUserId) {
                        misOfertas.add(oferta)
                    }
                }
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@OfertasActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
