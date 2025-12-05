package com.example.edukit

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.app.ActivityOptionsCompat
import com.example.edukit.databinding.ActivitySubastasBinding
import com.example.edukit.adapters.solicitudAdapter
import com.example.edukit.items.GeneralThings.Companion.user
import com.example.edukit.items.SolicitudItem
import com.google.firebase.database.*

class SubastasActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySubastasBinding
    private lateinit var database: DatabaseReference
    private val solicitudList = mutableListOf<SolicitudItem>()
    private lateinit var solicitudAdapter: solicitudAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySubastasBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)

        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        setuUpTabBar()
        binding.bottomNavMenu.setItemSelected(R.id.bottom_nav_subastas)


        // Initialize Firebase Realtime Database
        database = FirebaseDatabase.getInstance().getReference("Solicitudes")

        // Set up the ListView and Adapter
        solicitudAdapter = solicitudAdapter(this, solicitudList)
        binding.lvSolicitudes.adapter = solicitudAdapter

        // Fetch data from Firebase
        fetchSolicitudes()

        binding.btnCrearSolicitud.setOnClickListener{
            val i1 = Intent(this, CrearSolictudActivity::class.java)
            startActivity(i1)
        }
    }

    private fun fetchSolicitudes() {
        val currentUserId = user.id
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                solicitudList.clear()
                for (dataSnapshot in snapshot.children) {
                    val solicitudData = dataSnapshot.getValue(SolicitudItem::class.java)
                    if (solicitudData != null && solicitudData.solicitanteId != currentUserId) {
                        solicitudList.add(solicitudData)
                    }
                }
                solicitudAdapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@SubastasActivity, "Error: ${error.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun setuUpTabBar() {
        binding.bottomNavMenu.setOnItemSelectedListener {
            when(it){
                R.id.bottom_nav_menu -> {
                    val i1 = Intent(this, ResumeActivity::class.java)
                    val options = ActivityOptionsCompat.makeCustomAnimation(
                        this,
                        R.anim.slide_in_left,
                        R.anim.slide_out_right
                    )
                    startActivity(i1, options.toBundle())
                    finish()
                }
                R.id.bottom_nav_lista -> {
                    val i1 = Intent(this, ListaActivity::class.java)
                    startActivity(i1)
                    val options = ActivityOptionsCompat.makeCustomAnimation(
                        this,
                        R.anim.slide_in_right,
                        R.anim.slide_out_left
                    )
                    startActivity(i1, options.toBundle())
                    finish()
                }
            }
        }
    }
}