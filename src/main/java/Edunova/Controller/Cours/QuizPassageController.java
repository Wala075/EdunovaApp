package Edunova.Controller.Cours;
import Edunova.Services.Cours.*;
import Edunova.Entities.*;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.HashMap;
import java.util.Map;

public class QuizPassageController {
    @FXML
    private Label lblTitre;
    @FXML private Label       lblSousTitre;
    @FXML private Label       lblTimer;
    @FXML private ProgressBar progress;
    @FXML private Label       lblQuestionNum;
    @FXML private Label       lblEnonce;
    @FXML private VBox boxChoix;
    @FXML private Button btnPrev;
    @FXML private Button      btnNext;
    @FXML private Button      btnFinir;

    private Quiz    quiz;
    private Student student;
    private Runnable onFinishCallback;

    private int currentIndex = 0;
    private long startTime;
    private long deadlineMillis;

    /** Map question_id → choix_id sélectionné. */
    private final Map<Integer, Integer> answers = new HashMap<>();
    private final Map<Integer, ToggleGroup> groups = new HashMap<>();

    private Timeline timer;

    public void init(Quiz quiz, Student student, Runnable onFinish) {
        this.quiz             = quiz;
        this.student          = student;
        this.onFinishCallback = onFinish;
        this.startTime        = System.currentTimeMillis();
        this.deadlineMillis   = startTime + (long) quiz.getDuree_minutes() * 60 * 1000L;

        lblTitre.setText(quiz.getTitre_quiz());
        lblSousTitre.setText("Cours : " + (quiz.getCours_titre() != null ? quiz.getCours_titre() : "—"));

        startTimer();
        showQuestion(0);
    }

    /* ============== TIMER ============== */

    private void startTimer() {
        timer = new Timeline(new KeyFrame(Duration.seconds(1), evt -> updateTimer()));
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();
        updateTimer();
    }

    private void updateTimer() {
        long remaining = (deadlineMillis - System.currentTimeMillis()) / 1000;
        if (remaining <= 0) {
            lblTimer.setText("00:00");
            lblTimer.setStyle("-fx-font-size: 22; -fx-font-weight: bold; -fx-text-fill: #ef4444;");
            timer.stop();
            terminerQuiz(true);
            return;
        }
        long mm = remaining / 60, ss = remaining % 60;
        lblTimer.setText(String.format("%02d:%02d", mm, ss));
        if (remaining < 30) {
            lblTimer.setStyle("-fx-font-size: 22; -fx-font-weight: bold; -fx-text-fill: #ef4444;");
        }
    }

    /* ============== AFFICHAGE QUESTION ============== */

    private void showQuestion(int idx) {
        if (idx < 0 || idx >= quiz.getQuestions().size()) return;
        currentIndex = idx;
        Question q = quiz.getQuestions().get(idx);

        lblQuestionNum.setText("Question " + (idx + 1) + " / " + quiz.getQuestions().size());
        lblEnonce.setText(q.getEnonce_q());
        progress.setProgress((double)(idx + 1) / quiz.getQuestions().size());

        // Choix
        boxChoix.getChildren().clear();
        ToggleGroup tg = groups.computeIfAbsent(q.getId_question(), k -> new ToggleGroup());
        for (Choix c : q.getChoix()) {
            RadioButton rb = new RadioButton(c.getTexte_choix());
            rb.setToggleGroup(tg);
            rb.setStyle("-fx-text-fill: white; -fx-font-size: 14; "
                    + "-fx-padding: 10 14; -fx-background-color: #0f0f1f; "
                    + "-fx-background-radius: 8;");
            rb.setUserData(c.getId_choix());
            // Restaurer la sélection précédente
            if (answers.containsKey(q.getId_question())
                    && answers.get(q.getId_question()) == c.getId_choix()) {
                rb.setSelected(true);
            }
            rb.selectedProperty().addListener((obs, o, n) -> {
                if (n) answers.put(q.getId_question(), c.getId_choix());
            });
            boxChoix.getChildren().add(rb);
        }

        btnPrev.setDisable(idx == 0);
        boolean isLast = idx == quiz.getQuestions().size() - 1;
        btnNext.setVisible(!isLast);
        btnFinir.setVisible(isLast);
    }

    @FXML public void onPrev() { if (currentIndex > 0) showQuestion(currentIndex - 1); }
    @FXML public void onNext() { if (currentIndex < quiz.getQuestions().size() - 1) showQuestion(currentIndex + 1); }

    /* ============== TERMINAISON + SCORE ============== */

    @FXML
    public void onFinir() {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION,
                "Confirmer l'envoi du quiz ?", ButtonType.YES, ButtonType.NO);
        a.showAndWait().ifPresent(r -> {
            if (r == ButtonType.YES) terminerQuiz(false);
        });
    }

    private void terminerQuiz(boolean tempsEcoule) {
        if (timer != null) timer.stop();

        // Calcul du score
        int score = 0;
        for (Question q : quiz.getQuestions()) {
            Integer chosen = answers.get(q.getId_question());
            if (chosen == null) continue;
            for (Choix c : q.getChoix()) {
                if (c.getId_choix() == chosen && c.isCorrect()) {
                    score++;
                    break;
                }
            }
        }
        int total = quiz.getQuestions().size();
        int dureeSec = (int)((System.currentTimeMillis() - startTime) / 1000);

        // Persiste la tentative
        try {
            QuizAttempt att = new QuizAttempt(quiz.getId_quiz(), student.getId_s(),
                    score, total, dureeSec);
            new QuizAttemptService().ajouter(att);
        } catch (Exception e) { e.printStackTrace(); }

        // Affiche résultat
        int pct = total == 0 ? 0 : (score * 100) / total;
        String bg = pct >= 75 ? "#10b981" : pct >= 50 ? "#f59e0b" : "#ef4444";

        Alert res = new Alert(Alert.AlertType.INFORMATION);
        res.setTitle("Résultat du quiz");
        res.setHeaderText((tempsEcoule ? "⏰ Temps écoulé !\n" : "✅ Quiz terminé !\n")
                + quiz.getTitre_quiz());
        VBox content = new VBox(10);
        Label lblScore = new Label(score + " / " + total);
        lblScore.setStyle("-fx-font-size: 36; -fx-font-weight: bold; "
                + "-fx-text-fill: white; -fx-background-color: " + bg + "; "
                + "-fx-background-radius: 16; -fx-padding: 14 28;");
        Label lblPct = new Label(pct + " %");
        lblPct.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: " + bg + ";");
        Label lblDuree = new Label("Durée : " + String.format("%02d:%02d", dureeSec / 60, dureeSec % 60));
        lblDuree.setStyle("-fx-font-size: 12; -fx-text-fill: #6b6b85;");
        content.getChildren().addAll(lblScore, lblPct, lblDuree);
        content.setStyle("-fx-padding: 20; -fx-alignment: center;");
        res.getDialogPane().setContent(content);
        res.showAndWait();

        // Callback + close
        if (onFinishCallback != null) onFinishCallback.run();
        Stage s = (Stage) btnFinir.getScene().getWindow();
        s.close();
    }
}
