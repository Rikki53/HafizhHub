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
