package Edunova.Controller.Cours;
import Edunova.Utils.Cours.*;
import Edunova.Services.Cours.*;
import Edunova.Entities.*;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.util.Duration;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Collectors;

public class CoursTeacherController {

    /* ----- stat cards ----- */
    @FXML
    private Label lblStatTotal;
    @FXML private Label lblStatPublies;
    @FXML private Label lblStatBrouillons;
    @FXML private Label lblStatArchives;

    /* ----- filtre tabs + recherche ----- */
    @FXML private TabPane tabFilter;
    @FXML private TextField tfSearch;
    @FXML private FlowPane cardsPane;
    @FXML private Label     lblEmpty;
    @FXML private VBox emptyStateBox;

    /* ----- services ----- */
    private final CoursService   coursService   = new CoursService();
    private final ClasseService  classeService  = new ClasseService();
    private final MatiereService matiereService = new MatiereService();
    private final TeacherService teacherService = new TeacherService();

    private List<Cours> currentCours = new java.util.ArrayList<>();

    // Simulation de l'enseignant connecté (à remplacer par le vrai système de login en intégration)
    private static final int SIMULATED_TEACHER_ID = 1;
    // Chaque enseignant a sa propre matière (auto-détectée depuis son profil)
    private static final int SIMULATED_MATIERE_ID = 1;

    /* ============== INIT ============== */

    @FXML
    public void initialize() {
        tabFilter.getSelectionModel().selectedIndexProperty()
                .addListener((obs, o, n) -> renderCards());

        loadAll();
    }

    private void loadAll() {
        try {
            // On ne charge que les cours de l'enseignant connecté
            currentCours = coursService.afficher().stream()
                    .filter(c -> c.getTeacher_id() == SIMULATED_TEACHER_ID)
                    .collect(Collectors.toList());
            updateStats();
            renderCards();
        } catch (Exception e) { showError(e.getMessage()); }
    }

    private void updateStats() {
        long publ = currentCours.stream().filter(c -> "OUVERT".equalsIgnoreCase(c.getStatut_cours())).count();
        long brou = currentCours.stream().filter(c -> "FERME".equalsIgnoreCase(c.getStatut_cours())).count();
        long arch = currentCours.stream().filter(c -> "ARCHIVE".equalsIgnoreCase(c.getStatut_cours())).count();
        lblStatTotal.setText(String.valueOf(currentCours.size()));
        lblStatPublies.setText(String.valueOf(publ));
        lblStatBrouillons.setText(String.valueOf(brou));
        lblStatArchives.setText(String.valueOf(arch));
    }

    /* ============== FILTRE + RECHERCHE ============== */

    @FXML
    public void onChercher() { renderCards(); }

    private List<Cours> applyFilter() {
        int tab = tabFilter.getSelectionModel().getSelectedIndex();
        String q = tfSearch.getText() == null ? "" : tfSearch.getText().trim().toLowerCase();
        return currentCours.stream()
                .filter(c -> {
                    String st = c.getStatut_cours() == null ? "" : c.getStatut_cours().toUpperCase();
                    if (tab == 1 && !"OUVERT".equals(st))   return false;
                    if (tab == 2 && !"FERME".equals(st))    return false;
                    if (tab == 3 && !"ARCHIVE".equals(st))  return false;
                    if (q.isEmpty()) return true;
                    return contains(c.getCode_cours(), q)
                            || contains(c.getTitre_cours(), q)
                            || contains(c.getDescription_cours(), q)
                            || contains(c.getMatiere_nom(), q)
                            || contains(c.getClasse_nom(), q);
                })
                .collect(Collectors.toList());
    }

    /* ============== RENDU CARTES ============== */

    private void renderCards() {
        List<Cours> list = applyFilter();
        cardsPane.getChildren().clear();
        if (list.isEmpty()) {
            lblEmpty.setVisible(false); lblEmpty.setManaged(false);
            if (emptyStateBox != null) { emptyStateBox.setVisible(true); emptyStateBox.setManaged(true); }
            return;
        }
        lblEmpty.setVisible(false); lblEmpty.setManaged(false);
        if (emptyStateBox != null) { emptyStateBox.setVisible(false); emptyStateBox.setManaged(false); }

        int delay = 0;
        for (Cours c : list) {
            VBox card = buildCard(c);

            // Animation d'apparition progressive
            card.setOpacity(0);
            card.setScaleX(0.95);
            card.setScaleY(0.95);

            FadeTransition ft = new FadeTransition(Duration.millis(350), card);
            ft.setFromValue(0);
            ft.setToValue(1);
            ft.setDelay(Duration.millis(delay));

            ScaleTransition st = new ScaleTransition(Duration.millis(350), card);
            st.setFromX(0.95);
            st.setFromY(0.95);
            st.setToX(1);
            st.setToY(1);
            st.setDelay(Duration.millis(delay));

            cardsPane.getChildren().add(card);
            ft.play();
            st.play();

            delay += 60;
        }
    }

    private VBox buildCard(Cours c) {
        VBox card = new VBox();
        card.setPrefWidth(300);
        card.setMaxWidth(300);

        String defaultCardStyle = "-fx-background-color: #13131f; -fx-background-radius: 14; "
                + "-fx-border-color: #1e1e2e; -fx-border-radius: 14; -fx-border-width: 1; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.35), 10, 0, 0, 3);";
        String hoverCardStyle = "-fx-background-color: #17172a; -fx-background-radius: 14; "
                + "-fx-border-color: rgba(139,92,246,0.5); -fx-border-radius: 14; -fx-border-width: 1; "
                + "-fx-effect: dropshadow(gaussian, rgba(124,58,237,0.3), 16, 0, 0, 5);";

        card.setStyle(defaultCardStyle);
        card.setOnMouseEntered(e -> card.setStyle(hoverCardStyle));
        card.setOnMouseExited(e -> card.setStyle(defaultCardStyle));

        // ---- Image header with gradient overlay ----
        StackPane imageWrap = new StackPane();
        imageWrap.setPrefHeight(140);
        imageWrap.setMaxHeight(140);
        imageWrap.setMinHeight(140);

        String matiereColor = StatusUtils.colorByMatiere(c.getMatiere_nom());
        imageWrap.setStyle("-fx-background-color: linear-gradient(to bottom right, " + matiereColor + ", "
                + matiereColor + "cc); -fx-background-radius: 14 14 0 0;");

        if (c.getImage_path() != null && !c.getImage_path().isBlank()) {
            File f = new File(c.getImage_path());
            if (f.exists()) {
                try {
                    ImageView iv = new ImageView(new Image(f.toURI().toString(), 300, 140, false, true));
                    iv.setFitWidth(300);
                    iv.setFitHeight(140);
                    iv.setPreserveRatio(false);
                    iv.setStyle("-fx-opacity: 0.85;");
                    imageWrap.getChildren().add(iv);
                } catch (Exception ignored) {}
            }
        }
        if (imageWrap.getChildren().isEmpty()) {
            // No image → show large icon with glass background
            Label icon = new Label("📚");
            icon.setStyle("-fx-font-size: 44;");
            imageWrap.getChildren().add(icon);
        }

        // Gradient overlay at bottom of image
        Region gradientOverlay = new Region();
        gradientOverlay.setStyle("-fx-background-color: linear-gradient(to top, #13131f, transparent); "
                + "-fx-background-radius: 0 0 0 0;");
        gradientOverlay.setMinHeight(50);
        gradientOverlay.setMaxHeight(50);
        StackPane.setAlignment(gradientOverlay, Pos.BOTTOM_CENTER);
        imageWrap.getChildren().add(gradientOverlay);

        // Badge statut en overlay (top right)
        Label statutBadge = new Label(StatusUtils.libelleStatutCours(c.getStatut_cours()));
        statutBadge.setStyle("-fx-font-size: 10; -fx-font-weight: bold; "
                + "-fx-text-fill: white; -fx-padding: 4 12; -fx-background-radius: 8; "
                + "-fx-background-color: " + StatusUtils.colorStatutCours(c.getStatut_cours()) + ";"
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 4, 0, 0, 1);");
        StackPane.setAlignment(statutBadge, Pos.TOP_RIGHT);
        StackPane.setMargin(statutBadge, new javafx.geometry.Insets(10, 10, 0, 0));
        imageWrap.getChildren().add(statutBadge);

        // Code badge (top left)
        if (c.getCode_cours() != null && !c.getCode_cours().isBlank()) {
            Label codeBadge = new Label(c.getCode_cours());
            codeBadge.setStyle("-fx-font-size: 9; -fx-font-weight: bold; "
                    + "-fx-text-fill: rgba(255,255,255,0.9); -fx-padding: 3 10; -fx-background-radius: 8; "
                    + "-fx-background-color: rgba(0,0,0,0.4);");
            StackPane.setAlignment(codeBadge, Pos.TOP_LEFT);
            StackPane.setMargin(codeBadge, new javafx.geometry.Insets(10, 0, 0, 10));
            imageWrap.getChildren().add(codeBadge);
        }

        // ---- Content body ----
        VBox content = new VBox(8);
        content.setStyle("-fx-padding: 16 16 8 16;");

        Label titre = new Label(c.getTitre_cours() != null ? c.getTitre_cours() : "Sans titre");
        titre.setWrapText(true);
        titre.setMaxWidth(270);
        titre.setStyle("-fx-font-size: 15; -fx-font-weight: bold; -fx-text-fill: #f0f0ff;");

        // Tags row (matière + classe)
        HBox tags = new HBox(6);
        tags.setAlignment(Pos.CENTER_LEFT);
        if (c.getMatiere_nom() != null && !c.getMatiere_nom().isBlank()) {
            Label matTag = new Label("📚 " + c.getMatiere_nom());
            matTag.setStyle("-fx-font-size: 10; -fx-text-fill: #a78bfa; "
                    + "-fx-background-color: rgba(139,92,246,0.1); -fx-padding: 3 8; "
                    + "-fx-background-radius: 6;");
            tags.getChildren().add(matTag);
        }
        if (c.getClasse_nom() != null && !c.getClasse_nom().isBlank()) {
            Label clsTag = new Label("🎓 " + c.getClasse_nom());
            clsTag.setStyle("-fx-font-size: 10; -fx-text-fill: #06b6d4; "
                    + "-fx-background-color: rgba(6,182,212,0.1); -fx-padding: 3 8; "
                    + "-fx-background-radius: 6;");
            tags.getChildren().add(clsTag);
        }

        // Teacher + date row
        HBox meta = new HBox(8);
        meta.setAlignment(Pos.CENTER_LEFT);
        Label teacher = new Label("👤 " + (c.getTeacher_nom() != null ? c.getTeacher_nom() : "—"));
        teacher.setStyle("-fx-font-size: 11; -fx-text-fill: #6b6b85;");
        meta.getChildren().add(teacher);
        if (c.getDate_creation() != null) {
            Label dateLabel = new Label("📅 " + c.getDate_creation().toLocalDate().toString());
            dateLabel.setStyle("-fx-font-size: 10; -fx-text-fill: #4a4a6a;");
            meta.getChildren().add(dateLabel);
        }

        content.getChildren().addAll(titre, tags, meta);

        // ---- Separator ----
        Region sep = new Region();
        sep.setStyle("-fx-background-color: #1e1e2e; -fx-pref-height: 1; -fx-margin: 0 14;");
        sep.setMaxHeight(1);

        // ---- Footer actions ----
        HBox footer = new HBox(8);
        footer.setAlignment(Pos.CENTER_LEFT);
        footer.setStyle("-fx-padding: 10 16 14 16;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnFile = new Button("📄 Fichier");
        btnFile.setStyle("-fx-background-color: rgba(99,102,241,0.1); -fx-text-fill: #818cf8; "
                + "-fx-padding: 6 12; -fx-background-radius: 8; -fx-cursor: hand; "
                + "-fx-border-color: rgba(99,102,241,0.2); -fx-border-radius: 8; -fx-font-size: 11;");
        btnFile.setOnAction(e -> ouvrirFichier(c.getFichier_path()));
        if (c.getFichier_path() == null || c.getFichier_path().isBlank()) {
            btnFile.setDisable(true);
            btnFile.setOpacity(0.4);
        }

        Button btnEdit = new Button("✏ Modifier");
        btnEdit.setStyle("-fx-background-color: rgba(139,92,246,0.12); -fx-text-fill: #a78bfa; "
                + "-fx-padding: 6 14; -fx-background-radius: 8; -fx-cursor: hand; "
                + "-fx-border-color: rgba(139,92,246,0.3); -fx-border-radius: 8; -fx-font-size: 11; "
                + "-fx-font-weight: bold;");
        btnEdit.setOnAction(e -> onShowFormDialog(c));

        Button btnDel = new Button("🗑");
        btnDel.setStyle("-fx-background-color: rgba(239,68,68,0.1); -fx-text-fill: #ef4444; "
                + "-fx-padding: 6 10; -fx-background-radius: 8; -fx-cursor: hand; "
                + "-fx-border-color: rgba(239,68,68,0.2); -fx-border-radius: 8; -fx-font-size: 11;");
        btnDel.setOnAction(e -> onSupprimer(c));

        footer.getChildren().addAll(spacer, btnFile, btnEdit, btnDel);

        card.getChildren().addAll(imageWrap, content, sep, footer);
        return card;
    }

    /* ============== FORMULAIRE DIALOG ============== */

    @FXML
    public void onShowFormDialog() { onShowFormDialog(null); }

    private void onShowFormDialog(Cours existing) {
        try {
            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setTitle(existing == null ? "Nouveau cours" : "Modifier cours #" + existing.getId_cours());

            // === HEADER ===
            VBox header = new VBox(4);
            header.setAlignment(Pos.CENTER_LEFT);
            header.setStyle("-fx-background-color: linear-gradient(to right, #7c3aed, #6d28d9); "
                    + "-fx-padding: 20 24; -fx-background-radius: 12 12 0 0;");
            Label headerIcon = new Label(existing == null ? "📚" : "✏️");
            headerIcon.setStyle("-fx-font-size: 28;");
            Label headerTitle = new Label(existing == null ? "Nouveau cours" : "Modifier le cours");
            headerTitle.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: white;");
            Label headerSub = new Label(existing == null
                    ? "Remplissez les informations ci-dessous pour créer un nouveau cours."
                    : "Modifiez les informations du cours #" + existing.getId_cours());
            headerSub.setStyle("-fx-font-size: 11; -fx-text-fill: rgba(255,255,255,0.75);");
            headerSub.setWrapText(true);
            header.getChildren().addAll(new HBox(10, headerIcon, headerTitle), headerSub);

            // === FORM FIELDS ===
            String fieldStyle = "-fx-background-color: #1e1e34; -fx-text-fill: white; "
                    + "-fx-prompt-text-fill: #6b6b85; -fx-background-radius: 8; "
                    + "-fx-border-color: #2a2a4a; -fx-border-radius: 8; -fx-padding: 8 12;";
            String comboStyle = "-fx-background-color: #1e1e34; -fx-background-radius: 8; "
                    + "-fx-border-color: #2a2a4a; -fx-border-radius: 8;";

            TextField tfCode  = new TextField();  tfCode.setPromptText("Ex: ESE.AS-06");  tfCode.setStyle(fieldStyle);
            TextField tfTitre = new TextField();  tfTitre.setPromptText("Titre du cours"); tfTitre.setStyle(fieldStyle);
            TextArea  taDesc  = new TextArea();   taDesc.setPromptText("Décrivez le contenu du cours..."); taDesc.setPrefRowCount(3);
            taDesc.setStyle(fieldStyle + " -fx-control-inner-background: #1e1e34;");
            ComboBox<String>  cbStatut  = new ComboBox<>(FXCollections.observableArrayList("OUVERT","FERME","ARCHIVE"));
            ComboBox<Classe>  cbClasse  = new ComboBox<>(FXCollections.observableArrayList(classeService.afficher()));
            cbStatut.setStyle(comboStyle);  cbClasse.setStyle(comboStyle);

            // Auto-détecte enseignant + matière depuis le profil simulé (pas de sélection manuelle)
            Teacher autoTeacher = teacherService.afficher().stream()
                    .filter(t -> t.getId_t() == SIMULATED_TEACHER_ID)
                    .findFirst().orElse(null);
            Matiere autoMatiere = matiereService.afficher().stream()
                    .filter(m -> m.getId_m() == SIMULATED_MATIERE_ID)
                    .findFirst().orElse(null);

            Label  lblImg = new Label("Aucune image sélectionnée");
            lblImg.setStyle("-fx-text-fill: #6b6b85; -fx-font-size: 11;");
            Label  lblPdf = new Label("Aucun fichier sélectionné");
            lblPdf.setStyle("-fx-text-fill: #6b6b85; -fx-font-size: 11;");

            String fileBtnStyle = "-fx-background-color: rgba(124,58,237,0.15); -fx-text-fill: #a78bfa; "
                    + "-fx-padding: 8 16; -fx-background-radius: 8; -fx-cursor: hand; "
                    + "-fx-border-color: rgba(124,58,237,0.3); -fx-border-radius: 8; -fx-font-size: 11;";
            Button btnImg = new Button("🖼 Choisir image");  btnImg.setStyle(fileBtnStyle);
            Button btnPdf = new Button("📄 Choisir fichier"); btnPdf.setStyle(fileBtnStyle);

            // Suivi des paths
            String[] imgPath = { existing != null ? existing.getImage_path() : null };
            String[] pdfPath = { existing != null ? existing.getFichier_path() : null };
            if (imgPath[0] != null) lblImg.setText("✓ " + new File(imgPath[0]).getName());
            if (pdfPath[0] != null) lblPdf.setText("✓ " + new File(pdfPath[0]).getName());

            btnImg.setOnAction(e -> {
                FileChooser fc = new FileChooser();
                fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images", "*.png","*.jpg","*.jpeg","*.webp"));
                File f = fc.showOpenDialog(null);
                if (f != null) {
                    imgPath[0] = copyToFolder(f, "images");
                    lblImg.setText(imgPath[0] != null ? "✓ " + new File(imgPath[0]).getName() : "(échec)");
                    lblImg.setStyle("-fx-text-fill: #34d399; -fx-font-size: 11;");
                }
            });
            btnPdf.setOnAction(e -> {
                FileChooser fc = new FileChooser();
                fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Documents", "*.pdf","*.ppt","*.pptx","*.doc","*.docx"));
                File f = fc.showOpenDialog(null);
                if (f != null) {
                    pdfPath[0] = copyToFolder(f, "fichiers");
                    lblPdf.setText(pdfPath[0] != null ? "✓ " + new File(pdfPath[0]).getName() : "(échec)");
                    lblPdf.setStyle("-fx-text-fill: #34d399; -fx-font-size: 11;");
                }
            });

            // Build form rows with icon labels
            VBox formBody = new VBox(14);
            formBody.setStyle("-fx-padding: 20 24;");

            // Two-column grid for Code + Statut
            HBox row1 = new HBox(12);
            VBox colCode = makeFormField("📋 Code", tfCode); colCode.setMaxWidth(Double.MAX_VALUE); HBox.setHgrow(colCode, Priority.ALWAYS);
            VBox colStatut = makeFormField("📌 Statut", cbStatut); colStatut.setMaxWidth(Double.MAX_VALUE); HBox.setHgrow(colStatut, Priority.ALWAYS);
            row1.getChildren().addAll(colCode, colStatut);

            VBox rowTitre = makeFormField("📖 Titre du cours", tfTitre);
            VBox rowDesc  = makeFormField("📝 Description", taDesc);

            HBox row2 = new HBox(12);
            VBox colClasse  = makeFormField("🎓 Classe", cbClasse); colClasse.setMaxWidth(Double.MAX_VALUE); HBox.setHgrow(colClasse, Priority.ALWAYS);
            row2.getChildren().addAll(colClasse);

            // Bandeau "auto-rempli" qui montre le prof+matière sans champs modifiables
            Label lblAutoInfo = new Label("👤 Enseignant : "
                    + (autoTeacher != null ? autoTeacher.getPrenom_t() + " " + autoTeacher.getNom_t() : "—")
                    + "    📚 Matière : "
                    + (autoMatiere != null ? autoMatiere.getNom_m() : "—"));
            lblAutoInfo.setStyle("-fx-text-fill: #a78bfa; -fx-font-size: 11; -fx-font-weight: bold; "
                    + "-fx-background-color: rgba(124,58,237,0.10); -fx-padding: 8 14; "
                    + "-fx-background-radius: 8; -fx-border-color: rgba(124,58,237,0.25); "
                    + "-fx-border-radius: 8; -fx-border-width: 1;");

            // File upload section
            HBox fileRow = new HBox(16);
            VBox imgBox = new VBox(6, btnImg, lblImg);
            imgBox.setStyle("-fx-background-color: rgba(124,58,237,0.06); -fx-background-radius: 10; -fx-padding: 12; "
                    + "-fx-border-color: #2a2a4a; -fx-border-radius: 10; -fx-border-style: dashed;");
            imgBox.setMaxWidth(Double.MAX_VALUE); HBox.setHgrow(imgBox, Priority.ALWAYS);
            VBox pdfBox = new VBox(6, btnPdf, lblPdf);
            pdfBox.setStyle("-fx-background-color: rgba(124,58,237,0.06); -fx-background-radius: 10; -fx-padding: 12; "
                    + "-fx-border-color: #2a2a4a; -fx-border-radius: 10; -fx-border-style: dashed;");
            pdfBox.setMaxWidth(Double.MAX_VALUE); HBox.setHgrow(pdfBox, Priority.ALWAYS);
            fileRow.getChildren().addAll(imgBox, pdfBox);

            formBody.getChildren().addAll(row1, rowTitre, row2, lblAutoInfo, rowDesc, fileRow);

            // === ASSEMBLE ===
            VBox dialogContent = new VBox();
            dialogContent.setStyle("-fx-background-color: #12121f; -fx-background-radius: 12;");
            dialogContent.getChildren().addAll(header, formBody);
            dialogContent.setPrefWidth(520);

            // Pré-remplit en édition
            if (existing != null) {
                tfCode.setText(existing.getCode_cours());
                tfTitre.setText(existing.getTitre_cours());
                taDesc.setText(existing.getDescription_cours());
                cbStatut.setValue(existing.getStatut_cours());
                for (Classe x : cbClasse.getItems()) if (x.getId() == existing.getClasse_id())  { cbClasse.setValue(x);  break; }
            } else {
                cbStatut.setValue("OUVERT");
            }

            dialog.getDialogPane().setContent(dialogContent);
            dialog.getDialogPane().setStyle("-fx-background-color: #12121f;");

            ButtonType ok = new ButtonType(existing == null ? "✅ Créer le cours" : "💾 Enregistrer", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(ok, ButtonType.CANCEL);

            // Style the dialog buttons
            dialog.getDialogPane().lookupButton(ok).setStyle(
                    "-fx-background-color: linear-gradient(to right, #7c3aed, #6d28d9); "
                            + "-fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 24; "
                            + "-fx-background-radius: 8; -fx-cursor: hand; -fx-font-size: 13;");
            dialog.getDialogPane().lookupButton(ButtonType.CANCEL).setStyle(
                    "-fx-background-color: rgba(255,255,255,0.06); -fx-text-fill: #a8a8c0; "
                            + "-fx-padding: 10 20; -fx-background-radius: 8; -fx-cursor: hand; -fx-font-size: 12;");

            dialog.showAndWait().ifPresent(bt -> {
                if (bt != ok) return;
                if (tfCode.getText().isBlank() || tfTitre.getText().isBlank()
                        || cbStatut.getValue() == null || cbClasse.getValue() == null) {
                    warn("Code, Titre, Statut et Classe sont obligatoires.");
                    return;
                }
                Cours cours = new Cours(0,
                        tfCode.getText().trim(),
                        tfTitre.getText().trim(),
                        taDesc.getText(),
                        imgPath[0],
                        pdfPath[0],
                        cbStatut.getValue(),
                        cbClasse.getValue().getId(),
                        SIMULATED_MATIERE_ID,
                        SIMULATED_TEACHER_ID);
                try {
                    if (existing == null) {
                        coursService.ajouter(cours);
                        info("✅ Cours créé avec succès.");
                    } else {
                        cours.setId_cours(existing.getId_cours());
                        coursService.modifier(cours);
                        info("✅ Cours modifié avec succès.");
                    }
                    loadAll();
                } catch (Exception e) { showError(e.getMessage()); }
            });
        } catch (Exception e) { showError(e.getMessage()); }
    }

    /** Helper: builds a labeled form field (icon label + control) */
    private VBox makeFormField(String label, javafx.scene.Node control) {
        Label lbl = new Label(label);
        lbl.setStyle("-fx-text-fill: #a8a8c0; -fx-font-size: 11; -fx-font-weight: bold;");
        VBox box = new VBox(5, lbl, control);
        if (control instanceof TextField) ((TextField) control).setMaxWidth(Double.MAX_VALUE);
        if (control instanceof TextArea)  ((TextArea) control).setMaxWidth(Double.MAX_VALUE);
        if (control instanceof ComboBox)  ((ComboBox<?>) control).setMaxWidth(Double.MAX_VALUE);
        return box;
    }

    private void onSupprimer(Cours c) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer le cours \"" + c.getTitre_cours() + "\" ?\n\nCette action est irréversible.",
                ButtonType.YES, ButtonType.NO);
        a.setTitle("Confirmation de suppression");
        a.setHeaderText("🗑 Supprimer le cours");
        a.showAndWait().ifPresent(r -> {
            if (r == ButtonType.YES) {
                try {
                    coursService.supprimer(c.getId_cours());
                    info("✅ Cours supprimé.");
                    loadAll();
                } catch (Exception e) { showError(e.getMessage()); }
            }
        });
    }

    /* ============== FILE I/O ============== */

    private String copyToFolder(File source, String sub) {
        try {
            Path baseDir = Paths.get("cours", sub);
            Files.createDirectories(baseDir);
            String name = System.currentTimeMillis() + "_" + source.getName();
            Path dest = baseDir.resolve(name);
            Files.copy(source.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);
            return dest.toString();
        } catch (Exception e) {
            showError("Erreur copie : " + e.getMessage());
            return null;
        }
    }

    private void ouvrirFichier(String path) {
        if (path == null) return;
        File f = new File(path);
        if (!f.exists()) { showError("Fichier introuvable."); return; }
        try { java.awt.Desktop.getDesktop().open(f); }
        catch (Exception e) { showError("Erreur ouverture : " + e.getMessage()); }
    }

    /* ============== HELPERS ============== */

    private boolean contains(String s, String q) { return s != null && s.toLowerCase().contains(q); }

    private void showError(String msg) { new Alert(Alert.AlertType.ERROR, msg).showAndWait(); }
    private void warn(String msg)      { new Alert(Alert.AlertType.WARNING, msg).showAndWait(); }
    private void info(String msg)      { new Alert(Alert.AlertType.INFORMATION, msg).showAndWait(); }
}
