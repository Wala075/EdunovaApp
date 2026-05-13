package Edunova.Controller.Event;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import java.net.URL;
import java.util.ResourceBundle;

public class PaiementController implements Initializable {

    @FXML private Label     lblTitreEvenement;
    @FXML private Label     lblDateEvenement;
    @FXML private Label     lblLieuEvenement;
    @FXML private Label     lblMontant;
    @FXML private Label     lblStatutPaiement;
    @FXML private TextField tfNomParent;
    @FXML private TextField tfEmail;
    @FXML private ComboBox<String> cbMethodePaiement;
    @FXML private VBox      vboxCarte;
    @FXML private TextField tfNumCarte;
    @FXML private Label     lblCarteInfo;
    @FXML private Button    btnPayer;
    @FXML private VBox      vboxResultat;
    @FXML private Label     lblTicketId;
    @FXML private Label     lblTicketMessage;
    @FXML private ImageView imgTicketQr;
    @FXML private Button    btnOuvrirTicket;

    private javafx.scene.Parent previousRoot;
    public void setPreviousRoot(javafx.scene.Parent root) { this.previousRoot = root; }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        if (cbMethodePaiement != null)
            cbMethodePaiement.getItems().setAll("Carte bancaire","Virement","Espèces");
        if (cbMethodePaiement != null) cbMethodePaiement.setValue("Carte bancaire");
    }

    @FXML private void confirmerPaiement() {
        String carte = tfNumCarte != null ? tfNumCarte.getText().replaceAll("\\s","") : "";
        boolean accepte = carte.startsWith("4242");
        if (vboxResultat != null) {
            vboxResultat.setVisible(true);
            if (accepte) {
                if (lblTicketId != null) lblTicketId.setText("Ticket #T-" + System.currentTimeMillis() % 10000);
                if (lblTicketMessage != null) lblTicketMessage.setText("Paiement accepté ! Votre billet a été généré.");
                if (lblStatutPaiement != null) { lblStatutPaiement.setText("✅ Payé"); lblStatutPaiement.setStyle("-fx-text-fill:#059669;-fx-font-weight:700;"); }
            } else {
                if (lblTicketId != null) lblTicketId.setText("Paiement refusé");
                if (lblTicketMessage != null) lblTicketMessage.setText("Carte refusée. Utilisez 4242 4242 4242 4242.");
                if (lblStatutPaiement != null) { lblStatutPaiement.setText("❌ Refusé"); lblStatutPaiement.setStyle("-fx-text-fill:#ef4444;-fx-font-weight:700;"); }
            }
        }
    }

    @FXML private void ouvrirTicket() {}
    @FXML private void annuler() { naviguerVersDashboard(); }

    private void naviguerVersDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/Login/Dashboard_Event.fxml"));
            javafx.scene.Parent root = loader.load();
            DashboardController ctrl = loader.getController();
            ctrl.setPreviousRoot(previousRoot);
            btnPayer.getScene().setRoot(root);
        } catch (Exception e) { e.printStackTrace(); }
    }
}
