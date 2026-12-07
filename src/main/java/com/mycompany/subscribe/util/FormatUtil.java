package com.mycompany.subscribe.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Locale;

/**
 * Kumpulan fungsi pemformatan teks yang dipakai bersama oleh View dan Controller.
 */
public final class FormatUtil {

    /** Format tanggal aplikasi (dd-MM-yyyy). Mode STRICT agar tanggal seperti 31-02-2026 ditolak. */
    public static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);

    private static final Locale LOCALE_INDONESIA = Locale.forLanguageTag("id-ID");

    private FormatUtil() {
    }

    /**
     * Mengubah angka menjadi teks rupiah, misalnya "Rp 120.000".
     *
     * @param nilai nominal uang
     * @return teks rupiah dengan pemisah ribuan titik
     */
    public static String formatRupiah(double nilai) {
        return String.format(LOCALE_INDONESIA, "Rp %,.0f", nilai);
    }

    /**
     * Mengubah tanggal menjadi teks berformat dd-MM-yyyy.
     *
     * @param tanggal tanggal yang akan diformat
     * @return teks tanggal
     */
    public static String formatTanggal(LocalDate tanggal) {
        return tanggal.format(FORMAT_TANGGAL);
    }
}
