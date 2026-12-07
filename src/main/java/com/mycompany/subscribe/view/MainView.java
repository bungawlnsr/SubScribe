package com.mycompany.subscribe.view;

import com.mycompany.subscribe.model.Kategori;
import com.mycompany.subscribe.model.Langganan;
import com.mycompany.subscribe.model.Siklus;
import com.mycompany.subscribe.model.WarnaPeringatan;
import com.mycompany.subscribe.util.FormatUtil;
import java.util.List;
import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Tampilan utama SubScribe: banner, kartu dashboard, form input, dan tabel langganan.
 * Kelas ini hanya menyusun komponen dan menampilkan data; seluruh logika ada di Model dan Controller.
 */
public class MainView {

    /** Pilihan filter yang berarti "tanpa filter kategori". */
    public static final String LABEL_SEMUA_KATEGORI = "Semua kategori";

    private static final String WARNA_NONAKTIF = "#E8E4F0";
    private static final String WARNA_MERAH = "#FAD4DB";
    private static final String WARNA_KUNING = "#FFF3CC";
    private static final String WARNA_HIJAU = "#DDF3DD";
    private static final double[] LEBAR_MINIMAL_KOLOM = {100, 160, 70, 90, 95, 80, 90};
    private static final double JARAK_BLOK = 15;
    private static final double JARAK_KARTU = 18;
    private static final double JARAK_FORM_KOLOM = 10;
    private static final double JARAK_FORM_BARIS = 12;
    private static final double JARAK_TOMBOL = 8;
    private static final double LEBAR_MINIMAL_KARTU_FORM = 350;

    private final ComboBox<String> cbKategori = new ComboBox<>();
    private final TextField txtNama = new TextField();
    private final TextField txtHarga = new TextField();
    private final ComboBox<String> cbSiklus = new ComboBox<>();
    private final TextField txtTanggal = new TextField();
    private final TextField txtCari = new TextField();
    private final ComboBox<String> cbFilter = new ComboBox<>();

    private final Label lblAktif = new Label();
    private final Label lblTagihan = new Label();
    private final Label lblTahunan = new Label();

    private final Button btnTambah = new Button("Tambah");
    private final Button btnUbah = new Button("Ubah");
    private final Button btnHapus = new Button("Hapus");
    private final Button btnToggle = new Button("Aktif / Nonaktif");
    private final Button btnReset = new Button("Reset Form");
    private final Button btnRingkasan = new Button("Ringkasan");

    private final TableView<Langganan> tabel = new TableView<>();
    private final VBox root;
    private boolean sedangMemuatDaftar;

    /** Membuat seluruh komponen tampilan utama. */
    public MainView() {
        siapkanKontrol();
        siapkanTabel();
        root = susunLayout();
        pasangEventTampilan();
    }

    // ========== AKSES UNTUK CONTROLLER ==========

    /** @return layout paling luar yang dipasang ke Scene */
    public VBox getRoot() {
        return root;
    }

    /** @return tombol Tambah */
    public Button getBtnTambah() {
        return btnTambah;
    }

    /** @return tombol Ubah */
    public Button getBtnUbah() {
        return btnUbah;
    }

    /** @return tombol Hapus */
    public Button getBtnHapus() {
        return btnHapus;
    }

    /** @return tombol Aktif/Nonaktif */
    public Button getBtnToggle() {
        return btnToggle;
    }

    /** @return tombol Reset Form */
    public Button getBtnReset() {
        return btnReset;
    }

    /** @return tombol Ringkasan */
    public Button getBtnRingkasan() {
        return btnRingkasan;
    }

    /** @return kata kunci pencarian yang diketik pengguna */
    public String getKataKunci() {
        return txtCari.getText();
    }

    /** @return label kategori pada filter, atau {@link #LABEL_SEMUA_KATEGORI} */
    public String getFilterKategori() {
        return cbFilter.getValue();
    }

    /** @return langganan yang sedang dipilih di tabel, atau null jika tidak ada */
    public Langganan getLanggananTerpilih() {
        return tabel.getSelectionModel().getSelectedItem();
    }

    /**
     * Membaca isi form apa adanya sebagai teks.
     *
     * @return data mentah form
     */
    public FormInput bacaForm() {
        return new FormInput(nilaiAtauKosong(cbKategori), txtNama.getText(), txtHarga.getText(),
                nilaiAtauKosong(cbSiklus), txtTanggal.getText());
    }

    /**
     * Mendaftarkan aksi yang dijalankan saat kata kunci atau filter kategori berubah.
     *
     * @param aksi aksi yang dijalankan
     */
    public void setPenangkapFilter(Runnable aksi) {
        txtCari.textProperty().addListener((obs, lama, baru) -> aksi.run());
        cbFilter.valueProperty().addListener((obs, lama, baru) -> aksi.run());
    }

    // ========== MENAMPILKAN DATA ==========

    /**
     * Menampilkan daftar langganan pada tabel. Pilihan baris dipertahankan jika masih ada.
     *
     * @param daftar langganan yang ditampilkan
     */
    public void tampilkanDaftar(List<Langganan> daftar) {
        Langganan terpilih = getLanggananTerpilih();
        sedangMemuatDaftar = true;
        try {
            tabel.setItems(FXCollections.observableArrayList(daftar));
            if (terpilih != null && daftar.contains(terpilih)) {
                tabel.getSelectionModel().select(terpilih);
            }
            // Objek yang sama bisa berubah isinya (mis. status aktif), jadi sel harus digambar ulang.
            tabel.refresh();
        } finally {
            sedangMemuatDaftar = false;
        }
    }

    /**
     * Menampilkan tiga angka ringkas pada kartu dashboard.
     *
     * @param jumlahAktif jumlah langganan aktif
     * @param jumlahTotal jumlah seluruh langganan
     * @param tagihanBulanIni total tagihan yang jatuh tempo bulan ini
     * @param tagihanTahunan estimasi total pengeluaran setahun dari langganan aktif
     */
    public void tampilkanDashboard(int jumlahAktif, int jumlahTotal,
                                   double tagihanBulanIni, double tagihanTahunan) {
        lblAktif.setText("Langganan aktif: " + jumlahAktif + " dari " + jumlahTotal);
        lblTagihan.setText("Tagihan bulan ini: " + FormatUtil.formatRupiah(tagihanBulanIni));
        lblTahunan.setText("Estimasi setahun: " + FormatUtil.formatRupiah(tagihanTahunan));
    }

    /**
     * Mengisi form dengan data sebuah langganan.
     *
     * @param langganan langganan yang datanya ditampilkan di form
     */
    public void isiForm(Langganan langganan) {
        cbKategori.setValue(langganan.getKategori().getLabel());
        txtNama.setText(langganan.getNama());
        txtHarga.setText(String.valueOf((long) langganan.getHarga()));
        cbSiklus.setValue(langganan.getSiklus().getLabel());
        txtTanggal.setText(FormatUtil.formatTanggal(langganan.getTanggalTagihan()));
    }

    /** Mengosongkan form dan membatalkan pilihan baris di tabel. */
    public void kosongkanForm() {
        tabel.getSelectionModel().clearSelection();
        cbKategori.setValue(null);
        cbSiklus.setValue(null);
        txtNama.clear();
        txtHarga.clear();
        txtTanggal.clear();
    }

    /**
     * Menampilkan dialog pesan.
     *
     * @param tipe jenis dialog (informasi, peringatan, atau error)
     * @param judul judul jendela dialog
     * @param pesan isi pesan
     */
    public void tampilkanPesan(AlertType tipe, String judul, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        TemaTampilan.terapkan(alert.getDialogPane());
        alert.showAndWait();
    }

    /**
     * Menampilkan dialog konfirmasi Ya/Tidak.
     *
     * @param pesan pertanyaan konfirmasi
     * @return true jika pengguna memilih Ya
     */
    public boolean tampilkanKonfirmasi(String pesan) {
        Alert alert = new Alert(AlertType.CONFIRMATION, pesan, ButtonType.YES, ButtonType.NO);
        alert.setTitle("Konfirmasi");
        alert.setHeaderText(null);
        TemaTampilan.terapkan(alert.getDialogPane());
        return alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    // ========== PENYUSUNAN KOMPONEN ==========

    private void siapkanKontrol() {
        isiPilihanCombo();
        aturTeksPetunjuk();
        pasangGayaKontrol();
    }

    private void isiPilihanCombo() {
        for (Kategori kategori : Kategori.values()) {
            cbKategori.getItems().add(kategori.getLabel());
            cbFilter.getItems().add(kategori.getLabel());
        }
        cbFilter.getItems().add(0, LABEL_SEMUA_KATEGORI);
        cbFilter.setValue(LABEL_SEMUA_KATEGORI);
        for (Siklus siklus : Siklus.values()) {
            cbSiklus.getItems().add(siklus.getLabel());
        }
        cbKategori.setMaxWidth(Double.MAX_VALUE);
        cbSiklus.setMaxWidth(Double.MAX_VALUE);
    }

    private void aturTeksPetunjuk() {
        cbKategori.setPromptText("Pilih kategori");
        cbSiklus.setPromptText("Pilih siklus");
        txtNama.setPromptText("Contoh: Netflix");
        txtHarga.setPromptText("Contoh: 54000");
        txtTanggal.setPromptText("Contoh: 15-12-2026");
        txtCari.setPromptText("Cari nama langganan...");
    }

    private void pasangGayaKontrol() {
        for (Control kontrol : new Control[]{cbKategori, txtNama, txtHarga, cbSiklus, txtTanggal, txtCari, cbFilter}) {
            kontrol.getStyleClass().add("input");
        }
        btnTambah.getStyleClass().addAll("btn", "btn-utama");
        btnUbah.getStyleClass().addAll("btn", "btn-soft");
        btnHapus.getStyleClass().addAll("btn", "btn-bahaya");
        btnToggle.getStyleClass().addAll("btn", "btn-soft");
        btnReset.getStyleClass().addAll("btn", "btn-soft");
        btnRingkasan.getStyleClass().addAll("btn", "btn-soft");
        for (Button tombol : new Button[]{btnTambah, btnUbah, btnHapus, btnToggle, btnReset, btnRingkasan}) {
            tombol.setMinWidth(Region.USE_PREF_SIZE);
        }
    }

    private void siapkanTabel() {
        tabel.setPlaceholder(new Label("Belum ada data langganan."));
        tabel.getColumns().add(buatKolom("Langganan", l -> l.getNama()));
        tabel.getColumns().add(buatKolom("Kategori", l -> l.getKategori().getLabel()));
        tabel.getColumns().add(buatKolom("Siklus", l -> l.getSiklus().getLabel()));
        tabel.getColumns().add(buatKolom("Harga", l -> FormatUtil.formatRupiah(l.getHarga())));
        tabel.getColumns().add(buatKolom("Jatuh Tempo", l -> FormatUtil.formatTanggal(l.getTanggalTagihan())));
        tabel.getColumns().add(buatKolom("Sisa Hari", l -> l.isAktif() ? l.hitungSisaHari() + " hari" : "-"));
        tabel.getColumns().add(buatKolomStatus());
        for (int i = 0; i < LEBAR_MINIMAL_KOLOM.length; i++) {
            tabel.getColumns().get(i).setMinWidth(LEBAR_MINIMAL_KOLOM[i]);
        }
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabel.setRowFactory(tv -> new TableRow<Langganan>() {
            @Override
            protected void updateItem(Langganan langganan, boolean kosong) {
                super.updateItem(langganan, kosong);
                setStyle(kosong || langganan == null ? "" : gayaBaris(langganan));
            }
        });
    }

    private TableColumn<Langganan, String> buatKolom(String judul, Function<Langganan, String> isi) {
        TableColumn<Langganan, String> kolom = new TableColumn<>(judul);
        kolom.setCellValueFactory(data -> new SimpleStringProperty(isi.apply(data.getValue())));
        return kolom;
    }

    private TableColumn<Langganan, String> buatKolomStatus() {
        TableColumn<Langganan, String> kolom = buatKolom("Status", l -> l.isAktif() ? "Aktif" : "Nonaktif");
        kolom.setCellFactory(col -> new TableCell<Langganan, String>() {
            @Override
            protected void updateItem(String teks, boolean kosong) {
                super.updateItem(teks, kosong);
                setText(null);
                if (kosong || teks == null) {
                    setGraphic(null);
                } else {
                    Label pil = new Label(teks);
                    pil.getStyleClass().add("Aktif".equals(teks) ? "pil-aktif" : "pil-nonaktif");
                    setGraphic(pil);
                }
            }
        });
        return kolom;
    }

    private String gayaBaris(Langganan langganan) {
        String warna = pilihWarnaBaris(langganan);
        return "-fx-control-inner-background: " + warna + "; -fx-control-inner-background-alt: " + warna + ";";
    }

    private String pilihWarnaBaris(Langganan langganan) {
        if (!langganan.isAktif()) {
            return WARNA_NONAKTIF;
        }
        WarnaPeringatan peringatan = langganan.tentukanWarna();
        if (peringatan == WarnaPeringatan.MERAH) {
            return WARNA_MERAH;
        }
        return peringatan == WarnaPeringatan.KUNING ? WARNA_KUNING : WARNA_HIJAU;
    }

    private VBox susunLayout() {
        VBox konten = new VBox(JARAK_BLOK, buatDashboard(), buatIsi());
        konten.setPadding(new Insets(18, 22, 22, 22));
        konten.getStyleClass().add("bg");
        VBox.setVgrow(konten, Priority.ALWAYS);
        return new VBox(buatBanner(), konten);
    }

    private VBox buatBanner() {
        Label judul = new Label("SubScribe");
        judul.getStyleClass().add("banner-title");
        Label subJudul = new Label("Pencatatan, pengingat jatuh tempo, dan analisis langganan digital");
        subJudul.getStyleClass().add("banner-sub");
        VBox banner = new VBox(2, judul, subJudul);
        banner.getStyleClass().add("banner");
        return banner;
    }

    private HBox buatDashboard() {
        lblAktif.getStyleClass().addAll("stat", "stat-ungu");
        lblTagihan.getStyleClass().addAll("stat", "stat-pink");
        lblTahunan.getStyleClass().addAll("stat", "stat-biru");
        for (Label kartu : new Label[]{lblAktif, lblTagihan, lblTahunan}) {
            kartu.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(kartu, Priority.ALWAYS);
        }
        return new HBox(JARAK_BLOK, lblAktif, lblTagihan, lblTahunan);
    }

    private HBox buatIsi() {
        HBox isi = new HBox(JARAK_KARTU, buatKartuForm(), buatKartuTabel());
        VBox.setVgrow(isi, Priority.ALWAYS);
        return isi;
    }

    private VBox buatKartuForm() {
        GridPane grid = new GridPane();
        grid.setHgap(JARAK_FORM_KOLOM);
        grid.setVgap(JARAK_FORM_BARIS);
        grid.add(new Label("Kategori:"), 0, 0);
        grid.add(cbKategori, 1, 0);
        grid.add(new Label("Nama Langganan:"), 0, 1);
        grid.add(txtNama, 1, 1);
        grid.add(new Label("Harga (Rp):"), 0, 2);
        grid.add(txtHarga, 1, 2);
        grid.add(new Label("Siklus Tagihan:"), 0, 3);
        grid.add(cbSiklus, 1, 3);
        grid.add(new Label("Jatuh Tempo:"), 0, 4);
        grid.add(txtTanggal, 1, 4);
        grid.add(new HBox(JARAK_TOMBOL, btnTambah, btnUbah, btnHapus), 0, 5, 2, 1);
        grid.add(new HBox(JARAK_TOMBOL, btnToggle, btnReset, btnRingkasan), 0, 6, 2, 1);

        Label judul = new Label("＋  Tambah / Kelola Langganan");
        judul.getStyleClass().add("card-title");
        VBox kartu = new VBox(14, judul, grid);
        kartu.getStyleClass().add("card");
        kartu.setPadding(new Insets(16));
        kartu.setMinWidth(LEBAR_MINIMAL_KARTU_FORM);
        return kartu;
    }

    private VBox buatKartuTabel() {
        HBox pencarian = new HBox(JARAK_FORM_KOLOM, txtCari, cbFilter);
        HBox.setHgrow(txtCari, Priority.ALWAYS);
        VBox kartu = new VBox(JARAK_FORM_KOLOM, pencarian, tabel);
        kartu.getStyleClass().add("card");
        kartu.setPadding(new Insets(16));
        VBox.setVgrow(tabel, Priority.ALWAYS);
        HBox.setHgrow(kartu, Priority.ALWAYS);
        return kartu;
    }

    private void pasangEventTampilan() {
        // Klik baris tabel -> isi form (perilaku murni tampilan)
        tabel.getSelectionModel().selectedItemProperty().addListener((obs, lama, baru) -> {
            if (baru != null && !sedangMemuatDaftar) {
                isiForm(baru);
            }
        });
    }

    private String nilaiAtauKosong(ComboBox<String> comboBox) {
        return comboBox.getValue() == null ? "" : comboBox.getValue();
    }
}
