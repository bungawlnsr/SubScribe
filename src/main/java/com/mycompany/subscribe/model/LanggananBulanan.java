package com.mycompany.subscribe.model;

import java.time.LocalDate;

/**
 * Langganan yang ditagih setiap bulan.
 */
public class LanggananBulanan extends Langganan {

    /**
     * Membuat langganan bulanan.
     *
     * @param nama nama langganan
     * @param kategori kategori langganan
     * @param harga harga per bulan
     * @param tanggalTagihan tanggal tagihan berikutnya
     * @throws IllegalArgumentException jika ada data yang tidak valid
     */
    public LanggananBulanan(String nama, Kategori kategori, double harga, LocalDate tanggalTagihan) {
        super(nama, kategori, harga, tanggalTagihan);
    }

    @Override
    public double hitungBiayaBulanan() {
        return getHarga();
    }

    @Override
    public double hitungBiayaTahunan() {
        return getHarga() * BULAN_PER_TAHUN;
    }

    @Override
    public Siklus getSiklus() {
        return Siklus.BULANAN;
    }
}
