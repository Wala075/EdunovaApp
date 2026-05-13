package Edunova.Utils.Forum;

import javafx.scene.Scene;

/**
 * Gestionnaire de thème (clair/sombre) pour le module Forum.
 */
public class ThemeManager {

    private static boolean dark = false;

    public static void appliquer(Scene scene) {
        if (scene == null) return;
        scene.getRoot().setStyle(dark
                ? "-fx-background-color: #0f0f1a;"
                : "-fx-background-color: #f8f8ff;");
    }

    public static boolean toggle(Scene scene) {
        dark = !dark;
        appliquer(scene);
        return dark;
    }

    public static boolean isDark() {
        return dark;
    }
}
