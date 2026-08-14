package com.regain.focusshield

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var timer: TextView
    private lateinit var selected: TextView
    private val handler = Handler(mainLooper)

    private val tick = object : Runnable {
        override fun run() {
            val left = Prefs.end(this@MainActivity) - System.currentTimeMillis()
            if (!Prefs.enabled(this@MainActivity) || left <= 0) {
                if (Prefs.enabled(this@MainActivity)) Prefs.setFocus(this@MainActivity, false)
                status.text = "Focus Mode خاموش است"
                timer.text = "00:00"
            } else {
                status.text = "Focus Mode فعال است"
                val sec = left / 1000
                timer.text = String.format("%02d:%02d", sec / 60, sec % 60)
                handler.postDelayed(this, 500)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildUi()
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 50, 40, 40)
            setBackgroundColor(Color.rgb(10, 14, 26))
        }

        fun text(value: String, size: Float, color: Int): TextView = TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                bottomMargin = 18
            }
        }

        root.addView(text("ReGain", 32f, Color.WHITE))
        root.addView(text("Focus Shield", 16f, Color.LTGRAY))

        status = text("Focus Mode خاموش است", 20f, Color.WHITE)
        root.addView(status)
        timer = text("00:00", 42f, Color.CYAN)
        root.addView(timer)

        val toggle = Button(this).apply {
            text = "شروع Focus Mode"
            setOnClickListener { toggleFocus() }
        }
        root.addView(toggle)

        val accessibility = Button(this).apply {
            text = "فعال‌سازی دسترسی Focus Mode"
            setOnClickListener {
                try { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) } catch (_: Exception) {}
            }
        }
        root.addView(accessibility)

        val pick = Button(this).apply {
            text = "انتخاب اپ‌های بیشتر"
            setOnClickListener {
                try { startActivity(Intent(this@MainActivity, AppPickerActivity::class.java)) } catch (_: Exception) {}
            }
        }
        root.addView(pick)

        selected = text("", 14f, Color.LTGRAY)
        root.addView(selected)
        updateSelected()
    }

    private fun toggleFocus() {
        if (Prefs.enabled(this)) {
            Prefs.setFocus(this, false)
            handler.removeCallbacks(tick)
            updateTimer()
        } else {
            val end = System.currentTimeMillis() + 30 * 60 * 1000L
            Prefs.setFocus(this, true, end)
            updateTimer()
        }
    }

    private fun updateTimer() {
        handler.removeCallbacks(tick)
        tick.run()
    }

    private fun updateSelected() {
        val apps = Prefs.allowed(this)
        selected.text = if (apps.isEmpty()) "هیچ اپ اضافه‌ای انتخاب نشده" else "${apps.size} اپ انتخاب شده"
    }

    override fun onResume() {
        super.onResume()
        updateSelected()
        updateTimer()
    }

    override fun onDestroy() {
        handler.removeCallbacks(tick)
        super.onDestroy()
    }
}
