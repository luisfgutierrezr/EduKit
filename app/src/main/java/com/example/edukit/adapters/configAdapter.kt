package com.example.edukit.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import com.example.edukit.R
import com.example.edukit.items.UserConfigItem

class configAdapter(
    private val context: Context,
    private val items: List<UserConfigItem>
) : BaseAdapter(){
    override fun getCount(): Int = items.size

    override fun getItem(position: Int): Any = items[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view: View
        val holder: ViewHolder

        if (convertView == null) {
            view = LayoutInflater.from(context).inflate(R.layout.item_att_config, parent, false)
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
        private val iconAtt: ImageView = view.findViewById(R.id.iconAtt)
        private val valorAtt: TextView = view.findViewById(R.id.valorAtt)
        private val tipoAtt: TextView = view.findViewById(R.id.tipoAtt)

        fun bind(item: UserConfigItem) {
            iconAtt.setImageResource(item.icon)
            valorAtt.text = item.valor
            tipoAtt.text = item.tipo
        }
    }
}