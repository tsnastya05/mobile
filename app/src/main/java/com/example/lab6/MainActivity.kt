package com.example.lab6

import android.os.Bundle
import android.view.animation.AnimationUtils
import android.view.animation.BounceInterpolator
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)


        val button = findViewById<Button>(R.id.button)
        button.setOnClickListener {
            val animation = AnimationUtils.loadAnimation(this, R.anim.tween_anim)
            button.startAnimation(animation)
        }


        val ball = findViewById<TextView>(R.id.ball)
        val buttonJump = findViewById<Button>(R.id.buttonJump)

        buttonJump.setOnClickListener {
            // Родительский контейнер — чтобы знать границы экрана
            val parent = ball.parent as android.view.View

            // Максимально допустимые координаты, чтобы мяч не вылетел за экран
            val maxX = (parent.width - ball.width).coerceAtLeast(0)
            val maxY = (parent.height - ball.height).coerceAtLeast(0)

            // Случайные координаты
            val randomX = Random.nextInt(0, maxX + 1).toFloat()
            val randomY = Random.nextInt(0, maxY + 1).toFloat()

            // Анимация: перелёт + вращение + отскок
            ball.animate()
                .x(randomX)
                .y(randomY)
                .rotationBy(360f)
                .setDuration(800)
                .setInterpolator(BounceInterpolator())
                .start()
        }
    }
}