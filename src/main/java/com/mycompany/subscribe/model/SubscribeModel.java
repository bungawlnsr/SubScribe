package com.mycompany.subscribe.model;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Model utama SubScribe: menyimpan daftar langganan, menjalankan aturan bisnis,
 * dan mengakses penyimpanan file. Kelas ini tidak mengenal tampilan apa pun.
 */
public class SubscribeModel {

    private final List<Langganan> daftar = new ArrayList<>();
    private final PenyimpananFile penyimpanan;

    /**
     * Membuat model dengan penyimpanan tertentu.
     *
     * @param penyimpanan tempat data disimpan dan dimuat
     */
    public SubscribeModel(PenyimpananFile penyimpanan) {
        this.penyimpanan = penyimpanan;
    }

    /**
     * Memuat data dari penyimpanan dan mengganti isi daftar saat ini.
     *
     * @throws IOException jika file gagal dibaca
     */
    public void muatData() throws IOException {
        daftar.clear();
        daftar.addAll(penyimpanan.muat());
    }

    /**
     * Menyimpan seluruh data ke penyimpanan.
     *
     * @throws IOException jika file gagal ditulis
     */
    public void simpanData() throws IOException {
        penyimpanan.simpan(daftar);
    }

    /** @return daftar langganan yang tidak dapat diubah dari luar */
    public List<Langganan> getDaftar() {
        return Collections.unmodifiableList(daftar);
    }

    /** @return jumlah seluruh langganan tercatat (aktif maupun nonaktif) */
    public int getJumlahTotal() {
        return daftar.size();
    }

    /**
     * Menambahkan langganan baru.
     *
     * @param langganan langganan yang ditambahkan
     * @throws IllegalArgumentException jika langganan null
     */
    public void tambah(Langganan langganan) {
        if (langganan == null) {
            throw new IllegalArgumentException("Langganan tidak boleh null.");
        }
        daftar.add(langganan);
    }

    /**
     * Mengganti sebuah langganan dengan versi barunya pada posisi yang sama.
     * Status aktif/nonaktif langganan lama dipertahankan pada versi baru.
     *
     * @param lama langganan yang sudah ada
     * @param baru langganan pengganti
     * @throws IllegalArgumentException jika langganan lama tidak ditemukan
     */
    public void ganti(Langganan lama, Langganan baru) {
        int indeks = daftar.indexOf(lama);
        if (indeks < 0) {
            throw new IllegalArgumentException("Langganan yang akan diubah tidak ditemukan.");
        }
        baru.setAktif(lama.isAktif());
        daftar.set(indeks, baru);
    }

    /**
     * Membalik status aktif/nonaktif sebuah langganan.
     *
     * @param langganan langganan yang statusnya dibalik
     * @throws IllegalArgumentException jika langganan tidak ditemukan
     */
    public void balikStatusAktif(Langganan langganan) {
        if (!daftar.contains(langganan)) {
            throw new IllegalArgumentException("Langganan yang akan diubah statusnya tidak ditemukan.");
        }
        langganan.setAktif(!langganan.isAktif());
    }

    /**
     * Menghapus sebuah langganan secara permanen.
     *
     * @param langganan langganan yang dihapus
     * @throws IllegalArgumentException jika langganan tidak ditemukan
     */
    public void hapus(Langganan langganan) {
        if (!daftar.remove(langganan)) {
            throw new IllegalArgumentException("Langganan yang akan dihapus tidak ditemukan.");
        }
    }

    /**
     * Mencari langganan berdasarkan nama dan kategori.
     *
     * @param kataKunci bagian nama (tidak peka huruf besar/kecil); null atau kosong berarti semua
     * @param kategori kategori yang dipilih; null berarti semua kategori
     * @return langganan yang memenuhi kedua syarat, sesuai urutan data
     */
    public List<Langganan> cari(String kataKunci, Kategori kategori) {
        String kunci = kataKunci == null ? "" : kataKunci.trim().toLowerCase();
        List<Langganan> hasil = new ArrayList<>();
        for (Langganan langganan : daftar) {
            boolean cocokNama = langganan.getNama().toLowerCase().contains(kunci);
            boolean cocokKategori = kategori == null || langganan.getKategori() == kategori;
            if (cocokNama && cocokKategori) {
                hasil.add(langganan);
            }
        }
        return hasil;
    }

    /** @return jumlah langganan yang berstatus aktif */
    public int hitungJumlahAktif() {
        int jumlah = 0;
        for (Langganan langganan : daftar) {
            if (langganan.isAktif()) {
                jumlah++;
            }
        }
        return jumlah;
    }

    /**
     * Menjumlahkan harga langganan aktif yang jatuh tempo pada bulan dan tahun yang sama dengan acuan.
     *
     * @param acuan tanggal acuan, biasanya hari ini
     * @return total tagihan pada bulan acuan
     */
    public double hitungTagihanBulanIni(LocalDate acuan) {
        double total = 0;
        for (Langganan langganan : daftar) {
            LocalDate jatuhTempo = langganan.getTanggalTagihan();
            boolean bulanSama = jatuhTempo.getMonth() == acuan.getMonth()
                    && jatuhTempo.getYear() == acuan.getYear();
            if (langganan.isAktif() && bulanSama) {
                total += langganan.getHarga();
            }
        }
        return total;
    }

    /** @return estimasi total pengeluaran setahun dari seluruh langganan aktif (bulanan dikali 12 ditambah tahunan) */
    public double hitungTotalTahunan() {
        double total = 0;
        for (Langganan langganan : daftar) {
            if (langganan.isAktif()) {
                total += langganan.hitungBiayaTahunan();
            }
        }
        return total;
    }

    /** @return ringkasan pengeluaran per kategori */
    public RingkasanPengeluaran hitungRingkasan() {
        return new RingkasanPengeluaran(daftar);
    }
}
