package com.mycompany.subscribe.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Pengujian pengubahan teks form menjadi angka dan tanggal. */
class InputParserTest {

    private static final double TOLERANSI = 0.001;

    @Test
    void hargaDenganAtauTanpaPemisahRibuanDiterima() {
        assertEquals(54000, InputParser.parseHarga("54000"), TOLERANSI);
        assertEquals(54000, InputParser.parseHarga("54.000"), TOLERANSI);
        assertEquals(1250000, InputParser.parseHarga("1.250.000"), TOLERANSI);
    }

    @Test
    void spasiDiTepiHargaDiabaikan() {
        assertEquals(120000, InputParser.parseHarga("  120000  "), TOLERANSI);
    }

    @Test
    void hargaNolDiterimaParserTetapDitolakModel() {
        assertEquals(0, InputParser.parseHarga("0"), TOLERANSI);
    }

    @Test
    void hargaBukanAngkaBulatDitolak() {
        String[] hargaSalah = {"abc", "", "   ", "-5000", "12,5", "54000f", "54000d", "NaN", "Infinity", "1e5", "Rp54000"};
        for (String teks : hargaSalah) {
            assertThrows(IllegalArgumentException.class, () -> InputParser.parseHarga(teks),
                    "Harga \"" + teks + "\" seharusnya ditolak");
        }
    }

    @Test
    void tanggalBerformatBenarDiterima() {
        assertEquals(LocalDate.of(2026, 12, 15), InputParser.parseTanggal("15-12-2026"));
        assertEquals(LocalDate.of(2028, 2, 29), InputParser.parseTanggal("29-02-2028"));
        assertEquals(LocalDate.of(2026, 1, 5), InputParser.parseTanggal("  05-01-2026 "));
    }

    @Test
    void tanggalDenganFormatSalahDitolak() {
        String[] tanggalSalah = {"2026-12-15", "15/12/2026", "15-12-26", "5-1-2026", "abc", ""};
        for (String teks : tanggalSalah) {
            assertThrows(IllegalArgumentException.class, () -> InputParser.parseTanggal(teks),
                    "Tanggal \"" + teks + "\" seharusnya ditolak");
        }
    }

    @Test
    void tanggalYangTidakAdaDiKalenderDitolakBukanDibulatkan() {
        assertThrows(IllegalArgumentException.class, () -> InputParser.parseTanggal("31-02-2026"));
        assertThrows(IllegalArgumentException.class, () -> InputParser.parseTanggal("29-02-2027"));
        assertThrows(IllegalArgumentException.class, () -> InputParser.parseTanggal("32-01-2026"));
        assertThrows(IllegalArgumentException.class, () -> InputParser.parseTanggal("10-13-2026"));
    }
}
