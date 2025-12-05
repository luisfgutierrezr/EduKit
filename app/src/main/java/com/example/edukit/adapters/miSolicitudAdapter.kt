package com.example.edukit.adapters

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import com.example.edukit.R
import com.example.edukit.SolicitudOfertasActivity
import com.example.edukit.items.SolicitudItem

class miSolicitudAdapter (
    private val context: Context,
    private val items : List<SolicitudItem>
) : BaseAdapter() {
    override fun getCount(): Int = items.size

    override fun getItem(position: Int): Any = items[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view: View
        val holder: ViewHolder

        if (convertView == null) {
            view = LayoutInflater.from(context).inflate(R.layout.item_mi_solicitud, parent, false)
            holder = ViewHolder(view, context)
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

    private class ViewHolder(view: View, private val context: Context) {
        //private val userIMG: ImageView = view.findViewById(R.id.iv_user_photo)
        private val titulo: TextView = view.findViewById(R.id.tv_Titulo_Libro)
        private val autor: TextView = view.findViewById(R.id.tv_Autor)
        private val edicion: TextView = view.findViewById(R.id.tv_Edicion)
        private val estado: TextView = view.findViewById(R.id.tv_Estado)
        private val btn_next: ImageView = view.findViewById(R.id.btn_next)

        fun bind(item: SolicitudItem) {
            //userIMG.setImageResource(item.userPhotoUrl)
            titulo.text = item.tituloLibro
            autor.text = item.autorLibro
            edicion.text = item.edicionLibro
            estado.text = item.estadoLibro

            btn_next.setOnClickListener {
                val intent = Intent(context, SolicitudOfertasActivity::class.java)
                // Pass the solicitud's ID along with other details
                intent.putExtra("idSolicitud", item.id)
                intent.putExtra("tituloLibro", item.tituloLibro)
                intent.putExtra("autorLibro", item.autorLibro)
                intent.putExtra("edicionLibro", item.edicionLibro)
                intent.putExtra("estadoLibro", item.estadoLibro)
                context.startActivity(intent)
            }

        }
    }
}