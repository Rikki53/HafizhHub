package io.github.sammynashed.emran.ui.localization

/**
 * Bahasa Indonesia UI (Hafizh Hub stage 3).
 *
 * Emran's screens hardcode Arabic/English pairs (`if (ar) "…" else "…"`) in well over a
 * thousand places, so instead of touching every call site, the English branch is translated
 * here, centrally, by the shared [Text] composable whenever the app language is "id".
 * Exact matches cover the main screens (onboarding, tabs, prayer, Qur'an, dhikr, settings);
 * a few patterns cover strings built with numbers (countdowns, page/ayah counts, dates).
 * Anything not in the map falls back to English unchanged. Qur'an Arabic text and verse
 * translations never match a key, so they pass through untouched.
 */
object IndonesianUi {

    private val words = mapOf(
        // Tabs and navigation
        "Today" to "Hari Ini",
        "Quran" to "Al-Qur'an",
        "Dhikr" to "Dzikir",
        "Qibla" to "Kiblat",
        "More" to "Lainnya",
        "Back" to "Kembali",
        "Close" to "Tutup",
        "Done" to "Selesai",
        "Cancel" to "Batal",
        "Save" to "Simpan",
        "Delete" to "Hapus",
        "Edit" to "Ubah",
        "Copy" to "Salin",
        "Copied" to "Tersalin",
        "Search" to "Cari",
        "Clear" to "Bersihkan",
        "Next" to "Berikutnya",
        "Continue" to "Lanjut",
        "Share" to "Bagikan",
        "Settings" to "Pengaturan",
        "Open settings" to "Buka pengaturan",
        "Allow" to "Izinkan",
        "Retry" to "Coba lagi",
        "Download" to "Unduh",
        "Language" to "Bahasa",
        "Home" to "Beranda",

        // Prayer names and home hero
        "Fajr" to "Subuh",
        "Sunrise" to "Terbit",
        "Dhuhr" to "Zuhur",
        "Jumu'ah" to "Jumat",
        "Asr" to "Asar",
        "Maghrib" to "Magrib",
        "Isha" to "Isya",
        "Prayer times" to "Jadwal salat",
        "Adhan on" to "Azan menyala",
        "Adhan off" to "Azan mati",
        "Adhan" to "Azan",
        "Tomorrow" to "Besok",
        "Yesterday" to "Kemarin",
        "Now" to "Sekarang",
        "Ayah of the day" to "Ayat hari ini",
        "Read the full ayah" to "Baca ayat selengkapnya",
        "Explanation" to "Penjelasan",
        "Choose another ayah" to "Pilih ayat lain",
        "Back to today's ayah" to "Kembali ke ayat hari ini",

        // Hijri months (as shown on Home)
        "Muharram" to "Muharam",
        "Safar" to "Safar",
        "Rabi I" to "Rabiulawal",
        "Rabi II" to "Rabiulakhir",
        "Jumada I" to "Jumadilawal",
        "Jumada II" to "Jumadilakhir",
        "Rajab" to "Rajab",
        "Shaban" to "Syaban",
        "Ramadan" to "Ramadan",
        "Shawwal" to "Syawal",
        "Dhul Qadah" to "Zulkaidah",
        "Dhul Hijjah" to "Zulhijah",
        "Hijri" to "Hijriah",
        "Hijri date" to "Tanggal Hijriah",
        "Calendar" to "Kalender",
        "Islamic New Year" to "Tahun Baru Islam",
        "Ashura" to "Asyura",
        "Start of Ramadan" to "Awal Ramadan",
        "Eid al-Fitr" to "Idulfitri",
        "Day of Arafah" to "Hari Arafah",
        "Eid al-Adha" to "Iduladha",
        "Previous month" to "Bulan sebelumnya",
        "Next month" to "Bulan berikutnya",
        "You are in Ramadan" to "Anda sedang di bulan Ramadan",
        "Until Ramadan" to "Menuju Ramadan",

        // Onboarding
        "Get started" to "Mulai",
        "Allow notifications" to "Izinkan notifikasi",
        "Start using Hafizh Hub" to "Mulai menggunakan Hafizh Hub",
        "Not now" to "Nanti saja",
        "Prayer, Quran and dhikr,\nquietly and offline." to "Salat, Al-Qur'an, dan dzikir,\ndengan tenang, tanpa internet.",
        "Where are you?" to "Anda di mana?",
        "To work out the prayer times for your city." to "Untuk menghitung jadwal salat di kota Anda.",
        "Or choose your city" to "Atau pilih kota Anda",
        "Search a city or country" to "Cari kota atau negara",
        "Search a city…" to "Cari kota…",
        "No matches" to "Tidak ada yang cocok",
        "Reminders" to "Pengingat",
        "Hafizh Hub tells you at each prayer, and sends nothing anywhere." to
            "Hafizh Hub memberi tahu Anda setiap waktu salat, dan tidak mengirim apa pun ke mana pun.",
        "Not allowed. You can turn them on later in the phone's settings." to
            "Belum diizinkan. Anda bisa mengaktifkannya nanti di pengaturan HP.",
        "Choose the adhan" to "Pilih suara azan",
        "How should the adhan reach you?" to "Bagaimana azan sebaiknya terdengar?",
        // Segmented labels: short on purpose, so each fits one line even in Mode Sederhana.
        "My phone" to "Ikuti HP",
        "Quiet day" to "Siang tenang",
        "Wake me" to "Bangunkan",
        "Dhuhr and Asr only vibrate; the rest play the adhan. Silent is always respected." to
            "Zuhur dan Asar hanya bergetar; yang lain memutar azan. Mode senyap selalu dihormati.",
        "Fajr plays in full at alarm volume, even on silent. Change it any time in Settings." to
            "Azan Subuh diputar penuh dengan volume alarm, walau HP senyap. Bisa diubah kapan saja di Pengaturan.",
        "The adhan follows your phone's notification volume, silent mode and Do Not Disturb." to
            "Azan mengikuti volume notifikasi HP, mode senyap, dan Jangan Ganggu.",
        "You're all set" to "Semua sudah siap",
        "You can change any of this later in Settings." to "Semua ini bisa diubah nanti di Pengaturan.",
        "City" to "Kota",
        "Calculation" to "Perhitungan",
        "Calculation method" to "Metode perhitungan",
        "Asr calculation" to "Perhitungan Asar",
        "No reminders" to "Tanpa pengingat",
        "Phone's default sound" to "Suara bawaan HP",
        "Standard (Shafi'i, Maliki, Hanbali)" to "Standar (Syafi'i, Maliki, Hanbali)",
        "Hanafi" to "Hanafi",
        "Muslim World League" to "Liga Muslim Dunia",
        "Egyptian General Authority" to "Otoritas Umum Mesir",
        "Umm Al-Qura (Mecca)" to "Ummul Qura (Mekkah)",
        "Islamic Society of North America" to "Masyarakat Islam Amerika Utara",
        "University of Islamic Sciences, Karachi" to "Universitas Ilmu Islam, Karachi",
        "Use my current location" to "Pakai lokasi saya sekarang",
        "Stays on your device, sent nowhere. Asked once only." to
            "Tetap di HP Anda, tidak dikirim ke mana pun. Hanya ditanya sekali.",
        "Finding your location..." to "Mencari lokasi Anda...",
        "Couldn't find your location. Try somewhere more open, or pick your city below." to
            "Lokasi tidak ditemukan. Coba di tempat yang lebih terbuka, atau pilih kota di bawah.",
        "Location permission denied. You can pick your city from the list instead." to
            "Izin lokasi ditolak. Anda bisa memilih kota dari daftar.",
        "Location is switched off on this device. Turn it on and Hafizh Hub will carry on by itself." to
            "Lokasi di HP ini mati. Nyalakan, dan aplikasi akan melanjutkan sendiri.",
        "Turn on location" to "Nyalakan lokasi",
        "Greg." to "Masehi",

        // Last onboarding screen (AlertsGuide): keep the phone from switching the app off.
        "One last small step" to "Satu langkah kecil lagi",
        "Your phone tries to save battery by switching off apps you haven't opened for a while. If that happens to Hafizh Hub, the adhan may not ring. This takes one minute, and you only do it once." to
            "HP Anda menghemat baterai dengan mematikan aplikasi yang lama tidak dibuka. Kalau Hafizh Hub ikut dimatikan, azan bisa tidak berbunyi. Ini hanya semenit, dan cukup sekali saja.",
        "Let Hafizh Hub start by itself" to "Izinkan Hafizh Hub berjalan sendiri",
        "Don't let your phone put Hafizh Hub to sleep" to "Jangan biarkan HP menidurkan Hafizh Hub",
        "Tap “Open the setting” below." to "Ketuk “Buka pengaturan” di bawah.",
        "Find “Hafizh Hub” in the list." to "Cari “Hafizh Hub” di daftar.",
        "Switch it on." to "Nyalakan tombolnya.",
        "Find “Hafizh Hub”." to "Cari “Hafizh Hub”.",
        "Switch on “Allow auto-launch” and “Allow background activity”." to
            "Nyalakan “Izinkan mulai otomatis” dan “Izinkan aktivitas di latar belakang”.",
        "Find “Hafizh Hub” and turn off “Manage automatically”." to
            "Cari “Hafizh Hub”, lalu matikan “Kelola otomatis”.",
        "Turn on all three switches: Auto-launch, Secondary launch and Run in background." to
            "Nyalakan ketiga tombolnya: mulai otomatis, mulai sekunder, dan berjalan di latar belakang.",
        "Tap “Open the setting” below (if nothing opens, open the Phone Master app)." to
            "Ketuk “Buka pengaturan” di bawah (kalau tidak ada yang terbuka, buka aplikasi Phone Master).",
        "Choose “Auto-start management”." to "Pilih “Pengelolaan mulai otomatis”.",
        "Switch on “Hafizh Hub”." to "Nyalakan “Hafizh Hub”.",
        "Open Mobile Manager, then Auto-start manager." to "Buka Mobile Manager, lalu pengelola mulai otomatis.",
        "Allow it." to "Izinkan.",
        "Open “Never sleeping apps” and add “Hafizh Hub”." to
            "Buka “Aplikasi yang tidak pernah tidur”, lalu tambahkan “Hafizh Hub”.",
        "Also switch off “Put unused apps to sleep”." to
            "Matikan juga “Tidurkan aplikasi yang tidak dipakai”.",
        "Don't limit Hafizh Hub's battery" to "Jangan batasi baterai Hafizh Hub",
        "Your phone will ask. Choose “Allow”." to "HP akan bertanya. Pilih “Izinkan”.",
        "Ask now" to "Minta sekarang",
        "I've done it" to "Sudah saya nyalakan",
        "Later, from Settings" to "Nanti saja, dari Pengaturan",

        // Choose an ayah for the home screen (AyahPickerScreen).
        "Choose an ayah" to "Pilih ayat",
        "It becomes today's ayah until midnight" to "Menjadi ayat hari ini sampai tengah malam",
        "Surah and ayah number, or words from it" to "Surah, nomor ayat, atau kata-katanya",
        "e.g. 2:255 · Al-Kahf 10 · Kahf" to "Contoh: 2:255 · Al-Kahfi 10 · Al-Kahfi",
        "Loading…" to "Memuat…",
        "Nothing found. Try a surah and ayah number." to "Tidak ditemukan. Coba nama surah dan nomor ayatnya.",
        "Last read" to "Terakhir dibaca",
        "Popular ayat" to "Ayat pilihan",

        // Qur'an home and reader
        "Continue reading" to "Lanjut membaca",
        "Start reading" to "Mulai membaca",
        "Listen" to "Dengarkan",
        "Reciters" to "Qari",
        "Saved" to "Tersimpan",
        "Khatmah" to "Khataman",
        "Video" to "Video",
        "Surah, ayah or 2:255" to "Surah, ayat, atau 2:255",
        "Surahs" to "Surah",
        "Juz" to "Juz",
        "No surah or ayah has these words. Try typing them in Arabic." to
            "Tidak ada surah atau ayat dengan kata itu. Coba ketik dalam bahasa Arab.",
        "Select Surah" to "Pilih Surah",
        "Search Surah..." to "Cari surah...",
        "Meccan" to "Makkiyah",
        "Medinan" to "Madaniyah",
        "Bookmark" to "Penanda",
        "Bookmark removed" to "Penanda dihapus",
        "Colour key" to "Keterangan warna",
        "Tajweed colour key" to "Keterangan warna tajwid",
        "Preparing…" to "Menyiapkan…",
        "Stop" to "Berhenti",
        "Start reciting" to "Mulai membaca",
        "Start over" to "Mulai lagi",
        "Reveal all" to "Tampilkan semua",
        "Day" to "Siang",
        "Night" to "Malam",
        "Black" to "Hitam",
        "Continuous Mode" to "Mode bersambung",
        "Continuous" to "Bersambung",
        "Isolated Surah" to "Surah terpisah",
        "Layout Mode" to "Mode tampilan",
        "Swipe Pages" to "Geser halaman",
        "Scroll View" to "Gulir",
        "Auto Scroll" to "Gulir otomatis",
        "Auto-Scroll" to "Gulir otomatis",
        "Speed" to "Kecepatan",
        "This tafsir has nothing on this ayah." to "Tafsir ini tidak membahas ayat ini.",
        "Make a video from this ayah" to "Buat video dari ayat ini",
        "Choose a tafsir" to "Pilih tafsir",
        "Arabic" to "Bahasa Arab",
        "More tafsirs to download" to "Tafsir lain untuk diunduh",
        "Adding…" to "Menambahkan…",
        "Add a tafsir from a file" to "Tambah tafsir dari berkas",
        "Tafsir files (.emtafsir) come from the Emran channel. The app itself stays offline." to
            "Berkas tafsir (.emtafsir) berasal dari kanal Emran. Aplikasi ini tetap tanpa internet.",
        "That file is not a valid tafsir pack" to "Berkas itu bukan paket tafsir yang sah",
        "No bookmarks yet. In the Qur'an, tap any ayah and choose \"I stopped here\", or tap the bookmark at the top." to
            "Belum ada penanda. Di Al-Qur'an, ketuk ayat mana pun lalu pilih \"Saya berhenti di sini\", atau ketuk penanda di atas.",
        "Where you stopped" to "Tempat Anda berhenti",
        "Remove bookmark" to "Hapus penanda",
        "Nothing saved yet. Tap the bookmark on any dhikr or hadith and it shows up here." to
            "Belum ada yang tersimpan. Ketuk penanda pada dzikir atau hadis, nanti muncul di sini.",
        "Daily adhkar" to "Dzikir harian",

        // Dhikr and adhkar
        "Salawat upon the Prophet ﷺ" to "Salawat kepada Nabi ﷺ",
        "Choose a dhikr" to "Pilih dzikir",
        "Sound off" to "Suara mati",
        "Sound on" to "Suara menyala",
        "Reset" to "Ulangi",
        "Adhkar" to "Dzikir",
        "Morning, evening" to "Pagi, petang",
        "Tasbeeh" to "Tasbih",
        "Friday: salawat upon the Prophet ﷺ" to "Jumat: salawat kepada Nabi ﷺ",
        "New tasbeeh" to "Tasbih baru",
        "New Tasbih Counter" to "Penghitung Tasbih Baru",
        "Create" to "Buat",
        "Arabic Text (Required)" to "Teks Arab (Wajib)",
        "English Translation (Optional)" to "Terjemahan (Opsional)",
        "Target Goal" to "Target Jumlah",
        "Choose a colour" to "Pilih warna",
        "Add your own" to "Tambah sendiri",
        "Hisn al-Muslim" to "Hisnul Muslim",
        "Morning Adhkar" to "Dzikir Pagi",
        "Evening Adhkar" to "Dzikir Petang",
        "After Prayer" to "Sesudah Salat",
        "Before Sleep" to "Sebelum Tidur",
        "Upon Waking" to "Saat Bangun Tidur",
        "Dress, Wudu & Home" to "Pakaian, Wudu & Rumah",
        "Mosque & Adhan" to "Masjid & Azan",
        "Inside the Prayer" to "Di Dalam Salat",
        "Night & Sleep" to "Malam & Tidur",
        "Hardship & Protection" to "Kesulitan & Perlindungan",
        "Family, Sickness & Death" to "Keluarga, Sakit & Kematian",
        "Weather & Moon" to "Cuaca & Bulan",
        "Food & Fasting" to "Makanan & Puasa",
        "Manners & Marriage" to "Adab & Pernikahan",
        "Travel & Hajj" to "Perjalanan & Haji",
        "Repentance & Remembrance" to "Tobat & Dzikir",
        "New dhikr" to "Dzikir baru",
        "Write your own adhkar and du'as here, then count, save and share them like any other." to
            "Tulis dzikir dan doa Anda sendiri di sini, lalu hitung, simpan, dan bagikan seperti yang lain.",
        "Add a dhikr" to "Tambah dzikir",
        "Delete this dhikr?" to "Hapus dzikir ini?",
        "Edit dhikr" to "Ubah dzikir",
        "The dhikr" to "Dzikirnya",
        "Translation (optional)" to "Terjemahan (opsional)",
        "How many times" to "Berapa kali",
        "Source or note (optional)" to "Sumber atau catatan (opsional)",
        "Adhkar complete" to "Dzikir selesai",
        "May Allah accept it from you" to "Semoga Allah menerimanya dari Anda",
        "Start again" to "Mulai lagi",
        "Floating dhikr" to "Dzikir melayang",
        "Every 15 min" to "Setiap 15 menit",
        "Every 30 min" to "Setiap 30 menit",
        "Every hour" to "Setiap jam",
        "Every 2 hours" to "Setiap 2 jam",
        "Every 3 hours" to "Setiap 3 jam",

        // Qibla
        "Compass" to "Kompas",
        "Hold the phone upright" to "Pegang HP tegak",
        "Show the Qibla in your room" to "Tampilkan arah kiblat di ruangan Anda",
        "Camera access is off. You can allow it in the phone's settings." to
            "Akses kamera mati. Anda bisa mengizinkannya di pengaturan HP.",
        "Finding the direction…" to "Mencari arah…",
        "You're facing the Qibla" to "Anda menghadap kiblat",
        "Turn right" to "Putar ke kanan",
        "Turn left" to "Putar ke kiri",
        "Compass is unsure: move the phone in a figure 8" to
            "Kompas belum yakin: gerakkan HP membentuk angka 8",

        // Settings (More tab)
        "Hadith" to "Hadis",
        "Prophet stories" to "Kisah Nabi",
        "Playlists" to "Daftar Putar",
        "Simple mode" to "Mode Sederhana",
        "Listen to recitation" to "Dengar Murotal",
        "Bigger words and only the essentials" to "Tulisan lebih besar, menu seperlunya saja",
        // Nature video backgrounds (stage 9)
        "Nature" to "Alam",
        "Rain" to "Hujan",
        "Sea" to "Laut",
        "Forest waterfall" to "Hutan & air terjun",
        "Sky" to "Langit",
        "Adhan and reminders" to "Azan dan pengingat",
        "Needs attention" to "Perlu perhatian",
        "App" to "Aplikasi",
        "Help and about" to "Bantuan dan tentang",
        "Help & about" to "Bantuan & tentang",
        "Update" to "Perbarui",
        "Prayer times in notifications" to "Jadwal salat di notifikasi",
        "On" to "Menyala",
        "Off" to "Mati",
        "Reliable alerts" to "Peringatan yang andal",
        "All set" to "Semua beres",
        "Language, clock, background and storage" to "Bahasa, jam, latar, dan penyimpanan",
        "Clock" to "Jam",
        "Background" to "Latar",
        "Live" to "Hidup",
        "Calm" to "Tenang",
        "Storage & downloads" to "Penyimpanan & unduhan",
        "Support Emran" to "Dukung Emran",
        "Free, no ads" to "Gratis, tanpa iklan",
        "Reach us, update the app, and meet Emran" to "Hubungi kami, perbarui aplikasi, dan kenali Emran",
        "Report a problem" to "Laporkan masalah",
        "Suggest a feature" to "Usulkan fitur",
        "Updates" to "Pembaruan",
        "Checking…" to "Memeriksa…",
        "About Emran" to "Tentang Emran",
        "About" to "Tentang",
        "The prosperity of the soul" to "Kemakmuran jiwa",
        "What Emran is and what it does" to "Apa itu Emran dan apa gunanya",
        "Thanks to our testers" to "Terima kasih untuk para penguji",
        "Our early testers and what they said" to "Para penguji awal kami dan kata mereka",
        "Developer" to "Pengembang",
        "Who made it" to "Siapa yang membuat",
        "Open source" to "Sumber terbuka",
        "Licence, libraries and fonts" to "Lisensi, pustaka, dan huruf",
        "Privacy" to "Privasi",
        "No tracking, no account, offline" to "Tanpa pelacakan, tanpa akun, tanpa internet",
        "Version" to "Versi",
        "Version and build number" to "Versi dan nomor bangun",
        "Update Emran" to "Perbarui Emran",
        "Check for updates" to "Periksa pembaruan",
        "You're up to date" to "Sudah yang terbaru",
        "Up to date" to "Sudah terbaru",
        "Open the channel" to "Buka kanal",
        "Dark" to "Gelap",
        "Light" to "Terang",
        "Follow system" to "Ikuti sistem",
        "New!" to "Baru!",
        "Offline" to "Tanpa internet",
        "Failed" to "Gagal",
        "Failed to open WhatsApp" to "Gagal membuka WhatsApp",
        "System sound" to "Suara sistem",
        "Every Friday" to "Setiap Jumat",
        "Every day" to "Setiap hari",
        "Default time" to "Waktu bawaan",

        // Prayer settings
        "Prayer calculation" to "Perhitungan salat",
        "How Emran works out prayer times where you are" to "Cara aplikasi menghitung jadwal salat di tempat Anda",
        "Follow my location" to "Ikuti lokasi saya",
        "Location" to "Lokasi",
        "Method" to "Metode",
        "High latitude" to "Lintang tinggi",
        "Fine-tune minutes" to "Sesuaikan menit",
        "Iqama" to "Iqamah",
        "Minutes after adhan" to "Menit sesudah azan",
        "Asr time" to "Waktu Asar",
        "For places where the sun may never reach the Fajr or Isha angle." to
            "Untuk tempat di mana matahari mungkin tidak mencapai sudut Subuh atau Isya.",
        "Keep all of these on so the adhan arrives on time" to
            "Biarkan semua ini menyala agar azan datang tepat waktu",
        "Automatic (recommended)" to "Otomatis (disarankan)",
        "Middle of the night" to "Tengah malam",
        "One-seventh of the night" to "Sepertujuh malam",
        "Angle-based (proportional)" to "Berdasarkan sudut (proporsional)",
        "None (astronomical only)" to "Tidak ada (astronomi saja)",
        "Hanafi School" to "Mazhab Hanafi",
        "Kemenag (Indonesia)" to "Kemenag (Indonesia)",
        "Prayer times updated for where you are" to "Jadwal salat diperbarui untuk tempat Anda",
        "Couldn't find you just now. Emran will try again when you open it." to
            "Lokasi belum ditemukan. Aplikasi akan mencoba lagi saat dibuka.",
        "Location wasn't allowed, so your chosen place stays." to
            "Lokasi tidak diizinkan, jadi tempat pilihan Anda tetap dipakai.",
        "Adhan sound" to "Suara azan",
        "A short adhan: tap a voice to hear it" to "Azan singkat: ketuk suara untuk mendengarnya",
        "Your phone's own notification sound" to "Suara notifikasi HP Anda",
        "Calm and gentle" to "Tenang dan lembut",
        "Clear and melodious" to "Jernih dan merdu",
        "Deep and majestic" to "Dalam dan megah",
        "Couldn't play the preview" to "Pratinjau tidak bisa diputar",
        "Notifications" to "Notifikasi",
        "Without this no alert can show" to "Tanpa ini peringatan tidak bisa muncul",
        "Exact alarms" to "Alarm tepat waktu",
        "Fires the adhan on the second, not minutes late" to
            "Azan berbunyi tepat pada detiknya, tidak terlambat menit",
        "Battery unrestricted" to "Baterai tanpa batasan",
        "Stops Android freezing Emran in the background" to
            "Mencegah Android membekukan aplikasi di latar belakang",
        "Without it your phone may stop Emran, and the adhan won't ring" to
            "Tanpa ini HP mungkin menghentikan aplikasi, dan azan tidak berbunyi",
        "Open the setting" to "Buka pengaturan",
        "I've already done this" to "Saya sudah melakukan ini",
        "Send a test alert" to "Kirim peringatan uji",
        "Test alert sent" to "Peringatan uji terkirim",
        "For the adhan to reach you on time even when Emran is closed, all of these must be on." to
            "Agar azan sampai tepat waktu walau aplikasi tertutup, semua ini harus menyala.",
        "Nudge a prayer by a few minutes if your local timetable differs." to
            "Geser waktu salat beberapa menit bila jadwal setempat berbeda.",
        "No change" to "Tidak berubah",
        "A daily notification at this time." to "Notifikasi harian pada jam ini.",

        // Reciters and player (Hafizh Hub stages 4–5)
        "Hear Al-Fatiha in each voice, then pick yours" to "Dengarkan Al-Fatihah dari tiap qari, lalu pilih qari Anda",
        "Your reciter" to "Qari Anda",
        "Preview" to "Dengarkan contoh",
        "Plays whole surahs, no ayah marking" to "Memutar surah utuh, tanpa penanda ayat",
        "The whole Qur'an is on your phone" to "Al-Qur'an lengkap sudah di HP Anda",
        "1 surah on your phone" to "1 surah di HP Anda",
        "Qur'an player" to "Pemutar Al-Qur'an",
        "Pick a surah to listen to" to "Pilih surah untuk didengarkan",
        "The whole surah" to "Surah utuh",
        "Bismillah" to "Basmalah",
        "Sleep timer" to "Timer tidur",
        "Stop the recitation" to "Hentikan murotal",
        "The recitation fades out gently, then pauses" to "Murotal perlahan mengecil suaranya, lalu berhenti",
        "The recitation and nature sound fade out gently, then stop" to "Murotal dan suara alam perlahan mengecil, lalu berhenti",
        "Nature sounds" to "Suara alam",
        "In 5 minutes" to "5 menit lagi",
        "In 10 minutes" to "10 menit lagi",
        "Stops when the surah ends" to "Berhenti saat surah selesai",
        "When the surah ends" to "Saat surah selesai",
        "In 15 minutes" to "15 menit lagi",
        "In 30 minutes" to "30 menit lagi",
        "In 45 minutes" to "45 menit lagi",
        "In 1 hour" to "1 jam lagi",
        "Repeat" to "Ulangi",
        "Repeat the ayah" to "Ulangi ayat ini",
        "Repeat the surah" to "Ulangi surah ini",
        "The same ayah again and again, for memorising" to "Ayat yang sama berulang-ulang, untuk menghafal",
        "The surah starts over when it ends" to "Surah dimulai lagi dari awal setelah selesai",
        "Plays straight through" to "Diputar terus sampai selesai",
        "The whole surah repeats" to "Surah utuh diulang",
        "The Bismillah repeats" to "Basmalah diulang",
        "Queue" to "Antrean",
        "Add from your downloads" to "Tambah dari unduhan Anda",
        "Add a surah" to "Tambah surah",
        "To add more surahs, download them first from Listen in the reader." to
            "Untuk menambah surah lain, unduh dulu lewat tombol Dengarkan di mushaf.",
        "Remove" to "Hapus dari antrean",
        "Play/pause" to "Putar/jeda",
        "Previous ayah" to "Ayat sebelumnya",
        "Next ayah" to "Ayat berikutnya",
        // Khataman berkelompok (GroupKhatmahScreens)
        "My khatmah" to "Khataman saya",
        "YOUR GROUPS" to "GRUP ANDA",
        "Create a group" to "Buat grup",
        "Join with a code" to "Gabung dengan kode",
        "Join a group" to "Gabung grup",
        "Join" to "Gabung",
        "1 member" to "1 anggota",
        "A friend" to "Seorang teman",
        "A member who left" to "Anggota yang sudah keluar",
        "a member who left" to "anggota yang sudah keluar",
        "Friends" to "Teman-teman",
        "Group" to "Grup",
        "Group name" to "Nama grup",
        "Give the group a name" to "Beri nama grupnya",
        "Group progress" to "Kemajuan grup",
        "Group khatmah news" to "Kabar khataman grup",
        "Invite code" to "Kode undangan",
        "Invite friends" to "Undang teman",
        "Copy the invite" to "Salin undangan",
        "Share invite" to "Bagikan undangan",
        "Share the invite" to "Bagikan undangan",
        "Invite copied, send it to them" to "Undangan tersalin, kirimkan ke teman Anda",
        "Paste the invite code" to "Tempel kode undangan",
        "Paste" to "Tempel",
        "They join with it and take juz from the free ones" to "Teman Anda gabung dengan kode ini, lalu mengambil juz yang masih kosong",
        "Make a group, send the invite to your friends, and take a juz each. You see who is reading what, and when the whole Qur'an is finished." to
            "Buat grup, kirim undangannya ke teman-teman, lalu masing-masing mengambil satu juz. Anda bisa melihat siapa membaca apa, dan kapan Al-Qur'an selesai dikhatamkan bersama.",
        "Read the Qur'an together, juz by juz" to "Baca Al-Qur'an bersama, juz demi juz",
        "Your own reading of the muṣḥaf, juz by juz" to "Bacaan mushaf Anda sendiri, juz demi juz",
        "THE 30 JUZ" to "30 JUZ",
        "LATEST" to "TERBARU",
        "Statistics" to "Statistik",
        "Stats" to "Statistik",
        "Completion trend" to "Perkembangan penyelesaian",
        "Finished juz over the last 7 days" to "Juz yang selesai dalam 7 hari terakhir",
        "By status" to "Menurut status",
        "Finished" to "Selesai",
        "finished" to "selesai",
        "Reading" to "Sedang dibaca",
        "Not started" to "Belum mulai",
        "Not reading now" to "Sedang tidak membaca",
        "Free" to "Kosong",
        "Every juz is taken." to "Semua juz sudah diambil.",
        "Free. Take it and it is yours until you let it go." to "Masih kosong. Ambil juz ini, jadi bagian Anda sampai Anda lepaskan.",
        "I will read this juz" to "Saya akan membaca juz ini",
        "I will read (free juz)" to "Saya akan membaca (juz kosong)",
        "I finished" to "Sudah selesai",
        "I finished it" to "Saya sudah menyelesaikannya",
        "Let it go" to "Lepaskan",
        "Take or mark juz" to "Ambil atau tandai juz",
        "Tap a juz to open it in the muṣḥaf." to "Ketuk juz untuk membukanya di mushaf.",
        "Open in muṣḥaf" to "Buka di mushaf",
        "You are reading this juz" to "Anda sedang membaca juz ini",
        "You finished this juz" to "Anda sudah menyelesaikan juz ini",
        "Your juz are kept for you" to "Juz Anda disimpan untuk Anda",
        "Your progress" to "Kemajuan Anda",
        "Your name" to "Nama Anda",
        "Write your name" to "Tulis nama Anda",
        "Your avatar" to "Foto Anda",
        "You" to "Anda",
        "Leave" to "Keluar",
        "Leave this group" to "Keluar dari grup ini",
        "End for everyone" to "Akhiri untuk semua",
        "The creator ended this group for everyone" to "Pembuat grup mengakhiri grup ini untuk semua anggota",
        "The group and everyone's progress are deleted, for everyone. This cannot be undone." to
            "Grup dan kemajuan semua anggota dihapus untuk semua orang. Ini tidak bisa dibatalkan.",
        "You leave for good. The juz you are reading go back to the group; the juz you finished stay finished." to
            "Anda keluar selamanya. Juz yang sedang Anda baca kembali ke grup; juz yang sudah Anda selesaikan tetap tercatat selesai.",
        "The khatmah is complete" to "Khataman selesai",
        "Your group finished the whole Qur'an. May Allah accept it from all of you." to
            "Grup Anda sudah mengkhatamkan Al-Qur'an. Semoga Allah menerimanya dari Anda semua.",
        "May Allah accept it from you." to "Semoga Allah menerimanya dari Anda.",
        "Couldn't end it. Check the connection" to "Tidak bisa mengakhiri grup. Periksa internet Anda",
        "No connection. Try again" to "Tidak ada internet. Coba lagi",
        "That code is damaged or cut off" to "Kode itu rusak atau terpotong",
        " and more" to " dan lainnya",
        // Hadis (UI Inggris/Arab; layar Indonesia ada di HadithIdScreens)
        "Ready to read" to "Siap dibaca",
        "Download more" to "Unduh kitab lain",
        "Fetched only when you tap, then kept on your device. Nothing runs in the background." to
            "Diunduh hanya saat Anda mengetuk, lalu disimpan di HP Anda. Tidak ada yang berjalan di latar belakang.",
        "Failed. Tap to retry" to "Gagal. Ketuk untuk mencoba lagi",
        "Search, or type a hadith number" to "Cari hadis, atau ketik nomornya",
        "Search adhkar…" to "Cari dzikir…",
        "No results in adhkar." to "Tidak ada hasil di dzikir.",
        "No results in hadith." to "Tidak ada hasil di hadis.",
        "Type at least two letters." to "Ketik minimal dua huruf.",
        "Sahih hadith only: Bukhari and Muslim, and from the Sunan what Al-Albani graded sahih and no scholar listed in our sources graded weak. Some hadith show no number until we can confirm it." to
            "Hadis sahih saja: Bukhari dan Muslim, dan dari kitab Sunan yang dinilai sahih oleh Al-Albani dan tidak dinilai lemah oleh ulama dalam sumber kami. Sebagian hadis belum ditampilkan nomornya sampai kami yakin.",


        // Audit poin 10: seluruh layar (Tentang, video ayat, azan, tema, dzikir melayang, dll)
        "A living sky that follows the prayers" to "Langit hidup yang mengikuti waktu salat",
        "A new version" to "Versi baru",
        "A simple, open-source Islamic companion: prayer times and adhan, the Quran and Hifz, adhkar and hadith." to "Teman Islami sederhana dan sumber terbuka: jadwal salat dan azan, Al-Qur'an dan hafalan, dzikir, dan hadis.",
        "About the developer" to "Tentang pengembang",
        "Adhan right on time" to "Azan tepat waktu",
        "Already up to date" to "Sudah versi terbaru",
        "Android didn't finish the install last time. Try again." to "Android belum menyelesaikan pemasangan sebelumnya. Coba lagi.",
        "Built with" to "Dibuat dengan",
        "Coordinates" to "Koordinat",
        "Couldn't check online" to "Tidak bisa memeriksa secara daring",
        "Couldn't open Telegram" to "Tidak bisa membuka Telegram",
        "Couldn't update" to "Tidak bisa memperbarui",
        "Details for a bug report" to "Rincian untuk laporan kesalahan",
        "Device" to "Perangkat",
        "Emran doesn't track your location or how you use it." to "Hafizh Hub tidak melacak lokasi Anda atau cara Anda menggunakannya.",
        "Every line of Emran is public: you can read it, check what it does, and contribute." to "Setiap baris kode Emran terbuka untuk umum: Anda bisa membacanya, memeriksa cara kerjanya, dan ikut berkontribusi. Hafizh Hub dibangun dari Emran (GPL-3.0).",
        "Everything works offline, including Hifz, tafsir and every hadith book. It only goes online when you ask it to: Check for updates, or downloading a reciter's recitation. The site and Telegram build also asks the site twice a day whether a new version exists (one small file, nothing about you); switch it off in Settings > Updates." to "Semuanya bekerja tanpa internet, termasuk hafalan, tafsir, dan semua kitab hadis yang sudah diunduh. Aplikasi hanya memakai internet saat Anda memintanya: memeriksa pembaruan, mengunduh murotal qari, katalog qari, atau kitab hadis. Versi situs dan Telegram juga menanyakan situs dua kali sehari apakah ada versi baru (satu berkas kecil, tanpa data tentang Anda); matikan di Pengaturan > Pembaruan.",
        "Hifz: listens and reveals the words" to "Hafalan: mendengarkan dan menampilkan kata",
        "I'm Sammy Nashed. I build apps that serve Muslims, respect their privacy, and try to be both well made and beautiful." to "Saya Sammy Nashed. Saya membuat aplikasi yang melayani umat Muslim, menghormati privasi mereka, dan berusaha dibuat dengan baik serta indah.",
        "In Arabic and English" to "Dalam bahasa Arab, Inggris, dan Indonesia",
        "In Hifz mode your voice is analysed on your device only. It is never sent or saved." to "Dalam mode hafalan, suara Anda dianalisis hanya di perangkat Anda. Suara itu tidak pernah dikirim atau disimpan.",
        "Later" to "Nanti",
        "Leave Emran?" to "Keluar dari Hafizh Hub?",
        "Let Emran install updates (only once): turn on \"Allow from this source\", then come back and the update carries on by itself." to "Izinkan Hafizh Hub memasang pembaruan (sekali saja): nyalakan \"Izinkan dari sumber ini\", lalu kembali dan pembaruan berjalan sendiri.",
        "Licence" to "Lisensi",
        "Muṣḥaf text and font: King Fahd Glorious Qur'an Printing Complex. Ayah-of-the-day tafsir: Al-Mukhtasar, Tafsir Center for Quranic Studies (QuranEnc.com). English translation: Saheeh International. Indonesian hadith translation: Hadith API by gadingnst (MIT), from tafsirq.com. Reciter catalogue: MP3Quran. Amiri, Noto Naskh, Readex Pro, Outfit and Scheherazade New fonts under the SIL OFL 1.1." to "Teks dan huruf mushaf: Kompleks Percetakan Al-Qur'an Raja Fahd. Tafsir ayat hari ini: Al-Mukhtasar, Pusat Tafsir untuk Studi Al-Qur'an (QuranEnc.com). Terjemahan Inggris: Saheeh International. Terjemahan hadis Indonesia: Hadith API oleh gadingnst (MIT), dari tafsirq.com. Katalog qari: MP3Quran. Huruf Amiri, Noto Naskh, Readex Pro, Outfit, dan Scheherazade New berlisensi SIL OFL 1.1.",
        "No account" to "Tanpa akun",
        "No analytics, no ads" to "Tanpa analitik, tanpa iklan",
        "No analytics, no crash reports, no adverts." to "Tanpa analitik, tanpa laporan kerusakan, tanpa iklan.",
        "No email, no password. Open it and start." to "Tanpa email, tanpa kata sandi. Buka dan mulai.",
        "No tracking" to "Tanpa pelacakan",
        "Not an update file" to "Bukan berkas pembaruan",
        "On your phone only" to "Hanya di HP Anda",
        "One step first" to "Satu langkah dulu",
        "Qibla compass and camera" to "Kompas kiblat dan kamera",
        "Reading the file…" to "Membaca berkas…",
        "Some networks block the update site. Open the channel to see whether there is a newer version, and if there is, install it over this one; your data stays." to "Sebagian jaringan memblokir situs pembaruan. Buka salurannya untuk melihat apakah ada versi lebih baru. Jika ada, pasang menimpa versi ini; data Anda tetap ada.",
        "Star the project on GitHub ⭐" to "Beri bintang proyek ini di GitHub ⭐",
        "Stay" to "Tetap di sini",
        "Tap \"Update\" on Android's screen. Emran closes for a moment and comes back as the new version, with your data as it was." to "Ketuk \"Perbarui\" pada layar Android. Hafizh Hub tertutup sebentar lalu kembali sebagai versi baru, dengan data Anda seperti semula.",
        "Tasbeeh, adhkar and hadith" to "Tasbih, dzikir, dan hadis",
        "Text and fonts" to "Teks dan huruf",
        "The adhan will still reach you on time." to "Azan tetap sampai kepada Anda tepat waktu.",
        "The download stopped or arrived incomplete, so nothing in the app changed. Try again, or get the update from the channel." to "Unduhan berhenti atau tiba tidak lengkap, jadi tidak ada yang berubah di aplikasi. Coba lagi, atau ambil pembaruan dari salurannya.",
        "The file is incomplete or damaged, so nothing in the app changed. Download it again from the channel, or get the full app." to "Berkasnya tidak lengkap atau rusak, jadi tidak ada yang berubah di aplikasi. Unduh lagi dari salurannya, atau ambil aplikasi lengkapnya.",
        "The file is small because it carries only what's new; the rest comes from the Emran already on your phone. Your data and settings stay as they are." to "Berkasnya kecil karena hanya berisi yang baru; sisanya dari aplikasi yang sudah ada di HP Anda. Data dan pengaturan Anda tetap seperti semula.",
        "The muṣḥaf with tajweed colours" to "Mushaf dengan warna tajwid",
        "This file is for another version" to "Berkas ini untuk versi lain",
        "This file isn't an Emran update. Update files end in .emran and are posted on the Emran channel." to "Berkas ini bukan pembaruan aplikasi. Berkas pembaruan berakhiran .emran dan diterbitkan di saluran resmi.",
        "Try again" to "Coba lagi",
        "Update file" to "Berkas pembaruan",
        "Update now" to "Perbarui sekarang",
        "What's between you and your Lord stays yours." to "Apa yang ada antara Anda dan Tuhan Anda tetap milik Anda.",
        "Works fully offline" to "Bekerja penuh tanpa internet",
        "You're free to use, study, change and share it, as long as any changed version you share stays open source under the same licence." to "Anda bebas menggunakan, mempelajari, mengubah, dan membagikannya, asalkan versi ubahan yang Anda bagikan tetap sumber terbuka dengan lisensi yang sama.",
        "Your privacy" to "Privasi Anda",
        "Your recitation stays on your phone" to "Bacaan Anda tetap di HP Anda",
        "Your settings, your own dhikrs and your bookmarks stay on your device." to "Pengaturan, dzikir tulisan Anda, dan penanda Anda tetap di perangkat Anda.",
        "Ayah videos need the nature clips that play behind the verse." to "Video ayat membutuhkan klip alam yang diputar di belakang ayat.",
        "Background pack" to "Paket latar",
        "Choose a background first" to "Pilih latar dulu",
        "Couldn't download the background. Check your connection." to "Latar tidak bisa diunduh. Periksa koneksi Anda.",
        "Couldn't download the recitation from everyayah.com. Check your connection, or try another network." to "Murotal tidak bisa diunduh dari everyayah.com. Periksa koneksi Anda, atau coba jaringan lain.",
        "Couldn't make the video on this phone." to "Video tidak bisa dibuat di HP ini.",
        "Couldn't play the recitation. Check your connection." to "Murotal tidak bisa diputar. Periksa koneksi Anda.",
        "Downloading background…" to "Mengunduh latar…",
        "Explanation under the ayah" to "Penjelasan di bawah ayat",
        "From ayah" to "Dari ayat",
        "Hidden" to "Disembunyikan",
        "Make a Qur'an video" to "Buat video Al-Qur'an",
        "Make another" to "Buat lagi",
        "Make the video" to "Buat videonya",
        "Making it…" to "Sedang dibuat…",
        "No match" to "Tidak ada yang cocok",
        "Reciter" to "Qari",
        "Reciter's name" to "Nama qari",
        "Saved to the gallery (Movies/Hafizh Hub)" to "Tersimpan di galeri (Movies/Hafizh Hub)",
        "Search a surah" to "Cari surah",
        "Shown" to "Ditampilkan",
        "Square 1:1" to "Persegi 1:1",
        "Surah" to "Surah",
        "Tall 9:16" to "Tegak 9:16",
        "Tap to download" to "Ketuk untuk mengunduh",
        "Tap ▶ to hear your chosen ayat in each voice" to "Ketuk ▶ untuk mendengar ayat pilihan Anda dengan tiap suara",
        "The MP4 is made on your phone. Stay on this page until it's done." to "MP4 dibuat di HP Anda. Tetap di halaman ini sampai selesai.",
        "The recitation is longer than 5 minutes. Choose fewer ayat." to "Murotalnya lebih dari 5 menit. Pilih ayat yang lebih sedikit.",
        "To ayah" to "Sampai ayat",
        "Under the ayah" to "Di bawah ayat",
        "Use Share to keep it on this phone" to "Pakai Bagikan untuk menyimpannya di HP ini",
        "Wide 16:9" to "Lebar 16:9",
        "Your favourite reciter, over a scene from nature" to "Qari kesukaan Anda, dengan latar pemandangan alam",
        "Your video is ready ✓  Tap it to play" to "Video Anda siap ✓ Ketuk untuk memutar",
        "1080p · sharper" to "1080p · lebih tajam",
        "720p · smaller" to "720p · lebih kecil",
        "A few seconds, as before" to "Beberapa detik, seperti sebelumnya",
        "A fixed share of the maximum" to "Bagian tetap dari volume maksimum",
        "A silent notification with a live countdown appears this long before each adhan and disappears when it's time." to "Notifikasi senyap dengan hitung mundur langsung muncul selama ini sebelum setiap azan dan hilang saat waktunya tiba.",
        "Adhan length" to "Panjang azan",
        "Adhan volume" to "Volume azan",
        "Allow through Do Not Disturb" to "Izinkan menembus mode Jangan Ganggu",
        "Before the adhan" to "Sebelum azan",
        "Countdown to the adhan" to "Hitung mundur menuju azan",
        "Days" to "Hari",
        "During these hours the phone only vibrates, with no sound." to "Pada jam-jam ini HP hanya bergetar, tanpa suara.",
        "Emran respects your phone: silent, vibrate and Do Not Disturb" to "Hafizh Hub menghormati HP Anda: senyap, getar, dan Jangan Ganggu",
        "Fajr sound" to "Suara azan Subuh",
        "Fixed level (always heard)" to "Level tetap (selalu terdengar)",
        "Follow my phone's volume" to "Ikuti volume HP saya",
        "For these prayers the phone vibrates with no adhan sound. Turn a prayer's adhan on or off from the Prayers screen." to "Untuk salat-salat ini HP bergetar tanpa suara azan. Nyalakan atau matikan azan tiap salat dari layar Salat.",
        "From" to "Dari",
        "Full" to "Penuh",
        "How it plays" to "Cara memutarnya",
        "None" to "Tidak ada",
        "Opening only" to "Pembuka saja",
        "Plays what you picked in “Fajr sound”" to "Memutar yang Anda pilih di \"Suara azan Subuh\"",
        "Quiet hours" to "Jam tenang",
        "Saturday" to "Sabtu",
        "Sunday" to "Minggu",
        "Tuesday" to "Selasa",
        "Wednesday" to "Rabu",
        "Thursday" to "Kamis",
        "Test" to "Tes",
        "The adhan" to "Azan",
        "The adhan follows your phone's notification volume, fades in gently, and never goes past this cap." to "Azan mengikuti volume notifikasi HP Anda, masuk perlahan, dan tidak pernah melewati batas ini.",
        "The adhan plays at this share of your phone's MAXIMUM volume, whatever your volume is set to, so it is always heard. Silent and Do Not Disturb are still respected." to "Azan diputar sebesar bagian ini dari volume MAKSIMUM HP Anda, berapa pun volume yang Anda atur, sehingga selalu terdengar. Mode senyap dan Jangan Ganggu tetap dihormati.",
        "The slider is only a cap" to "Penggeser ini hanya batas atas",
        "The system sound has no full adhan: pick a muezzin's voice first" to "Suara sistem tidak memiliki azan penuh: pilih suara muazin dulu",
        "The whole adhan" to "Azan penuh",
        "The whole adhan lasts 2 to 4½ minutes. Stop it any time from the notification or with the volume keys; silent and vibrate still win." to "Azan penuh berlangsung 2 sampai 4½ menit. Hentikan kapan saja dari notifikasi atau tombol volume; mode senyap dan getar tetap menang.",
        "To" to "Sampai",
        "Vibrate only" to "Getar saja",
        "Wake me for Fajr" to "Bangunkan saya untuk Subuh",
        "Wake-up volume (of your alarm's maximum)" to "Volume bangun (dari maksimum alarm Anda)",
        "What plays at Fajr, including “Wake me for Fajr”. Only voices that have a recording of it are listed." to "Yang diputar saat Subuh, termasuk \"Bangunkan saya untuk Subuh\". Hanya suara yang memiliki rekamannya yang ditampilkan.",
        "Your Fajr sound plays at the wake-up volume you pick (your alarm volume is put back afterwards), even on silent or Do Not Disturb. Turning this on also switches Fajr's adhan on." to "Suara Subuh Anda diputar pada volume bangun yang Anda pilih (volume alarm dikembalikan sesudahnya), walau HP senyap atau Jangan Ganggu. Menyalakan ini juga menyalakan azan Subuh.",
        "“Better than sleep”" to "\"Lebih baik daripada tidur\"",
        "“Prayer is better than sleep”" to "\"Salat lebih baik daripada tidur\"",
        "Boreal Lights" to "Cahaya Utara",
        "Cosmic Noir" to "Hitam Semesta",
        "Crimson Moon" to "Bulan Merah",
        "Expressive" to "Ekspresif",
        "Golden Oasis" to "Oase Emas",
        "Ice Emerald" to "Zamrud Es",
        "Lavender Field" to "Ladang Lavender",
        "Madinah" to "Madinah",
        "Makkah" to "Makkah",
        "Midnight Teal" to "Toska Tengah Malam",
        "Nebula Spark" to "Percik Nebula",
        "Neon Sapphire" to "Safir Neon",
        "Pacific Sea" to "Laut Pasifik",
        "Pine Evergreen" to "Pinus Hijau",
        "Polar Glacier" to "Gletser Kutub",
        "Pure Slate" to "Abu Batu Murni",
        "Sahara Nomad" to "Pengembara Sahara",
        "Solar Flare" to "Semburan Matahari",
        "Sunset Rose" to "Mawar Senja",
        "The Black Stone" to "Hajar Aswad",
        "Tokyo Sakura" to "Sakura Tokyo",
        "Velvet Amethyst" to "Kecubung Beludru",
        "Al-Aqsa" to "Al-Aqsa",
        "Assalamu Alaikum Sammy, I found an issue in Emran app: " to "Assalamu'alaikum Sammy, saya menemukan masalah di aplikasi Emran: ",
        "Assalamu Alaikum Sammy, I would like to suggest a feature for Emran: " to "Assalamu'alaikum Sammy, saya ingin mengusulkan fitur untuk Emran: ",
        "Every Friday at this time, with the hadith on reading al-Kahf. Tapping it opens the surah." to "Setiap Jumat pada jam ini, dengan hadis tentang membaca Al-Kahfi. Ketuk untuk membuka surahnya.",
        "Tell me about new versions: " to "Beri tahu saya tentang versi baru: ",
        "Adhkar it shows" to "Dzikir yang ditampilkan",
        "A calm card floats over any app with a dhikr you chose, then leaves by itself. Drag it onto ✕ to dismiss it." to "Kartu tenang melayang di atas aplikasi apa pun berisi dzikir pilihan Anda, lalu pergi sendiri. Seret ke ✕ untuk menutupnya.",
        "Accent" to "Aksen",
        "Accent colour" to "Warna aksen",
        "Allow display over other apps" to "Izinkan tampil di atas aplikasi lain",
        "Also saved in “My adhkar”" to "Juga disimpan di \"Dzikir saya\"",
        "Bottom" to "Bawah",
        "Card style" to "Gaya kartu",
        "Choose" to "Pilih",
        "Every 15 minutes" to "Setiap 15 menit",
        "Every 30 minutes" to "Setiap 30 menit",
        "From bedtime to morning" to "Dari waktu tidur sampai pagi",
        "Glory and praise be to Allah" to "Mahasuci Allah dan segala puji bagi-Nya",
        "How often" to "Seberapa sering",
        "It only appears while the screen is on and unlocked, never during calls or quiet hours. Tap it to read the whole dhikr with its virtue and source." to "Hanya muncul saat layar menyala dan tidak terkunci, tidak pernah saat menelepon atau jam tenang. Ketuk untuk membaca dzikir selengkapnya beserta keutamaan dan sumbernya.",
        "Large" to "Besar",
        "Look" to "Tampilan",
        "Medium" to "Sedang",
        "Needs permission" to "Butuh izin",
        "No floating dhikr during these hours" to "Tidak ada dzikir melayang pada jam-jam ini",
        "One permission" to "Satu izin",
        "Required" to "Wajib",
        "Small" to "Kecil",
        "Stays for" to "Tampil selama",
        "Style" to "Gaya",
        "Tap any card to choose it" to "Ketuk kartu untuk memilihnya",
        "Text size" to "Ukuran teks",
        "The countdown pauses while you hold the card" to "Hitung mundur berhenti sementara saat Anda menahan kartu",
        "The dhikr (short)" to "Dzikirnya (singkat)",
        "Tints the glow and the time bar" to "Mewarnai cahaya dan bilah waktu",
        "To float over other apps, Android needs the “Display over other apps” permission. Emran reads nothing from your screen; it only draws the card." to "Agar bisa melayang di atas aplikasi lain, Android membutuhkan izin \"Tampil di atas aplikasi lain\". Hafizh Hub tidak membaca apa pun dari layar Anda; ia hanya menggambar kartunya.",
        "Top" to "Atas",
        "Try it now" to "Coba sekarang",
        "When and how" to "Kapan dan bagaimana",
        "Where it appears" to "Di mana ia muncul",
        "Your own dhikr" to "Dzikir tulisan Anda",
        "Pick at least one dhikr" to "Pilih minimal satu dzikir",
        "Pick from any section, then save. They take turns." to "Pilih dari bagian mana pun, lalu simpan. Dzikirnya bergantian tampil.",
        "Tap a dhikr to pick or unpick it" to "Ketuk dzikir untuk memilih atau membatalkannya",
        "Write your own dhikr or du'a. It shows on the floating card and stays in “My adhkar”." to "Tulis dzikir atau doa Anda sendiri. Ia tampil di kartu melayang dan tersimpan di \"Dzikir saya\".",
        "Diyanet (Turkey)" to "Diyanet (Turki)",
        "Dubai (UAE)" to "Dubai (UEA)",
        "Institute of Geophysics, Tehran" to "Institut Geofisika, Teheran",
        "JAKIM (Malaysia)" to "JAKIM (Malaysia)",
        "Kuwait" to "Kuwait",
        "Ministry of Awqaf, Jordan" to "Kementerian Wakaf, Yordania",
        "Ministry of Habous, Morocco" to "Kementerian Habous, Maroko",
        "Qatar" to "Qatar",
        "Shia Ithna Ashari (Ja'fari)" to "Syiah Itsna Asyari (Ja'fari)",
        "Singapore (MUIS)" to "Singapura (MUIS)",
        "Tunisia" to "Tunisia",
        "Egypt: Egyptian, Saudi: Umm al-Qura, and so on; elsewhere Muslim World League" to "Mesir: metode Mesir, Arab Saudi: Ummul Qura, dan seterusnya; di tempat lain Liga Muslim Dunia",
        "How many minutes after the adhan your mosque prays" to "Berapa menit setelah azan masjid Anda salat",
        "On Fridays no iqama is shown for midday, because it follows the khutba." to "Pada hari Jumat iqamah tengah hari tidak ditampilkan, karena mengikuti khutbah.",
        "Pick the method for me by country" to "Pilihkan metode untuk saya menurut negara",
        "When you travel, prayer times move to where you are, so you never need a mosque nearby to know the time. Your location is checked when you open Emran, and nothing ever leaves your phone." to "Saat Anda bepergian, jadwal salat mengikuti tempat Anda berada, jadi Anda tidak perlu masjid di dekat Anda untuk mengetahui waktunya. Lokasi Anda diperiksa saat Anda membuka Hafizh Hub, dan tidak ada data yang keluar dari HP Anda.",
        "Nature volume" to "Volume suara alam",
        "Recitation volume" to "Volume murotal",
        "Plays along with the recitation, looping gently. The sleep timer fades both out together." to "Berbunyi bersama murotal dan berputar terus. Timer tidur mengecilkan keduanya lalu menghentikannya.",
        "The sounds are CC0 and bundled in the app, so they work offline." to "Suara-suara ini gratis berlisensi CC0 dan sudah ada di dalam aplikasi, jadi bisa tanpa internet.",
        "Turn nature sound off" to "Matikan suara alam",
        "A one-time download, then it works offline. It stays on your phone and updates never remove it; you can delete it in Settings." to "Unduh sekali, sesudah itu bekerja tanpa internet. Ia tetap di HP Anda dan pembaruan tidak pernah menghapusnya; Anda bisa menghapusnya di Pengaturan.",
        "Check your connection and try again. What already arrived is kept." to "Periksa koneksi Anda dan coba lagi. Yang sudah tiba tetap disimpan.",
        "Couldn't download" to "Tidak bisa mengunduh",
        "It works offline afterwards. You can leave the app; the download continues." to "Sesudah itu bekerja tanpa internet. Anda boleh meninggalkan aplikasi; unduhan tetap berjalan.",
        "A quiet notification that stays in your panel, with the valley's sky at this hour" to "Notifikasi tenang yang tetap ada di panel Anda, dengan langit lembah pada jam ini",
        "Notifications are turned off for Emran in your phone's settings, so it will not show until you allow them." to "Notifikasi Hafizh Hub dimatikan di pengaturan HP Anda, jadi tidak akan tampil sampai Anda mengizinkannya.",
        "Show in notifications" to "Tampilkan di notifikasi",
        "from north" to "dari utara",
        "Change voice" to "Ganti suara",
        "Listen now (streaming)" to "Dengarkan sekarang (streaming)",
        "Listen to the surah" to "Dengarkan surah ini",
        "Pause" to "Jeda",
        "Streaming uses the internet. Download the surah to listen offline." to "Streaming memakai internet. Unduh surahnya agar bisa didengar tanpa internet.",
        "Display" to "Tampilan",
        "Hifz" to "Hafalan",
        "Move bookmark" to "Pindahkan penanda",
        "Save bookmark" to "Simpan penanda",
        "Which ayah did you stop at?" to "Di ayat mana Anda berhenti?",
        "Hifz mode needs a small model that checks your recitation word by word on your phone, without sending your voice to anyone." to "Mode hafalan membutuhkan model kecil yang memeriksa bacaan Anda kata demi kata di HP Anda, tanpa mengirim suara Anda ke siapa pun.",
        "App size" to "Ukuran aplikasi",
        "Available to download" to "Tersedia untuk diunduh",
        "Downloaded" to "Sudah diunduh",
        "Downloaded data" to "Data yang diunduh",
        "Failed, tap to retry" to "Gagal, ketuk untuk mencoba lagi",
        "Nothing yet." to "Belum ada apa-apa.",
        "Surahs downloaded to listen offline" to "Surah yang diunduh untuk didengar tanpa internet",
        "Tap an item to download it. Tap it while it downloads to stop." to "Ketuk item untuk mengunduhnya. Ketuk lagi saat mengunduh untuk menghentikannya.",
        "The app itself stays light. What you download is kept here and no update removes it; only you can delete it." to "Aplikasinya sendiri tetap ringan. Yang Anda unduh disimpan di sini dan tidak ada pembaruan yang menghapusnya; hanya Anda yang bisa menghapusnya.",
        "The app's size and what you downloaded; delete anything you don't need" to "Ukuran aplikasi dan yang Anda unduh; hapus yang tidak Anda butuhkan",
        "This frees the space. You can download it again any time." to "Ini membebaskan ruangnya. Bisa diunduh lagi kapan saja.",
        "A quiet reminder" to "Pengingat yang tenang",
        "Address copied" to "Alamat tersalin",
        "Card or PayPal" to "Kartu atau PayPal",
        "Copy address" to "Salin alamat",
        "Don't remind me again" to "Jangan ingatkan saya lagi",
        "Emran is free and will stay free. If it helped you and you'd like to keep it going, here's how." to "Hafizh Hub gratis dan akan tetap gratis. Jika aplikasi ini membantu Anda dan Anda ingin mendukungnya, berikut caranya.",
        "ShamCash (Syria)" to "ShamCash (Suriah)",
        "Another tafsir to read offline." to "Tafsir lain untuk dibaca tanpa internet.",
        "Add" to "Tambah",
        "Add a person" to "Tambah orang",
        "Assalamu Alaikum Sammy, my thoughts on Emran (my photo is attached): " to "Assalamu'alaikum Sammy, pendapat saya tentang Emran (foto saya terlampir): ",
        "Delete this person" to "Hapus orang ini",
        "Made better by you" to "Menjadi lebih baik karena Anda",
        "Name" to "Nama",
        "Role (optional)" to "Peran (boleh kosong)",
        "Saved on this phone, then moved into the app." to "Disimpan di HP ini, lalu dimasukkan ke aplikasi.",
        "Share your feedback" to "Bagikan masukan Anda",
        "Tap again to delete for good" to "Ketuk lagi untuk menghapus selamanya",
        "Thank you" to "Terima kasih",
        "Thank you to everyone who tried Emran." to "Terima kasih kepada semua yang telah mencoba Emran.",
        "To appear on the next update's thank-you wall, send your opinion and your photo (both are required)." to "Agar tampil di dinding terima kasih pembaruan berikutnya, kirim pendapat dan foto Anda (keduanya wajib).",
        "What they said (optional)" to "Yang mereka katakan (boleh kosong)",
        "Your beta feedback helps us build a calmer, more meaningful Muslim experience." to "Masukan beta Anda membantu kami membangun pengalaman Muslim yang lebih tenang dan bermakna.",
        "This hadith is no longer in Emran: only sahih hadith remain, and some books await review." to "Hadis ini tidak lagi ada di aplikasi: hanya hadis sahih yang tersisa, dan sebagian kitab menunggu peninjauan.",
        "Al-Mukhtasar in Interpreting the Noble Quran (Tafsir Center for Quranic Studies), via QuranEnc.com" to "Al-Mukhtasar dalam Menafsirkan Al-Qur'an yang Mulia (Pusat Tafsir untuk Studi Al-Qur'an), melalui QuranEnc.com",
        // Audit poin 10: sisa judul bagian dan keterangan kalender/tajwid
        "1 · AYAT AND RECITATION" to "1 · AYAT DAN MUROTAL",
        "2 · BACKGROUND" to "2 · LATAR",
        "3 · DESIGN" to "3 · DESAIN",
        "4 · SAVE THE VIDEO" to "4 · SIMPAN VIDEO",
        "Emran · now" to "Hafizh Hub · sekarang",
        "Umm al-Qura + 1 day" to "Ummul Qura + 1 hari",
        "Umm al-Qura · ±1 day" to "Ummul Qura · ±1 hari",
        "Umm al-Qura − 1 day" to "Ummul Qura − 1 hari",
        "These colours show where each rule applies in the written text, to help you learn them. They are not a judgement of how you recite." to "Warna-warna ini menunjukkan di mana tiap hukum tajwid berlaku dalam teks tertulis, untuk membantu Anda mempelajarinya. Ini bukan penilaian atas bacaan Anda.",
        "of Ramadan" to "Ramadan",
        "days" to "hari",
    )

    private val prayerNames = mapOf(
        "Fajr" to "Subuh", "Sunrise" to "Terbit", "Dhuhr" to "Zuhur", "Jumu'ah" to "Jumat",
        "Asr" to "Asar", "Maghrib" to "Magrib", "Isha" to "Isya",
    )

    private val months = mapOf(
        "January" to "Januari", "February" to "Februari", "March" to "Maret", "April" to "April",
        "May" to "Mei", "June" to "Juni", "July" to "Juli", "August" to "Agustus",
        "September" to "September", "October" to "Oktober", "November" to "November", "December" to "Desember",
        "Jan" to "Jan", "Feb" to "Feb", "Mar" to "Mar", "Apr" to "Apr", "Jun" to "Jun", "Jul" to "Jul",
        "Aug" to "Agu", "Sep" to "Sep", "Oct" to "Okt", "Nov" to "Nov", "Dec" to "Des",
        "Muharram" to "Muharam", "Safar" to "Safar", "Rabi I" to "Rabiulawal", "Rabi II" to "Rabiulakhir",
        "Jumada I" to "Jumadilawal", "Jumada II" to "Jumadilakhir", "Rajab" to "Rajab", "Shaban" to "Syaban",
        "Ramadan" to "Ramadan", "Shawwal" to "Syawal", "Dhul Qadah" to "Zulkaidah", "Dhul Hijjah" to "Zulhijah",
    )

    private val weekdays = mapOf(
        "Monday" to "Senin", "Tuesday" to "Selasa", "Wednesday" to "Rabu", "Thursday" to "Kamis",
        "Friday" to "Jumat", "Saturday" to "Sabtu", "Sunday" to "Minggu",
    )

    private fun duration(s: String): String? {
        val m = Regex("""^(?:(\d+) hours?)? ?(?:(\d+) minutes?)? ?(?:(\d+) seconds?)?$""").matchEntire(s) ?: return null
        val (h, min, sec) = m.destructured
        if (h.isEmpty() && min.isEmpty() && sec.isEmpty()) return null
        return listOfNotNull(
            h.takeIf { it.isNotEmpty() }?.let { "$it jam" },
            min.takeIf { it.isNotEmpty() }?.let { "$it menit" },
            sec.takeIf { it.isNotEmpty() }?.let { "$it detik" },
        ).joinToString(" ")
    }

    /** The Indonesian for one English UI string, or the string itself when untranslated. */
    fun translate(text: String): String {
        words[text]?.let { return it }
        duration(text)?.let { return it }

        Regex("""^near (.+)$""").matchEntire(text)?.let { return "dekat ${it.groupValues[1]}" }
        Regex("""^in (.+)$""").matchEntire(text)?.let { duration(it.groupValues[1])?.let { d -> return "dalam $d" } }
        Regex("""^iqama in (.+)$""").matchEntire(text)?.let { duration(it.groupValues[1])?.let { d -> return "iqamah dalam $d" } }
        Regex("""^(.+) ago$""").matchEntire(text)?.let { duration(it.groupValues[1])?.let { d -> return "$d yang lalu" } }
        Regex("""^Adhan ([\d:.]+(?: [AP]M)?), iqama ([\d:.]+(?: [AP]M)?)$""").matchEntire(text)
            ?.let { return "Azan ${it.groupValues[1]}, iqamah ${it.groupValues[2]}" }
        Regex("""^Adhan ([\d:.]+(?: [AP]M)?)$""").matchEntire(text)?.let { return "Azan ${it.groupValues[1]}" }
        Regex("""^Back to (.+)$""").matchEntire(text)?.let { prayerNames[it.groupValues[1]]?.let { p -> return "Kembali ke $p" } }
        Regex("""^Ayah (\d+:\d+)$""").matchEntire(text)?.let { return "Ayat ${it.groupValues[1]}" }
        Regex("""^Explains ayat (\d+)–(\d+) together$""").matchEntire(text)
            ?.let { return "Menjelaskan ayat ${it.groupValues[1]}–${it.groupValues[2]} bersama-sama" }
        Regex("""^Page (\d+) of 604$""").matchEntire(text)?.let { return "Halaman ${it.groupValues[1]} dari 604" }
        Regex("""^(\d+) ayahs$""").matchEntire(text)?.let { return "${it.groupValues[1]} ayat" }
        Regex("""^(Meccan|Medinan) • (\d+) Verses$""").matchEntire(text)
            ?.let { return "${if (it.groupValues[1] == "Meccan") "Makkiyah" else "Madaniyah"} • ${it.groupValues[2]} ayat" }
        Regex("""^My khatmah: (\d+) of (\d+) pages$""").matchEntire(text)
            ?.let { return "Khataman saya: ${it.groupValues[1]} dari ${it.groupValues[2]} halaman" }
        Regex("""^(\d+) adhkar$""").matchEntire(text)?.let { return "${it.groupValues[1]} dzikir" }
        if (text == "1 dhikr") return "1 dzikir"
        Regex("""^(\d+) chapters$""").matchEntire(text)?.let { return "${it.groupValues[1]} bab" }
        if (text == "1 chapter") return "1 bab"
        Regex("""^(\d+) chapters in (\d+) themes\.$""").matchEntire(text)
            ?.let { return "${it.groupValues[1]} bab dalam ${it.groupValues[2]} tema." }
        Regex("""^Ramadan (\d+), iftar (.+), in (.+)$""").matchEntire(text)?.let {
            duration(it.groupValues[3])?.let { d -> return "Ramadan ${it.groupValues[1]}, berbuka ${it.groupValues[2]}, dalam $d" }
        }
        Regex("""^Ramadan (\d+), suhoor until (.+), in (.+)$""").matchEntire(text)?.let {
            duration(it.groupValues[3])?.let { d -> return "Ramadan ${it.groupValues[1]}, sahur sampai ${it.groupValues[2]}, dalam $d" }
        }
        Regex("""^(\d+) of Ramadan$""").matchEntire(text)?.let { return "Ramadan ke-${it.groupValues[1]}" }
        Regex("""^(\d+) surahs · plays whole surahs, no ayah marking$""").matchEntire(text)
            ?.let { return "${it.groupValues[1]} surah · memutar surah utuh, tanpa penanda ayat" }
        Regex("""^Downloading… (\d+)%$""").matchEntire(text)
            ?.let { return "Mengunduh… ${it.groupValues[1]}%" }
        Regex("""^(\d+) surahs on your phone$""").matchEntire(text)
            ?.let { return "${it.groupValues[1]} surah di HP Anda" }
        Regex("""^Download the whole Qur'an · about (.+)$""").matchEntire(text)
            ?.let { return "Unduh Al-Qur'an lengkap · sekitar ${it.groupValues[1].replace(" MB", " MB").replace(" GB", " GB")}" }
        Regex("""^The whole Qur'an by (.+)$""").matchEntire(text)
            ?.let { return "Al-Qur'an lengkap oleh ${it.groupValues[1]}" }
        Regex("""^About (.+)\. Wi-Fi is best\. It carries on if you close the app, and you can stop it here\.$""").matchEntire(text)
            ?.let { return "Sekitar ${it.groupValues[1]}. Sebaiknya pakai Wi-Fi. Unduhan tetap jalan walau aplikasi ditutup, dan bisa dihentikan dari sini." }
        Regex("""^Delete (.+)'s audio\?$""").matchEntire(text)
            ?.let { return "Hapus murotal ${it.groupValues[1]}?" }
        Regex("""^Every surah downloaded in this voice leaves your phone \((.+)\)\. You can download them again any time\.$""").matchEntire(text)
            ?.let { return "Semua surah yang diunduh dengan suara ini dihapus dari HP Anda (${it.groupValues[1]}). Bisa diunduh lagi kapan saja." }
        Regex("""^No surahs downloaded in (.+)'s voice yet\. Download from Listen in the reader, or from Reciters\.$""").matchEntire(text)
            ?.let { return "Belum ada surah yang diunduh dengan suara ${it.groupValues[1]}. Unduh lewat tombol Dengarkan di mushaf, atau dari halaman Qari." }
        Regex("""^Recited by (.+) · streaming or downloaded$""").matchEntire(text)
            ?.let { return "Dibacakan oleh ${it.groupValues[1]} · streaming atau dari unduhan" }
        Regex("""^Recited by (.+)$""").matchEntire(text)
            ?.let { return "Dibacakan oleh ${it.groupValues[1]}" }
        Regex("""^Ayah (\d+) of (\d+)$""").matchEntire(text)
            ?.let { return "Ayat ${it.groupValues[1]} dari ${it.groupValues[2]}" }
        Regex("""^Stops in (\d+) min$""").matchEntire(text)
            ?.let { return "Berhenti dalam ${it.groupValues[1]} menit" }
        Regex("""^Ayah (\d+) repeats$""").matchEntire(text)
            ?.let { return "Ayat ${it.groupValues[1]} diulang" }
// Khataman berkelompok: kalimat berangka/nama
        Regex("""^(\d+) members$""").matchEntire(text)?.let { return "${it.groupValues[1]} anggota" }
        Regex("""^(\d+) of 30$""").matchEntire(text)?.let { return "${it.groupValues[1]} dari 30" }
        Regex("""^(\d+) of 30 finished$""").matchEntire(text)?.let { return "${it.groupValues[1]} dari 30 selesai" }
        Regex("""^(\d+)/30 · (\d+) members$""").matchEntire(text)
            ?.let { return "${it.groupValues[1]}/30 · ${it.groupValues[2]} anggota" }
        Regex("""^Juz (\d+) is already taken$""").matchEntire(text)
            ?.let { return "Juz ${it.groupValues[1]} sudah diambil orang lain" }
        Regex("""^Juz (\d+) finished$""").matchEntire(text)?.let { return "Juz ${it.groupValues[1]} selesai" }
        Regex("""^JUZ (\d+)$""").matchEntire(text)?.let { return "JUZ ${it.groupValues[1]}" }
        Regex("""^Leave “(.+)”\?$""").matchEntire(text)?.let { return "Keluar dari “${it.groupValues[1]}”?" }
        Regex("""^End “(.+)” for everyone\?$""").matchEntire(text)
            ?.let { return "Akhiri “${it.groupValues[1]}” untuk semua anggota?" }
        Regex("""^(.+) is reading it$""").matchEntire(text)?.let { return "${it.groupValues[1]} sedang membacanya" }
        Regex("""^(.+) finished it$""").matchEntire(text)?.let { return "${it.groupValues[1]} sudah menyelesaikannya" }
        Regex("""^LEADERBOARD \((\d+)\)$""").matchEntire(text)?.let { return "PAPAN PERINGKAT (${it.groupValues[1]})" }
        Regex("""^(.+) \(you\)$""").matchEntire(text)?.let { return "${it.groupValues[1]} (Anda)" }
        Regex("""^Reading juz (.+)$""").matchEntire(text)?.let { return "Membaca juz ${it.groupValues[1]}" }
        Regex("""^(\d+) reading now$""").matchEntire(text)?.let { return "${it.groupValues[1]} sedang membaca" }
        Regex("""^(\d+) in progress$""").matchEntire(text)?.let { return "${it.groupValues[1]} sedang berjalan" }
        Regex("""^(\d+) finished$""").matchEntire(text)?.let { return "${it.groupValues[1]} selesai" }
Regex("""^([\d,]+) hadith$""").matchEntire(text)?.let { return "${it.groupValues[1]} hadis" }
        Regex("""^Sahih selection, ([\d,]+) hadith$""").matchEntire(text)?.let { return "Pilihan sahih, ${it.groupValues[1]} hadis" }
        Regex("""^Sahih selection · ([\d,]+) hadith$""").matchEntire(text)?.let { return "Pilihan sahih · ${it.groupValues[1]} hadis" }
        Regex("""^Downloaded books use (.+)$""").matchEntire(text)?.let { return "Kitab yang diunduh memakai ${it.groupValues[1]}" }
        Regex("""^Remove (.+)\?$""").matchEntire(text)?.let { return "Hapus ${it.groupValues[1]}?" }
        Regex("""^This frees (.+)\. You can download it again any time; your bookmarks are kept\.$""").matchEntire(text)
            ?.let { return "Ini membebaskan ${it.groupValues[1]}. Bisa diunduh lagi kapan saja; penanda Anda tetap ada." }
        Regex("""^Continue · (.+)$""").matchEntire(text)?.let { return "Lanjut membaca · ${it.groupValues[1]}" }
        Regex("""^Saved · (\d+)$""").matchEntire(text)?.let { return "Tersimpan · ${it.groupValues[1]}" }
        Regex("""^Searching… (\d+) of (\d+) books$""").matchEntire(text)
            ?.let { return "Mencari… ${it.groupValues[1]} dari ${it.groupValues[2]} kitab" }
        Regex("""^Searching (\d+) of (\d+) books\. Download more from the Hadith page to widen it\.$""").matchEntire(text)
            ?.let { return "Mencari di ${it.groupValues[1]} dari ${it.groupValues[2]} kitab. Unduh kitab lain di halaman Hadis agar hasil lebih luas." }
        Regex("""^Hadith · (\d+)$""").matchEntire(text)?.let { return "Hadis · ${it.groupValues[1]}" }
        Regex("""^Adhkar · (\d+)$""").matchEntire(text)?.let { return "Dzikir · ${it.groupValues[1]}" }
        Regex("""^Eid in (\d+) days$""").matchEntire(text)?.let { return "Lebaran dalam ${it.groupValues[1]} hari" }

        // Audit poin 10: templat kalimat berangka/nama di seluruh layar
        Regex("""^Downloading… (\d+)%$""").matchEntire(text)?.let { return "Mengunduh… ${it.groupValues[1]}%" }
        Regex("""^Preparing the update… (\d+)%$""").matchEntire(text)?.let { return "Menyiapkan pembaruan… ${it.groupValues[1]}%" }
        Regex("""^From version (.+)$""").matchEntire(text)?.let { return "Dari versi ${it.groupValues[1]}" }
        Regex("""^Update now \((.+)\)$""").matchEntire(text)?.let { return "Perbarui sekarang (${it.groupValues[1]})" }
        Regex("""^Update to (.+)$""").matchEntire(text)?.let { return "Perbarui ke ${it.groupValues[1]}" }
        Regex("""^Updating to (.+)$""").matchEntire(text)?.let { return "Memperbarui ke ${it.groupValues[1]}" }
        Regex("""^You have Emran (.+); this file has nothing newer\.$""").matchEntire(text)
            ?.let { return "Anda memiliki versi ${it.groupValues[1]}; berkas ini tidak lebih baru." }
        Regex("""^This file updates (.+) to (.+), and you have (.+)\. Download the full app \(APK\) from the channel and install it over this one; your data stays\.$""").matchEntire(text)
            ?.let { return "Berkas ini memperbarui ${it.groupValues[1]} ke ${it.groupValues[2]}, sedangkan Anda memiliki ${it.groupValues[3]}. Unduh aplikasi lengkapnya (APK) dari saluran dan pasang menimpa versi ini; data Anda tetap ada." }
        Regex("""^(\d+) min before$""").matchEntire(text)?.let { return "${it.groupValues[1]} menit sebelum" }
        Regex("""^(\d+) minutes before$""").matchEntire(text)?.let { return "${it.groupValues[1]} menit sebelum" }
        Regex("""^(\d+) days$""").matchEntire(text)?.let { return "${it.groupValues[1]} hari" }
        Regex("""^Cap (\d+)%$""").matchEntire(text)?.let { return "Batas ${it.groupValues[1]}%" }
        Regex("""^Fixed (\d+)%$""").matchEntire(text)?.let { return "Tetap ${it.groupValues[1]}%" }
        Regex("""^In (.+)'s voice for every prayer; Fajr follows “Fajr sound”$""").matchEntire(text)
            ?.let { return "Dengan suara ${it.groupValues[1]} untuk setiap salat; Subuh mengikuti \"Suara azan Subuh\"" }
        Regex("""^In (.+)'s voice, like the other prayers$""").matchEntire(text)
            ?.let { return "Dengan suara ${it.groupValues[1]}, seperti salat lainnya" }
        Regex("""^(\d+) of (\d+)$""").matchEntire(text)?.let { return "${it.groupValues[1]} dari ${it.groupValues[2]}" }
        Regex("""^Repeat (\d+)×$""").matchEntire(text)?.let { return "Ulangi ${it.groupValues[1]}×" }
        Regex("""^of (\d+)$""").matchEntire(text)?.let { return "dari ${it.groupValues[1]}" }
        Regex("""^(\d+) days ago$""").matchEntire(text)?.let { return "${it.groupValues[1]} hari yang lalu" }
        Regex("""^(.+) · Ayah (\d+)$""").matchEntire(text)?.let { return "${it.groupValues[1]} · Ayat ${it.groupValues[2]}" }
        Regex("""^Page (\d+) · Juz (\d+)$""").matchEntire(text)?.let { return "Halaman ${it.groupValues[1]} · Juz ${it.groupValues[2]}" }
        Regex("""^in (\d+) days$""").matchEntire(text)?.let { return "dalam ${it.groupValues[1]} hari" }
        Regex("""^(\d+) done$""").matchEntire(text)?.let { return "${it.groupValues[1]} selesai" }
        Regex("""^Round (\d+)$""").matchEntire(text)?.let { return "Putaran ${it.groupValues[1]}" }
        Regex("""^Fri (.+)$""").matchEntire(text)?.let { return "Jum ${it.groupValues[1]}" }
        Regex("""^(\d+) of (\d+) picked$""").matchEntire(text)?.let { return "${it.groupValues[1]} dari ${it.groupValues[2]} dipilih" }
        Regex("""^(\d+) picked$""").matchEntire(text)?.let { return "${it.groupValues[1]} dipilih" }
        Regex("""^Save \((\d+)\)$""").matchEntire(text)?.let { return "Simpan (${it.groupValues[1]})" }
        Regex("""^(\d+) seconds$""").matchEntire(text)?.let { return "${it.groupValues[1]} detik" }
        Regex("""^From (.+)$""").matchEntire(text)?.let { return "Dari ${it.groupValues[1]}" }
        Regex("""^To (.+)$""").matchEntire(text)?.let { return "Sampai ${it.groupValues[1]}" }
        Regex("""^(.+) finished juz (.+)$""").matchEntire(text)?.let { return "${it.groupValues[1]} menyelesaikan juz ${it.groupValues[2]}" }
        Regex("""^(.+) took juz (.+)$""").matchEntire(text)?.let { return "${it.groupValues[1]} mengambil juz ${it.groupValues[2]}" }
        Regex("""^(\d+) min$""").matchEntire(text)?.let { return "${it.groupValues[1]} menit" }
        Regex("""^Download \((.+)\)$""").matchEntire(text)?.let { return "Unduh (${it.groupValues[1]})" }
        Regex("""^Downloading (.+)$""").matchEntire(text)?.let { return "Mengunduh ${it.groupValues[1]}" }
        Regex("""^Ayah (\d+:\d+)$""").matchEntire(text)?.let { return "Ayat ${it.groupValues[1]}" }
        Regex("""^(.+) has no recording of this surah\. Pick another voice for it\.$""").matchEntire(text)
            ?.let { return "Surah ini tidak ada rekamannya oleh ${it.groupValues[1]}. Pilih qari lain untuk surah ini." }
        Regex("""^Download · (.+) MB$""").matchEntire(text)?.let { return "Unduh · ${it.groupValues[1]} MB" }
        Regex("""^Listen from ayah (\d+)$""").matchEntire(text)?.let { return "Dengarkan dari ayat ${it.groupValues[1]}" }
        Regex("""^(.+) · 1 to (\d+)$""").matchEntire(text)?.let { return "${it.groupValues[1]} · 1 sampai ${it.groupValues[2]}" }
        Regex("""^Ayah (\d+)$""").matchEntire(text)?.let { return "Ayat ${it.groupValues[1]}" }
        Regex("""^Your mark is at ayah (\d+) now; a new number replaces it\.$""").matchEntire(text)
            ?.let { return "Tanda Anda sekarang di ayat ${it.groupValues[1]}; nomor baru akan menggantinya." }
        Regex("""^Bookmark moved to ayah (\d+)$""").matchEntire(text)?.let { return "Penanda dipindahkan ke ayat ${it.groupValues[1]}" }
        Regex("""^Page (\d+)$""").matchEntire(text)?.let { return "Halaman ${it.groupValues[1]}" }
        Regex("""^About (.+): the limit is 5 minutes, choose fewer ayat\.$""").matchEntire(text)
            ?.let { return "Sekitar ${it.groupValues[1]}: batasnya 5 menit, pilih ayat yang lebih sedikit." }
        Regex("""^About (.+) · up to 5 minutes\. Only ayat you haven't downloaded are fetched\.$""").matchEntire(text)
            ?.let { return "Sekitar ${it.groupValues[1]} · sampai 5 menit. Hanya ayat yang belum Anda unduh yang diambil." }
        Regex("""^Downloading the recitation… (\d+) of (\d+)$""").matchEntire(text)
            ?.let { return "Mengunduh murotal… ${it.groupValues[1]} dari ${it.groupValues[2]}" }
        Regex("""^Making the video… (\d+)%$""").matchEntire(text)?.let { return "Membuat video… ${it.groupValues[1]}%" }
        Regex("""^([+-]?\d+) min$""").matchEntire(text)?.let { return "${it.groupValues[1]} menit" }
        Regex("""^(.+)'s recitations$""").matchEntire(text)?.let { return "Murotal ${it.groupValues[1]}" }
        Regex("""^Delete \((.+)\)$""").matchEntire(text)?.let { return "Hapus (${it.groupValues[1]})" }
        Regex("""^Added: (.+)$""").matchEntire(text)?.let { return "Ditambahkan: ${it.groupValues[1]}" }
        Regex("""^Frees (.+)$""").matchEntire(text)?.let { return "Membebaskan ${it.groupValues[1]}" }
        Regex("""^(\d+) reviews? from (\d+) (?:person|people)$""").matchEntire(text)
            ?.let { return "${it.groupValues[1]} ulasan dari ${it.groupValues[2]} orang" }

        Regex("""^Emran · (.+)$""").matchEntire(text)?.let { return "Hafizh Hub · ${it.groupValues[1]}" }
        Regex("""^You have (v.+)$""").matchEntire(text)?.let { return "Versi Anda ${it.groupValues[1]}" }
        Regex("""^(.+) - adhan (on|off)$""").matchEntire(text)?.let {
            val name = prayerNames[it.groupValues[1]] ?: it.groupValues[1]
            return "$name - azan ${if (it.groupValues[2] == "on") "menyala" else "mati"}"
        }
        Regex("""^Fajr \(Tomorrow\)$""").matchEntire(text)?.let { return "Subuh (Besok)" }

        // Dates built with an English locale: "27 December", "Sunday 27 December 2026", "December 2026", "11 Rajab".
        Regex("""^(\d+) (${months.keys.joinToString("|")})$""").matchEntire(text)
            ?.let { return "${it.groupValues[1]} ${months[it.groupValues[2]]}" }
        Regex("""^(${weekdays.keys.joinToString("|")}) (\d+) (${months.keys.joinToString("|")})( \d{4})?$""").matchEntire(text)
            ?.let { return "${weekdays[it.groupValues[1]]} ${it.groupValues[2]} ${months[it.groupValues[3]]}${it.groupValues[4]}" }
        Regex("""^(${months.keys.joinToString("|")}) (\d{4})$""").matchEntire(text)
            ?.let { return "${months[it.groupValues[1]]} ${it.groupValues[2]}" }

        return text
    }
}
