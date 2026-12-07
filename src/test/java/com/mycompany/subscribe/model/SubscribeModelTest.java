package com.mycompany.subscribe.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Pengujian logika bisnis pada SubscribeModel dan RingkasanPengeluaran. */
class SubscribeModelTest {

    private static final LocalDate ACUAN = LocalDate.of(2026, 12, 15);
    private static final double TOLERANSI = 0.001;

    @TempDir
    Path folder;

    private SubscribeModel model;

    @BeforeEach
    void siapkanModel() {
        model = new SubscribeModel(new PenyimpananFile(folder.resolve("data.txt")));
    }

    private Langganan bulanan(String nama, Kategori kategori, double harga, LocalDate tanggal) {
        return new LanggananBulanan(nama, kategori, harga, tanggal);
    }

    private Langganan tahunan(String nama, Kategori kategori, double harga, LocalDate tanggal) {
        return new LanggananTahunan(nama, kategori, harga, tanggal);
    }

    private void isiDataContoh() {
        model.tambah(bulanan("Netflix", Kategori.STREAMING, 120000, ACUAN));
        model.tambah(tahunan("Wi-Fi", Kategori.INTERNET, 500000, ACUAN.plusYears(1)));
        model.tambah(bulanan("Canva", Kategori.PRODUKTIVITAS, 75000, ACUAN));
        model.tambah(tahunan("Google Drive", Kategori.CLOUD, 269000, ACUAN.plusYears(1)));
        model.tambah(bulanan("Mobile Legends", Kategori.GAME, 54000, ACUAN));
    }

    // ---------- Tambah, ganti, hapus ----------

    @Test
    void tambahMenambahJumlahLangganan() {
        model.tambah(bulanan("Netflix", Kategori.STREAMING, 120000, ACUAN));

        assertEquals(1, model.getJumlahTotal());
    }

    @Test
    void tambahNullDitolak() {
        assertThrows(IllegalArgumentException.class, () -> model.tambah(null));
    }

    @Test
    void gantiMenukarLanggananPadaPosisiYangSama() {
        Langganan lama = bulanan("Netflix", Kategori.STREAMING, 120000, ACUAN);
        Langganan baru = bulanan("Netflix Premium", Kategori.STREAMING, 186000, ACUAN);
        model.tambah(lama);

        model.ganti(lama, baru);

        assertSame(baru, model.getDaftar().get(0));
    }

    @Test
    void gantiLanggananYangTidakAdaDitolak() {
        Langganan asing = bulanan("Asing", Kategori.GAME, 1000, ACUAN);

        assertThrows(IllegalArgumentException.class, () -> model.ganti(asing, asing));
    }

    @Test
    void hapusMenghilangkanLangganan() {
        Langganan netflix = bulanan("Netflix", Kategori.STREAMING, 120000, ACUAN);
        model.tambah(netflix);

        model.hapus(netflix);

        assertEquals(0, model.getJumlahTotal());
    }

    @Test
    void hapusLanggananYangTidakAdaDitolak() {
        assertThrows(IllegalArgumentException.class,
                () -> model.hapus(bulanan("Asing", Kategori.GAME, 1000, ACUAN)));
    }

    @Test
    void daftarDariGetterTidakBisaDiubahLangsung() {
        assertThrows(UnsupportedOperationException.class,
                () -> model.getDaftar().add(bulanan("X", Kategori.GAME, 1000, ACUAN)));
    }

    // ---------- Pencarian dan filter ----------

    @Test
    void cariBerdasarkanNamaTidakPekaHurufBesarKecil() {
        isiDataContoh();

        List<Langganan> hasil = model.cari("NETF", null);

        assertEquals(1, hasil.size());
        assertEquals("Netflix", hasil.get(0).getNama());
    }

    @Test
    void cariBerdasarkanKategori() {
        isiDataContoh();

        assertEquals(1, model.cari("", Kategori.GAME).size());
    }

    @Test
    void cariMenggabungkanNamaDanKategori() {
        isiDataContoh();

        assertEquals(0, model.cari("Netflix", Kategori.GAME).size());
        assertEquals(1, model.cari("Netflix", Kategori.STREAMING).size());
    }

    @Test
    void cariTanpaSyaratMengembalikanSemuaData() {
        isiDataContoh();

        assertEquals(5, model.cari(null, null).size());
        assertEquals(5, model.cari("   ", null).size());
    }

    @Test
    void cariTanpaHasilMengembalikanDaftarKosong() {
        isiDataContoh();

        assertTrue(model.cari("tidak ada", null).isEmpty());
    }

    // ---------- Dashboard ----------

    @Test
    void jumlahAktifTidakMenghitungLanggananNonaktif() {
        isiDataContoh();
        model.getDaftar().get(0).setAktif(false);

        assertEquals(4, model.hitungJumlahAktif());
        assertEquals(5, model.getJumlahTotal());
    }

    @Test
    void tagihanBulanIniHanyaMenjumlahkanYangAktifDanJatuhTempoDiBulanAcuan() {
        model.tambah(bulanan("Netflix", Kategori.STREAMING, 120000, LocalDate.of(2026, 12, 10)));
        model.tambah(bulanan("Canva", Kategori.PRODUKTIVITAS, 75000, LocalDate.of(2026, 12, 31)));
        model.tambah(bulanan("Bulan Lalu", Kategori.GAME, 1000, LocalDate.of(2026, 11, 30)));
        model.tambah(bulanan("Tahun Depan", Kategori.GAME, 2000, LocalDate.of(2027, 12, 10)));
        Langganan nonaktif = bulanan("Nonaktif", Kategori.GAME, 4000, LocalDate.of(2026, 12, 5));
        nonaktif.setAktif(false);
        model.tambah(nonaktif);

        assertEquals(195000, model.hitungTagihanBulanIni(ACUAN), TOLERANSI);
    }

    @Test
    void tagihanBulanIniNolJikaTidakAdaData() {
        assertEquals(0, model.hitungTagihanBulanIni(ACUAN), TOLERANSI);
    }

    @Test
    void totalTahunanMenyertakanBulananDikaliDuaBelasDanHanyaYangAktif() {
        isiDataContoh();

        // 249.000 x 12 (bulanan) + 769.000 (tahunan)
        assertEquals(3757000, model.hitungTotalTahunan(), TOLERANSI);

        model.getDaftar().get(1).setAktif(false);
        assertEquals(3257000, model.hitungTotalTahunan(), TOLERANSI);
    }

    // ---------- Ringkasan per kategori ----------

    @Test
    void ringkasanMenjumlahkanBiayaPerBulanDanPerTahun() {
        isiDataContoh();

        RingkasanPengeluaran ringkasan = model.hitungRingkasan();

        assertEquals(249000 + 769000.0 / 12, ringkasan.getTotalBulanan(), TOLERANSI);
        assertEquals(3757000, ringkasan.getTotalTahunan(), TOLERANSI);
        assertEquals(Kategori.values().length, ringkasan.getBaris().size());
    }

    @Test
    void ringkasanMemisahkanPerKategoriDanMengabaikanNonaktif() {
        isiDataContoh();
        model.getDaftar().get(4).setAktif(false);

        RingkasanPengeluaran ringkasan = model.hitungRingkasan();
        RingkasanPengeluaran.BarisKategori game = ringkasan.getBaris().get(Kategori.GAME.ordinal());
        RingkasanPengeluaran.BarisKategori internet = ringkasan.getBaris().get(Kategori.INTERNET.ordinal());

        assertEquals(0, game.getJumlah());
        assertEquals(0, game.getTotalBulanan(), TOLERANSI);
        assertEquals(1, internet.getJumlah());
        assertEquals(500000, internet.getTotalTahunan(), TOLERANSI);
        assertEquals(500000.0 / 12, internet.getTotalBulanan(), TOLERANSI);
    }

    @Test
    void ringkasanKosongJikaTidakAdaData() {
        RingkasanPengeluaran ringkasan = model.hitungRingkasan();

        assertEquals(0, ringkasan.getTotalBulanan(), TOLERANSI);
        assertEquals(0, ringkasan.getTotalTahunan(), TOLERANSI);
    }

    // ---------- Status aktif ----------

    @Test
    void gantiMempertahankanStatusAktifLangganan() {
        Langganan lama = bulanan("Netflix", Kategori.STREAMING, 120000, ACUAN);
        lama.setAktif(false);
        model.tambah(lama);
        Langganan baru = bulanan("Netflix Premium", Kategori.STREAMING, 186000, ACUAN);

        model.ganti(lama, baru);

        assertFalse(baru.isAktif());
    }

    @Test
    void balikStatusAktifMembolakBalikStatus() {
        Langganan l = bulanan("Netflix", Kategori.STREAMING, 120000, ACUAN);
        model.tambah(l);

        model.balikStatusAktif(l);
        assertFalse(l.isAktif());
        model.balikStatusAktif(l);
        assertTrue(l.isAktif());
    }

    @Test
    void balikStatusAktifLanggananYangTidakAdaDitolak() {
        Langganan asing = bulanan("Asing", Kategori.GAME, 1000, ACUAN);
        assertThrows(IllegalArgumentException.class, () -> model.balikStatusAktif(asing));
    }

    // ---------- Simpan dan muat ----------

    @Test
    void dataTetapAdaSetelahDisimpanLaluDimuatOlehModelBaru() throws IOException {
        isiDataContoh();
        model.getDaftar().get(2).setAktif(false);
        model.simpanData();

        SubscribeModel modelBaru = new SubscribeModel(new PenyimpananFile(folder.resolve("data.txt")));
        modelBaru.muatData();

        assertEquals(5, modelBaru.getJumlahTotal());
        assertEquals(4, modelBaru.hitungJumlahAktif());
        assertEquals(2857000, modelBaru.hitungTotalTahunan(), TOLERANSI);
    }
}
