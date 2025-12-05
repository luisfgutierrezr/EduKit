package com.example.edukit

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.edukit.adapters.miSolicitudOfertaAdapter
import com.example.edukit.databinding.ActivitySolicitudOfertasBinding
import com.example.edukit.items.OfertaItem
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class SolicitudOfertasActivity : AppCompatActivity() {

    lateinit var binding: ActivitySolicitudOfertasBinding
    private lateinit var database: DatabaseReference
    private val ofertas = mutableListOf<OfertaItem>()
    private lateinit var adapter: miSolicitudOfertaAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySolicitudOfertasBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = FirebaseDatabase.getInstance().getReference("Ofertas")

        // Get the solicitud ID from the intent
        val solicitudId = intent.getStringExtra("idSolicitud")
        if (solicitudId == null) {
            Toast.makeText(this, "Solicitud ID not provided", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Set the header info using intent extras
        binding.Solicitud.rvOfertas.visibility = android.view.View.INVISIBLE
        binding.Solicitud.tvTituloLibro.text = intent.getStringExtra("tituloLibro")
        binding.Solicitud.tvAutor.text = intent.getStringExtra("autorLibro")
        binding.Solicitud.tvEdicion.text = intent.getStringExtra("edicionLibro")
        binding.Solicitud.tvEstado.text = intent.getStringExtra("estadoLibro")
        database = FirebaseDatabase.getInstance().getReference("Ofertas")
        adapter = miSolicitudOfertaAdapter(this, ofertas)
        binding.lvSolicitudes.adapter = adapter

        fetchOfertas(solicitudId)
    }

    private fun fetchOfertas(solicitudId: String) {
        // Query only the offers with the matching solicitudId
        val query = database.orderByChild("solicitudId").equalTo(solicitudId)
        query.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                ofertas.clear()
                for (dataSnapshot in snapshot.children) {
                    val ofertaItem = dataSnapshot.getValue(OfertaItem::class.java)
                    ofertaItem?.let { ofertas.add(it) }
                }
                adapter.notifyDataSetChanged()
            }
            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@SolicitudOfertasActivity, "Error: ${error.message}", Toast.LENGTH_LONG).show()
            }
        })
    }
}