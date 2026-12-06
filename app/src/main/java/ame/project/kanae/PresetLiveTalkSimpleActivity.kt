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
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ame.project.kanae.overlay.LiveTalkSimpleOverlayManager
import ame.project.kanae.service.PlayerForegroundService
import com.bumptech.glide.Glide
import com.google.android.material.button.MaterialButton
import java.util.Locale

class PresetLiveTalkSimpleActivity : AppCompatActivity() {

    private lateinit var settingsManager: SettingsManager
    private lateinit var frameCanvas: FrameLayout
    private lateinit var phoneScreenFrame: FrameLayout

    private lateinit var dragMarquee: View
    private lateinit var dragRank: View
    private lateinit var dragMusic: View
    private lateinit var dragGif: View

    private lateinit var tvScaleLabel: TextView
    private lateinit var seekScale: SeekBar
    private lateinit var btnScaleReset: MaterialButton

    private var selectedWidget: View? = null
    private var previewScale: Float = 1.0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_preset_live_talk_simple)

        settingsManager = SettingsManager.getInstance(applicationContext)

        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        val btnReset = findViewById<MaterialButton>(R.id.btnReset)
        val btnSave = findViewById<MaterialButton>(R.id.btnSave)
        frameCanvas = findViewById(R.id.frameCanvas)
        phoneScreenFrame = findViewById(R.id.phoneScreenFrame)

        dragMarquee = findViewById(R.id.dragMarquee)
        dragRank = findViewById(R.id.dragRank)
        dragMusic = findViewById(R.id.dragMusic)
        dragGif = findViewById(R.id.dragGif)

        tvScaleLabel = findViewById(R.id.tvScaleLabel)
        seekScale = findViewById(R.id.seekScale)
        btnScaleReset = findViewById(R.id.btnScaleReset)

        // Setup dummy rank list for canvas preview
        val rvRank = dragRank.findViewById<RecyclerView>(R.id.live_talk_rv_rank)
        if (rvRank != null) {
            val dummyRanks = listOf(
                LiveTalkSimpleOverlayManager.RankUserItem("Leva", 11051, 1),
                LiveTalkSimpleOverlayManager.RankUserItem("Zas", 999, 2),
                LiveTalkSimpleOverlayManager.RankUserItem("MDR", 212, 3)
            )
            rvRank.layoutManager = LinearLayoutManager(this)
            rvRank.adapter = LiveTalkSimpleOverlayManager.RankAdapter(dummyRanks)
        }

        // Load GIF animation in canvas preview with placeholder & error fallback
        findViewById<android.widget.ImageView>(R.id.live_talk_iv_gif)?.let { iv ->
            runCatching {
                Glide.with(this)
                    .load(R.drawable.ump_image)
                    .placeholder(R.drawable.ump_image)
                    .error(R.drawable.ump_image)
                    .into(iv)
            }
        }

        updateScaleUI()

        seekScale.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    val scale = 0.5f + (progress / 100f)
                    setWidgetScale(selectedWidget, scale)
                    val name = getWidgetName(selectedWidget)
                    tvScaleLabel.text = String.format(Locale.US, "🔍 Scale (%s): %.1fx", name, scale)
                }
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })

        btnScaleReset.setOnClickListener {
            setWidgetScale(selectedWidget, 1.0f)
            updateScaleUI()
        }

        btnBack.setOnClickListener { finish() }

        btnReset.setOnClickListener {
            val s = settingsManager.settings
            s.liveTalkMarqueeXRatio = 0.0f
            s.liveTalkMarqueeYRatio = 0.02f
            s.liveTalkRankXRatio = 0.58f
            s.liveTalkRankYRatio = 0.12f
            s.liveTalkMusicXRatio = 0.04f
            s.liveTalkMusicYRatio = 0.52f
            s.liveTalkGifXRatio = 0.65f
            s.liveTalkGifYRatio = 0.62f
            s.liveTalkScale = 1.0f
            s.liveTalkMarqueeScale = 1.0f
            s.liveTalkRankScale = 1.0f
            s.liveTalkMusicScale = 1.0f
            s.liveTalkGifScale = 1.0f
            selectedWidget = null
            updateScaleUI()
            settingsManager.saveSettings()
            restorePositions()
            Toast.makeText(this, "Preset positions & scale reset to default.", Toast.LENGTH_SHORT).show()
        }

        btnSave.setOnClickListener {
            val s = settingsManager.settings
            s.presetEnabled = true
            s.activePreset = "liveTalkSimple"
            settingsManager.saveSettings()
            val intent = Intent(this, PlayerForegroundService::class.java).apply {
                action = PlayerForegroundService.ACTION_UPDATE_PRESET
            }
            runCatching { startService(intent) }
            Toast.makeText(this, "liveTalk Simple preset positions saved & overlay enabled.", Toast.LENGTH_SHORT).show()
            finish()
        }

        frameCanvas.post {
            setupPhoneFrameDimensions()
            phoneScreenFrame.post {
                restorePositions()
                setupDraggables()
            }
        }
    }

    private fun getWidgetName(view: View?): String {
        return when (view) {
            dragMarquee -> "Banner"
            dragRank -> "Rank"
            dragMusic -> "Music"
            dragGif -> "Sticker"
            else -> "All"
        }
    }

    private fun updateScaleUI() {
        val s = settingsManager.settings
        val scale = when (selectedWidget) {
            dragMarquee -> s.liveTalkMarqueeScale
            dragRank -> s.liveTalkRankScale
            dragMusic -> s.liveTalkMusicScale
            dragGif -> s.liveTalkGifScale
            else -> s.liveTalkScale
        }
        val name = getWidgetName(selectedWidget)
        tvScaleLabel.text = String.format(Locale.US, "🔍 Scale (%s): %.1fx", name, scale)
        val progress = ((scale - 0.5f) * 100f).toInt().coerceIn(0, 150)
        seekScale.progress = progress
    }

    private fun setWidgetScale(view: View?, scale: Float) {
        val s = settingsManager.settings
        if (view == null) {
            s.liveTalkScale = scale
            s.liveTalkMarqueeScale = 1.0f
            s.liveTalkRankScale = 1.0f
            s.liveTalkMusicScale = 1.0f
            s.liveTalkGifScale = 1.0f
        } else {
            when (view) {
                dragMarquee -> s.liveTalkMarqueeScale = scale
                dragRank -> s.liveTalkRankScale = scale
                dragMusic -> s.liveTalkMusicScale = scale
                dragGif -> s.liveTalkGifScale = scale
            }
        }
        settingsManager.saveSettings()
        restorePositions()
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
        val s = settingsManager.settings

        // dragMarquee is match_parent width, so scaleX is 1f, scaleY is previewScale * marqueeScale * globalScale
        val marqueeScaleY = previewScale * s.liveTalkMarqueeScale * s.liveTalkScale
        dragMarquee.pivotX = 0f
        dragMarquee.pivotY = 0f
        dragMarquee.scaleX = 1f
        dragMarquee.scaleY = marqueeScaleY

        fun applyScale(v: View, wScale: Float) {
            val eff = previewScale * wScale * s.liveTalkScale
            v.pivotX = 0f
            v.pivotY = 0f
            v.scaleX = eff
            v.scaleY = eff
        }

        applyScale(dragRank, s.liveTalkRankScale)
        applyScale(dragMusic, s.liveTalkMusicScale)
        applyScale(dragGif, s.liveTalkGifScale)
    }

    private fun getScaledDimensions(view: View): Pair<Float, Float> {
        val s = settingsManager.settings
        val wScale = when (view) {
            dragMarquee -> s.liveTalkMarqueeScale * s.liveTalkScale
            dragRank -> s.liveTalkRankScale * s.liveTalkScale
            dragMusic -> s.liveTalkMusicScale * s.liveTalkScale
            dragGif -> s.liveTalkGifScale * s.liveTalkScale
            else -> s.liveTalkScale
        }
        val effScale = previewScale * wScale
        view.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED)
        val w = if (view.measuredWidth > 0) view.measuredWidth else view.width
        val h = if (view.measuredHeight > 0) view.measuredHeight else view.height
        return Pair(w * effScale, h * effScale)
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

        // Marquee spans full width starting at X = 0
        dragMarquee.x = 0f
        val marqueeH = (if (dragMarquee.height > 0) dragMarquee.height else dragMarquee.measuredHeight) * previewScale * s.liveTalkMarqueeScale * s.liveTalkScale
        val maxMarqueeY = (pHeight - marqueeH).coerceAtLeast(0f)
        dragMarquee.y = (pHeight * s.liveTalkMarqueeYRatio).coerceIn(0f, maxMarqueeY)

        setPos(dragRank, s.liveTalkRankXRatio, s.liveTalkRankYRatio)
        setPos(dragMusic, s.liveTalkMusicXRatio, s.liveTalkMusicYRatio)
        setPos(dragGif, s.liveTalkGifXRatio, s.liveTalkGifYRatio)
    }

    private fun setupDraggables() {
        val s = settingsManager.settings

        makeMarqueeDraggable(dragMarquee) { ry ->
            s.liveTalkMarqueeXRatio = 0f
            s.liveTalkMarqueeYRatio = ry
        }

        makeDraggable(dragRank) { rx, ry ->
            s.liveTalkRankXRatio = rx
            s.liveTalkRankYRatio = ry
        }

        makeDraggable(dragMusic) { rx, ry ->
            s.liveTalkMusicXRatio = rx
            s.liveTalkMusicYRatio = ry
        }

        makeDraggable(dragGif) { rx, ry ->
            s.liveTalkGifXRatio = rx
            s.liveTalkGifYRatio = ry
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun makeMarqueeDraggable(view: View, onSaveRatioY: (ratioY: Float) -> Unit) {
        var dY = 0f

        view.setOnTouchListener { v, event ->
            val pHeight = phoneScreenFrame.height.coerceAtLeast(1)

            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    selectedWidget = v
                    updateScaleUI()
                    dY = v.y - event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val s = settingsManager.settings
                    val marqueeH = (if (v.height > 0) v.height else v.measuredHeight) * previewScale * s.liveTalkMarqueeScale * s.liveTalkScale
                    val maxY = (pHeight - marqueeH).coerceAtLeast(0f)

                    val newY = (event.rawY + dY).coerceIn(0f, maxY)
                    v.y = newY

                    val ry = (newY / pHeight.toFloat()).coerceIn(0f, 1f)
                    onSaveRatioY(ry)
                    true
                }
                else -> false
            }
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
                    selectedWidget = v
                    updateScaleUI()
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
