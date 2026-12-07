package com.mycompany.subscribe.model;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Menyimpan dan memuat daftar langganan ke/dari file teks.
 * Satu baris mewakili satu langganan dengan kolom dipisah tanda "|":
 * siklus, nama, kategori, harga, tanggal (yyyy-MM-dd), aktif.
 */
public class PenyimpananFile {

    private static final String PEMISAH = "|";
    private static final String REGEX_PEMISAH = "\\|";
    private static final int JUMLAH_KOLOM = 6;
    private static final int KOLOM_SIKLUS = 0;
    private static final int KOLOM_NAMA = 1;
    private static final int KOLOM_KATEGORI = 2;
    private static final int KOLOM_HARGA = 3;
    private static final int KOLOM_TANGGAL = 4;
    private static final int KOLOM_AKTIF = 5;

    private final Path lokasi;

    /**
     * Membuat penyimpanan dengan nama file tertentu.
     *
     * @param namaFile nama atau path file data
     */
    public PenyimpananFile(String namaFile) {
        this(Paths.get(namaFile));
    }

    /**
     * Membuat penyimpanan dengan path tertentu.
     *
     * @param lokasi path file data
     */
    public PenyimpananFile(Path lokasi) {
        this.lokasi = lokasi;
    }

    /**
     * Menulis seluruh langganan ke file (menimpa isi lama).
     *
     * @param daftar langganan yang akan disimpan
     * @throws IOException jika file gagal ditulis
     */
    public void simpan(List<Langganan> daftar) throws IOException {
        List<String> baris = new ArrayList<>();
        for (Langganan langganan : daftar) {
            baris.add(ubahKeBaris(langganan));
        }
        Files.write(lokasi, baris, StandardCharsets.UTF_8);
    }

    /**
     * Membaca seluruh langganan dari file. Baris yang rusak dilewati dan dilaporkan ke stderr.
     *
     * @return daftar langganan; kosong jika file belum ada
     * @throws IOException jika file gagal dibaca
     */
    public List<Langganan> muat() throws IOException {
        List<Langganan> hasil = new ArrayList<>();
        if (!Files.exists(lokasi)) {
            return hasil;
        }
        for (String baris : Files.readAllLines(lokasi, StandardCharsets.UTF_8)) {
            try {
                hasil.add(ubahDariBaris(baris));
            } catch (IllegalArgumentException | DateTimeException ex) {
                System.err.println("Baris data dilewati (" + ex.getMessage() + "): " + baris);
            }
        }
        return hasil;
    }

    private String ubahKeBaris(Langganan langganan) {
        return String.join(PEMISAH,
                langganan.getSiklus().getLabel(),
                langganan.getNama().replace(PEMISAH, " "),
                langganan.getKategori().name(),
                String.valueOf(langganan.getHarga()),
                langganan.getTanggalTagihan().toString(),
                String.valueOf(langganan.isAktif()));
    }

    private Langganan ubahDariBaris(String baris) {
        String[] kolom = baris.split(REGEX_PEMISAH);
        if (kolom.length < JUMLAH_KOLOM) {
            throw new IllegalArgumentException("jumlah kolom kurang");
        }
        Langganan langganan = LanggananFactory.buat(
                Siklus.dariLabel(kolom[KOLOM_SIKLUS]),
                kolom[KOLOM_NAMA],
                Kategori.valueOf(kolom[KOLOM_KATEGORI]),
                Double.parseDouble(kolom[KOLOM_HARGA]),
                LocalDate.parse(kolom[KOLOM_TANGGAL]));
        langganan.setAktif(Boolean.parseBoolean(kolom[KOLOM_AKTIF]));
        return langganan;
    }
}
