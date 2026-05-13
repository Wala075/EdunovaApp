package Edunova.Services.Forum;

import Edunova.Entities.Notification;
import Edunova.Utils.MyConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NotificationService {

    static {
        try (Connection c = MyConnection.getConnection(); Statement s = c.createStatement()) {
            s.executeUpdate("""
                CREATE TABLE IF NOT EXISTS forum_notifications (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    user_id INT NOT NULL,
                    message TEXT NOT NULL,
                    type VARCHAR(50) DEFAULT 'INFO',
                    lue BOOLEAN DEFAULT FALSE,
                    date_creation DATETIME DEFAULT CURRENT_TIMESTAMP
                )""");
        } catch (Exception e) { System.err.println("forum_notifications init: " + e.getMessage()); }
    }

    public List<Notification> getByUser(int userId) throws Exception {
        List<Notification> list = new ArrayList<>();
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT * FROM forum_notifications WHERE user_id=? ORDER BY date_creation DESC LIMIT 50")) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Notification n = new Notification();
                n.setId(rs.getInt("id"));
                n.setUserId(rs.getInt("user_id"));
                n.setMessage(rs.getString("message"));
                n.setType(rs.getString("type"));
                n.setLue(rs.getBoolean("lue"));
                Timestamp ts = rs.getTimestamp("date_creation");
                if (ts != null) n.setDateCreation(ts.toLocalDateTime());
                list.add(n);
            }
        }
        return list;
    }

    public int compterNonLues(int userId) throws Exception {
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COUNT(*) FROM forum_notifications WHERE user_id=? AND lue=FALSE")) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public void marquerToutesLues(int userId) throws Exception {
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE forum_notifications SET lue=TRUE WHERE user_id=?")) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }

    public void envoyer(int userId, String message, String type) {
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO forum_notifications(user_id,message,type) VALUES(?,?,?)")) {
            ps.setInt(1, userId);
            ps.setString(2, message);
            ps.setString(3, type);
            ps.executeUpdate();
        } catch (Exception ignored) {}
    }

    /** Notifie l'auteur d'un post que son post a été accepté. */
    public void notifierAcceptation(int auteurId, String titrPost) {
        envoyer(auteurId, "✅ Votre post \"" + titrPost + "\" a été accepté par l'admin.", "ACCEPTE");
    }

    /** Notifie l'auteur d'un post que son post a été refusé. */
    public void notifierRefus(int auteurId, String titrePost) {
        envoyer(auteurId, "❌ Votre post \"" + titrePost + "\" a été refusé.", "REFUSE");
    }

    /** Notifie l'auteur d'un post qu'il a reçu un like. */
    public void notifierLike(int auteurId, String likerNom, String titrePost) {
        envoyer(auteurId, "❤ " + likerNom + " a aimé votre post \"" + titrePost + "\".", "LIKE");
    }

    /** Notifie l'auteur d'un post qu'il a reçu un commentaire. */
    public void notifierCommentaire(int auteurId, String commenteurNom, String titrePost) {
        envoyer(auteurId, "💬 " + commenteurNom + " a commenté votre post \"" + titrePost + "\".", "COMMENTAIRE");
    }
}
