package com.mycompany.subscribe.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Pengujian aturan bisnis pada kelas Langganan dan subclass-nya. */
class LanggananTest {

    private static final LocalDate ACUAN = LocalDate.of(2026, 12, 1);
    private static final double TOLERANSI = 0.001;
    private static final double HARGA_CONTOH = 120000;

    private Langganan buatBulanan(LocalDate tanggal) {
        return new LanggananBulanan("Netflix", Kategori.STREAMING, HARGA_CONTOH, tanggal);
    }

    // ---------- Polymorphism: nominal tagihan ----------

    @Test
    void langgananBulananSetahunDuaBelasKaliHarga() {
        Langganan langganan = buatBulanan(ACUAN);

        assertEquals(HARGA_CONTOH, langganan.hitungBiayaBulanan(), TOLERANSI);
        assertEquals(HARGA_CONTOH * 12, langganan.hitungBiayaTahunan(), TOLERANSI);
        assertEquals(Siklus.BULANAN, langganan.getSiklus());
    }

    @Test
    void langgananTahunanPerBulanSeperDuaBelasHarga() {
        Langganan langganan = new LanggananTahunan("Wi-Fi", Kategori.INTERNET, 500000, ACUAN);

        assertEquals(500000.0 / 12, langganan.hitungBiayaBulanan(), TOLERANSI);
        assertEquals(500000, langganan.hitungBiayaTahunan(), TOLERANSI);
        assertEquals(Siklus.TAHUNAN, langganan.getSiklus());
    }

    @Test
    void langgananBaruSelaluAktif() {
        assertTrue(buatBulanan(ACUAN).isAktif());
    }

    // ---------- Pengingat jatuh tempo (kasus normal dan batas) ----------

    @Test
    void sisaHariDihitungDariTanggalAcuan() {
        assertEquals(5, buatBulanan(ACUAN.plusDays(5)).hitungSisaHari(ACUAN));
        assertEquals(0, buatBulanan(ACUAN).hitungSisaHari(ACUAN));
        assertEquals(-2, buatBulanan(ACUAN.minusDays(2)).hitungSisaHari(ACUAN));
    }

    @Test
    void warnaMerahUntukTigaHariAtauKurangTermasukYangSudahLewat() {
        assertEquals(WarnaPeringatan.MERAH, buatBulanan(ACUAN.plusDays(3)).tentukanWarna(ACUAN));
        assertEquals(WarnaPeringatan.MERAH, buatBulanan(ACUAN).tentukanWarna(ACUAN));
        assertEquals(WarnaPeringatan.MERAH, buatBulanan(ACUAN.minusDays(10)).tentukanWarna(ACUAN));
    }

    @Test
    void warnaKuningUntukEmpatSampaiTujuhHari() {
        assertEquals(WarnaPeringatan.KUNING, buatBulanan(ACUAN.plusDays(4)).tentukanWarna(ACUAN));
        assertEquals(WarnaPeringatan.KUNING, buatBulanan(ACUAN.plusDays(7)).tentukanWarna(ACUAN));
    }

    @Test
    void warnaHijauMulaiDelapanHari() {
        assertEquals(WarnaPeringatan.HIJAU, buatBulanan(ACUAN.plusDays(8)).tentukanWarna(ACUAN));
        assertEquals(WarnaPeringatan.HIJAU, buatBulanan(ACUAN.plusDays(365)).tentukanWarna(ACUAN));
    }

    // ---------- Validasi (exception) ----------

    @Test
    void namaKosongDitolak() {
        assertThrows(IllegalArgumentException.class,
                () -> new LanggananBulanan(null, Kategori.GAME, HARGA_CONTOH, ACUAN));
        assertThrows(IllegalArgumentException.class,
                () -> new LanggananBulanan("", Kategori.GAME, HARGA_CONTOH, ACUAN));
        assertThrows(IllegalArgumentException.class,
                () -> new LanggananBulanan("   ", Kategori.GAME, HARGA_CONTOH, ACUAN));
    }

    @Test
    void namaDipangkasSpasinya() {
        Langganan langganan = new LanggananBulanan("  Spotify  ", Kategori.STREAMING, HARGA_CONTOH, ACUAN);

        assertEquals("Spotify", langganan.getNama());
    }

    @Test
    void hargaNolNegatifNanDanTakTerhinggaDitolak() {
        double[] hargaTidakValid = {0, -1, -54000, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY};
        for (double harga : hargaTidakValid) {
            assertThrows(IllegalArgumentException.class,
                    () -> new LanggananBulanan("Netflix", Kategori.STREAMING, harga, ACUAN),
                    "Harga " + harga + " seharusnya ditolak");
        }
    }

    @Test
    void kategoriDanTanggalNullDitolak() {
        assertThrows(IllegalArgumentException.class,
                () -> new LanggananBulanan("Netflix", null, HARGA_CONTOH, ACUAN));
        assertThrows(IllegalArgumentException.class,
                () -> new LanggananBulanan("Netflix", Kategori.STREAMING, HARGA_CONTOH, null));
    }

    @Test
    void setHargaMenolakNilaiTidakValidTanpaMengubahHargaLama() {
        Langganan langganan = buatBulanan(ACUAN);

        assertThrows(IllegalArgumentException.class, () -> langganan.setHarga(-5));
        assertEquals(HARGA_CONTOH, langganan.getHarga(), TOLERANSI);
    }

    // ---------- Enum pendukung ----------

    @Test
    void kategoriDanSiklusDapatDicariDariLabel() {
        assertEquals(Kategori.GAME, Kategori.dariLabel("Game & Aplikasi"));
        assertEquals(Siklus.TAHUNAN, Siklus.dariLabel("Tahunan"));
        assertThrows(IllegalArgumentException.class, () -> Kategori.dariLabel("Tidak ada"));
        assertThrows(IllegalArgumentException.class, () -> Siklus.dariLabel("Mingguan"));
    }

    @Test
    void factoryMembuatSubclassSesuaiSiklus() {
        Langganan bulanan = LanggananFactory.buat(Siklus.BULANAN, "A", Kategori.GAME, 1000, ACUAN);
        Langganan tahunan = LanggananFactory.buat(Siklus.TAHUNAN, "B", Kategori.GAME, 1000, ACUAN);

        assertTrue(bulanan instanceof LanggananBulanan);
        assertTrue(tahunan instanceof LanggananTahunan);
    }
}
