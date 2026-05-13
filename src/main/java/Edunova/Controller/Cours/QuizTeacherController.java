package Edunova.Controller.Cours;
import Edunova.Utils.Cours.*;
import Edunova.Services.Cours.*;
import Edunova.Entities.*;

import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

public class QuizTeacherController {
    /* ----- formulaire quiz ----- */
    @FXML
    private TextField tfTitre;
    @FXML private TextField tfDuree;
    @FXML private TextArea taDescription;
    @FXML private ComboBox<Cours> cbCours;
    @FXML private ComboBox<Teacher> cbTeacher;

    /* ----- formulaire question ----- */
    @FXML private ComboBox<Quiz> cbQuizCible;
    @FXML private TextField      tfEnonce;
    @FXML private VBox boxChoix;

    /* ----- container cards ----- */
    @FXML private FlowPane cardsContainer;
    @FXML private Label lblEmpty;
    @FXML private Label    lblCount;

    private final QuizService    quizService    = new QuizService();
    private final CoursService   coursService   = new CoursService();
    private final TeacherService teacherService = new TeacherService();
    private final AIQuizService  aiService      = new AIQuizService();

    // Enseignant simulé (à remplacer par le vrai login en intégration)
    private static final int SIMULATED_TEACHER_ID = 1;

    private List<Quiz> currentQuizzes = new ArrayList<>();
    private final List<ChoixRow> currentChoix = new ArrayList<>();

    @FXML
    public void initialize() {
        try {
            cbCours.setItems(FXCollections.observableArrayList(coursService.afficher()));
            cbTeacher.setItems(FXCollections.observableArrayList(teacherService.afficher()));
            tfDuree.setText("10");
        } catch (Exception e) { showError(e.getMessage()); }

        addChoixRow();
        addChoixRow();

        loadAll();
    }

    /* ============== CHARGEMENT + RENDU CARDS ============== */

    private void loadAll() {
        try {
            currentQuizzes = quizService.afficher();
            cbQuizCible.setItems(FXCollections.observableArrayList(currentQuizzes));
            renderCards();
        } catch (Exception e) { showError(e.getMessage()); }
    }

    private void renderCards() {
        cardsContainer.getChildren().clear();
        if (currentQuizzes.isEmpty()) {
            lblEmpty.setVisible(true); lblEmpty.setManaged(true);
            lblCount.setText("0 quiz");
            return;
        }
        lblEmpty.setVisible(false); lblEmpty.setManaged(false);
        lblCount.setText(currentQuizzes.size() + " quiz");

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
        VBox card = new VBox(10);
        card.setPrefWidth(320);
        card.setMaxWidth(320);
        String defaultStyle = "-fx-background-color: #13131f; -fx-background-radius: 14; "
                + "-fx-padding: 18; -fx-border-color: #1e1e2e; -fx-border-radius: 14; "
                + "-fx-border-width: 1; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.35), 10, 0, 0, 3);";
        String hoverStyle = "-fx-background-color: #17172a; -fx-background-radius: 14; "
                + "-fx-padding: 18; -fx-border-color: rgba(139,92,246,0.5); -fx-border-radius: 14; "
                + "-fx-border-width: 1; -fx-effect: dropshadow(gaussian, rgba(124,58,237,0.3), 16, 0, 0, 5);";
        card.setStyle(defaultStyle);
        card.setOnMouseEntered(e -> card.setStyle(hoverStyle));
        card.setOnMouseExited(e  -> card.setStyle(defaultStyle));

        // Header : icon + titre
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        StackPane iconBox = new StackPane();
        iconBox.setStyle("-fx-background-color: linear-gradient(to bottom right, #8b5cf6, #7c3aed); "
                + "-fx-background-radius: 10; "
                + "-fx-min-width: 44; -fx-min-height: 44; -fx-max-width: 44; -fx-max-height: 44;");
        Label icon = new Label("📝");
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

        // Cours rattaché
        Label cours = new Label("📚 " + (q.getCours_titre() != null ? q.getCours_titre() : "—"));
        cours.setStyle("-fx-font-size: 11; -fx-text-fill: #a8a8c0;");

        // Nb questions (chargé à la volée)
        int nbQuestions;
        try {
            Quiz full = quizService.loadFull(q.getId_quiz());
            nbQuestions = full != null ? full.getQuestions().size() : 0;
        } catch (Exception ex) { nbQuestions = 0; }
        Label nb = new Label("❓ " + nbQuestions + " question(s)");
        nb.setStyle("-fx-font-size: 11; -fx-text-fill: #6366f1; -fx-font-weight: bold;");

        // Enseignant
        Label teacher = new Label("👤 " + (q.getTeacher_nom() != null ? q.getTeacher_nom() : "—"));
        teacher.setStyle("-fx-font-size: 11; -fx-text-fill: #8a8aa3;");

        Region sep = new Region();
        sep.setPrefHeight(1);
        sep.setStyle("-fx-background-color: #1e1e2e;");

        // Footer actions
        HBox actions = new HBox(8);
        actions.setAlignment(Pos.CENTER_LEFT);

        Button btnAddQ = new Button("+ Question");
        btnAddQ.setStyle("-fx-background-color: rgba(124,58,237,0.18); -fx-text-fill: #a78bfa; "
                + "-fx-padding: 6 12; -fx-background-radius: 8; -fx-font-size: 11; "
                + "-fx-font-weight: bold; -fx-cursor: hand; -fx-border-color: rgba(124,58,237,0.4); "
                + "-fx-border-radius: 8; -fx-border-width: 1;");
        btnAddQ.setOnAction(e -> {
            cbQuizCible.setValue(q);
            tfEnonce.requestFocus();
        });

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        Button btnDel = new Button("✖");
        btnDel.setStyle("-fx-background-color: rgba(239,68,68,0.15); -fx-text-fill: #f87171; "
                + "-fx-padding: 6 10; -fx-background-radius: 8; -fx-font-size: 12; -fx-cursor: hand; "
                + "-fx-border-color: rgba(239,68,68,0.4); -fx-border-radius: 8; -fx-border-width: 1;");
        btnDel.setTooltip(new Tooltip("Supprimer le quiz"));
        btnDel.setOnAction(e -> onSupprimer(q));

        actions.getChildren().addAll(btnAddQ, sp, btnDel);

        card.getChildren().addAll(header, titre, cours, nb, teacher, sep, actions);
        return card;
    }

    /* ============== CRUD QUIZ ============== */

    @FXML
    public void onCreerQuiz() {
        try {
            if (tfTitre.getText().isBlank() || cbCours.getValue() == null
                    || cbTeacher.getValue() == null) {
                warn("Titre, Cours et Enseignant sont obligatoires.");
                return;
            }
            int duree;
            try { duree = Integer.parseInt(tfDuree.getText().trim()); }
            catch (Exception e) { warn("Durée invalide."); return; }

            Quiz q = new Quiz(0, tfTitre.getText().trim(), taDescription.getText(),
                    duree, cbCours.getValue().getId_cours(), cbTeacher.getValue().getId_t());
            quizService.ajouterQuiz(q);
            info("Quiz créé. Vous pouvez maintenant lui ajouter des questions.");
            onReset();
            loadAll();
        } catch (Exception e) { showError(e.getMessage()); }
    }

    @FXML
    public void onReset() {
        tfTitre.clear(); taDescription.clear();
        cbCours.getSelectionModel().clearSelection();
        cbTeacher.getSelectionModel().clearSelection();
        tfDuree.setText("10");
    }

    private void onSupprimer(Quiz q) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer le quiz « " + q.getTitre_quiz() + " » ?\n"
                        + "(Toutes les questions et tentatives seront supprimées)",
                ButtonType.YES, ButtonType.NO);
        a.showAndWait().ifPresent(r -> {
            if (r == ButtonType.YES) {
                try { quizService.supprimerQuiz(q.getId_quiz()); loadAll(); info("Supprimé."); }
                catch (Exception e) { showError(e.getMessage()); }
            }
        });
    }

    @FXML
    public void onRafraichir() { loadAll(); }

    /* ============== AJOUT QUESTIONS ============== */

    @FXML
    public void onAddChoix() { addChoixRow(); }

    private void addChoixRow() {
        ChoixRow row = new ChoixRow();
        currentChoix.add(row);
        boxChoix.getChildren().add(row.container);
    }

    @FXML
    public void onSauverQuestion() {
        try {
            Quiz quiz = cbQuizCible.getValue();
            if (quiz == null) { warn("Choisissez d'abord un quiz cible."); return; }
            if (tfEnonce.getText().isBlank()) { warn("Énoncé obligatoire."); return; }

            List<ChoixRow> nonEmpty = new ArrayList<>();
            boolean hasCorrect = false;
            for (ChoixRow r : currentChoix) {
                String t = r.tf.getText().trim();
                if (t.isEmpty()) continue;
                nonEmpty.add(r);
                if (r.cb.isSelected()) hasCorrect = true;
            }
            if (nonEmpty.size() < 2) { warn("Au moins 2 choix sont requis."); return; }
            if (!hasCorrect) { warn("Cochez au moins une bonne réponse."); return; }

            Quiz full = quizService.loadFull(quiz.getId_quiz());
            int ordre = full != null ? full.getQuestions().size() + 1 : 1;

            Question q = new Question(0, tfEnonce.getText().trim(), quiz.getId_quiz(), ordre);
            quizService.ajouterQuestion(q);

            for (ChoixRow r : nonEmpty) {
                Choix c = new Choix(0, r.tf.getText().trim(), r.cb.isSelected(), q.getId_question());
                quizService.ajouterChoix(c);
            }

            info("Question ajoutée (" + ordre + " questions au total)");
            tfEnonce.clear();
            currentChoix.clear();
            boxChoix.getChildren().clear();
            addChoixRow(); addChoixRow();
            loadAll();
        } catch (Exception e) { showError(e.getMessage()); }
    }

    /* ============== GÉNÉRATION IA ============== */

    @FXML
    public void onGenererIA() {
        try {
            // === Dialog de saisie ===
            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setTitle("🤖 Générer un quiz avec l'IA");

            VBox header = new VBox(4);
            header.setStyle("-fx-background-color: linear-gradient(to right, #ec4899, #db2777); "
                    + "-fx-padding: 18 22; -fx-background-radius: 10 10 0 0;");
            Label hTitle = new Label("🤖 Génération IA d'un Quiz");
            hTitle.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: white;");
            Label hSub = new Label("Claude va générer automatiquement les questions QCM à partir de votre sujet.");
            hSub.setStyle("-fx-font-size: 11; -fx-text-fill: rgba(255,255,255,0.85);");
            hSub.setWrapText(true);
            header.getChildren().addAll(hTitle, hSub);

            TextField tfSujet  = new TextField();
            tfSujet.setPromptText("Ex: Théorème de Pythagore, Révolution française...");
            TextField tfTitre  = new TextField();
            tfTitre.setPromptText("Ex: Évaluation Pythagore - Chapitre 2");
            ComboBox<String> cbNiveau = new ComboBox<>(FXCollections.observableArrayList(
                    "6ème", "5ème", "4ème", "3ème",
                    "Seconde", "Première", "Terminale", "Licence", "Master"));
            cbNiveau.setValue("3ème");
            ComboBox<Cours> cbCoursAi = new ComboBox<>(FXCollections.observableArrayList(coursService.afficher()));
            TextField tfNbQ    = new TextField("5");
            TextField tfDuree  = new TextField("10");
            for (Control c : new Control[]{tfSujet, tfTitre, cbNiveau, cbCoursAi, tfNbQ, tfDuree}) c.setPrefWidth(280);

            GridPane grid = new GridPane();
            grid.setHgap(12); grid.setVgap(10);
            grid.setStyle("-fx-padding: 18 22;");
            grid.add(new Label("📚 Sujet"),         0, 0); grid.add(tfSujet,  1, 0);
            grid.add(new Label("📝 Titre du quiz"), 0, 1); grid.add(tfTitre,  1, 1);
            grid.add(new Label("🎓 Niveau"),        0, 2); grid.add(cbNiveau, 1, 2);
            grid.add(new Label("📖 Cours rattaché"), 0, 3); grid.add(cbCoursAi, 1, 3);
            grid.add(new Label("❓ Nb questions"),  0, 4); grid.add(tfNbQ,    1, 4);
            grid.add(new Label("⏱ Durée (min)"),   0, 5); grid.add(tfDuree,  1, 5);
            for (javafx.scene.Node n : grid.getChildren()) {
                if (n instanceof Label) ((Label) n).setStyle("-fx-text-fill: #a8a8c0; -fx-font-size: 12;");
            }

            Label lblNote = new Label("💡 L'IA va générer les questions et choix automatiquement. "
                    + "Vous pourrez ensuite les éditer si besoin.");
            lblNote.setWrapText(true);
            lblNote.setStyle("-fx-text-fill: #a78bfa; -fx-font-size: 11; -fx-font-style: italic; "
                    + "-fx-padding: 0 22 18 22;");

            VBox content = new VBox(header, grid, lblNote);
            content.setStyle("-fx-background-color: #12121f;");
            content.setPrefWidth(440);

            dialog.getDialogPane().setContent(content);
            dialog.getDialogPane().setStyle("-fx-background-color: #12121f;");
            ButtonType ok = new ButtonType("🤖 Générer", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(ok, ButtonType.CANCEL);
            DialogUtils.applyProTheme(dialog);

            dialog.showAndWait().ifPresent(bt -> {
                if (bt != ok) return;
                if (tfSujet.getText().isBlank() || tfTitre.getText().isBlank() || cbCoursAi.getValue() == null) {
                    warn("Sujet, titre et cours sont obligatoires.");
                    return;
                }
                int nbQ, duree;
                try {
                    nbQ = Integer.parseInt(tfNbQ.getText().trim());
                    duree = Integer.parseInt(tfDuree.getText().trim());
                    if (nbQ < 1 || nbQ > 20) { warn("Nombre de questions entre 1 et 20."); return; }
                } catch (Exception e) { warn("Nb questions / durée invalides."); return; }

                lancerGenerationIA(tfSujet.getText().trim(), tfTitre.getText().trim(),
                        cbNiveau.getValue(), cbCoursAi.getValue(), nbQ, duree);
            });
        } catch (Exception e) { showError(e.getMessage()); }
    }

    /** Appel IA en arrière-plan + persist + dialog progress. */
    private void lancerGenerationIA(String sujet, String titre, String niveau,
                                    Cours cours, int nbQuestions, int dureeMin) {
        // Dialog "génération en cours"
        Alert progress = new Alert(Alert.AlertType.INFORMATION);
        progress.setTitle("Génération IA");
        progress.setHeaderText("⏳ Génération en cours...");
        progress.setContentText("Claude travaille sur " + nbQuestions + " questions...\n"
                + "Cela prend généralement 5 à 15 secondes.");
        DialogUtils.applyProTheme(progress);
        progress.getButtonTypes().clear();
        progress.show();

        new Thread(() -> {
            AIQuizService.GenerationResult res = aiService.generateQuestions(sujet, niveau, nbQuestions);
            Platform.runLater(() -> {
                progress.setResult(ButtonType.OK);
                progress.close();

                if (!res.success) {
                    showError("Échec génération IA :\n" + res.errorMsg);
                    return;
                }

                try {
                    // 1. Créer le quiz en BDD
                    Quiz q = new Quiz(0, titre,
                            "Quiz généré par IA sur le sujet : " + sujet,
                            dureeMin,
                            cours.getId_cours(),
                            SIMULATED_TEACHER_ID);
                    quizService.ajouterQuiz(q);

                    // 2. Insérer chaque question + ses choix
                    for (Question quest : res.questions) {
                        quest.setQuiz_id(q.getId_quiz());
                        quizService.ajouterQuestion(quest);
                        for (Choix c : quest.getChoix()) {
                            c.setQuestion_id(quest.getId_question());
                            quizService.ajouterChoix(c);
                        }
                    }

                    info("✅ Quiz \"" + titre + "\" généré avec "
                            + res.questions.size() + " questions !\n\n"
                            + "Vous pouvez l'éditer/visualiser dans la liste ci-dessous.");
                    loadAll();
                } catch (Exception e) {
                    showError("Quiz créé mais erreur d'insertion : " + e.getMessage());
                }
            });
        }, "ai-quiz-generation").start();
    }

    /* ============== HELPERS ============== */

    private void showError(String msg) { Alert a = new Alert(Alert.AlertType.ERROR, msg); DialogUtils.applyProTheme(a); a.showAndWait(); }
    private void warn(String msg)      { Alert a = new Alert(Alert.AlertType.WARNING, msg); DialogUtils.applyProTheme(a); a.showAndWait(); }
    private void info(String msg)      { Alert a = new Alert(Alert.AlertType.INFORMATION, msg); DialogUtils.applyProTheme(a); a.showAndWait(); }

    private static class ChoixRow {
        final HBox       container;
        final CheckBox   cb;
        final TextField  tf;
        ChoixRow() {
            cb = new CheckBox();
            cb.setStyle("-fx-text-fill: white;");
            tf = new TextField();
            tf.setPromptText("Texte du choix...");
            HBox.setHgrow(tf, Priority.ALWAYS);
            container = new HBox(8, cb, tf);
            container.setStyle("-fx-padding: 2 0;");
        }
    }
}
