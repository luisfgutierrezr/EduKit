package com.example.edukit.adapters

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.TextView
import com.example.edukit.CrearOfertaActivity
import com.example.edukit.R
import com.example.edukit.items.SolicitudItem

class solicitudAdapter(
    private val context: Context,
    private val solicitudes: List<SolicitudItem>
) : BaseAdapter() {

    override fun getCount(): Int = solicitudes.size

    override fun getItem(position: Int): Any = solicitudes[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view: View
        val holder: ViewHolder

        if (convertView == null) {
            view = LayoutInflater.from(context).inflate(R.layout.item_solicitud, parent, false)
            holder = ViewHolder(view, context)
            view.tag = holder
        } else {
            view = convertView
            holder = view.tag as ViewHolder
        }

        val solicitud = solicitudes[position]
        holder.bind(solicitud)

        return view
    }

    private class ViewHolder(view: View, private val context: Context) {
        //private val ivUserPhoto: CircleImageView = view.findViewById(R.id.iv_user_photo)
        private val tvTituloLibro: TextView = view.findViewById(R.id.tv_Titulo_Libro)
        private val tvAutor: TextView = view.findViewById(R.id.tv_Autor)
        private val tvEdicion: TextView = view.findViewById(R.id.tv_Edicion)
        private val tvEstado: TextView = view.findViewById(R.id.tv_Estado)
        private val btnOfertar: Button = view.findViewById(R.id.btnOfertar)

        fun bind(solicitud: SolicitudItem) {
            tvTituloLibro.text = solicitud.tituloLibro ?: "Título desconocido"
            tvAutor.text = solicitud.autorLibro ?: "Autor desconocido"
            tvEdicion.text = solicitud.edicionLibro ?: "Edición desconocida"
            tvEstado.text = solicitud.estadoLibro ?: "Estado desconocido"

            btnOfertar.setOnClickListener {
                val i = Intent(context, CrearOfertaActivity::class.java)
                i.putExtra("idSolicitud", solicitud.id)
                context.startActivity(i)
            }
        }
    }
}
