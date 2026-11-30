package com.example.lab12


import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar
import java.util.concurrent.TimeUnit
import android.view.Menu
import android.view.MenuItem


class MainActivity : AppCompatActivity() {

    private lateinit var mediaPlayer: MediaPlayer
    private lateinit var fabPlayPause: FloatingActionButton
    private lateinit var seekBar: SeekBar
    private lateinit var tvCurrentTime: TextView
    private lateinit var tvTotalTime: TextView

    private val handler = Handler(Looper.getMainLooper())
    private var isUserSeeking = false

    // Runnable для обновления прогресса
    private val updateRunnable = object : Runnable {
        override fun run() {
            if (::mediaPlayer.isInitialized && mediaPlayer.isPlaying && !isUserSeeking) {
                seekBar.progress = mediaPlayer.currentPosition
                tvCurrentTime.text = formatTime(mediaPlayer.currentPosition)
            }
            handler.postDelayed(this, 500)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        fabPlayPause = findViewById(R.id.fabPlayPause)
        seekBar = findViewById(R.id.seekBar)
        tvCurrentTime = findViewById(R.id.tvCurrentTime)
        tvTotalTime = findViewById(R.id.tvTotalTime)

        // Создание плеера из ресурса
        mediaPlayer = MediaPlayer.create(this, R.raw.sound)
        mediaPlayer.setOnPreparedListener {
            seekBar.max = mediaPlayer.duration
            tvTotalTime.text = formatTime(mediaPlayer.duration)
        }
        seekBar.max = mediaPlayer.duration
        tvTotalTime.text = formatTime(mediaPlayer.duration)

        // Snackbar, как в задании
        Snackbar.make(findViewById(android.R.id.content),
            "You should hear a sound", Snackbar.LENGTH_LONG)
            .setAction("Action", null).show()

        // Нажатие Play/Pause
        fabPlayPause.setOnClickListener {
            if (mediaPlayer.isPlaying) {
                mediaPlayer.pause()
                fabPlayPause.setImageResource(android.R.drawable.ic_media_play)
            } else {
                mediaPlayer.start()
                fabPlayPause.setImageResource(android.R.drawable.ic_media_pause)
            }
        }

        // Перетаскивание SeekBar
        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    mediaPlayer.seekTo(progress)
                    tvCurrentTime.text = formatTime(progress)
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {
                isUserSeeking = true
            }
            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                isUserSeeking = false
            }
        })

        // Когда трек закончился — вернуть кнопку в Play
        mediaPlayer.setOnCompletionListener {
            fabPlayPause.setImageResource(android.R.drawable.ic_media_play)
            seekBar.progress = 0
            tvCurrentTime.text = "00:00"
            mediaPlayer.seekTo(0)
        }

        // Запускаем обновление прогресса
        handler.post(updateRunnable)
    }

    private fun formatTime(millis: Int): String {
        val minutes = TimeUnit.MILLISECONDS.toMinutes(millis.toLong())
        val seconds = TimeUnit.MILLISECONDS.toSeconds(millis.toLong()) -
                TimeUnit.MINUTES.toSeconds(minutes)
        return String.format("%02d:%02d", minutes, seconds)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(updateRunnable)
        if (::mediaPlayer.isInitialized) {
            mediaPlayer.release()
        }
    }
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_settings -> {
                Snackbar.make(
                    findViewById(android.R.id.content),
                    "Лабораторная работа №12. Работа с аудио",
                    Snackbar.LENGTH_LONG
                ).show()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}