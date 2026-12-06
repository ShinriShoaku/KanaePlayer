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
import android.util.DisplayMetrics
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import ame.project.kanae.service.PlayerForegroundService
import com.google.android.material.button.MaterialButton

class PresetLiveActivity : AppCompatActivity() {

    private lateinit var settingsManager: SettingsManager
    private lateinit var frameCanvas: FrameLayout
    private lateinit var phoneScreenFrame: FrameLayout

    private lateinit var dragHeader: View
    private lateinit var dragGift: View
    private lateinit var dragMusic: View
    private lateinit var dragChat: View
    private lateinit var dragBottomBar: View

    private var previewScale: Float = 1.0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_preset_live)

        settingsManager = SettingsManager.getInstance(applicationContext)

        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        val btnReset = findViewById<MaterialButton>(R.id.btnReset)
        val btnSave = findViewById<MaterialButton>(R.id.btnSave)
        frameCanvas = findViewById(R.id.frameCanvas)
        phoneScreenFrame = findViewById(R.id.phoneScreenFrame)

        dragHeader = findViewById(R.id.dragHeader)
        dragGift = findViewById(R.id.dragGift)
        dragMusic = findViewById(R.id.dragMusic)
        dragChat = findViewById(R.id.dragChat)
        dragBottomBar = findViewById(R.id.dragBottomBar)

        btnBack.setOnClickListener { finish() }

        btnReset.setOnClickListener {
            val s = settingsManager.settings
            s.liveDesktopHeaderXRatio = 0.04f
            s.liveDesktopHeaderYRatio = 0.04f
            s.liveDesktopGiftXRatio = 0.04f
            s.liveDesktopGiftYRatio = 0.11f
            s.liveDesktopMusicXRatio = 0.65f
            s.liveDesktopMusicYRatio = 0.04f
            s.liveDesktopChatXRatio = 0.04f
            s.liveDesktopChatYRatio = 0.52f
            s.liveDesktopBottomBarXRatio = 0.04f
            s.liveDesktopBottomBarYRatio = 0.82f
            settingsManager.saveSettings()
            restorePositions()
            Toast.makeText(this, "Preset positions reset to default.", Toast.LENGTH_SHORT).show()
        }

        btnSave.setOnClickListener {
            val s = settingsManager.settings
            s.presetEnabled = true
            s.activePreset = "liveDesktop"
            settingsManager.saveSettings()
            val intent = Intent(this, PlayerForegroundService::class.java).apply {
                action = PlayerForegroundService.ACTION_UPDATE_PRESET
            }
            runCatching { startService(intent) }
            Toast.makeText(this, "liveDesktop preset positions saved & overlay enabled.", Toast.LENGTH_SHORT).show()
            finish()
        }

        // Setup exact phone aspect ratio frame and restore positions after frame layout
        frameCanvas.post {
            setupPhoneFrameDimensions()
            phoneScreenFrame.post {
                restorePositions()
                setupDraggables()
            }
        }
    }

    private fun getScreenSize(): Pair<Int, Int> {
        val wm = getSystemService(WINDOW_SERVICE) as WindowManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = wm.maximumWindowMetrics.bounds
            Pair(bounds.width(), bounds.height())
        } else {
            val dm = DisplayMetrics()
            @Suppress("DEPRECATION")
            wm.defaultDisplay.getRealMetrics(dm)
            Pair(dm.widthPixels, dm.heightPixels)
        }
    }

    private fun setupPhoneFrameDimensions() {
        val (sw, sh) = getScreenSize()
        val maxW = (frameCanvas.width - frameCanvas.paddingLeft - frameCanvas.paddingRight).coerceAtLeast(1)
        val maxH = (frameCanvas.height - frameCanvas.paddingTop - frameCanvas.paddingBottom).coerceAtLeast(1)

        val phoneRatio = sw.toFloat() / sh.toFloat()

        var frameW = maxW
        var frameH = (maxW / phoneRatio).toInt()

        if (frameH > maxH) {
            frameH = maxH
            frameW = (maxH * phoneRatio).toInt()
        }

        val lp = phoneScreenFrame.layoutParams as FrameLayout.LayoutParams
        lp.width = frameW
        lp.height = frameH
        lp.gravity = Gravity.CENTER
        phoneScreenFrame.layoutParams = lp

        previewScale = frameW.toFloat() / sw.toFloat()
    }

    private fun applyScaleToViews() {
        val views = listOf(dragHeader, dragGift, dragMusic, dragChat, dragBottomBar)
        for (v in views) {
            v.pivotX = 0f
            v.pivotY = 0f
            v.scaleX = previewScale
            v.scaleY = previewScale
        }
    }

    private fun getScaledDimensions(view: View): Pair<Float, Float> {
        view.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED)
        val w = if (view.measuredWidth > 0) view.measuredWidth else view.width
        val h = if (view.measuredHeight > 0) view.measuredHeight else view.height
        return Pair(w * previewScale, h * previewScale)
    }

    private fun restorePositions() {
        val s = settingsManager.settings
        val pWidth = phoneScreenFrame.width.coerceAtLeast(1)
        val pHeight = phoneScreenFrame.height.coerceAtLeast(1)

        applyScaleToViews()

        fun setPos(view: View, ratioX: Float, ratioY: Float) {
            val (vW, vH) = getScaledDimensions(view)
            val maxX = (pWidth - vW).coerceAtLeast(0f)
            val maxY = (pHeight - vH).coerceAtLeast(0f)

            view.x = (pWidth * ratioX).coerceIn(0f, maxX)
            view.y = (pHeight * ratioY).coerceIn(0f, maxY)
        }

        setPos(dragHeader, s.liveDesktopHeaderXRatio, s.liveDesktopHeaderYRatio)
        setPos(dragGift, s.liveDesktopGiftXRatio, s.liveDesktopGiftYRatio)
        setPos(dragMusic, s.liveDesktopMusicXRatio, s.liveDesktopMusicYRatio)
        setPos(dragChat, s.liveDesktopChatXRatio, s.liveDesktopChatYRatio)
        setPos(dragBottomBar, s.liveDesktopBottomBarXRatio, s.liveDesktopBottomBarYRatio)
    }

    private fun setupDraggables() {
        val s = settingsManager.settings

        makeDraggable(dragHeader) { rx, ry ->
            s.liveDesktopHeaderXRatio = rx
            s.liveDesktopHeaderYRatio = ry
        }

        makeDraggable(dragGift) { rx, ry ->
            s.liveDesktopGiftXRatio = rx
            s.liveDesktopGiftYRatio = ry
        }

        makeDraggable(dragMusic) { rx, ry ->
            s.liveDesktopMusicXRatio = rx
            s.liveDesktopMusicYRatio = ry
        }

        makeDraggable(dragChat) { rx, ry ->
            s.liveDesktopChatXRatio = rx
            s.liveDesktopChatYRatio = ry
        }

        makeDraggable(dragBottomBar) { rx, ry ->
            s.liveDesktopBottomBarXRatio = rx
            s.liveDesktopBottomBarYRatio = ry
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun makeDraggable(view: View, onSaveRatio: (ratioX: Float, ratioY: Float) -> Unit) {
        var dX = 0f
        var dY = 0f

        view.setOnTouchListener { v, event ->
            val pWidth = phoneScreenFrame.width.coerceAtLeast(1)
            val pHeight = phoneScreenFrame.height.coerceAtLeast(1)

            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    dX = v.x - event.rawX
                    dY = v.y - event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val (vW, vH) = getScaledDimensions(v)
                    val maxX = (pWidth - vW).coerceAtLeast(0f)
                    val maxY = (pHeight - vH).coerceAtLeast(0f)

                    val newX = (event.rawX + dX).coerceIn(0f, maxX)
                    val newY = (event.rawY + dY).coerceIn(0f, maxY)

                    v.x = newX
                    v.y = newY

                    val rx = (newX / pWidth.toFloat()).coerceIn(0f, 1f)
                    val ry = (newY / pHeight.toFloat()).coerceIn(0f, 1f)

                    onSaveRatio(rx, ry)
                    true
                }
                else -> false
            }
        }
    }
}
