package com.mycompany.subscribe;

import com.mycompany.subscribe.controller.SubscribeController;
import com.mycompany.subscribe.model.PenyimpananFile;
import com.mycompany.subscribe.model.SubscribeModel;
import com.mycompany.subscribe.view.MainView;
import com.mycompany.subscribe.view.RingkasanView;
import com.mycompany.subscribe.view.TemaTampilan;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Kelas utama SubScribe. Tugasnya hanya merakit Model, View, dan Controller
 * lalu menampilkannya di jendela JavaFX.
 */
public class App extends Application {

    private static final String NAMA_FILE_DATA = "data_langganan.txt";
    private static final String JUDUL_JENDELA = "SubScribe - Pencatatan Langganan Digital";
    private static final double LEBAR_JENDELA = 1250;
    private static final double TINGGI_JENDELA = 620;

    private SubscribeController controller;

    @Override
    public void start(Stage primaryStage) {
        SubscribeModel model = new SubscribeModel(new PenyimpananFile(NAMA_FILE_DATA));
        MainView view = new MainView();
        controller = new SubscribeController(model, view, new RingkasanView());
        controller.mulai();

        Scene scene = new Scene(view.getRoot(), LEBAR_JENDELA, TINGGI_JENDELA);
        TemaTampilan.terapkan(scene);
        primaryStage.setTitle(JUDUL_JENDELA);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    @Override
    public void stop() {
        controller.simpanSaatKeluar();
    }

    /**
     * Titik masuk program.
     *
     * @param args argumen baris perintah (tidak dipakai)
     */
    public static void main(String[] args) {
        launch(args);
    }
}
