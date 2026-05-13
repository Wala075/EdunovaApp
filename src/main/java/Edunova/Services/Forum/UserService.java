package Edunova.Services.Forum;

import Edunova.Utils.MyConnection;
import java.sql.*;

/**
 * Service pour récupérer les statistiques d'un utilisateur du forum.
 */
public class UserService {

    /**
     * @return int[3] : { totalPosts, acceptedPosts, reputation }
     */
    public int[] getUserStats(int userId) {
        int totalPosts    = 0;
        int acceptedPosts = 0;
        int reputation    = 0;

        try (Connection c = MyConnection.getConnection()) {
            // Total posts
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT COUNT(*) FROM forum_posts WHERE auteur_id=?")) {
                ps.setInt(1, userId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) totalPosts = rs.getInt(1);
            }

            // Accepted posts
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT COUNT(*) FROM forum_posts WHERE auteur_id=? AND statut='ACCEPTE'")) {
                ps.setInt(1, userId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) acceptedPosts = rs.getInt(1);
            }

            // Reputation
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT points FROM forum_reputation WHERE user_id=?")) {
                ps.setInt(1, userId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) reputation = rs.getInt(1);
            }
        } catch (Exception ignored) {}

        return new int[]{ totalPosts, acceptedPosts, reputation };
    }
}
