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
private val isEnglish: Boolean
    get() = prefs.getString("language", "id") == "en"

private fun tr(indonesia: String, english: String): String {
    return if (isEnglish) english else indonesia
}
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

        val header = LinearLayout(this).apply {
    orientation = LinearLayout.HORIZONTAL
    gravity = Gravity.CENTER_VERTICAL
}

val headerLogo = android.widget.ImageView(this).apply {
    setImageResource(R.drawable.axion_logo)
    layoutParams = LinearLayout.LayoutParams(55, 55)
}

val headerText = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
    setPadding(12, 0, 0, 0)
    addView(label("AXION TOOLS", 23f, Color.WHITE))
    addView(label(
        tr("MONITOR PERANGKAT  •  VERSI 1.0", "DEVICE MONITOR  •  VERSION 1.0"),
        11f,
        Color.rgb(89, 174, 255)
    ))
}

header.addView(headerLogo)
header.addView(headerText)
root.addView(header)
        root.addView(spacer(18))

        statsText = label("Mengambil data perangkat…", 15f, Color.WHITE)
        statsText.setPadding(16, 16, 16, 16)
        statsText.setBackgroundColor(Color.rgb(18, 31, 51))
        root.addView(statsText)

        root.addView(section(tr("DETEKSI GAME", "GAME DETECTION")))
        gameText = label(
    tr("Deteksi game membutuhkan izin akses penggunaan.", "Game detection requires Usage Access permission."),
    13f,
    Color.LTGRAY
)
        root.addView(gameText)
        root.addView(actionButton(tr("IZINKAN AKSES PENGGUNAAN", "ALLOW USAGE ACCESS")) {
            startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
        })
        root.addView(actionButton(tr("PERIKSA APLIKASI TERBARU", "CHECK RECENT APPS")) {
            showRecentApps()
        })

        root.addView(section(tr("FPS LOOK", "FPS LOOK")))
        root.addView(label(
    tr("Profil sensitivitas lokal: ${prefs.getInt("look", 50)} / 100",
       "Local sensitivity profile: ${prefs.getInt("look", 50)} / 100"),
    13f,
    Color.LTGRAY
))
        val lookBar = SeekBar(this).apply {
            max = 100
            progress = prefs.getInt("look", 50)
            setOnSeekBarChangeListener(simpleListener { value ->
                prefs.edit().putInt("look", value).apply()
            })
        }
        root.addView(lookBar)
        root.addView(label(
    tr("Nilai ini hanya menyimpan profil. Tidak mengubah sensitivitas game lain.",
       "This value only saves a profile. It does not change other games' sensitivity."),
    11f,
    Color.GRAY
))

        root.addView(section(tr("KONTROL SENTUH", "TOUCH CONTROL")))
        root.addView(label(
    tr("Profil sentuhan: ${prefs.getInt("touch", 50)} / 100",
       "Touch profile: ${prefs.getInt("touch", 50)} / 100"),
    13f,
    Color.LTGRAY
))
        val touchBar = SeekBar(this).apply {
            max = 100
            progress = prefs.getInt("touch", 50)
            setOnSeekBarChangeListener(simpleListener { value ->
                prefs.edit().putInt("touch", value).apply()
            })
        }
        root.addView(touchBar)
        root.addView(label(
    tr("Android tidak mengizinkan aplikasi biasa mengubah touch sampling atau respons layar secara global.",
       "Android does not allow ordinary apps to change global touch sampling or screen response."),
    11f,
    Color.GRAY
))
        root.addView(section(tr("PENGATURAN ANGLE", "ANGLE SETTINGS")))
        root.addView(label(
    tr("Status: driver grafis dikelola Android/perangkat.",
       "Status: graphics driver is managed by Android/device."),
    13f,
    Color.LTGRAY
))
        root.addView(actionButton(tr("BUKA PENGATURAN PENGEMBANG", "OPEN DEVELOPER SETTINGS")) {
            try {
                startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS))
            } catch (_: Exception) {
                startActivity(Intent(Settings.ACTION_SETTINGS))
            }
        })
        root.addView(label(
    tr("AXION tidak memaksa driver atau mengubah konfigurasi sistem tanpa dukungan resmi.",
       "AXION does not force drivers or change system settings without official support."),
    11f,
    Color.GRAY
))
        root.addView(spacer(18))
        root.addView(label("AXION TOOLS • Informasi monitor dapat berbeda menurut perangkat dan izin Android.", 10f, Color.GRAY))
root.addView(label(
    tr("Aplikasi ini 100% gratis dan tidak diperjualbelikan.",
       "This app is 100% free and is not for sale."),
    11f,
    Color.rgb(89, 174, 255)
))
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

setContentView(splash)

handler.postDelayed({
    val selectedLanguage = prefs.getString("language", null)

    if (selectedLanguage == null) {
        showLanguageSelection(root)
    } else {
        setContentView(root)
        handler.post(refreshTask)
    }
}, 1800L)

} // penutup onCreate()

private fun showLanguageSelection(root: LinearLayout) {
    val screen = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER
        setPadding(30, 30, 30, 30)
        setBackgroundColor(Color.rgb(8, 15, 28))
    }
    
    screen.addView(label("AXION TOOLS", 28f, Color.WHITE))
    screen.addView(label(
        "PILIH BAHASA / SELECT LANGUAGE",
        14f,
        Color.rgb(89, 174, 255)
    ))

    screen.addView(spacer(30))

    screen.addView(actionButton("🇮🇩  Bahasa Indonesia") {
        prefs.edit().putString("language", "id").apply()
        recreate()
    })

    screen.addView(spacer(12))

    screen.addView(actionButton("🇬🇧  English") {
        prefs.edit().putString("language", "en").apply()
        recreate()
    })

    setContentView(screen)
}

    screen.addView(actionButton("🇮🇩  Bahasa Indonesia") {
        prefs.edit().putString("language", "id").apply()
        setContentView(root)
        handler.post(refreshTask)
    })

        screen.addView(spacer(12))

    screen.addView(actionButton("🇬🇧  English") {
        prefs.edit().putString("language", "en").apply()
        setContentView(root)
        handler.post(refreshTask)
    })

    setContentView(screen)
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
