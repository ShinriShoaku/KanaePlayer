/*
 * KanaePlayer -
 * Copyright (C) 2026 KanaePlayer Team
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed WITHOUT ANY WARRANTY; see the
 * GNU General Public License for more details: <https://www.gnu.org/licenses/>.
 */

package ame.project.kanae

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import ame.project.kanae.model.UpdateData
import ame.project.kanae.player.YtDlpHelper
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Generate atau ambil unique device ID (disimpan di SharedPreferences & JSON)
        val uniqueDeviceId = DeviceIdManager.getUniqueId(this)
        Log.d("SplashActivity", "Unique Device ID: $uniqueDeviceId")

        val progressBar = findViewById<ProgressBar>(R.id.progressBar)
        val tvStatus = findViewById<TextView>(R.id.tvStatus)
        val tvVersion = findViewById<TextView>(R.id.tvVersion)

        val currentVersionName = try {
            val pInfo = packageManager.getPackageInfo(packageName, 0)
            pInfo.versionName
        } catch (_: Exception) {
            "1.0.0"
        }
        tvVersion.text = getString(R.string.version_format, currentVersionName)

        val currentVersionCode = try {
            val pInfo = packageManager.getPackageInfo(packageName, 0)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pInfo.longVersionCode.toInt()
            } else {
                @Suppress("DEPRECATION")
                pInfo.versionCode
            }
        } catch (_: Exception) {
            0
        }

        val ytDlp = YtDlpHelper(this)

        lifecycleScope.launch {
            // 1. Cek update terlebih dahulu
            withContext(Dispatchers.Main) {
                tvStatus.text = "Memeriksa pembaruan..."
            }

            val updateData = fetchUpdateData()
            if (updateData != null && updateData.versionCode > currentVersionCode) {
                Log.d("SplashActivity", "Pembaruan terdeteksi: v${updateData.versionName} (build ${updateData.versionCode})")
                withContext(Dispatchers.Main) {
                    UpdateActivity.start(
                        this@SplashActivity,
                        updateData.versionCode,
                        updateData.versionName,
                        updateData.forceUpdate,
                        updateData.getEffectiveUpdateUrl(),
                        updateData.changelog
                    )
                    finish()
                }
                return@launch
            }

            // 2. Inisialisasi yt-dlp jika tidak ada update baru
            val success = ytDlp.ensureInstalled(
                onProgress = { progress ->
                    lifecycleScope.launch(Dispatchers.Main) {
                        progressBar.progress = progress
                    }
                },
                onLog = { message ->
                    lifecycleScope.launch(Dispatchers.Main) {
                        tvStatus.text = message
                    }
                }
            )

            // Tunggu sebentar biar keliatan progress 100%
            withContext(Dispatchers.Main) {
                progressBar.progress = 100
                tvStatus.text = if (success) "Ready!" else "Initialization failed"
                
                val nlInstalled = isPackageInstalled("ame.project.nlstudio")
                Log.d("SplashActivity", "ytdlp success: $success, nlStudio installed: $nlInstalled")
                
                if (success && nlInstalled) {
                    val btnLinkNL = findViewById<android.view.View>(R.id.btnLinkNL)
                    val btnSkip = findViewById<android.view.View>(R.id.btnSkip)
                    
                    if (btnLinkNL != null && btnSkip != null) {
                        Log.d("SplashActivity", "NL Studio detected, showing selection")
                        btnLinkNL.visibility = android.view.View.VISIBLE
                        btnSkip.visibility = android.view.View.VISIBLE
                        
                        btnLinkNL.setOnClickListener {
                            val intent = packageManager.getLaunchIntentForPackage("ame.project.nlstudio")
                            if (intent != null) {
                                startActivity(intent)
                                navigateToMain()
                            } else {
                                Log.e("SplashActivity", "Launch intent for NL Studio is null")
                                navigateToMain()
                            }
                        }
                        
                        btnSkip.setOnClickListener {
                            Log.d("SplashActivity", "User skipped NL Studio")
                            navigateToMain()
                        }
                        
                        return@withContext
                    }
                }
                
                // Jika NL tidak ada, tunggu sebentar lalu pindah otomatis
                kotlinx.coroutines.delay(500)
                navigateToMain()
            }
        }
    }

    private suspend fun fetchUpdateData(): UpdateData? = withContext(Dispatchers.IO) {
        val urls = listOf(
            "https://raw.githubusercontent.com/ShinriShoaku/KanaePlayer/refs/heads/master/data_update.json",
            "https://github.com/ShinriShoaku/KanaePlayer/raw/refs/heads/master/data_update.json",
            "https://cdn.jsdelivr.net/gh/ShinriShoaku/KanaePlayer@master/data_update.json"
        )

        val client = OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .build()

        val gson = Gson()

        for (url in urls) {
            try {
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "KanaePlayer/1.0 (Android)")
                    .header("Cache-Control", "no-cache")
                    .build()

                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        val body = response.body.string()
                        if (body.isNotBlank()) {
                            val item = gson.fromJson(body, UpdateData::class.java)
                            if (item != null && item.versionCode > 0) {
                                return@withContext item
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                Log.w("SplashActivity", "Failed to fetch update data from $url: ${e.message}")
            }
        }
        return@withContext null
    }

    private fun navigateToMain() {
        startActivity(Intent(this@SplashActivity, MainActivity::class.java))
        finish()
    }

    private fun isPackageInstalled(packageName: String): Boolean {
        return try {
            packageManager.getPackageInfo(packageName, 0)
            Log.d("SplashActivity", "Package $packageName found")
            true
        } catch (e: Exception) {
            Log.w("SplashActivity", "Package $packageName NOT found: ${e.message}")
            false
        }
    }
}
