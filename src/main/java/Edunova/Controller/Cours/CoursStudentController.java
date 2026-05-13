package Edunova.Controller.Cours;
import Edunova.Utils.Cours.*;
import Edunova.Services.Cours.*;
import Edunova.Entities.*;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.awt.*;
import java.io.File;
import java.util.List;
import java.util.stream.Collectors;

public class CoursStudentController {
    @FXML
    private Label lblWelcome;
    @FXML private Label     lblClasseInfo;
    @FXML private TextField tfSearch;
    @FXML private Label     lblCount;
    @FXML private FlowPane cardsPane;
    @FXML private Label     lblEmpty;

    private final CoursService   coursService   = new CoursService();
    private final StudentService studentService = new StudentService();

    private List<Cours> currentCours = new java.util.ArrayList<>();

    // Simulation de l'étudiant connecté (à remplacer par le vrai login en intégration)
    private static final int SIMULATED_STUDENT_ID = 1;

    /* ============== INIT ============== */

    @FXML
    public void initialize() {
        try {
            // Auto-charge l'étudiant simulé (pas de sélection manuelle)
            Student me = studentService.findById(SIMULATED_STUDENT_ID);
            if (me != null) {
                lblWelcome.setText("🎓 Bonjour " + me.getPrenom_s() + " " + me.getNom_s());
                loadForStudent(me);
            } else {
                showError("Profil étudiant introuvable (id=" + SIMULATED_STUDENT_ID + ")");
            }
        } catch (Exception e) { showError(e.getMessage()); }
    }

    /* ============== LOADING ============== */

    private void loadForStudent(Student s) {
        try {
            lblClasseInfo.setText("Cours disponibles dans votre classe");
            currentCours = coursService.findByClasse(s.getClasse_id());
            renderCards(currentCours);
        } catch (Exception e) {
            showError("Erreur chargement cours : " + e.getMessage());
        }
    }

    @FXML
    public void onChercher() {
        String q = tfSearch.getText() == null ? "" : tfSearch.getText().trim().toLowerCase();
        if (q.isEmpty()) { renderCards(currentCours); return; }
        List<Cours> filtered = currentCours.stream()
                .filter(c -> contains(c.getCode_cours(), q)
                        || contains(c.getTitre_cours(), q)
                        || contains(c.getDescription_cours(), q)
                        || contains(c.getMatiere_nom(), q)
                        || contains(c.getTeacher_nom(), q))
                .collect(Collectors.toList());
        renderCards(filtered);
    }

    @FXML
    public void onAfficherTout() {
        tfSearch.clear();
        renderCards(currentCours);
    }

    /* ============== RENDU CARTES ============== */

    private void renderCards(List<Cours> list) {
        cardsPane.getChildren().clear();
        if (list == null || list.isEmpty()) {
            lblEmpty.setVisible(true);
            lblCount.setText("0 résultats");
            return;
        }
        lblEmpty.setVisible(false);
        lblCount.setText(list.size() + " résultat" + (list.size() > 1 ? "s" : ""));

        int delay = 0;
        for (Cours c : list) {
            VBox card = buildCard(c);

            // Animations d'apparition
            card.setOpacity(0);
            card.setScaleX(0.92);
            card.setScaleY(0.92);

            FadeTransition ft = new FadeTransition(Duration.millis(300), card);
            ft.setFromValue(0);
            ft.setToValue(1);
            ft.setDelay(Duration.millis(delay));

            ScaleTransition st = new ScaleTransition(Duration.millis(300), card);
            st.setFromX(0.92);
            st.setFromY(0.92);
            st.setToX(1);
            st.setToY(1);
            st.setDelay(Duration.millis(delay));

            cardsPane.getChildren().add(card);
            ft.play();
            st.play();

            delay += 50;
        }
    }

    /** Construit une carte de cours (style screenshot Moodle). */
    private VBox buildCard(Cours c) {
        VBox card = new VBox();
        card.setPrefWidth(280);
        card.setMaxWidth(280);
        card.getStyleClass().add("card");
        card.setStyle("-fx-background-color: #1a1a2e; -fx-background-radius: 10; "
                + "-fx-border-color: #2a2a3d; -fx-border-radius: 10; -fx-border-width: 1; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 8, 0, 0, 2);");

        // Hover effect
        card.setOnMouseEntered(e -> card.setStyle(
                "-fx-background-color: #1e1e34; -fx-background-radius: 10; "
                        + "-fx-border-color: #7c3aed; -fx-border-radius: 10; -fx-border-width: 1; "
                        + "-fx-effect: dropshadow(gaussian, rgba(124,58,237,0.35), 12, 0, 0, 4);"));
        card.setOnMouseExited(e -> card.setStyle(
                "-fx-background-color: #1a1a2e; -fx-background-radius: 10; "
                        + "-fx-border-color: #2a2a3d; -fx-border-radius: 10; -fx-border-width: 1; "
                        + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 8, 0, 0, 2);"));

        // Image de couverture
        StackPane imageWrap = new StackPane();
        imageWrap.setPrefHeight(140);
        imageWrap.setMaxHeight(140);
        imageWrap.setStyle("-fx-background-color: " + StatusUtils.colorByMatiere(c.getMatiere_nom()) + "; "
                + "-fx-background-radius: 10 10 0 0;");

        if (c.getImage_path() != null && !c.getImage_path().isBlank()) {
            File f = new File(c.getImage_path());
            if (f.exists()) {
                try {
                    ImageView iv = new ImageView(new Image(f.toURI().toString(), 280, 140, false, true));
                    iv.setFitWidth(280);
                    iv.setFitHeight(140);
                    iv.setPreserveRatio(false);
                    imageWrap.getChildren().add(iv);
                } catch (Exception ignored) {}
            }
        }
        if (imageWrap.getChildren().isEmpty()) {
            Label icon = new Label("📚");
            icon.setStyle("-fx-font-size: 48; -fx-text-fill: rgba(255,255,255,0.7);");
            imageWrap.getChildren().add(icon);
        }

        // Bloc texte
        VBox content = new VBox(6);
        content.setStyle("-fx-padding: 14;");

        Label lblCode = new Label(c.getCode_cours());
        lblCode.setStyle("-fx-font-size: 11; -fx-text-fill: #a8a8c0;");

        Label lblTitre = new Label(c.getTitre_cours());
        lblTitre.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: white; "
                + "-fx-wrap-text: true;");
        lblTitre.setMaxWidth(252);
        lblTitre.setWrapText(true);

        Label lblStatut = new Label(StatusUtils.libelleStatutCoursStudent(c.getStatut_cours()));
        lblStatut.setStyle("-fx-font-size: 11; -fx-font-weight: bold; "
                + "-fx-text-fill: " + StatusUtils.colorStatutCoursStudent(c.getStatut_cours()) + ";");

        // Footer : enseignant + bouton
        HBox footer = new HBox(8);
        footer.setAlignment(Pos.CENTER_LEFT);
        footer.setStyle("-fx-padding: 0 14 14 14;");
        Label lblTeacher = new Label("👤 " + (c.getTeacher_nom() != null ? c.getTeacher_nom() : "—"));
        lblTeacher.setStyle("-fx-font-size: 11; -fx-text-fill: #a8a8c0;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

        Button btnOuvrir = new Button("📄 Ouvrir");
        btnOuvrir.setStyle("-fx-background-color: #7c3aed; -fx-text-fill: white; "
                + "-fx-font-size: 11; -fx-padding: 4 12; -fx-background-radius: 6; "
                + "-fx-cursor: hand;");
        btnOuvrir.setOnAction(e -> ouvrirCours(c));

        footer.getChildren().addAll(lblTeacher, spacer, btnOuvrir);

        content.getChildren().addAll(lblCode, lblTitre, lblStatut);
        card.getChildren().addAll(imageWrap, content, footer);
        return card;
    }

    /** Ouvre la fiche détail du cours (description + bouton fichier). */
    private void ouvrirCours(Cours c) {
        Dialog<Void> d = new Dialog<>();
        d.setTitle(c.getCode_cours() + " — " + c.getTitre_cours());

        VBox content = new VBox(12);
        content.setStyle("-fx-padding: 20; -fx-background-color: #0f0f1f;");
        content.setPrefWidth(560);

        Label titre = new Label(c.getTitre_cours());
        titre.setStyle("-fx-font-size: 22; -fx-font-weight: bold; -fx-text-fill: white;");
        titre.setWrapText(true);

        Label code = new Label("Code : " + c.getCode_cours()
                + "    |    Classe : " + (c.getClasse_nom() != null ? c.getClasse_nom() : "—")
                + "    |    Statut : " + StatusUtils.libelleStatutCoursStudent(c.getStatut_cours()));
        code.setStyle("-fx-font-size: 12; -fx-text-fill: #a8a8c0;");

        Label desc = new Label(c.getDescription_cours() != null && !c.getDescription_cours().isBlank()
                ? c.getDescription_cours() : "(Pas de description)");
        desc.setWrapText(true);
        desc.setStyle("-fx-font-size: 13; -fx-text-fill: white; -fx-padding: 8 0;");

        Label ens = new Label("👤 Enseignant : " + (c.getTeacher_nom() != null ? c.getTeacher_nom() : "—"));
        ens.setStyle("-fx-font-size: 12; -fx-text-fill: #a8a8c0;");

        HBox actions = new HBox(10);
        actions.setAlignment(Pos.CENTER_RIGHT);

        Button btnFichier = new Button("📥 Ouvrir le support de cours");
        btnFichier.setStyle("-fx-background-color: #7c3aed; -fx-text-fill: white; "
                + "-fx-padding: 8 16; -fx-background-radius: 6; -fx-cursor: hand;");
        btnFichier.setOnAction(e -> ouvrirFichier(c.getFichier_path()));

        if (c.getFichier_path() == null || c.getFichier_path().isBlank()) {
            btnFichier.setDisable(true);
            btnFichier.setText("(Pas de fichier joint)");
        }
        actions.getChildren().add(btnFichier);

        content.getChildren().addAll(titre, code, desc, ens, actions);

        d.getDialogPane().setContent(content);
        d.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        d.setResizable(true);
        d.showAndWait();
    }

    private void ouvrirFichier(String path) {
        if (path == null || path.isBlank()) return;
        File f = new File(path);
        if (!f.exists()) {
            showError("Fichier introuvable : " + path);
            return;
        }
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(f);
            } else {
                showError("Desktop non supporté sur ce système.");
            }
        } catch (Exception e) {
            showError("Impossible d'ouvrir le fichier : " + e.getMessage());
        }
    }

    /* ============== HELPERS ============== */

    private boolean contains(String s, String q) {
        return s != null && s.toLowerCase().contains(q);
    }

    private void showError(String msg) { new Alert(Alert.AlertType.ERROR, msg).showAndWait(); }
}
