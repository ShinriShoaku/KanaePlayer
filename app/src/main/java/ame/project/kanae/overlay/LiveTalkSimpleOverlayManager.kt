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
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.DisplayMetrics
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ame.project.kanae.R
import ame.project.kanae.SettingsManager
import ame.project.kanae.model.Song
import com.bumptech.glide.Glide
import kotlinx.coroutines.CoroutineScope
import java.util.Locale

class LiveTalkSimpleOverlayManager(
    context: Context,
    private val scope: CoroutineScope,
    private val onClose: () -> Unit
) {
    private val context = context.applicationContext
    private val wm: WindowManager =
        this.context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

    // 4 Floating Overlay Window Views
    private var marqueeView: View? = null
    private var rankView: View? = null
    private var musicView: View? = null
    private var gifView: View? = null

    // Inner View References
    private var tvMarquee: TextView? = null
    private var rvRank: RecyclerView? = null
    private var rankAdapter: RankAdapter? = null
    private val rankList = mutableListOf<RankUserItem>()

    private var tvMusicTitle: TextView? = null
    private var tvMusicCounter: TextView? = null
    private var progressBarMusic: ProgressBar? = null

    private var ivGif: ImageView? = null

    var isShowing: Boolean = false
        private set

    private val mainHandler = Handler(Looper.getMainLooper())

    data class RankUserItem(
        val username: String,
        var score: Int,
        val rankNum: Int
    )

    private fun getScreenSize(): Pair<Int, Int> {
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

    fun show() {
        if (isShowing) return

        val (sw, sh) = getScreenSize()
        val s = SettingsManager.getInstance(context).settings
        val themed = android.view.ContextThemeWrapper(context, R.style.Theme_YTTikTokPlayer)
        val inflater = LayoutInflater.from(themed)

        // Initial default sample rank users
        if (rankList.isEmpty()) {
            rankList.add(RankUserItem("のんちゃん", 11051, 1))
            rankList.add(RankUserItem("コモリウタ", 999, 2))
            rankList.add(RankUserItem("Gurfyy", 212, 3))
            rankList.add(RankUserItem("ノエル", 137, 4))
            rankList.add(RankUserItem("shainrulizwan", 11, 5))
        }

        // 1. Top Marquee Running Banner View
        val vMarquee = inflater.inflate(R.layout.overlay_preset_talk_marquee, null)
        marqueeView = vMarquee
        tvMarquee = vMarquee.findViewById(R.id.live_talk_tv_marquee)
        tvMarquee?.text = s.liveTalkMarqueeText
        tvMarquee?.isSelected = true // Triggers continuous marquee scrolling

        // 2. Top-Right Rank Leaderboard View
        val vRank = inflater.inflate(R.layout.overlay_preset_talk_rank, null)
        rankView = vRank
        rvRank = vRank.findViewById(R.id.live_talk_rv_rank)
        setupRankRecycler()
        rankAdapter?.notifyDataSetChanged()

        // 3. Music Player Card View
        val vMusic = inflater.inflate(R.layout.overlay_preset_talk_music, null)
        musicView = vMusic
        tvMusicTitle = vMusic.findViewById(R.id.live_talk_music_title)
        tvMusicCounter = vMusic.findViewById(R.id.live_talk_music_counter)
        progressBarMusic = vMusic.findViewById(R.id.live_talk_music_progress)

        // 4. Bottom Right GIF Sticker View
        val vGif = inflater.inflate(R.layout.overlay_preset_talk_gif, null)
        gifView = vGif
        ivGif = vGif.findViewById(R.id.live_talk_iv_gif)
        ivGif?.let { iv ->
            runCatching {
                Glide.with(context)
                    .load(R.drawable.ump_image)
                    .placeholder(R.drawable.ump_image)
                    .error(R.drawable.ump_image)
                    .into(iv)
            }
        }

        // Calculate positions based on saved relative ratios
        val maxBoundX = (sw - 10).coerceAtLeast(0)
        val maxBoundY = (sh - 10).coerceAtLeast(0)

        val marqueeY = (sh * s.liveTalkMarqueeYRatio).toInt().coerceIn(0, maxBoundY)

        val rankX = (sw * s.liveTalkRankXRatio).toInt().coerceIn(0, maxBoundX)
        val rankY = (sh * s.liveTalkRankYRatio).toInt().coerceIn(0, maxBoundY)

        val musicX = (sw * s.liveTalkMusicXRatio).toInt().coerceIn(0, maxBoundX)
        val musicY = (sh * s.liveTalkMusicYRatio).toInt().coerceIn(0, maxBoundY)

        val gifX = (sw * s.liveTalkGifXRatio).toInt().coerceIn(0, maxBoundX)
        val gifY = (sh * s.liveTalkGifYRatio).toInt().coerceIn(0, maxBoundY)

        val marqueeScaleY = s.liveTalkMarqueeScale * s.liveTalkScale
        val rankScale = s.liveTalkRankScale * s.liveTalkScale
        val musicScale = s.liveTalkMusicScale * s.liveTalkScale
        val gifScale = s.liveTalkGifScale * s.liveTalkScale

        fun wrapContainer(child: View, isMatchWidth: Boolean = false): FrameLayout {
            return FrameLayout(context).apply {
                clipChildren = false
                clipToPadding = false
                val lp = FrameLayout.LayoutParams(
                    if (isMatchWidth) FrameLayout.LayoutParams.MATCH_PARENT else FrameLayout.LayoutParams.WRAP_CONTENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT
                )
                addView(child, lp)
            }
        }

        fun prepareScaledView(child: View, scaleX: Float, scaleY: Float): Pair<Int, Int> {
            child.pivotX = 0f
            child.pivotY = 0f
            child.scaleX = scaleX
            child.scaleY = scaleY
            val (uW, uH) = getUnscaledDimensions(child)
            val w = (uW * scaleX).toInt().coerceAtLeast(1)
            val h = (uH * scaleY).toInt().coerceAtLeast(1)
            return Pair(w, h)
        }

        val (_, marqueeH) = prepareScaledView(vMarquee, 1.0f, marqueeScaleY)
        val (rankW, rankH) = prepareScaledView(vRank, rankScale, rankScale)
        val (musicW, musicH) = prepareScaledView(vMusic, musicScale, musicScale)
        val (gifW, gifH) = prepareScaledView(vGif, gifScale, gifScale)

        val marqueeContainer = wrapContainer(vMarquee, isMatchWidth = true)
        val rankContainer = wrapContainer(vRank)
        val musicContainer = wrapContainer(vMusic)
        val gifContainer = wrapContainer(vGif)

        marqueeView = marqueeContainer
        rankView = rankContainer
        musicView = musicContainer
        gifView = gifContainer

        // Add overlay windows to WindowManager with proper scaled window bounds
        runCatching { wm.addView(marqueeContainer, makeWindowParams(0, marqueeY, WindowManager.LayoutParams.MATCH_PARENT, marqueeH)) }
        runCatching { wm.addView(rankContainer, makeWindowParams(rankX, rankY, rankW, rankH)) }
        runCatching { wm.addView(musicContainer, makeWindowParams(musicX, musicY, musicW, musicH)) }
        runCatching { wm.addView(gifContainer, makeWindowParams(gifX, gifY, gifW, gifH)) }

        isShowing = true
    }

    fun hide() {
        if (!isShowing) return

        marqueeView?.let { runCatching { wm.removeView(it) } }
        rankView?.let { runCatching { wm.removeView(it) } }
        musicView?.let { runCatching { wm.removeView(it) } }
        gifView?.let { runCatching { wm.removeView(it) } }

        marqueeView = null
        rankView = null
        musicView = null
        gifView = null

        tvMarquee = null
        rvRank = null
        rankAdapter = null
        tvMusicTitle = null
        tvMusicCounter = null
        progressBarMusic = null
        ivGif = null

        isShowing = false
    }

    private fun getUnscaledDimensions(view: View): Pair<Int, Int> {
        view.measure(
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )
        val w = if (view.measuredWidth > 0) view.measuredWidth else view.width
        val h = if (view.measuredHeight > 0) view.measuredHeight else view.height
        return Pair(w, h)
    }

    private fun makeWindowParams(
        x: Int,
        y: Int,
        width: Int = WindowManager.LayoutParams.WRAP_CONTENT,
        height: Int = WindowManager.LayoutParams.WRAP_CONTENT
    ): WindowManager.LayoutParams {
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else
            @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE

        return WindowManager.LayoutParams(
            width,
            height,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            this.x = x
            this.y = y
        }
    }

    private fun setupRankRecycler() {
        val recycler = rvRank ?: return
        rankAdapter = RankAdapter(rankList)
        recycler.layoutManager = LinearLayoutManager(context)
        recycler.adapter = rankAdapter
    }

    fun updateMarqueeText(text: String) {
        mainHandler.post {
            tvMarquee?.text = text
            tvMarquee?.isSelected = true
        }
    }

    fun updateSong(song: Song?, isPlaying: Boolean) {
        if (!isShowing) return
        mainHandler.post {
            tvMusicTitle?.text = song?.title ?: "No Playing"
        }
    }

    fun updateProgress(currentMs: Long, totalMs: Long) {
        if (!isShowing) return
        mainHandler.post {
            if (totalMs > 0) {
                val progress = ((currentMs.toFloat() / totalMs.toFloat()) * 100).toInt()
                progressBarMusic?.progress = progress.coerceIn(0, 100)

                val curSec = currentMs / 1000
                val totSec = totalMs / 1000
                val curStr = String.format(Locale.US, "%02d:%02d", curSec / 60, curSec % 60)
                val totStr = String.format(Locale.US, "%02d:%02d", totSec / 60, totSec % 60)
                tvMusicCounter?.text = "$curStr / $totStr"
            } else {
                progressBarMusic?.progress = 0
                tvMusicCounter?.text = "00:00 / 00:00"
            }
        }
    }

    fun addOrUpdateRankUser(username: String, deltaPoints: Int = 1) {
        mainHandler.post {
            val existing = rankList.find { it.username.equals(username, ignoreCase = true) }
            if (existing != null) {
                existing.score += deltaPoints
            } else {
                rankList.add(RankUserItem(username, deltaPoints, rankList.size + 1))
            }
            // Sort by score descending and re-assign rank numbers
            rankList.sortByDescending { it.score }
            val limit = rankList.take(5)
            rankList.clear()
            limit.forEachIndexed { idx, item ->
                rankList.add(RankUserItem(item.username, item.score, idx + 1))
            }
            rankAdapter?.notifyDataSetChanged()
        }
    }

    class RankAdapter(private val items: List<RankUserItem>) :
        RecyclerView.Adapter<RankAdapter.VH>() {

        class VH(v: View) : RecyclerView.ViewHolder(v) {
            val tvName: TextView = v.findViewById(R.id.tv_rank_name)
            val tvScore: TextView = v.findViewById(R.id.tv_rank_score)
            val tvNum: TextView = v.findViewById(R.id.tv_rank_num)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val v = LayoutInflater.from(parent.context).inflate(
                R.layout.item_preset_live_talk_rank,
                parent,
                false
            )
            return VH(v)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            holder.tvName.text = item.username
            holder.tvScore.text = "${item.score} ❤"
            holder.tvNum.text = item.rankNum.toString()
        }

        override fun getItemCount(): Int = items.size
    }
}
