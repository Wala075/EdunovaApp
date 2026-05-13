package Edunova.Controller.Event;

import Edunova.Entities.Evenement;
import Edunova.Services.Event.EvenementService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

import java.net.URL;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

public class CalendrierController implements Initializable {

    @FXML private Label     lblMoisAnnee;
    @FXML private GridPane  gridCalendrier;

    private final EvenementService service = new EvenementService();
    private YearMonth moisCourant = YearMonth.now();
    private javafx.scene.Parent previousRoot;

    public void setPreviousRoot(javafx.scene.Parent root) { this.previousRoot = root; }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        afficherMois();
    }

    @FXML private void moisPrecedent() { moisCourant = moisCourant.minusMonths(1); afficherMois(); }
    @FXML private void moisSuivant()   { moisCourant = moisCourant.plusMonths(1);  afficherMois(); }
    @FXML private void aujourdhui()    { moisCourant = YearMonth.now();             afficherMois(); }

    @FXML private void fermer() { naviguerVersDashboard(); }

    private void afficherMois() {
        if (lblMoisAnnee != null)
            lblMoisAnnee.setText(moisCourant.getMonth()
                    .getDisplayName(java.time.format.TextStyle.FULL, Locale.FRENCH)
                    .substring(0,1).toUpperCase()
                    + moisCourant.getMonth()
                    .getDisplayName(java.time.format.TextStyle.FULL, Locale.FRENCH)
                    .substring(1)
                    + " " + moisCourant.getYear());

        if (gridCalendrier == null) return;
        gridCalendrier.getChildren().clear();

        List<Evenement> evenements;
        try {
            evenements = service.getParMois(moisCourant.getYear(), moisCourant.getMonthValue());
        } catch (Exception e) {
            evenements = List.of();
        }

        LocalDate premier = moisCourant.atDay(1);
        // Lundi=1 … Dimanche=7 → décalage colonne (0-based)
        int decalage = premier.getDayOfWeek().getValue() - 1;
        int nbJours  = moisCourant.lengthOfMonth();
        LocalDate today = LocalDate.now();

        int col = decalage, row = 0;
        for (int jour = 1; jour <= nbJours; jour++) {
            LocalDate date = moisCourant.atDay(jour);
            final List<Evenement> evDuJour = evenements.stream()
                    .filter(ev -> date.equals(ev.getDateDebut()))
                    .toList();

            VBox cell = new VBox(2);
            cell.setPadding(new Insets(4, 4, 4, 4));
            cell.setAlignment(Pos.TOP_LEFT);
            cell.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

            boolean isToday = date.equals(today);
            boolean isWeekend = date.getDayOfWeek().getValue() >= 6;

            String bg = isToday ? "#EDE9FE" : isWeekend ? "#FAFAFA" : "white";
            String border = isToday ? "#7C3AED" : "#E5E7EB";
            cell.setStyle("-fx-background-color:" + bg + ";-fx-border-color:" + border + ";" +
                    "-fx-border-width:0.5px;");

            Label numLbl = new Label(String.valueOf(jour));
            numLbl.setStyle("-fx-font-size:13px;-fx-font-weight:" + (isToday ? "900" : "600") + ";" +
                    "-fx-text-fill:" + (isToday ? "#7C3AED" : isWeekend ? "#9CA3AF" : "#374151") + ";");
            cell.getChildren().add(numLbl);

            for (Evenement ev : evDuJour) {
                Label evLbl = new Label(ev.getTypeEmoji() + " " + ev.getType());
                evLbl.setMaxWidth(Double.MAX_VALUE);
                evLbl.setStyle("-fx-font-size:10px;-fx-font-weight:600;-fx-text-fill:" + ev.getTypeColor() + ";" +
                        "-fx-background-color:" + ev.getTypeBg() + ";-fx-background-radius:3px;" +
                        "-fx-padding:1 4;-fx-border-color:" + ev.getTypeColor() + ";" +
                        "-fx-border-width:0 0 0 2;-fx-border-radius:0 3 3 0;");
                evLbl.setWrapText(false);
                cell.getChildren().add(evLbl);
            }

            gridCalendrier.add(cell, col, row);
            col++;
            if (col == 7) { col = 0; row++; }
        }
    }

    private void naviguerVersDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/Login/Dashboard_Event.fxml"));
            javafx.scene.Parent root = loader.load();
            DashboardController ctrl = loader.getController();
            ctrl.setPreviousRoot(previousRoot);
            gridCalendrier.getScene().setRoot(root);
        } catch (Exception e) { e.printStackTrace(); }
    }
}
