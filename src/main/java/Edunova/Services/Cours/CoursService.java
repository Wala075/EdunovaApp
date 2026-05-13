package Edunova.Services.Cours;
import Edunova.Entities.*;
import Edunova.Interfaces.IService;
import Edunova.Utils.MyConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CoursService implements IService<Cours>{
    private final Connection cnx = MyConnection.getInstance().getCnx();

    private static final String SELECT_BASE =
            "SELECT c.id_cours, c.code_cours, c.titre_cours, c.description_cours, " +
                    "c.image_path, c.fichier_path, c.statut_cours, " +
                    "c.classe_id, c.matiere_id, c.teacher_id, c.date_creation, " +
                    "cl.nom AS classe_nom, m.nom_m AS matiere_nom, " +
                    "CONCAT(t.prenom_t,' ',t.nom_t) AS teacher_nom " +
                    "FROM cours c " +
                    "LEFT JOIN classe cl  ON c.classe_id  = cl.id " +
                    "LEFT JOIN matiere m  ON c.matiere_id = m.id_m " +
                    "LEFT JOIN teacher t  ON c.teacher_id = t.id_t ";

    /* ============== VALIDATION ============== */

    private void validate(Cours c) {
        if (c.getCode_cours() == null || c.getCode_cours().trim().isEmpty())
            throw new IllegalArgumentException("Le code du cours est obligatoire.");
        if (c.getTitre_cours() == null || c.getTitre_cours().trim().isEmpty())
            throw new IllegalArgumentException("Le titre du cours est obligatoire.");
        if (c.getStatut_cours() == null || c.getStatut_cours().trim().isEmpty())
            throw new IllegalArgumentException("Le statut du cours est obligatoire.");
        if (c.getClasse_id() <= 0)
            throw new IllegalArgumentException("La classe est obligatoire.");
        if (c.getTeacher_id() <= 0)
            throw new IllegalArgumentException("L'enseignant est obligatoire.");
    }

    /* ============== CRUD ============== */

    public void ajouter(Cours c) throws SQLException {
        validate(c);
        String sql = "INSERT INTO cours (code_cours, titre_cours, description_cours, " +
                "image_path, fichier_path, statut_cours, classe_id, matiere_id, teacher_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getCode_cours());
            ps.setString(2, c.getTitre_cours());
            ps.setString(3, c.getDescription_cours());
            ps.setString(4, c.getImage_path());
            ps.setString(5, c.getFichier_path());
            ps.setString(6, c.getStatut_cours());
            ps.setInt(7, c.getClasse_id());
            if (c.getMatiere_id() != null) ps.setInt(8, c.getMatiere_id());
            else ps.setNull(8, Types.INTEGER);
            ps.setInt(9, c.getTeacher_id());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) c.setId_cours(keys.getInt(1));
            }
        }
    }

    public void modifier(Cours c) throws SQLException {
        validate(c);
        String sql = "UPDATE cours SET code_cours=?, titre_cours=?, description_cours=?, " +
                "image_path=?, fichier_path=?, statut_cours=?, classe_id=?, matiere_id=?, " +
                "teacher_id=? WHERE id_cours=?";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, c.getCode_cours());
            ps.setString(2, c.getTitre_cours());
            ps.setString(3, c.getDescription_cours());
            ps.setString(4, c.getImage_path());
            ps.setString(5, c.getFichier_path());
            ps.setString(6, c.getStatut_cours());
            ps.setInt(7, c.getClasse_id());
            if (c.getMatiere_id() != null) ps.setInt(8, c.getMatiere_id());
            else ps.setNull(8, Types.INTEGER);
            ps.setInt(9, c.getTeacher_id());
            ps.setInt(10, c.getId_cours());
            ps.executeUpdate();
        }
    }

    public void supprimer(int id) throws SQLException {
        try (PreparedStatement ps = cnx.prepareStatement("DELETE FROM cours WHERE id_cours = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Cours> afficher() throws SQLException {
        return query(SELECT_BASE + "ORDER BY c.date_creation DESC", null);
    }

    /** Cours d'une classe précise — utilisé par la vue Étudiant. */
    public List<Cours> findByClasse(int classeId) throws SQLException {
        return query(SELECT_BASE + "WHERE c.classe_id = ? ORDER BY c.date_creation DESC", classeId);
    }

    /** Cours créés par un enseignant — utilisé par la vue Enseignant. */
    public List<Cours> findByTeacher(int teacherId) throws SQLException {
        return query(SELECT_BASE + "WHERE c.teacher_id = ? ORDER BY c.date_creation DESC", teacherId);
    }

    /** Compte le nombre total de cours. */
    public int countAll() throws SQLException {
        try (Statement st = cnx.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM cours")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public List<Cours> chercher(String mot) throws SQLException {
        List<Cours> list = new ArrayList<>();
        String sql = SELECT_BASE +
                "WHERE c.code_cours LIKE ? OR c.titre_cours LIKE ? " +
                "OR c.description_cours LIKE ? OR cl.nom LIKE ? OR m.nom_m LIKE ? " +
                "ORDER BY c.date_creation DESC";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            String like = "%" + mot + "%";
            for (int i = 1; i <= 5; i++) ps.setString(i, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    /* ============== IService ============== */

    @Override
    public void addEntity(Cours c) {
        try { ajouter(c); }
        catch (SQLException e) {
            System.err.println("[CoursService] Erreur ajout : " + e.getMessage());
            throw new RuntimeException("Erreur lors de l'ajout du cours", e);
        }
    }

    @Override
    public void deleteEntity(Cours c) {
        try { supprimer(c.getId_cours()); }
        catch (SQLException e) {
            System.err.println("[CoursService] Erreur suppression : " + e.getMessage());
            throw new RuntimeException("Erreur lors de la suppression du cours", e);
        }
    }

    @Override
    public void updateEntity(int id, Cours c) {
        c.setId_cours(id);
        try { modifier(c); }
        catch (SQLException e) {
            System.err.println("[CoursService] Erreur modification : " + e.getMessage());
            throw new RuntimeException("Erreur lors de la modification du cours", e);
        }
    }

    @Override
    public List<Cours> getData() {
        try { return afficher(); }
        catch (SQLException e) {
            System.err.println("[CoursService] Erreur chargement : " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /* ============== privés ============== */

    private List<Cours> query(String sql, Integer param) throws SQLException {
        List<Cours> list = new ArrayList<>();
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            if (param != null) ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    private Cours map(ResultSet rs) throws SQLException {
        Integer matiereId = rs.getObject("matiere_id") != null ? rs.getInt("matiere_id") : null;
        Cours c = new Cours(
                rs.getInt("id_cours"),
                rs.getString("code_cours"),
                rs.getString("titre_cours"),
                rs.getString("description_cours"),
                rs.getString("image_path"),
                rs.getString("fichier_path"),
                rs.getString("statut_cours"),
                rs.getInt("classe_id"),
                matiereId,
                rs.getInt("teacher_id")
        );
        Timestamp ts = rs.getTimestamp("date_creation");
        if (ts != null) c.setDate_creation(ts.toLocalDateTime());
        c.setClasse_nom(rs.getString("classe_nom"));
        c.setMatiere_nom(rs.getString("matiere_nom"));
        c.setTeacher_nom(rs.getString("teacher_nom"));
        return c;
    }
}
