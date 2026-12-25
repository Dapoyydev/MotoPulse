# MotoPulse

Aplikasi Android native untuk mencatat perawatan motor, dirancang khusus untuk
Yamaha NMAX Old 2018 milik Davi. Terinspirasi dari konsep RideCheck, tetapi
dengan identitas, desain, dan fitur sendiri — termasuk catatan racikan kirian
CVT yang tidak ada di aplikasi perawatan umum.

## Konsep desain

- **Material You / Material Design 3 Expressive**: dynamic color dari wallpaper
  (Android 12+), fallback palet teal–amber yang harmonis, tonal surface
  berlapis, sudut membulat konsisten, tipografi Material 3, kartu elevated
  dengan bayangan lembut.
- **Bukan tema BRUTASK**: tidak ada gaya brutalist; tampilannya tenang,
  premium, dan terasa seperti aplikasi buatan Google.
- **Light / dark / mengikuti sistem**, bisa diganti dari halaman Motor.
- **Responsif**: NavigationBar di ponsel, NavigationRail di layar lebar
  (≥ 840 dp).

## Strategi animasi

Semua animasi nyata dan konsisten, dengan token durasi terpusat
(`ui/theme/Tokens.kt`):

- Micro-interaction 150–250 ms, transisi halaman fade + slide 360 ms.
- Spring untuk press scale kartu/FAB, bottom sheet, dan progress.
- Staggered entrance untuk daftar dan bagian layar.
- AnimatedContent untuk pergantian tab, filter, ringkasan, dan status.
- AnimatedVisibility untuk speed-dial FAB, pesan error form, dan dialog
  (scale + fade).
- Skeleton loading dengan shimmer saat aplikasi dibuka.
- Ripple Material pada elemen interaktif, indikator navigasi animasi bawaan
  Material 3, ikon FAB berputar saat speed-dial terbuka.
- Parallax halus pada header beranda saat scroll.
- Haptic feedback (bisa dimatikan) dan **Reduce Motion** yang dihormati,
  baik dari toggle in-app maupun skala animasi sistem yang dimatikan.

## Fitur

- Seed motor **Yamaha NMAX Old 2018**; odometer awal belum diisi (tidak
  dikarang) dan mudah diperbarui.
- **Beranda**: ringkasan motor, odometer, skor kesehatan, pengingat visual
  komponen siap/lewat jadwal, komponen paling mendesak, ringkasan kirian.
- **Komponen**: oli mesin, oli gardan, servis CVT, V-belt, roller, kampas
  ganda, kampas rem, busi, ban, aki, air radiator, filter udara. Tiap
  komponen punya interval km dan/atau bulan, terakhir servis (tanggal +
  odometer), sisa km/hari, progress, dan status Aman / Siap servis /
  Lewat jadwal / Belum dicatat. Ada pencarian, filter status, dan sortir.
- Tambah/edit/hapus komponen dengan konfirmasi dan validasi.
- **Catat servis**: komponen, tanggal, odometer, biaya, bengkel, catatan.
  Status komponen dan odometer motor ikut terbarui.
- **Riwayat servis** dengan total biaya, bisa menghapus entri (status
  komponen dihitung ulang), empty state.
- **Racikan kirian** yang bisa diedit. Seed awal: roller 11 gram rata,
  per CVT 1000 rpm, per sentri 1000 rpm, pulley 13,5 derajat kerok jalur,
  mangkok kartel. Tanggal/odometer pasang kosong sampai Davi mengisinya.
- **Motor & pengaturan**: edit nama/tahun/plat, tema sistem/terang/gelap,
  dynamic color, haptic, reduce motion, reset data.
- Feedback sukses/error lewat snackbar dan pesan validasi di form.
- Data **lokal persisten** di perangkat (SharedPreferences + JSON bawaan
  Android). Tanpa server, tanpa login, tanpa koneksi ke motor.

## Struktur project

```
app/src/main/java/com/davi/motopulse/
├── MainActivity.kt          # Single activity, edge-to-edge
├── AppViewModel.kt          # State aplikasi + aksi data
├── model/Models.kt          # Model data + seed komponen/kirian
├── logic/DueLogic.kt        # Perhitungan jatuh tempo, status, skor sehat
├── logic/Format.kt          # Format km, rupiah, tanggal (id-ID)
├── data/Repository.kt       # Persistensi lokal SharedPreferences + JSON
└── ui/
    ├── MotoPulseApp.kt     # Scaffold, navigasi, FAB speed-dial, sheet/dialog
    ├── theme/               # Design tokens, motion, color scheme, tipografi
    ├── components/          # Kartu animasi, status pill, empty state, skeleton
    ├── forms/               # Bottom sheet form + dialog + validasi
    └── screens/             # Beranda, Komponen, Riwayat, Kirian, Motor
app/src/test/.../DueLogicTest.kt   # Unit test logic jatuh tempo
```

Teknologi: Kotlin, Jetpack Compose, Material 3, single-activity,
package `com.davi.motopulse`, minSdk 26, targetSdk/compileSdk 35.

## Cara build & run

### Android Studio

1. Buka folder project ini di Android Studio (Hedgehog atau lebih baru,
   JDK 17).
2. Tunggu Gradle sync selesai.
3. Jalankan konfigurasi **app** ke emulator atau perangkat Android 8.0+.

### Command line

```bash
./gradlew testDebugUnitTest   # unit test
./gradlew assembleDebug       # APK debug di app/build/outputs/apk/debug/
```

## Batasan yang disengaja

- **Odometer dan servis diisi manual.** NMAX Old 2018 tidak punya modul
  Y-Connect/CCU, jadi aplikasi tidak terhubung ke motor lewat Bluetooth/OBD.
- **Pengingat bersifat visual in-app** (kartu pengingat + status komponen).
  Notifikasi terjadwal latar belakang belum diimplementasikan agar build
  tetap aman dan izin notifikasi tidak diminta tanpa kebutuhan.
- Data hanya di perangkat; belum ada akun, sinkronisasi cloud, atau ekspor.
- Interval bawaan adalah titik awal umum untuk NMAX dan bisa diubah per
  komponen sesuai buku manual/bengkel langganan.
- Skor kesehatan adalah indikator ringkas dari progress komponen yang sudah
  dicatat, bukan pengganti pemeriksaan bengkel.

Catatan penyalinan ke laptop: `gradlew.bat` dan `gradle/wrapper/gradle-wrapper.jar` ada di zip source, tetapi penyalinan otomatis ke laptop menolak file program/script. Jika membuka folder laptop di Android Studio, biarkan Android Studio membuat ulang wrapper saat sync, atau ekstrak dua file tersebut dari zip source ke lokasi yang sama.
