## Materi yang Harus Tampak di Project

| Materi | Bukti Penerapan di Aplikasi|
| :--- | :--- |
| Dasar OOP: class, object, atribut, method, constructor | Model untuk setiap tabel Temuin dengan atribut, method, dan constructor yang sesuai |
| Enkapsulasi | Atribut model bersifat private dan diakses melalui getter/setter; validasi nilai dilakukan sebelum penyimpanan/perubahan data |
| Inheritance | Hierarki `ItemReport` → `FoundItem` dan `LostItem` untuk atribut laporan yang dipakai bersama |
| Abstract class | `ItemReport` menjadi abstract class dengan sekurangnya satu method abstract yang diimplementasikan subclass, misalnya `getLokasiLaporan()` dan `getTanggalLaporan()` |
| Interface | Setiap tabel utama memiliki interface DAO dan implementasi JDBC terpisah |
| Polymorphism | Tunjukkan melalui overriding pada subclass dan pemakaian tipe interface/abstract dalam alur aplikasi, misalnya `List<ItemReport>` pada halaman Laporan Saya atau DAO yang dipakai melalui tipe interface |
| JDBC ke PostgreSQL | Class `DbConnection` di package `util` |
| PreparedStatement | Seluruh query yang memakai input pengguna memakai tanda ?, bukan sambungan teks |
| Model dan DAO  | Model, interface DAO, dan implementasi JDBC untuk setiap tabel pada skema Temuin |
| Aplikasi desktop  | Antarmuka Java Swing: menu, form, dan tabel |


## Ketentuan Aplikasi

### Database PostgreSQL
- Minimal 5 tabel yang saling berelasi
- Minimal 4 relasi foreign key. Disarankan ada relasi banyak-ke-banyak lewat tabel penghubung (contoh: transaksi dan detail_transaksi)
- Setiap tabel berisi minimal 5 baris data contoh yang konsisten dan memenuhi seluruh foreign key
- Sertakan file .sql berisi CREATE TABLE dan INSERT data contoh agar database bisa dibuat ulang di komputer lain
- Pada skema Temuin saat ini, ketentuan lima baris berlaku untuk seluruh 8 tabel: `users`, `user_profiles`, `categories`, `security_posts`, `found_items`, `lost_items`, `item_logs`, dan `item_receipts`

### Struktur Kode Java
- Package: model, dao, util, dan ui
- Koneksi dibuat di class `DbConnection` (package `util`)
- Setiap tabel pada skema Temuin punya model, interface DAO, dan implementasi JDBC terpisah di package `dao`
- Model `ItemReport` menjadi abstract class untuk atribut dan perilaku bersama laporan; `FoundItem` dan `LostItem` menjadi subclass
- Laporan temuan dan kehilangan dapat diperlakukan secara polimorfik melalui tipe `ItemReport` pada bagian aplikasi yang sesuai
- Semua akses database memakai PreparedStatement dan try-with-resources

### Aplikasi Desktop (Java Swing)
- Ada jendela utama dengan menu untuk berpindah antar halaman
- Setiap tabel utama punya halaman dengan form dan tabel (JTable). CRUD minimal pada 3 tabel
- Minimal 1 halaman laporan yang memakai JOIN antar tabel
- Minimal 1 fitur pencarian atau filter
- Input divalidasi dan kesalahan ditampilkan dengan pesan yang mudah dipahami, bukan stack trace
- Aplikasi bisa dijalankan dari IntelliJ. Sertakan driver .jar atau catatan cara memasangnya

### Penyesuaian untuk Aplikasi Temuin
- Halaman **Laporan Saya** menampilkan laporan temuan dan kehilangan yang dibuat oleh akun aktif, serta menyediakan detail, ubah, dan hapus untuk laporan milik akun tersebut.
- Operasi ubah dan hapus laporan wajib memeriksa kepemilikan berdasarkan ID user aktif di query database; menyembunyikan tombol di UI saja tidak cukup.
- Penghapusan laporan harus memakai konfirmasi. Karena `item_logs` dan `item_receipts` terhubung ke `found_items` dengan `ON DELETE CASCADE`, konfirmasi penghapusan temuan harus menjelaskan bahwa riwayat aktivitas dan bukti serah terima terkait juga akan terhapus.
- `DashboardDao` boleh digunakan untuk query ringkasan/laporan JOIN, tetapi tidak menggantikan model dan DAO untuk tabel-tabel utama.
