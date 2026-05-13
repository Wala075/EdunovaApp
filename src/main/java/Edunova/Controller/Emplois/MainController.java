package Edunova.Controller.Emplois;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

public class MainController {
    private static final String LIGHT_CLASS = "light";
    private static final String ACTIVE_CLASS = "menu-btn-active";
    private static final String DEFAULT_CLASS = "menu-btn";

    private static boolean lightMode = false;

    @FXML
    private HBox rootPane;
    @FXML private StackPane contentArea;
    @FXML private Button themeToggleBtn;
    @FXML private Label lblThemeLabel;

    @FXML private Button btnClasses;
    @FXML private Button btnSeances;
    @FXML private Button btnEnvoiEmail;
    @FXML private Button btnEnseignants;
    @FXML private Button btnListeClasses;

    // Pour le retour vers le dashboard principal (utilisé par DashboardController user)
    private Parent previousRoot;

    public void setPreviousRoot(Parent root) {
        this.previousRoot = root;
    }

    @FXML
    public void initialize() {
        appliquerTheme();
        chargerClasses();
    }

    @FXML
    private void chargerClasses() {
        setActive(btnClasses);
        chargerVue("/Fxml/Login/AjouterClasse.fxml");
    }

    @FXML
    private void chargerSeances() {
        setActive(btnSeances);
        chargerVue("/Fxml/Login/AjouterSeance.fxml");
    }

    @FXML
    private void chargerEnvoiEmail() {
        setActive(btnEnvoiEmail);
        chargerVue("/Fxml/Login/EnvoiEmail.fxml");
    }

    @FXML
    private void chargerEmploisEnseignants() {
        setActive(btnEnseignants);
        chargerVue("/Fxml/Login/EmploisEnseignants.fxml");
    }

    @FXML
    private void chargerListeClasses() {
        setActive(btnListeClasses);
        chargerVue("/Fxml/Login/ListeClasses.fxml");
    }

    private void setActive(Button current) {
        Button[] all = {btnClasses, btnSeances, btnEnvoiEmail, btnEnseignants, btnListeClasses};
        for (Button b : all) {
            if (b == null) continue;
            b.getStyleClass().removeAll(ACTIVE_CLASS, DEFAULT_CLASS);
            if (b == current) {
                b.getStyleClass().add(ACTIVE_CLASS);
            } else {
                b.getStyleClass().add(DEFAULT_CLASS);
            }
        }
    }

    @FXML
    private void toggleTheme() {
        lightMode = !lightMode;
        appliquerTheme();
    }

    private void appliquerTheme() {
        if (rootPane == null) return;
        if (lightMode) {
            if (!rootPane.getStyleClass().contains(LIGHT_CLASS)) {
                rootPane.getStyleClass().add(LIGHT_CLASS);
            }
            // Mode clair actif : label "☀ Mode clair", pill "🌙 Dark"
            if (lblThemeLabel != null) lblThemeLabel.setText("☀  Mode clair");
            if (themeToggleBtn != null) themeToggleBtn.setText("🌙  Dark");
        } else {
            rootPane.getStyleClass().remove(LIGHT_CLASS);
            // Mode sombre actif : label "🌙 Mode sombre", pill "★ Light"
            if (lblThemeLabel != null) lblThemeLabel.setText("🌙  Mode sombre");
            if (themeToggleBtn != null) themeToggleBtn.setText("★  Light");
        }
    }

    @FXML
    private void handleDeconnexion() {
        // Si on a un previousRoot (cas d'intégration dans dashboard principal), on y retourne
        if (previousRoot != null && rootPane != null && rootPane.getScene() != null) {
            rootPane.getScene().setRoot(previousRoot);
        }
    }

    private void chargerVue(String fxmlPath) {
        try {
            Parent vue = FXMLLoader.load(getClass().getResource(fxmlPath));
            contentArea.getChildren().setAll(vue);
        } catch (Exception e) {
            System.out.println("Erreur chargement vue: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
