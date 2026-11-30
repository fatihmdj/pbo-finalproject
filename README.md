# WatchList Desktop App - Final Project PBO

Aplikasi desktop pelacak watchlist (film, serial, dan anime) dengan analisis waktu (*time-awareness*) dan integrasi API metadata otomatis, dibangun menggunakan **Java SE murni (Java Swing)** dan database tertanam **SQLite**.

Proyek ini dibuat untuk memenuhi tugas akhir mata kuliah **Pemrograman Berorientasi Objek (PBO)** dengan menerapkan konsep dasar OOP secara menyeluruh.

## Cara Menjalankan Aplikasi

1. Masuk ke folder proyek.
2. **Double-click** file:
   **`run.bat`**

Atau jalankan via terminal/CMD:
```powershell
java -jar target/watchlist-app-1.0.0-SNAPSHOT.jar
```

## Compile/Build Aplikasi

```
.\mvnw.cmd clean package -DskipTests
```
---

## Fitur-Fitur Aplikasi

1. **Dashboard & Analitik Waktu (Time-Awareness):**
   - Menghitung total jam backlog tontonan yang tersisa secara akurat: `(total - watched) * duration`.
   - Menampilkan total jam tontonan yang telah diselesaikan (*completed*).
   - Menampilkan ringkasan jumlah item berdasarkan status tontonan (*Complete* dan *Not Complete*) secara real-time.
2. **Interactive Watchlist Table (Gaya Klasik Metal + Ocean):**
   - Tampilan UI berbasis pure Java Swing dengan tema klasik Java Metal (Ocean).
   - Fitur pengurutan tabel (*sorting*) berdasarkan Title, Progress, dan Remaining Time.
   - Kolom progres dilengkapi dengan visualisasi progress bar.
   - Tombol pengubah progres episode (+ dan -) langsung di dalam baris tabel tanpa perlu memilih (*select*) baris terlebih dahulu.
3. **Pencarian Real-Time & Filter Multi-Kategori:**
   - Filter pencarian judul instan (*live search*) saat mengetik.
   - Filter dropdown dinamis berdasarkan Status (*All, Complete, Not Complete*), Platform streaming, dan Tipe Media (*Movie, Series, Anime*).
4. **Pembaruan Progres Cepat & Otomasi Status:**
   - Penyesuaian progres episode dapat dilakukan langsung per baris melalui tombol aksi.
   - Otomatis memperbarui status menjadi `COMPLETE` saat jumlah episode yang ditonton mencapai total episode.
5. **Auto-Fill Metadata Multi-API (AniList, Jikan, dan OMDb):**
   - Pencarian metadata anime menggunakan **AniList GraphQL API** sebagai sumber utama tanpa API key, dengan fallback otomatis ke **Jikan REST API v4** (MyAnimeList).
   - Pencarian metadata film (*movie*) dan serial (*series*) terintegrasi dengan **OMDb API** (2-step query) untuk mengisi judul, poster, durasi, dan sinopsis secara otomatis.
   - Tombol pencarian metadata pada form input menyesuaikan fungsi dan labelnya secara dinamis sesuai tipe media yang dipilih.
6. **Random Picker:**
   - Fitur pemilihan tontonan acak (*What to Watch Tonight?*) dari daftar tontonan yang belum selesai (*Not Complete*) dengan filter batas waktu maksimal (menit) dan tag suasana hati (*mood*).
   - Menampilkan informasi rincian hasil roll dan tombol langsung untuk membuka tautan platform tontonan di browser default.
7. **Pengingat Desktop Fleksibel (Desktop Reminders):**
   - **Pengingat Jadwal Spesifik:** Pemilihan tanggal dan jam interaktif menggunakan spinner serta tombol preset (*Hari Ini, Besok, +1 Jam*) tanpa perlu mengetik manual.
   - **Pengingat Berkala (Recurring Reminder):** Notifikasi pengingat berulang dengan interval waktu yang dapat ditentukan untuk memantau sisa tontonan yang belum selesai.
   - Background scheduler yang memicu notifikasi native SystemTray.
8. **Backup & Restore (JSON):**
   - Kemudahan ekspor seluruh data ke format JSON dan impor kembali ke database SQLite.

---

## Struktur Proyek

```
pbo-finalproject/
├── pom.xml
├── run.bat
├── dev.bat / build.bat
├── mvnw.cmd
├── package.json
├── README.md                             # Dokumentasi proyek & panduan dosen
├── src/
│   ├── main/
│   │   ├── java/com/watchlist/
│   │   │   ├── App.java                  # entry Point
│   │   │   ├── model/                    # Model data & Enum (WatchItem, MediaType, WatchStatus)
│   │   │   ├── repository/               # Database (DatabaseManager, WatchItemRepository)
│   │   │   ├── service/                  # API (MetadataApi, Backup, Reminder)
│   │   │   └── ui/                       # Swing (MainFrame, Dialogs, Panels)
│   │   └── resources/com/watchlist/sql/
│   │       └── schema.sql                # DDL Database SQLite
│   └── test/java/com/watchlist/
└── target/
    └── watchlist-app-1.0.0-SNAPSHOT.jar
```
