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
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class EspaceParentController implements Initializable {

    @FXML private TextField tfNomParent;
    @FXML private TextField tfEmail;
    @FXML private VBox      vboxEvenements;
    @FXML private Label     lblAucunEvenement;
    @FXML private Label     lblNbEvenements;
    @FXML private VBox      vboxEnfants;
    @FXML private VBox      vboxRecap;
    @FXML private Label     lblTotal;
    @FXML private Label     lblDetailTotal;
    @FXML private Label     lblNbSelectionnes;
    @FXML private TextField tfNumCarte;
    @FXML private Button    btnPayer;
    @FXML private Label     lblStatut;

    private final EvenementService service = new EvenementService();
    private final List<Evenement>  selectionnes = new ArrayList<>();
    private final List<TextField>  champsEnfants = new ArrayList<>();
    private javafx.scene.Parent previousRoot;

    public void setPreviousRoot(javafx.scene.Parent root) { this.previousRoot = root; }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        chargerEvenements();
        ajouterEnfant(); // un champ enfant par défaut
    }

    private void chargerEvenements() {
        if (vboxEvenements == null) return;
        vboxEvenements.getChildren().clear();
        try {
            List<Evenement> payants = service.getPayants();
            if (lblNbEvenements != null)
                lblNbEvenements.setText("(" + payants.size() + " disponible" + (payants.size() > 1 ? "s" : "") + ")");
            if (payants.isEmpty()) {
                if (lblAucunEvenement != null) vboxEvenements.getChildren().add(lblAucunEvenement);
                return;
            }
            for (Evenement ev : payants) vboxEvenements.getChildren().add(creerLigneEvenement(ev));
        } catch (Exception e) {
            Label err = new Label("Erreur : " + e.getMessage());
            err.setStyle("-fx-text-fill:#ef4444;");
            vboxEvenements.getChildren().add(err);
        }
    }

    private HBox creerLigneEvenement(Evenement ev) {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(12, 14, 12, 14));
        row.setStyle("-fx-background-color:white;-fx-background-radius:10px;" +
                "-fx-border-color:#DDD6FE;-fx-border-radius:10px;-fx-border-width:1.5px;");

        CheckBox cb = new CheckBox();
        cb.selectedProperty().addListener((obs, old, sel) -> {
            if (sel) selectionnes.add(ev); else selectionnes.remove(ev);
            majRecap();
        });

        VBox info = new VBox(3);
        HBox.setHgrow(info, Priority.ALWAYS);
        Label titre = new Label(ev.getTypeEmoji() + " " + ev.getType() + " — " + ev.getDateDebutFormatee());
        titre.setStyle("-fx-font-size:14px;-fx-font-weight:700;-fx-text-fill:#1F2937;");
        Label lieu = new Label("📍 " + ev.getLieu());
        lieu.setStyle("-fx-font-size:12px;-fx-text-fill:#6B7280;");
        info.getChildren().addAll(titre, lieu);

        Label prix = new Label(ev.getPrixFormate());
        prix.setStyle("-fx-font-size:16px;-fx-font-weight:700;-fx-text-fill:#7C3AED;");

        row.getChildren().addAll(cb, info, prix);
        return row;
    }

    @FXML private void ajouterEnfant() {
        if (vboxEnfants == null) return;
        TextField tf = new TextField();
        tf.setPromptText("Nom de l'enfant " + (champsEnfants.size() + 1));
        tf.setStyle("-fx-background-color:#F9FAFB;-fx-border-color:#DDD6FE;-fx-border-radius:8px;" +
                "-fx-background-radius:8px;-fx-font-size:13px;-fx-padding:6 10;");
        champsEnfants.add(tf);
        vboxEnfants.getChildren().add(tf);
        majRecap();
    }

    private void majRecap() {
        int nbEnfants = (int) champsEnfants.stream().filter(tf -> !tf.getText().isBlank()).count();
        if (nbEnfants == 0) nbEnfants = Math.max(1, champsEnfants.size());
        double total = selectionnes.stream().mapToDouble(Evenement::getPrix).sum() * nbEnfants;

        if (lblNbSelectionnes != null) lblNbSelectionnes.setText(selectionnes.size() + " sélectionné(s)");
        if (lblTotal != null) lblTotal.setText(String.format("%.2f TND", total));
        if (lblDetailTotal != null)
            lblDetailTotal.setText(selectionnes.size() + " événement(s) x " + nbEnfants + " enfant(s)");

        if (vboxRecap != null) {
            vboxRecap.getChildren().clear();
            if (selectionnes.isEmpty()) {
                Label none = new Label("Aucun événement sélectionné");
                none.setStyle("-fx-font-size:13px;-fx-text-fill:#C4B5FD;-fx-font-style:italic;");
                vboxRecap.getChildren().add(none);
            } else {
                for (Evenement ev : selectionnes) {
                    HBox r = new HBox(8);
                    r.setAlignment(Pos.CENTER_LEFT);
                    Label l = new Label(ev.getTypeEmoji() + " " + ev.getType());
                    l.setStyle("-fx-font-size:13px;-fx-text-fill:#374151;");
                    HBox.setHgrow(l, Priority.ALWAYS);
                    Label p = new Label(ev.getPrixFormate());
                    p.setStyle("-fx-font-size:13px;-fx-font-weight:700;-fx-text-fill:#7C3AED;");
                    r.getChildren().addAll(l, p);
                    vboxRecap.getChildren().add(r);
                }
            }
        }
    }

    @FXML private void confirmerPaiement() {
        if (selectionnes.isEmpty()) {
            if (lblStatut != null) { lblStatut.setText("⚠ Sélectionnez au moins un événement."); lblStatut.setStyle("-fx-text-fill:#D97706;"); }
            return;
        }
        String carte = tfNumCarte != null ? tfNumCarte.getText().replaceAll("\\s","") : "";
        if (carte.isBlank()) {
            if (lblStatut != null) { lblStatut.setText("⚠ Saisissez un numéro de carte."); lblStatut.setStyle("-fx-text-fill:#D97706;"); }
            return;
        }
        // Simulation paiement
        boolean accepte = carte.startsWith("4242");
        if (lblStatut != null) {
            if (accepte) {
                lblStatut.setText("✅ Paiement accepté ! Billets envoyés par email.");
                lblStatut.setStyle("-fx-text-fill:#059669;-fx-font-weight:700;");
            } else {
                lblStatut.setText("❌ Carte refusée. Utilisez 4242 4242 4242 4242.");
                lblStatut.setStyle("-fx-text-fill:#ef4444;");
            }
        }
    }

    @FXML private void retour() { naviguerVersDashboard(); }

    private void naviguerVersDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/Login/Dashboard_Event.fxml"));
            javafx.scene.Parent root = loader.load();
            DashboardController ctrl = loader.getController();
            ctrl.setPreviousRoot(previousRoot);
            (vboxEnfants != null ? vboxEnfants : btnPayer).getScene().setRoot(root);
        } catch (Exception e) { e.printStackTrace(); }
    }
}
