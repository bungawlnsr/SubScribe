package com.mycompany.subscribe.controller;

import com.mycompany.subscribe.model.Kategori;
import com.mycompany.subscribe.model.Langganan;
import com.mycompany.subscribe.model.LanggananFactory;
import com.mycompany.subscribe.model.Siklus;
import com.mycompany.subscribe.model.SubscribeModel;
import com.mycompany.subscribe.view.FormInput;
import com.mycompany.subscribe.view.MainView;
import com.mycompany.subscribe.view.RingkasanView;
import java.io.IOException;
import java.time.LocalDate;
import javafx.scene.control.Alert.AlertType;

/**
 * Controller SubScribe: menerima aksi pengguna dari View, memprosesnya lewat Model,
 * lalu menampilkan hasilnya kembali ke View.
 */
public class SubscribeController {

    private static final String JUDUL_INPUT_TIDAK_VALID = "Input Tidak Valid";
    private static final String PESAN_PILIH_DULU = "Pilih dulu langganan di tabel!";

    private final SubscribeModel model;
    private final MainView view;
    private final RingkasanView ringkasanView;

    /**
     * Membuat controller dan menghubungkan seluruh tombol pada View.
     *
     * @param model model data dan aturan bisnis
     * @param view tampilan utama
     * @param ringkasanView tampilan dialog ringkasan
     */
    public SubscribeController(SubscribeModel model, MainView view, RingkasanView ringkasanView) {
        this.model = model;
        this.view = view;
        this.ringkasanView = ringkasanView;
        pasangEvent();
    }

    /** Memuat data tersimpan lalu menampilkannya. Dipanggil sekali saat aplikasi dibuka. */
    public void mulai() {
        try {
            model.muatData();
        } catch (IOException ex) {
            view.tampilkanPesan(AlertType.ERROR, "Gagal Memuat Data", "Data tidak dapat dibaca: " + ex.getMessage());
        }
        segarkan();
    }

    /** Menyimpan data saat aplikasi ditutup. Kegagalan hanya dilaporkan ke stderr. */
    public void simpanSaatKeluar() {
        try {
            model.simpanData();
        } catch (IOException ex) {
            System.err.println("Gagal menyimpan data: " + ex.getMessage());
        }
    }

    private void pasangEvent() {
        view.getBtnTambah().setOnAction(e -> jalankan(this::tambah));
        view.getBtnUbah().setOnAction(e -> jalankan(this::ubah));
        view.getBtnHapus().setOnAction(e -> jalankan(this::hapus));
        view.getBtnToggle().setOnAction(e -> jalankan(this::ubahStatusAktif));
        view.getBtnReset().setOnAction(e -> view.kosongkanForm());
        view.getBtnRingkasan().setOnAction(e -> ringkasanView.tampilkan(model.hitungRingkasan()));
        view.setPenangkapFilter(this::segarkan);
    }

    /** Menjalankan aksi dan menampilkan peringatan jika inputnya tidak valid. */
    private void jalankan(Runnable aksi) {
        try {
            aksi.run();
        } catch (IllegalArgumentException ex) {
            view.tampilkanPesan(AlertType.WARNING, JUDUL_INPUT_TIDAK_VALID, ex.getMessage());
        }
    }

    private void tambah() {
        Langganan baru = bacaLanggananDariForm();
        model.tambah(baru);
        simpanDanSegarkan();
        view.kosongkanForm();
        view.tampilkanPesan(AlertType.INFORMATION, "Berhasil", "Langganan \"" + baru.getNama() + "\" ditambahkan.");
    }

    private void ubah() {
        Langganan lama = ambilTerpilih();
        if (lama == null) {
            return;
        }
        Langganan baru = bacaLanggananDariForm();
        model.ganti(lama, baru);
        simpanDanSegarkan();
        view.tampilkanPesan(AlertType.INFORMATION, "Berhasil", "Data langganan diperbarui.");
    }

    private void hapus() {
        Langganan terpilih = ambilTerpilih();
        if (terpilih == null || !view.tampilkanKonfirmasi("Hapus \"" + terpilih.getNama() + "\"?")) {
            return;
        }
        model.hapus(terpilih);
        simpanDanSegarkan();
        view.kosongkanForm();
    }

    private void ubahStatusAktif() {
        Langganan terpilih = ambilTerpilih();
        if (terpilih == null) {
            return;
        }
        model.balikStatusAktif(terpilih);
        simpanDanSegarkan();
    }

    /** Mengambil langganan terpilih; menampilkan peringatan dan mengembalikan null jika belum ada. */
    private Langganan ambilTerpilih() {
        Langganan terpilih = view.getLanggananTerpilih();
        if (terpilih == null) {
            view.tampilkanPesan(AlertType.WARNING, "Peringatan", PESAN_PILIH_DULU);
        }
        return terpilih;
    }

    private Langganan bacaLanggananDariForm() {
        FormInput input = view.bacaForm();
        pastikanTerisi(input);
        return LanggananFactory.buat(
                Siklus.dariLabel(input.getSiklus()),
                input.getNama(),
                Kategori.dariLabel(input.getKategori()),
                InputParser.parseHarga(input.getHarga()),
                InputParser.parseTanggal(input.getTanggal()));
    }

    private void pastikanTerisi(FormInput input) {
        boolean adaKosong = input.getKategori().isEmpty() || input.getNama().isEmpty()
                || input.getHarga().isEmpty() || input.getSiklus().isEmpty()
                || input.getTanggal().isEmpty();
        if (adaKosong) {
            throw new IllegalArgumentException("Seluruh kolom form wajib diisi!");
        }
    }

    private void simpanDanSegarkan() {
        try {
            model.simpanData();
        } catch (IOException ex) {
            view.tampilkanPesan(AlertType.ERROR, "Gagal Menyimpan", "Data tidak dapat disimpan: " + ex.getMessage());
        }
        segarkan();
    }

    private void segarkan() {
        view.tampilkanDaftar(model.cari(view.getKataKunci(), ambilKategoriFilter()));
        view.tampilkanDashboard(
                model.hitungJumlahAktif(),
                model.getJumlahTotal(),
                model.hitungTagihanBulanIni(LocalDate.now()),
                model.hitungTotalTahunan());
    }

    private Kategori ambilKategoriFilter() {
        String label = view.getFilterKategori();
        if (label == null || MainView.LABEL_SEMUA_KATEGORI.equals(label)) {
            return null;
        }
        return Kategori.dariLabel(label);
    }
}
