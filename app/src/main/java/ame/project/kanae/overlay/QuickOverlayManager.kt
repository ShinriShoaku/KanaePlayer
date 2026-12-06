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

package ame.project.kanae.overlay

import android.content.Context
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.VelocityTracker
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.view.WindowManager
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ame.project.kanae.R
import ame.project.kanae.opengl.AnimationEffect
import ame.project.kanae.opengl.QuickAnimationView
import com.bumptech.glide.Glide
import kotlin.math.abs

data class SoundButtonConfig(
    val id: String,
    val label: String,
    val audioUri: String?,
    var reactionText: String? = null,
    val reactionImageUri: String? = null,
    val layoutType: Int = 0,
    val autoHide: Boolean = true,
    val audioDurationMs: Long = 0,
    var posX: Int = 0,
    var posY: Int = 0,
    var scale: Float = 1.0f,
    val mappingType: Int = 0 // 0: Sound, 1: Overlay, 2: Animation
)

class QuickOverlayManager(private val context: Context) {
    private val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

    // Floating bubble window (Window 1)
    private var bubbleView: View? = null
    private var bubbleLp: WindowManager.LayoutParams? = null
    private var btnMinimized: View? = null
    private var gestureHelper: OverlayGestureHelper? = null

    // Bottom sheet overlay window (Window 2)
    private var sheetView: View? = null
    private var sheetLp: WindowManager.LayoutParams? = null
    private var panelExpanded: View? = null
    private var panelNormalContent: View? = null
    private var panelSettings: View? = null
    private var rvButtons: RecyclerView? = null

    private var isExpanded = false
    private var isSettingsLocked = false
    private var lastMinimizedX = 0
    private var lastMinimizedY = 500

    private var sheetPreDrawListener: ViewTreeObserver.OnPreDrawListener? = null
    private var panelGravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
    private var autoHideEnabled = true

    private var soundButtons = mutableListOf<SoundButtonConfig>()
    var onSoundClicked: ((SoundButtonConfig) -> Unit)? = null
    var onPositionUpdated: ((String, Int, Int) -> Unit)? = null
    var onTextUpdated: ((String, String) -> Unit)? = null
    var onScaleUpdated: ((String, Float) -> Unit)? = null
    var onEditRequested: ((String) -> Unit)? = null
    var onOverlayStatusChanged: ((Boolean) -> Unit)? = null

    private var activeReactions = mutableMapOf<String, ReactionState>()
    private var adjustingButtonId: String? = null

    // Direct Overlay Views (AFK & Bentar)
    private var afkOverlayView: View? = null
    private var bentarOverlayView: View? = null
    private var bentarLp: WindowManager.LayoutParams? = null

    private class ReactionState(
        val wrapper: FrameLayout,
        val content: View,
        val lp: WindowManager.LayoutParams,
        val gestureHelper: OverlayGestureHelper
    )

    fun setAutoHide(enabled: Boolean) {
        autoHideEnabled = enabled
    }

    fun showEffect(effect: AnimationEffect) {
        val themed = android.view.ContextThemeWrapper(context, R.style.Theme_YTTikTokPlayer)
        val animView = QuickAnimationView(themed)
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        try {
            wm.addView(animView, params)
            animView.startAnimation(effect)
            animView.postDelayed({ try { wm.removeView(animView) } catch (_: Exception) {} }, 3000)
        } catch (e: Exception) { e.printStackTrace() }
    }

    fun showAnimation(config: SoundButtonConfig) {
        val effects = AnimationEffect.entries
        val selectedEffect = if (config.layoutType in effects.indices) effects[config.layoutType] else AnimationEffect.BURST
        showEffect(selectedEffect)
    }

    fun setPosition(position: String) {
        panelGravity = when (position.uppercase()) {
            "TOP" -> Gravity.TOP or Gravity.CENTER_HORIZONTAL
            "BOTTOM" -> Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            else -> Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
        }
        if (isExpanded) updateExpandedPosition()
    }

    fun updateButtons(list: List<SoundButtonConfig>) {
        soundButtons.clear()
        soundButtons.addAll(list)
        rvButtons?.adapter?.notifyDataSetChanged()
        sheetView?.findViewById<View>(R.id.tv_empty_hint)?.visibility = if (soundButtons.isEmpty()) View.VISIBLE else View.GONE

        soundButtons.forEach { cfg ->
            if (activeReactions.containsKey(cfg.id)) {
                refreshActiveReaction(cfg)
            }
        }
    }

    private fun applyCardStyle(card: com.google.android.material.card.MaterialCardView?, tv: TextView?, layoutType: Int) {
        if (card == null) return
        val density = context.resources.displayMetrics.density
        tv?.setShadowLayer(0f, 0f, 0f, 0)
        when (layoutType) {
            1 -> { // Sketch
                card.setCardBackgroundColor(android.graphics.Color.WHITE)
                card.strokeColor = android.graphics.Color.BLACK
                card.strokeWidth = (4 * density).toInt()
                card.cardElevation = 0f
                tv?.setTextColor(android.graphics.Color.BLACK)
            }
            2 -> { // Glass
                card.setCardBackgroundColor(android.graphics.Color.parseColor("#33FFFFFF"))
                card.strokeColor = android.graphics.Color.parseColor("#66FFFFFF")
                card.strokeWidth = (1 * density).toInt()
                card.cardElevation = 0f
                tv?.setTextColor(android.graphics.Color.WHITE)
            }
            3 -> { // Transparent
                card.setCardBackgroundColor(android.graphics.Color.TRANSPARENT)
                card.strokeWidth = 0
                card.cardElevation = 0f
                tv?.setTextColor(android.graphics.Color.WHITE)
                tv?.setShadowLayer(4f, 2f, 2f, android.graphics.Color.BLACK)
            }
            else -> { // 0: Default (Dark pill)
                card.setCardBackgroundColor(android.graphics.Color.parseColor("#CC121212"))
                card.strokeColor = android.graphics.Color.parseColor("#33FFFFFF")
                card.strokeWidth = (1 * density).toInt()
                card.cardElevation = (6 * density)
                tv?.setTextColor(android.graphics.Color.WHITE)
            }
        }
    }

    private fun refreshActiveReaction(config: SoundButtonConfig) {
        val state = activeReactions[config.id] ?: return
        val tv = state.content.findViewById<TextView>(R.id.reaction_text)
        val iv = state.content.findViewById<ImageView>(R.id.reaction_image)
        val card = state.content as? com.google.android.material.card.MaterialCardView

        applyCardStyle(card, tv, config.layoutType)

        if (config.reactionText != null) {
            tv?.visibility = View.VISIBLE
            tv?.text = config.reactionText
        } else {
            tv?.visibility = View.GONE
        }
        if (config.reactionImageUri != null) {
            iv?.visibility = View.VISIBLE
            Glide.with(context).load(config.reactionImageUri).into(iv)
        } else {
            iv?.visibility = View.GONE
        }

        applyScaleInternal(state, config.scale)
    }

    fun show() {
        if (bubbleView != null || sheetView != null) return
        val themed = android.view.ContextThemeWrapper(context, R.style.Theme_YTTikTokPlayer)

        // 1. Floating Bubble Window (Window terpisah untuk icon kecil)
        val bView = LayoutInflater.from(themed).inflate(R.layout.overlay_quick_sound, null)
        bubbleView = bView
        btnMinimized = bView.findViewById(R.id.btn_minimized)
        bView.findViewById<View>(R.id.panel_expanded)?.visibility = View.GONE
        btnMinimized?.visibility = View.VISIBLE

        bubbleLp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = lastMinimizedX
            y = lastMinimizedY
        }

        gestureHelper = OverlayGestureHelper(bView, bubbleLp!!, wm, onSingleTap = { toggleExpand() }).also {
            it.onInteraction = { if (!isExpanded) snapToEdge() }
            btnMinimized?.setOnTouchListener(it)
        }
        wm.addView(bView, bubbleLp)

        // 2. Bottom Sheet Overlay Window (Window terpisah untuk panel bottom sheet full-screen)
        val sView = LayoutInflater.from(themed).inflate(R.layout.overlay_quick_sound, null)
        sheetView = sView
        panelExpanded = sView.findViewById(R.id.panel_expanded)
        panelNormalContent = sView.findViewById(R.id.panel_normal_content)
        panelSettings = sView.findViewById(R.id.panel_settings)
        rvButtons = sView.findViewById(R.id.rv_sound_buttons)
        sView.findViewById<View>(R.id.btn_minimized)?.visibility = View.GONE

        val spanCount = context.resources.getInteger(R.integer.quick_overlay_span_count)
        rvButtons?.layoutManager = GridLayoutManager(themed, spanCount)
        rvButtons?.adapter = SoundButtonAdapter()
        sView.findViewById<View>(R.id.tv_empty_hint)?.visibility = if (soundButtons.isEmpty()) View.VISIBLE else View.GONE

        sheetLp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            x = 0; y = 0
        }

        setupDragToDismiss(sView)

        // OnClick Action Icons di Header Bottom Sheet
        sView.findViewById<View>(R.id.btn_effect_stardust)?.setOnClickListener {
            showEffect(AnimationEffect.STARDUST)
        }
        sView.findViewById<View>(R.id.btn_effect_snow)?.setOnClickListener {
            showEffect(AnimationEffect.SNOW)
        }
        sView.findViewById<View>(R.id.btn_effect_bubbles)?.setOnClickListener {
            showEffect(AnimationEffect.BUBBLES)
        }
        sView.findViewById<View>(R.id.btn_toggle_overlay_status)?.setOnClickListener {
            hide()
        }
        sView.findViewById<View>(R.id.btn_overlay_afk)?.setOnClickListener {
            toggleAfkOverlay()
        }
        sView.findViewById<View>(R.id.btn_overlay_bentar)?.setOnClickListener {
            toggleBentarOverlay()
        }

        sView.setOnTouchListener { _, event ->
            if (isExpanded) {
                val rect = android.graphics.Rect()
                panelExpanded?.getGlobalVisibleRect(rect)
                val isInside = rect.contains(event.rawX.toInt(), event.rawY.toInt())

                if (isSettingsLocked) {
                    // Ketika terkunci di mode edit settings:
                    // Sentuhan di luar panel bottom sheet TIDAK akan menutup bottom sheet,
                    // dan return false agar event sentuhan diteruskan ke overlay reaksi di layar.
                    return@setOnTouchListener false
                }

                if (event.action == MotionEvent.ACTION_OUTSIDE || (!isInside && event.action == MotionEvent.ACTION_DOWN)) {
                    collapsePanel(animate = true)
                    return@setOnTouchListener true
                }
            }
            false
        }

        sView.visibility = View.GONE
        wm.addView(sView, sheetLp)
        onOverlayStatusChanged?.invoke(true)
    }

    /**
     * Drag header ke bawah untuk menutup bottom sheet.
     */
    private fun setupDragToDismiss(view: View) {
        val dragHeader = view.findViewById<View>(R.id.bs_header_drag_area) ?: return
        val touchSlop = ViewConfiguration.get(context).scaledTouchSlop

        var downRawY = 0f
        var startTranslation = 0f
        var dragging = false
        var tracker: VelocityTracker? = null

        dragHeader.setOnTouchListener { v, event ->
            val panel = panelExpanded
            if (!isExpanded || panel == null || isSettingsLocked) return@setOnTouchListener false

            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    panel.animate().cancel()
                    downRawY = event.rawY
                    startTranslation = panel.translationY
                    dragging = false
                    tracker?.recycle()
                    tracker = VelocityTracker.obtain().also { it.addRawMovement(event) }
                    v.parent?.requestDisallowInterceptTouchEvent(true)
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    tracker?.addRawMovement(event)
                    val dy = event.rawY - downRawY
                    if (!dragging && abs(dy) > touchSlop) dragging = true
                    if (dragging) {
                        panel.translationY = (startTranslation + dy).coerceAtLeast(0f)
                    }
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    tracker?.addRawMovement(event)
                    tracker?.computeCurrentVelocity(1000)
                    val velocityY = tracker?.yVelocity ?: 0f
                    tracker?.recycle()
                    tracker = null

                    if (dragging) {
                        val height = if (panel.height > 0) panel.height else 800
                        val shouldDismiss = event.actionMasked == MotionEvent.ACTION_UP &&
                                (panel.translationY > height * 0.25f || velocityY > 1200f)
                        if (shouldDismiss) {
                            panel.animate()
                                .translationY(hiddenOffset(panel))
                                .setDuration(180)
                                .setInterpolator(AccelerateInterpolator())
                                .withEndAction { finishCollapse() }
                                .start()
                        } else {
                            panel.animate()
                                .translationY(0f)
                                .setDuration(180)
                                .setInterpolator(DecelerateInterpolator())
                                .start()
                        }
                    } else if (event.actionMasked == MotionEvent.ACTION_UP) {
                        v.performClick()
                    }
                    dragging = false
                    true
                }
                else -> false
            }
        }
    }

    private fun VelocityTracker.addRawMovement(event: MotionEvent) {
        val copy = MotionEvent.obtain(event)
        copy.setLocation(event.rawX, event.rawY)
        addMovement(copy)
        copy.recycle()
    }

    fun showReaction(config: SoundButtonConfig, isAdjustMode: Boolean = false) {
        activeReactions[config.id]?.let {
            val isCurrentAdjusting = adjustingButtonId == config.id
            try { wm.removeView(it.wrapper) } catch (_: Exception) {}
            activeReactions.remove(config.id)

            if (!isAdjustMode) {
                if (isCurrentAdjusting) {
                    adjustingButtonId = null
                    isSettingsLocked = false
                    onPositionUpdated?.invoke(config.id, config.posX, config.posY)
                } else {
                    rvButtons?.adapter?.notifyDataSetChanged()
                    return
                }
            }
        }

        if (config.reactionText == null && config.reactionImageUri == null) {
            if (isAdjustMode) {
                config.reactionText = "TEXT"
            } else {
                rvButtons?.adapter?.notifyDataSetChanged()
                return
            }
        }

        if (isAdjustMode) {
            adjustingButtonId = config.id
        }

        val themed = android.view.ContextThemeWrapper(context, R.style.Theme_YTTikTokPlayer)
        val container = FrameLayout(themed)
        val content = LayoutInflater.from(themed).inflate(R.layout.overlay_quick_reaction, container, false)
        container.addView(content)
        container.clipChildren = false
        container.clipToPadding = false

        val tv = content.findViewById<TextView>(R.id.reaction_text)
        val iv = content.findViewById<ImageView>(R.id.reaction_image)
        val card = content as? com.google.android.material.card.MaterialCardView
        content.findViewById<View>(R.id.btn_edit_text).visibility = View.GONE

        applyCardStyle(card, tv, config.layoutType)

        if (config.reactionText != null) {
            tv.visibility = View.VISIBLE
            tv.text = config.reactionText
        }
        if (config.reactionImageUri != null) {
            iv.visibility = View.VISIBLE
            Glide.with(context).load(config.reactionImageUri).into(iv)
        }

        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                    (if (isAdjustMode) 0 else WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE),
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = if (config.posX != 0) config.posX else 100
            y = if (config.posY != 0) config.posY else 200
        }

        val reactionGestureHelper = OverlayGestureHelper(container, lp, wm).apply {
            currentScale = config.scale
            onInteraction = {
                config.posX = lp.x
                config.posY = lp.y
                config.scale = currentScale
                onPositionUpdated?.invoke(config.id, lp.x, lp.y)
                onScaleUpdated?.invoke(config.id, currentScale)
            }
        }

        if (isAdjustMode) {
            container.setOnTouchListener(reactionGestureHelper)
        }

        try {
            wm.addView(container, lp)
            val state = ReactionState(container, content, lp, reactionGestureHelper)
            activeReactions[config.id] = state

            content.post { applyScaleInternal(state, config.scale) }

            rvButtons?.adapter?.notifyDataSetChanged()
            if (config.autoHide && !isAdjustMode) {
                val delay = if (config.audioDurationMs > 0) config.audioDurationMs else 10000L
                container.postDelayed({
                    try {
                        wm.removeView(container)
                        activeReactions.remove(config.id)
                        rvButtons?.adapter?.notifyDataSetChanged()
                    } catch (_: Exception) {}
                }, delay)
            }
        } catch (e: Exception) { e.printStackTrace() }
    }

    private fun startEditingSettings(config: SoundButtonConfig) {
        isSettingsLocked = true
        adjustingButtonId = config.id

        showReaction(config, isAdjustMode = true)

        panelNormalContent?.visibility = View.GONE
        panelSettings?.visibility = View.VISIBLE

        val etText = sheetView?.findViewById<EditText>(R.id.et_edit_reaction_text)
        val seekScale = sheetView?.findViewById<SeekBar>(R.id.seek_edit_scale)
        val tvScale = sheetView?.findViewById<TextView>(R.id.tv_edit_scale_value)
        val btnZoomOut = sheetView?.findViewById<ImageButton>(R.id.btn_edit_zoom_out)
        val btnZoomIn = sheetView?.findViewById<ImageButton>(R.id.btn_edit_zoom_in)
        val btnSave = sheetView?.findViewById<View>(R.id.btn_save_settings)
        val btnFull = sheetView?.findViewById<View>(R.id.btn_edit_full_details)
        val tvTitle = sheetView?.findViewById<TextView>(R.id.tv_settings_title)

        tvTitle?.text = "EDIT: ${config.label.uppercase()}"
        etText?.setText(config.reactionText ?: "")

        (etText?.tag as? android.text.TextWatcher)?.let { etText.removeTextChangedListener(it) }
        val watcher = object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val text = s?.toString()?.trim()
                val newText = if (text.isNullOrEmpty()) null else text
                config.reactionText = newText
                if (activeReactions.containsKey(config.id)) {
                    refreshActiveReaction(config)
                } else if (newText != null || config.reactionImageUri != null) {
                    showReaction(config, isAdjustMode = true)
                }
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        }
        etText?.tag = watcher
        etText?.addTextChangedListener(watcher)

        fun updateScaleUI(newScale: Float) {
            val clamped = (Math.round(newScale * 10f) / 10f).coerceIn(0.5f, 3.0f)
            config.scale = clamped
            applyScale(config)
            tvScale?.text = String.format(java.util.Locale.US, "%.1fx", clamped)
            val progress = ((clamped - 0.5f) * 100f).toInt().coerceIn(0, 250)
            if (seekScale?.progress != progress) {
                seekScale?.progress = progress
            }
        }

        tvScale?.text = String.format(java.util.Locale.US, "%.1fx", config.scale)
        seekScale?.progress = ((config.scale - 0.5f) * 100f).toInt().coerceIn(0, 250)

        seekScale?.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    val scale = (Math.round((0.5f + (progress / 100f)) * 10f) / 10f).coerceIn(0.5f, 3.0f)
                    config.scale = scale
                    applyScale(config)
                    tvScale?.text = String.format(java.util.Locale.US, "%.1fx", scale)
                }
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })

        btnZoomOut?.setOnClickListener {
            updateScaleUI(config.scale - 0.1f)
        }

        btnZoomIn?.setOnClickListener {
            updateScaleUI(config.scale + 0.1f)
        }

        btnSave?.setOnClickListener {
            val latestConfig = soundButtons.find { it.id == config.id } ?: config
            val newText = etText?.text?.toString()?.trim()
            latestConfig.reactionText = if (newText.isNullOrEmpty()) null else newText
            latestConfig.scale = config.scale
            latestConfig.posX = config.posX
            latestConfig.posY = config.posY

            onTextUpdated?.invoke(latestConfig.id, latestConfig.reactionText ?: "")
            onScaleUpdated?.invoke(latestConfig.id, latestConfig.scale)
            onPositionUpdated?.invoke(latestConfig.id, latestConfig.posX, latestConfig.posY)

            // Re-apply reaction in normal mode (non-touchable, auto-hide, non-moveable)
            showReaction(latestConfig, isAdjustMode = false)

            isSettingsLocked = false
            adjustingButtonId = null

            panelSettings?.visibility = View.GONE
            panelNormalContent?.visibility = View.VISIBLE
            rvButtons?.adapter?.notifyDataSetChanged()
        }

        btnFull?.setOnClickListener {
            onEditRequested?.invoke(config.id)
        }
    }

    private fun applyScaleInternal(state: ReactionState, scale: Float) {
        state.content.pivotX = 0f
        state.content.pivotY = 0f
        state.content.scaleX = scale
        state.content.scaleY = scale

        state.content.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED)
        val w = state.content.measuredWidth
        val h = state.content.measuredHeight

        if (w > 0 && h > 0) {
            state.gestureHelper.currentScale = scale
            state.gestureHelper.updateBaseSize(w, h)

            val buffer = (16 * context.resources.displayMetrics.density).toInt()
            state.lp.width += buffer
            state.lp.height += buffer
            try { wm.updateViewLayout(state.wrapper, state.lp) } catch (_: Exception) {}
        }
    }

    fun applyScale(config: SoundButtonConfig) {
        val state = activeReactions[config.id] ?: return
        applyScaleInternal(state, config.scale)
        onScaleUpdated?.invoke(config.id, config.scale)
    }

    private fun snapToEdge() {
        if (isExpanded) return
        val lp = bubbleLp ?: return
        val screenWidth = context.resources.displayMetrics.widthPixels
        lp.x = if (lp.x < screenWidth / 2) 0 else screenWidth - (btnMinimized?.width ?: 0)
        lastMinimizedX = lp.x; lastMinimizedY = lp.y
        try { wm.updateViewLayout(bubbleView, lp) } catch (_: Exception) {}
    }

    // ───────────────────────── Bottom sheet ─────────────────────────

    private fun dp(value: Int): Float = value * context.resources.displayMetrics.density

    private fun hiddenOffset(panel: View): Float {
        val h = if (panel.height > 0) panel.height else if (panel.measuredHeight > 0) panel.measuredHeight else 800
        return h + dp(32)
    }

    private fun cancelPendingExpand() {
        sheetPreDrawListener?.let { l ->
            sheetView?.viewTreeObserver?.takeIf { it.isAlive }?.removeOnPreDrawListener(l)
        }
        sheetPreDrawListener = null
    }

    private fun expandPanel() {
        if (isExpanded) return
        val sheet = sheetView ?: return
        val panel = panelExpanded ?: return

        bubbleLp?.let { lastMinimizedX = it.x; lastMinimizedY = it.y }

        isExpanded = true
        cancelPendingExpand()
        panel.animate().cancel()

        // Sembunyikan floating bubble window
        bubbleView?.visibility = View.GONE

        // Tampilkan bottom sheet window
        sheet.visibility = View.VISIBLE
        panel.translationY = 0f
        panel.visibility = View.INVISIBLE

        val listener = object : ViewTreeObserver.OnPreDrawListener {
            override fun onPreDraw(): Boolean {
                val vto = sheet.viewTreeObserver
                if (vto.isAlive) vto.removeOnPreDrawListener(this)
                sheetPreDrawListener = null
                if (!isExpanded) return true

                panel.translationY = hiddenOffset(panel)
                panel.visibility = View.VISIBLE
                panel.animate()
                    .translationY(0f)
                    .setDuration(280)
                    .setInterpolator(DecelerateInterpolator(1.6f))
                    .start()
                return true
            }
        }
        sheetPreDrawListener = listener
        sheet.viewTreeObserver.addOnPreDrawListener(listener)
        sheet.requestLayout()
    }

    private fun collapsePanel(animate: Boolean = true) {
        if (!isExpanded || isSettingsLocked) return
        cancelPendingExpand()

        val panel = panelExpanded
        if (panel == null) {
            finishCollapse()
            return
        }
        panel.animate().cancel()

        if (animate && panel.visibility == View.VISIBLE) {
            panel.animate()
                .translationY(hiddenOffset(panel))
                .setDuration(200)
                .setInterpolator(AccelerateInterpolator())
                .withEndAction { finishCollapse() }
                .start()
        } else {
            finishCollapse()
        }
    }

    private fun finishCollapse() {
        if (!isExpanded || isSettingsLocked) return
        isExpanded = false
        val panel = panelExpanded
        panel?.visibility = View.GONE
        panel?.translationY = 0f

        sheetView?.visibility = View.GONE
        bubbleView?.visibility = View.VISIBLE
    }

    private fun toggleExpand() {
        if (isExpanded) {
            collapsePanel(animate = true)
        } else {
            expandPanel()
        }
    }

    private fun updateExpandedPosition() {
        val spanCount = context.resources.getInteger(R.integer.quick_overlay_span_count)
        (rvButtons?.layoutManager as? GridLayoutManager)?.spanCount = spanCount
    }

    fun hide() {
        val wasShowing = isShowing()
        cancelPendingExpand()
        panelExpanded?.animate()?.cancel()
        btnMinimized?.animate()?.cancel()
        afkOverlayView?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        bentarOverlayView?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        afkOverlayView = null
        bentarOverlayView = null
        bentarLp = null
        isSettingsLocked = false
        adjustingButtonId = null
        panelNormalContent = null
        panelSettings = null
        bubbleView?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        sheetView?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        bubbleView = null
        sheetView = null
        panelExpanded = null
        btnMinimized = null
        rvButtons = null
        isExpanded = false
        if (wasShowing) {
            onOverlayStatusChanged?.invoke(false)
        }
    }

    private fun toggleAfkOverlay() {
        if (afkOverlayView != null) {
            try { wm.removeView(afkOverlayView) } catch (_: Exception) {}
            afkOverlayView = null
            return
        }

        val themed = android.view.ContextThemeWrapper(context, R.style.Theme_YTTikTokPlayer)
        val container = FrameLayout(themed)
        val iv = ImageView(themed).apply {
            setImageResource(R.drawable.afk)
            scaleType = ImageView.ScaleType.FIT_CENTER
            adjustViewBounds = true
        }
        val dp220 = (220 * context.resources.displayMetrics.density).toInt()
        val lpView = FrameLayout.LayoutParams(dp220, dp220).apply {
            gravity = Gravity.CENTER
        }
        container.addView(iv, lpView)
        container.setOnClickListener { toggleAfkOverlay() }

        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
        }

        try {
            wm.addView(container, lp)
            afkOverlayView = container
        } catch (e: Exception) { e.printStackTrace() }
    }

    private fun toggleBentarOverlay() {
        if (bentarOverlayView != null) {
            try { wm.removeView(bentarOverlayView) } catch (_: Exception) {}
            bentarOverlayView = null
            bentarLp = null
            return
        }

        val themed = android.view.ContextThemeWrapper(context, R.style.Theme_YTTikTokPlayer)
        val container = FrameLayout(themed)
        val iv = ImageView(themed).apply {
            scaleType = ImageView.ScaleType.FIT_CENTER
            adjustViewBounds = true
        }
        val dp180 = (180 * context.resources.displayMetrics.density).toInt()
        val lpView = FrameLayout.LayoutParams(dp180, dp180).apply {
            gravity = Gravity.CENTER
        }
        container.addView(iv, lpView)

        Glide.with(context).asGif().load(R.drawable.bentar).into(iv)

        val screenWidth = context.resources.displayMetrics.widthPixels
        val screenHeight = context.resources.displayMetrics.heightPixels

        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = (screenWidth / 2) - (dp180 / 2)
            y = (screenHeight / 2) - (dp180 / 2)
        }
        bentarLp = lp

        val bentarGestureHelper = OverlayGestureHelper(container, lp, wm)
        container.setOnTouchListener(bentarGestureHelper)

        try {
            wm.addView(container, lp)
            bentarOverlayView = container
        } catch (e: Exception) { e.printStackTrace() }
    }

    fun isShowing(): Boolean = bubbleView != null || sheetView != null

    private inner class SoundButtonAdapter : RecyclerView.Adapter<SoundButtonAdapter.VH>() {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            return VH(LayoutInflater.from(parent.context).inflate(R.layout.item_sound_button, parent, false))
        }
        override fun onBindViewHolder(holder: VH, position: Int) {
            val cfg = soundButtons[position]
            holder.tvLabel.text = cfg.label
            val isActive = activeReactions.containsKey(cfg.id)
            val isAdjusting = adjustingButtonId == cfg.id
            val card = holder.itemView as com.google.android.material.card.MaterialCardView
            if (isAdjusting) {
                card.setCardBackgroundColor(android.graphics.Color.parseColor("#FFF8E1"))
                card.strokeColor = android.graphics.Color.parseColor("#FFC107")
            } else if (isActive) {
                card.setCardBackgroundColor(android.graphics.Color.parseColor("#E8F5E9"))
                card.strokeColor = android.graphics.Color.parseColor("#4CAF50")
            } else {
                card.setCardBackgroundColor(android.graphics.Color.parseColor("#F4F4F6"))
                card.strokeColor = android.graphics.Color.parseColor("#E0E0E6")
            }
            holder.itemView.setOnClickListener {
                if (isSettingsLocked) return@setOnClickListener
                if (adjustingButtonId != null && adjustingButtonId != cfg.id) return@setOnClickListener
                when (cfg.mappingType) {
                    0 -> onSoundClicked?.invoke(cfg)
                    1 -> showReaction(cfg, isAdjustMode = false)
                    2 -> showAnimation(cfg)
                }
            }
            holder.itemView.setOnLongClickListener {
                if (isSettingsLocked) return@setOnLongClickListener true
                if (cfg.mappingType == 1) {
                    startEditingSettings(cfg)
                }
                true
            }
        }
        override fun getItemCount() = soundButtons.size
        inner class VH(v: View) : RecyclerView.ViewHolder(v) {
            val tvLabel: TextView = v.findViewById(R.id.tv_sound_label)
        }
    }
}
