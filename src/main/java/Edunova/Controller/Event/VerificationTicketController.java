package Edunova.Controller.Event;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import java.net.URL;
import java.util.ResourceBundle;

public class VerificationTicketController implements Initializable {

    @FXML private TextField tfTicketId;
    @FXML private TextField tfToken;
    @FXML private VBox      vboxResultat;
    @FXML private Label     lblResultat;
    @FXML private Label     lblDetails;
    @FXML private VBox      vboxAutorise;
    @FXML private VBox      vboxRefuse;

    private javafx.scene.Parent previousRoot;
    public void setPreviousRoot(javafx.scene.Parent root) { this.previousRoot = root; }

    @Override
    public void initialize(URL url, ResourceBundle rb) {}

    @FXML private void verifierDepuisQr() {
        String ticket = tfTicketId.getText().trim();
        String token  = tfToken.getText().trim();

        if (ticket.isBlank()) {
            lblResultat.setText("⚠ Saisissez un numéro de ticket.");
            vboxResultat.setVisible(true);
            vboxAutorise.setVisible(false);
            vboxRefuse.setVisible(false);
            return;
        }

        // Simulation : ticket valide si commence par "T-"
        boolean valide = ticket.startsWith("T-") && !token.isBlank();

        vboxResultat.setVisible(true);
        if (valide) {
            lblResultat.setText("✅ Accès autorisé");
            lblDetails.setText("Ticket : " + ticket);
            vboxAutorise.setVisible(true);
            vboxRefuse.setVisible(false);
        } else {
            lblResultat.setText("❌ Accès refusé");
            lblDetails.setText("Ticket invalide ou token manquant.");
            vboxAutorise.setVisible(false);
            vboxRefuse.setVisible(true);
        }
    }

    @FXML private void reinitialiser() {
        if (tfTicketId != null) tfTicketId.clear();
        if (tfToken    != null) tfToken.clear();
        if (vboxResultat != null) vboxResultat.setVisible(false);
    }

    @FXML private void fermer() {
        if (previousRoot != null && tfTicketId != null && tfTicketId.getScene() != null)
            tfTicketId.getScene().setRoot(previousRoot);
    }
}
