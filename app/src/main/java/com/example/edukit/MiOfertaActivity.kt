package com.example.edukit

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.edukit.adapters.miSolicitudOfertaAdapter
import com.example.edukit.databinding.ActivityMiOfertaBinding
import com.example.edukit.items.OfertaItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MiOfertaActivity : AppCompatActivity() {

    lateinit var binding : ActivityMiOfertaBinding
    private lateinit var database: DatabaseReference
    private val ofertas = mutableListOf<OfertaItem>()
    private lateinit var adapter: miSolicitudOfertaAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMiOfertaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = FirebaseDatabase.getInstance().getReference("Ofertas")
        val bundle = intent.extras

        binding.miOferta.tvTituloLibro.text = bundle!!.getString("Titulo")
        binding.miOferta.tvAutor.text = bundle.getString("Autor")
        binding.miOferta.tvEdicion.text = bundle.getString("Edicion")
        binding.miOferta.tvEstado.text = bundle.getString("Estado")
        binding.miOferta.tvPrecio.text = bundle.getString("Precio")

        val idOferta = bundle.getString("Oferta")
        binding.miOferta.btnEdit.setOnClickListener{
            var i = Intent(this, UpdateOfertaActivity::class.java)
            i.putExtra("IdOferta", idOferta)
            startActivity(i)
        }

        binding.miOferta.btnDelete.setOnClickListener{
            database.child(idOferta!!).removeValue().addOnSuccessListener {
                Toast.makeText(this, "Oferta eliminada", Toast.LENGTH_SHORT).show()
                finish()
            }.addOnFailureListener {
                Toast.makeText(this, "Error eliminando", Toast.LENGTH_SHORT).show()
            }
        }

        adapter = miSolicitudOfertaAdapter(this, ofertas)
        binding.lvCompetidores.adapter = adapter

        val id = bundle.getString("Solicitud")
        if (id != null) {
            fetchOfertas(id)
        }


    }

    private fun fetchOfertas(solicitudId: String) {
        val currentUserId = FirebaseAuth.getInstance().currentUser?.uid
        val query = database.orderByChild("solicitudId").equalTo(solicitudId)

        query.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                ofertas.clear()
                for (dataSnapshot in snapshot.children) {
                    val ofertaItem = dataSnapshot.getValue(OfertaItem::class.java)
                    if (ofertaItem != null && ofertaItem.ofertanteId != currentUserId) {
                        ofertas.add(ofertaItem)
                    }
                }
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MiOfertaActivity, "Error: ${error.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

}