# 🎵 KanaePlayer – Ultimate YouTube x TikTok Live Integration

[![Android Version](https://img.shields.io/badge/Android-8.0%2B-green.svg)](https://developer.android.com)
[![Target SDK](https://img.shields.io/badge/Target%20SDK-35-blue.svg)](https://developer.android.com)
[![Platform](https://img.shields.io/badge/Platform-Android-orange.svg)](https://android.com)
[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-brightgreen.svg?logo=gnu)](https://www.gnu.org/licenses/gpl-3.0)


**KanaePlayer** adalah aplikasi pemutar audio YouTube revolusioner yang dirancang khusus untuk streamer android TikTok. Aplikasi ini memungkinkan penonton Anda melakukan request lagu secara real-time melalui chat TikTok Live, lengkap dengan sistem overlay yang canggih dan stabil.

---

## 📸 Screenshots

<p align="center">
  <img src="image/1.png" width="200" alt="Screenshot 1" />
  <img src="image/2.png" width="200" alt="Screenshot 2" />
  <img src="image/3.png" width="200" alt="Screenshot 3" />
  <img src="image/4.png" width="200" alt="Screenshot 4" />
</p>

---

## ✨ Fitur Unggulan

- **🚀 YouTube Audio Streaming**: Pemutaran audio super ringan dengan arsitektur dual-engine (**NewPipeExtractor** + **yt-dlp** sebagai fallback).
- **💬 TikTok Live Chat Sync**: Integrasi mulus dengan TikTok Live menggunakan **EulerStream API**.
- **📊 Live Report Analytics**: Laporan analitik live untuk memantau performa streaming, statistik interaksi, dan aktivitas penonton secara real-time.
- **🖼️ Advanced Floating Overlays**:
  - **Playing Overlay**: Menampilkan informasi lagu saat ini.
  - **Queue Overlay**: Daftar antrian lagu yang transparan.
  - **Voice Overlay**: Menampilkan teks suara Anda secara realtime (Speech-to-Text).
  - **Chat & Event Overlays**: Menampilkan chat, stiker, gift, join, dan follow secara real-time.
- **🛡️ Anti-Bot Bypass**: Sistem **PoTokenGenerator** (WebView-based) unik untuk menghindari error 403 & blokir YouTube.
- **📻 Background Playback**: Berjalan sebagai Foreground Service agar musik tetap mengalir meskipun layar mati.
- **🎮 Chat Command System**: Kendali penuh via chat (`#req`, `#skip`, `#seekbar`, `#lyric`, dll) yang bisa dikustomisasi.
- **🎨 Custom Styling**: Atur gaya visual, durasi, dan posisi overlay sesuai keinginan Anda.

---

## 🆕 Pembaruan Terkini (v12.6.4)

- **Quick Custom Overlay Fixes**: Perbaikan bug pada fitur Quick Custom Overlay untuk kestabilan fungsi dan performa yang lebih optimal.
- **General Overlay Fixes**: Memperbaiki berbagai isu dan masalah pada sistem overlay agar tampilan dan navigasi berjalan mulus.
- **Control Overlay di Quick BottomSheet**: Menambahkan fitur kontrol overlay pada menu Quick BottomSheet untuk memudahkan manajemen overlay secara fleksibel.
- **Live View Floating Quick Overlay**: Menambahkan kemampuan Live View di Floating Quick Overlay untuk memantau status dan tampilan overlay secara langsung.

## 🆕 Pembaruan Sebelumnya (v12.6.2)

- **Music Player Fixes**: Memperbaiki berbagai masalah pada pemutar musik untuk pengalaman pemutaran audio yang lebih lancar dan stabil.
- **Fitur Demo**: Menambahkan fitur demo untuk mencoba dan menguji fungsionalitas aplikasi dengan mudah.
- **Preset (Experimental)**: Menambahkan fitur preset (eksperimental) untuk konfigurasi dan pengaturan cepat.
- **Fitur Update App**: Menambahkan fitur pembaruan aplikasi langsung untuk mempermudah update ke versi terbaru.
- **Perbaikan Kecil**: Berbagai perbaikan kecil pada antarmuka dan pengoptimalan stabilitas sistem.

## 🆕 Pembaruan Sebelumnya (v12.5.2)

- **Metro UI Fixes**: Perbaikan berbagai masalah antarmuka, penyesuaian tata letak visual, dan responsivitas pada gaya Metro UI box.
- **Live Report Analytics**: Menambahkan fitur laporan analitik live untuk pemantauan data interaksi, lagu, dan aktivitas streaming secara real-time.

## 🆕 Pembaruan Sebelumnya (v12.5.1)

- **Metro UI Design**: Penyegaran antarmuka dengan gaya *Metro UI box* ala Windows Phone yang clean, tegas, dan modern.
- **Native Speech Recognizer**: Penghapusan dukungan `wit.ai` dan menetapkan sistem bawaan Android (`SpeechRecognizer`) sebagai engine default untuk STT yang lebih andal.
- **Android 12 & 14 Optimization**: Perbaikan berbagai bug dan peningkatan stabilitas sistem secara spesifik pada perangkat Android 12 dan 14.
- **Feedback System Update**: Peningkatan fungsionalitas feedback serta penambahan dukungan `uid` untuk balasan/response feedback yang lebih terstruktur.

## 🆕 Pembaruan Sebelumnya (v12.4.0)

- **Voice Overlay**: Menampilkan ucapan Anda menjadi teks secara realtime di layar dengan dukungan berbagai bahasa (Indo, Eng, Jap, dll).
- **Lyric Toggle Command**: Tambahan perintah chat `#lyric on/off` untuk mengontrol visibilitas lirik secara remote.
- **Android 12+ Optimization**: Peningkatan kompatibilitas engine Speech Recognition untuk perangkat Android terbaru.

## 🆕 Pembaruan Sebelumnya (v12.3.8)

- **Bug Fixes**: Perbaikan beberapa kendala bug di sebagian hp.
- **Library Update**: Pembaruan beberapa library sistem untuk performa lebih stabil.
- **Media Player Style**: Penambahan desain gaya baru untuk media player.

---

## 🛠️ Tech Stack

| Kategori | Teknologi |
|---|---|
| **Audio Engine** | Media3 ExoPlayer |
| **Extraction** | NewPipeExtractor (Primary) + yt-dlp (Fallback) |
| **Bypass Logic** | Custom Po-Token Generator (WebView + BotGuard VM) |
| **Live Sync** | EulerStream API (WebSocket + HTTP Fallback) |
| **UI/UX** | XML Layouts + Material Components + WindowManager |
| **Charts & Analytics** | MPAndroidChart |
| **Image Engine** | Glide |

---

## 🚀 Persiapan & Instalasi

### 1. Prasyarat
- Android 8.0 (Oreo) atau lebih tinggi.
- API Key dari [EulerStream](https://eulerstream.com).

### 2. Langkah Setup
1. **Instal APK**: Download dan instal versi terbaru.
2. **Konfigurasi API**: Masuk ke menu **SETTINGS**, masukkan **API Key** dan **Username TikTok** Anda.
3. **Izinkan Overlay**: Klik "Grant Overlay Permission" agar aplikasi bisa menampilkan jendela melayang.
4. **Optimasi Baterai**: Nonaktifkan pembatasan baterai agar service tidak terhenti di background.

---

## ⌨️ Perintah Chat (Commands)

| Perintah | Fungsi | Contoh |
|:---:|---|---|
| `#req` | Menambah lagu ke antrian | `#req Lathi` atau `#req [URL]` |
| `#skip` | Melewati lagu saat ini | `#skip` |
| `#q` | Melihat daftar antrian | `#q` |
| `#stop` | Menghentikan musik | `#stop` |
| `#seekbar` | Toggle untuk mematikan fungsi seekbar atau tidak | `#seekbar on` |
| `#lyric` | Menampilkan atau menyembunyikan overlay lirik | `#lyric off` |
| `#cm` | Menghapus antrian spesifik | `#cm 1` |

> [!TIP]
> Semua prefix dan nama perintah dapat diubah melalui menu **Settings** di dalam aplikasi!

---

## 📂 Arsitektur Proyek

- **`YtDlpHelper`**: Mengelola arsitektur *dual-library*. Jika **NewPipeExtractor** gagal (misal: karena update YouTube yang mematahkan extractor), aplikasi akan otomatis beralih ke **yt-dlp** untuk menjamin keberhasilan streaming.
- **`PlayerForegroundService`**: Jantung aplikasi yang mengelola audio, chat socket, dan lifecycle overlay.
- **`NewPipeDownloader`**: Menangani otentikasi YouTube dengan menyuntikkan `X-Goog-Po-Token`.
- **`PoTokenGenerator`**: Generator token otomatis menggunakan skrip BotGuard tersembunyi.
- **`OverlayManager`**: Sistem manajemen jendela melayang yang mendukung interaksi drag-and-drop.

---


## ⚠️ Troubleshooting

- **Error 403 / Sign-in Required**: Cek tab `PoTokenGenerator` di log, pastikan generator berjalan.
- **Chat Terputus**: Gunakan fitur *Auto-Reconnection* yang akan mencoba menyambung kembali hingga 5 kali.
- **Overlay Hilang**: Pastikan izin "Display over other apps" sudah aktif.

---

## 📜 Credits & Third-Party Libraries

Apresiasi dan terima kasih kepada proyek open-source berikut yang digunakan dalam KanaePlayer:

- **[MPAndroidChart](https://github.com/PhilJay/MPAndroidChart)** - Library grafik dan visualisasi data analitik live.
- **[NewPipeExtractor](https://github.com/TeamNewPipe/NewPipeExtractor)** - Engine ekstraksi stream YouTube.
- **[Media3 ExoPlayer](https://developer.android.com/media/media3)** - Engine pemutar audio & media.
- **[Glide](https://github.com/bumptech/glide)** - Framework pemuat & caching gambar.
- **[youtubedl-android](https://github.com/junkfood02/youtubedl-android)** - Fallback extractor berbasis yt-dlp.

---
### Verifikasi Keamanan & Instalasi
Aplikasi ini bersifat **open source** dan hasil pemindaian antivirusnya **bersih (0/24 deteksi)** untuk build ini.

* **File:** `Kanae-v12.6.4-klukai.apk`
* **SHA-256:** `7496ada1399ecd339f45f963afb0d2be4e00aadf334018ad60fabaf9e5eb0a4d`
* **Hasil Scan:** Clean (`0/24` AV detections, *No Specific Threat*)

**Catatan jika muncul peringatan Google Play Protect:**
Karena diinstal langsung dari luar Play Store, perangkat terkadang tetap menampilkan peringatan saat proses pasang. Jika sumber rilis sudah sesuai, pilih **Install anyway** untuk melanjutkan instalasi.

## 🤝 Kontribusi & Dukungan

Proyek ini dikembangkan dengan ❤️ untuk komunitas streamer.

- **Donasi**: Dukung pengembangan lebih lanjut melalui [Saweria](https://saweria.co/shinriMe).
- **Disclaimer**: Gunakan aplikasi ini dengan bijak sesuai kebijakan platform YouTube dan TikTok.

---
Copyright © 2026 **KanaePlayer Team**.