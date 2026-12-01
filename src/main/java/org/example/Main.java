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

public class Main extends Application {

    // Palet Warna Tema Rokok: Putih, Hitam, Merah, Coklat + Hijau Indikator
    private static final String HITAM_ARANG   = "#141414";
    private static final String HITAM_KARTU   = "#1F1D1D";
    private static final String PUTIH_ASAP    = "#F5F5F5";
    private static final String COKLAT_FILTER = "#8B5A2B";
    private static final String COKLAT_GELAP  = "#4A2E16";
    private static final String MERAH_BARA    = "#D32F2F";
    private static final String HIJAU_AMAN    = "#2E7D32";

    private Stage primaryStage;
    private int totalBatang = 0;
    private int batasHijau = 0;
    private int rokokTerhisap = 0;
    private int sisaDetik24Jam = 24 * 3600; // 86.400 detik (24 jam)

    private Timeline timer24Jam;
    private Label labelTimer;
    private Label labelStatusKuota;
    private ProgressBar progressBarBahaya;
    private FlowPane gridRokok;
    private Pane lapisanAnimasiKereta;
    private final List<Button> daftarTombolRokok = new ArrayList<>();

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        primaryStage.setTitle("NotAhliHisap - Stop Smoking Tracker");
        primaryStage.setMinWidth(520);
        primaryStage.setMinHeight(640);

        tampilkanSplashScreen();
        primaryStage.show();
    }

    // =========================================================================
    // HALAMAN 1: SPLASH SCREEN (LOGO DILARANG MEROKOK & NAMA APLIKASI)
    // =========================================================================
    private void tampilkanSplashScreen() {
        VBox rootSplash = new VBox(20);
        rootSplash.setAlignment(Pos.CENTER);
        rootSplash.setPadding(new Insets(40));
        rootSplash.setStyle(
            "-fx-background-color: radial-gradient(center 50% 50%, radius 75%, " +
            COKLAT_GELAP + " 0%, " + HITAM_ARANG + " 100%);"
        );

        StackPane logoNoSmoking = buatLogoDilarangMerokok();

        Label judulApp = new Label("NotAhliHisap");
        judulApp.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 38));
        judulApp.setTextFill(Color.web(PUTIH_ASAP));

        Label subJudul = new Label("🚭 Bebaskan Paru-Parumu dari Asap & Bara");
        subJudul.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 15));
        subJudul.setTextFill(Color.web("#D7CCC8"));

        ProgressIndicator loading = new ProgressIndicator();
        loading.setMaxSize(32, 32);
        loading.setStyle("-fx-progress-color: " + MERAH_BARA + ";");

        rootSplash.getChildren().addAll(logoNoSmoking, judulApp, subJudul, loading);

        Scene sceneSplash = new Scene(rootSplash, 680, 720);
        primaryStage.setScene(sceneSplash);

        FadeTransition fadeIn = new FadeTransition(Duration.seconds(1.2), rootSplash);
        fadeIn.setFromValue(0.2);
        fadeIn.setToValue(1.0);
        fadeIn.play();

        PauseTransition jeda = new PauseTransition(Duration.seconds(2.8));
        jeda.setOnFinished(e -> tampilkanHalamanUtama());
        jeda.play();
    }

    private StackPane buatLogoDilarangMerokok() {
        StackPane pane = new StackPane();
        pane.setPrefSize(150, 150);

        Circle lingkaranLuar = new Circle(68);
        lingkaranLuar.setFill(Color.web(HITAM_ARANG));
        lingkaranLuar.setStroke(Color.web(MERAH_BARA));
        lingkaranLuar.setStrokeWidth(10);
        lingkaranLuar.setEffect(new DropShadow(20, Color.web(MERAH_BARA, 0.6)));

        HBox batangRokok = new HBox(0);
        batangRokok.setAlignment(Pos.CENTER);

        Rectangle filter = new Rectangle(24, 14, Color.web(COKLAT_FILTER));
        Rectangle kertas = new Rectangle(56, 14, Color.web(PUTIH_ASAP));
        Rectangle bara   = new Rectangle(8, 14, Color.web(MERAH_BARA));
        batangRokok.getChildren().addAll(filter, kertas, bara);

        Line garisCoret = new Line(-46, -46, 46, 46);
        garisCoret.setStroke(Color.web(MERAH_BARA));
        garisCoret.setStrokeWidth(10);

        pane.getChildren().addAll(lingkaranLuar, batangRokok, garisCoret);
        return pane;
    }

    // =========================================================================
    // HALAMAN 2: HALAMAN UTAMA (INPUT HILANG OTOMATIS + ANIMASI KERETA ASAP)
    // =========================================================================
    private void tampilkanHalamanUtama() {
        // StackPane membungkus rootUtama agar animasi kereta asap bisa melintas di atas layar
        StackPane pembungkusLayar = new StackPane();

        BorderPane rootUtama = new BorderPane();
        rootUtama.setStyle("-fx-background-color: " + HITAM_ARANG + ";");

        // Lapisan transparan khusus untuk animasi kereta melewati layar (tidak menghalangi klik)
        lapisanAnimasiKereta = new Pane();
        lapisanAnimasiKereta.setMouseTransparent(true);

        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(16, 24, 16, 24));
        header.setStyle(
            "-fx-background-color: " + HITAM_KARTU + ";" +
            "-fx-border-color: " + COKLAT_FILTER + ";" +
            "-fx-border-width: 0 0 2 0;"
        );

        Label ikonHeader = new Label("🚭");
        ikonHeader.setFont(Font.font(24));

        Label namaBrand = new Label("NotAhliHisap");
        namaBrand.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        namaBrand.setTextFill(Color.web(PUTIH_ASAP));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        labelTimer = new Label("⏳ 24:00:00");
        labelTimer.setFont(Font.font("Consolas", FontWeight.BOLD, 16));
        labelTimer.setTextFill(Color.web(PUTIH_ASAP));
        labelTimer.setStyle(
            "-fx-background-color: " + COKLAT_GELAP + ";" +
            "-fx-padding: 6 12 6 12;" +
            "-fx-background-radius: 8;"
        );

        header.getChildren().addAll(ikonHeader, namaBrand, spacer, labelTimer);
        rootUtama.setTop(header);

        VBox kontenTengah = new VBox(16);
        kontenTengah.setPadding(new Insets(20));
        kontenTengah.setAlignment(Pos.TOP_CENTER);

        // --- KARTU INPUT (AKAN HILANG SETELAH TARGET DIPILIH) ---
        VBox kartuInput = new VBox(12);
        kartuInput.setAlignment(Pos.CENTER);
        kartuInput.setPadding(new Insets(18));
        kartuInput.setMaxWidth(620);
        kartuInput.setStyle(
            "-fx-background-color: " + HITAM_KARTU + ";" +
            "-fx-background-radius: 14;" +
            "-fx-border-color: " + COKLAT_FILTER + ";" +
            "-fx-border-radius: 14;" +
            "-fx-border-width: 1.5;"
        );

        Label labelTanya = new Label("Berapa batang rokok yang Anda habiskan dalam 1 hari?");
        labelTanya.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 15));
        labelTanya.setTextFill(Color.web(PUTIH_ASAP));
        labelTanya.setWrapText(true);

        HBox barisInput = new HBox(10);
        barisInput.setAlignment(Pos.CENTER);

        TextField fieldJumlah = new TextField();
        fieldJumlah.setPromptText("Contoh: 12");
        fieldJumlah.setPrefWidth(160);
        fieldJumlah.setStyle(
            "-fx-background-color: " + PUTIH_ASAP + ";" +
            "-fx-text-fill: " + HITAM_ARANG + ";" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 8 12 8 12;"
        );

        Button btnMulai = new Button("Mulai Target 🚬");
        btnMulai.setStyle(
            "-fx-background-color: " + COKLAT_FILTER + ";" +
            "-fx-text-fill: " + PUTIH_ASAP + ";" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 14px;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 8 18 8 18;" +
            "-fx-cursor: hand;"
        );

        barisInput.getChildren().addAll(fieldJumlah, btnMulai);
        kartuInput.getChildren().addAll(labelTanya, barisInput);

        // --- BANNER "SAATNYA BERHENTI MEROKOK!" ---
        VBox bannerBerhenti = new VBox(8);
        bannerBerhenti.setAlignment(Pos.CENTER);
        bannerBerhenti.setPadding(new Insets(14));
        bannerBerhenti.setMaxWidth(640);
        bannerBerhenti.setVisible(false);
        bannerBerhenti.setManaged(false);
        bannerBerhenti.setStyle(
            "-fx-background-color: linear-gradient(to right, " + MERAH_BARA + ", " + COKLAT_GELAP + ");" +
            "-fx-background-radius: 12;"
        );

        Label teksBerhenti = new Label("🔥 SAATNYA BERHENTI MEROKOK! 🔥");
        teksBerhenti.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 20));
        teksBerhenti.setTextFill(Color.web(PUTIH_ASAP));

        labelStatusKuota = new Label("Habiskan dulu tombol hijau (jika terpaksa). Tombol merah terkunci!");
        labelStatusKuota.setFont(Font.font("Segoe UI", 13));
        labelStatusKuota.setTextFill(Color.web(PUTIH_ASAP));

        progressBarBahaya = new ProgressBar(0.0);
        progressBarBahaya.setPrefWidth(480);
        progressBarBahaya.setStyle("-fx-accent: " + HIJAU_AMAN + ";");

        bannerBerhenti.getChildren().addAll(teksBerhenti, labelStatusKuota, progressBarBahaya);

        // --- GRID BARIS & KOLOM BATANG ROKOK ---
        gridRokok = new FlowPane();
        gridRokok.setHgap(12);
        gridRokok.setVgap(12);
        gridRokok.setPadding(new Insets(16));
        gridRokok.setAlignment(Pos.CENTER);
        gridRokok.setStyle("-fx-background-color: " + HITAM_KARTU + "; -fx-background-radius: 12;");

        ScrollPane scrollGrid = new ScrollPane(gridRokok);
        scrollGrid.setFitToWidth(true);
        scrollGrid.setVisible(false);
        scrollGrid.setManaged(false);
        scrollGrid.setStyle(
            "-fx-background: " + HITAM_ARANG + ";" +
            "-fx-border-color: transparent;"
        );
        VBox.setVgrow(scrollGrid, Priority.ALWAYS);

        // --- PANEL BAWAH ---
        HBox panelBawah = new HBox(12);
        panelBawah.setAlignment(Pos.CENTER);
        panelBawah.setVisible(false);
        panelBawah.setManaged(false);

        Button btnCek24Jam = new Button("⏱️ Simulasi Selesai 24 Jam (Cek Hasil)");
        btnCek24Jam.setStyle(
            "-fx-background-color: " + PUTIH_ASAP + ";" +
            "-fx-text-fill: " + HITAM_ARANG + ";" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 8 14 8 14;" +
            "-fx-cursor: hand;"
        );
        btnCek24Jam.setOnAction(e -> evaluasiAkhir24Jam());

        Button btnUbahTarget = new Button("🔄 Reset Target");
        btnUbahTarget.setStyle(
            "-fx-background-color: " + COKLAT_FILTER + ";" +
            "-fx-text-fill: " + PUTIH_ASAP + ";" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 8 14 8 14;" +
            "-fx-cursor: hand;"
        );
        btnUbahTarget.setOnAction(e -> {
            if (timer24Jam != null) timer24Jam.stop();
            fieldJumlah.clear();
            kartuInput.setVisible(true);
            kartuInput.setManaged(true);
            bannerBerhenti.setVisible(false);
            bannerBerhenti.setManaged(false);
            scrollGrid.setVisible(false);
            scrollGrid.setManaged(false);
            panelBawah.setVisible(false);
            panelBawah.setManaged(false);
            labelTimer.setText("⏳ 24:00:00");
        });

        panelBawah.getChildren().addAll(btnCek24Jam, btnUbahTarget);

        // AKSI TOMBOL MULAI TARGET
        btnMulai.setOnAction(e -> {
            String teksInput = fieldJumlah.getText().trim();
            try {
                int jumlah = Integer.parseInt(teksInput);
                if (jumlah <= 0 || jumlah > 100) {
                    tampilkanAlertInfo("Input Tidak Valid", "Masukkan angka antara 1 sampai 100 batang.");
                    return;
                }
                // SEMBUNYIKAN KARTU INPUT SETELAH TARGET DIPILIH
                kartuInput.setVisible(false);
                kartuInput.setManaged(false);

                inisialisasiTargetRokok(jumlah, bannerBerhenti, scrollGrid, panelBawah);
            } catch (NumberFormatException ex) {
                tampilkanAlertInfo("Format Salah", "Harap masukkan angka bulat saja (contoh: 10).");
            }
        });

        kontenTengah.getChildren().addAll(kartuInput, bannerBerhenti, scrollGrid, panelBawah);
        rootUtama.setCenter(kontenTengah);

        pembungkusLayar.getChildren().addAll(rootUtama, lapisanAnimasiKereta);

        Scene sceneUtama = new Scene(pembungkusLayar, 720, 740);
        primaryStage.setScene(sceneUtama);
    }

    // =========================================================================
    // EFEK ANIMASI KERETA DENGAN ASAP LEWAT SETIAP TOMBOL ROKOK DIPENCET
    // =========================================================================
    private void jalankanAnimasiKeretaAsap(boolean isZonaHijau) {
        // Rangkaian Kereta Uap + Kepulan Asap
        HBox keretaBox = new HBox(4);
        keretaBox.setAlignment(Pos.CENTER_LEFT);
        keretaBox.setPadding(new Insets(6, 14, 6, 14));
        keretaBox.setStyle(
            "-fx-background-color: rgba(20, 20, 20, 0.85);" +
            "-fx-background-radius: 20;" +
            "-fx-border-color: " + (isZonaHijau ? COKLAT_FILTER : MERAH_BARA) + ";" +
            "-fx-border-radius: 20;" +
            "-fx-border-width: 1.5;"
        );

        Label asapEkor = new Label("☁️💨☁️💨");
        asapEkor.setFont(Font.font(22));
        asapEkor.setTextFill(Color.web(PUTIH_ASAP));

        Label gerbong = new Label("🚃🚃");
        gerbong.setFont(Font.font(26));

        Label lokomotif = new Label("🚂💨");
        lokomotif.setFont(Font.font(28));

        Label teksAsap = new Label(isZonaHijau ? " -1 Batang (Kuota Berkurang!)" : " +1 Racun Zona Merah!");
        teksAsap.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        teksAsap.setTextFill(Color.web(isZonaHijau ? PUTIH_ASAP : MERAH_BARA));

        keretaBox.getChildren().addAll(asapEkor, gerbong, lokomotif, teksAsap);

        // Posisikan di bagian atas-tengah layar di atas grid
        double lebarLayar = primaryStage.getWidth() > 0 ? primaryStage.getWidth() : 720;
        keretaBox.setLayoutY(148);
        keretaBox.setTranslateX(-420);

        lapisanAnimasiKereta.getChildren().add(keretaBox);

        // Animasi Kereta Melaju dari Kiri ke Kanan Layar
        TranslateTransition melaju = new TranslateTransition(Duration.seconds(1.85), keretaBox);
        melaju.setFromX(-420);
        melaju.setToX(lebarLayar + 100);
        melaju.setInterpolator(Interpolator.EASE_IN);

        // Efek asap mengepul naik-turun ringan selama kereta melintas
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
    // LOGIKA PEMBAGIAN WARNA (HIJAU & MERAH) DAN PENGUNCIAN TOMBOL MERAH
    // =========================================================================
    private void inisialisasiTargetRokok(int jumlah, VBox banner, ScrollPane scroll, HBox panelBawah) {
        this.totalBatang = jumlah;
        this.batasHijau = (int) Math.ceil(jumlah / 2.0);
        this.rokokTerhisap = 0;
        this.sisaDetik24Jam = 24 * 3600;

        banner.setVisible(true);
        banner.setManaged(true);
        scroll.setVisible(true);
        scroll.setManaged(true);
        panelBawah.setVisible(true);
        panelBawah.setManaged(true);

        gridRokok.getChildren().clear();
        daftarTombolRokok.clear();

        for (int i = 0; i < totalBatang; i++) {
            boolean isZonaHijau = i < batasHijau;
            Button tombolRokok = buatTombolBatangRokok(i + 1, isZonaHijau);
            daftarTombolRokok.add(tombolRokok);
            gridRokok.getChildren().add(tombolRokok);
        }

        perbaruiStatusTampilan();
        mulaiTimer24Jam();
    }

    private Button buatTombolBatangRokok(int nomor, boolean isZonaHijau) {
        HBox visualRokok = new HBox(2);
        visualRokok.setAlignment(Pos.CENTER);

        Rectangle filterMini = new Rectangle(12, 8, Color.web(COKLAT_FILTER));
        Rectangle batangMini = new Rectangle(24, 8, Color.web(PUTIH_ASAP));
        visualRokok.getChildren().addAll(filterMini, batangMini);

        Label lblNomor = new Label("#" + nomor + (isZonaHijau ? " 🌿" : " 🔒"));
        lblNomor.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        lblNomor.setTextFill(Color.web(PUTIH_ASAP));

        VBox isiTombol = new VBox(5, visualRokok, lblNomor);
        isiTombol.setAlignment(Pos.CENTER);

        Button btn = new Button();
        btn.setGraphic(isiTombol);
        btn.setPrefSize(92, 62);

        String warnaDasar = isZonaHijau ? HIJAU_AMAN : MERAH_BARA;
        btn.setStyle(
            "-fx-background-color: " + warnaDasar + ";" +
            "-fx-background-radius: 10;" +
            "-fx-border-color: " + PUTIH_ASAP + ";" +
            "-fx-border-radius: 10;" +
            "-fx-border-width: 1;" +
            "-fx-cursor: hand;"
        );

        // Kunci tombol merah selama tombol hijau belum habis
        if (!isZonaHijau) {
            btn.setDisable(true);
            btn.setOpacity(0.45);
        }

        btn.setOnAction(event -> {
            btn.setDisable(true);
            btn.setOpacity(0.30);
            rokokTerhisap++;

            // Jalankan efek kereta dengan asap lewat setiap kali tombol dipencet
            jalankanAnimasiKeretaAsap(isZonaHijau);

            ScaleTransition pop = new ScaleTransition(Duration.millis(180), btn);
            pop.setFromX(1.0);
            pop.setFromY(1.0);
            pop.setToX(0.9);
            pop.setToY(0.9);
            pop.play();

            perbaruiStatusTampilan();

            // Buka kunci tombol merah jika semua tombol hijau sudah habis
            if (isZonaHijau && rokokTerhisap == batasHijau) {
                bukaKunciTombolMerah();
            }

            // Munculkan notif kejam jika user memencet tombol merah
            if (!isZonaHijau) {
                tampilkanNotifKejam();
            }
        });

        return btn;
    }

    private void bukaKunciTombolMerah() {
        for (int i = batasHijau; i < daftarTombolRokok.size(); i++) {
            Button btnMerah = daftarTombolRokok.get(i);
            btnMerah.setDisable(false);
            btnMerah.setOpacity(1.0);

            if (btnMerah.getGraphic() instanceof VBox isi && isi.getChildren().get(1) instanceof Label lbl) {
                lbl.setText("#" + (i + 1) + " 🔥");
            }
        }
    }

    private void perbaruiStatusTampilan() {
        int sisaHijau = Math.max(0, batasHijau - rokokTerhisap);
        double rasio = (double) rokokTerhisap / totalBatang;
        progressBarBahaya.setProgress(rasio);

        if (rokokTerhisap < batasHijau) {
            progressBarBahaya.setStyle("-fx-accent: " + HIJAU_AMAN + ";");
            labelStatusKuota.setText(
                "Terhisap: " + rokokTerhisap + "/" + totalBatang +
                " | Sisa Kuota Hijau: " + sisaHijau + " batang (Tombol Merah Terkunci 🔒)"
            );
        } else if (rokokTerhisap == batasHijau) {
            progressBarBahaya.setStyle("-fx-accent: " + MERAH_BARA + ";");
            labelStatusKuota.setText(
                "⚠️ Kuota Hijau HABIS! Tombol Merah Terbuka — STOP SEKARANG!"
            );
        } else {
            progressBarBahaya.setStyle("-fx-accent: " + MERAH_BARA + ";");
            labelStatusKuota.setText(
                "🚨 BAHAYA! Anda masuk zona MERAH (" + rokokTerhisap + "/" + totalBatang + " batang)"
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
        konten.setStyle(
            "-fx-background-color: " + HITAM_ARANG + ";" +
            "-fx-border-color: " + MERAH_BARA + ";" +
            "-fx-border-width: 4;"
        );

        Label emotKejam = new Label("💀🔥😡");
        emotKejam.setFont(Font.font(44));

        Label pesan = new Label("ah gitu doang g bisa");
        pesan.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 24));
        pesan.setTextFill(Color.web(MERAH_BARA));

        Label ket = new Label("Kamu sudah melewati batas pengurangan harian dan masuk ke zona merah!");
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

    public static void main(String args) {
        launch(args);
    }
}
