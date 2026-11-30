package com.example.lab7

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.yandex.mapkit.MapKitFactory
import com.yandex.mapkit.geometry.Point
import com.yandex.mapkit.map.CameraPosition
import com.yandex.mapkit.map.InputListener
import com.yandex.mapkit.map.Map
import com.yandex.mapkit.map.PlacemarkMapObject
import com.yandex.mapkit.mapview.MapView
import com.yandex.mapkit.user_location.UserLocationLayer
import com.yandex.runtime.image.ImageProvider
import java.lang.ref.WeakReference

class MainActivity : AppCompatActivity() {

    private lateinit var mapView: MapView
    private lateinit var userLocationLayer: UserLocationLayer

    private lateinit var tvMyLocation: TextView
    private lateinit var tvTapLocation: TextView

    private var currentPlacemark: PlacemarkMapObject? = null

    // Код для запроса разрешений (может быть любым числом)
    private val LOCATION_PERMISSION_REQUEST_CODE = 1

    private val inputListener = object : InputListener {
        override fun onMapTap(map: Map, point: Point) {
            currentPlacemark?.let { map.mapObjects.remove(it) }

            val imageProvider = ImageProvider.fromResource(this@MainActivity, R.drawable.placemark_icon)
            currentPlacemark = map.mapObjects.addPlacemark().apply {
                geometry = point
                setIcon(imageProvider)
            }

            tvTapLocation.text = "Вы ткнули в: ${point.latitude}, ${point.longitude}"
        }
        override fun onMapLongTap(map: Map, point: Point) {}
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        MapKitFactory.setApiKey("ffb109d9-2d7d-4afa-80ab-704e7221b258")
        MapKitFactory.initialize(this)

        setContentView(R.layout.activity_main)

        mapView = findViewById(R.id.mapview)
        tvMyLocation = findViewById(R.id.tvMyLocation)
        tvTapLocation = findViewById(R.id.tvTapLocation)

        val map = mapView.mapWindow.map

        // 1. ПРОВЕРКА И ЗАПРОС РАЗРЕШЕНИЙ
        if (checkLocationPermission()) {
            // Если разрешения уже есть, включаем слой
            enableUserLocation()
        } else {
            // Если нет — просим пользователя
            requestLocationPermission()
        }

        map.move(
            CameraPosition(
                Point(48.4802, 135.0719),
                15.0f,
                0.0f,
                0.0f
            )
        )

        map.addInputListener(WeakReference(inputListener))
    }

    // --- НОВЫЕ МЕТОДЫ ДЛЯ РАБОТЫ С РАЗРЕШЕНИЯМИ ---

    // Проверяем, дано ли разрешение
    private fun checkLocationPermission(): Boolean {
        val fineLocation = ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        )
        val coarseLocation = ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_COARSE_LOCATION
        )
        return fineLocation == PackageManager.PERMISSION_GRANTED &&
                coarseLocation == PackageManager.PERMISSION_GRANTED
    }

    // Запрашиваем разрешение
    private fun requestLocationPermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ),
            LOCATION_PERMISSION_REQUEST_CODE
        )
    }

    // Включаем отображение синей точки на карте
    private fun enableUserLocation() {
        userLocationLayer = MapKitFactory.getInstance().createUserLocationLayer(mapView.mapWindow)
        userLocationLayer.isVisible = true
        userLocationLayer.isHeadingModeActive = false
    }

    // Обрабатываем ответ пользователя (нажал "Разрешить" или "Запретить")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Пользователь разрешил — включаем GPS
                enableUserLocation()
                Toast.makeText(this, "Доступ к геолокации разрешен", Toast.LENGTH_SHORT).show()
            } else {
                // Пользователь запретил
                Toast.makeText(this, "Без доступа к геолокации карта не покажет ваше местоположение", Toast.LENGTH_LONG).show()
            }
        }
    }

    // --- ОСТАЛЬНОЙ КОД (таймер и жизненный цикл) ---

    private val handler = Handler(Looper.getMainLooper())
    private val updateLocationRunnable = object : Runnable {
        override fun run() {
            // Проверяем, инициализирован ли слой (если разрешения нет, он может быть не создан)
            if (::userLocationLayer.isInitialized) {
                val myLocation = userLocationLayer.cameraPosition()?.target
                if (myLocation != null) {
                    tvMyLocation.text = "Мои координаты: ${myLocation.latitude}, ${myLocation.longitude}"
                } else {
                    tvMyLocation.text = "Мои координаты: ожидание GPS..."
                }
            }
            handler.postDelayed(this, 1000)
        }
    }

    override fun onStart() {
        super.onStart()
        MapKitFactory.getInstance().onStart()
        mapView.onStart()
        handler.post(updateLocationRunnable)
    }

    override fun onStop() {
        mapView.onStop()
        MapKitFactory.getInstance().onStop()
        handler.removeCallbacks(updateLocationRunnable)
        super.onStop()
    }
}