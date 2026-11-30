# 🎬 WatchList Desktop App — Final Project PBO

Aplikasi desktop pelacak watchlist (film, serial, dan anime) dengan analisis waktu (*time-awareness*) dan integrasi API metadata otomatis, dibangun menggunakan **Java SE murni (Java Swing)** dan database tertanam **SQLite**.

Proyek ini dibuat untuk memenuhi tugas akhir mata kuliah **Pemrograman Berorientasi Objek (PBO)** dengan menerapkan konsep dasar OOP secara menyeluruh.

---

## 💻 Kebutuhan Sistem (Prerequisites)
- **Java Development Kit (JDK):** Versi 17 atau lebih baru (LTS 17, 21, dst).
- **Sistem Operasi:** Windows / macOS / Linux.
- **Build Tool:** Maven (opsional, karena wrapper `mvnw.cmd` dan file Fat JAR siap pakai sudah disertakan).

---

## 🚀 Cara Menjalankan Aplikasi

Terdapat beberapa cara yang dapat dipilih sesuai preferensi:

### Opsi 1: Paling Mudah (Sekali Klik / Tanpa Install Maven)
Jika hanya ingin langsung menguji aplikasi tanpa membuka terminal atau IDE:
1. Masuk ke folder proyek.
2. **Double-click** file:
   👉 **`run.bat`**
*(Aplikasi akan langsung terbuka menggunakan file Fat JAR yang sudah dibundle lengkap beserta semua dependensinya).*

Atau jalankan via terminal/CMD:
```powershell
java -jar target/watchlist-app-1.0.0-SNAPSHOT.jar
```

---

### Opsi 2: Buka di IDE (IntelliJ IDEA / Eclipse / NetBeans / VS Code)
Dosen/Penguji dapat langsung membuka proyek ini di IDE favorit:
1. Buka IDE (misal **IntelliJ IDEA** atau **Eclipse**).
2. Pilih **File -> Open...** lalu arahkan ke folder `pbo-finalproject`.
3. IDE akan otomatis mendeteksi file `pom.xml` dan mengunduh dependensi Maven secara otomatis.
4. Buka file entry point:
   `src/main/java/com/watchlist/App.java`
5. Klik tombol **Run / Play ▶** pada method `main()`.

---

### Opsi 3: Menggunakan Perintah Terminal (Maven)
Jika ingin meng-compile dan menjalankan langsung dari terminal/command prompt:

```bash
# Menjalankan aplikasi langsung (Dev Mode):
mvn compile exec:java

# Atau menggunakan Maven Wrapper bawaan proyek (jika 'mvn' belum ada di PATH):
.\mvnw.cmd compile exec:java

# Menjalankan unit tests:
mvn test

# Mem-package ulang menjadi Fat JAR mandiri:
mvn clean package -DskipTests
```

*(Jika memiliki Node.js di komputer, Anda juga bisa menjalankan `npm run dev` atau `npm run build`).*

---

## 🏛️ Penerapan Konsep Pemrograman Berorientasi Objek (OOP)

Proyek ini dirancang dengan prinsip clean architecture berlapis (*Layered Architecture*):

| Konsep OOP | Implementasi Nyata dalam Kode |
|---|---|
| **Encapsulation** | • Atribut pada `WatchItem` dibuat `private` dengan akses via *getter/setter* yang terkontrol.<br>• Logika bisnis internal seperti `getRemainingEpisodes()`, `getRemainingMinutes()`, dan `getProgressPercent()` terbungkus rapi di dalam objek.<br>• Pengelolaan koneksi database dan *connection pooling/proxy* disembunyikan di dalam `DatabaseManager`. |
| **Inheritance** | • Semua komponen tampilan grafis mewarisi kelas standar Java Swing:<br>&nbsp;&nbsp;– `MainFrame extends JFrame`<br>&nbsp;&nbsp;– `SummaryPanel extends JPanel`<br>&nbsp;&nbsp;– `AddEditDialog extends JDialog`<br>&nbsp;&nbsp;– `GachaPickerDialog extends JDialog`<br>&nbsp;&nbsp;– `ProgressCellRenderer extends DefaultTableCellRenderer` |
| **Polymorphism** | • **Method Overriding:** Meng-override method `getTableCellRendererComponent(...)` pada Swing untuk merender tampilan progress bar dinamis di tabel.<br>• **Multithreading:** Meng-override `SwingWorker.doInBackground()` dan `done()` untuk pemanggilan API Jikan di *background thread* tanpa membekukan UI.<br>• **Method Overloading:** Konstruktor fleksibel pada `DatabaseManager`, `BackupService`, dan `MetadataApiService` untuk memfasilitasi kebutuhan *in-memory testing* maupun *runtime production*. |
| **Abstraction** | • Pemisahan ketat antara lapisan **Model**, **Repository**, **Service**, dan **UI (View)**.<br>• Lapisan UI sama sekali tidak mengetahui sintaks SQL atau lokasi file database; UI hanya berinteraksi melalui method abstrak di `WatchItemRepository`. |

---

## ✨ Fitur-Fitur Utama Aplikasi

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
6. **Smart Random Picker ("Gacha"):**
   - Fitur pemilihan tontonan acak (*What to Watch Tonight?*) dari daftar `PLAN_TO_WATCH` dengan filter batas waktu (menit) dan tag suasana hati (*mood*).
   - Tombol langsung untuk membuka tautan tontonan di browser default.
7. **Pengingat Desktop (Desktop Reminders):**
   - Background scheduler yang memeriksa jadwal pengingat setiap 30 detik dan memicu notifikasi native SystemTray.
8. **Backup & Restore (JSON):**
   - Kemudahan ekspor seluruh data ke format JSON dan impor kembali ke database SQLite.

---

## 📁 Struktur Direktori Proyek

```
pbo-finalproject/
├── pom.xml                               # Konfigurasi Maven (Java 21, SQLite, Jackson, JUnit 5)
├── run.bat                               # Script sekali-klik untuk menjalankan aplikasi
├── dev.bat / build.bat                   # Shortcut cepat untuk dev dan build
├── mvnw.cmd                              # Maven wrapper portabel
├── package.json                          # Dukungan script npm (npm run dev / npm run build)
├── README.md                             # Dokumentasi proyek & panduan dosen
├── src/
│   ├── main/
│   │   ├── java/com/watchlist/
│   │   │   ├── App.java                  # Main Entry Point (Metal Look & Feel)
│   │   │   ├── model/                    # Model data & Enum (WatchItem, MediaType, WatchStatus)
│   │   │   ├── repository/               # Lapisan Database (DatabaseManager, WatchItemRepository)
│   │   │   ├── service/                  # Lapisan Bisnis & API (MetadataApi, Backup, Reminder)
│   │   │   └── ui/                       # Lapisan Antarmuka Swing (MainFrame, Dialogs, Panels)
│   │   └── resources/com/watchlist/sql/
│   │       └── schema.sql                # DDL Database SQLite & Indexes
│   └── test/java/com/watchlist/          # 9 Unit Tests (JUnit 5)
└── target/
    └── watchlist-app-1.0.0-SNAPSHOT.jar  # Standalone Fat JAR siap pakai
```

---

## 🧪 Pengujian Unit Test
Proyek dilengkapi dengan 9 unit test komprehensif menggunakan JUnit 5:
- `DatabaseManagerTest`: Pengujian inisialisasi koneksi, schema SQLite, dan mode WAL.
- `WatchItemRepositoryTest`: Pengujian CRUD, filter pencarian, inkremen atomik, dan gacha picker.
- `MetadataApiServiceTest`: Pengujian parsing durasi dan deserialisasi JSON Jikan API.
- `BackupServiceTest`: Pengujian ekspor/impor JSON dan pemulihan database.

Jalankan perintah pengujian:
```bash
mvn test
```
*(Hasil: 9 Tests Run, 0 Failures, 0 Errors, 100% Passed).*
