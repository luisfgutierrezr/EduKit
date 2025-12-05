package com.example.edukit

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.edukit.adapters.SolicitudItemAdapter
import com.example.edukit.databinding.ActivitySolicitudesBinding
import com.example.edukit.items.GeneralThings.Companion.user
import com.example.edukit.items.OfertaItem
import com.example.edukit.items.SolicitudItem
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class SolicitudesActivity : AppCompatActivity() {

    lateinit var binding: ActivitySolicitudesBinding
    private lateinit var database: DatabaseReference
    private val solicitudes = mutableListOf<SolicitudItem>()
    private val ofertasPorSolicitud = mutableMapOf<String, List<OfertaItem>>()
    private lateinit var adapter: SolicitudItemAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySolicitudesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = FirebaseDatabase.getInstance().getReference("Solicitudes")


        adapter = SolicitudItemAdapter(this, solicitudes, ofertasPorSolicitud)
        binding.lvSolicitudes.layoutManager = LinearLayoutManager(this)
        binding.lvSolicitudes.adapter = adapter

        fetchSolicitudes()

    }

    private fun fetchSolicitudes() {
        val currentUserId = user.id
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                solicitudes.clear()

                for (dataSnapshot in snapshot.children) {
                    val solicitudData = dataSnapshot.getValue(SolicitudItem::class.java)

                    // Only add the solicitud if it belongs to the current user
                    if (solicitudData != null && solicitudData.solicitanteId == currentUserId) {
                        solicitudes.add(solicitudData)
                        fetchOfertasForSolicitud(solicitudData.id)
                    }
                }

                // Update adapter with current solicitudes
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@SolicitudesActivity, "Error: ${error.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun fetchOfertasForSolicitud(solicitudId: String) {
        val ofertasRef = FirebaseDatabase.getInstance().getReference("Ofertas")
        ofertasRef.orderByChild("solicitudId").equalTo(solicitudId).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(ofertasSnapshot: DataSnapshot) {
                val ofertas = mutableListOf<OfertaItem>()
                for (ofertaSnapshot in ofertasSnapshot.children) {
                    val oferta = ofertaSnapshot.getValue(OfertaItem::class.java)
                    if (oferta != null) {
                        ofertas.add(oferta)
                    }
                }
                ofertasPorSolicitud[solicitudId] = ofertas

                // Important: notify adapter that data has changed
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@SolicitudesActivity, "Error al cargar ofertas", Toast.LENGTH_LONG).show()
            }
        })
    }

}