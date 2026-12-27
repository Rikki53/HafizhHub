# Hafizh Hub

Aplikasi Al-Quran bahasa Indonesia untuk ibu-ibu: mushaf, murotal banyak qari, suara alam, kisah nabi, dan mode sederhana. Gratis, tanpa iklan, tanpa akun.

Fork dari [Emran](https://github.com/SammyNashed/Emran) oleh SammyNashed, lisensi GPL-3.0 dipertahankan. Kredit penuh untuk Emran.

## Rencana

1. Fork Emran (selesai)
2. Rebrand Hafizh Hub (tahap ini)
3. Bahasa Indonesia: antarmuka, terjemahan ayat, tafsir ringkas (selesai)
4. MP3Quran: katalog qari, streaming, unduh offline (selesai)
5. Fitur Quranify: suara alam CC0, volume terpisah, mode tidur, timer (selesai)
6. Kisah nabi bahasa Indonesia: teks dan audio (selesai)
7. Mode sederhana ibu-ibu: huruf besar, tombol besar, menu sedikit (selesai)
8. Cari ayat bahasa Indonesia, terakhir baca, favorit (selesai)
9. Bagikan ayat jadi gambar dan video latar alam (selesai)
10. Uji di HP, perbaiki, rilis APK

## Bahasa Indonesia (tahap 3)

- Bahasa ketiga "id", menjadi bawaan untuk instalasi baru (pengguna lama yang sudah memilih
  English/العربية tetap pada pilihannya). Pilihan bahasa di onboarding dan Pengaturan:
  Bahasa Indonesia, English, العربية.
- Antarmuka layar utama (onboarding, tab, salat, Al-Qur'an, dzikir, kiblat, pengaturan)
  diterjemahkan lewat kamus terpusat `ui/localization/Indonesian.kt` yang diterapkan di
  composable `Text` bersama saat bahasa "id". String yang belum ada di kamus (mis. sebagian
  judul bab Hisnul Muslim, hadis, widget, dan layar pendukung) tetap tampil bahasa Inggris
  sebagai cadangan.
- Terjemahan ayat 114 surah (6.236 ayat) dibundel untuk offline di
  `assets/translation-id/`: terjemahan Al-Qur'an Kementerian Agama RI, diambil dari API
  gratis EQuran.id (sumber data EQuran.id: "Ayat Al-Quran: Kementerian Agama RI"), ditampilkan
  dengan atribusi "Terjemahan Kemenag". Tampil di lembar makna ayat, ayat hari ini, dan
  pilihan penjelasan video.
- Tafsir ringkas Indonesia dibundel di `assets/tafsir/mukhtasar-id/`: Al-Mukhtasar
  (Pusat Kajian Al-Qur'an) edisi Bahasa Indonesia dari QuranEnc.com
  (`indonesian_mokhtasar`), sumber yang sama dengan edisi Arab/Inggris yang sudah dibundel;
  masuk sebagai edisi bawaan di pemilih tafsir yang sudah ada dan jadi pilihan bawaan untuk
  bahasa Indonesia. Atribusi lengkap di `assets/licenses/indonesian-texts.txt`; data bisa
  dibuat ulang dengan `tools/build_indonesian_texts.py`.
- Notifikasi azan berbahasa Indonesia. Catatan: metode perhitungan bawaan onboarding masih
  MWL (metode Kemenag sudah tersedia di pengaturan perhitungan) — belum diubah di tahap ini.

## Murotal MP3Quran (tahap 4)

- Katalog qari dari [MP3Quran](https://mp3quran.net) lewat API gratis tanpa kunci
  `api.mp3quran.net/v4` (247 qari saat dicek 27 Des 2026; jumlahnya mengikuti katalog
  mereka), tampil di halaman Qari di bawah 11 qari bawaan Emran. Bisa dicari namanya
  (Latin/Arab), didengar contoh Al-Fatihahnya, dan dipilih — qari dengan beberapa
  riwayat/gaya (mis. murattal/mujawwad) ditanyakan dulu riwayatnya.
- Surah qari katalog diputar streaming langsung, atau diunduh per surah (juga bisa
  unduh Al-Qur'an lengkap dari halaman Qari) untuk didengar tanpa internet; berkas
  yang sudah diunduh selalu diputar dari HP. Player, antrean, ulangi, dan timer tidur
  yang sudah ada dipakai bersama. Karena berkasnya per surah utuh, tidak ada penanda
  ayat berjalan untuk qari katalog.
- Daftar qari dan riwayatnya di-cache lokal selama seminggu, jadi tidak diambil ulang
  tiap membuka halaman; bila jaringan gagal, cache lama tetap dipakai.
- **Internet:** izin INTERNET hanya dipakai untuk katalog, streaming, dan unduhan
  murotal yang diminta pengguna (plus unduhan qari bawaan dan model cek bacaan
  opsional dari Emran). Tanpa akun, tanpa pelacakan, tanpa iklan; jadwal salat,
  mushaf, dzikir, lokasi, dan data pribadi tetap di HP dan tidak dikirim ke mana pun.
  Suara alam (tahap 5) dibundel di aplikasi, jadi tidak butuh internet.

## Suara alam & mode tidur (tahap 5)

- Delapan suara alam dibundel di aplikasi (`assets/nature/`, total di bawah 15 MB):
  hujan, hutan & burung, ombak laut, petir & badai, api perapian, sungai, angin, dan
  malam (jangkrik). Semuanya CC0 dari Freesound — sumber, pembuat, dan lisensinya
  tercatat di `assets/licenses/nature-sounds.txt` — dipotong dan disambung melingkar
  supaya berputar terus dengan halus, volumenya diseragamkan. Karena dibundel, suara
  alam bekerja tanpa internet.
- Di layar Pemutar Al-Qur'an, tombol daun membuka pilihan suara alam: ketuk satu suara
  untuk memutarnya bersama murotal (berulang terus), ketuk lagi untuk mematikan.
  Volume murotal dan volume suara alam diatur sendiri-sendiri dengan dua penggeser,
  dan pilihan volume tersimpan.
- Mode tidur memakai timer yang sudah ada, kini pilihannya 5/10/15/30/45/60 menit
  atau saat surah selesai: di detik-detik terakhir murotal dan suara alam mengecil
  bersama (fade-out), lalu berhenti. Timer juga bisa dipakai untuk suara alam saja.

## Kisah Nabi (tahap 6)

- Menu **Kisah Nabi** di tab Lainnya: 25 nabi, tiap kisah 3-6 paragraf pendek bahasa
  Indonesia sederhana, ditambah hikmah dan rujukan surah-ayat untuk dibaca di Al-Qur'an.
  Teksnya ringkasan kisah yang dikenal umum, ditulis sendiri untuk Hafizh Hub (bukan
  salinan buku/layanan berbayar), dibundel di `assets/kisah/kisah-nabi.json` — bekerja
  tanpa internet. Catatan sumber di `assets/licenses/kisah-nabi.txt`.
- Tombol **Dengarkan** membacakan kisah dengan suara bahasa Indonesia bawaan HP
  (Android TextToSpeech, id-ID), ada tombol **Berhenti**. Bila HP belum punya suara
  bahasa Indonesia, aplikasi menampilkannya dengan pesan bahasa Indonesia dan petunjuk
  mengaktifkannya di pengaturan HP — bukan membacakan dengan aksen bahasa lain.
- Animasi mengikuti bahasa Emran: baris masuk dengan spring `glassEntrance`, pindah ke
  detail dengan slide+fade NavEase 320ms.

## Mode Sederhana (tahap 7)

- Saklar **Mode Sederhana** ada di tab Lainnya dan di Pengaturan > Aplikasi, tersimpan
  di preferensi. Bawaan mati; belum ditawarkan di onboarding (layar awal), jadi ibu-ibu
  perlu dibantu menyalakannya sekali — ini batasan yang disengaja agar alur awal Emran
  tidak berubah.
- Saat menyala: tulisan seluruh aplikasi lebih besar (skala huruf +18%, tata letak dp
  tidak berubah), tab bawah lebih tinggi dengan ikon lebih besar, dan tab Lainnya hanya
  menampilkan yang pokok dengan huruf besar: Al-Qur'an, Dengar Murotal, Kisah Nabi,
  Dzikir, Jadwal Salat — ditambah Aplikasi dan saklar Mode Sederhana itu sendiri agar
  selalu bisa dimatikan lagi. Menu lanjutan (pengingat, kalender, hadis, bantuan)
  disembunyikan dari Lainnya selama mode ini menyala, tetapi tetap bisa dijangkau dari
  tempat lain di aplikasi (mis. hadis lewat pencarian, kalender dari beranda).
- Batasan jujur: yang diperbesar adalah tulisan dan target sentuh utama (tab, baris
  menu pokok). Sebagian layar dalam (mis. pemutar, pembaca mushaf) mengikuti skala huruf
  yang lebih besar, tetapi tombol-tombol kecil di dalamnya tidak diubah satu per satu.

## Cari ayat, terakhir baca, favorit (tahap 8)

Yang sudah ada dari Emran dan tidak diduplikasi: pencarian nama surah, ayat berbahasa
Arab, dan rujukan seperti `2:255` di kolom cari tab Al-Qur'an; penanda "berhenti di
sini" (bookmark ayat) yang tampil sebagai cip di tab Al-Qur'an dan daftar lengkapnya di
layar Tersimpan; serta hero "Lanjut membaca" yang membuka surah/halaman terakhir.

Yang ditambah tahap ini:

- **Cari kata bahasa Indonesia** di kolom cari yang sama: kata yang diketik dicari di
  terjemahan Kemenag yang dibundel (`assets/translation-id/`, offline). Hasilnya daftar
  cuplikan terjemahan + nama surah dan nomor ayat; ketuk untuk membuka ayat itu di
  pembaca. Kata majemuk dicari dengan logika "semua kata harus ada". Hanya aktif saat
  bahasa aplikasi Indonesia dan ketikan huruf Latin; pencarian Arab tetap seperti semula.
- **Terakhir baca** kini disebut terang-terangan di hero tab Al-Qur'an:
  "Terakhir dibaca · halaman X dari 604" di atas tombol Lanjut membaca.
- **Favorit ayat** adalah bookmark yang sudah ada itu (satu sistem untuk penanda berhenti
  dan ayat tersimpan), jadi tidak dibuat sistem kedua yang membingungkan.

## Bagikan ayat: gambar & video latar alam (tahap 9)

- Layar **Buat video Al-Qur'an** kini punya kategori latar **Alam**: Hujan, Laut,
  Hutan & air terjun, dan Langit. Keempatnya video CC0 dari Wikimedia Commons
  (lisensi dan pembuat diverifikasi per berkas lewat API Commons, tercatat di
  `assets/licenses/nature-videos.txt`), **tidak dibundel** — diunduh sekali saat
  dipilih (0,6-6,7 MB) ke cache HP, lalu dipakai sebagai latar video ayat dengan teks
  ayat + terjemahan Kemenag (pilihan penjelasan bawaan bahasa Indonesia memang sudah
  Terjemahan Kemenag). Layar video sekarang bisa dibuka tanpa paket latar lama;
  latar paket tetap ada dan ditawarkan unduhannya saat diketuk.
- Batasan jujur: berkas unduhan adalah transcode VP9 (`.webm`) dari Commons —
  kebanyakan HP bisa memutar dan merendernya, tetapi HP lama tanpa dekoder VP9 akan
  gagal membuat video dengan latar ini (pesan gagal yang sudah ada tetap tampil;
  latar paket lama tetap jalan). Klip alam ini juga tidak dipotong melingkar sehalus
  klip paket, jadi sambungan saat klip berulang bisa terlihat.
- **Gambar ayat** yang dibagikan (dari ayat hari ini dan layar penjelasan ayat) kini
  memuat terjemahan Indonesia (Kemenag) di atas tafsirnya, bukan tafsir saja.

## Aturan animasi

Animasi wajib ada dan satu tema dengan Emran, tidak melenceng. Semua fitur baru memakai bahasa animasi Emran yang sama: transisi slide+fade NavEase 300-320ms, CameraEase, spring glassEntrance, dialog spring, tween 120-500ms.

---

<p align="center">
  🌐 <strong>English</strong> · <a href="README.ar.md">العربية</a>
</p>

<p align="center">
  <img src="docs/screenshots/icon.png" alt="Emran" width="112" height="112" />
</p>

<h1 align="center">Emran · عِمران</h1>

<p align="center">
  <strong>Prayer, Qur'an and dhikr, quietly and offline.</strong><br />
  <sub>الصلاة عمران الروح · "Salah is the prosperity of the soul."</sub>
</p>

<p align="center">
  Free and open source. No account, no ads, no tracking.<br />
  In Arabic and English, for Android.
</p>

<p align="center">
  <a href="https://t.me/emran_app"><img src="https://img.shields.io/badge/Download-Telegram-2AABEE?style=for-the-badge&logo=telegram&logoColor=white" alt="Download from Telegram" /></a>
  <a href="https://github.com/SammyNashed/Emran/releases/latest"><img src="https://img.shields.io/badge/Download-GitHub-0F1633?style=for-the-badge&logo=github&logoColor=white" alt="Download from GitHub" /></a>
  <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22io.github.sammynashed.emran%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2FSammyNashed%2FEmran%22%2C%22author%22%3A%22SammyNashed%22%2C%22name%22%3A%22Emran%22%2C%22additionalSettings%22%3A%22%7B%5C%22apkFilterRegEx%5C%22%3A%20%5C%22fdroid%5C%22%7D%22%7D"><img src="docs/badges/obtainium.png" alt="Get it on Obtainium" height="38" /></a>
</p>

<p align="center">
  <img src="https://img.shields.io/github/v/release/SammyNashed/Emran?style=flat-square&label=latest&color=0F1633" alt="Latest release" />
  <img src="https://img.shields.io/badge/Android-7.0%2B-0F1633?style=flat-square" alt="Android 7.0 and newer" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0-0F1633?style=flat-square" alt="GPL-3.0" /></a>
</p>

<p align="center">
  <img src="docs/media/hero.webp" alt="Emran: the Madinah mushaf, the home screen at night and the home screen by day" width="100%" />
</p>

<br />

## What it does

<table>
  <tr>
    <td width="33%" valign="top" align="center">
      <img src="docs/media/home-day.webp" alt="Home screen with the countdown to the next prayer" width="230" /><br />
      <strong>Prayer times</strong><br />
      A countdown to the next adhan and iqama, the day's prayers at a glance, and the ayah of the day. Calculated on your phone, with 17 methods and 164 built-in cities.
    </td>
    <td width="33%" valign="top" align="center">
      <img src="docs/media/reader-kursi.webp" alt="The Madinah mushaf open at Ayat al-Kursi" width="230" /><br />
      <strong>The Qur'an</strong><br />
      The Madinah mushaf, page by page, with tajweed colours. Tap an ayah for its translation or tafsir. Eleven reciters, offline once downloaded.
    </td>
    <td width="33%" valign="top" align="center">
      <img src="docs/media/hifz.webp" alt="Hifz mode: words appear as they are recited" width="230" /><br />
      <strong>Hifz</strong><br />
      Recite from memory and each word appears as you say it. Checked on your phone: your voice never leaves it.
    </td>
  </tr>
  <tr>
    <td width="33%" valign="top" align="center">
      <img src="docs/media/hadith-list.webp" alt="Sahih al-Bukhari, first chapter" width="230" /><br />
      <strong>Hadith</strong><br />
      Sahih only: Bukhari and Muslim in full, and from the Sunan what al-Albani graded sahih. Each book is a download of under 3 MB.
    </td>
    <td width="33%" valign="top" align="center">
      <img src="docs/media/adhkar.webp" alt="Adhkar categories" width="230" /><br />
      <strong>Adhkar</strong><br />
      Morning, evening, after prayer, before sleep and on waking. All 128 chapters of Hisn al-Muslim, and your own adhkar.
    </td>
    <td width="33%" valign="top" align="center">
      <img src="docs/media/tasbeeh.webp" alt="Tasbeeh with a string of beads" width="230" /><br />
      <strong>Tasbeeh</strong><br />
      A string of beads with sound and vibration, the classic tasbihat, your own, and a Friday challenge.
    </td>
  </tr>
  <tr>
    <td width="33%" valign="top" align="center">
      <img src="docs/media/qibla.webp" alt="Qibla direction on a prayer rug" width="230" /><br />
      <strong>Qibla</strong><br />
      A compass that turns you toward the Kaaba. Optionally show the direction through your camera; nothing is recorded.
    </td>
    <td width="33%" valign="top" align="center">
      <img src="docs/media/calendar.webp" alt="Hijri calendar" width="230" /><br />
      <strong>Calendar</strong><br />
      Hijri and Gregorian dates, a month grid, and the days left to Ramadan, Eid and Arafah.
    </td>
    <td width="33%" valign="top" align="center">
      <img src="docs/media/khatmah-shelf.webp" alt="Khatmah: thirty juz on a shelf of glass volumes" width="230" /><br />
      <strong>Khatmah</strong><br />
      The 30 juz sit on a shelf of glass volumes: slide along it, take a juz, and it stays yours until you let it go. Keep your own khatmah, or read one together with friends.
    </td>
  </tr>
</table>

<br />

## An adhan that respects your phone

<table>
  <tr>
    <td valign="middle">
      <ul>
        <li>It follows silent mode, vibrate, Do Not Disturb and your notification volume, and fades in instead of blasting.</li>
        <li>Choose the adhan: your phone's sound, Ahmad Alnafys, Mishary Alafasy or Saad Alghamdy.</li>
        <li>Iqama times, quiet hours, and an optional alarm to wake you for Fajr.</li>
        <li>Some phones switch off apps to save battery. Emran walks you through the one setting that keeps the adhan reliable, once, in plain steps.</li>
      </ul>
    </td>
    <td width="240" valign="middle" align="center">
      <img src="docs/media/battery-guide.webp" alt="The battery setup guide" width="220" />
    </td>
  </tr>
</table>

<br />

## See it move

<p align="center">
  <img src="docs/media/tour.webp" alt="A short tour: home, tasbeeh, the Qur'an" width="300" />
</p>

<p align="center"><sub>In Arabic, right-to-left. Every screen works in English too.</sub></p>

<br />

## Install

1. **Download Emran** from the [Telegram channel](https://t.me/emran_app), or from [GitHub releases](https://github.com/SammyNashed/Emran/releases/latest).
   If GitHub is blocked where you are, use Telegram.
2. **Open the downloaded file.** Android will ask you to allow installing apps from this source. Allow it.
3. **Open Emran**, pick your language and city, and you are done.

Emran needs Android 7.0 or newer. The Telegram download is about 16 MB. The GitHub file is about 46 MB, because it carries Hifz's speech engine inside and has no built-in updater. Optional extras download only when you ask for them: the Hifz model (51 MB, once), hadith books (under 3 MB each), tafsir and reciters' audio.

| Where | Updates |
| :--- | :--- |
| **Telegram** | Emran updates itself from inside the app. Recommended. |
| **GitHub releases** | Download the new file yourself, or let [Obtainium](https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22io.github.sammynashed.emran%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2FSammyNashed%2FEmran%22%2C%22author%22%3A%22SammyNashed%22%2C%22name%22%3A%22Emran%22%2C%22additionalSettings%22%3A%22%7B%5C%22apkFilterRegEx%5C%22%3A%20%5C%22fdroid%5C%22%7D%22%7D) do it for you. |

<br />

## Privacy

Emran collects nothing, shares nothing and sells nothing. There is no account, no analytics, no ads and no crash reporter. Prayer times, the Qur'an, adhkar and Hifz all work with no internet once their downloads are on your phone.

The app goes online only when you ask it to: to download a reciter, a hadith book, a tafsir or the Hifz model, to check for updates (Telegram build), or to sync a group khatmah. Group data is encrypted on your phone before it is sent, so the relay server can't read names or progress.

<details>
<summary><strong>Permissions, one by one</strong></summary>

<br />

| Permission | Why |
| :--- | :--- |
| `INTERNET` | Downloads and update checks you start, and group khatmah sync |
| `ACCESS_COARSE/FINE_LOCATION` | Your prayer times and Qibla. Optional: pick a city instead |
| `SCHEDULE_EXACT_ALARM` / `USE_EXACT_ALARM` | The adhan at the exact minute, not in a batched window |
| `RECEIVE_BOOT_COMPLETED` | Re-arm the adhan after a reboot |
| `POST_NOTIFICATIONS` | Prayer and adhkar alerts on Android 13+ |
| `RECORD_AUDIO` | Hifz mode. Audio is processed on the phone and never stored or sent |
| `CAMERA` | Optional camera Qibla view, preview only |
| `FOREGROUND_SERVICE_MEDIA_PLAYBACK` / `_DATA_SYNC` | Playing recitation or a whole adhan, and downloading in the background |
| `REQUEST_INSTALL_PACKAGES` | Telegram build only: applying a small update file you open, which Android asks you to confirm |
| `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` | Optional, keeps the adhan reliable under Doze |
| `VIBRATE` | Tasbeeh, button feedback and vibrate-only prayers |
| `SYSTEM_ALERT_WINDOW` | Optional floating dhikr card over other apps, off by default |

</details>

<br />

## Help us make it better

Emran is young and changes fast, and it improves most when people tell us what is wrong or missing.

- Message us on the [Telegram channel](https://t.me/emran_app).
- Or [open an issue](https://github.com/SammyNashed/Emran/issues/new) on GitHub. A short description and your phone model are enough.
- If Emran is useful to you, a star on this repository helps other people find it.

<br />

## For the curious

<details>
<summary><strong>How prayer times are calculated</strong></summary>

<br />

Emran stores each location as an **IANA time zone identifier**, never as a fixed UTC offset. Solar events are computed as absolute instants in universal time and converted to wall-clock time only at the very end, through `java.time`'s time zone database.

This matters: **77 of the 164 bundled cities observe daylight saving time.** An earlier version stored Chicago as `-6.0`, which is right in January and an hour wrong from March to November. Working in instants also handles Morocco's Ramadan shift and the southern hemisphere's inverted summer. Times are rounded up to the minute, so the adhan is never early.

The 17 methods are Muslim World League, ISNA, Egyptian, Karachi, Umm al-Qura, Dubai, Jordan, Morocco, Tunisia, JAKIM (Malaysia), Kemenag (Indonesia), Qatar, Kuwait, Singapore, Diyanet, Tehran and Ja'fari, plus custom angles, Shafi'i or Hanafi Asr, high-latitude rules and per-prayer fine-tuning. Malaysia, Indonesia and Turkey were checked minute by minute against their governments' own timetables.

Tests cross-check sunrise and sunset against an independently implemented NOAA solar algorithm across several cities and dates.

</details>

<details>
<summary><strong>How Hifz works</strong></summary>

<br />

Speech is aligned to the Qur'anic text on the phone by [RATL](https://github.com/SammyNashed/ratl), running an ONNX alignment model through ONNX Runtime. The model is a one-time 51 MB download and then works offline. Nothing you recite is stored or sent anywhere.

</details>

<details>
<summary><strong>Home-screen widgets</strong></summary>

<br />

Twenty glass widgets: the next prayer with a live countdown, the day's prayers as a table, a row or a progress bar, clocks in Western or Arabic digits, the weekday and Hijri month in Arabic calligraphy, the Hijri and Gregorian dates, a month calendar, the year in dots, the ayah of the day and the next occasion. They redraw at every prayer time and at midnight, so a phone that holds back background work can't leave one stuck on the wrong prayer.

<p align="center">
  <img src="docs/screenshots/widgets.png" alt="Emran widgets" width="760" />
</p>

</details>

<details>
<summary><strong>Built with</strong></summary>

<br />

* **Kotlin 2.2** and **Jetpack Compose**, MVVM with `StateFlow`
* **AGSL** shaders for the sky, a custom liquid-glass dock and frosted panes
* **Media3** for recitation (gapless per-ayah playlists, media session)
* **ONNX Runtime** running RATL's alignment model for Hifz
* Bitmap-drawn **RemoteViews** widgets redrawn by exact alarms, **Room**, **WorkManager**, **AlarmManager**

</details>

<details>
<summary><strong>Build it yourself</strong></summary>

<br />

The [RATL](https://github.com/SammyNashed/ratl) engine is a git submodule, built together with the app, so clone recursively:

```bash
git clone --recursive https://github.com/SammyNashed/Emran.git
cd Emran

./gradlew assembleFullDebug        # debug APK
./gradlew testFullDebugUnitTest    # tests
./gradlew assembleFullRelease      # release APKs (per ABI + universal)
./gradlew assembleFdroidRelease    # the F-Droid / Obtainium flavour
```

Two flavours: `full` can install the small update files from the Telegram channel; `fdroid` has no self-update and no install permission. Needs Android SDK 36 (`minSdk` 24) and JDK 21. Release signing is read from `KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD`; without them the release build is unsigned rather than failing.

</details>

<details>
<summary><strong>Contributing</strong></summary>

<br />

Contributions are welcome, especially:

* **Translations.** UI strings live in `ui/localization/Localizations.kt` (Arabic and English today).
* **Adhkar content.** Every entry needs a verifiable source; see [`docs/adhkar-format.md`](docs/adhkar-format.md).
* **Prayer calculation conventions.** New methods need a citation for their angles.

Anything touching prayer times must come with tests. That code is the reason someone wakes for Fajr.

</details>

<details>
<summary><strong>Credits</strong></summary>

<br />

* Qur'an text and font: King Fahd Glorious Qur'an Printing Complex (KFGQPC Uthmanic Hafs v22, via [nuqayah/qpc-fonts](https://github.com/nuqayah/qpc-fonts))
* Translation: Saheeh International. Tafsir: Al-Mukhtasar, Al-Muyassar, As-Sa'di and Al-Jalalayn (via [spa5k/tafsir_api](https://github.com/spa5k/tafsir_api))
* Hadith: [fawazahmed0/hadith-api](https://github.com/fawazahmed0/hadith-api) (Unlicense), with missing Muslim narrations from Open-Hadith-Data (ODbL)
* Recitation audio: [EveryAyah](https://everyayah.com), [mp3quran.net](https://mp3quran.net) and [Way2Quran](https://way2quran.com)
* Fonts: Inter, Readex Pro, Amiri, Bodoni Moda, Scheherazade New, AMoshref-Thulth (SIL OFL, licences in `assets/licenses/`). Widget lettering is drawn from images of words set in the thmanyah typeface; the font itself is not included.
* Everyone on the in-app thank-you wall who tested Emran and sent feedback

</details>

<br />

## License

Emran is licensed under the **GNU General Public License v3.0**. See [LICENSE](LICENSE).

<details>
<summary><strong>A note on the author's intent</strong></summary>

<br />

Emran was written for the Muslim community, freely, seeking the pleasure of Allah. The author's wish is that **nobody profits from it commercially**, not others and not the author.

GPL-3.0 was chosen deliberately over a licence that bans commercial use outright. A non-commercial licence is not open source: F-Droid and similar repositories will not distribute it. GPL-3.0 instead requires that **any fork or modified build publish its full source under the same terms**, which forbids the outcome actually worth preventing: someone re-skinning Emran, adding advertising or a subscription, and shipping it closed.

If you fork Emran, please honour that intent: keep it free, keep it open, and keep it free of advertising.

</details>

<p align="center"><sub>Free, open source, and built to support daily Salah.</sub></p>
