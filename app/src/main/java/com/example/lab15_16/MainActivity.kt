package com.example.lab15_16

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.util.TypedValue
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: MyCursorAdapter
    private lateinit var recyclerView: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // ---------- 1. Настройки (SharedPreferences) ----------
        val save = getSharedPreferences("SAVE", 0)
        val isDark = save.getBoolean("dark_theme", false)
        val isBigFont = save.getBoolean("big_font", false)

        // ---------- 2. Работа с SQLite ----------
        val db = openOrCreateDatabase("DBName", MODE_PRIVATE, null)
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS MyTable5 (_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "Name VARCHAR);"
        )
        db.close()

        // ---------- 3. Настройка RecyclerView ----------
        recyclerView = findViewById(R.id.review1)
        // Инициализируем адаптер с текущими настройками темы и шрифта
        adapter = MyCursorAdapter(this, fillList(), isDark, isBigFont)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // Применяем сохраненные настройки к интерфейсу при запуске
        applyPreferences(isDark, isBigFont)

        // ---------- 4. Обработка кнопки Add ----------
        val editadd = findViewById<EditText>(R.id.editTextAddingARecord)
        findViewById<Button>(R.id.addButton).setOnClickListener {
            if (editadd.text.isBlank()) {
                Toast.makeText(this, "Введите текст", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val db2 = openOrCreateDatabase("DBName", MODE_PRIVATE, null)
            db2.execSQL("INSERT INTO MyTable5 (Name) VALUES ('${editadd.text}');")
            db2.close()
            editadd.setText("")
            adapter.updateList()
            Toast.makeText(this, "Строка добавлена", Toast.LENGTH_SHORT).show()
        }

        // ---------- 5. Firebase ----------
        createNotificationChannel()
        askNotificationPermission()
    }

    // --- МЕТОДЫ ДЛЯ МЕНЮ ---
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_settings) {
            showSettingsDialog()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun showSettingsDialog() {
        val save = getSharedPreferences("SAVE", 0)

        val switchDark = Switch(this).apply {
            text = "Тёмный фон"
            isChecked = save.getBoolean("dark_theme", false)
        }
        val switchFont = Switch(this).apply {
            text = "Крупный шрифт"
            isChecked = save.getBoolean("big_font", false)
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 20, 50, 20)
            addView(switchDark)
            addView(switchFont)
        }

        AlertDialog.Builder(this)
            .setTitle("Настройки")
            .setView(layout)
            .setPositiveButton("Сохранить") { _, _ ->
                val editor = save.edit()
                editor.putBoolean("dark_theme", switchDark.isChecked)
                editor.putBoolean("big_font", switchFont.isChecked)
                editor.apply()

                // Применяем настройки и обновляем список
                applyPreferences(switchDark.isChecked, switchFont.isChecked)
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    // --- ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ ---
    private fun applyPreferences(isDark: Boolean, isBigFont: Boolean) {
        val rootLayout = findViewById<androidx.constraintlayout.widget.ConstraintLayout>(R.id.main)
        val tvFio = findViewById<TextView>(R.id.textView) // Наше ФИО внизу

        // Находим CardView, в котором лежит RecyclerView
        val cardView = recyclerView.parent as? CardView

        if (isDark) {
            rootLayout.setBackgroundColor(Color.parseColor("#121212")) // Темный фон всего экрана
            cardView?.setCardBackgroundColor(Color.parseColor("#1E1E1E")) // Темная карточка списка
            tvFio.setTextColor(Color.WHITE) // Белый текст ФИО
        } else {
            rootLayout.setBackgroundColor(Color.parseColor("#E0F7FA")) // Наш голубой фон
            cardView?.setCardBackgroundColor(Color.WHITE) // Белая карточка списка
            tvFio.setTextColor(Color.parseColor("#00838F")) // Бирюзовый текст ФИО
        }

        if (isBigFont) {
            tvFio.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
        } else {
            tvFio.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
        }

        // Передаем новые настройки в адаптер и обновляем список
        if (::adapter.isInitialized) {
            adapter.isDarkTheme = isDark
            adapter.isBigFont = isBigFont
            adapter.notifyDataSetChanged()
        }
    }

    private fun fillList(): List<String> {
        val db = openOrCreateDatabase("DBName", MODE_PRIVATE, null)
        val cursor = db.rawQuery("SELECT * FROM MyTable5", null)
        val data = mutableListOf<String>()
        while (cursor.moveToNext()) {
            data.add(cursor.getString(cursor.getColumnIndexOrThrow("Name")))
        }
        cursor.close()
        db.close()
        return data
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Lab15-16 Notifications"
            val descriptionText = "Канал для push-уведомлений"
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(MyFirebaseMessagingService.CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    101
                )
            }
        }
    }
}