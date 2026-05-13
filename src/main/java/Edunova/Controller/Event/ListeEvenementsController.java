package Edunova.Controller.Event;

import Edunova.Entities.Evenement;
import Edunova.Services.Event.EvenementService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.net.URL;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

public class ListeEvenementsController implements Initializable {

    // Filtres
    @FXML private ComboBox<String> cbType;
    @FXML private ComboBox<String> cbPays;
    @FXML private ComboBox<String> tfRecherche;   // hidden compat
    @FXML private TextField        tfRechercheTexte; // hidden compat

    // Graphique
    @FXML private Region bar1, bar2, bar3, bar4, bar5, bar6, bar7;
    @FXML private Label  lbMonth1, lbMonth2, lbMonth3, lbMonth4, lbMonth5, lbMonth6, lbMonth7;

    // Liste
    @FXML private VBox   vboxCartes;
    @FXML private Label  lblAucunEvenement;

    // Panneau modification
    @FXML private VBox             panneauModification;
    @FXML private ComboBox<String> editCbType;
    @FXML private ComboBox<String> editCbStatut;
    @FXML private DatePicker       editDpDateDebut;
    @FXML private TextField        editTfHeureDebut;
    @FXML private DatePicker       editDpDateFin;
    @FXML private TextField        editTfHeureFin;
    @FXML private ComboBox<String> editCbPays;
    @FXML private ComboBox<String> editCbRegion;
    @FXML private ComboBox<String> editCbIndicatif;
    @FXML private TextField        editTfTelephone;
    @FXML private TextArea         editTaDescription;
    @FXML private CheckBox         editChkPayant;
    @FXML private Label            editLblPrix;
    @FXML private TextField        editTfCapacite;

    // Compat hidden
    @FXML private TableView<?>         tvEvenements;
    @FXML private TableColumn<?,?>     colType, colDebut, colFin, colLieu, colStatut, colPrix, colMeteo;
    @FXML private javafx.scene.image.ImageView imgQrCode;
    @FXML private Label  lblQrTitre, lblMeteoVille, lblMeteoInfo;
    @FXML private Button btnVoirQr, btnMeteo;

    private final EvenementService service = new EvenementService();
    private javafx.scene.Parent previousRoot;
    private Evenement evenementEnEdition;

    public void setPreviousRoot(javafx.scene.Parent root) { this.previousRoot = root; }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Filtres
        cbType.getItems().setAll("Réunion","Sortie","Examen","Conférence","Autre");
        cbType.setOnAction(e -> filtrer());
        cbPays.setOnAction(e -> filtrer());

        // Panneau modification
        if (editCbType   != null) editCbType.getItems().setAll("Réunion","Sortie","Examen","Conférence","Autre");
        if (editCbStatut != null) editCbStatut.getItems().setAll("Planifié","Annulé");
        if (editCbPays   != null) editCbPays.getItems().setAll("Tunisie","France","Maroc","Algérie","Belgique","Suisse","Canada","Autre");
        if (editCbRegion != null) editCbRegion.getItems().setAll("Tunis","Sfax","Sousse","Monastir","Bizerte","Nabeul","Gabès","Autre");
        if (editCbIndicatif != null) editCbIndicatif.getItems().setAll("+216","+33","+212","+213","+32","+41","+1");

        chargerGraphique();
        chargerPays();
        chargerListe(null, null);
    }

    private void chargerGraphique() {
        int[] counts = service.compterParMois7();
        int max = 1;
        for (int c : counts) if (c > max) max = c;
        Region[] bars = {bar1,bar2,bar3,bar4,bar5,bar6,bar7};
        Label[]  lbls = {lbMonth1,lbMonth2,lbMonth3,lbMonth4,lbMonth5,lbMonth6,lbMonth7};
        LocalDate now = LocalDate.now();
        for (int i = 0; i < 7; i++) {
            double pct = (double) counts[i] / max;
            if (bars[i] != null) bars[i].setPrefHeight(Math.max(8, pct * 100));
            if (lbls[i] != null) {
                LocalDate m = now.minusMonths(6 - i);
                lbls[i].setText(m.getMonth().getDisplayName(TextStyle.SHORT, Locale.FRENCH));
            }
        }
    }

    private void chargerPays() {
        try {
            List<String> pays = service.getPaysDisponibles();
            cbPays.getItems().setAll(pays);
        } catch (Exception ignored) {}
    }

    private void filtrer() {
        String type = cbType.getValue();
        String pays = cbPays.getValue();
        chargerListe(type, pays);
    }

    @FXML private void retour() { naviguerVersDashboard(); }

    @FXML private void ouvrirDossierQr() {}
    @FXML private void actualiserMeteo() {}

    private void chargerListe(String type, String pays) {
        if (vboxCartes == null) return;
        vboxCartes.getChildren().clear();
        try {
            List<Evenement> liste;
            if (type != null && !type.isBlank())
                liste = service.getParType(type);
            else if (pays != null && !pays.isBlank())
                liste = service.getParPays(pays);
            else
                liste = service.getTous();

            if (liste.isEmpty()) {
                if (lblAucunEvenement != null) {
                    lblAucunEvenement.setVisible(true);
                    lblAucunEvenement.setManaged(true);
                    vboxCartes.getChildren().add(lblAucunEvenement);
                }
                return;
            }
            if (lblAucunEvenement != null) {
                lblAucunEvenement.setVisible(false);
                lblAucunEvenement.setManaged(false);
            }
            for (Evenement ev : liste) vboxCartes.getChildren().add(creerCarte(ev));
        } catch (Exception e) {
            Label err = new Label("Erreur de chargement : " + e.getMessage());
            err.setStyle("-fx-text-fill:#ef4444;");
            vboxCartes.getChildren().add(err);
        }
    }

    private HBox creerCarte(Evenement ev) {
        HBox card = new HBox(0);
        card.setStyle("-fx-background-color:white;-fx-background-radius:8px;" +
                "-fx-border-color:#E5E7EB;-fx-border-radius:8px;-fx-border-width:1px;" +
                "-fx-effect:dropshadow(gaussian,rgba(0,0,0,0.05),4,0,0,1);-fx-cursor:hand;");
        card.setMaxWidth(Double.MAX_VALUE);

        // Bande couleur gauche
        Region band = new Region();
        band.setPrefWidth(5);
        band.setStyle("-fx-background-color:" + ev.getTypeColor() + ";-fx-background-radius:8 0 0 8;");

        VBox body = new VBox(4);
        body.setPadding(new Insets(10, 14, 10, 14));
        HBox.setHgrow(body, Priority.ALWAYS);

        HBox top = new HBox(8);
        top.setAlignment(Pos.CENTER_LEFT);
        Label typeLbl = new Label(ev.getTypeEmoji() + " " + ev.getType());
        typeLbl.setStyle("-fx-font-size:12px;-fx-font-weight:700;-fx-text-fill:" + ev.getTypeColor() + ";" +
                "-fx-background-color:" + ev.getTypeBg() + ";-fx-background-radius:20px;-fx-padding:2 8;");
        Label statutLbl = new Label(ev.getStatut());
        statutLbl.setStyle("-fx-font-size:11px;-fx-text-fill:" +
                ("Planifié".equals(ev.getStatut()) ? "#059669" : "#ef4444") + ";" +
                "-fx-background-color:" + ("Planifié".equals(ev.getStatut()) ? "#d1fae5" : "#fee2e2") + ";" +
                "-fx-background-radius:20px;-fx-padding:2 8;");
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        Label prixLbl = new Label(ev.getPrixFormate());
        prixLbl.setStyle("-fx-font-size:13px;-fx-font-weight:700;-fx-text-fill:#7C3AED;");
        top.getChildren().addAll(typeLbl, statutLbl, sp, prixLbl);

        Label dateLbl = new Label("📅 " + ev.getDateDebutFormatee() +
                (ev.getDateFin() != null ? " → " + ev.getDateFinFormatee() : ""));
        dateLbl.setStyle("-fx-font-size:12px;-fx-text-fill:#374151;");

        Label lieuLbl = new Label("📍 " + ev.getLieu());
        lieuLbl.setStyle("-fx-font-size:12px;-fx-text-fill:#6B7280;");

        body.getChildren().addAll(top, dateLbl, lieuLbl);

        // Boutons action
        VBox actions = new VBox(4);
        actions.setAlignment(Pos.CENTER);
        actions.setPadding(new Insets(8));

        Button btnEdit = new Button("✏");
        btnEdit.setStyle("-fx-background-color:#F3E8FF;-fx-text-fill:#7C3AED;-fx-background-radius:6px;" +
                "-fx-font-size:13px;-fx-cursor:hand;-fx-padding:4 8;");
        btnEdit.setOnAction(e -> ouvrirEdition(ev));

        Button btnDel = new Button("🗑");
        btnDel.setStyle("-fx-background-color:#FEE2E2;-fx-text-fill:#ef4444;-fx-background-radius:6px;" +
                "-fx-font-size:13px;-fx-cursor:hand;-fx-padding:4 8;");
        btnDel.setOnAction(e -> supprimer(ev));

        actions.getChildren().addAll(btnEdit, btnDel);
        card.getChildren().addAll(band, body, actions);
        return card;
    }

    private void ouvrirEdition(Evenement ev) {
        evenementEnEdition = ev;
        if (panneauModification == null) return;
        panneauModification.setVisible(true);
        panneauModification.setManaged(true);

        if (editCbType   != null) editCbType.setValue(ev.getType());
        if (editCbStatut != null) editCbStatut.setValue(ev.getStatut());
        if (editDpDateDebut != null) editDpDateDebut.setValue(ev.getDateDebut());
        if (editTfHeureDebut != null) editTfHeureDebut.setText(ev.getHeureDebut() != null ? ev.getHeureDebut().toString() : "");
        if (editDpDateFin != null) editDpDateFin.setValue(ev.getDateFin());
        if (editTfHeureFin != null) editTfHeureFin.setText(ev.getHeureFin() != null ? ev.getHeureFin().toString() : "");
        if (editCbPays   != null) editCbPays.setValue(ev.getPays());
        if (editCbRegion != null) editCbRegion.setValue(ev.getRegion());
        if (editTaDescription != null) editTaDescription.setText(ev.getDescription());
        if (editTfCapacite != null) editTfCapacite.setText(String.valueOf(ev.getCapacite()));
        if (editChkPayant != null) editChkPayant.setSelected(ev.isPayant());
        if (editLblPrix   != null) editLblPrix.setText(ev.isPayant() ? ev.getPrix() + " TND" : "Gratuit");
    }

    @FXML private void fermerPanneau() {
        if (panneauModification != null) {
            panneauModification.setVisible(false);
            panneauModification.setManaged(false);
        }
        evenementEnEdition = null;
    }

    @FXML private void enregistrerModification() {
        if (evenementEnEdition == null) return;
        try {
            if (editCbType   != null && editCbType.getValue()   != null) evenementEnEdition.setType(editCbType.getValue());
            if (editCbStatut != null && editCbStatut.getValue() != null) evenementEnEdition.setStatut(editCbStatut.getValue());
            if (editDpDateDebut != null) evenementEnEdition.setDateDebut(editDpDateDebut.getValue());
            if (editDpDateFin   != null) evenementEnEdition.setDateFin(editDpDateFin.getValue());
            if (editCbPays   != null) evenementEnEdition.setPays(editCbPays.getValue());
            if (editCbRegion != null) evenementEnEdition.setRegion(editCbRegion.getValue());
            if (editTaDescription != null) evenementEnEdition.setDescription(editTaDescription.getText());
            if (editTfCapacite != null) {
                try { evenementEnEdition.setCapacite(Integer.parseInt(editTfCapacite.getText().trim())); }
                catch (Exception ignored) {}
            }
            service.modifier(evenementEnEdition);
            fermerPanneau();
            chargerListe(cbType.getValue(), cbPays.getValue());
            new Alert(Alert.AlertType.INFORMATION, "Événement modifié avec succès !").showAndWait();
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Erreur : " + e.getMessage()).showAndWait();
        }
    }

    private void supprimer(Evenement ev) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer cet événement définitivement ?", ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Confirmation");
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                try {
                    service.supprimer(ev.getId());
                    chargerListe(cbType.getValue(), cbPays.getValue());
                } catch (Exception e) {
                    new Alert(Alert.AlertType.ERROR, "Erreur : " + e.getMessage()).showAndWait();
                }
            }
        });
    }

    private void naviguerVersDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/Login/Dashboard_Event.fxml"));
            javafx.scene.Parent root = loader.load();
            DashboardController ctrl = loader.getController();
            ctrl.setPreviousRoot(previousRoot);
            vboxCartes.getScene().setRoot(root);
        } catch (Exception e) { e.printStackTrace(); }
    }
}
