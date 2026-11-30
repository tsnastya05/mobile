package com.example.lab5recyclerview

import android.content.res.Configuration
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.view.animation.AnimationUtils
import android.view.animation.LayoutAnimationController

class MainActivity : AppCompatActivity() {

    private val images = ArrayList<Image>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setData()

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)

        val orientation = resources.configuration.orientation
        val spanCount = if (orientation == Configuration.ORIENTATION_LANDSCAPE) 2 else 1
        recyclerView.layoutManager = GridLayoutManager(this, spanCount)

        // Передаем лямбду для обработки клика
        val adapter = CustomRecyclerAdapter(this, images) { city ->
            showCityDialog(city) // Вызываем наш новый метод
        }
        recyclerView.adapter = adapter

        // Создаем контроллер анимации
        val controller = LayoutAnimationController(
            AnimationUtils.loadAnimation(this, android.R.anim.slide_in_left),
            0.2f // Задержка между появлением карточек (0.2 секунды)
        )
        // Применяем к RecyclerView
        recyclerView.layoutAnimation = controller
        // Запускаем анимацию при старте
        recyclerView.scheduleLayoutAnimation()
    }

    private fun setData() {
        images.add(Image("Paris", R.drawable.image1))
        images.add(Image("London", R.drawable.image2))
        images.add(Image("Moscow", R.drawable.image3))
        images.add(Image("New York", R.drawable.image4))
    }


    private fun showCityDialog(city: Image) {
        // 1. Подключаем нашу разметку dialog_city.xml
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_city, null)

        // 2. Находим элементы внутри этой разметки
        val imageView = dialogView.findViewById<ImageView>(R.id.dialogImageView)
        val textView = dialogView.findViewById<TextView>(R.id.dialogTextView)

        // 3. Устанавливаем данные из нажатого элемента
        imageView.setImageResource(city.imageRes)
        textView.text = city.name

        // 4. Строим само окно
        val dialog = AlertDialog.Builder(this)
        dialog.setView(dialogView) // Вставляем нашу разметку в окно
        dialog.setPositiveButton("Закрыть") { dialogInterface, _ ->
            dialogInterface.dismiss()
        }
        // Создаем диалог
        val alertDialog = dialog.create()
        // Применяем анимацию к окну
        alertDialog.window?.setWindowAnimations(R.style.DialogZoomAnimation)
        // Показываем
        alertDialog.show()
    }
}