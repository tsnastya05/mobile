package com.example.lab5recyclerview

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CustomRecyclerAdapter(
    context: Context,
    private val images: List<Image>,
    private val onClick: (Image) -> Unit // <-- ДОБАВЛЕНА ЭТА СТРОКА
) : RecyclerView.Adapter<CustomRecyclerAdapter.ViewHolder>() {

    private val inflater: LayoutInflater = LayoutInflater.from(context)

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.imageView)
        val text: TextView = view.findViewById(R.id.textView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = inflater.inflate(R.layout.list_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val image = images[position]
        holder.text.text = image.name
        holder.image.setImageResource(image.imageRes)

        // Обработчик нажатия
        holder.itemView.setOnClickListener {
            onClick(image) // Теперь здесь ошибки не будет
        }
    }

    override fun getItemCount(): Int = images.size
}