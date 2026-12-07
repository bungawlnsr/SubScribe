package com.mycompany.subscribe.model;

import java.time.LocalDate;

/**
 * Langganan yang ditagih setiap tahun.
 */
public class LanggananTahunan extends Langganan {

    /**
     * Membuat langganan tahunan.
     *
     * @param nama nama langganan
     * @param kategori kategori langganan
     * @param harga harga per tahun
     * @param tanggalTagihan tanggal tagihan berikutnya
     * @throws IllegalArgumentException jika ada data yang tidak valid
     */
    public LanggananTahunan(String nama, Kategori kategori, double harga, LocalDate tanggalTagihan) {
        super(nama, kategori, harga, tanggalTagihan);
    }

    @Override
    public double hitungBiayaBulanan() {
        return getHarga() / BULAN_PER_TAHUN;
    }

    @Override
    public double hitungBiayaTahunan() {
        return getHarga();
    }

    @Override
    public Siklus getSiklus() {
        return Siklus.TAHUNAN;
    }
}
