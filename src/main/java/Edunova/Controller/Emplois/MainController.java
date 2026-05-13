package Edunova.Controller.Emplois;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;

public class MainController {
    private static final String LIGHT_CLASS = "light";
    private static final String ACTIVE_CLASS = "pro-menu-active";
    private static final String DEFAULT_CLASS = "pro-menu";

    private static boolean lightMode = false;

    @FXML
    private BorderPane rootPane;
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
    private String vueInitiale = "classes"; // par défaut

    public void setPreviousRoot(Parent root) {
        this.previousRoot = root;
    }

    /** Sélectionne la vue à afficher au démarrage du module (classes, seances, etc.) */
    public void setVueInitiale(String vue) {
        this.vueInitiale = vue;
        // Si on est déjà initialisé, on bascule maintenant
        if (contentArea != null) appliquerVueInitiale();
    }

    @FXML
    public void initialize() {
        appliquerTheme();
        appliquerVueInitiale();
    }

    private void appliquerVueInitiale() {
        if (vueInitiale == null) { chargerListeClasses(); return; }
        switch (vueInitiale) {
            case "seances":   chargerSeances();     break;
            case "liste":     chargerListeClasses();break;
            case "classes":
            default:          chargerListeClasses();break;
        }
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
        rootPane.getStyleClass().removeAll("root-dark", "root-light");
        rootPane.getStyleClass().add(lightMode ? "root-light" : "root-dark");
        if (lblThemeLabel != null) lblThemeLabel.setText(lightMode ? "☀  Mode clair" : "🌓  Mode");
        if (themeToggleBtn != null) themeToggleBtn.setText(lightMode ? "Dark" : "Light");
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
