package Edunova.Controller.Event;

import Edunova.Entities.Evenement;
import Edunova.Services.Event.EvenementService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

import java.net.URL;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

public class AjouterEvenementController implements Initializable {

    @FXML private ComboBox<String> cbType;
    @FXML private DatePicker       dpDateDebut;
    @FXML private TextField        tfHeureDebut;
    @FXML private DatePicker       dpDateFin;
    @FXML private TextField        tfHeureFin;
    @FXML private ComboBox<String> cbPays;
    @FXML private ComboBox<String> cbRegion;
    @FXML private ComboBox<String> cbIndicatif;
    @FXML private TextField        tfTelephone;
    @FXML private RadioButton      rbGratuit;
    @FXML private RadioButton      rbPayant;
    @FXML private HBox             hboxPrix;
    @FXML private TextField        tfPrix;
    @FXML private TextField        tfCapacite;
    @FXML private TextArea         taDescription;

    private final EvenementService service = new EvenementService();
    private javafx.scene.Parent previousRoot;

    public void setPreviousRoot(javafx.scene.Parent root) { this.previousRoot = root; }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        cbType.getItems().setAll("Réunion", "Sortie", "Examen", "Conférence", "Autre");
        cbType.setValue("Réunion");

        cbPays.getItems().setAll(
            "Tunisie","France","Maroc","Algérie","Belgique","Suisse","Canada","Autre");
        cbPays.setValue("Tunisie");

        cbRegion.getItems().setAll(
            "Tunis","Sfax","Sousse","Monastir","Bizerte","Nabeul","Gabès","Autre");

        cbIndicatif.getItems().setAll("+216","+33","+212","+213","+32","+41","+1");
        cbIndicatif.setValue("+216");

        // Afficher/masquer le champ prix
        rbPayant.setOnAction(e -> { hboxPrix.setVisible(true); hboxPrix.setManaged(true); });
        rbGratuit.setOnAction(e -> { hboxPrix.setVisible(false); hboxPrix.setManaged(false); });
    }

    @FXML private void ajouterEvenement() {
        if (!valider()) return;
        try {
            Evenement ev = construire();
            service.ajouter(ev);
            showAlert(Alert.AlertType.INFORMATION, "Succès", "Événement créé avec succès !");
            retour();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de créer l'événement : " + e.getMessage());
        }
    }

    @FXML private void annuler() { retour(); }
    @FXML private void retour()  { naviguerVersDashboard(); }

    private boolean valider() {
        if (cbType.getValue() == null || cbType.getValue().isBlank()) {
            showAlert(Alert.AlertType.WARNING, "Validation", "Veuillez sélectionner un type."); return false;
        }
        if (dpDateDebut.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Validation", "Veuillez saisir la date de début."); return false;
        }
        if (rbPayant.isSelected()) {
            try { Double.parseDouble(tfPrix.getText().replace(",",".")); }
            catch (NumberFormatException e) {
                showAlert(Alert.AlertType.WARNING, "Validation", "Prix invalide."); return false;
            }
        }
        return true;
    }

    private Evenement construire() {
        Evenement ev = new Evenement();
        ev.setType(cbType.getValue());
        ev.setStatut("Planifie");   // stocké sans accent en base
        ev.setDateDebut(dpDateDebut.getValue());
        ev.setHeureDebut(parseTime(tfHeureDebut.getText()));
        ev.setDateFin(dpDateFin.getValue());
        ev.setHeureFin(parseTime(tfHeureFin.getText()));
        ev.setPays(cbPays.getValue());
        ev.setRegion(cbRegion.getValue());
        String tel = (cbIndicatif.getValue() != null ? cbIndicatif.getValue() : "") +
                     (tfTelephone.getText() != null ? tfTelephone.getText().trim() : "");
        ev.setTelephone(tel.isBlank() ? null : tel);
        ev.setDescription(taDescription.getText());
        ev.setPayant(rbPayant.isSelected());
        if (rbPayant.isSelected()) {
            try { ev.setPrix(Double.parseDouble(tfPrix.getText().replace(",","."))); }
            catch (Exception ignored) {}
        }
        try { ev.setCapacite(Integer.parseInt(tfCapacite.getText().trim())); }
        catch (Exception ignored) { ev.setCapacite(0); }
        return ev;
    }

    private LocalTime parseTime(String s) {
        if (s == null || s.isBlank()) return null;
        try { return LocalTime.parse(s.trim(), DateTimeFormatter.ofPattern("HH:mm")); }
        catch (Exception ignored) { return null; }
    }

    private void naviguerVersDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/Login/Dashboard_Event.fxml"));
            javafx.scene.Parent root = loader.load();
            DashboardController ctrl = loader.getController();
            ctrl.setPreviousRoot(previousRoot);
            cbType.getScene().setRoot(root);
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert a = new Alert(type);
        a.setTitle(title); a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }
}
