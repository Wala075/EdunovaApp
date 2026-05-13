package Edunova.Controller.Event;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import java.net.URL;
import java.util.ResourceBundle;

/** Redirige vers ListeEvenements qui intègre la modification inline. */
public class ModifierEvenementController implements Initializable {
    private javafx.scene.Parent previousRoot;
    public void setPreviousRoot(javafx.scene.Parent root) { this.previousRoot = root; }

    @Override
    public void initialize(URL url, ResourceBundle rb) {}

    @FXML private void retour() {
        if (previousRoot != null) {
            try {
                javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                        getClass().getResource("/Fxml/Login/Dashboard_Event.fxml"));
                javafx.scene.Parent root = loader.load();
                DashboardController ctrl = loader.getController();
                ctrl.setPreviousRoot(previousRoot);
                javafx.stage.Stage stage = (javafx.stage.Stage)
                        javafx.stage.Window.getWindows().stream()
                                .filter(w -> w instanceof javafx.stage.Stage && w.isShowing())
                                .findFirst().orElse(null);
                if (stage != null) stage.getScene().setRoot(root);
            } catch (Exception e) { e.printStackTrace(); }
        }
    }
}
