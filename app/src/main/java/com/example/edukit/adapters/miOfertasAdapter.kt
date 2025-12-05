package com.example.edukit.adapters

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import com.example.edukit.MiOfertaActivity
import com.example.edukit.R
import com.example.edukit.items.OfertaItem
import com.example.edukit.items.SolicitudItem
import com.example.edukit.ProductRatingActivity
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class miOfertasAdapter(
    private val context: Context,
    private val items: List<OfertaItem>
) : BaseAdapter() {

    override fun getCount(): Int = items.size
    override fun getItem(position: Int): Any = items[position]
    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view: View
        val holder: ViewHolder

        if (convertView == null) {
            view = LayoutInflater.from(context).inflate(R.layout.item_mi_oferta, parent, false)
            holder = ViewHolder(view)
            view.tag = holder
        } else {
            view = convertView
            holder = view.tag as ViewHolder
        }

        val oferta = items[position]
        holder.bind(oferta)
        return view
    }

    inner class ViewHolder(view: View) {
        //private val ivOfferPhoto: ImageView = view.findViewById(R.id.iv_offer_photo)
        private val tvTituloLibro: TextView = view.findViewById(R.id.tv_Titulo_Libro)
        private val tvAutor: TextView = view.findViewById(R.id.tv_Autor)
        private val tvEdicion: TextView = view.findViewById(R.id.tv_Edicion)
        private val tvEstado: TextView = view.findViewById(R.id.tv_Estado)
        private val tvPrecio: TextView = view.findViewById(R.id.tv_Precio)
        private val btnNext: ImageView = view.findViewById(R.id.btn_next)
        private val btnRate: ImageView = view.findViewById(R.id.btn_rate)
        private var productName: String = ""

        fun bind(oferta: OfertaItem) {
            // Display the price directly from the oferta
            tvPrecio.text = buildString {
                append("Precio: $")
                append(oferta.precioLibro)
            }

            // Query the Solicitudes node using the solicitudId from the oferta

            val solicitudRef = FirebaseDatabase.getInstance()
                .getReference("Solicitudes")
                .child(oferta.solicitudId)
            var idSolicitud = ""
            solicitudRef.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val solicitud = snapshot.getValue(SolicitudItem::class.java)
                    if (solicitud != null) {
                        productName = solicitud.tituloLibro ?: "Sin Título"
                        tvTituloLibro.text = productName
                        tvAutor.text = solicitud.autorLibro ?: "Sin Autor"
                        tvEdicion.text = solicitud.edicionLibro ?: "Sin Edición"
                        tvEstado.text = solicitud.estadoLibro ?: "Sin Estado"
                    } else {
                        tvTituloLibro.text = "N/A"
                        tvAutor.text = "N/A"
                        tvEdicion.text = "N/A"
                        tvEstado.text = "N/A"
                    }
                    idSolicitud = solicitud!!.id
                }

                @SuppressLint("SetTextI18n")
                override fun onCancelled(error: DatabaseError) {
                    tvTituloLibro.text = "Error"
                    tvAutor.text = "Error"
                    tvEdicion.text = "Error"
                    tvEstado.text = "Error"
                }
            })

            // Set click listener for the next button
            btnNext.setOnClickListener {
                btnNext.setOnClickListener {
                    val i = Intent(context, MiOfertaActivity::class.java)
                    val bundle = Bundle()
                    bundle.putString("Titulo", tvTituloLibro.text.toString())
                    bundle.putString("Autor", tvAutor.text.toString())
                    bundle.putString("Edicion", tvEdicion.text.toString())
                    bundle.putString("Estado", tvEstado.text.toString())
                    bundle.putString("Precio", tvPrecio.text.toString())
                    bundle.putString("Solicitud", idSolicitud)
                    bundle.putString("Oferta", oferta.id)
                    i.putExtras(bundle)
                    context.startActivity(i)
                }
            }
            
            // When btnRate is clicked, redirect to ProductRatingActivity
            btnRate.setOnClickListener {
                val intent = Intent(context, ProductRatingActivity::class.java)
                intent.putExtra(ProductRatingActivity.EXTRA_PRODUCT_ID, oferta.id)
                intent.putExtra(ProductRatingActivity.EXTRA_PRODUCT_NAME, productName)
                context.startActivity(intent)
            }
        }

    }
}
