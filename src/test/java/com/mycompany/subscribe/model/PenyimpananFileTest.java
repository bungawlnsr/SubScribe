package com.mycompany.subscribe.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Pengujian penyimpanan data ke file teks. */
class PenyimpananFileTest {

    private static final LocalDate TANGGAL = LocalDate.of(2026, 12, 10);
    private static final double TOLERANSI = 0.001;

    @TempDir
    Path folder;

    @Test
    void muatFileYangBelumAdaMengembalikanDaftarKosong() throws IOException {
        PenyimpananFile penyimpanan = new PenyimpananFile(folder.resolve("belum-ada.txt"));

        assertTrue(penyimpanan.muat().isEmpty());
    }

    @Test
    void simpanLaluMuatMengembalikanDataYangSama() throws IOException {
        PenyimpananFile penyimpanan = new PenyimpananFile(folder.resolve("data.txt"));
        Langganan netflix = new LanggananBulanan("Netflix", Kategori.STREAMING, 120000, TANGGAL);
        Langganan wifi = new LanggananTahunan("Wi-Fi", Kategori.INTERNET, 500000, TANGGAL.plusYears(1));
        wifi.setAktif(false);

        penyimpanan.simpan(Arrays.asList(netflix, wifi));
        List<Langganan> hasil = penyimpanan.muat();

        assertEquals(2, hasil.size());
        assertEquals("Netflix", hasil.get(0).getNama());
        assertEquals(Siklus.BULANAN, hasil.get(0).getSiklus());
        assertEquals(120000, hasil.get(0).getHarga(), TOLERANSI);
        assertTrue(hasil.get(0).isAktif());
        assertEquals(Siklus.TAHUNAN, hasil.get(1).getSiklus());
        assertEquals(TANGGAL.plusYears(1), hasil.get(1).getTanggalTagihan());
        assertFalse(hasil.get(1).isAktif());
    }

    @Test
    void simpanDaftarKosongMenghasilkanFileKosong() throws IOException {
        PenyimpananFile penyimpanan = new PenyimpananFile(folder.resolve("kosong.txt"));

        penyimpanan.simpan(Collections.<Langganan>emptyList());

        assertTrue(penyimpanan.muat().isEmpty());
    }

    @Test
    void tandaPemisahPadaNamaDiganti() throws IOException {
        PenyimpananFile penyimpanan = new PenyimpananFile(folder.resolve("data.txt"));
        Langganan aneh = new LanggananBulanan("A|B", Kategori.GAME, 1000, TANGGAL);

        penyimpanan.simpan(Collections.singletonList(aneh));

        assertEquals("A B", penyimpanan.muat().get(0).getNama());
    }

    @Test
    void barisRusakDilewatiTanpaMembatalkanBarisYangBenar() throws IOException {
        Path file = folder.resolve("rusak.txt");
        List<String> isi = Arrays.asList(
                "baris ngawur",
                "Bulanan|Netflix|STREAMING|120000.0|2026-12-10|true",
                "Bulanan|X|KATEGORI_TIDAK_ADA|1000.0|2026-12-10|true",
                "Bulanan|Y|GAME|-5.0|2026-12-10|true",
                "Bulanan|Z|GAME|abc|2026-12-10|true",
                "Bulanan|W|GAME|1000.0|31-12-2026|true");
        Files.write(file, isi, StandardCharsets.UTF_8);

        List<Langganan> hasil = new PenyimpananFile(file).muat();

        assertEquals(1, hasil.size());
        assertEquals("Netflix", hasil.get(0).getNama());
    }
}
