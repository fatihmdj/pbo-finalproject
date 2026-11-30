# WatchList Desktop App — Final Project PBO

Aplikasi desktop pelacak watchlist (film, serial, dan anime) dengan analisis waktu (*time-awareness*) dan integrasi API metadata otomatis, dibangun menggunakan **Java SE murni (Java Swing)** dan database tertanam **SQLite**.

Proyek ini dibuat untuk memenuhi tugas akhir mata kuliah **Pemrograman Berorientasi Objek (PBO)** dengan menerapkan konsep dasar OOP secara menyeluruh.

## Cara Menjalankan Aplikasi


### 1
Jika hanya ingin langsung menguji aplikasi tanpa membuka terminal atau IDE:
1. Masuk ke folder proyek.
2. **Double-click** file:
   **`run.bat`**

Atau jalankan via terminal/CMD:
```powershell
java -jar target/watchlist-app-1.0.0-SNAPSHOT.jar
```

---

## Fitur-Fitur Aplikasi

1. **Dashboard & Analitik Waktu (Time-Awareness):**
   - Menghitung total jam backlog tontonan yang tersisa secara akurat: `(total - watched) * duration`.
   - Menampilkan total jam tontonan yang telah diselesaikan (*completed*).
   - Menampilkan jumlah item per status secara real-time.
2. **Interactive Watchlist Table (Gaya Klasik Metal + Ocean):**
   - Tampilan UI berbasis pure Java Swing dengan tema klasik Java Metal (Ocean).
   - Kolom tabel dapat diurutkan (*sorting*) dengan mengklik judul kolom.
   - Kolom progres dilengkapi dengan visualisasi progress bar.
3. **Pencarian Real-Time & Filter Dinamis:**
   - Filter pencarian judul instan (*live search*) saat mengetik.
   - Filter dropdown berdasarkan Status dan Platform streaming.
4. **Quick Progress (+1 Episode):**
   - Tombol cepat untuk menambah episode yang ditonton.
   - Otomatis mengubah status menjadi `COMPLETED` saat jumlah episode yang ditonton mencapai total episode.
5. **Auto-Fill Anime Metadata (Jikan REST API v4):**
   - Pencarian judul anime ke database MyAnimeList secara gratis (tanpa API key).
   - Mengisi judul, sinopsis, total episode, durasi rata-rata, dan poster secara otomatis.
6. **Random Picker:**
   - Fitur pemilihan tontonan acak (*What to Watch Tonight?*) dari daftar `PLAN_TO_WATCH` dengan filter batas waktu (menit) dan tag suasana hati (*mood*).
   - Tombol langsung untuk membuka tautan tontonan di browser default.
7. **Pengingat Desktop (Desktop Reminders):**
   - Background scheduler yang memeriksa jadwal pengingat setiap 30 detik dan memicu notifikasi native SystemTray.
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
