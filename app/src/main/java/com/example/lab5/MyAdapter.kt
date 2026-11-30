package com.example.lab5

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView

class MyAdapter(
    context: Context,
    resource: Int,
    textViewResourceId: Int,
    private val items: Array<String>
) : ArrayAdapter<String>(context, resource, textViewResourceId, items) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        // 1. Получаем inflater для "надувания" разметки
        val inflater = LayoutInflater.from(context)

        // 2. Создаём View из нашей разметки list_item.xml
        val row = inflater.inflate(R.layout.list_item, parent, false)

        // 3. Находим элементы внутри строки
        val image = row.findViewById<ImageView>(R.id.imageView)
        val text = row.findViewById<TextView>(R.id.textView)

        // 4. Устанавливаем текст
        text.text = items[position]

        // 5. Подбираем картинку по тексту
        when (items[position]) {
            "Image 1" -> image.setImageResource(R.drawable.image1)
            "Image 2" -> image.setImageResource(R.drawable.image2)
            "Image 3" -> image.setImageResource(R.drawable.image3)
            "Image 4" -> image.setImageResource(R.drawable.image4)
        }

        // 6. Возвращаем готовую строку
        return row
    }
}