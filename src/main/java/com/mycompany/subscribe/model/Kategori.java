package com.mycompany.subscribe.model;

/**
 * Lima kategori utama langganan digital pada SubScribe.
 */
public enum Kategori {
    /** Layanan streaming dan hiburan, misalnya Netflix atau Spotify. */
    STREAMING("Streaming & Hiburan"),
    /** Layanan internet dan komunikasi, misalnya Wi-Fi, paket data, atau VPN. */
    INTERNET("Internet & Komunikasi"),
    /** Layanan penyimpanan awan, misalnya Google One atau iCloud+. */
    CLOUD("Penyimpanan & Cloud"),
    /** Layanan produktivitas dan edukasi, misalnya Microsoft 365 atau Duolingo. */
    PRODUKTIVITAS("Produktivitas & Edukasi"),
    /** Layanan game dan aplikasi berlangganan lainnya. */
    GAME("Game & Aplikasi");

    private final String label;

    Kategori(String label) {
        this.label = label;
    }

    /**
     * Mengambil teks kategori yang ditampilkan kepada pengguna.
     *
     * @return teks tampilan kategori
     */
    public String getLabel() {
        return label;
    }

    /**
     * Mencari kategori berdasarkan teks tampilannya.
     *
     * @param label teks kategori, misalnya "Game &amp; Aplikasi"
     * @return kategori yang cocok
     * @throws IllegalArgumentException jika label tidak dikenal
     */
    public static Kategori dariLabel(String label) {
        for (Kategori kategori : values()) {
            if (kategori.label.equals(label)) {
                return kategori;
            }
        }
        throw new IllegalArgumentException("Kategori tidak dikenal: " + label);
    }
}
