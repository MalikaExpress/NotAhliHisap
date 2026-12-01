package org.example;

import javafx.animation.*;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Main extends Application {

    // Palet Warna Tema Rokok Modern: Hitam Arang, Coklat Filter, Merah Bara, Hijau Aman
    private static final String HITAM_ARANG   = "#121212";
    private static final String HITAM_KARTU   = "#1E1C1A";
    private static final String ABU_GELAP     = "#2C2927";
    private static final String PUTIH_ASAP    = "#F5F5F5";
    private static final String TEKS_REDUP    = "#BDB5B0";
    private static final String COKLAT_FILTER = "#9C6635";
    private static final String COKLAT_GELAP  = "#3E2511";
    private static final String MERAH_BARA    = "#E53935";
    private static final String MERAH_GELAP   = "#5C1414";
    private static final String HIJAU_AMAN    = "#2E7D32";
    private static final String HIJAU_TERANG  = "#43A047";

    // 20 Daftar Pesan Peringatan Kejam untuk Zona Merah
    private static final String[] PESAN_KEJAM = {
        "ah gitu doang g bisa",
        "katanya mau sehat, kok kalah sama lintingan tembakau?",
        "paru-parumu udah minta ampun, masih aja ditambah!",
        "lemah banget! baru segitu aja udah nyerah sama nafsu",
        "duit dibakar, sehat hilang, nyeselnya belakangan!",
        "zona merah woy! mata dipakai buat baca aturan!",
        "janji ke diri sendiri aja dilanggar, gimana janji ke orang lain?",
        "asap terus yang dikejar, napas ngos-ngosan baru tau rasa",
        "ini aplikasi pengurang rokok, bukan absen nambah penyakit!",
        "selamat! kamu baru aja nyicil tiket masuk rumah sakit",
        "kok bangga sih ngelanggar batas sendiri? payah!",
        "batang merah dipencet juga, emang susah dibilangin!",
        "kontrol diri nol besar! rokok sekecil itu aja ngatur hidupmu",
        "besok-besok gak usah pasang target kalau ujungnya dilanggar!",
        "nikmatnya cuma 5 menit, rusaknya bertahun-tahun!",
        "paru-paru hitam makin senang lihat kelakuanmu hari ini",
        "udah dikasih jatah hijau masih serakah ambil yang merah!",
        "ngakunya kuat, tapi nahan satu batang aja gak sanggup",
        "terusin aja sampai napas bunyi ngik-ngik tiap malam!",
        "gagal total! mental tempe kalah sama sebatang rokok"
    };

    private static final Random RANDOM = new Random();

    private Stage primaryStage;
    private int totalBatang = 0;
    private int batasHijau = 0;
    private int rokokTerhisap = 0;
    private int sisaDetik24Jam = 24 * 3600;

    private Timeline timer24Jam;
    private Label labelTimer;
    private Label labelStatusKuota;
    private Label lblAngkaTerhisap;
    private Label lblAngkaSisaHijau;
    private Label lblAngkaTotalTarget;
    private ProgressBar progressBarBahaya;
    private FlowPane gridRokok;
    private Pane lapisanAnimasiKereta;
    private final List<Button> daftarTombolRokok = new ArrayList<>();

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        primaryStage.setTitle("NotAhliHisap - Stop Smoking Tracker");
        primaryStage.setMinWidth(560);
        primaryStage.setMinHeight(680);

        tampilkanSplashScreen();
        primaryStage.show();
    }

    // =========================================================================
    // HALAMAN 1: SPLASH SCREEN
    // =========================================================================
    private void tampilkanSplashScreen() {
        VBox rootSplash = new VBox(22);
        rootSplash.setAlignment(Pos.CENTER);
        rootSplash.setPadding(new Insets(40));
        rootSplash.setStyle(
            "-fx-background-color: radial-gradient(center 50% 50%, radius 75%, " +
            COKLAT_GELAP + " 0%, " + HITAM_ARANG + " 100%);"
        );

        StackPane logoNoSmoking = buatLogoDilarangMerokok();

        Label judulApp = new Label("NotAhliHisap");
        judulApp.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 40));
        judulApp.setTextFill(Color.web(PUTIH_ASAP));
        judulApp.setEffect(new DropShadow(12, Color.BLACK));

        Label subJudul = new Label("🚭 Kendalikan Asapmu, Selamatkan Paru-Parumu");
        subJudul.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 15));
        subJudul.setTextFill(Color.web(TEKS_REDUP));

        ProgressIndicator loading = new ProgressIndicator();
        loading.setMaxSize(34, 34);
        loading.setStyle("-fx-progress-color: " + MERAH_BARA + ";");

        rootSplash.getChildren().addAll(logoNoSmoking, judulApp, subJudul, loading);

        Scene sceneSplash = new Scene(rootSplash, 740, 760);
        primaryStage.setScene(sceneSplash);

        FadeTransition fadeIn = new FadeTransition(Duration.seconds(1.1), rootSplash);
        fadeIn.setFromValue(0.1);
        fadeIn.setToValue(1.0);
        fadeIn.play();

        PauseTransition jeda = new PauseTransition(Duration.seconds(2.5));
        jeda.setOnFinished(e -> tampilkanHalamanUtama());
        jeda.play();
    }

    private StackPane buatLogoDilarangMerokok() {
        StackPane pane = new StackPane();
        pane.setPrefSize(156, 156);

        Circle lingkaranLuar = new Circle(70);
        lingkaranLuar.setFill(Color.web(HITAM_ARANG));
        lingkaranLuar.setStroke(Color.web(MERAH_BARA));
        lingkaranLuar.setStrokeWidth(11);
        lingkaranLuar.setEffect(new DropShadow(24, Color.web(MERAH_BARA, 0.65)));

        HBox batangRokok = new HBox(0);
        batangRokok.setAlignment(Pos.CENTER);

        Rectangle filter = new Rectangle(26, 15, Color.web(COKLAT_FILTER));
        Rectangle kertas = new Rectangle(58, 15, Color.web(PUTIH_ASAP));
        Rectangle bara   = new Rectangle(9, 15, Color.web(MERAH_BARA));
        batangRokok.getChildren().addAll(filter, kertas, bara);

        Line garisCoret = new Line(-48, -48, 48, 48);
        garisCoret.setStroke(Color.web(MERAH_BARA));
        garisCoret.setStrokeWidth(11);

        pane.getChildren().addAll(lingkaranLuar, batangRokok, garisCoret);
        return pane;
    }

    // =========================================================================
    // HALAMAN 2: HALAMAN UTAMA
    // =========================================================================
    private void tampilkanHalamanUtama() {
        StackPane pembungkusLayar = new StackPane();

        BorderPane rootUtama = new BorderPane();
        rootUtama.setStyle("-fx-background-color: " + HITAM_ARANG + ";");

        lapisanAnimasiKereta = new Pane();
        lapisanAnimasiKereta.setMouseTransparent(true);

        // --- HEADER MODERN ---
        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(16, 26, 16, 26));
        header.setStyle(
            "-fx-background-color: linear-gradient(to right, " + HITAM_KARTU + ", " + COKLAT_GELAP + ");" +
            "-fx-border-color: " + COKLAT_FILTER + ";" +
            "-fx-border-width: 0 0 2 0;"
        );
        header.setEffect(new DropShadow(10, Color.rgb(0, 0, 0, 0.5)));

        Label ikonHeader = new Label("🚭");
        ikonHeader.setFont(Font.font(26));

        VBox boxJudul = new VBox(2);
        Label namaBrand = new Label("NotAhliHisap");
        namaBrand.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 22));
        namaBrand.setTextFill(Color.web(PUTIH_ASAP));

        Label tagLine = new Label("Daily Cigarette Limit & Control");
        tagLine.setFont(Font.font("Segoe UI", 11));
        tagLine.setTextFill(Color.web(TEKS_REDUP));
        boxJudul.getChildren().addAll(namaBrand, tagLine);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        labelTimer = new Label("⏳ 24:00:00");
        labelTimer.setFont(Font.font("Consolas", FontWeight.BOLD, 17));
        labelTimer.setTextFill(Color.web(PUTIH_ASAP));
        labelTimer.setStyle(
            "-fx-background-color: " + HITAM_ARANG + ";" +
            "-fx-border-color: " + COKLAT_FILTER + ";" +
            "-fx-border-radius: 10;" +
            "-fx-background-radius: 10;" +
            "-fx-padding: 8 14 8 14;"
        );

        header.getChildren().addAll(ikonHeader, boxJudul, spacer, labelTimer);
        rootUtama.setTop(header);

        VBox kontenTengah = new VBox(16);
        kontenTengah.setPadding(new Insets(20, 24, 20, 24));
        kontenTengah.setAlignment(Pos.TOP_CENTER);

        // --- KARTU INPUT AWAL ---
        VBox kartuInput = new VBox(16);
        kartuInput.setAlignment(Pos.CENTER);
        kartuInput.setPadding(new Insets(28));
        kartuInput.setMaxWidth(540);
        kartuInput.setStyle(
            "-fx-background-color: " + HITAM_KARTU + ";" +
            "-fx-background-radius: 16;" +
            "-fx-border-color: " + COKLAT_FILTER + ";" +
            "-fx-border-radius: 16;" +
            "-fx-border-width: 1.5;"
        );
        kartuInput.setEffect(new DropShadow(16, Color.rgb(0, 0, 0, 0.6)));

        Label ikonInput = new Label("🚬");
        ikonInput.setFont(Font.font(36));

        Label labelTanya = new Label("Berapa batang rokok yang biasanya Anda habiskan dalam 1 hari?");
        labelTanya.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        labelTanya.setTextFill(Color.web(PUTIH_ASAP));
        labelTanya.setTextAlignment(TextAlignment.CENTER);
        labelTanya.setWrapText(true);

        Label labelSubTanya = new Label("Sistem akan membagi kuota menjadi Zona Hijau (toleransi) & Zona Merah (bahaya).");
        labelSubTanya.setFont(Font.font("Segoe UI", 12));
        labelSubTanya.setTextFill(Color.web(TEKS_REDUP));
        labelSubTanya.setTextAlignment(TextAlignment.CENTER);
        labelSubTanya.setWrapText(true);

        HBox barisInput = new HBox(12);
        barisInput.setAlignment(Pos.CENTER);

        TextField fieldJumlah = new TextField();
        fieldJumlah.setPromptText("Contoh: 12");
        fieldJumlah.setPrefWidth(160);
        fieldJumlah.setStyle(
            "-fx-background-color: " + PUTIH_ASAP + ";" +
            "-fx-text-fill: " + HITAM_ARANG + ";" +
            "-fx-font-size: 15px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 10;" +
            "-fx-padding: 10 14 10 14;"
        );

        Button btnMulai = new Button("Mulai Target 🚀");
        btnMulai.setStyle(
            "-fx-background-color: linear-gradient(to right, " + COKLAT_FILTER + ", #B87A40);" +
            "-fx-text-fill: " + PUTIH_ASAP + ";" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 14px;" +
            "-fx-background-radius: 10;" +
            "-fx-padding: 10 20 10 20;" +
            "-fx-cursor: hand;"
        );

        barisInput.getChildren().addAll(fieldJumlah, btnMulai);
        kartuInput.getChildren().addAll(ikonInput, labelTanya, labelSubTanya, barisInput);

        // --- DASHBOARD STATUS & STATISTIK 3 KARTU ---
        VBox panelDashboard = new VBox(12);
        panelDashboard.setAlignment(Pos.CENTER);
        panelDashboard.setPadding(new Insets(16));
        panelDashboard.setMaxWidth(680);
        panelDashboard.setVisible(false);
        panelDashboard.setManaged(false);
        panelDashboard.setStyle(
            "-fx-background-color: " + HITAM_KARTU + ";" +
            "-fx-background-radius: 16;" +
            "-fx-border-color: " + ABU_GELAP + ";" +
            "-fx-border-radius: 16;" +
            "-fx-border-width: 1.5;"
        );
        panelDashboard.setEffect(new DropShadow(14, Color.rgb(0, 0, 0, 0.55)));

        Label teksBerhenti = new Label("🔥 SAATNYA BERHENTI MEROKOK! 🔥");
        teksBerhenti.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 19));
        teksBerhenti.setTextFill(Color.web(PUTIH_ASAP));

        // 3 Kartu Statistik Mini
        HBox barisStatistik = new HBox(12);
        barisStatistik.setAlignment(Pos.CENTER);

        lblAngkaTerhisap = new Label("0");
        lblAngkaSisaHijau = new Label("0");
        lblAngkaTotalTarget = new Label("0");

        VBox statTerhisap = buatKartuStatistik("TERHISAP", lblAngkaTerhisap, MERAH_BARA);
        VBox statSisaHijau = buatKartuStatistik("SISA HIJAU", lblAngkaSisaHijau, HIJAU_TERANG);
        VBox statTotal = buatKartuStatistik("TARGET HARI INI", lblAngkaTotalTarget, COKLAT_FILTER);

        HBox.setHgrow(statTerhisap, Priority.ALWAYS);
        HBox.setHgrow(statSisaHijau, Priority.ALWAYS);
        HBox.setHgrow(statTotal, Priority.ALWAYS);
        barisStatistik.getChildren().addAll(statTerhisap, statSisaHijau, statTotal);

        labelStatusKuota = new Label("Habiskan dulu tombol hijau (jika terpaksa). Tombol merah terkunci!");
        labelStatusKuota.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 13));
        labelStatusKuota.setTextFill(Color.web(TEKS_REDUP));

        progressBarBahaya = new ProgressBar(0.0);
        progressBarBahaya.setPrefWidth(620);
        progressBarBahaya.setPrefHeight(12);
        progressBarBahaya.setStyle("-fx-accent: " + HIJAU_AMAN + ";");

        panelDashboard.getChildren().addAll(teksBerhenti, barisStatistik, progressBarBahaya, labelStatusKuota);

        // --- GRID BATANG ROKOK ---
        gridRokok = new FlowPane();
        gridRokok.setHgap(12);
        gridRokok.setVgap(12);
        gridRokok.setPadding(new Insets(18));
        gridRokok.setAlignment(Pos.CENTER);
        gridRokok.setStyle("-fx-background-color: " + HITAM_KARTU + "; -fx-background-radius: 14;");

        ScrollPane scrollGrid = new ScrollPane(gridRokok);
        scrollGrid.setFitToWidth(true);
        scrollGrid.setVisible(false);
        scrollGrid.setManaged(false);
        scrollGrid.setStyle(
            "-fx-background: " + HITAM_ARANG + ";" +
            "-fx-border-color: " + ABU_GELAP + ";" +
            "-fx-border-radius: 14;" +
            "-fx-background-radius: 14;"
        );
        VBox.setVgrow(scrollGrid, Priority.ALWAYS);

        // --- PANEL TOMBOL AKSI BAWAH ---
        HBox panelBawah = new HBox(12);
        panelBawah.setAlignment(Pos.CENTER);
        panelBawah.setVisible(false);
        panelBawah.setManaged(false);

        Button btnCek24Jam = new Button("⏱️ Cek Hasil 24 Jam");
        btnCek24Jam.setStyle(
            "-fx-background-color: " + PUTIH_ASAP + ";" +
            "-fx-text-fill: " + HITAM_ARANG + ";" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 13px;" +
            "-fx-background-radius: 10;" +
            "-fx-padding: 10 16 10 16;" +
            "-fx-cursor: hand;"
        );
        btnCek24Jam.setOnAction(e -> evaluasiAkhir24Jam());

        Button btnUbahJumlah = new Button("➕ Tambah Target (" + totalBatang + " Btg)");
        btnUbahJumlah.setStyle(
            "-fx-background-color: " + HIJAU_AMAN + ";" +
            "-fx-text-fill: " + PUTIH_ASAP + ";" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 13px;" +
            "-fx-background-radius: 10;" +
            "-fx-padding: 10 16 10 16;" +
            "-fx-cursor: hand;"
        );

        Button btnResetSesi = new Button("🔄 Reset Sesi");
        btnResetSesi.setStyle(
            "-fx-background-color: " + COKLAT_FILTER + ";" +
            "-fx-text-fill: " + PUTIH_ASAP + ";" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 13px;" +
            "-fx-background-radius: 10;" +
            "-fx-padding: 10 16 10 16;" +
            "-fx-cursor: hand;"
        );

        btnResetSesi.setOnAction(e -> {
            if (timer24Jam != null) timer24Jam.stop();
            fieldJumlah.clear();
            kartuInput.setVisible(true);
            kartuInput.setManaged(true);
            panelDashboard.setVisible(false);
            panelDashboard.setManaged(false);
            scrollGrid.setVisible(false);
            scrollGrid.setManaged(false);
            panelBawah.setVisible(false);
            panelBawah.setManaged(false);
            labelTimer.setText("⏳ 24:00:00");
        });

        btnUbahJumlah.setOnAction(e -> tampilkanDialogUbahTarget(btnUbahJumlah));

        panelBawah.getChildren().addAll(btnCek24Jam, btnUbahJumlah, btnResetSesi);

        // AKSI MULAI TARGET
        btnMulai.setOnAction(e -> {
            String teksInput = fieldJumlah.getText().trim();
            try {
                int jumlah = Integer.parseInt(teksInput);
                if (jumlah <= 0 || jumlah > 100) {
                    tampilkanAlertInfo("Input Tidak Valid", "Masukkan angka antara 1 sampai 100 batang.");
                    return;
                }
                kartuInput.setVisible(false);
                kartuInput.setManaged(false);
                btnUbahJumlah.setText("➕ Tambah Target (" + jumlah + " Btg)");

                inisialisasiTargetRokok(jumlah, panelDashboard, scrollGrid, panelBawah);
            } catch (NumberFormatException ex) {
                tampilkanAlertInfo("Format Salah", "Harap masukkan angka bulat saja (contoh: 12).");
            }
        });

        kontenTengah.getChildren().addAll(kartuInput, panelDashboard, scrollGrid, panelBawah);
        rootUtama.setCenter(kontenTengah);

        pembungkusLayar.getChildren().addAll(rootUtama, lapisanAnimasiKereta);

        Scene sceneUtama = new Scene(pembungkusLayar, 740, 760);
        primaryStage.setScene(sceneUtama);
    }

    private VBox buatKartuStatistik(String judul, Label labelAngka, String warnaAksen) {
        VBox box = new VBox(4);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(10, 14, 10, 14));
        box.setStyle(
            "-fx-background-color: " + HITAM_ARANG + ";" +
            "-fx-background-radius: 10;" +
            "-fx-border-color: " + warnaAksen + ";" +
            "-fx-border-radius: 10;" +
            "-fx-border-width: 1.5;"
        );

        labelAngka.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 22));
        labelAngka.setTextFill(Color.web(warnaAksen));

        Label lblJudul = new Label(judul);
        lblJudul.setFont(Font.font("Segoe UI", FontWeight.BOLD, 10));
        lblJudul.setTextFill(Color.web(TEKS_REDUP));

        box.getChildren().addAll(labelAngka, lblJudul);
        return box;
    }

    // =========================================================================
    // DIALOG KUSTOM NAIKKAN TOTAL TARGET (12 JADI 20) - TIDAK BISA DIKURANGI
    // =========================================================================
    private void tampilkanDialogUbahTarget(Button btnUbahJumlah) {
        Dialog<Integer> dialog = new Dialog<>();
        dialog.setTitle("Tambah Total Target Rokok");

        DialogPane pane = dialog.getDialogPane();
        pane.setStyle(
            "-fx-background-color: " + HITAM_KARTU + ";" +
            "-fx-border-color: " + COKLAT_FILTER + ";" +
            "-fx-border-width: 2;"
        );

        VBox isi = new VBox(12);
        isi.setPadding(new Insets(20));
        isi.setAlignment(Pos.CENTER);

        Label judul = new Label("Tambah Total Target Harian");
        judul.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        judul.setTextFill(Color.web(PUTIH_ASAP));

        Label info = new Label(
            "Target saat ini: " + totalBatang + " batang | Sudah terhisap: " + rokokTerhisap + " batang.\n" +
            "Masukkan jumlah total target baru (harus lebih besar dari " + totalBatang + ", misal: 20):"
        );
        info.setFont(Font.font("Segoe UI", 13));
        info.setTextFill(Color.web(TEKS_REDUP));
        info.setTextAlignment(TextAlignment.CENTER);
        info.setWrapText(true);

        TextField inputBaru = new TextField(String.valueOf(totalBatang + 1));
        inputBaru.setMaxWidth(160);
        inputBaru.setAlignment(Pos.CENTER);
        inputBaru.setStyle(
            "-fx-background-color: " + PUTIH_ASAP + ";" +
            "-fx-text-fill: " + HITAM_ARANG + ";" +
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 8;"
        );

        isi.getChildren().addAll(judul, info, inputBaru);
        pane.setContent(isi);

        ButtonType btnSimpan = new ButtonType("Terapkan", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnBatal = new ButtonType("Batal", ButtonBar.ButtonData.CANCEL_CLOSE);
        pane.getButtonTypes().addAll(btnSimpan, btnBatal);

        dialog.setResultConverter(tombol -> {
            if (tombol == btnSimpan) {
                try {
                    return Integer.parseInt(inputBaru.getText().trim());
                } catch (NumberFormatException ex) {
                    return -1;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(targetBaru -> {
            if (targetBaru <= 0 || targetBaru > 100) {
                tampilkanAlertInfo("Input Tidak Valid", "Masukkan angka antara 1 sampai 100 batang.");
                return;
            }
            if (targetBaru <= totalBatang) {
                tampilkanAlertInfo(
                    "Tidak Bisa Dikurangi",
                    "Target hanya bisa ditambah! Masukkan angka lebih besar dari target saat ini (" + totalBatang + " batang)."
                );
                return;
            }
            ubahTotalTargetRokok(targetBaru);
            btnUbahJumlah.setText("➕ Tambah Target (" + targetBaru + " Btg)");
        });
    }

    // =========================================================================
    // EFEK ANIMASI KERETA DENGAN ASAP LEWAT
    // =========================================================================
    private void jalankanAnimasiKeretaAsap(boolean isZonaHijau) {
        HBox keretaBox = new HBox(6);
        keretaBox.setAlignment(Pos.CENTER_LEFT);
        keretaBox.setPadding(new Insets(8, 16, 8, 16));
        keretaBox.setStyle(
            "-fx-background-color: rgba(18, 18, 18, 0.92);" +
            "-fx-background-radius: 22;" +
            "-fx-border-color: " + (isZonaHijau ? HIJAU_TERANG : MERAH_BARA) + ";" +
            "-fx-border-radius: 22;" +
            "-fx-border-width: 2;"
        );
        keretaBox.setEffect(new DropShadow(12, Color.BLACK));

        Label asapEkor = new Label("☁️💨☁️💨");
        asapEkor.setFont(Font.font(22));
        asapEkor.setTextFill(Color.web(PUTIH_ASAP));

        Label gerbong = new Label("🚃🚃");
        gerbong.setFont(Font.font(26));

        Label lokomotif = new Label("🚂💨");
        lokomotif.setFont(Font.font(28));

        Label teksAsap = new Label(isZonaHijau ? " -1 Batang (Zona Toleransi)" : " +1 Racun Zona Merah!");
        teksAsap.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        teksAsap.setTextFill(Color.web(isZonaHijau ? PUTIH_ASAP : MERAH_BARA));

        keretaBox.getChildren().addAll(asapEkor, gerbong, lokomotif, teksAsap);

        double lebarLayar = primaryStage.getWidth() > 0 ? primaryStage.getWidth() : 740;
        keretaBox.setLayoutY(165);
        keretaBox.setTranslateX(-440);

        lapisanAnimasiKereta.getChildren().add(keretaBox);

        TranslateTransition melaju = new TranslateTransition(Duration.seconds(1.85), keretaBox);
        melaju.setFromX(-440);
        melaju.setToX(lebarLayar + 100);
        melaju.setInterpolator(Interpolator.EASE_IN);

        TranslateTransition asapGoyang = new TranslateTransition(Duration.millis(220), asapEkor);
        asapGoyang.setFromY(-3);
        asapGoyang.setToY(3);
        asapGoyang.setAutoReverse(true);
        asapGoyang.setCycleCount(8);

        melaju.setOnFinished(e -> lapisanAnimasiKereta.getChildren().remove(keretaBox));

        melaju.play();
        asapGoyang.play();
    }

    // =========================================================================
    // LOGIKA PEMBAGIAN WARNA & UPDATE TARGET (12 JADI 20)
    // =========================================================================
    private void inisialisasiTargetRokok(int jumlah, VBox panelDashboard, ScrollPane scroll, HBox panelBawah) {
        this.totalBatang = jumlah;
        this.batasHijau = (int) Math.ceil(jumlah / 2.0);
        this.rokokTerhisap = 0;
        this.sisaDetik24Jam = 24 * 3600;

        panelDashboard.setVisible(true);
        panelDashboard.setManaged(true);
        scroll.setVisible(true);
        scroll.setManaged(true);
        panelBawah.setVisible(true);
        panelBawah.setManaged(true);

        bangunUlangGridRokok();
        perbaruiStatusTampilan();
        mulaiTimer24Jam();
    }

    private void ubahTotalTargetRokok(int targetBaru) {
        this.totalBatang = targetBaru;
        this.batasHijau = (int) Math.ceil(this.totalBatang / 2.0);

        bangunUlangGridRokok();
        perbaruiStatusTampilan();
    }

    private void bangunUlangGridRokok() {
        gridRokok.getChildren().clear();
        daftarTombolRokok.clear();

        boolean kuotaHijauSudahHabis = rokokTerhisap >= batasHijau;

        for (int i = 0; i < totalBatang; i++) {
            boolean isZonaHijau = i < batasHijau;
            boolean sudahTerhisap = i < rokokTerhisap;
            Button tombolRokok = buatTombolBatangRokok(i + 1, isZonaHijau, sudahTerhisap, kuotaHijauSudahHabis);

            daftarTombolRokok.add(tombolRokok);
            gridRokok.getChildren().add(tombolRokok);
        }
    }

    private Button buatTombolBatangRokok(int nomor, boolean isZonaHijau, boolean sudahTerhisap, boolean kuotaHijauSudahHabis) {
        HBox visualRokok = new HBox(0);
        visualRokok.setAlignment(Pos.CENTER);

        Rectangle filterMini = new Rectangle(14, 9, Color.web(COKLAT_FILTER));
        filterMini.setArcWidth(3);
        filterMini.setArcHeight(3);

        Rectangle cincinEmas = new Rectangle(2, 9, Color.web("#D4AF37"));

        Rectangle batangMini = new Rectangle(28, 9, Color.web(PUTIH_ASAP));
        batangMini.setArcWidth(2);
        batangMini.setArcHeight(2);

        Rectangle ujungBara = new Rectangle(4, 9, Color.web(isZonaHijau ? "#757575" : "#FF5252"));

        visualRokok.getChildren().addAll(filterMini, cincinEmas, batangMini, ujungBara);

        String teksStatus;
        if (sudahTerhisap) {
            teksStatus = "#" + nomor + " ✅ HABIS";
        } else if (isZonaHijau) {
            teksStatus = "#" + nomor + " 🌿 AMAN";
        } else if (kuotaHijauSudahHabis) {
            teksStatus = "#" + nomor + " 🔥 BAHAYA";
        } else {
            teksStatus = "#" + nomor + " 🔒 KUNCI";
        }

        Label lblNomor = new Label(teksStatus);
        lblNomor.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
        lblNomor.setTextFill(Color.web(PUTIH_ASAP));

        VBox isiTombol = new VBox(6, visualRokok, lblNomor);
        isiTombol.setAlignment(Pos.CENTER);

        Button btn = new Button();
        btn.setGraphic(isiTombol);
        btn.setPrefSize(102, 66);

        String bgGradient = isZonaHijau
            ? "linear-gradient(to bottom, " + HIJAU_TERANG + ", " + HIJAU_AMAN + ")"
            : "linear-gradient(to bottom, " + MERAH_BARA + ", " + MERAH_GELAP + ")";

        String borderWarna = isZonaHijau ? "#81C784" : "#EF9A9A";

        btn.setStyle(
            "-fx-background-color: " + bgGradient + ";" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: " + borderWarna + ";" +
            "-fx-border-radius: 12;" +
            "-fx-border-width: 1.2;" +
            "-fx-cursor: hand;"
        );
        btn.setEffect(new DropShadow(6, Color.rgb(0, 0, 0, 0.4)));

        if (sudahTerhisap) {
            btn.setDisable(true);
            btn.setOpacity(0.28);
        } else if (!isZonaHijau && !kuotaHijauSudahHabis) {
            btn.setDisable(true);
            btn.setOpacity(0.45);
        }

        btn.setOnAction(event -> {
            btn.setDisable(true);
            btn.setOpacity(0.28);
            lblNomor.setText("#" + nomor + " ✅ HABIS");
            rokokTerhisap++;

            jalankanAnimasiKeretaAsap(isZonaHijau);

            ScaleTransition pop = new ScaleTransition(Duration.millis(180), btn);
            pop.setFromX(1.0);
            pop.setFromY(1.0);
            pop.setToX(0.92);
            pop.setToY(0.92);
            pop.play();

            perbaruiStatusTampilan();

            if (rokokTerhisap >= batasHijau) {
                bukaKunciTombolMerah();
            }

            if (!isZonaHijau) {
                tampilkanNotifKejam();
            }
        });

        return btn;
    }

    private void bukaKunciTombolMerah() {
        for (int i = batasHijau; i < daftarTombolRokok.size(); i++) {
            if (i < rokokTerhisap) continue;
            Button btnMerah = daftarTombolRokok.get(i);
            btnMerah.setDisable(false);
            btnMerah.setOpacity(1.0);

            if (btnMerah.getGraphic() instanceof VBox isi && isi.getChildren().get(1) instanceof Label lbl) {
                lbl.setText("#" + (i + 1) + " 🔥 BAHAYA");
            }
        }
    }

    private void perbaruiStatusTampilan() {
        int sisaHijau = Math.max(0, batasHijau - rokokTerhisap);
        double rasio = (double) rokokTerhisap / totalBatang;
        progressBarBahaya.setProgress(rasio);

        lblAngkaTerhisap.setText(String.valueOf(rokokTerhisap));
        lblAngkaSisaHijau.setText(String.valueOf(sisaHijau));
        lblAngkaTotalTarget.setText(String.valueOf(totalBatang));

        if (rokokTerhisap < batasHijau) {
            progressBarBahaya.setStyle("-fx-accent: " + HIJAU_TERANG + ";");
            labelStatusKuota.setTextFill(Color.web(TEKS_REDUP));
            labelStatusKuota.setText(
                "Zona Hijau: " + batasHijau + " batang | Zona Merah: " + (totalBatang - batasHijau) + " batang (Terkunci 🔒)"
            );
        } else if (rokokTerhisap == batasHijau) {
            progressBarBahaya.setStyle("-fx-accent: " + MERAH_BARA + ";");
            labelStatusKuota.setTextFill(Color.web("#FFCDD2"));
            labelStatusKuota.setText(
                "⚠️ Kuota Hijau HABIS! Tombol Merah Terbuka — STOP MEROKOK SEKARANG!"
            );
        } else {
            progressBarBahaya.setStyle("-fx-accent: " + MERAH_BARA + ";");
            labelStatusKuota.setTextFill(Color.web(MERAH_BARA));
            labelStatusKuota.setText(
                "🚨 BAHAYA! Anda sudah melewati batas dan masuk ke ZONA MERAH!"
            );
        }
    }

    // =========================================================================
    // TIMER 24 JAM & NOTIFIKASI IMUT VS KEJAM
    // =========================================================================
    private void mulaiTimer24Jam() {
        if (timer24Jam != null) {
            timer24Jam.stop();
        }
        timer24Jam = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            sisaDetik24Jam--;
            int jam = sisaDetik24Jam / 3600;
            int menit = (sisaDetik24Jam % 3600) / 60;
            int detik = sisaDetik24Jam % 60;
            labelTimer.setText(String.format("⏳ %02d:%02d:%02d", jam, menit, detik));

            if (sisaDetik24Jam <= 0) {
                timer24Jam.stop();
                evaluasiAkhir24Jam();
            }
        }));
        timer24Jam.setCycleCount(Timeline.INDEFINITE);
        timer24Jam.play();
    }

    private void evaluasiAkhir24Jam() {
        if (timer24Jam != null) {
            timer24Jam.stop();
        }
        if (rokokTerhisap < batasHijau) {
            tampilkanNotifImut();
        } else {
            tampilkanNotifKejam();
        }
    }

    private void tampilkanNotifImut() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("NotAhliHisap - Hore!");

        VBox konten = new VBox(14);
        konten.setAlignment(Pos.CENTER);
        konten.setPadding(new Insets(25));
        konten.setStyle(
            "-fx-background-color: " + PUTIH_ASAP + ";" +
            "-fx-border-color: " + HIJAU_AMAN + ";" +
            "-fx-border-width: 4;"
        );

        Label emotImut = new Label("🌸🐼✨");
        emotImut.setFont(Font.font(42));

        Label pesan = new Label("yey asap kurang nih");
        pesan.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 22));
        pesan.setTextFill(Color.web(HIJAU_AMAN));

        Label ket = new Label("Paru-parumu tersenyum! Kamu berhasil menyisakan jatah rokok hijau dalam 24 jam.");
        ket.setWrapText(true);
        ket.setTextAlignment(TextAlignment.CENTER);
        ket.setTextFill(Color.web(HITAM_ARANG));

        konten.getChildren().addAll(emotImut, pesan, ket);
        dialog.getDialogPane().setContent(konten);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.OK);
        dialog.showAndWait();
    }

    private void tampilkanNotifKejam() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("NotAhliHisap - PERINGATAN KERAS!");

        VBox konten = new VBox(14);
        konten.setAlignment(Pos.CENTER);
        konten.setPadding(new Insets(25));
        konten.setMaxWidth(440);
        konten.setStyle(
            "-fx-background-color: " + HITAM_ARANG + ";" +
            "-fx-border-color: " + MERAH_BARA + ";" +
            "-fx-border-width: 4;"
        );

        Label emotKejam = new Label("💀🔥😡");
        emotKejam.setFont(Font.font(44));

        // Ambil kalimat acak dari 20 daftar pesan kejam
        String kalimatAcak = PESAN_KEJAM[RANDOM.nextInt(PESAN_KEJAM.length)];

        Label pesan = new Label(kalimatAcak);
        pesan.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 21));
        pesan.setTextFill(Color.web(MERAH_BARA));
        pesan.setWrapText(true);
        pesan.setTextAlignment(TextAlignment.CENTER);

        Label ket = new Label("Batang ke-" + rokokTerhisap + " dari " + totalBatang + " — Kamu sudah melewati batas pengurangan harian!");
        ket.setWrapText(true);
        ket.setTextAlignment(TextAlignment.CENTER);
        ket.setTextFill(Color.web(PUTIH_ASAP));

        konten.getChildren().addAll(emotKejam, pesan, ket);
        dialog.getDialogPane().setContent(konten);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.OK);
        dialog.showAndWait();
    }

    private void tampilkanAlertInfo(String judul, String isi) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(isi);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
