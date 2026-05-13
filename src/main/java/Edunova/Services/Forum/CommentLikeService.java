package Edunova.Services.Forum;

import Edunova.Utils.MyConnection;
import java.sql.*;

public class CommentLikeService {

    static {
        try (Connection c = MyConnection.getConnection(); Statement s = c.createStatement()) {
            s.executeUpdate("""
                CREATE TABLE IF NOT EXISTS forum_comment_likes (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    comment_id INT NOT NULL,
                    user_id INT NOT NULL,
                    date_creation DATETIME DEFAULT CURRENT_TIMESTAMP,
                    UNIQUE KEY unique_cl (comment_id, user_id)
                )""");
        } catch (Exception e) { System.err.println("forum_comment_likes init: " + e.getMessage()); }
    }

    public int countLikes(int commentId) throws Exception {
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COUNT(*) FROM forum_comment_likes WHERE comment_id=?")) {
            ps.setInt(1, commentId);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public boolean hasLiked(int commentId, int userId) throws Exception {
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT 1 FROM forum_comment_likes WHERE comment_id=? AND user_id=?")) {
            ps.setInt(1, commentId);
            ps.setInt(2, userId);
            return ps.executeQuery().next();
        }
    }

    public boolean toggleLike(int commentId, int userId) throws Exception {
        if (hasLiked(commentId, userId)) {
            try (Connection c = MyConnection.getConnection();
                 PreparedStatement ps = c.prepareStatement(
                         "DELETE FROM forum_comment_likes WHERE comment_id=? AND user_id=?")) {
                ps.setInt(1, commentId);
                ps.setInt(2, userId);
                ps.executeUpdate();
            }
            return false;
        } else {
            try (Connection c = MyConnection.getConnection();
                 PreparedStatement ps = c.prepareStatement(
                         "INSERT IGNORE INTO forum_comment_likes(comment_id,user_id) VALUES(?,?)")) {
                ps.setInt(1, commentId);
                ps.setInt(2, userId);
                ps.executeUpdate();
            }
            return true;
        }
    }
}
