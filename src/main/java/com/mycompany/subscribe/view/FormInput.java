package com.mycompany.subscribe.view;

/**
 * Wadah data mentah (teks) yang diisi pengguna pada form. Kelas ini hanya membawa data
 * dari View ke Controller dan tidak melakukan validasi apa pun.
 */
public class FormInput {

    private final String kategori;
    private final String nama;
    private final String harga;
    private final String siklus;
    private final String tanggal;

    /**
     * Membuat wadah data form. Spasi di tepi setiap teks dibuang.
     *
     * @param kategori teks kategori terpilih, kosong jika belum dipilih
     * @param nama teks nama langganan
     * @param harga teks harga
     * @param siklus teks siklus terpilih, kosong jika belum dipilih
     * @param tanggal teks tanggal jatuh tempo
     */
    public FormInput(String kategori, String nama, String harga, String siklus, String tanggal) {
        this.kategori = kategori.trim();
        this.nama = nama.trim();
        this.harga = harga.trim();
        this.siklus = siklus.trim();
        this.tanggal = tanggal.trim();
    }

    /** @return teks kategori */
    public String getKategori() {
        return kategori;
    }

    /** @return teks nama langganan */
    public String getNama() {
        return nama;
    }

    /** @return teks harga */
    public String getHarga() {
        return harga;
    }

    /** @return teks siklus */
    public String getSiklus() {
        return siklus;
    }

    /** @return teks tanggal jatuh tempo */
    public String getTanggal() {
        return tanggal;
    }
}
