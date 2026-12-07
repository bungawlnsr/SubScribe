# SubScribe – Sistem Pencatatan, Pengingat Jatuh Tempo, dan Analisis Pengeluaran Langganan Digital

**Pilar Smart City:** 
**Mata kuliah:** Pemrograman Berorientasi Objek – Program Studi Sistem Informasi, FMIPA Universitas Lampung
**Pengembang:** Bunga Wulan Sari (2517052021)
**Dosen pengampu:** Muhaqiqin, S.Kom., M.T.I. dan Agung Pambudi, S.Kom., M.Kom.

## Deskripsi
SubScribe membantu pengguna mencatat semua langganan digital (streaming, internet, cloud, produktivitas, game),
mengingatkan tanggal jatuh tempo lewat baris tabel berwarna, dan menampilkan ringkasan pengeluaran per kategori.
Banyak orang lupa layanan apa saja yang masih aktif sehingga tagihan terus berjalan tanpa disadari.
Aplikasi ini berbasis desktop (JavaFX) dan datanya **tersimpan permanen di file teks**, bukan data contoh di dalam kode.

## Fitur
- Tambah, ubah, hapus, dan aktifkan/nonaktifkan langganan (nonaktif tidak dihitung dan tidak memunculkan peringatan).
- Pencarian berdasarkan nama dan filter kategori.
- **Pengingat jatuh tempo berwarna:** merah (3 hari atau kurang, termasuk yang sudah lewat), kuning (4–7 hari), hijau (aman), abu-abu (nonaktif).
- Dashboard: jumlah langganan aktif, tagihan bulan ini, dan estimasi pengeluaran setahun.
- Ringkasan pengeluaran per kategori (biaya per bulan dan per tahun) beserta total per bulan dan per tahun.
  Langganan bulanan dikonversi ke setahun (harga × 12), langganan tahunan ke sebulan (harga ÷ 12).
- Validasi input dengan pesan peringatan (kolom kosong, harga bukan angka, tanggal tidak valid).
- Penyimpanan otomatis ke `data_langganan.txt` setiap ada perubahan dan saat aplikasi ditutup.

## Penyimpanan data
Data disimpan di file **`data_langganan.txt`** yang dibuat otomatis di folder tempat aplikasi dijalankan
(untuk Maven/NetBeans: folder utama proyek, sejajar `pom.xml`). Satu baris = satu langganan:

```
siklus|nama|kategori|harga|tanggal(yyyy-MM-dd)|aktif
Bulanan|Netflix|STREAMING|120000.0|2026-12-20|true
```

Contoh isi file ada di `data_langganan.txt` (root proyek) dan `docs/contoh_data_langganan.txt`. Baris yang rusak dilewati dan dilaporkan ke konsol,
sehingga satu baris yang salah tidak menghilangkan data lainnya.

## Arsitektur MVC (Pertemuan 14)
```
src/main/java/com/mycompany/subscribe/
├── App.java                      Kelas utama: merakit Model, View, dan Controller
├── model/                        MODEL – data dan logika bisnis (tanpa JavaFX)
│   ├── Langganan.java            Superclass abstrak (encapsulation, validasi, pengingat)
│   ├── LanggananBulanan.java     Subclass (inheritance + polymorphism)
│   ├── LanggananTahunan.java     Subclass (inheritance + polymorphism)
│   ├── Pengingat.java            Interface pengingat jatuh tempo
│   ├── Kategori.java, Siklus.java, WarnaPeringatan.java   Enum
│   ├── LanggananFactory.java     Membuat objek langganan sesuai siklus
│   ├── SubscribeModel.java       Daftar langganan, pencarian, perhitungan dashboard, ringkasan
│   ├── RingkasanPengeluaran.java Hasil ringkasan per kategori
│   └── PenyimpananFile.java      Baca/tulis file txt
├── view/                         VIEW – tampilan JavaFX (tanpa logika bisnis)
│   ├── MainView.java             Banner, dashboard, form, tabel
│   ├── RingkasanView.java        Dialog ringkasan
│   ├── FormInput.java            Pembawa data mentah form ke Controller
│   └── TemaTampilan.java         Warna dan gaya (CSS)
├── controller/                   CONTROLLER – penghubung View dan Model
│   ├── SubscribeController.java  Menangani klik tombol, validasi, memanggil Model, memperbarui View
│   └── InputParser.java          Mengubah teks form menjadi angka/tanggal
└── util/FormatUtil.java          Format rupiah dan tanggal
src/test/java/...                 Unit test JUnit 5 (model dan controller)
```

| Bagian | Tugas | Tidak boleh |
|---|---|---|
| **Model** | Menyimpan data, aturan bisnis, perhitungan, akses file | Mengenal tombol, warna, atau jendela |
| **View** | Menampilkan komponen dan data yang diberikan, meneruskan klik | Berisi rumus atau aturan bisnis |
| **Controller** | Menerima aksi dari View, memvalidasi, memanggil Model, menampilkan hasil ke View | Menyusun tampilan |

**Alur contoh (tombol Tambah):** pengguna mengisi form dan menekan *Tambah* → View meneruskan klik →
Controller membaca `FormInput`, memvalidasinya lewat `InputParser`, membuat objek lewat `LanggananFactory` →
Model menambahkan dan menyimpan ke file → Controller meminta Model menghitung ulang lalu memperbarui tabel dan dashboard di View.

## Konsep OOP yang dipakai
Encapsulation (atribut `private` + getter/setter bervalidasi), inheritance (`LanggananBulanan` dan `LanggananTahunan`
mewarisi `Langganan`), polymorphism (`hitungBiayaBulanan()` dan `hitungBiayaTahunan()` dihitung oleh tiap subclass),
abstract class, interface (`Pengingat`), dan enum.

## Cara menjalankan
**Prasyarat:** JDK 17 atau lebih baru (JavaFX 21 membutuhkan JDK 17+) dan Maven (sudah termasuk di Apache NetBeans).

**NetBeans:** buka folder proyek, klik kanan proyek → *Clean and Build*, lalu jalankan `App.java` (*Run File*) atau tombol *Run Project*.

**Terminal:**
```
mvn clean javafx:run
```

## Cara menjalankan pengujian
**NetBeans:** klik kanan proyek → *Test* (atau *Test File* pada kelas test).

**Terminal:**
```
mvn test
```
Pengujian memakai **JUnit 5** dengan pola Arrange-Act-Assert dan mencakup skenario normal, kasus batas
(misalnya sisa hari tepat 3, 4, 7, 8 dan tanggal 31-02), serta exception (nama kosong, harga nol/negatif/NaN, tanggal salah).
Total 49 test: `LanggananTest`, `SubscribeModelTest`, `PenyimpananFileTest`, dan `InputParserTest`.
Pesan "Baris data dilewati" di konsol saat test berjalan adalah keluaran yang memang diharapkan dari test baris rusak.

## Format input
| Kolom | Contoh | Aturan |
|---|---|---|
| Harga | `54000` atau `54.000` | Angka bulat positif (titik dianggap pemisah ribuan) |
| Jatuh tempo | `15-12-2026` | Format dd-MM-yyyy dan harus tanggal yang ada di kalender |

## Dokumentasi kode
Setiap kelas dan method publik memiliki Javadoc (`@param`, `@return`, `@throws`).
Untuk membuat dokumentasi HTML: `mvn javadoc:javadoc`.
Catatan hasil code review dan debugging ada di [`docs/CODE_REVIEW.md`](docs/CODE_REVIEW.md).
