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

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.Locale
import java.util.concurrent.TimeUnit

class UpdateActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "UpdateActivity"
        const val EXTRA_VERSION_CODE = "extra_version_code"
        const val EXTRA_VERSION_NAME = "extra_version_name"
        const val EXTRA_FORCE_UPDATE = "extra_force_update"
        const val EXTRA_UPDATE_URL = "extra_update_url"
        const val EXTRA_CHANGELOG = "extra_changelog"

        fun start(
            context: Context,
            versionCode: Int,
            versionName: String,
            forceUpdate: Boolean,
            updateUrl: String,
            changelog: String? = null
        ) {
            val intent = Intent(context, UpdateActivity::class.java).apply {
                putExtra(EXTRA_VERSION_CODE, versionCode)
                putExtra(EXTRA_VERSION_NAME, versionName)
                putExtra(EXTRA_FORCE_UPDATE, forceUpdate)
                putExtra(EXTRA_UPDATE_URL, updateUrl)
                putExtra(EXTRA_CHANGELOG, changelog)
                if (context !is AppCompatActivity) {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
            context.startActivity(intent)
        }
    }

    private var targetVersionCode: Int = 0
    private var targetVersionName: String = ""
    private var forceUpdate: Boolean = false
    private var updateUrl: String = ""
    private var changelog: String? = null

    private var downloadedApkFile: File? = null
    private var downloadJob: Job? = null

    private lateinit var tvVersionInfo: TextView
    private lateinit var tvCurrentVersion: TextView
    private lateinit var tvForceUpdateNotice: TextView
    private lateinit var tvChangelog: TextView
    private lateinit var tvDownloadStatus: TextView
    private lateinit var tvProgressPercent: TextView
    private lateinit var progressBarDownload: ProgressBar
    private lateinit var btnDownload: MaterialButton
    private lateinit var btnInstall: MaterialButton
    private lateinit var btnSkip: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_update)

        targetVersionCode = intent.getIntExtra(EXTRA_VERSION_CODE, 0)
        targetVersionName = intent.getStringExtra(EXTRA_VERSION_NAME) ?: ""
        forceUpdate = intent.getBooleanExtra(EXTRA_FORCE_UPDATE, false)
        updateUrl = intent.getStringExtra(EXTRA_UPDATE_URL) ?: ""
        changelog = intent.getStringExtra(EXTRA_CHANGELOG)

        bindViews()
        setupUi()
        setupBackPressHandler()
    }

    private fun bindViews() {
        tvVersionInfo = findViewById(R.id.tvVersionInfo)
        tvCurrentVersion = findViewById(R.id.tvCurrentVersion)
        tvForceUpdateNotice = findViewById(R.id.tvForceUpdateNotice)
        tvChangelog = findViewById(R.id.tvChangelog)
        tvDownloadStatus = findViewById(R.id.tvDownloadStatus)
        tvProgressPercent = findViewById(R.id.tvProgressPercent)
        progressBarDownload = findViewById(R.id.progressBarDownload)
        btnDownload = findViewById(R.id.btnDownload)
        btnInstall = findViewById(R.id.btnInstall)
        btnSkip = findViewById(R.id.btnSkip)
    }

    private fun setupUi() {
        val currentVersionName = try {
            packageManager.getPackageInfo(packageName, 0).versionName
        } catch (_: Exception) {
            "1.0.0"
        }

        tvVersionInfo.text = "Versi Terbaru: v$targetVersionName (Build $targetVersionCode)"
        tvCurrentVersion.text = "Versi Terpasang: v$currentVersionName"

        if (forceUpdate) {
            tvForceUpdateNotice.visibility = View.VISIBLE
            btnSkip.visibility = View.GONE
        } else {
            tvForceUpdateNotice.visibility = View.GONE
            btnSkip.visibility = View.VISIBLE
            btnSkip.setOnClickListener { navigateToMain() }
        }

        // Changelog: gunakan extra jika ada, atau ambil dari DevNoteNotificationManager
        val displayChangelog = if (!changelog.isNullOrBlank()) {
            changelog
        } else {
            DevNoteNotificationManager.getDevNoteText(this)
        }
        tvChangelog.text = displayChangelog

        btnDownload.setOnClickListener { startDownload() }
        btnInstall.setOnClickListener { installApk() }
    }

    private fun setupBackPressHandler() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (forceUpdate) {
                    Toast.makeText(
                        this@UpdateActivity,
                        "Pembaruan ini wajib dilakukan untuk menggunakan aplikasi.",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    navigateToMain()
                }
            }
        })
    }

    private fun startDownload() {
        if (updateUrl.isBlank()) {
            Toast.makeText(this, "URL update tidak valid!", Toast.LENGTH_SHORT).show()
            return
        }

        btnDownload.isEnabled = false
        btnDownload.text = "Mengunduh..."
        tvDownloadStatus.text = "Menghubungkan..."
        progressBarDownload.progress = 0
        tvProgressPercent.text = "0%"

        downloadJob = lifecycleScope.launch(Dispatchers.IO) {
            try {
                val client = OkHttpClient.Builder()
                    .connectTimeout(15, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .build()

                val request = Request.Builder()
                    .url(updateUrl)
                    .header("User-Agent", "KanaePlayer/1.0 (Android)")
                    .build()

                val response = client.newCall(request).execute()
                if (!response.isSuccessful) {
                    throw Exception("HTTP ${response.code}: ${response.message}")
                }

                val body = response.body
                val contentLength = body.contentLength()

                val outputFile = File(cacheDir, "update_v$targetVersionCode.apk")
                if (outputFile.exists()) {
                    outputFile.delete()
                }

                var inputStream: InputStream? = null
                var outputStream: FileOutputStream? = null

                try {
                    inputStream = body.byteStream()
                    outputStream = FileOutputStream(outputFile)

                    val buffer = ByteArray(8192)
                    var bytesRead: Int
                    var totalRead = 0L

                    withContext(Dispatchers.Main) {
                        tvDownloadStatus.text = "Mengunduh berkas update..."
                    }

                    while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                        outputStream.write(buffer, 0, bytesRead)
                        totalRead += bytesRead

                        if (contentLength > 0) {
                            val progress = ((totalRead * 100) / contentLength).toInt()
                            val mbRead = totalRead / (1024f * 1024f)
                            val mbTotal = contentLength / (1024f * 1024f)

                            withContext(Dispatchers.Main) {
                                progressBarDownload.progress = progress
                                tvProgressPercent.text = "$progress%"
                                tvDownloadStatus.text = String.format(
                                    Locale.US,
                                    "Mengunduh... %.1f MB / %.1f MB",
                                    mbRead,
                                    mbTotal
                                )
                            }
                        }
                    }

                    outputStream.flush()
                    downloadedApkFile = outputFile

                    withContext(Dispatchers.Main) {
                        progressBarDownload.progress = 100
                        tvProgressPercent.text = "100%"
                        tvDownloadStatus.text = "Unduhan Selesai! Klik Pasang untuk melanjutkan."
                        btnDownload.visibility = View.GONE
                        btnInstall.visibility = View.VISIBLE
                        btnInstall.isEnabled = true

                        // Otomatis minta install
                        installApk()
                    }
                } finally {
                    inputStream?.close()
                    outputStream?.close()
                }

            } catch (e: Exception) {
                Log.e(TAG, "Download failed: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    tvDownloadStatus.text = "Gagal mengunduh: ${e.localizedMessage}"
                    btnDownload.isEnabled = true
                    btnDownload.text = "Coba Lagi"
                    Toast.makeText(
                        this@UpdateActivity,
                        "Gagal mendownload update: ${e.localizedMessage}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun installApk() {
        val apkFile = downloadedApkFile ?: File(cacheDir, "update_v$targetVersionCode.apk")
        if (!apkFile.exists()) {
            Toast.makeText(this, "Berkas APK tidak ditemukan!", Toast.LENGTH_SHORT).show()
            return
        }

        // Cek izin REQUEST_INSTALL_PACKAGES pada Android 8.0+ (API 26+)
        if (!packageManager.canRequestPackageInstalls()) {
            MaterialAlertDialogBuilder(this)
                .setTitle("Izin Diperlukan")
                .setMessage("KanaePlayer membutuhkan izin untuk menginstall update APK dari luar Play Store. Silakan aktifkan izin pada menu Pengaturan.")
                .setPositiveButton("Buka Pengaturan") { _, _ ->
                    try {
                        val intent = Intent(
                            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                            Uri.parse("package:$packageName")
                        )
                        startActivity(intent)
                    } catch (e: Exception) {
                        Log.e(TAG, "Cannot open unknown app sources settings: ${e.message}")
                    }
                }
                .setNegativeButton("Batal", null)
                .show()
            return
        }

        try {
            val apkUri = FileProvider.getUriForFile(
                this,
                "$packageName.fileprovider",
                apkFile
            )

            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(installIntent)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to launch APK install intent: ${e.message}", e)
            Toast.makeText(this, "Gagal membuka installer APK: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }

    private fun navigateToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
