package Edunova.Services.Forum;

import Edunova.Utils.MyConnection;
import java.sql.*;

public class SignalementService {

    static {
        try (Connection c = MyConnection.getConnection(); Statement s = c.createStatement()) {
            s.executeUpdate("""
                CREATE TABLE IF NOT EXISTS forum_signalements (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    post_id INT NOT NULL,
                    user_id INT NOT NULL,
                    raison VARCHAR(500),
                    date_creation DATETIME DEFAULT CURRENT_TIMESTAMP,
                    UNIQUE KEY unique_sig (post_id, user_id)
                )""");
        } catch (Exception e) { System.err.println("forum_signalements init: " + e.getMessage()); }
    }

    public int compterSignalements(int postId) throws Exception {
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COUNT(*) FROM forum_signalements WHERE post_id=?")) {
            ps.setInt(1, postId);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public boolean aDejaSignale(int postId, int userId) throws Exception {
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT 1 FROM forum_signalements WHERE post_id=? AND user_id=?")) {
            ps.setInt(1, postId);
            ps.setInt(2, userId);
            return ps.executeQuery().next();
        }
    }

    public boolean signaler(int postId, int userId, String raison) throws Exception {
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT IGNORE INTO forum_signalements(post_id,user_id,raison) VALUES(?,?,?)")) {
            ps.setInt(1, postId);
            ps.setInt(2, userId);
            ps.setString(3, raison);
            return ps.executeUpdate() > 0;
        }
    }

    public void supprimerSignalements(int postId) throws Exception {
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "DELETE FROM forum_signalements WHERE post_id=?")) {
            ps.setInt(1, postId);
            ps.executeUpdate();
        }
    }
}
