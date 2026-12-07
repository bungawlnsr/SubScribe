package com.mycompany.subscribe.view;

import com.mycompany.subscribe.model.RingkasanPengeluaran;
import com.mycompany.subscribe.model.RingkasanPengeluaran.BarisKategori;
import com.mycompany.subscribe.util.FormatUtil;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Tampilan dialog Ringkasan Pengeluaran. Kelas ini hanya menampilkan angka yang sudah
 * dihitung oleh Model.
 */
public class RingkasanView {

    private static final String[] JUDUL_KOLOM = {"Kategori", "Jumlah", "Pengeluaran/Bulan", "Pengeluaran/Tahun"};
    private static final double JARAK_BLOK = 12;

    /**
     * Menampilkan dialog ringkasan dan menunggu pengguna menutupnya.
     *
     * @param ringkasan hasil perhitungan ringkasan dari Model
     */
    public void tampilkan(RingkasanPengeluaran ringkasan) {
        Alert dialog = new Alert(AlertType.INFORMATION);
        dialog.setTitle("Ringkasan Pengeluaran");
        dialog.setHeaderText("Ringkasan Pengeluaran");
        dialog.getDialogPane().setContent(
                new VBox(JARAK_BLOK, buatTabel(ringkasan), buatLabelTotal(ringkasan)));
        TemaTampilan.terapkan(dialog.getDialogPane());
        dialog.showAndWait();
    }

    private GridPane buatTabel(RingkasanPengeluaran ringkasan) {
        GridPane tabel = new GridPane();
        for (int kolom = 0; kolom < JUDUL_KOLOM.length; kolom++) {
            tabel.add(buatSel(JUDUL_KOLOM[kolom], "rk-head"), kolom, 0);
        }
        int baris = 1;
        for (BarisKategori data : ringkasan.getBaris()) {
            tabel.add(buatSel(data.getKategori().getLabel(), "rk-cell"), 0, baris);
            tabel.add(buatSel(data.getJumlah() + " langganan", "rk-cell"), 1, baris);
            tabel.add(buatSel(FormatUtil.formatRupiah(data.getTotalBulanan()), "rk-cell"), 2, baris);
            tabel.add(buatSel(FormatUtil.formatRupiah(data.getTotalTahunan()), "rk-cell"), 3, baris);
            baris++;
        }
        return tabel;
    }

    private Label buatLabelTotal(RingkasanPengeluaran ringkasan) {
        String teks = "Total per bulan: " + FormatUtil.formatRupiah(ringkasan.getTotalBulanan())
                + "\nTotal per tahun: " + FormatUtil.formatRupiah(ringkasan.getTotalTahunan());
        return buatSel(teks, "rk-total");
    }

    private Label buatSel(String teks, String kelasGaya) {
        Label sel = new Label(teks);
        sel.getStyleClass().add(kelasGaya);
        sel.setMaxWidth(Double.MAX_VALUE);
        sel.setMaxHeight(Double.MAX_VALUE);
        GridPane.setHgrow(sel, Priority.ALWAYS);
        return sel;
    }
}
