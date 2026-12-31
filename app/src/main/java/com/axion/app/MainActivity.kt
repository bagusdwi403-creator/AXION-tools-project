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
  
    private lateinit var gameListContainer: LinearLayout
    private lateinit var gameCountText: TextView
    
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

    val scroll = android.widget.ScrollView(this).apply {
    addView(root)
    }
    // HEADER
    val header = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }

    val logo = android.widget.ImageView(this).apply {
        setImageResource(R.drawable.axion_logo)
        layoutParams = LinearLayout.LayoutParams(55, 55)
    }

    val titleBox = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(12, 0, 0, 0)
        addView(label("AXION TOOLS", 23f, Color.WHITE))
        addView(label("GAME PERFORMANCE CENTER", 10f,
            Color.rgb(89, 174, 255)))
    }

    header.addView(logo)
    header.addView(titleBox)
    root.addView(header)
    root.addView(spacer(24))

    // KARTU UTAMA
    val mainCard = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(18, 18, 18, 18)
        background = android.graphics.drawable.GradientDrawable().apply {
            setColor(Color.rgb(18, 31, 51))
            cornerRadius = 28f
            setStroke(2, Color.rgb(35, 75, 115))
        }
    }

    mainCard.addView(label("AXION GAME SPACE", 12f,
        Color.rgb(89, 174, 255)))

    mainCard.addView(label("GAME BOOSTER", 25f, Color.WHITE))
    mainCard.addView(label("PERFORMANCE MANAGEMENT", 11f,
        Color.LTGRAY))

    mainCard.addView(spacer(18))

    val energyRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }

    val energyInfo = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        layoutParams = LinearLayout.LayoutParams(
            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
        )
    }

    energyInfo.addView(label("ENERGI", 12f, Color.LTGRAY))
    energyInfo.addView(label("20 / 560", 22f, Color.WHITE))

    energyRow.addView(energyInfo)

    energyRow.addView(actionButton("+") {
        android.widget.Toast.makeText(
            this, "Pengisian energi akan dibuat berikutnya",
            android.widget.Toast.LENGTH_SHORT
        ).show()
    })

    mainCard.addView(energyRow)
    mainCard.addView(spacer(15))

    val launchButton = actionButton("LAUNCH") {
        android.widget.Toast.makeText(
            this, "Game Mode akan dibuat berikutnya",
            android.widget.Toast.LENGTH_SHORT
        ).show()
    }

    launchButton.textSize = 16f
launchButton.gravity = Gravity.CENTER
launchButton.minHeight = 0
launchButton.minimumHeight = 0
launchButton.setPadding(12, 0, 12, 0)
launchButton.includeFontPadding = false
launchButton.layoutParams = LinearLayout.LayoutParams(
    LinearLayout.LayoutParams.MATCH_PARENT,
    54
)

    mainCard.addView(launchButton)
    root.addView(mainCard)

    root.addView(spacer(26))

    // PERPUSTAKAAN GAME
    val libraryHeader = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }

    val libraryTitle = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        layoutParams = LinearLayout.LayoutParams(
            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
        )
    }

    libraryTitle.addView(label("PERPUSTAKAAN GAME", 17f,
        Color.WHITE))
    gameCountText = label("0 / 10 GAME", 11f,
    Color.rgb(89, 174, 255))

libraryTitle.addView(gameCountText)

    libraryHeader.addView(libraryTitle)

    val addGameButton = actionButton("+ TAMBAH GAME") {
    showAddGameDialog()
    }

addGameButton.textSize = 12f
addGameButton.minHeight = 0
addGameButton.minimumHeight = 0
addGameButton.minWidth = 0
addGameButton.setPadding(12, 8, 12, 8)

libraryHeader.addView(addGameButton)
    root.addView(libraryHeader)
    root.addView(spacer(14))

    // AREA DAFTAR GAME
    val gamePanel = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER
        setPadding(20, 30, 20, 30)
        background = android.graphics.drawable.GradientDrawable().apply {
            setColor(Color.rgb(18, 31, 51))
            cornerRadius = 24f
        }
    }

    gamePanel.addView(label("BELUM ADA GAME", 15f,
        Color.WHITE))
    gamePanel.addView(label(
        "Tambahkan game untuk memulai.",
        12f, Color.LTGRAY
    ))

    gameListContainer = gamePanel
root.addView(gameListContainer)

    // SPLASH SCREEN
    val splash = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER
        setBackgroundColor(Color.rgb(8, 15, 28))
    }

    val splashLogo = android.widget.ImageView(this).apply {
        setImageResource(R.drawable.axion_logo)
        layoutParams = LinearLayout.LayoutParams(220, 220)
    }

    splash.addView(splashLogo)
    setContentView(splash)

    handler.postDelayed({
        val selectedLanguage = prefs.getString("language", null)

        if (selectedLanguage == null) {
            showLanguageSelection(root)
        } else {
            setContentView(scroll)
        }
    }, 1800L)
}

private fun renderGameList() {
    val savedGames = prefs.getStringSet("saved_games", emptySet())
        ?.toList() ?: emptyList()

    gameListContainer.removeAllViews()
    gameCountText.text = "${savedGames.size} / 10 GAME"

    if (savedGames.isEmpty()) {
        gameListContainer.addView(
            label("BELUM ADA GAME", 15f, Color.WHITE)
        )
        gameListContainer.addView(
            label("Tambahkan game untuk memulai.", 12f, Color.LTGRAY)
        )
        return
    }

    savedGames.forEach { packageName ->
        val appName = try {
            val info = packageManager.getApplicationInfo(packageName, 0)
            packageManager.getApplicationLabel(info).toString()
        } catch (_: Exception) {
            packageName
        }

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(8, 8, 8, 8)
        }

        val name = label(appName, 14f, Color.WHITE).apply {
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        }

        val removeButton = actionButton("HAPUS") {
            val updated = prefs.getStringSet(
                "saved_games", emptySet()
            )?.toMutableSet() ?: mutableSetOf()

            updated.remove(packageName)

            prefs.edit()
                .putStringSet("saved_games", updated)
                .apply()

            renderGameList()
        }

        row.addView(name)
        row.addView(removeButton)
        gameListContainer.addView(row)
    }
}


private fun showAddGameDialog() {
    val savedGames = prefs.getStringSet("saved_games", emptySet())
        ?.toMutableSet() ?: mutableSetOf()

    if (savedGames.size >= 10) {
        android.widget.Toast.makeText(
            this, "Maksimal 10 game",
            android.widget.Toast.LENGTH_SHORT
        ).show()
        return
    }

    val dialogLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(20, 20, 20, 20)
        background = android.graphics.drawable.GradientDrawable().apply {
            setColor(Color.rgb(8, 15, 28))
            cornerRadius = 28f
            setStroke(2, Color.rgb(35, 75, 115))
        }
    }

    dialogLayout.addView(label("PILIH GAME", 21f, Color.WHITE))
    dialogLayout.addView(
        label("Pilih game untuk ditambahkan", 12f,
            Color.rgb(89, 174, 255))
    )
    dialogLayout.addView(spacer(15))

    val scroll = android.widget.ScrollView(this)
    val list = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
    }

    list.addView(
        label("MEMUAT DAFTAR APLIKASI...", 13f,
            Color.rgb(89, 174, 255))
    )

    scroll.addView(list)

    dialogLayout.addView(
        scroll,
        LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            400
        )
    )

    val dialog = android.app.AlertDialog.Builder(this)
        .setView(dialogLayout)
        .setNegativeButton("BATAL", null)
        .create()

    dialog.show()
    dialog.window?.setBackgroundDrawableResource(
        android.R.color.transparent
    )

    Thread {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val apps = packageManager.queryIntentActivities(intent, 0)
            .filter {
                it.activityInfo.packageName != packageName
            }
            .map { app ->
                Pair(
                    app,
                    app.loadLabel(packageManager).toString()
                )
            }
            .filter {
                it.first.activityInfo.packageName !in savedGames
            }
            .sortedBy {
                it.second.lowercase()
            }

        runOnUiThread {
            if (!dialog.isShowing) return@runOnUiThread

            list.removeAllViews()

            if (apps.isEmpty()) {
                list.addView(
                    label("TIDAK ADA APLIKASI TERSEDIA",
                        13f, Color.LTGRAY)
                )
                return@runOnUiThread
            }

            apps.forEach { item ->
                val app = item.first
                val appName = item.second

                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(12, 12, 12, 12)
                    background =
                        android.graphics.drawable.GradientDrawable().apply {
                            setColor(Color.rgb(18, 31, 51))
                            cornerRadius = 16f
                        }
                }

                val icon = android.widget.ImageView(this).apply {
                    setImageDrawable(app.loadIcon(packageManager))
                    layoutParams = LinearLayout.LayoutParams(42, 42)
                }

                val name = label(appName, 14f, Color.WHITE).apply {
                    setPadding(14, 0, 0, 0)
                }

                row.addView(icon)
                row.addView(name)

                row.setOnClickListener {
                    val updated = prefs.getStringSet(
                        "saved_games", emptySet()
                    )?.toMutableSet() ?: mutableSetOf()

                    if (updated.size >= 10) {
                        android.widget.Toast.makeText(
                            this, "Maksimal 10 game",
                            android.widget.Toast.LENGTH_SHORT
                        ).show()
                        return@setOnClickListener
                    }

                    updated.add(app.activityInfo.packageName)

                    prefs.edit()
                        .putStringSet("saved_games", updated)
                        .apply()

                    renderGameList()
                    dialog.dismiss()
                }

                list.addView(row)
                list.addView(spacer(8))
            }
        }
    }.start()
}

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
override fun onDestroy() {
    handler.removeCallbacks(refreshTask)
    super.onDestroy()
}

private fun updateStats() {        val mem = getSystemService(ACTIVITY_SERVICE) as android.app.ActivityManager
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
