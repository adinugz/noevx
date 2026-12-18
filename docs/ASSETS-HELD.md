# Aset biner yang ditahan dari snapshot source 1.12.2-beta

Snapshot GitHub ini hanya memuat file teks (713 file source inti + README).
Aset biner berikut sengaja tidak ikut dan tetap berada di arsip source lokal:

- Font di `app/src/main/res/font/` — Montserrat dan Plus Jakarta Sans
  (lisensi terbuka), serta SF Pro Display (lisensi Apple, tidak jelas untuk
  redistribusi — ditahan sampai ada keputusan lisensi).
- Gambar dan ikon (`.png`, `.webp`, `.jpg`) di `app/src/main/res/` dan
  `sharedUi`, termasuk ikon launcher.
- Native library FFmpeg (`.so`) di `app/src/main/jniLibs/`.
- `gradle/wrapper/gradle-wrapper.jar`.

Kunci penandatanganan rilis (`keystore.properties`, file `.jks`/`.keystore`)
tidak pernah disertakan di repo.
