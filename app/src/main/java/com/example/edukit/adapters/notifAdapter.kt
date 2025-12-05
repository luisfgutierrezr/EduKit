package com.example.edukit.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import com.example.edukit.items.NotificationItem
import com.example.edukit.R

class notifAdapter(
    private val context: Context,
    private val items: List<NotificationItem>
) : BaseAdapter() {
    override fun getCount(): Int = items.size

    override fun getItem(position: Int): Any = items[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view: View
        val holder: ViewHolder

        if (convertView == null) {
            view = LayoutInflater.from(context).inflate(R.layout.item_notification, parent, false)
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
        private val iconIMG: ImageView = view.findViewById(R.id.icon_Noti)
        private val information: TextView = view.findViewById(R.id.info_Noti)

        fun bind(item: NotificationItem) {
            iconIMG.setImageResource(item.icon)
            information.text = item.info
        }
    }
}