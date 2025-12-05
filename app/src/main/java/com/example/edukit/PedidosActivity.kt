package com.example.edukit

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.edukit.adapters.miPedidosAdapter
import com.example.edukit.databinding.ActivityPedidosBinding
import com.example.edukit.items.OfertaItem
import com.example.edukit.items.SolicitudItem
import com.example.edukit.items.GeneralThings
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class PedidosActivity : AppCompatActivity() {

    lateinit var binding: ActivityPedidosBinding

    // List to hold accepted offers for the current user's solicitudes.
    private val pedidos = mutableListOf<OfertaItem>()
    private lateinit var adapter: miPedidosAdapter

    // Firebase database references.
    private val databaseSolicitudes = FirebaseDatabase.getInstance().getReference("Solicitudes")
    private val databaseOfertas = FirebaseDatabase.getInstance().getReference("Ofertas")

    // Define the location permission constant.
    private val locationPermission: String = Manifest.permission.ACCESS_FINE_LOCATION

    // Launcher for requesting location permission.
    private val locationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                Toast.makeText(this, "Permiso de GPS concedido", Toast.LENGTH_SHORT).show()
                // Additional functionality if needed.
            } else {
                Toast.makeText(this, "Permiso de GPS denegado", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPedidosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Check for location permission.
        checkLocationPermission()

        // Initialize the adapter and set it to the ListView.
        adapter = miPedidosAdapter(this, pedidos)
        binding.lvPedidos.adapter = adapter

        // Fetch accepted offers for the current user's solicitudes.
        fetchPedidos()
    }

    /**
     * Checks if ACCESS_FINE_LOCATION is granted. If not, shows an AlertDialog to request permission.
     */
    private fun checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(this, locationPermission)
            != PackageManager.PERMISSION_GRANTED
        ) {
            if (ActivityCompat.shouldShowRequestPermissionRationale(this, locationPermission)) {
                AlertDialog.Builder(this)
                    .setTitle("Permiso de GPS")
                    .setMessage("Para acceder a su ubicación, la aplicación necesita que acepte este permiso.")
                    .setPositiveButton("Aceptar") { dialog, _ ->
                        dialog.dismiss()
                        locationPermissionLauncher.launch(locationPermission)
                    }
                    .setNegativeButton("Cancelar") { dialog, _ ->
                        dialog.dismiss()
                    }
                    .show()
            } else {
                locationPermissionLauncher.launch(locationPermission)
            }
        } else {
            Toast.makeText(this, "El permiso de GPS ya está concedido.", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Fetch the IDs of solicitudes that belong to the current user, then query accepted offers
     * (aceptado == true) and filter by those solicitudes.
     */
    private fun fetchPedidos() {
        val currentUserId = GeneralThings.user.id
        // Set to store IDs of solicitudes owned by the current user.
        val solicitudIds = HashSet<String>()

        // Query "Solicitudes" where solicitanteId equals currentUserId.
        databaseSolicitudes.orderByChild("solicitanteId").equalTo(currentUserId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    solicitudIds.clear()
                    for (solSnap in snapshot.children) {
                        val solicitud = solSnap.getValue(SolicitudItem::class.java)
                        solicitud?.let {
                            solicitudIds.add(it.id)
                        }
                    }
                    // Now query accepted offers.
                    fetchAcceptedOffers(solicitudIds)
                }
                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(this@PedidosActivity, "Error: ${error.message}", Toast.LENGTH_LONG).show()
                }
            })
    }

    /**
     * Query "Ofertas" where aceptado is true, and filter the results by the given solicitud IDs.
     */
    private fun fetchAcceptedOffers(solicitudIds: Set<String>) {
        databaseOfertas.orderByChild("aceptado").equalTo(true)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    pedidos.clear()
                    for (offerSnap in snapshot.children) {
                        val offer = offerSnap.getValue(OfertaItem::class.java)
                        if (offer != null && solicitudIds.contains(offer.solicitudId)) {
                            pedidos.add(offer)
                        }
                    }
                    adapter.notifyDataSetChanged()
                }
                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(this@PedidosActivity, "Error: ${error.message}", Toast.LENGTH_LONG).show()
                }
            })
    }
}
