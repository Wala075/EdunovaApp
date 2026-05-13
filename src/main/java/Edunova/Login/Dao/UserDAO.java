package Edunova.Login.Dao;

import Edunova.Utils.MyConnection;
import Edunova.Utils.user.PasswordUtils;
import Edunova.Entities.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    //  READ : tous les utilisateurs
    public List<User> findAll() {
        List<User> list = new ArrayList<>();
        String sql =
                "SELECT u.id_u, u.email_u, u.nom_u, u.prenom_u, " +
                        "       u.telephone_u, u.actif_u, u.role_id, r.nom_r " +
                        "FROM user u " +
                        "JOIN role r ON u.role_id = r.id_r " +
                        "ORDER BY u.nom_u, u.prenom_u";

        try (Connection conn = MyConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(new User(
                        rs.getInt("id_u"),
                        rs.getString("email_u"),
                        rs.getString("nom_u"),
                        rs.getString("prenom_u"),
                        rs.getString("telephone_u"),
                        rs.getBoolean("actif_u"),
                        rs.getInt("role_id"),
                        rs.getString("nom_r")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // CREATE : ajouter un utilisateur
    public boolean insert(User u) {
        return insertAndReturnId(u) > 0;
    }

    /**
     * Insère un utilisateur et renvoie l'id généré (-1 en cas d'échec).
     * Utilisé par l'inscription auto-login pour récupérer l'id du nouveau compte.
     */
    public int insertAndReturnId(User u) {
        String sql =
                "INSERT INTO user (email_u, password_u, nom_u, prenom_u, " +
                        "                  telephone_u, actif_u, role_id) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = MyConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql,
                     java.sql.Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, u.getEmail());
            stmt.setString(2, PasswordUtils.hash(u.getPassword()));
            stmt.setString(3, u.getNom());
            stmt.setString(4, u.getPrenom());
            if (u.getTelephone() == null || u.getTelephone().isEmpty()) {
                stmt.setNull(5, java.sql.Types.VARCHAR);
            } else {
                stmt.setString(5, u.getTelephone());
            }
            stmt.setBoolean(6, u.isActif());
            stmt.setInt(7, u.getRoleId());

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) return keys.getInt(1);
                }
                return 0;
            }
        } catch (SQLException e) {
            System.out.println("ERREUR INSERT : " + e.getMessage());
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * Vérifie qu'un rôle existe dans la table `role` ; le crée sinon.
     * Renvoie l'id du rôle (-1 si erreur SQL).
     * Sans cette étape un nouveau compte aurait role_id=0 et le JOIN du
     * login échouerait ("Aucun compte actif trouvé").
     */
    public int ensureRoleExists(String roleNom) {
        String selectSql = "SELECT id_r FROM role WHERE nom_r = ?";
        try (Connection conn = MyConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(selectSql)) {
            stmt.setString(1, roleNom);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt("id_r");
            }
        } catch (SQLException e) {
            System.err.println("ensureRoleExists/select : " + e.getMessage());
        }
        String insertSql = "INSERT INTO role (nom_r) VALUES (?)";
        try (Connection conn = MyConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(insertSql,
                     java.sql.Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, roleNom);
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("ensureRoleExists/insert : " + e.getMessage());
        }
        return -1;
    }

    /** Recherche un utilisateur par email (renvoie null si introuvable). */
    public User findByEmail(String email) {
        String sql =
                "SELECT u.id_u, u.email_u, u.nom_u, u.prenom_u, " +
                        "       u.telephone_u, u.actif_u, u.role_id, r.nom_r " +
                        "FROM user u " +
                        "JOIN role r ON u.role_id = r.id_r " +
                        "WHERE u.email_u = ?";
        try (Connection conn = MyConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getInt("id_u"),
                            rs.getString("email_u"),
                            rs.getString("nom_u"),
                            rs.getString("prenom_u"),
                            rs.getString("telephone_u"),
                            rs.getBoolean("actif_u"),
                            rs.getInt("role_id"),
                            rs.getString("nom_r")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    //  UPDATE : modifier un utilisateur
    public boolean update(User u) {
        boolean changePassword = u.getPassword() != null
                && !u.getPassword().isEmpty();

        String sql = changePassword
                ? "UPDATE user SET email_u=?, nom_u=?, prenom_u=?, " +
                "telephone_u=?, actif_u=?, role_id=?, password_u=? " +
                "WHERE id_u=?"
                : "UPDATE user SET email_u=?, nom_u=?, prenom_u=?, " +
                "telephone_u=?, actif_u=?, role_id=? " +
                "WHERE id_u=?";

        try (Connection conn = MyConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, u.getEmail());
            stmt.setString(2, u.getNom());
            stmt.setString(3, u.getPrenom());
            stmt.setString(4, u.getTelephone());
            stmt.setBoolean(5, u.isActif());
            stmt.setInt(6, u.getRoleId());

            if (changePassword) {
                stmt.setString(7, PasswordUtils.hash(u.getPassword()));
                stmt.setInt(8, u.getId());
            } else {
                stmt.setInt(7, u.getId());
            }

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // DELETE : supprimer un utilisateur
    public boolean delete(int id) {
        String sql = "DELETE FROM user WHERE id_u = ?";
        try (Connection conn = MyConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    //  SEARCH : rechercher
    public List<User> search(String keyword) {
        List<User> list = new ArrayList<>();
        String sql =
                "SELECT u.id_u, u.email_u, u.nom_u, u.prenom_u, " +
                        "       u.telephone_u, u.actif_u, u.role_id, r.nom_r " +
                        "FROM user u " +
                        "JOIN role r ON u.role_id = r.id_r " +
                        "WHERE u.nom_u LIKE ? OR u.prenom_u LIKE ? OR u.email_u LIKE ? " +
                        "ORDER BY u.nom_u";

        try (Connection conn = MyConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String kw = "%" + keyword + "%";
            stmt.setString(1, kw);
            stmt.setString(2, kw);
            stmt.setString(3, kw);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                list.add(new User(
                        rs.getInt("id_u"),
                        rs.getString("email_u"),
                        rs.getString("nom_u"),
                        rs.getString("prenom_u"),
                        rs.getString("telephone_u"),
                        rs.getBoolean("actif_u"),
                        rs.getInt("role_id"),
                        rs.getString("nom_r")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    //  Récupérer les rôles pour le ComboBox
    public List<String[]> findAllRoles() {
        List<String[]> roles = new ArrayList<>();
        String sql = "SELECT id_r, nom_r FROM role ORDER BY nom_r";

        try (Connection conn = MyConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                roles.add(new String[]{
                        rs.getString("id_r"),
                        rs.getString("nom_r")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return roles;
    }

    // STUDENT STATISTICS
    public int countStudents() {
        String sql = "SELECT COUNT(*) as total FROM user WHERE role_id = (SELECT id_r FROM role WHERE nom_r = 'Etudiant')";
        try (Connection conn = MyConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int countActiveStudents() {
        String sql = "SELECT COUNT(*) as total FROM user WHERE role_id = (SELECT id_r FROM role WHERE nom_r = 'Etudiant') AND actif_u = true";
        try (Connection conn = MyConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int countInactiveStudents() {
        String sql = "SELECT COUNT(*) as total FROM user WHERE role_id = (SELECT id_r FROM role WHERE nom_r = 'Etudiant') AND actif_u = false";
        try (Connection conn = MyConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public List<User> findStudents() {
        List<User> list = new ArrayList<>();
        String sql =
                "SELECT u.id_u, u.email_u, u.nom_u, u.prenom_u, " +
                        "       u.telephone_u, u.actif_u, u.role_id, r.nom_r " +
                        "FROM user u " +
                        "JOIN role r ON u.role_id = r.id_r " +
                        "WHERE r.nom_r = 'Etudiant' " +
                        "ORDER BY u.nom_u, u.prenom_u";

        try (Connection conn = MyConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(new User(
                        rs.getInt("id_u"),
                        rs.getString("email_u"),
                        rs.getString("nom_u"),
                        rs.getString("prenom_u"),
                        rs.getString("telephone_u"),
                        rs.getBoolean("actif_u"),
                        rs.getInt("role_id"),
                        rs.getString("nom_r")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<User> searchStudents(String keyword) {
        List<User> list = new ArrayList<>();
        String sql =
                "SELECT u.id_u, u.email_u, u.nom_u, u.prenom_u, " +
                        "       u.telephone_u, u.actif_u, u.role_id, r.nom_r " +
                        "FROM user u " +
                        "JOIN role r ON u.role_id = r.id_r " +
                        "WHERE r.nom_r = 'Etudiant' AND (u.nom_u LIKE ? OR u.prenom_u LIKE ? OR u.email_u LIKE ?) " +
                        "ORDER BY u.nom_u";

        try (Connection conn = MyConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String kw = "%" + keyword + "%";
            stmt.setString(1, kw);
            stmt.setString(2, kw);
            stmt.setString(3, kw);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                list.add(new User(
                        rs.getInt("id_u"),
                        rs.getString("email_u"),
                        rs.getString("nom_u"),
                        rs.getString("prenom_u"),
                        rs.getString("telephone_u"),
                        rs.getBoolean("actif_u"),
                        rs.getInt("role_id"),
                        rs.getString("nom_r")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // TEACHER STATISTICS
    public int countTeachers() {
        String sql = "SELECT COUNT(*) as total FROM user WHERE role_id = (SELECT id_r FROM role WHERE nom_r = 'Enseignant')";
        try (Connection conn = MyConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int countActiveTeachers() {
        String sql = "SELECT COUNT(*) as total FROM user WHERE role_id = (SELECT id_r FROM role WHERE nom_r = 'Enseignant') AND actif_u = true";
        try (Connection conn = MyConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int countInactiveTeachers() {
        String sql = "SELECT COUNT(*) as total FROM user WHERE role_id = (SELECT id_r FROM role WHERE nom_r = 'Enseignant') AND actif_u = false";
        try (Connection conn = MyConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public List<User> findTeachers() {
        List<User> list = new ArrayList<>();
        String sql =
                "SELECT u.id_u, u.email_u, u.nom_u, u.prenom_u, " +
                        "       u.telephone_u, u.actif_u, u.role_id, r.nom_r " +
                        "FROM user u " +
                        "JOIN role r ON u.role_id = r.id_r " +
                        "WHERE r.nom_r = 'Enseignant' " +
                        "ORDER BY u.nom_u, u.prenom_u";

        try (Connection conn = MyConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(new User(
                        rs.getInt("id_u"),
                        rs.getString("email_u"),
                        rs.getString("nom_u"),
                        rs.getString("prenom_u"),
                        rs.getString("telephone_u"),
                        rs.getBoolean("actif_u"),
                        rs.getInt("role_id"),
                        rs.getString("nom_r")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<User> searchTeachers(String keyword) {
        List<User> list = new ArrayList<>();
        String sql =
                "SELECT u.id_u, u.email_u, u.nom_u, u.prenom_u, " +
                        "       u.telephone_u, u.actif_u, u.role_id, r.nom_r " +
                        "FROM user u " +
                        "JOIN role r ON u.role_id = r.id_r " +
                        "WHERE r.nom_r = 'Enseignant' AND (u.nom_u LIKE ? OR u.prenom_u LIKE ? OR u.email_u LIKE ?) " +
                        "ORDER BY u.nom_u";

        try (Connection conn = MyConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String kw = "%" + keyword + "%";
            stmt.setString(1, kw);
            stmt.setString(2, kw);
            stmt.setString(3, kw);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                list.add(new User(
                        rs.getInt("id_u"),
                        rs.getString("email_u"),
                        rs.getString("nom_u"),
                        rs.getString("prenom_u"),
                        rs.getString("telephone_u"),
                        rs.getBoolean("actif_u"),
                        rs.getInt("role_id"),
                        rs.getString("nom_r")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}