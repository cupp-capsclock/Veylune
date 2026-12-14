<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/logo-light.png">
  <source media="(prefers-color-scheme: light)" srcset="docs/logo-dark.png">
  <img src="docs/logo-light.png" alt="Veylune" width="260" />
</picture>

# Veylune

**Pemutar musik Android yang minimalis, modern, dan elegan.**

Putar musik dari YouTube Music dengan lirik sinkron, pengenalan lagu, equalizer, unduhan, widget, dan pembuat poster.
Tersedia dalam bahasa Indonesia dan Inggris.

![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?logo=kotlin&logoColor=white)
[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)
![Tema](https://img.shields.io/badge/Tema-Hitam%20%26%20Putih-000000)

[Fitur](#fitur) · [Lisensi](#lisensi) · [Kredit](#kredit) · [Merek dagang](#merek-dagang) · [Pembuat](#pembuat)

</div>

---

> [!IMPORTANT]
> Veylune adalah versi modifikasi dan rebranding (Desember 2026, oleh **MkdirCup**) dari proyek sumber terbuka,
> dirilis di bawah GPL-3.0. Rincian asal proyek dan atribusinya ada di `NOTICE.md` dan `LICENSE`.
> Veylune tidak berafiliasi dengan YouTube, Spotify, Apple, atau Shazam.

## Fitur

- **Pemutaran** musik dari YouTube Music
- **Lirik sinkron** dari beberapa sumber
- **Pengenalan lagu** lewat sidik audio
- **Equalizer**, unduhan, dan widget layar utama
- **Pembuat poster** dan statistik mendengarkan
- **Fitur sosial** Dengar Bersama (mendengarkan bersama) dan Titik Temu (mix selera bersama)
- **Pilihan ikon aplikasi** dengan logo Veylune: huruf V dengan audio waveform

## Lisensi

Veylune adalah perangkat lunak bebas: kamu boleh mendistribusikan dan/atau memodifikasinya di bawah GNU General Public
License versi 3 yang diterbitkan Free Software Foundation. Teks lengkap ada di [`LICENSE`](LICENSE). Tanpa jaminan apa pun.

Pustaka, font, ikon, dan model pihak ketiga di dalam aplikasi memiliki lisensinya masing-masing, tercantum di
[`NOTICE.md`](NOTICE.md) dan `app/licenses/` (build menulis daftar yang sama ke APK, tampil di aplikasi pada
Tentang > Lisensi sumber terbuka).

## Tentang rilis source ini

- Sebagian komentar dan teks berkas pemberitahuan yang ditulis build ke APK masih menyebut proyek asli sebagai
  closed-source. Itu status sebelum dirilis; source ini dirilis di bawah GPL-3.0. Dibiarkan apa adanya.
- Tidak disertakan karena tidak diperlukan untuk build: catatan desain dan spesifikasi internal, alat rilis dan server
  pengembang asli, serta satu kelas tes beserta jawaban tersimpan layanan lirik yang berisi lirik lengkap lagu berhak cipta.

## Kredit

- **Metrolist** (GPL-3.0, https://github.com/MetrolistGroup/Metrolist): sebagian terjemahan dan nilai konstanta yang masuk
  lewat aplikasi lama Auralys.
- **SongRec** (GPL-3.0, https://github.com/marin-m/SongRec): metode sidik audio untuk pengenalan lagu.
- **yt-dlp** (Unlicense): acuan nama dan versi klien YouTube.
- AndroidX (Jetpack Compose, Media3, CameraX, Room, DataStore), Kotlin dan kotlinx, OkHttp dan Okio, Coil, ZXing, Backdrop
  dan Shapes oleh Kyant0, MaterialKolor, Concentus, Kuromoji dengan kamus IPADIC, ONNX Runtime, model MODNet, model
  Real-ESRGAN, ikon Lucide, Ionicons, Material Icons, dan 17 font Google Fonts (SIL Open Font License). Detail, versi, dan
  teks lisensi: [`NOTICE.md`](NOTICE.md) dan `app/licenses/`.

## Merek dagang

Logo Veylune (huruf V dengan audio waveform) ditambahkan oleh MkdirCup untuk edisi ini.

YouTube dan YouTube Music adalah merek dagang Google LLC. Spotify adalah merek dagang Spotify AB. Apple Music dan Shazam
adalah merek dagang Apple Inc. Veylune tidak berafiliasi, disponsori, atau didukung oleh satupun dari mereka.

## Pembuat

<div align="center">

Dibuat oleh **MkdirCup**

Dirilis di bawah GPL-3.0

</div>
