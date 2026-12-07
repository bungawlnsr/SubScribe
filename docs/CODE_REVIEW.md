# Catatan Code Review dan Debugging – SubScribe

Dokumen ini merangkum hasil pemeriksaan kode (Pertemuan 15) pada versi sebelum dan sesudah refactoring.

## 1. Checklist code review
| Pemeriksaan | Hasil |
|---|---|
| Kebenaran logika dan kasus batas (null, kosong, negatif, NaN, tanggal tidak ada) | Ditemukan 4 masalah, semuanya sudah diperbaiki dan diuji (lihat bagian 2) |
| Code smell (method panjang, God Class, duplikasi, magic number, dead code) | Ditemukan 5 jenis, semuanya sudah diperbaiki (lihat bagian 3) |
| Penanganan error (tidak menelan error dengan catch kosong) | Ditemukan 1 masalah serius pada pemuatan file, sudah diperbaiki |
| Pengujian dan dokumentasi | 49 unit test JUnit 5 lulus; Javadoc lengkap (0 peringatan `javadoc -Xdoclint:all`) |

## 2. Temuan bug dan logic error
| No | Temuan | Dampak | Perbaikan | Diuji oleh |
|---|---|---|---|---|
| 1 | `setHarga` hanya memeriksa `harga <= 0`, sehingga `NaN` dan `Infinity` lolos | Harga tidak masuk akal tersimpan dan merusak total | Tambah `Double.isNaN` dan `Double.isInfinite` | `LanggananTest.hargaNolNegatifNanDanTakTerhinggaDitolak` |
| 2 | `Double.parseDouble` menerima `54000f`, `54000d`, dan `1e5` | Input yang seharusnya salah diterima diam-diam | Harga divalidasi dengan pola angka bulat sebelum dikonversi | `InputParserTest.hargaBukanAngkaBulatDitolak` |
| 3 | Format tanggal mode default (SMART) mengubah `31-02-2026` menjadi `28-02-2026` tanpa pemberitahuan | Tanggal jatuh tempo salah tanpa disadari pengguna | Format memakai `ResolverStyle.STRICT` | `InputParserTest.tanggalYangTidakAdaDiKalenderDitolakBukanDibulatkan` |
| 4 | Pemuatan file memakai satu `try` besar dengan `catch (Exception)`. Satu baris rusak menghentikan pemuatan baris sesudahnya, lalu saat aplikasi ditutup file ditimpa | **Data hilang permanen** | Setiap baris diproses sendiri; baris rusak dilewati dan dilaporkan; kegagalan file diteruskan ke Controller dan ditampilkan lewat Alert | `PenyimpananFileTest.barisRusakDilewatiTanpaMembatalkanBarisYangBenar` |
| 5 | Saat tes GUI otomatis: setelah status langganan diubah, kartu dashboard sudah benar tetapi baris tabel masih menampilkan "Aktif" dan sisa hari lama | Tampilan tidak konsisten dengan data | `tabel.refresh()` setelah daftar diperbarui di `MainView.tampilkanDaftar` | Tes GUI otomatis (tangkapan layar sebelum dan sesudah) |
| 6 | `LanggananBulanan.hitungBiayaTahunan()` dan `LanggananTahunan.hitungBiayaBulanan()` mengembalikan 0; dashboard dan ringkasan menjumlahkan total bulanan dengan total tahunan (satuan berbeda) | Langganan bulanan Rp54.000 tidak terhitung pada pengeluaran setahun; "total keseluruhan" tidak bermakna | Bulanan: tahunan = harga × 12; tahunan: bulanan = harga ÷ 12; ringkasan menampilkan total per bulan dan total per tahun | `LanggananTest.langgananBulananSetahunDuaBelasKaliHarga`, `SubscribeModelTest.totalTahunanMenyertakanBulananDikaliDuaBelasDanHanyaYangAktif` |

## 3. Code smell dan refactoring
| Smell | Sebelum | Sesudah (teknik refactoring) |
|---|---|---|
| God Class | `App.java` ±485 baris memuat tampilan, logika, perhitungan, dan pembuatan objek | Dipecah menjadi Model, View, Controller; `App.java` hanya 53 baris (Extract Class) |
| Long Method | `start()` ±170 baris dan `tampilkanRingkasan()` | Dipecah menjadi method kecil bernama jelas; method terpanjang sekarang 25 baris (Extract Method) |
| Duplicated Code | Pembuatan `LanggananBulanan`/`LanggananTahunan` ada di dua tempat; pola `try/catch` dan pengecekan "belum memilih baris" diulang pada tiap tombol | `LanggananFactory`, `jalankan(Runnable)`, dan `ambilTerpilih()` |
| Magic Numbers / Strings | `3`, `7`, `"MERAH"`, `"Bulanan"`, `"Semua kategori"`, kode warna, indeks kolom file | Konstanta bernama (`BATAS_HARI_MERAH`, `LABEL_SEMUA_KATEGORI`, `KOLOM_NAMA`, dst.) dan enum `Siklus` serta `WarnaPeringatan` |
| Penamaan menyesatkan | Variabel `lblRata` berisi tagihan tahunan | Diganti `lblTahunan` (Rename) |

Prinsip Single Responsibility: `SubscribeModel` hanya mengelola data dan aturan bisnis, `PenyimpananFile` hanya baca/tulis file,
`InputParser` hanya mengubah teks menjadi angka/tanggal, `MainView` hanya menyusun tampilan.

## 4. Panduan sesi debugging (NetBeans)
1. Buka `SubscribeModel.java`, pasang **breakpoint** (klik nomor baris) pada baris `total += langganan.getHarga();` di method `hitungTagihanBulanIni`.
2. Jalankan dengan *Debug Project* (Ctrl+F5), tambahkan beberapa langganan dengan tanggal jatuh tempo berbeda bulan.
3. Saat program berhenti, buka panel **Variables** dan amati `langganan`, `jatuhTempo`, `bulanSama`, dan `total`.
4. Gunakan **Step Over** (F8) untuk melanjutkan baris demi baris dan perhatikan bahwa `total` hanya bertambah ketika `bulanSama` bernilai `true` dan langganan aktif.
5. Gunakan **Step Into** (F7) pada pemanggilan `hitungBiayaTahunan()` di `hitungTotalTahunan` untuk melihat polymorphism: `LanggananBulanan` mengembalikan harga × 12, `LanggananTahunan` mengembalikan harganya.
6. Catat hasilnya di bawah ini.

