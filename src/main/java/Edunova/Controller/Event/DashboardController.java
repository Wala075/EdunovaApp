package Edunova.Controller.Event;

import Edunova.Entities.Evenement;
import Edunova.Services.Event.EvenementService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

public class DashboardController implements Initializable {

    @FXML private Label  lbActivityCount;
    @FXML private Label  lbActifs;
    @FXML private Label  lbAnnules;
    @FXML private Label  lblMeteoEmoji2;
    @FXML private Label  lblMeteoTemp2;
    @FXML private Label  lblMeteoHumidite;
    @FXML private Label  lblMeteoVent;
    @FXML private Label  lblMeteoVille2;
    @FXML private VBox   cardsVBox;
    @FXML private VBox   vboxMeteoAlerte;
    @FXML private Label  lblMeteoAlerte;
    @FXML private Label  lblHero;

    // Champs cachés compatibilité
    @FXML private Label lbTotalEvenements;
    @FXML private Label lblActivite;
    @FXML private Label lblRaccourcis;
    @FXML private Label lblShortcutAjouter;
    @FXML private Label lblShortcutListe;
    @FXML private Label lblCardReunion;
    @FXML private Label lblCardSortie;
    @FXML private Label lblCardExamen;
    @FXML private Label lblCardConference;
    @FXML private Label c1Count;
    @FXML private Label c2Count;
    @FXML private Label c3Count;
    @FXML private Label c4Count;
    @FXML private Region bar1, bar2, bar3, bar4, bar5, bar6, bar7;

    private final EvenementService service = new EvenementService();
    private javafx.scene.Parent previousRoot;

    public void setPreviousRoot(javafx.scene.Parent root) { this.previousRoot = root; }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        chargerStats();
        chargerCategories();
        chargerMeteo();
    }

    private void chargerStats() {
        try {
            int total    = service.compterTous();
            int planifies = service.compterPlanifies();
            int annules  = service.compterAnnules();
            if (lbActivityCount != null) lbActivityCount.setText(String.valueOf(total));
            if (lbActifs        != null) lbActifs.setText(String.valueOf(planifies));
            if (lbAnnules       != null) lbAnnules.setText(String.valueOf(annules));
            if (lbTotalEvenements != null) lbTotalEvenements.setText(String.valueOf(total));
        } catch (Exception e) {
            System.err.println("DashboardController.chargerStats: " + e.getMessage());
        }
    }

    private void chargerCategories() {
        if (cardsVBox == null) return;
        cardsVBox.getChildren().clear();
        String[] types  = {"Réunion", "Sortie", "Examen", "Conférence", "Autre"};
        String[] emojis = {"🤝", "🚌", "📝", "🎤", "📅"};
        String[] colors = {"#7C3AED", "#2563EB", "#B45309", "#D97706", "#0EA5E9"};
        String[] bgs    = {"#F3E8FF", "#DBEAFE", "#FEF3C7", "#FFFBEB", "#F0F9FF"};

        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);

        for (int i = 0; i < types.length; i++) {
            final String type = types[i];
            final String emoji = emojis[i];
            final String color = colors[i];
            final String bg = bgs[i];

            VBox card = new VBox(8);
            card.setPadding(new Insets(14, 16, 14, 16));
            card.setStyle("-fx-background-color:" + bg + ";-fx-background-radius:12px;" +
                    "-fx-border-color:" + color + ";-fx-border-radius:12px;-fx-border-width:1.5px;" +
                    "-fx-cursor:hand;");
            HBox.setHgrow(card, Priority.ALWAYS);

            Label emojiLbl = new Label(emoji);
            emojiLbl.setStyle("-fx-font-size:22px;");

            Label typeLbl = new Label(type);
            typeLbl.setStyle("-fx-font-size:13px;-fx-font-weight:700;-fx-text-fill:" + color + ";");

            Label countLbl = new Label("...");
            countLbl.setStyle("-fx-font-size:26px;-fx-font-weight:900;-fx-text-fill:#1F2937;");

            card.getChildren().addAll(emojiLbl, typeLbl, countLbl);
            row.getChildren().add(card);

            // Charger le count en arrière-plan
            Thread t = new Thread(() -> {
                try {
                    int cnt = service.compterParType(type);
                    Platform.runLater(() -> countLbl.setText(String.valueOf(cnt)));
                } catch (Exception ignored) {}
            });
            t.setDaemon(true);
            t.start();

            // Clic → ouvrir liste filtrée
            card.setOnMouseClicked(e -> openListeEvenements());
        }
        cardsVBox.getChildren().add(row);
    }

    private void chargerMeteo() {
        // Météo statique par défaut (pas de clé API requise)
        if (lblMeteoEmoji2  != null) lblMeteoEmoji2.setText("☀");
        if (lblMeteoTemp2   != null) lblMeteoTemp2.setText("28°C");
        if (lblMeteoHumidite != null) lblMeteoHumidite.setText("💧 55%");
        if (lblMeteoVent    != null) lblMeteoVent.setText("💨 15 km/h");
        if (lblMeteoVille2  != null) lblMeteoVille2.setText("Tunis, Tunisie");
    }

    // ── Navigation ────────────────────────────────────────────
    @FXML private void openHome()              { /* déjà sur home */ }
    @FXML private void openAjouterEvenement()  { chargerVue("/Fxml/Login/AjouterEvenement.fxml"); }
    @FXML private void openGestionModifier()   { chargerVue("/Fxml/Login/ListeEvenements.fxml"); }
    @FXML private void openListeEvenements()   { chargerVue("/Fxml/Login/ListeEvenements.fxml"); }
    @FXML private void openCalendrier()        { chargerVue("/Fxml/Login/Calendrier.fxml"); }
    @FXML private void openEspaceParent()      { chargerVue("/Fxml/Login/EspaceParent.fxml"); }

    @FXML private void retourDashboard() {
        if (previousRoot != null && cardsVBox != null && cardsVBox.getScene() != null) {
            cardsVBox.getScene().setRoot(previousRoot);
        }
    }

    private void chargerVue(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            javafx.scene.Parent root = loader.load();
            // Passer previousRoot si le contrôleur le supporte
            Object ctrl = loader.getController();
            if (ctrl instanceof AjouterEvenementController c) c.setPreviousRoot(previousRoot);
            else if (ctrl instanceof ListeEvenementsController c) c.setPreviousRoot(previousRoot);
            else if (ctrl instanceof CalendrierController c) c.setPreviousRoot(previousRoot);
            else if (ctrl instanceof EspaceParentController c) c.setPreviousRoot(previousRoot);
            // Remplacer la scène
            cardsVBox.getScene().setRoot(root);
        } catch (Exception e) {
            System.err.println("DashboardController.chargerVue: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
