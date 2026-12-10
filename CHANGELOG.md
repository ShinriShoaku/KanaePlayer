# Changelog - KanaePlayer

## [12.6.4] - 2026-11-10

### 🎨 Quick Overlay & Floating Enhancements
- **Live View Floating Quick Overlay**: Menambahkan fitur Live View pada Floating Quick Overlay untuk memantau tampilan dan status overlay secara real-time.
- **Control Overlay di Quick BottomSheet**: Menambahkan fungsi kontrol overlay langsung pada menu Quick BottomSheet untuk manajemen visibilitas dan interaksi overlay yang lebih mudah dan fleksibel.

### 🐞 Bug Fixes & Overlay Stability
- **Quick Custom Overlay Fixes**: Memperbaiki berbagai kendala bug pada Quick Custom Overlay guna meningkatkan stabilitas dan respon interaksi pengguna.
- **General Overlay Optimizations**: Memperbaiki masalah umum pada sistem overlay, menjaga posisi dan rendering visual agar berjalan lebih mulus.

## [12.6.2] - 2026-11-01

### 🎵 Music Player Improvements & Fixes
- **Music Player Fixes**: Memperbaiki masalah pada music player untuk meningkatkan stabilitas dan kelancaran pemutaran musik.

### ✨ New Features & Improvements
- **Demo Mode**: Menambahkan fitur demo untuk memudahkan uji coba dan pengujian fungsionalitas aplikasi.
- **Preset (Experimental)**: Menambahkan fitur preset (eksperimental) untuk konfigurasi cepat dan kustomisasi.
- **App Update Feature**: Menambahkan fitur pembaruan aplikasi (update app) secara langsung untuk mendapatkan versi terbaru dengan mudah.

### 🐞 Bug Fixes & Stability
- **Small Fixes**: Berbagai perbaikan kecil pada antarmuka dan stabilitas sistem secara umum.

## [12.5.2] - 2026-10-25

### 📊 New Features & Analytics
- **Live Report Analytics**: Menambahkan fitur laporan analitik live untuk memantau performa streaming, statistik interaksi, dan metrik aktivitas penonton secara real-time.

### 🎨 UI/UX Improvements
- **Metro UI Fixes & Optimization**: Memperbaiki berbagai masalah pada antarmuka Metro UI box, meningkatkan responsivitas layout, serta stabilitas tampilan visual.

## [12.5.1] - 2026-10-18

### 🎨 UI/UX Improvements
- **Metro UI Box Design**: Mengubah dan menyegarkan tampilan antarmuka aplikasi mengadopsi gaya *Metro UI box* ala Windows Phone untuk navigasi yang lebih bersih, tegas, dan modern.

### ✨ New Features & Changes
- **Default Speech Recognizer**: Menghapus integrasi `wit.ai` dan menetapkan `SpeechRecognizer` bawaan Android sebagai engine default untuk fitur Speech-to-Text.
- **Feedback System Upgrades**: Peningkatan fungsionalitas feedback serta penambahan identifier `uid` pada sistem balasan/response feedback untuk pelacakan pesan yang lebih presisi.

### 🐞 Bug Fixes & Stability
- **Android 12 & 14 Optimization**: Memperbaiki berbagai bug, masalah izin akses, dan kendala stabilitas khusus pada perangkat Android versi 12 dan 14.

## [12.4.0] - 2026-08-09

### ✨ New Features
- **Voice Overlay (Speech-to-Text)**: Fitur revolusioner yang menampilkan ucapan Anda secara realtime di atas layar.
  - **Language Support**: Mendukung berbagai bahasa termasuk **Indonesia (id-ID)**, Inggris, Jepang, Malaysia, dan Mandarin.
  - **Continuous Listening**: Mode pendengaran terus-menerus untuk interaksi yang mulus tanpa henti.
  - **On-Device Recognition**: Mendukung pemrosesan suara lokal (offline) di Android 12+ untuk latensi yang lebih rendah dan privasi lebih baik.
  - **Customizable Appearance**: Atur posisi, skala, ukuran teks, dan durasi auto-hide sesuai kebutuhan streaming Anda.
- **Lyric Toggle Command**: Admin/Moderator kini dapat menyembunyikan atau menampilkan Lyric Overlay secara dinamis menggunakan perintah chat `#lyric on` atau `#lyric off`.

### ⚙️ Technical Improvements
- **Android 12+ Compatibility Patch**: Optimasi engine `SpeechRecognizer` dan deklarasi visibilitas paket untuk menjamin stabilitas pada versi Android terbaru.
- **Microphone Permission Handling**: Sistem manajemen izin mikrofon yang lebih aman dan transparan bagi pengguna.

---
## [12.4.0] - 2026-08-09

### ✨ New Features
- **Voice Overlay (Speech-to-Text)**: Fitur revolusioner yang menampilkan ucapan Anda secara realtime di atas layar.
    - **Language Support**: Mendukung berbagai bahasa termasuk **Indonesia (id-ID)**, Inggris, Jepang, Malaysia, dan Mandarin.
    - **Continuous Listening**: Mode pendengaran terus-menerus untuk interaksi yang mulus tanpa henti.
    - **On-Device Recognition**: Mendukung pemrosesan suara lokal (offline) di Android 12+ untuk latensi yang lebih rendah dan privasi lebih baik.
    - **Customizable Appearance**: Atur posisi, skala, ukuran teks, dan durasi auto-hide sesuai kebutuhan streaming Anda.
- **Lyric Toggle Command**: Admin/Moderator kini dapat menyembunyikan atau menampilkan Lyric Overlay secara dinamis menggunakan perintah chat `#lyric on` atau `#lyric off`.

### ⚙️ Technical Improvements
- **Android 12+ Compatibility Patch**: Optimasi engine `SpeechRecognizer` dan deklarasi visibilitas paket untuk menjamin stabilitas pada versi Android terbaru.
- **Microphone Permission Handling**: Sistem manajemen izin mikrofon yang lebih aman dan transparan bagi pengguna.

## [12.3.8] - 2026-08-08

### ✨ New Features
- **Custom Audio Events**: Menambahkan fitur untuk menggunakan file audio kustom sendiri untuk notifikasi Join dan Follow.

### 🎨 UI/UX Improvements
- **BottomSheet Overlay**: Optimalisasi tampilan dan interaksi pada bottomsheet overlay agar lebih responsif dan stabil.

### 🐞 Bug Fixes
- **ProGuard Optimization**: Perbaikan konfigurasi ProGuard untuk memastikan stabilitas aplikasi pada build rilis.
- **Small Fixes**: Berbagai perbaikan kecil pada sistem dan antarmuka.

## [12.3.7] - 2026-08-07

### 🐞 Bug Fixes
- **ProGuard/R8 Stability**: Memperbaiki bug `ExceptionInInitializerError` yang menyebabkan crash pada build rilis saat inisialisasi yt-dlp (fallback library).
- **Library Obfuscation**: Optimasi konfigurasi ProGuard untuk library `Apache Commons Compress` guna mencegah error refleksi `ja.a is not a concrete class`.

## [12.3.6] - 2026-08-06

### 🐞 Bug Fixes
- **Device Compatibility**: Perbaikan beberapa kendala bug dan crash yang dilaporkan pada model smartphone tertentu.

### ⚙️ Improvements
- **Library Updates**: Pembaruan beberapa library sistem dan dependensi pihak ketiga untuk performa dan keamanan yang lebih stabil.

### ✨ New Features
- **Media Player Style**: Penambahan desain gaya baru untuk media player, memberikan tampilan visual yang lebih modern dan segar.

## [12.3.4] - 2026-08-05

### ✨ New Features
- **Authorized User Mode**: Pemilik live sekarang dapat memilih siapa saja yang diizinkan menggunakan perintah musik (seperti `#skip`).
    - **Followers Mode**: Semua follower dapat menggunakan perintah.
    - **Authorized Users Only**: Hanya user tertentu yang didaftarkan yang dapat menggunakan perintah.
    - **User Management**: Menu baru untuk menambah dan menghapus daftar user yang diberi otoritas.

### 🐞 Bug Fixes
- **AIDL Service Fix**: Memperbaiki masalah komunikasi AIDL dengan aplikasi NL Studio untuk sinkronisasi yang lebih stabil.

## [12.3.0] - 2026-07-27

### ⚙️ Stabilitas & Background Service
- **Battery Optimization Exemption**: Menambahkan permintaan izin `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` untuk memastikan aplikasi tetap berjalan meskipun dalam mode hemat daya.
- **Enhanced Foreground Service**:
    - Meningkatkan level prioritas Notification Channel menjadi `IMPORTANCE_DEFAULT` untuk stabilitas layanan yang lebih baik.
    - Implementasi `boostServicePriority()`: Mengatur prioritas thread ke `THREAD_PRIORITY_FOREGROUND`.
    - Menambahkan mekanisme **Auto-Renewing Partial Wake Lock**: Mencegah CPU memasuki mode tidur (sleep) dengan pembaruan otomatis setiap 8 menit guna menjaga kelancaran streaming.
    - Manajemen resource yang lebih bersih dengan pelepasan Wake Lock secara otomatis saat service dihentikan.

### 🎨 UI/UX Improvements
- **Smart Battery Check**: Dialog pengecualian baterai otomatis muncul saat aplikasi dibuka jika sistem masih membatasi penggunaan baterai.
- **User-Friendly Dialog**: Penjelasan transparan kepada pengguna mengenai pentingnya mematikan pembatasan baterai dengan opsi "Nanti" agar tidak mengganggu pengalaman pengguna.

## [12.2.5] - 2026-07-22

### ✨ New Features
- Added support for Chrome OS and PC Emulators.

### 🌐 Web Overlay
- **Web Overlay Unified**: Web Overlay is now the single system for all web-based alerts (Sociabuzz, Saweria, etc.).
- Improved stability and fixed various issues in Web Overlay system.

### 🗑️ Cleanup
- Removed dedicated Saweria Overlay (use Web Overlay instead).

## [12.2.4] - 2026-07-21

### ✨ New Features
- Added link to NL Studio App (AIDL).

### 🐞 Bug Fixes
- Fixed Foreground Services issue on Android 15.

### 🎨 UI Improvements
- Improved Queue/Antrian UI.

### ⚙️ Minor Fixes
- Various minor improvements and bug fixes.

## [11.2.1] - 2026-07-20

### ✨ New Features
- Added link to NL Studio App on Splash Screen.

## [11.2.0] - 2026-07-16

### ✨ New Features
- Added Chat Settings: Always Show & Chat History.
- Added new Splash Screen for initialization and update detection.

### ⚙️ Performance Improvements
- Migrated part of cache processing to JSON.

### 🎨 UI Improvements
- General UI refinements.

---

# Changelog - KanaePlayer

## [10.1.7] - 2025-03-05

### ✨ New Features
- **Quick Custom Overlay Scale**: Menambahkan fitur scale untuk mengatur ukuran quick custom overlay secara lebih fleksibel.
- **New Gift Items**: Menambahkan beberapa item gift baru untuk variasi notifikasi yang lebih kaya.

### 🐞 Bug Fixes
- **Gift Sound Fixes**: Memperbaiki bug suara gift yang tidak muncul atau salah pada beberapa item tertentu.
- **Landscape Mode Quick Overlay**: Memperbaiki tampilan landscape untuk menu quick custom overlay agar lebih responsif dan fungsional.

## [10.1.6] - 2025-02-28

### ✨ New Features
- **Visual Punch in Web Overlay**: Menambahkan fungsi efek visual punch pada web browser overlay untuk interaksi yang lebih dinamis.
- **Edit Text Effect in Custom Overlay**: Menambahkan efek edit text pada sistem custom overlay.

## [10.1.4] - 2025-01-20

### ✨ New Features
- **Keyboard Mapping (Experimental)**: Dukungan pemetaan keyboard untuk kontrol aplikasi yang lebih fleksibel.
- **Quick Custom Overlay**: Fitur overlay baru yang mencakup soundboard, animasi, dan kustomisasi layout overlay secara cepat.
- **Custom Gift Sound**: Sekarang kamu bisa menambahkan suara kustom untuk notifikasi gift TikTok.

### ⚙️ UI & UX Improvements
- **Width Control Restored**: Mengembalikan fungsi pengaturan lebar (width) untuk Player, Queue, Lyrics, dan Chat overlay yang sebelumnya sempat dihapus.

## [10.0.5] - 2025-07-06

### ✨ New Features
- **Firebase Crashlytics Integration**: Implementasi Firebase Crashlytics untuk pemantauan crash dan error aplikasi secara real-time, memudahkan pelacakan bug pada berbagai perangkat.

### 🐞 Android 11 & Compatibility Fixes
- **Core Library Desugaring**: Mengaktifkan Java 8+ API desugaring untuk mendukung fungsi-fungsi Java modern pada perangkat Android lama (API < 33).
- **URLDecoder Fix**: Patch pada library **NewPipeExtractor** untuk mengatasi `NoSuchMethodError` pada `URLDecoder.decode(String, Charset)` yang sering menyebabkan crash di Android 11 (terutama perangkat Oppo).
- **Collectors Fix**: Penanganan otomatis untuk fitur `java.util.stream` (seperti `toUnmodifiableList`) agar berjalan stabil di Android lama via desugaring.
- **Thread-Safety Improvements**: Menggunakan `ConcurrentHashMap` khusus pada Android 11 untuk mencegah `ConcurrentModificationException` saat sinkronisasi chat TikTok.
- **WebView Theme Fix**: Menambahkan tema Material pada Foreground Service untuk mencegah crash saat inisialisasi WebView (PoToken) di background pada Android 11.

## [10.0.0] - 2025-02-25

### ✨ New Features
- **Custom Style Layouts**: Menambahkan berbagai pilihan gaya visual untuk **Lyric Overlay** dan **Queue Overlay** (Card, Neon, Glass, Minimal).
- **Landscape Layout Mode**: Optimalisasi tampilan antarmuka untuk mode landscape pada menu **Settings** dan **Canvas**, memberikan pengalaman pengguna yang lebih baik pada perangkat tablet atau saat orientasi layar mendatar.

### ⚙️ UI & UX Improvements
- **Overlay Position Persistence**: Perbaikan bug dimana posisi overlay tidak tersimpan dengan benar. Kini posisi (X, Y) tersinkronisasi dan tersimpan secara permanen di database lokal setelah digeser.
- **Settings Optimization**: Menghapus opsi pengaturan lebar (width) dan tinggi (height) manual pada Bottom Sheet Settings untuk semua overlay guna menyederhanakan konfigurasi dan mencegah distorsi layout yang tidak diinginkan.

## [9.3.0] - 2025-02-13

### ✨ New Features
- **Follow Overlay**: Menambahkan fitur overlay baru untuk mendeteksi dan menampilkan notifikasi saat penonton mem-follow akun secara real-time.
- **Custom Style for Follow Overlay**: Dukungan kustomisasi gaya visual khusus untuk Follow Overlay.
- **Duration Settings**: Menambahkan pengaturan durasi tampilan untuk Join, Like, dan Follow Overlay agar pengguna dapat mengatur berapa lama notifikasi muncul di layar.
- **Seekbar Chat Command**: Penambahan perintah chat untuk mengaktifkan atau menonaktifkan seekbar secara dinamis (misal: `#seekbar on` / `#seekbar off`).

## [9.2.1] - 2025-11-12

### ✨ Improvements & Fixes
- **Sticker Support**: Menambahkan dukungan tampilan stiker pada Chat Overlay.
- **Overlay Refinement**: Perbaikan pada Join Overlay dan Like Overlay untuk sinkronisasi tampilan stiker dan animasi yang lebih baik.

## [9.0.1] - 2025-11-05

### ✨ New Features & Improvements
- **Canvas System**: Penambahan basis sistem Canvas untuk animasi dan interaksi visual yang lebih dinamis.
- **Like & Join Overlays**: Fitur overlay baru untuk mendeteksi dan merespon interaksi Like serta bergabungnya penonton (Join) secara real-time.
- **Visual Punch (Experimental)**: Implementasi awal efek Visual Punch untuk memberikan feedback visual yang lebih kuat.
- **Custom Style**: Dukungan kustomisasi gaya visual yang lebih luas untuk berbagai elemen antarmuka.

## [8.8.4] - 2025-10-30

### ⚙️ UI & UX Fixes
- **Layout Optimization (Custom Overlay Settings)**: Perbaikan masalah header yang tertutup pada perangkat tertentu atau Custom ROM dengan menerapkan `fitsSystemWindows` dan optimasi `ConstraintLayout`.
- **Enhanced Scrolling**: Mengganti `ScrollView` standar dengan `NestedScrollView` untuk integrasi yang lebih baik dengan komponen Material Design.
- **Title Bar Removal**: Menghapus Action Bar bawaan yang duplikat untuk memberikan ruang layar yang lebih luas dan tampilan yang lebih bersih, beralih sepenuhnya ke header kustom.

## [8.8.2] - 2025-10-27

### 🌐 EulerStream & TikTok Stability
- **Auto-Reconnection System**: Menambahkan mekanisme *Retry* otomatis hingga 5 kali dengan jeda waktu meningkat (*Exponential Backoff*) jika koneksi WebSocket terputus secara mendadak.
- **Enhanced Heartbeat**: Optimasi koneksi dengan `pingInterval` 30 detik untuk menjaga integritas socket dan mencegah *timeout* sepihak oleh ISP atau sistem Android.
- **5s Smart Delay**: Sistem secara cerdas mengabaikan perintah musik (#req, #skip, dll) selama 5 detik pertama setelah terhubung untuk mencegah "banjir" lagu lama, namun tetap menampilkan chat tersebut di log sebagai informasi.
- **System Live Log**: Pesan error koneksi, status penyambungan ulang, dan notifikasi sistem kini muncul langsung di Log Chat (Main UI) dengan ikon (ℹ️) untuk transparansi status koneksi.

### ⚙️ UI & UX Enhancements
- **Quick Access Settings**: Menambahkan fitur **Long-press** pada tombol toggle overlay di Bottom Sheet untuk masuk langsung ke pengaturan spesifik (Player, Queue, Chat, dll).
- **Improved Positioning Engine**: Sinkronisasi posisi (X, Y) yang lebih presisi saat menggunakan mode geser (*drag*) dan penyimpanan otomatis yang lebih reliabel.

### 🌐 Custom Overlay Improvements
- **Resource Optimization**: Peningkatan penanganan memori pada Custom WebView Overlay untuk menjamin notifikasi donasi (Saweria/Sociabuzz) tetap responsif 24/7.
- **Dynamic Scale Adjuster**: Perbaikan pada slider skala agar perubahan ukuran visual terasa lebih halus dan instan.

### 🐞 Bug Fixes
- Memperbaiki masalah *ghost connection* dimana koneksi lama tidak terputus sempurna saat berganti akun TikTok.
- Memperbaiki bug status UI yang macet di "Connecting" saat terjadi kegagalan otentikasi API Key.
- Perbaikan pada filter pesan duplikat agar tidak membuang pesan sistem yang penting.

## [8.7.0] - 2025-07-16

### 🌐 Peningkatan Custom Overlay
- **Hybrid Hiding Logic**: Mengganti sistem `View.GONE` menjadi `alpha = 0f` saat autohide. Hal ini mencegah sistem Android menangguhkan (*suspend*) proses JavaScript di WebView, memastikan notifikasi Saweria/Sociabuzz tetap terdeteksi 100% di background.
- **Instant WebView Wake-up**: Menambahkan pemanggilan `onResume()` saat overlay muncul kembali untuk memastikan performa rendering langsung maksimal tanpa delay.
- **Hot-Reload URL**: Perubahan URL di menu pengaturan kini langsung diterapkan secara real-time pada overlay yang sedang aktif tanpa perlu restart widget.
- **Stability Fix**: Memperbaiki konflik komunikasi JavaScript Bridge saat menggunakan lebih dari satu overlay dari domain yang sama.

### 🐞 Bug Fixes
- Memperbaiki masalah overlay yang sering "mogok" atau tidak mau muncul kembali setelah tersembunyi lama.
- Memperbaiki bug dimana video/audio di dalam WebView sering terhenti otomatis oleh sistem saat status GONE.

## [8.6.0] - 2025-07-15

### 🌐 Fitur Baru: Custom Overlay (Web-Based)
- **Multi-Slot Custom Overlay**: Sekarang kamu bisa menambahkan banyak overlay berbasis web (seperti Saweria, Sociabuzz, atau website eksternal lainnya) secara bebas.
- **Smart Auto-Hide Engine**:
    - **True Visibility State**: Overlay yang tidak aktif sekarang benar-benar diatur ke status `View.GONE`, menghemat resource GPU/CPU namun tetap "bangun" otomatis jika ada notifikasi baru.
    - **Advanced Wake-up**: Menggunakan *Mutation Observer* dan *AudioContext Hijacking* untuk mendeteksi notifikasi masuk atau media yang diputar di dalam WebView secara instan.
- **Precision Floating Adjuster**: Panel pengaturan terapung untuk mengatur **Ukuran (DP)**, **Skala**, dan **Opasitas Background** secara real-time langsung di atas overlay.
- **Simplified Workflow**: Alur penyimpanan yang lebih bersih—cukup "Simpan" konfigurasi tanpa mengganggu tampilan yang sedang aktif. Kontrol penuh melalui tombol **AKTIF/NONAKTIF**.

### ⚙️ Peningkatan Teknis & UI
- **Axis-Aligned Bounding Box**: Perbaikan pada sistem rotasi dan skala agar layout overlay tidak terpotong saat diputar.
- **Enhanced Settings UI**: Tampilan pengaturan yang lebih rapi dengan kategori Aksi Global (Nonaktifkan Semua).
- **Position Syncing**: Koordinat posisi (X, Y) sekarang tersinkronisasi otomatis setiap kali overlay digeser.

### 🐞 Bug Fixes
- Memperbaiki masalah overlay yang tetap menutupi layar meskipun transparan (Sekarang benar-benar `NOT_TOUCHABLE` saat tersembunyi).
- Memperbaiki bug timer autohide yang tidak ter-reset saat setelan diubah.

## [8.5.0] - 2025-06-25

### 🎁 Fitur Baru (TikTok Gift Enhancement)
- **TikTok Gift Icon Integration**: Notifikasi overlay sekarang dapat menampilkan ikon asli gift dari TikTok secara otomatis.
- **Smart Gift Detection**: Logika ekstraksi data gift diperbarui untuk mendukung format JSON terbaru dari TikTok/EulerStream, termasuk pengambilan nama gift dari teks deskripsi.
- **Gift Priority Setting**: Penambahan opsi di Bottom Sheet Settings untuk memilih antara menggunakan **Ikon Asli TikTok** (Prioritas) atau **Gambar Custom** pilihan sendiri.
- **Improved Duplicate Filter**: Sistem pelacakan ID pesan (`msgId`) yang lebih kuat untuk mencegah munculnya notifikasi ganda dari jalur WebSocket dan HTTP Polling.

### ⚙️ Peningkatan Teknis
- **JSON Chunk Logging**: Sistem logging sementara untuk membedah data JSON besar tanpa terpotong oleh batas Logcat (untuk kebutuhan debugging).
- **Glide Image Loading**: Optimalisasi pemuatan gambar dari URL eksternal untuk overlay yang lebih ringan.

### 🐞 Bug Fixes
- Memperbaiki masalah Nama Gift yang sering muncul sebagai "Gift" (default) menjadi nama asli (misal: "Rose").
- Memperbaiki masalah notifikasi gift/chat yang muncul dua kali (*double notification*).


## [8.3.0] - 2023-10-27

### 🚀 Fitur Baru
- **Independent Volume Control**: Penambahan slider volume terpisah untuk **Music**, **Chat TTS**, dan **Notification Overlay**.
- **Digital Volume Boost (LoudnessEnhancer)**: TTS sekarang mendukung penguatan suara hingga **200%** menggunakan amplifier digital agar suara asisten tetap terdengar kencang di atas musik.
- **Dynamic Audio Ducking**: Volume musik akan mengecil secara otomatis (Soft Ducking) sebesar 5-15% saat asisten atau notifikasi bersuara, dan kembali normal setelah selesai.

### 🛠️ Perbaikan & Peningkatan TTS (Text-to-Speech)
- **TTS-to-File Engine**: Mengubah sistem pembacaan teks menjadi file audio sementara (WAV) untuk mendapatkan kontrol volume yang lebih stabil dan presisi.
- **Indonesian Language Support**: Memaksa penggunaan locale `id-ID` agar suara asisten tetap berbahasa Indonesia meskipun sistem HP menggunakan bahasa lain.
- **Smart Filter Chat**: 
    - Mengabaikan pesan yang diawali dengan `@` (mention/tag).
    - Otomatis menyaring dan tidak membaca pesan yang merupakan *Command* (seperti `#req`, `#skip`, dll) berdasarkan pengaturan custom Anda.
    - Menghapus karakter `@` di tengah kalimat agar tidak dibaca "at".
- **Robust Fallback**: Menambahkan sistem cadangan jika mesin TTS error atau gagal membuat file, aplikasi akan otomatis beralih ke mode suara langsung tanpa crash.

### 🐞 Bug Fixes
- Memperbaiki masalah TTS Samsung yang volumenya sangat kecil.
- Memperbaiki interupsi audio yang menyebabkan musik berhenti (*pause*) saat asisten berbicara.
- Menambahkan pembersihan file sampah (`tts_cache.wav`) secara otomatis.

---
*Developed with ❤️ for the community.*
