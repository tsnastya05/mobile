package com.example.lab10

import android.content.pm.PackageManager
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var editName: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        editName = findViewById(R.id.editName)
        val buttonCheck = findViewById<Button>(R.id.buttonCheck)
        val buttonExit = findViewById<Button>(R.id.buttonExit)

        // ---- Проверка ввода ----
        buttonCheck.setOnClickListener {
            val name = editName.text.toString().trim()
            val error = validateName(name)

            if (error == null) {
                showInfoDialog("Всё верно", "Привет, $name!")
            } else {
                showErrorDialog(error)
            }
        }

        // ---- Выход с подтверждением ----
        buttonExit.setOnClickListener {
            AlertDialog.Builder(this)
                .setMessage("Вы действительно хотите выйти?")
                .setCancelable(false)
                .setPositiveButton("Да") { _, _ -> finish() }
                .setNegativeButton("Нет") { d, _ -> d.cancel() }
                .create()
                .show()
        }
    }

    // ---- Логика валидации: возвращает текст ошибки или null, если всё ок ----
    private fun validateName(name: String): String? {
        if (name.isEmpty()) {
            return "Поле не должно быть пустым."
        }
        if (name.length < 3) {
            return "Имя слишком короткое: минимум 3 символа (введено ${name.length})."
        }
        if (name.length > 20) {
            return "Имя слишком длинное: максимум 20 символов (введено ${name.length})."
        }
        if (!name.all { it.isLetter() }) {
            return "Имя должно состоять только из букв."
        }
        if (!name.first().isUpperCase()) {
            return "Имя должно начинаться с заглавной буквы."
        }
        return null
    }

    // ---- Диалог ошибки ----
    private fun showErrorDialog(message: String) {
        AlertDialog.Builder(this)
            .setTitle("Ошибка ввода")
            .setMessage(message)
            .setIcon(android.R.drawable.ic_dialog_alert)
            .setPositiveButton("Понятно", null)
            .create()
            .show()
    }

    // ---- Информационный диалог ----
    private fun showInfoDialog(title: String, message: String) {
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setIcon(android.R.drawable.ic_dialog_info)
            .setPositiveButton("OK", null)
            .create()
            .show()
    }

    // ---- Опциональное меню «О программе» ----
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.about) {
            showAboutDialog()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun showAboutDialog() {
        val dialog = AlertDialog.Builder(this)
        try {
            dialog.setMessage(
                "${getString(R.string.app_name)} версия " +
                        packageManager.getPackageInfo(packageName, 0).versionName +
                        "\r\n\nПрограмма с примером выполнения диалогового окна" +
                        "\r\n\nАвтор — Цимбалей Анастасия Олеговна, гр.БОМ41ПРИ"
            )
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
        }
        dialog.setTitle("О программе")
        dialog.setNeutralButton("OK") { d, _ -> d.dismiss() }
        dialog.setIcon(R.mipmap.ic_launcher_round)
        dialog.create().show()
    }
}