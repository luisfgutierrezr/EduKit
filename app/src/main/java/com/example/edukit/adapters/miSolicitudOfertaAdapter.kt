package com.example.edukit.adapters

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.example.edukit.R
import com.example.edukit.items.OfertaItem
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class miSolicitudOfertaAdapter(
    private val context: Context,
    private val items: List<OfertaItem>
) : BaseAdapter() {
    override fun getCount(): Int = items.size

    override fun getItem(position: Int): Any = items[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view: View
        val holder: ViewHolder

        if (convertView == null) {
            view =
                LayoutInflater.from(context).inflate(R.layout.item_oferta, parent, false)
            holder = ViewHolder(view)
            view.tag = holder
        } else {
            view = convertView
            holder = view.tag as ViewHolder
        }

        // Llenar los datos en los elementos de la vista
        val item = items[position]
        holder.bind(item)

        return view
    }

    private class ViewHolder(view: View) {
        val currentContext = view.context
        private val database = FirebaseDatabase.getInstance().getReference("Users")
        //private val userIMG: ImageView = view.findViewById(R.id.iv_user_photo)
        private val nombre: TextView = view.findViewById(R.id.tv_Ofertante)
        private val precio: TextView = view.findViewById(R.id.tv_Precio)
        private val btnNext: ImageView = view.findViewById(R.id.btn_next)


        fun bind(item: OfertaItem) {
            //userIMG.setImageResource(item.userPhotoUrl)
            nombre.text = obtenerNombreOfertante(item.ofertanteId).toString()
            precio.text = buildString {
                append("$")
                append(item.precioLibro)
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
                        .child(item.id)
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

        private fun obtenerNombreOfertante(ofertanteId: String) {
            database.child(ofertanteId).child("fullname").addListenerForSingleValueEvent(object :
                ValueEventListener {
                @SuppressLint("SetTextI18n")
                override fun onDataChange(snapshot: DataSnapshot) {
                    // Check if the snapshot exists and retrieve the value
                    if (snapshot.exists()) {
                        val name = snapshot.getValue(String::class.java)
                        nombre.text = name ?: "Desconocido"
                    } else {
                        nombre.text = "Desconocido"
                    }
                }

                @SuppressLint("SetTextI18n")
                override fun onCancelled(error: DatabaseError) {
                    nombre.text = "Error"
                }
            })
        }

    }
}