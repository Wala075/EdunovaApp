package Edunova.Controller.Cours;
import Edunova.Services.Cours.*;
import Edunova.Entities.*;

import javafx.animation.FadeTransition;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class QuizStudentController {
    @FXML
    private ComboBox<Student> cbStudent;

    /* ----- stat cards ----- */
    @FXML private Label lblStatDispo;
    @FXML private Label lblStatTentatives;
    @FXML private Label lblStatMoyenne;

    /* ----- container quiz disponibles ----- */
    @FXML private FlowPane cardsContainer;
    @FXML private Label    lblEmpty;

    /* ----- table tentatives ----- */
    @FXML private TableView<QuizAttempt> tableAttempts;
    @FXML private TableColumn<QuizAttempt, String> colAttQuiz;
    @FXML private TableColumn<QuizAttempt, String> colAttDate;
    @FXML private TableColumn<QuizAttempt, String> colAttScore;
    @FXML private TableColumn<QuizAttempt, String> colAttPct;
    @FXML private TableColumn<QuizAttempt, String> colAttDuree;

    private final StudentService     studentService = new StudentService();
    private final CoursService       coursService   = new CoursService();
    private final QuizService        quizService    = new QuizService();
    private final QuizAttemptService attService     = new QuizAttemptService();

    private final ObservableList<QuizAttempt> attemptsData = FXCollections.observableArrayList();
    private List<Quiz> currentQuizzes = new ArrayList<>();

    private Student currentStudent = null;

    @FXML
    public void initialize() {
        try {
            cbStudent.setItems(FXCollections.observableArrayList(studentService.afficher()));
            cbStudent.setCellFactory(lv -> new ListCell<>() {
                @Override protected void updateItem(Student s, boolean empty) {
                    super.updateItem(s, empty);
                    setText(empty || s == null ? null : s.getPrenom_s() + " " + s.getNom_s());
                }
            });
            cbStudent.setButtonCell(new ListCell<>() {
                @Override protected void updateItem(Student s, boolean empty) {
                    super.updateItem(s, empty);
                    setText(empty || s == null ? "Choisir mon profil..."
                            : s.getPrenom_s() + " " + s.getNom_s());
                }
            });
        } catch (Exception e) { showError(e.getMessage()); }

        cbStudent.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            if (n != null) { currentStudent = n; loadForStudent(n); }
        });

        initAttemptsTable();
    }

    private void initAttemptsTable() {
        colAttQuiz.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getQuiz_titre()));
        colAttDate.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDate_attempt() != null
                        ? c.getValue().getDate_attempt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                        : ""));
        colAttScore.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getScore() + " / " + c.getValue().getTotal()));
        colAttPct.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().percent() + " %"));
        colAttDuree.setCellValueFactory(c -> {
            int s = c.getValue().getDuree_seconds();
            return new SimpleStringProperty(String.format("%02d:%02d", s / 60, s % 60));
        });

        colAttPct.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(null); setGraphic(null);
                if (empty || item == null) return;
                int pct;
                try { pct = Integer.parseInt(item.replace(" %", "").trim()); }
                catch (Exception e) { pct = 0; }
                String bg = pct >= 75 ? "#10b981" : pct >= 50 ? "#f59e0b" : "#ef4444";
                Label pill = new Label(item);
                pill.setStyle("-fx-background-radius: 12; -fx-padding: 3 10; "
                        + "-fx-font-weight: bold; -fx-text-fill: white; "
                        + "-fx-background-color: " + bg + ";");
                setGraphic(pill);
            }
        });

        tableAttempts.setItems(attemptsData);
    }

    /* ============== CHARGEMENT ============== */

    private void loadForStudent(Student s) {
        try {
            // Quiz disponibles dans les cours de la classe de l'élève
            List<Cours> mesCours = coursService.findByClasse(s.getClasse_id());
            List<Quiz> tous = new ArrayList<>();
            for (Cours c : mesCours) {
                tous.addAll(quizService.findByCours(c.getId_cours()));
            }
            currentQuizzes = tous;

            // Tentatives
            List<QuizAttempt> attempts = attService.findByStudent(s.getId_s());
            attemptsData.setAll(attempts);

            // Stats
            lblStatDispo.setText(String.valueOf(currentQuizzes.size()));
            lblStatTentatives.setText(String.valueOf(attempts.size()));
            if (attempts.isEmpty()) {
                lblStatMoyenne.setText("—");
            } else {
                int avg = (int) attempts.stream().mapToInt(QuizAttempt::percent).average().orElse(0);
                lblStatMoyenne.setText(avg + " %");
            }

            renderCards();
        } catch (Exception e) { showError(e.getMessage()); }
    }

    /* ============== RENDU CARDS QUIZ ============== */

    private void renderCards() {
        cardsContainer.getChildren().clear();
        if (currentQuizzes.isEmpty()) {
            lblEmpty.setVisible(true); lblEmpty.setManaged(true);
            return;
        }
        lblEmpty.setVisible(false); lblEmpty.setManaged(false);

        int delay = 0;
        for (Quiz q : currentQuizzes) {
            VBox card = buildCard(q);
            card.setOpacity(0);
            FadeTransition ft = new FadeTransition(Duration.millis(280), card);
            ft.setFromValue(0); ft.setToValue(1); ft.setDelay(Duration.millis(delay));
            cardsContainer.getChildren().add(card);
            ft.play();
            delay += 50;
        }
    }

    private VBox buildCard(Quiz q) {
        VBox card = new VBox(12);
        card.setPrefWidth(320);
        card.setMaxWidth(320);
        String defaultStyle = "-fx-background-color: #13131f; -fx-background-radius: 14; "
                + "-fx-padding: 18; -fx-border-color: #1e1e2e; -fx-border-radius: 14; "
                + "-fx-border-width: 1; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.35), 10, 0, 0, 3);";
        String hoverStyle = "-fx-background-color: #17172a; -fx-background-radius: 14; "
                + "-fx-padding: 18; -fx-border-color: rgba(124,58,237,0.5); -fx-border-radius: 14; "
                + "-fx-border-width: 1; -fx-effect: dropshadow(gaussian, rgba(124,58,237,0.3), 16, 0, 0, 5);";
        card.setStyle(defaultStyle);
        card.setOnMouseEntered(e -> card.setStyle(hoverStyle));
        card.setOnMouseExited(e  -> card.setStyle(defaultStyle));

        // Header : icon + duree
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        StackPane iconBox = new StackPane();
        iconBox.setStyle("-fx-background-color: linear-gradient(to bottom right, #8b5cf6, #7c3aed); "
                + "-fx-background-radius: 10; "
                + "-fx-min-width: 44; -fx-min-height: 44; -fx-max-width: 44; -fx-max-height: 44;");
        Label icon = new Label("🧠");
        icon.setStyle("-fx-font-size: 20;");
        iconBox.getChildren().add(icon);

        Label badge = new Label("⏱ " + q.getDuree_minutes() + " min");
        badge.setStyle("-fx-background-color: rgba(124,58,237,0.18); -fx-text-fill: #a78bfa; "
                + "-fx-padding: 3 10; -fx-background-radius: 8; -fx-font-size: 10; -fx-font-weight: bold;");
        Region s = new Region();
        HBox.setHgrow(s, Priority.ALWAYS);
        header.getChildren().addAll(iconBox, s, badge);

        // Titre
        Label titre = new Label(q.getTitre_quiz());
        titre.setWrapText(true);
        titre.setMaxWidth(284);
        titre.setStyle("-fx-font-size: 15; -fx-font-weight: bold; -fx-text-fill: #f4f4f9;");

        Label cours = new Label("📚 " + (q.getCours_titre() != null ? q.getCours_titre() : "—"));
        cours.setStyle("-fx-font-size: 11; -fx-text-fill: #a8a8c0;");

        // Nb questions
        int nbQuestions;
        try {
            Quiz full = quizService.loadFull(q.getId_quiz());
            nbQuestions = full != null ? full.getQuestions().size() : 0;
        } catch (Exception ex) { nbQuestions = 0; }
        Label nb = new Label("❓ " + nbQuestions + " question(s)");
        nb.setStyle("-fx-font-size: 11; -fx-text-fill: #6366f1; -fx-font-weight: bold;");

        Label teacher = new Label("👤 " + (q.getTeacher_nom() != null ? q.getTeacher_nom() : "—"));
        teacher.setStyle("-fx-font-size: 11; -fx-text-fill: #8a8aa3;");

        // Bouton commencer
        Button btnStart = new Button("▶  Commencer le quiz");
        btnStart.setMaxWidth(Double.MAX_VALUE);
        btnStart.setStyle("-fx-background-color: linear-gradient(to right, #8b5cf6, #7c3aed); "
                + "-fx-text-fill: white; -fx-padding: 10 16; -fx-background-radius: 10; "
                + "-fx-font-size: 12; -fx-font-weight: bold; -fx-cursor: hand;");
        btnStart.setOnAction(e -> demarrerQuiz(q));

        card.getChildren().addAll(header, titre, cours, nb, teacher, btnStart);
        return card;
    }

    private void demarrerQuiz(Quiz q) {
        if (currentStudent == null) { warn("Sélectionnez d'abord votre profil."); return; }
        try {
            Quiz full = quizService.loadFull(q.getId_quiz());
            if (full == null || full.getQuestions().isEmpty()) {
                warn("Ce quiz n'a pas encore de questions.");
                return;
            }
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    getClass().getResource("/Fxml/Login/QuizPassage.fxml"));
            javafx.scene.Parent root = loader.load();
            QuizPassageController ctrl = loader.getController();
            ctrl.init(full, currentStudent, () -> loadForStudent(currentStudent));

            javafx.stage.Stage stage = new javafx.stage.Stage();
            stage.setTitle("Quiz : " + full.getTitre_quiz());
            stage.setScene(new javafx.scene.Scene(root, 900, 600));
            stage.show();
        } catch (Exception e) { showError(e.getMessage()); }
    }

    private void showError(String msg) { new Alert(Alert.AlertType.ERROR, msg).showAndWait(); }
    private void warn(String msg)      { new Alert(Alert.AlertType.WARNING, msg).showAndWait(); }
}
