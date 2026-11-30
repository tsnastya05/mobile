package com.example.lab13

import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Menu
import android.view.MenuItem
import android.widget.MediaController
import android.widget.RadioGroup
import android.widget.VideoView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var videoView: VideoView
    private lateinit var mediaController: MediaController
    private lateinit var radioGroup: RadioGroup

    private val urlOnline = "https://storage.googleapis.com/androiddevelopers/samples_assets/exoplayer-test-media-0/BigBuckBunny_320x180.mp4"

    private var isLocalVideo = true
    private var videoWidth = 0
    private var videoHeight = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        videoView = findViewById(R.id.videoView)
        radioGroup = findViewById(R.id.radioGroup)

        videoView.setZOrderOnTop(true)

        mediaController = MediaController(this)
        mediaController.setAnchorView(videoView)
        videoView.setMediaController(mediaController)

        if (savedInstanceState != null) {
            isLocalVideo = savedInstanceState.getBoolean("isLocal", true)
            if (isLocalVideo) radioGroup.check(R.id.radioLocal) else radioGroup.check(R.id.radioOnline)
        } else {
            radioGroup.check(R.id.radioLocal)
        }

        if (isLocalVideo) playLocalVideo() else playOnlineVideo()

        radioGroup.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == R.id.radioLocal) {
                isLocalVideo = true
                playLocalVideo()
            } else {
                isLocalVideo = false
                playOnlineVideo()
            }
        }

        videoView.setOnClickListener {
            if (mediaController.isShowing) mediaController.hide()
            else mediaController.show(3000)
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)

        // Ждем перестроения View и центрируем видео
        Handler(Looper.getMainLooper()).postDelayed({
            if (videoWidth > 0 && videoHeight > 0) {
                centerAndFitVideo(videoWidth, videoHeight)
            }
        }, 200)
    }

    private fun playLocalVideo() {
        val uri = Uri.parse("android.resource://$packageName/${R.raw.video}")
        videoView.setVideoURI(uri)
        videoView.setOnPreparedListener { mp ->
            videoWidth = mp.videoWidth
            videoHeight = mp.videoHeight
            centerAndFitVideo(videoWidth, videoHeight)
            videoView.start()
            Handler(Looper.getMainLooper()).postDelayed({ mediaController.show(0) }, 200)
        }
    }

    private fun playOnlineVideo() {
        videoView.setVideoPath(urlOnline)
        videoView.setOnPreparedListener { mp ->
            videoWidth = mp.videoWidth
            videoHeight = mp.videoHeight
            centerAndFitVideo(videoWidth, videoHeight)
            videoView.start()
            Handler(Looper.getMainLooper()).postDelayed({ mediaController.show(0) }, 200)
        }
    }

    /**
     * Центрирует видео и вписывает его без искажения пропорций.
     */
    private fun centerAndFitVideo(vW: Int, vH: Int) {
        if (vW == 0 || vH == 0 || videoView.width == 0 || videoView.height == 0) return

        // 1. Сбрасываем любые смещения и масштабы
        videoView.translationX = 0f
        videoView.translationY = 0f
        videoView.scaleX = 1f
        videoView.scaleY = 1f

        // 2. Вычисляем пропорции
        val videoRatio = vW / vH.toFloat()
        val viewRatio = videoView.width / videoView.height.toFloat()

        // 3. Масштабируем
        if (videoRatio > viewRatio) {
            // Видео шире экрана — вписываем по ширине (будут полосы сверху/снизу)
            val scale = viewRatio / videoRatio
            videoView.scaleY = scale

            // Сдвигаем вниз/вверх не нужно, так как pivot по умолчанию в центре
        } else {
            // Видео уже экрана — вписываем по высоте (будут полосы по бокам)
            val scale = videoRatio / viewRatio
            videoView.scaleX = scale
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean("isLocal", isLocalVideo)
    }

    // Меню «О программе»
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.about) {
            AlertDialog.Builder(this)
                .setTitle("О программе")
                .setMessage("Лабораторная работа №13. Работа с видео.\nВыполнила: Цимбалей Анастасия Олеговна, гр.БОМ41ПРИ")
                .setPositiveButton("OK", null)
                .show()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}