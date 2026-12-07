package com.mycompany.subscribe.model;

/**
 * Tingkat peringatan jatuh tempo sebuah langganan.
 */
public enum WarnaPeringatan {
    /** Jatuh tempo sangat dekat atau sudah lewat. */
    MERAH,
    /** Jatuh tempo dalam waktu dekat. */
    KUNING,
    /** Masih aman. */
    HIJAU
}
