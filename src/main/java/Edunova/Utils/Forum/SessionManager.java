package Edunova.Utils.Forum;

import Edunova.Utils.MyConnection;
import java.sql.*;

/**
 * Gestionnaire de session pour le module Forum.
 * Délègue à la session principale (Edunova.Utils.user.SessionManager).
 */
public class SessionManager {

    public static User getCurrentUser() {
        Edunova.Utils.user.SessionManager sm =
                Edunova.Utils.user.SessionManager.getInstance();
        if (!sm.isLoggedIn()) return null;

        int    userId = sm.getUserId();
        String email  = sm.getEmail();
        String role   = sm.getRole();

        // Récupérer le nom complet depuis la BDD
        String nomComplet = email;
        try (Connection cnx = MyConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(
                     "SELECT prenom_u, nom_u FROM user WHERE id_u = ?")) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String prenom = rs.getString("prenom_u");
                String nom    = rs.getString("nom_u");
                if (prenom != null && nom != null)
                    nomComplet = prenom + " " + nom;
            }
        } catch (Exception ignored) {}

        // Mapper le rôle principal vers le rôle Forum
        String forumRole = switch (role != null ? role : "") {
            case "Administrateur" -> "admin";
            case "Enseignant"     -> "teacher";
            case "Etudiant"       -> "student";
            case "Parent"         -> "parent";
            default               -> "student";
        };

        return new User(userId, email, nomComplet, forumRole);
    }

    public static void logout() {
        Edunova.Utils.user.SessionManager.getInstance().clear();
    }
}
