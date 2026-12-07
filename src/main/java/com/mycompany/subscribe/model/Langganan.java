package com.mycompany.subscribe.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Superclass abstrak untuk semua jenis langganan digital.
 * Setiap subclass menentukan sendiri nominal tagihannya (polymorphism).
 */
public abstract class Langganan implements Pengingat {

    /** Sisa hari maksimal (inklusif) yang diberi peringatan merah. */
    public static final int BATAS_HARI_MERAH = 3;
    /** Sisa hari maksimal (inklusif) yang diberi peringatan kuning. */
    public static final int BATAS_HARI_KUNING = 7;
    /** Jumlah bulan dalam satu tahun, dipakai untuk konversi biaya bulanan dan tahunan. */
    protected static final int BULAN_PER_TAHUN = 12;

    private String nama;
    private Kategori kategori;
    private double harga;
    private LocalDate tanggalTagihan;
    private boolean aktif;

    /**
     * Membuat langganan baru dengan status aktif.
     *
     * @param nama nama langganan, tidak boleh kosong
     * @param kategori kategori langganan
     * @param harga harga per siklus, harus positif
     * @param tanggalTagihan tanggal tagihan berikutnya
     * @throws IllegalArgumentException jika ada data yang tidak valid
     */
    public Langganan(String nama, Kategori kategori, double harga, LocalDate tanggalTagihan) {
        setNama(nama);
        setKategori(kategori);
        setHarga(harga);
        setTanggalTagihan(tanggalTagihan);
        this.aktif = true;
    }

    /** @return nama langganan */
    public String getNama() {
        return nama;
    }

    /** @return kategori langganan */
    public Kategori getKategori() {
        return kategori;
    }

    /** @return harga per siklus */
    public double getHarga() {
        return harga;
    }

    /** @return tanggal tagihan berikutnya */
    public LocalDate getTanggalTagihan() {
        return tanggalTagihan;
    }

    /** @return true jika langganan masih aktif dicatat */
    public boolean isAktif() {
        return aktif;
    }

    /**
     * Mengatur nama langganan.
     *
     * @param nama nama langganan, spasi di tepi dibuang
     * @throws IllegalArgumentException jika nama null atau kosong
     */
    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama langganan tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    /**
     * Mengatur kategori langganan.
     *
     * @param kategori kategori baru
     * @throws IllegalArgumentException jika kategori null
     */
    public void setKategori(Kategori kategori) {
        if (kategori == null) {
            throw new IllegalArgumentException("Kategori tidak boleh kosong.");
        }
        this.kategori = kategori;
    }

    /**
     * Mengatur harga per siklus.
     *
     * @param harga harga baru, harus positif dan berupa angka terhingga
     * @throws IllegalArgumentException jika harga nol, negatif, NaN, atau tak terhingga
     */
    public void setHarga(double harga) {
        if (Double.isNaN(harga) || Double.isInfinite(harga) || harga <= 0) {
            throw new IllegalArgumentException("Harga harus berupa angka positif.");
        }
        this.harga = harga;
    }

    /**
     * Mengatur tanggal tagihan berikutnya.
     *
     * @param tanggalTagihan tanggal baru
     * @throws IllegalArgumentException jika tanggal null
     */
    public void setTanggalTagihan(LocalDate tanggalTagihan) {
        if (tanggalTagihan == null) {
            throw new IllegalArgumentException("Tanggal tagihan tidak boleh kosong.");
        }
        this.tanggalTagihan = tanggalTagihan;
    }

    /**
     * Mengaktifkan atau menonaktifkan pencatatan langganan.
     *
     * @param aktif status aktif yang baru
     */
    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    /**
     * Menghitung biaya yang setara untuk satu bulan.
     *
     * @return harga untuk langganan bulanan, atau harga tahunan dibagi 12
     */
    public abstract double hitungBiayaBulanan();

    /**
     * Menghitung biaya yang setara untuk satu tahun.
     *
     * @return harga tahunan, atau harga bulanan dikali 12
     */
    public abstract double hitungBiayaTahunan();

    /**
     * Mengambil siklus penagihan langganan ini.
     *
     * @return siklus penagihan
     */
    public abstract Siklus getSiklus();

    @Override
    public int hitungSisaHari() {
        return hitungSisaHari(LocalDate.now());
    }

    /**
     * Menghitung sisa hari dari tanggal acuan sampai jatuh tempo.
     *
     * @param acuan tanggal pembanding, biasanya hari ini
     * @return jumlah hari (negatif jika sudah lewat)
     */
    public int hitungSisaHari(LocalDate acuan) {
        return (int) ChronoUnit.DAYS.between(acuan, tanggalTagihan);
    }

    @Override
    public WarnaPeringatan tentukanWarna() {
        return tentukanWarna(LocalDate.now());
    }

    /**
     * Menentukan tingkat peringatan terhadap tanggal acuan.
     *
     * @param acuan tanggal pembanding, biasanya hari ini
     * @return MERAH jika sisa hari &lt;= 3, KUNING jika &lt;= 7, selain itu HIJAU
     */
    public WarnaPeringatan tentukanWarna(LocalDate acuan) {
        int sisaHari = hitungSisaHari(acuan);
        if (sisaHari <= BATAS_HARI_MERAH) {
            return WarnaPeringatan.MERAH;
        }
        if (sisaHari <= BATAS_HARI_KUNING) {
            return WarnaPeringatan.KUNING;
        }
        return WarnaPeringatan.HIJAU;
    }
}
