package Edunova.Controller.Cours;
import Edunova.Services.Cours.*;
import Edunova.Entities.*;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MainController {
    @FXML
    private BorderPane rootPane;
    @FXML private VBox sidebar;
    @FXML private VBox       mainContent;
    @FXML private StackPane pageContainer;

    @FXML private Label lblPageTitre;
    @FXML private Label lblPageSousTitre;
    @FXML private Label lblDateHeure;
    @FXML private Label lblUserNom;
    @FXML private Label lblAvatarInitiales;
    @FXML private TextField txtRechercheGlobal;

    @FXML private Button btnMenuDashboard;

    @FXML private Button btnMenuLive;
    @FXML private Button btnMenuPresences;
    @FXML private Button btnMenuEspaceEnseignant;
    @FXML private Button btnMenuEspaceEtudiant;   // peut être null (bouton retiré)
    @FXML private Button btnToggleTheme;

    private boolean darkMode = true;

    // Pour le retour vers le dashboard principal (utilisé par DashboardController user)
    private Parent previousRoot;

    public void setPreviousRoot(Parent root) {
        this.previousRoot = root;
    }

    private static final String NAV_ACTIVE_CLASS = "pro-menu-active";
    private static final String NAV_INACTIVE_CLASS = "pro-menu";

    @FXML
    public void initialize() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        if (lblDateHeure != null) lblDateHeure.setText(LocalDateTime.now().format(fmt));

        // Charge la première vue par défaut (CoursTeacher au lieu du dashboard inexistant)
        Platform.runLater(this::openDashboard);
    }

    /* ============== NAVIGATION ============== */

    @FXML
    public void openDashboard() {
        // Pas de Dashboard.fxml pour le module Cours, on charge l'espace enseignant comme vue d'accueil
        loadView("/Fxml/Login/EspaceEnseignant.fxml", "Tableau de bord — Cours",
                "Cours & Quiz — création et gestion", btnMenuDashboard);
    }



    @FXML
    public void openLiveSessions() {
        loadView("/Fxml/Login/LiveSessions.fxml", "Cours en ligne",
                "Sessions Meet / Zoom", btnMenuLive);
    }

    @FXML
    public void openPresences() {
        loadView("/Fxml/Login/Presences.fxml", "Présences",
                "Suivi des présences étudiants", btnMenuPresences);
    }

    @FXML
    public void openEspaceEnseignant() {
        loadView("/Fxml/Login/EspaceEnseignant.fxml", "Espace Enseignant",
                "Cours & Quiz — création et gestion", btnMenuEspaceEnseignant);
    }

    @FXML
    public void openEspaceEtudiant() {
        loadView("/Fxml/Login/EspaceEtudiant.fxml", "Espace Étudiant",
                "Cours & Quiz — consultation et révision", btnMenuEspaceEtudiant);
    }

    private void loadView(String fxml, String title, String subtitle, Button activeBtn) {
        try {
            URL url = getClass().getResource(fxml);
            if (url == null) {
                System.err.println("FXML introuvable : " + fxml);
                if (lblPageTitre != null) lblPageTitre.setText(title);
                if (lblPageSousTitre != null) lblPageSousTitre.setText(subtitle);
                if (pageContainer != null) pageContainer.getChildren().clear();
                setActive(activeBtn);
                return;
            }
            FXMLLoader loader = new FXMLLoader(url);
            Node node = loader.load();
            pageContainer.getChildren().setAll(node);
            lblPageTitre.setText(title);
            lblPageSousTitre.setText(subtitle);
            setActive(activeBtn);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setActive(Button activeBtn) {
        Button[] all = {btnMenuDashboard, btnMenuLive,
                btnMenuPresences, btnMenuEspaceEnseignant, btnMenuEspaceEtudiant};
        for (Button b : all) {
            if (b != null) {
                b.getStyleClass().removeAll(NAV_ACTIVE_CLASS, NAV_INACTIVE_CLASS);
                b.getStyleClass().add(NAV_INACTIVE_CLASS);
            }
        }
        if (activeBtn != null) {
            activeBtn.getStyleClass().removeAll(NAV_ACTIVE_CLASS, NAV_INACTIVE_CLASS);
            activeBtn.getStyleClass().add(NAV_ACTIVE_CLASS);
        }
    }

    /* ============== TOGGLE DARK / LIGHT ============== */

    @FXML
    public void toggleTheme() {
        darkMode = !darkMode;
        if (rootPane != null) {
            rootPane.getStyleClass().removeAll("root-dark", "root-light");
            rootPane.getStyleClass().add(darkMode ? "root-dark" : "root-light");
        }
        if (btnToggleTheme != null) {
            btnToggleTheme.setText(darkMode ? "Light" : "Dark");
        }
    }

    @FXML
    public void logout() {
        // Si on a un previousRoot (cas d'intégration dans dashboard principal), on y retourne
        if (previousRoot != null && rootPane != null && rootPane.getScene() != null) {
            rootPane.getScene().setRoot(previousRoot);
            return;
        }
        // Sinon, comportement par défaut : fermer la fenêtre
        if (rootPane != null && rootPane.getScene() != null) {
            Stage stage = (Stage) rootPane.getScene().getWindow();
            stage.close();
        }
    }
}
