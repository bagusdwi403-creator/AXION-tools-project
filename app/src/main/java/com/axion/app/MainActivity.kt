package com.axion.app

import android.app.Activity
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.BatteryManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import java.io.File
import java.util.concurrent.TimeUnit

class MainActivity : Activity() {
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var statsText: TextView
    private lateinit var gameText: TextView
    private var previousCpu = readCpuCounters()
    private val prefs by lazy { getSharedPreferences("axion_profiles", Context.MODE_PRIVATE) }

    private val refreshTask = object : Runnable {
        override fun run() {
            updateStats()
            handler.postDelayed(this, 1000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(8, 15, 28)
        window.navigationBarColor = Color.rgb(8, 15, 28)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 24, 22, 24)
            setBackgroundColor(Color.rgb(8, 15, 28))
        }

        root.addView(label("AXION TOOLS", 27f, Color.WHITE))
        root.addView(label("DEVICE MONITOR  •  VERSION 1.0", 11f, Color.rgb(89, 174, 255)))
        root.addView(spacer(18))

        statsText = label("Mengambil data perangkat…", 15f, Color.WHITE)
        statsText.setPadding(16, 16, 16, 16)
        statsText.setBackgroundColor(Color.rgb(18, 31, 51))
        root.addView(statsText)

        root.addView(section("GAME DETECTION"))
        gameText = label("Deteksi game membutuhkan izin Usage Access.", 13f, Color.LTGRAY)
        root.addView(gameText)
        root.addView(actionButton("IZINKAN AKSES PENGGUNAAN") {
            startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
        })
        root.addView(actionButton("PERIKSA APLIKASI YANG BARU DIGUNAKAN") {
            showRecentApps()
        })

        root.addView(section("FPS LOOK"))
        root.addView(label("Profil sensitivitas lokal: ${prefs.getInt("look", 50)} / 100", 13f, Color.LTGRAY))
        val lookBar = SeekBar(this).apply {
            max = 100
            progress = prefs.getInt("look", 50)
            setOnSeekBarChangeListener(simpleListener { value ->
                prefs.edit().putInt("look", value).apply()
            })
        }
        root.addView(lookBar)
        root.addView(label("Nilai ini hanya menyimpan profil. Tidak mengubah sensitivitas game lain.", 11f, Color.GRAY))

        root.addView(section("TOUCH CONTROL"))
        root.addView(label("Profil sentuhan: ${prefs.getInt("touch", 50)} / 100", 13f, Color.LTGRAY))
        val touchBar = SeekBar(this).apply {
            max = 100
            progress = prefs.getInt("touch", 50)
            setOnSeekBarChangeListener(simpleListener { value ->
                prefs.edit().putInt("touch", value).apply()
            })
        }
        root.addView(touchBar)
        root.addView(label("Android tidak mengizinkan aplikasi biasa mengubah touch sampling atau respons layar secara global.", 11f, Color.GRAY))

        root.addView(section("ANGLE SETTINGS"))
        root.addView(label("Status: pengaturan driver grafis dikelola Android/perangkat.", 13f, Color.LTGRAY))
        root.addView(actionButton("BUKA PENGATURAN PENGEMBANG") {
            try {
                startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS))
            } catch (_: Exception) {
                startActivity(Intent(Settings.ACTION_SETTINGS))
            }
        })
        root.addView(label("AXION tidak memaksa driver atau mengubah konfigurasi sistem tanpa dukungan resmi.", 11f, Color.GRAY))

        root.addView(spacer(18))
        root.addView(label("AXION TOOLS • Informasi monitor dapat berbeda menurut perangkat dan izin Android.", 10f, Color.GRAY))

        val splash = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
    gravity = Gravity.CENTER
    setBackgroundColor(Color.rgb(8, 15, 28))
    setPadding(24, 24, 24, 24)
}

val logo = android.widget.ImageView(this).apply {
    setImageResource(R.drawable.axion_logo)
    layoutParams = LinearLayout.LayoutParams(220, 220)
}

splash.addView(logo)
splash.addView(label("AXION TOOLS", 28f, Color.WHITE))
splash.addView(label(
    "BOOST • OPTIMIZE • PLAY BETTER",
    12f,
    Color.rgb(40, 160, 255)
))

setContentView(splash)

handler.postDelayed({
    setContentView(root)
    handler.post(refreshTask)
}, 1800L)
    }

    override fun onDestroy() {
        handler.removeCallbacks(refreshTask)
        super.onDestroy()
    }

    private fun updateStats() {
        val mem = getSystemService(ACTIVITY_SERVICE) as android.app.ActivityManager
        val info = android.app.ActivityManager.MemoryInfo()
        mem.getMemoryInfo(info)
        val totalRam = info.totalMem / 1024L / 1024L
        val freeRam = info.availMem / 1024L / 1024L
        val usedRam = totalRam - freeRam
        val cpu = cpuPercent()
        val battery = registerReceiver(null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = battery?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = battery?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val pct = if (level >= 0 && scale > 0) level * 100 / scale else -1
        val temp = (battery?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1) / 10f
        val hz = displayRefreshRate()

        statsText.text = buildString {
            appendLine("CPU USAGE       ${cpu?.let { "$it%" } ?: "Tidak tersedia"}")
            appendLine("RAM             ${usedRam} MB / ${totalRam} MB")
            appendLine("GPU             ${android.os.Build.HARDWARE ?: "Tidak diketahui"} (hardware)")
            appendLine("FPS / DISPLAY   ${"%.0f".format(hz)} Hz refresh rate layar")
            appendLine("BATTERY         ${if (pct >= 0) "$pct%" else "Tidak tersedia"}")
            append("BATTERY TEMP    ${if (temp >= 0) "$temp °C" else "Tidak tersedia"}")
        }
    }

    @Suppress("DEPRECATION")
    private fun displayRefreshRate(): Float {
        return if (android.os.Build.VERSION.SDK_INT >= 30) {
            display?.refreshRate ?: 0f
        } else {
            windowManager.defaultDisplay.refreshRate
        }
    }

    private fun readCpuCounters(): Pair<Long, Long>? = try {
        val parts = File("/proc/stat").readLines().first().trim().split(Regex("\\s+"))
        val values = parts.drop(1).map { it.toLong() }
        val idle = values[3] + (values.getOrNull(4) ?: 0L)
        Pair(values.sum(), idle)
    } catch (_: Exception) { null }

    private fun cpuPercent(): Int? {
        val now = readCpuCounters() ?: return null
        val old = previousCpu
        previousCpu = now
        if (old == null) return null
        val total = now.first - old.first
        val idle = now.second - old.second
        if (total <= 0) return null
        return (((total - idle).toFloat() / total) * 100f).toInt().coerceIn(0, 100)
    }

    private fun showRecentApps() {
        val usage = getSystemService(USAGE_STATS_SERVICE) as UsageStatsManager
        val end = System.currentTimeMillis()
        val start = end - TimeUnit.HOURS.toMillis(24)
        val items = usage.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, start, end)
        if (items.isNullOrEmpty()) {
            gameText.text = "Belum ada data. Aktifkan Usage Access untuk AXION TOOLS di halaman pengaturan."
            return
        }
        val recent = items.sortedByDescending { it.lastTimeUsed }
            .distinctBy { it.packageName }.take(8)
        gameText.text = recent.joinToString("\n") { item ->
            val name = try {
                packageManager.getApplicationLabel(packageManager.getApplicationInfo(item.packageName, 0)).toString()
            } catch (_: Exception) { item.packageName }
            "• $name"
        }
    }

    private fun simpleListener(onChange: (Int) -> Unit) = object : SeekBar.OnSeekBarChangeListener {
        override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
            if (fromUser) onChange(progress)
        }
        override fun onStartTrackingTouch(seekBar: SeekBar?) {}
        override fun onStopTrackingTouch(seekBar: SeekBar?) {}
    }

    private fun label(text: String, size: Float, color: Int) = TextView(this).apply {
        this.text = text
        textSize = size
        setTextColor(color)
        setPadding(0, 5, 0, 5)
    }

    private fun section(text: String) = label(text, 13f, Color.rgb(89, 174, 255)).apply {
        setPadding(0, 18, 0, 7)
    }

    private fun spacer(height: Int) = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, height)
    }

    private fun actionButton(text: String, action: () -> Unit) = Button(this).apply {
        this.text = text
        isAllCaps = false
        setTextColor(Color.WHITE)
        setBackgroundColor(Color.rgb(25, 91, 160))
        setOnClickListener { action() }
    }
}
