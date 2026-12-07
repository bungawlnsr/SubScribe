package com.mycompany.subscribe.model;

/**
 * Siklus penagihan sebuah langganan.
 */
public enum Siklus {
    /** Ditagih setiap bulan. */
    BULANAN("Bulanan"),
    /** Ditagih setiap tahun. */
    TAHUNAN("Tahunan");

    private final String label;

    Siklus(String label) {
        this.label = label;
    }

    /**
     * Mengambil teks siklus yang ditampilkan kepada pengguna dan ditulis ke file data.
     *
     * @return teks siklus, yaitu "Bulanan" atau "Tahunan"
     */
    public String getLabel() {
        return label;
    }

    /**
     * Mencari siklus berdasarkan teksnya.
     *
     * @param label teks siklus, yaitu "Bulanan" atau "Tahunan"
     * @return siklus yang cocok
     * @throws IllegalArgumentException jika label tidak dikenal
     */
    public static Siklus dariLabel(String label) {
        for (Siklus siklus : values()) {
            if (siklus.label.equals(label)) {
                return siklus;
            }
        }
        throw new IllegalArgumentException("Siklus tidak dikenal: " + label);
    }
}
