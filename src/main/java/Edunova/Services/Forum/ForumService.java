package Edunova.Services.Forum;

import Edunova.Entities.ForumPost;
import Edunova.Entities.ForumPost.Statut;
import Edunova.Utils.MyConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ForumService {

    static {
        try (Connection c = MyConnection.getConnection(); Statement s = c.createStatement()) {
            s.executeUpdate("""
                CREATE TABLE IF NOT EXISTS forum_posts (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    titre VARCHAR(500) NOT NULL,
                    contenu TEXT NOT NULL,
                    photo_path VARCHAR(1000),
                    auteur_id INT NOT NULL,
                    auteur_nom VARCHAR(200),
                    auteur_role VARCHAR(50),
                    statut ENUM('EN_ATTENTE','ACCEPTE','REFUSE') DEFAULT 'EN_ATTENTE',
                    date_creation DATETIME DEFAULT CURRENT_TIMESTAMP,
                    date_modif DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
                )""");
        } catch (Exception e) { System.err.println("forum_posts init: " + e.getMessage()); }
    }

    // ── Lecture ──
    public List<ForumPost> getTous() throws Exception {
        return query("SELECT * FROM forum_posts ORDER BY date_creation DESC");
    }

    public List<ForumPost> getApprouves() throws Exception {
        return query("SELECT * FROM forum_posts WHERE statut='ACCEPTE' ORDER BY date_creation DESC");
    }

    public List<ForumPost> getApprouvesPagines(int page, int size) throws Exception {
        return query("SELECT * FROM forum_posts WHERE statut='ACCEPTE' ORDER BY date_creation DESC LIMIT " + size + " OFFSET " + (page * size));
    }

    public List<ForumPost> getParStatut(Statut statut) throws Exception {
        return query("SELECT * FROM forum_posts WHERE statut='" + statut.name() + "' ORDER BY date_creation DESC");
    }

    public List<ForumPost> rechercher(String kw) throws Exception {
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT * FROM forum_posts WHERE titre LIKE ? OR contenu LIKE ? ORDER BY date_creation DESC")) {
            ps.setString(1, "%" + kw + "%");
            ps.setString(2, "%" + kw + "%");
            return map(ps.executeQuery());
        }
    }

    public List<ForumPost> rechercherApprouves(String kw) throws Exception {
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT * FROM forum_posts WHERE statut='ACCEPTE' AND (titre LIKE ? OR contenu LIKE ?) ORDER BY date_creation DESC")) {
            ps.setString(1, "%" + kw + "%");
            ps.setString(2, "%" + kw + "%");
            return map(ps.executeQuery());
        }
    }

    public List<ForumPost> getMesPostsPar(int userId) throws Exception {
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT * FROM forum_posts WHERE auteur_id=? ORDER BY date_creation DESC")) {
            ps.setInt(1, userId);
            return map(ps.executeQuery());
        }
    }

    // ── Compteurs ──
    public int compterTous() throws Exception {
        return count("SELECT COUNT(*) FROM forum_posts");
    }

    public int compterParStatut(Statut s) throws Exception {
        return count("SELECT COUNT(*) FROM forum_posts WHERE statut='" + s.name() + "'");
    }

    public int compterApprouves() throws Exception {
        return count("SELECT COUNT(*) FROM forum_posts WHERE statut='ACCEPTE'");
    }

    // ── Écriture ──
    public void soumettre(ForumPost p) throws Exception {
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO forum_posts(titre,contenu,photo_path,auteur_id,auteur_nom,auteur_role,statut) VALUES(?,?,?,?,?,?,'EN_ATTENTE')")) {
            ps.setString(1, p.getTitre());
            ps.setString(2, p.getContenu());
            ps.setString(3, p.getPhotoPath());
            ps.setInt(4, p.getAuteurId());
            ps.setString(5, p.getAuteurNom());
            ps.setString(6, p.getAuteurRole());
            ps.executeUpdate();
        }
    }

    public void publierAdmin(ForumPost p) throws Exception {
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO forum_posts(titre,contenu,photo_path,auteur_id,auteur_nom,auteur_role,statut) VALUES(?,?,?,?,?,?,'ACCEPTE')")) {
            ps.setString(1, p.getTitre());
            ps.setString(2, p.getContenu());
            ps.setString(3, p.getPhotoPath());
            ps.setInt(4, p.getAuteurId());
            ps.setString(5, p.getAuteurNom());
            ps.setString(6, p.getAuteurRole());
            ps.executeUpdate();
        }
    }

    public void approuver(int id) throws Exception {
        update("UPDATE forum_posts SET statut='ACCEPTE' WHERE id=" + id);
    }

    public void rejeter(int id) throws Exception {
        update("UPDATE forum_posts SET statut='REFUSE' WHERE id=" + id);
    }

    public void supprimer(int id) throws Exception {
        update("DELETE FROM forum_posts WHERE id=" + id);
    }

    public void modifierPost(int id, String titre, String contenu, int auteurId) throws Exception {
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE forum_posts SET titre=?, contenu=?, statut='EN_ATTENTE' WHERE id=? AND auteur_id=?")) {
            ps.setString(1, titre);
            ps.setString(2, contenu);
            ps.setInt(3, id);
            ps.setInt(4, auteurId);
            ps.executeUpdate();
        }
    }

    // ── Helpers ──
    private List<ForumPost> query(String sql) throws Exception {
        try (Connection c = MyConnection.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            return map(rs);
        }
    }

    private List<ForumPost> map(ResultSet rs) throws Exception {
        List<ForumPost> list = new ArrayList<>();
        while (rs.next()) {
            ForumPost p = new ForumPost();
            p.setId(rs.getInt("id"));
            p.setTitre(rs.getString("titre"));
            p.setContenu(rs.getString("contenu"));
            p.setPhotoPath(rs.getString("photo_path"));
            p.setAuteurId(rs.getInt("auteur_id"));
            p.setAuteurNom(rs.getString("auteur_nom"));
            p.setAuteurRole(rs.getString("auteur_role"));
            String st = rs.getString("statut");
            if (st != null) p.setStatut(Statut.valueOf(st));
            Timestamp ts = rs.getTimestamp("date_creation");
            if (ts != null) p.setDateCreation(ts.toLocalDateTime());
            Timestamp tm = rs.getTimestamp("date_modif");
            if (tm != null) p.setDateModif(tm.toLocalDateTime());
            list.add(p);
        }
        return list;
    }

    private int count(String sql) throws Exception {
        try (Connection c = MyConnection.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private void update(String sql) throws Exception {
        try (Connection c = MyConnection.getConnection();
             Statement s = c.createStatement()) {
            s.executeUpdate(sql);
        }
    }
}
