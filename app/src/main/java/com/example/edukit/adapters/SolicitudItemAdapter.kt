package com.example.edukit.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.edukit.R
import com.example.edukit.items.OfertaItem
import com.example.edukit.items.SolicitudItem

class SolicitudItemAdapter(
    private val context: Context,
    private val solicitudes: List<SolicitudItem>,
    private val ofertasPorSolicitud: Map<String, List<OfertaItem>>
) : RecyclerView.Adapter<SolicitudItemAdapter.SolicitudViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SolicitudViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_mi_solicitud, parent, false)
        return SolicitudViewHolder(view)
    }

    override fun onBindViewHolder(holder: SolicitudViewHolder, position: Int) {
        val item = solicitudes[position]
        holder.bind(item)

        val ofertas = ofertasPorSolicitud[item.id] ?: emptyList()

        val ofertasAdapter = OfertaItemAdapter(context, ofertas)
        holder.ofertaListView.adapter = ofertasAdapter
    }

    override fun getItemCount(): Int = solicitudes.size

    inner class SolicitudViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val titulo: TextView = view.findViewById(R.id.tv_Titulo_Libro)
        private val autor: TextView = view.findViewById(R.id.tv_Autor)
        private val edicion: TextView = view.findViewById(R.id.tv_Edicion)
        private val estado: TextView = view.findViewById(R.id.tv_Estado)
        val ofertaListView: RecyclerView = view.findViewById(R.id.rvOfertas)

        init {
            ofertaListView.layoutManager = LinearLayoutManager(context)
        }

        fun bind(item: SolicitudItem) {
            titulo.text = item.tituloLibro
            autor.text = item.autorLibro
            edicion.text = item.edicionLibro
            estado.text = item.estadoLibro
        }
    }
}
