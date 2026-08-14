package com.regain.focusshield

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class BlockActivity : AppCompatActivity() {
    private lateinit var timer: TextView
    private val handler = android.os.Handler(mainLooper)

    private val tick = object : Runnable {
        override fun run() {
            val left = Prefs.end(this@BlockActivity) - System.currentTimeMillis()
            if (!Prefs.enabled(this@BlockActivity) || left <= 0) {
                finish()
                return
            }
            val sec = left / 1000
            timer.text = String.format("%02d:%02d", sec / 60, sec % 60)
            handler.postDelayed(this, 500)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_block)
        timer = findViewById(R.id.blockTimer)
        findViewById<Button>(R.id.backButton).setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        handler.post(tick)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(tick)
    }
}