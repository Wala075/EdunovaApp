package Edunova.Services.Forum;

import Edunova.Utils.MyConnection;
import java.sql.*;

public class ReputationService {

    static {
        try (Connection c = MyConnection.getConnection(); Statement s = c.createStatement()) {
            s.executeUpdate("""
                CREATE TABLE IF NOT EXISTS forum_reputation (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    user_id INT NOT NULL UNIQUE,
                    points INT DEFAULT 0
                )""");
        } catch (Exception e) { System.err.println("forum_reputation init: " + e.getMessage()); }
    }

    public int getReputation(int userId) throws Exception {
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT points FROM forum_reputation WHERE user_id=?")) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public void ajouterPoints(int userId, int pts) {
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO forum_reputation(user_id,points) VALUES(?,?) ON DUPLICATE KEY UPDATE points=points+?")) {
            ps.setInt(1, userId);
            ps.setInt(2, pts);
            ps.setInt(3, pts);
            ps.executeUpdate();
        } catch (Exception ignored) {}
    }

    public static String getBadge(int pts) {
        if (pts >= 500) return "🏆 Expert";
        if (pts >= 200) return "⭐ Confirmé";
        if (pts >= 50)  return "🌟 Actif";
        return "🌱 Débutant";
    }

    public static String getBadgeColor(int pts) {
        if (pts >= 500) return "#d97706";
        if (pts >= 200) return "#7c3aed";
        if (pts >= 50)  return "#2563eb";
        return "#6b7280";
    }

    public static String getProgression(int pts) {
        if (pts >= 500) return "Niveau max atteint !";
        if (pts >= 200) return (500 - pts) + " pts → Expert";
        if (pts >= 50)  return (200 - pts) + " pts → Confirmé";
        return (50 - pts) + " pts → Actif";
    }
}
