package com.mycompany.subscribe.model;

import java.time.LocalDate;

/**
 * Pembuat objek {@link Langganan} sesuai siklusnya, agar pemilihan subclass
 * tidak diulang di banyak tempat.
 */
public final class LanggananFactory {

    private LanggananFactory() {
    }

    /**
     * Membuat langganan bulanan atau tahunan sesuai siklus.
     *
     * @param siklus siklus penagihan
     * @param nama nama langganan
     * @param kategori kategori langganan
     * @param harga harga per siklus
     * @param tanggalTagihan tanggal tagihan berikutnya
     * @return objek langganan yang sesuai
     * @throws IllegalArgumentException jika ada data yang tidak valid
     */
    public static Langganan buat(Siklus siklus, String nama, Kategori kategori,
                                 double harga, LocalDate tanggalTagihan) {
        if (siklus == Siklus.TAHUNAN) {
            return new LanggananTahunan(nama, kategori, harga, tanggalTagihan);
        }
        return new LanggananBulanan(nama, kategori, harga, tanggalTagihan);
    }
}
