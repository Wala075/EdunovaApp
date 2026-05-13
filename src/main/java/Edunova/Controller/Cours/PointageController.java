package Edunova.Controller.Cours;
import Edunova.Utils.Cours.QRCodeUtil;
import Edunova.Http.AttendanceHttpServer;
import Edunova.Config.AppConfig;
import Edunova.Services.Cours.*;
import Edunova.Entities.*;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.time.LocalDateTime;

public class PointageController {
    @FXML
    private Label lblTitre;
    @FXML private Label lblSousTitre;
    @FXML private ImageView imgQR;
    @FXML private Label lblUrl;
    @FXML private Label lblTimer;
    @FXML private ListView<String> lstPointages;
    @FXML private Button btnRegenerer;
    @FXML private Button btnFermer;

    private final AttendanceTokenService tokenService = new AttendanceTokenService();
    private AttendanceToken currentToken;

    private Integer seanceId;
    private Integer liveSessionId;
    private String  contexteLabel;

    private Timeline countdown;

    /** Appelée par le contrôleur appelant (Seance ou LiveSession). */
    public void initForSeance(int seanceId, String label) {
        this.seanceId      = seanceId;
        this.liveSessionId = null;
        this.contexteLabel = label;
        lblTitre.setText("Pointage — " + label);
        lblSousTitre.setText("Demandez aux étudiants de scanner ce QR Code avec leur téléphone.");
        regenererToken();
        registerHttpCallback();
    }

    public void initForLiveSession(int liveSessionId, String label) {
        this.seanceId      = null;
        this.liveSessionId = liveSessionId;
        this.contexteLabel = label;
        lblTitre.setText("Pointage Live — " + label);
        lblSousTitre.setText("Demandez aux étudiants de scanner ce QR Code avec leur téléphone.");
        regenererToken();
        registerHttpCallback();
    }

    @FXML
    public void regenererToken() {
        try {
            currentToken = (seanceId != null)
                    ? tokenService.generateForSeance(seanceId)
                    : tokenService.generateForLiveSession(liveSessionId);

            // Utilise l'URL publique ngrok si configurée, sinon l'IP locale
            String baseUrl = AppConfig.get("attendance.public.url", "").trim();
            if (baseUrl.isEmpty()) {
                int port = AttendanceHttpServer.getInstance().getActualPort();
                baseUrl = "http://" + AppConfig.getLocalIp() + ":" + port;
            }
            String url = baseUrl + "/attend?token=" + currentToken.getToken();

            imgQR.setImage(QRCodeUtil.generateFxImage(url, 320));
            lblUrl.setText(url);

            startCountdown();
        } catch (Exception e) {
            e.printStackTrace();
            lblSousTitre.setText("❌ Erreur génération du QR : " + e.getMessage());
        }
    }

    private void startCountdown() {
        if (countdown != null) countdown.stop();
        countdown = new Timeline(new KeyFrame(Duration.seconds(1), evt -> updateTimer()));
        countdown.setCycleCount(Timeline.INDEFINITE);
        countdown.play();
        updateTimer();
    }

    private void updateTimer() {
        if (currentToken == null) return;
        long secs = java.time.Duration.between(LocalDateTime.now(), currentToken.getExpires_at())
                .getSeconds();
        if (secs <= 0) {
            lblTimer.setText("⏰ Expiré — cliquez sur Nouveau QR");
            lblTimer.setStyle("-fx-font-size: 16; -fx-font-weight: bold; -fx-text-fill: #dc2626;");
            countdown.stop();
            return;
        }
        long mm = secs / 60, ss = secs % 60;
        lblTimer.setText(String.format("Expire dans %02d:%02d", mm, ss));
    }

    private void registerHttpCallback() {
        AttendanceHttpServer.getInstance().setOnPresenceMarked(msg ->
                Platform.runLater(() -> {
                    String horodatage = java.time.LocalTime.now()
                            .format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"));
                    lstPointages.getItems().add(0, "[" + horodatage + "] " + msg);
                })
        );
    }

    @FXML
    public void fermer() {
        if (countdown != null) countdown.stop();
        AttendanceHttpServer.getInstance().setOnPresenceMarked(null);
        Stage stage = (Stage) btnFermer.getScene().getWindow();
        stage.close();
    }
}
