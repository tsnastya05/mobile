package com.example.lab11

import android.Manifest
import android.app.AlertDialog
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ContentResolver
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationCompat.BigTextStyle

class MainActivity : AppCompatActivity() {

    // Код запроса runtime-разрешения
    private val PERMISSION_REQUEST_CODE = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val button = findViewById<Button>(R.id.button)
        button.setOnClickListener {
            // На Android 13+ сначала запрашиваем разрешение
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED
                ) {
                    requestMultiplePermissions()
                    return@setOnClickListener
                }
            }
            showNotification()
        }
    }

    private fun requestMultiplePermissions() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.POST_NOTIFICATIONS),
            PERMISSION_REQUEST_CODE
        )
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED
            ) {
                showNotification()
            } else {
                Toast.makeText(this, "Нет разрешения на уведомления", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showNotification() {
        val context = this@MainActivity

        val audioAttributes = AudioAttributes.Builder()
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .build()

        val soundUri = Uri.parse(
            ContentResolver.SCHEME_ANDROID_RESOURCE + "://" + packageName +
                    "/" + R.raw.al_heylisten
        )

        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "mychannel1",
                "mychannel",
                NotificationManager.IMPORTANCE_HIGH
            )
            channel.setSound(soundUri, audioAttributes)
            notificationManager.createNotificationChannel(channel)
        }

        //Короткий текст (свёрнутый вид)
        val shortText = SpannableString("Тссс… слышишь? Это Нави!")
        shortText.setSpan(
            StyleSpan(Typeface.BOLD),
            0, shortText.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        shortText.setSpan(
            ForegroundColorSpan(0xFF800020.toInt()),
            0, shortText.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        //Расширенный текст (развёрнутый вид)
        val longText = SpannableString(
            "Привет, путник! \n\n" +
                    "Это не просто уведомление — это зов приключений. " +
                    "Где-то там, за пределами экрана, тебя ждёт квест: " +
                    "найди три артефакта, победи дракона и не забудь " +
                    "покормить кота.\n\n" +
                    "Что внутри:\n" +
                    "• карта сокровищ — в разделе «Карты»\n" +
                    "• напоминание о встрече — через 15 минут\n" +
                    "• бонус за вход — забери в течение часа\n" +
                    "• история приключений — в личном кабинете\n\n" +
                    "Нажми на уведомление, чтобы открыть приложение " +
                    "и начать. Удачи, герой! ⚔️"
        )
        longText.setSpan(
            StyleSpan(Typeface.ITALIC),
            0, longText.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        longText.setSpan(
            ForegroundColorSpan(0xFF1976D2.toInt()),
            0, longText.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationCompat.Builder(context, "mychannel1")
        } else {
            @Suppress("DEPRECATION")
            NotificationCompat.Builder(context).setSound(soundUri)
        }

        builder
            .setContentTitle("Привет что-то интересное")
            .setContentText(shortText)
            .setStyle(BigTextStyle().bigText(longText))
            .setTicker("new notification!")
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setAutoCancel(true)

        notificationManager.notify(0, builder.build())
    }

    // ===== Опциональное меню «О программе» =====

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.about) {
            val dialog = AlertDialog.Builder(this)
            dialog.setTitle("О программе")
            dialog.setMessage("Лабораторная работа №11\n\nАвтор — Цимбалей Анастасия Олеговна, гр.БОМ41ПРИ")
            dialog.setNeutralButton("OK") { d, _ -> d.dismiss() }
            dialog.setIcon(R.mipmap.ic_launcher_round)
            dialog.create().show()
        }
        return super.onOptionsItemSelected(item)
    }
}