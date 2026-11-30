package com.example.lab14

import android.content.ContentValues
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.*
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AlertDialog

class MainActivity : AppCompatActivity() {

    private lateinit var imageView: ImageView
    private var currentPhotoUri: Uri? = null

    // Лаунчер для съемки
    private val takePictureLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            currentPhotoUri?.let {
                imageView.setImageURI(it)
                Toast.makeText(this, "Фото сохранено в галерею", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "Съемка отменена", Toast.LENGTH_SHORT).show()
        }
    }

    // Лаунчер для выбора фото из хранилища
    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val selectedUri = result.data?.data
            if (selectedUri != null) {
                imageView.setImageURI(selectedUri)
                currentPhotoUri = selectedUri
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        imageView = findViewById(R.id.imageView)
        val btnTakePhoto = findViewById<Button>(R.id.buttonTakePhoto)
        val btnOpenGallery = findViewById<Button>(R.id.buttonOpenGallery)

        btnTakePhoto.setOnClickListener {
            dispatchTakePictureIntent()
        }

        btnOpenGallery.setOnClickListener {
            openGallery()
        }
    }

    // Сохранение фото в публичную галерею (MediaStore) с полным качеством
    private fun dispatchTakePictureIntent() {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val imageFileName = "JPEG_${timeStamp}_"

        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.TITLE, imageFileName)
            put(MediaStore.Images.Media.DISPLAY_NAME, "$imageFileName.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.DATE_ADDED, System.currentTimeMillis() / 1000)
        }

        // Вставляем запись в MediaStore и получаем URI
        currentPhotoUri = contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            contentValues
        )

        val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
            putExtra(MediaStore.EXTRA_OUTPUT, currentPhotoUri) // полное качество
            addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        }

        if (takePictureIntent.resolveActivity(packageManager) != null) {
            takePictureLauncher.launch(takePictureIntent)
        } else {
            Toast.makeText(this, "Камера не найдена", Toast.LENGTH_SHORT).show()
        }
    }

    // Открытие хранилища снимков (галерея)
    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK).apply {
            type = "image/*"
            // Можно ограничить выбор только изображениями с камеры, но обычно лучше показать все
        }

        if (intent.resolveActivity(packageManager) != null) {
            pickImageLauncher.launch(intent)
        } else {
            Toast.makeText(this, "Галерея не найдена", Toast.LENGTH_SHORT).show()
        }
    }
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_about -> {
                showAboutDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showAboutDialog() {
        AlertDialog.Builder(this)
            .setTitle("О программе")
            .setMessage(
                "Лабораторная работа №14. Работа с камерой.\n\n" +
                        "Приложение делает снимок в полном качестве, " +
                        "сохраняет его в галерею устройства и позволяет " +
                        "просматривать сохранённые снимки."
            )
            .setPositiveButton("OK", null)
            .setIcon(R.mipmap.ic_launcher)
            .show()
    }
}