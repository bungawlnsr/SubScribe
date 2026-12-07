package com.mycompany.subscribe.model;

/**
 * Kontrak untuk objek yang dapat mengingatkan tanggal jatuh tempo.
 */
public interface Pengingat {

    /**
     * Menghitung sisa hari dari hari ini sampai jatuh tempo.
     *
     * @return jumlah hari (negatif jika sudah lewat)
     */
    int hitungSisaHari();

    /**
     * Menentukan tingkat peringatan berdasarkan sisa hari.
     *
     * @return warna peringatan
     */
    WarnaPeringatan tentukanWarna();
}
