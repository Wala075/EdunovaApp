package Edunova.Services.Forum;

import Edunova.Utils.MyConnection;
import java.sql.*;

public class LikeService {

    static {
        try (Connection c = MyConnection.getConnection(); Statement s = c.createStatement()) {
            s.executeUpdate("""
                CREATE TABLE IF NOT EXISTS forum_likes (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    post_id INT NOT NULL,
                    user_id INT NOT NULL,
                    date_creation DATETIME DEFAULT CURRENT_TIMESTAMP,
                    UNIQUE KEY unique_like (post_id, user_id)
                )""");
        } catch (Exception e) { System.err.println("forum_likes init: " + e.getMessage()); }
    }

    public int countLikes(int postId) throws Exception {
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COUNT(*) FROM forum_likes WHERE post_id=?")) {
            ps.setInt(1, postId);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public boolean hasLiked(int postId, int userId) throws Exception {
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT 1 FROM forum_likes WHERE post_id=? AND user_id=?")) {
            ps.setInt(1, postId);
            ps.setInt(2, userId);
            return ps.executeQuery().next();
        }
    }

    public void like(int postId, int userId) throws Exception {
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT IGNORE INTO forum_likes(post_id,user_id) VALUES(?,?)")) {
            ps.setInt(1, postId);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    public boolean toggleLike(int postId, int userId) throws Exception {
        if (hasLiked(postId, userId)) {
            try (Connection c = MyConnection.getConnection();
                 PreparedStatement ps = c.prepareStatement(
                         "DELETE FROM forum_likes WHERE post_id=? AND user_id=?")) {
                ps.setInt(1, postId);
                ps.setInt(2, userId);
                ps.executeUpdate();
            }
            return false;
        } else {
            like(postId, userId);
            return true;
        }
    }
}
