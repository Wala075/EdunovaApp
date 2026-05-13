package Edunova.Utils.Cours;

import javafx.scene.Node;
import javafx.scene.control.*;

import java.net.URL;
import java.util.List;

public class DialogUtils {
    private DialogUtils() {}

    /** Applique le thème pro au dialog donné (charge dark.css + pro.css + style spécifique boutons). */
    public static void applyProTheme(Dialog<?> dialog) {
        if (dialog == null) return;
        applyProTheme(dialog.getDialogPane());
    }

    /** Surcharge directe pour un Alert. */
    public static void applyProTheme(Alert alert) {
        if (alert == null) return;
        applyProTheme(alert.getDialogPane());
    }

    /** Travail réel sur le DialogPane. */
    public static void applyProTheme(DialogPane pane) {
        applyStylesheets(pane);
        styleStandardButtons(pane);
    }

    /** N'attache QUE les stylesheets — utile quand les boutons sont déjà customisés. */
    public static void applyStylesheets(DialogPane pane) {
        if (pane == null) return;
        try {
            URL dark = DialogUtils.class.getResource("/dark.css");
            URL pro  = DialogUtils.class.getResource("/pro.css");
            List<String> sheets = pane.getStylesheets();
            if (dark != null && !sheets.contains(dark.toExternalForm())) {
                sheets.add(dark.toExternalForm());
            }
            if (pro != null && !sheets.contains(pro.toExternalForm())) {
                sheets.add(pro.toExternalForm());
            }
            pane.setStyle("-fx-background-color: #0f0f1f;");
        } catch (Exception e) {
            System.err.println("[DialogUtils] applyStylesheets erreur : " + e.getMessage());
        }
    }

    /** Surcharge pratique pour Dialog. */
    public static void applyStylesheets(Dialog<?> dialog) {
        if (dialog != null) applyStylesheets(dialog.getDialogPane());
    }

    /** Style les boutons standard (Créer/OK/Annuler/Cancel/Yes/No) avec gradient violet. */
    public static void styleStandardButtons(DialogPane pane) {
        if (pane == null) return;
        pane.getButtonTypes().forEach(bt -> {
            Node btnNode = pane.lookupButton(bt);
            if (btnNode instanceof Button) {
                Button b = (Button) btnNode;
                if (bt.getButtonData() == ButtonBar.ButtonData.OK_DONE
                        || bt == ButtonType.OK
                        || bt == ButtonType.YES
                        || bt == ButtonType.APPLY) {
                    b.setStyle("-fx-background-color: linear-gradient(to right, #8b5cf6, #7c3aed); "
                            + "-fx-text-fill: white; -fx-padding: 8 18; -fx-background-radius: 8; "
                            + "-fx-font-weight: bold; -fx-cursor: hand; -fx-font-size: 12;");
                } else if (bt == ButtonType.NO || bt.getButtonData() == ButtonBar.ButtonData.NO) {
                    b.setStyle("-fx-background-color: rgba(239,68,68,0.15); -fx-text-fill: #f87171; "
                            + "-fx-padding: 8 18; -fx-background-radius: 8; -fx-font-weight: bold; "
                            + "-fx-cursor: hand; -fx-border-color: rgba(239,68,68,0.4); "
                            + "-fx-border-radius: 8; -fx-border-width: 1; -fx-font-size: 12;");
                } else {
                    b.setStyle("-fx-background-color: #2a2a3e; -fx-text-fill: #d4d4e0; "
                            + "-fx-padding: 8 18; -fx-background-radius: 8; -fx-font-weight: bold; "
                            + "-fx-cursor: hand; -fx-border-color: #3a3a52; "
                            + "-fx-border-radius: 8; -fx-border-width: 1; -fx-font-size: 12;");
                }
            }
        });
    }
}
