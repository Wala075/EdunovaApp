package Edunova.Utils.Forum;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Gestionnaire de navigation entre les scènes pour le module Forum.
 */
public class SceneManager {

    public static void naviguer(String fxml, Stage stage, String titre) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    SceneManager.class.getResource("/Fxml/Login/" + fxml));
            Scene scene = new Scene(loader.load());
            stage.setTitle(titre);
            stage.setScene(scene);
            stage.show();
        } catch (Exception e) {
            System.err.println("SceneManager.naviguer: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
