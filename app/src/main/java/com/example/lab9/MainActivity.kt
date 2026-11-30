package com.example.lab9

import android.graphics.Color
import android.os.Bundle
import android.view.ContextMenu
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.graphics.Typeface

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Регистрируем TextView с id text1 для показа контекстного меню
        val textView = findViewById<TextView>(R.id.text1)
        registerForContextMenu(textView)
    }

    // ---------- ОПЦИОНАЛЬНОЕ МЕНЮ ----------

    /** Наполняет меню содержимым res/menu/menu.xml */
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu, menu)
        return super.onCreateOptionsMenu(menu)
    }

    /** Обработка нажатий на пункты опционального меню */
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        val id = item.itemId

        if (id == R.id.show_text) {
            val textView = findViewById<TextView>(R.id.text1)
            if (item.isChecked) {
                // был скрыт -> показать
                textView.visibility = View.VISIBLE
                item.isChecked = false
            } else {
                // был виден -> скрыть
                textView.visibility = View.INVISIBLE
                item.isChecked = true
            }
        }

        if (id == R.id.about) {
            // Пункт «О программе» — показываем ФИО из строкового ресурса
            Toast.makeText(this, R.string.fio, Toast.LENGTH_LONG).show()
        }

        return super.onOptionsItemSelected(item)
    }

    // ---------- КОНТЕКСТНОЕ МЕНЮ ----------

    /** Наполняет контекстное меню содержимым res/menu/contextmenu.xml */
    override fun onCreateContextMenu(
        menu: ContextMenu,
        v: View,
        menuInfo: ContextMenu.ContextMenuInfo?
    ) {
        super.onCreateContextMenu(menu, v, menuInfo)
        menuInflater.inflate(R.menu.contextmenu, menu)
    }

    /** Обработка нажатий на пункты контекстного меню */
    override fun onContextItemSelected(item: MenuItem): Boolean {
        val id = item.itemId
        val textView = findViewById<TextView>(R.id.text1)

        if (id == R.id.color_red) {
            textView.setTextColor(Color.parseColor("red"))
        }
        if (id == R.id.color_black) {
            textView.setTextColor(Color.parseColor("black"))
        }
        if (id == R.id.style_italic) {
            textView.setTypeface(textView.typeface, Typeface.ITALIC)
        }

        return super.onContextItemSelected(item)
    }
}