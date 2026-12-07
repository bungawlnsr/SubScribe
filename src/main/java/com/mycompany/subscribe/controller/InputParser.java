package com.mycompany.subscribe.controller;

import com.mycompany.subscribe.util.FormatUtil;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Mengubah teks isian form menjadi angka dan tanggal, sekaligus memvalidasi formatnya.
 */
public final class InputParser {

    private static final String PEMISAH_RIBUAN = ".";
    private static final String POLA_ANGKA_BULAT = "\\d+";

    private InputParser() {
    }

    /**
     * Mengubah teks harga menjadi angka. Titik pemisah ribuan diabaikan (54.000 menjadi 54000).
     *
     * @param teks teks harga dari form
     * @return nilai harga
     * @throws IllegalArgumentException jika teks bukan angka bulat tanpa huruf atau simbol lain
     */
    public static double parseHarga(String teks) {
        String bersih = teks.trim().replace(PEMISAH_RIBUAN, "");
        if (!bersih.matches(POLA_ANGKA_BULAT)) {
            throw new IllegalArgumentException("Harga harus berupa angka bulat, contoh: 54000 atau 54.000");
        }
        return Double.parseDouble(bersih);
    }

    /**
     * Mengubah teks tanggal berformat dd-MM-yyyy menjadi {@link LocalDate}.
     *
     * @param teks teks tanggal dari form
     * @return tanggal hasil konversi
     * @throws IllegalArgumentException jika format salah atau tanggal tidak ada di kalender
     */
    public static LocalDate parseTanggal(String teks) {
        try {
            return LocalDate.parse(teks.trim(), FormatUtil.FORMAT_TANGGAL);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Tanggal harus berformat dd-MM-yyyy, contoh: 15-12-2026", ex);
        }
    }
}
