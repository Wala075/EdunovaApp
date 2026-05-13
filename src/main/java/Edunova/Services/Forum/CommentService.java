package Edunova.Services.Forum;

import Edunova.Utils.MyConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import Edunova.Entities.Comment;

public class CommentService {

    static {
        try (Connection c = MyConnection.getConnection(); Statement s = c.createStatement()) {
            s.executeUpdate("""
                CREATE TABLE IF NOT EXISTS forum_comments (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    post_id INT NOT NULL,
                    auteur_id INT NOT NULL,
                    auteur_nom VARCHAR(200),
                    contenu TEXT NOT NULL,
                    date_creation DATETIME DEFAULT CURRENT_TIMESTAMP
                )""");
        } catch (Exception e) { System.err.println("forum_comments init: " + e.getMessage()); }
    }

    public List<Comment> getByPost(int postId) throws Exception {
        List<Comment> list = new ArrayList<>();
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT * FROM forum_comments WHERE post_id=? ORDER BY date_creation ASC")) {
            ps.setInt(1, postId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Comment cm = new Comment();
                cm.setId(rs.getInt("id"));
                cm.setPostId(rs.getInt("post_id"));
                cm.setAuteurId(rs.getInt("auteur_id"));
                cm.setAuteurNom(rs.getString("auteur_nom"));
                cm.setContenu(rs.getString("contenu"));
                Timestamp ts = rs.getTimestamp("date_creation");
                if (ts != null) cm.setDateCreation(ts.toLocalDateTime());
                list.add(cm);
            }
        }
        return list;
    }

    public void addComment(Comment cm) throws Exception {
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO forum_comments(post_id,auteur_id,auteur_nom,contenu) VALUES(?,?,?,?)")) {
            ps.setInt(1, cm.getPostId());
            ps.setInt(2, cm.getAuteurId());
            ps.setString(3, cm.getAuteurNom());
            ps.setString(4, cm.getContenu());
            ps.executeUpdate();
        }
    }

    public int countComments(int postId) throws Exception {
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COUNT(*) FROM forum_comments WHERE post_id=?")) {
            ps.setInt(1, postId);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
