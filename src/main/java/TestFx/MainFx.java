package TestFx;

import Edunova.Config.EnvLoader;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Point d'entrée unifié d'EduNova.
 *
 * Démarrage :
 *   1. Charge le fichier .env (clés API Google OAuth2 / hCaptcha…).
 *   2. Affiche l'écran de connexion (/Fxml/Login/login.fxml).
 *   3. Après authentification, LoginController ouvre le tableau de bord principal
 *      (/Fxml/Login/dashboard.fxml — module Login intégré).
 */
public class MainFx extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/Login/login.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root);
        primaryStage.setTitle("Edunova");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        // Charger .env avant le lancement (clés API, OAuth2, hCaptcha…)
        EnvLoader.load();
        launch(args);
    }
}
