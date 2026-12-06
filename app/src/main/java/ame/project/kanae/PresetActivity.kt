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

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ame.project.kanae.databinding.ActivityPresetBinding
import ame.project.kanae.service.PlayerForegroundService
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class PresetActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPresetBinding
    private lateinit var adapter: PresetAdapter
    private lateinit var settingsManager: SettingsManager

    data class PresetItem(
        val id: String,
        val title: String,
        val description: String,
        val imageResId: Int,
        val tag: String = "PRESET"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPresetBinding.inflate(layoutInflater)
        setContentView(binding.root)
        settingsManager = SettingsManager.getInstance(applicationContext)

        setupButtons()
        setupRecyclerView()
        showExperimentalDialog()
    }

    private fun showExperimentalDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Fitur Eksperimental")
            .setMessage("Fitur Preset ini masih bersifat eksperimental dan dalam tahap pengerjaan (belum fixed). Beberapa tampilan atau tata letak mungkin belum stabil.")
            .setPositiveButton("Mengerti", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        if (::adapter.isInitialized) {
            adapter.notifyDataSetChanged()
        }
    }

    private fun setupButtons() {
        binding.btnBack.setOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        val presetList = listOf(
            PresetItem(
                id = "liveTalkSimple",
                title = "liveTalk Simple",
                description = "TikTok Live Talk layout with top running text, supporters rank, pink music player, and animated GIF sticker.",
                imageResId = R.drawable.ic_preset_live_desktop,
                tag = "LIVE"
            ),
            PresetItem(
                id = "liveDesktop",
                title = "liveDesktop",
                description = "TikTok Live layout with streamer profile, likes count, gift badge, music player, and live chat overlay.",
                imageResId = R.drawable.ic_preset_live_desktop,
                tag = "LIVE"
            ),
            PresetItem(
                id = "default",
                title = "Default Metro",
                description = "Layout standar Metro style dengan palet warna khas Windows Phone.",
                imageResId = R.drawable.ic_preset_default,
                tag = "DEFAULT"
            ),
            PresetItem(
                id = "neon",
                title = "Neon Glow",
                description = "Desain neon futuristik dengan efek aksen menyala cerah.",
                imageResId = R.drawable.ic_preset_neon,
                tag = "NEON"
            ),
            PresetItem(
                id = "compact",
                title = "Compact Mini",
                description = "Tampilan ringkas & hemat tempat untuk live streaming.",
                imageResId = R.drawable.ic_preset_compact,
                tag = "COMPACT"
            ),
            PresetItem(
                id = "retro",
                title = "Retro Warm",
                description = "Tema gaya klasik dengan kombinasi aksen warm vintage.",
                imageResId = R.drawable.ic_preset_retro,
                tag = "RETRO"
            ),
            PresetItem(
                id = "sketch",
                title = "Sketch Cyber",
                description = "Tampilan gaya sketch modern dengan kontras tinggi.",
                imageResId = R.drawable.ic_preset_sketch,
                tag = "SKETCH"
            )
        )

        adapter = PresetAdapter(
            items = presetList,
            getActivePreset = { settingsManager.settings.activePreset.takeIf { settingsManager.settings.presetEnabled } },
            onItemToggle = { preset ->
                val s = settingsManager.settings
                val isCurrentlyActive = s.presetEnabled && s.activePreset == preset.id

                if (isCurrentlyActive) {
                    s.presetEnabled = false
                    s.activePreset = null
                    settingsManager.saveSettings()
                    // Broadcast change to service
                    val intent = Intent(this, PlayerForegroundService::class.java).apply {
                        action = PlayerForegroundService.ACTION_UPDATE_PRESET
                    }
                    runCatching { startService(intent) }
                    Toast.makeText(this, "Preset \"${preset.title}\" dimatikan. Overlay manual kini dapat diatur.", Toast.LENGTH_LONG).show()
                } else {
                    if (preset.id == "liveDesktop") {
                        startActivity(Intent(this, PresetLiveActivity::class.java))
                    } else if (preset.id == "liveTalkSimple") {
                        startActivity(Intent(this, PresetLiveTalkSimpleActivity::class.java))
                    } else {
                        s.presetEnabled = true
                        s.activePreset = preset.id
                        settingsManager.saveSettings()
                        val intent = Intent(this, PlayerForegroundService::class.java).apply {
                            action = PlayerForegroundService.ACTION_UPDATE_PRESET
                        }
                        runCatching { startService(intent) }
                        Toast.makeText(this, "Preset \"${preset.title}\" diaktifkan.", Toast.LENGTH_SHORT).show()
                    }
                }
                adapter.notifyDataSetChanged()
            }
        )

        binding.rvPresets.layoutManager = GridLayoutManager(this, 2)
        binding.rvPresets.adapter = adapter
    }

    class PresetAdapter(
        private val items: List<PresetItem>,
        private val getActivePreset: () -> String?,
        private val onItemToggle: (PresetItem) -> Unit
    ) : RecyclerView.Adapter<PresetAdapter.VH>() {

        class VH(v: View) : RecyclerView.ViewHolder(v) {
            val card: MaterialCardView = v.findViewById(R.id.cardPreset)
            val ivImage: ImageView = v.findViewById(R.id.ivPresetImage)
            val tvBadge: TextView = v.findViewById(R.id.tvPresetBadge)
            val tvTitle: TextView = v.findViewById(R.id.tvPresetTitle)
            val tvDesc: TextView = v.findViewById(R.id.tvPresetDesc)
            val btnToggle: MaterialButton = v.findViewById(R.id.btnTogglePreset)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val v = LayoutInflater.from(parent.context).inflate(R.layout.item_preset, parent, false)
            return VH(v)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            val activePresetId = getActivePreset()
            val isActive = activePresetId == item.id

            holder.ivImage.setImageResource(item.imageResId)
            holder.tvBadge.text = item.tag
            holder.tvTitle.text = item.title
            holder.tvDesc.text = item.description

            if (isActive) {
                holder.btnToggle.text = "Aktif (Matikan)"
                holder.btnToggle.setBackgroundColor(Color.parseColor("#E53935"))
                holder.btnToggle.setTextColor(Color.WHITE)
                holder.card.strokeColor = Color.parseColor("#E53935")
                holder.card.strokeWidth = 4
            } else {
                holder.btnToggle.text = "Gunakan Preset"
                holder.btnToggle.setBackgroundColor(Color.parseColor("#00ABA9"))
                holder.btnToggle.setTextColor(Color.WHITE)
                holder.card.strokeColor = Color.parseColor("#22FFFFFF")
                holder.card.strokeWidth = 2
            }

            holder.btnToggle.setOnClickListener { onItemToggle(item) }
            holder.itemView.setOnClickListener { onItemToggle(item) }
        }

        override fun getItemCount(): Int = items.size
    }
}
