package com.example.edukit.adapters

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import com.example.edukit.MapActivity
import com.example.edukit.ProductRatingActivity
import com.example.edukit.SolicitudOfertasActivity
import com.example.edukit.R
import com.example.edukit.items.OfertaItem
import com.example.edukit.items.SolicitudItem
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class miPedidosAdapter(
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
        // IDs from item_mi_oferta.xml:
        private val tvTituloLibro: TextView = view.findViewById(R.id.tv_Titulo_Libro)
        private val tvAutor: TextView = view.findViewById(R.id.tv_Autor)
        private val tvEdicion: TextView = view.findViewById(R.id.tv_Edicion)
        private val tvEstado: TextView = view.findViewById(R.id.tv_Estado)
        private val tvPrecio: TextView = view.findViewById(R.id.tv_Precio)
        private val btnNext: ImageView = view.findViewById(R.id.btn_next)
        private val btnRate: ImageView = view.findViewById(R.id.btn_rate)
        private val blueBox: View = view.findViewById(R.id.blue_box)
        private var productName: String = ""

        fun bind(oferta: OfertaItem) {
            // Display the offer price.
            tvPrecio.text = buildString {
                append("Precio: $")
                append(oferta.precioLibro)
            }

            // Retrieve and display associated solicitud details.
            val solicitudRef = FirebaseDatabase.getInstance()
                .getReference("Solicitudes")
                .child(oferta.solicitudId)
            solicitudRef.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val solicitud = snapshot.getValue(SolicitudItem::class.java)
                    if (solicitud != null) {
                        productName = solicitud.tituloLibro ?: "Sin Título"
                        tvTituloLibro.text = productName
                        tvAutor.text = solicitud.autorLibro ?: "Sin Autor"
                        tvEdicion.text = solicitud.edicionLibro ?: "Sin Edición"
                        tvEstado.text = solicitud.estadoLibro ?: "Sin Estado"
                        
                        // Set click listener for the blue box to see other offers for the same solicitud
                        blueBox.setOnClickListener {
                            val intent = Intent(context, SolicitudOfertasActivity::class.java)
                            intent.putExtra("idSolicitud", oferta.solicitudId)
                            intent.putExtra("tituloLibro", solicitud.tituloLibro)
                            intent.putExtra("autorLibro", solicitud.autorLibro)
                            intent.putExtra("edicionLibro", solicitud.edicionLibro)
                            intent.putExtra("estadoLibro", solicitud.estadoLibro)
                            context.startActivity(intent)
                        }
                    } else {
                        tvTituloLibro.text = "N/A"
                        tvAutor.text = "N/A"
                        tvEdicion.text = "N/A"
                        tvEstado.text = "N/A"
                    }
                }
                @SuppressLint("SetTextI18n")
                override fun onCancelled(error: DatabaseError) {
                    tvTituloLibro.text = "Error"
                    tvAutor.text = "Error"
                    tvEdicion.text = "Error"
                    tvEstado.text = "Error"
                }
            })

            // When btnNext is clicked, redirect to SolicitudOfertasActivity like the blue box
            btnNext.setOnClickListener {
                val intent = Intent(context, SolicitudOfertasActivity::class.java)
                intent.putExtra("idSolicitud", oferta.solicitudId)
                // We already have the solicitud data from the previous listener
                intent.putExtra("tituloLibro", productName)
                intent.putExtra("autorLibro", tvAutor.text.toString())
                intent.putExtra("edicionLibro", tvEdicion.text.toString())
                intent.putExtra("estadoLibro", tvEstado.text.toString())
                context.startActivity(intent)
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
