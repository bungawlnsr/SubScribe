package com.mycompany.subscribe.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Ringkasan pengeluaran per kategori dari langganan yang aktif.
 * Setiap langganan dihitung dalam dua satuan yang setara: biaya per bulan dan biaya per tahun.
 */
public class RingkasanPengeluaran {

    /** Satu baris ringkasan untuk satu kategori. */
    public static class BarisKategori {
        private final Kategori kategori;
        private int jumlah;
        private double totalBulanan;
        private double totalTahunan;

        private BarisKategori(Kategori kategori) {
            this.kategori = kategori;
        }

        /** @return kategori baris ini */
        public Kategori getKategori() {
            return kategori;
        }

        /** @return jumlah langganan aktif pada kategori ini */
        public int getJumlah() {
            return jumlah;
        }

        /** @return total biaya per bulan pada kategori ini */
        public double getTotalBulanan() {
            return totalBulanan;
        }

        /** @return total biaya per tahun pada kategori ini */
        public double getTotalTahunan() {
            return totalTahunan;
        }
    }

    private final List<BarisKategori> baris = new ArrayList<>();
    private double totalBulanan;
    private double totalTahunan;

    /**
     * Menghitung ringkasan dari daftar langganan. Langganan nonaktif diabaikan.
     *
     * @param daftar seluruh langganan yang tercatat
     */
    public RingkasanPengeluaran(List<Langganan> daftar) {
        for (Kategori kategori : Kategori.values()) {
            baris.add(new BarisKategori(kategori));
        }
        for (Langganan langganan : daftar) {
            if (langganan.isAktif()) {
                tambahkan(langganan);
            }
        }
    }

    private void tambahkan(Langganan langganan) {
        // Urutan baris sama dengan urutan Kategori.values(), jadi ordinal() dipakai sebagai indeks.
        BarisKategori barisKategori = baris.get(langganan.getKategori().ordinal());
        barisKategori.jumlah++;
        barisKategori.totalBulanan += langganan.hitungBiayaBulanan();
        barisKategori.totalTahunan += langganan.hitungBiayaTahunan();
        totalBulanan += langganan.hitungBiayaBulanan();
        totalTahunan += langganan.hitungBiayaTahunan();
    }

    /** @return baris ringkasan, satu untuk tiap kategori */
    public List<BarisKategori> getBaris() {
        return Collections.unmodifiableList(baris);
    }

    /** @return total biaya per bulan seluruh langganan aktif */
    public double getTotalBulanan() {
        return totalBulanan;
    }

    /** @return total biaya per tahun seluruh langganan aktif */
    public double getTotalTahunan() {
        return totalTahunan;
    }

}
