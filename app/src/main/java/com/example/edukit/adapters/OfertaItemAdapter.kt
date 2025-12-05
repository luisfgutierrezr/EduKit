package com.example.edukit.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.example.edukit.R
import com.example.edukit.items.OfertaItem
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class OfertaItemAdapter(
    private val context: Context,
    private var ofertas: List<OfertaItem>
) : RecyclerView.Adapter<OfertaItemAdapter.OfertaViewHolder>() {

    private val database: DatabaseReference = FirebaseDatabase.getInstance().reference

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OfertaViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_oferta, parent, false)
        return OfertaViewHolder(view)
    }

    override fun onBindViewHolder(holder: OfertaViewHolder, position: Int) {
        val oferta = ofertas[position]
        holder.bind(oferta)
    }

    override fun getItemCount(): Int = ofertas.size

    inner class OfertaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val currentContext = view.context
        private val precio: TextView = view.findViewById(R.id.tv_Precio)
        private val ofertante: TextView = view.findViewById(R.id.tv_Ofertante)
        private val btnNext: ImageView = view.findViewById(R.id.btn_next)
        //private val fotos: ImageView = view.findViewById(R.id.iv_Foto)

        fun bind(oferta: OfertaItem) {
            precio.text = oferta.precioLibro.toString()
            val ofertanteId = oferta.ofertanteId
            database.child("Users").child(ofertanteId).child("fullname").get().addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val nombre = task.result?.value.toString()
                    ofertante.text = nombre
                } else {
                    ofertante.text = "Desconocido"
                }
            }

            btnNext.setOnClickListener {
                val inflater = LayoutInflater.from(currentContext)
                val dialogView = inflater.inflate(R.layout.popup_oferta, null)

                val btnAccept: Button = dialogView.findViewById(R.id.btn_accept)
                val btnDecline: Button = dialogView.findViewById(R.id.btn_decline)

                // Build and display the AlertDialog
                val dialog = AlertDialog.Builder(currentContext)
                    .setView(dialogView)
                    .setCancelable(true)
                    .create()

                // When "Accept" is pressed, update Firebase field 'aceptado' to true
                btnAccept.setOnClickListener {
                    val ofertaRef = FirebaseDatabase.getInstance()
                        .getReference("Ofertas")
                        .child(oferta.id)
                    ofertaRef.child("aceptado").setValue(true)
                        .addOnSuccessListener {
                            Toast.makeText(currentContext, "Oferta aceptada", Toast.LENGTH_SHORT).show()
                            dialog.dismiss()
                        }
                        .addOnFailureListener {
                            Toast.makeText(currentContext, "Error al aceptar", Toast.LENGTH_SHORT).show()
                        }
                }

                // "Decline" simply dismisses the dialog
                btnDecline.setOnClickListener {
                    dialog.dismiss()
                }

                dialog.show()
            }
        }
    }

}
