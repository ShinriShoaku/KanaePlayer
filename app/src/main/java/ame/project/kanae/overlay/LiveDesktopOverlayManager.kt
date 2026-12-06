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

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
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
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ame.project.kanae.R
import ame.project.kanae.SettingsManager
import ame.project.kanae.model.Song
import kotlinx.coroutines.CoroutineScope

class LiveDesktopOverlayManager(
    context: Context,
    private val scope: CoroutineScope,
    private val onClose: () -> Unit
) {
    private val context = context.applicationContext
    private val wm: WindowManager =
        this.context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

    // 5 Separate Overlay Windows
    private var headerView: View? = null
    private var giftView: View? = null
    private var musicView: View? = null
    private var chatView: View? = null
    private var bottomView: View? = null

    // View references inside overlays
    private var ivAvatar: ImageView? = null
    private var tvName: TextView? = null
    private var tvLikes: TextView? = null
    private var btnFollow: TextView? = null

    private var layoutGiftNotif: View? = null
    private var ivGiftIcon: ImageView? = null
    private var tvGiftText: TextView? = null

    private var cardMusic: View? = null
    private var ivMusicIcon: ImageView? = null
    private var tvMusicTitle: TextView? = null
    private var tvMusicStatus: TextView? = null
    private var dotMusicLive: View? = null

    private var rvChat: RecyclerView? = null
    private var chatAdapter: ChatAdapter? = null
    private val chatList = mutableListOf<ChatMessageItem>()

    var isShowing: Boolean = false
        private set

    private val mainHandler = Handler(Looper.getMainLooper())

    data class ChatMessageItem(
        val username: String,
        val message: String,
        val badge: String = "LIVE"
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

        // 1. Header Overlay Window
        val vHeader = inflater.inflate(R.layout.overlay_preset_header, null)
        headerView = vHeader
        ivAvatar = vHeader.findViewById(R.id.live_desktop_avatar)
        tvName = vHeader.findViewById(R.id.live_desktop_name)
        tvLikes = vHeader.findViewById(R.id.live_desktop_likes)
        btnFollow = vHeader.findViewById(R.id.live_desktop_btn_follow)

        // 2. Gift/Notif Overlay Window
        val vGift = inflater.inflate(R.layout.overlay_preset_gift, null)
        giftView = vGift
        layoutGiftNotif = vGift.findViewById(R.id.live_desktop_gift_notif_container)
        ivGiftIcon = vGift.findViewById(R.id.live_desktop_gift_icon)
        tvGiftText = vGift.findViewById(R.id.live_desktop_gift_text)

        // 3. Music Overlay Window
        val vMusic = inflater.inflate(R.layout.overlay_preset_music, null)
        musicView = vMusic
        cardMusic = vMusic.findViewById(R.id.live_desktop_music_container)
        ivMusicIcon = vMusic.findViewById(R.id.live_desktop_music_icon)
        tvMusicTitle = vMusic.findViewById(R.id.live_desktop_music_title)
        tvMusicStatus = vMusic.findViewById(R.id.live_desktop_music_status)
        dotMusicLive = vMusic.findViewById(R.id.live_desktop_music_dot)

        // 4. Chat Overlay Window
        val vChat = inflater.inflate(R.layout.overlay_preset_chat, null)
        chatView = vChat
        rvChat = vChat.findViewById(R.id.live_desktop_rv_chat)
        setupChatRecycler()

        // 5. Bottom Bar Overlay Window
        val vBottom = inflater.inflate(R.layout.overlay_preset_bottom, null)
        bottomView = vBottom

        // Initial sample chat messages
        if (chatList.isEmpty()) {
            chatList.add(ChatMessageItem("Commander", "Hello everyone! 👑", "👑 02"))
            chatList.add(ChatMessageItem("IronPunch", "Joined the live stream! 🔥", "🔥 88"))
            chatList.add(ChatMessageItem("ChillVibes", "Awesome track playing 🎁", "🎁 60"))
        }
        chatAdapter?.notifyDataSetChanged()
        rvChat?.scrollToPosition(chatList.size - 1)

        // Calculate screen pixel position based on detected screen size and saved relative ratios
        val maxBoundX = (sw - 10).coerceAtLeast(0)
        val maxBoundY = (sh - 10).coerceAtLeast(0)

        val headerX = (sw * s.liveDesktopHeaderXRatio).toInt().coerceIn(0, maxBoundX)
        val headerY = (sh * s.liveDesktopHeaderYRatio).toInt().coerceIn(0, maxBoundY)

        val giftX = (sw * s.liveDesktopGiftXRatio).toInt().coerceIn(0, maxBoundX)
        val giftY = (sh * s.liveDesktopGiftYRatio).toInt().coerceIn(0, maxBoundY)

        val musicX = (sw * s.liveDesktopMusicXRatio).toInt().coerceIn(0, maxBoundX)
        val musicY = (sh * s.liveDesktopMusicYRatio).toInt().coerceIn(0, maxBoundY)

        val chatX = (sw * s.liveDesktopChatXRatio).toInt().coerceIn(0, maxBoundX)
        val chatY = (sh * s.liveDesktopChatYRatio).toInt().coerceIn(0, maxBoundY)

        val bottomX = (sw * s.liveDesktopBottomBarXRatio).toInt().coerceIn(0, maxBoundX)
        val bottomY = (sh * s.liveDesktopBottomBarYRatio).toInt().coerceIn(0, maxBoundY)

        // Add each overlay window to WindowManager with fixed non-touchable params (unmovable)
        runCatching { wm.addView(vHeader, makeWindowParams(headerX, headerY)) }
        runCatching { wm.addView(vGift, makeWindowParams(giftX, giftY)) }
        runCatching { wm.addView(vMusic, makeWindowParams(musicX, musicY)) }
        runCatching { wm.addView(vChat, makeWindowParams(chatX, chatY)) }
        runCatching { wm.addView(vBottom, makeWindowParams(bottomX, bottomY)) }

        isShowing = true
    }

    fun hide() {
        if (!isShowing) return

        headerView?.let { runCatching { wm.removeView(it) } }
        giftView?.let { runCatching { wm.removeView(it) } }
        musicView?.let { runCatching { wm.removeView(it) } }
        chatView?.let { runCatching { wm.removeView(it) } }
        bottomView?.let { runCatching { wm.removeView(it) } }

        headerView = null
        giftView = null
        musicView = null
        chatView = null
        bottomView = null

        ivAvatar = null
        tvName = null
        tvLikes = null
        btnFollow = null
        layoutGiftNotif = null
        ivGiftIcon = null
        tvGiftText = null
        cardMusic = null
        ivMusicIcon = null
        tvMusicTitle = null
        tvMusicStatus = null
        dotMusicLive = null
        rvChat = null
        chatAdapter = null

        isShowing = false
    }

    private fun makeWindowParams(x: Int, y: Int): WindowManager.LayoutParams {
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else
            @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE

        return WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            // FLAG_NOT_FOCUSABLE or FLAG_NOT_TOUCHABLE makes each widget un-movable and click-pass-through
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            this.x = x
            this.y = y
        }
    }

    private fun setupChatRecycler() {
        val recycler = rvChat ?: return
        chatAdapter = ChatAdapter(chatList)
        recycler.layoutManager = LinearLayoutManager(context).apply {
            stackFromEnd = true
        }
        recycler.adapter = chatAdapter
    }

    fun updateStreamerInfo(username: String) {
        if (username.isNotBlank()) {
            tvName?.text = username
        }
    }

    fun updateLikes(likeCountText: String) {
        tvLikes?.text = "Likes: $likeCountText"
    }

    fun updateSong(song: Song?, isPlaying: Boolean) {
        if (!isShowing) return
        tvMusicTitle?.text = song?.title ?: "No Playing"
        tvMusicStatus?.text = if (isPlaying) "Playing" else "Paused"
        dotMusicLive?.setBackgroundResource(if (isPlaying) R.drawable.dot_green else R.drawable.dot_red)

        ivMusicIcon?.let { iv ->
            (iv.tag as? AnimatorSet)?.cancel()
            if (isPlaying) {
                val rot = ObjectAnimator.ofFloat(iv, "rotation", 0f, 360f).apply {
                    repeatCount = ObjectAnimator.INFINITE
                    duration = 4000
                }
                iv.tag = rot
                rot.start()
            } else {
                iv.rotation = 0f
            }
        }
    }

    fun addChatMessage(username: String, message: String, badge: String = "LIVE") {
        mainHandler.post {
            chatList.add(ChatMessageItem(username, message, badge))
            if (chatList.size > 30) {
                chatList.removeAt(0)
            }
            chatAdapter?.notifyDataSetChanged()
            rvChat?.scrollToPosition(chatList.size - 1)
        }
    }

    fun showGiftOrNotif(title: String, subtitle: String = "") {
        mainHandler.post {
            val text = if (subtitle.isNotBlank()) "$title: $subtitle" else title
            tvGiftText?.text = text
            layoutGiftNotif?.apply {
                alpha = 0f
                visibility = View.VISIBLE
                animate().alpha(1f).setDuration(250).start()
            }
        }
    }

    class ChatAdapter(private val items: List<ChatMessageItem>) :
        RecyclerView.Adapter<ChatAdapter.VH>() {

        class VH(v: View) : RecyclerView.ViewHolder(v) {
            val tvBadge: TextView = v.findViewById(R.id.tv_chat_badge)
            val tvUser: TextView = v.findViewById(R.id.tv_chat_user)
            val tvText: TextView = v.findViewById(R.id.tv_chat_text)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val v = LayoutInflater.from(parent.context).inflate(
                R.layout.item_preset_live_desktop_chat,
                parent,
                false
            )
            return VH(v)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            holder.tvBadge.text = item.badge
            holder.tvUser.text = "${item.username}:"
            holder.tvText.text = item.message
        }

        override fun getItemCount(): Int = items.size
    }
}
