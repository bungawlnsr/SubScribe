package com.mycompany.subscribe.view;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import javafx.scene.Scene;
import javafx.scene.control.DialogPane;

/**
 * Tema warna dan gaya (CSS) aplikasi. File CSS dibuat sekali sebagai file sementara
 * lalu dipasang ke jendela utama dan ke setiap dialog.
 */
public final class TemaTampilan {

    private static final String CSS = String.join("\n",
            ".root { -fx-font-family: 'Segoe UI', Arial, sans-serif; -fx-font-size: 13px; }",
            ".bg { -fx-background-color: linear-gradient(to bottom, #F3EEFF, #EAF1FF); }",
            ".banner { -fx-background-color: linear-gradient(to right, #5B3FC4, #8A6AE8); -fx-padding: 14 22; }",
            ".banner-title { -fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold; }",
            ".banner-sub { -fx-text-fill: #E4DBFF; }",
            ".stat { -fx-padding: 12 18; -fx-background-radius: 12; -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2B2650; }",
            ".stat-ungu { -fx-background-color: linear-gradient(to right, #EBE4FF, #D8CBFF); }",
            ".stat-pink { -fx-background-color: linear-gradient(to right, #FFE8EF, #FFD0DE); }",
            ".stat-biru { -fx-background-color: linear-gradient(to right, #E5F1FF, #CFE3FF); }",
            ".card { -fx-background-color: white; -fx-background-radius: 14; -fx-border-color: #E4DCF7; -fx-border-radius: 14;",
            "  -fx-effect: dropshadow(gaussian, rgba(100,80,180,0.15), 14, 0, 0, 3); }",
            ".card-title { -fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2B1B6B; }",
            ".input { -fx-background-color: white; -fx-border-color: #D8D2F0; -fx-border-radius: 8; -fx-background-radius: 8; }",
            ".input:focused { -fx-border-color: #7C5CE0; }",
            ".btn { -fx-background-radius: 8; -fx-font-weight: bold; -fx-padding: 8 14; -fx-cursor: hand; }",
            ".btn:hover { -fx-opacity: 0.88; }",
            ".btn-utama { -fx-background-color: linear-gradient(to bottom, #8F6CF0, #6C47D9); -fx-text-fill: white; }",
            ".btn-soft { -fx-background-color: #EDE7FF; -fx-text-fill: #4B2FB5; }",
            ".btn-bahaya { -fx-background-color: #FFD9DE; -fx-text-fill: #C62828; }",
            ".table-view { -fx-background-color: transparent; -fx-padding: 0; }",
            ".table-view .column-header-background { -fx-background-color: #6B4FD0; -fx-background-radius: 8 8 0 0; }",
            ".table-view .column-header { -fx-background-color: transparent; -fx-size: 38px; }",
            ".table-view .column-header .label { -fx-text-fill: white; -fx-font-weight: bold; }",
            ".table-view .filler { -fx-background-color: transparent; }",
            ".table-row-cell { -fx-cell-size: 34px; -fx-border-color: transparent; }",
            ".table-cell { -fx-alignment: CENTER-LEFT; -fx-text-fill: #2B2650; }",
            ".pil-aktif { -fx-background-color: #9BE0A0; -fx-text-fill: #1B5E20; -fx-background-radius: 12; -fx-padding: 2 12; -fx-font-weight: bold; }",
            ".pil-nonaktif { -fx-background-color: #D3CDE6; -fx-text-fill: #5A5490; -fx-background-radius: 12; -fx-padding: 2 12; -fx-font-weight: bold; }",
            ".dialog-pane { -fx-background-color: white; }",
            ".dialog-pane .header-panel { -fx-background-color: #E4D9FB; }",
            ".dialog-pane .header-panel .label { -fx-text-fill: #2B1B6B; -fx-font-size: 18px; -fx-font-weight: bold; }",
            ".dialog-pane .button { -fx-background-color: linear-gradient(to bottom, #8F6CF0, #6C47D9); -fx-text-fill: white;",
            "  -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 6 26; }",
            ".rk-head { -fx-background-color: #E4D9FB; -fx-padding: 8 14; -fx-font-weight: bold; -fx-text-fill: #2B1B6B; }",
            ".rk-cell { -fx-background-color: white; -fx-border-color: transparent transparent #EEE9FA transparent; -fx-padding: 8 14; }",
            ".rk-total { -fx-background-color: #E4D9FB; -fx-background-radius: 10; -fx-padding: 12 16; -fx-font-weight: bold;",
            "  -fx-font-size: 15px; -fx-text-fill: #4B2FB5; -fx-alignment: CENTER; }"
    );

    private static String cssUri;

    private TemaTampilan() {
    }

    /**
     * Memasang tema ke sebuah Scene.
     *
     * @param scene scene yang akan diberi tema
     */
    public static void terapkan(Scene scene) {
        String uri = ambilCssUri();
        if (!uri.isEmpty()) {
            scene.getStylesheets().add(uri);
        }
    }

    /**
     * Memasang tema ke sebuah dialog (Alert).
     *
     * @param panel panel dialog yang akan diberi tema
     */
    public static void terapkan(DialogPane panel) {
        String uri = ambilCssUri();
        if (!uri.isEmpty()) {
            panel.getStylesheets().add(uri);
        }
    }

    private static String ambilCssUri() {
        if (cssUri == null) {
            cssUri = buatFileCss();
        }
        return cssUri;
    }

    private static String buatFileCss() {
        try {
            File file = File.createTempFile("subscribe-style", ".css");
            file.deleteOnExit();
            Files.write(file.toPath(), CSS.getBytes(StandardCharsets.UTF_8));
            return file.toURI().toString();
        } catch (IOException ex) {
            System.err.println("Gagal memuat tema tampilan: " + ex.getMessage());
            return "";
        }
    }
}
