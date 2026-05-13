package Edunova.Services.Cours;
import Edunova.Entities.*;
import Edunova.Utils.MyConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class QuizService {
    private final Connection cnx = MyConnection.getInstance().getCnx();

    /* ====== CRUD QUIZ ====== */

    public void ajouterQuiz(Quiz q) throws SQLException {
        String sql = "INSERT INTO quiz (titre_quiz, description_quiz, duree_minutes, " +
                "cours_id, teacher_id) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, q.getTitre_quiz());
            ps.setString(2, q.getDescription_quiz());
            ps.setInt(3, q.getDuree_minutes());
            ps.setInt(4, q.getCours_id());
            ps.setInt(5, q.getTeacher_id());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) q.setId_quiz(keys.getInt(1));
            }
        }
    }

    public void supprimerQuiz(int id) throws SQLException {
        try (PreparedStatement ps = cnx.prepareStatement("DELETE FROM quiz WHERE id_quiz = ?")) {
            ps.setInt(1, id); ps.executeUpdate();
        }
    }

    public List<Quiz> afficher() throws SQLException {
        String sql = "SELECT q.id_quiz, q.titre_quiz, q.description_quiz, q.duree_minutes, " +
                "q.cours_id, q.teacher_id, q.date_creation, " +
                "c.titre_cours AS cours_titre, " +
                "CONCAT(t.prenom_t,' ',t.nom_t) AS teacher_nom " +
                "FROM quiz q " +
                "LEFT JOIN cours c   ON q.cours_id   = c.id_cours " +
                "LEFT JOIN teacher t ON q.teacher_id = t.id_t " +
                "ORDER BY q.date_creation DESC";
        List<Quiz> list = new ArrayList<>();
        try (Statement st = cnx.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapQuiz(rs));
        }
        return list;
    }

    public List<Quiz> findByCours(int coursId) throws SQLException {
        String sql = "SELECT q.id_quiz, q.titre_quiz, q.description_quiz, q.duree_minutes, " +
                "q.cours_id, q.teacher_id, q.date_creation, " +
                "c.titre_cours AS cours_titre, " +
                "CONCAT(t.prenom_t,' ',t.nom_t) AS teacher_nom " +
                "FROM quiz q " +
                "LEFT JOIN cours c   ON q.cours_id   = c.id_cours " +
                "LEFT JOIN teacher t ON q.teacher_id = t.id_t " +
                "WHERE q.cours_id = ? ORDER BY q.date_creation DESC";
        List<Quiz> list = new ArrayList<>();
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, coursId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapQuiz(rs));
            }
        }
        return list;
    }

    /** Charge un quiz complet avec ses questions et choix. */
    public Quiz loadFull(int quizId) throws SQLException {
        Quiz q = null;
        String sql = "SELECT id_quiz, titre_quiz, description_quiz, duree_minutes, " +
                "cours_id, teacher_id, date_creation FROM quiz WHERE id_quiz = ?";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, quizId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    q = new Quiz(rs.getInt("id_quiz"), rs.getString("titre_quiz"),
                            rs.getString("description_quiz"), rs.getInt("duree_minutes"),
                            rs.getInt("cours_id"), rs.getInt("teacher_id"));
                    Timestamp ts = rs.getTimestamp("date_creation");
                    if (ts != null) q.setDate_creation(ts.toLocalDateTime());
                }
            }
        }
        if (q == null) return null;

        // Charger questions
        String sqlQ = "SELECT id_question, enonce_q, ordre_q FROM question " +
                "WHERE quiz_id = ? ORDER BY ordre_q";
        try (PreparedStatement ps = cnx.prepareStatement(sqlQ)) {
            ps.setInt(1, quizId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Question qq = new Question(rs.getInt("id_question"),
                            rs.getString("enonce_q"), quizId, rs.getInt("ordre_q"));
                    qq.setChoix(loadChoix(qq.getId_question()));
                    q.getQuestions().add(qq);
                }
            }
        }
        return q;
    }

    private List<Choix> loadChoix(int questionId) throws SQLException {
        List<Choix> list = new ArrayList<>();
        String sql = "SELECT id_choix, texte_choix, correct FROM choix WHERE question_id = ?";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, questionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Choix(rs.getInt("id_choix"),
                            rs.getString("texte_choix"),
                            rs.getBoolean("correct"),
                            questionId));
                }
            }
        }
        return list;
    }

    /* ====== CRUD QUESTION ====== */

    public void ajouterQuestion(Question q) throws SQLException {
        String sql = "INSERT INTO question (enonce_q, quiz_id, ordre_q) VALUES (?, ?, ?)";
        try (PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, q.getEnonce_q());
            ps.setInt(2, q.getQuiz_id());
            ps.setInt(3, q.getOrdre_q());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) q.setId_question(keys.getInt(1));
            }
        }
    }

    public void ajouterChoix(Choix c) throws SQLException {
        String sql = "INSERT INTO choix (texte_choix, correct, question_id) VALUES (?, ?, ?)";
        try (PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getTexte_choix());
            ps.setBoolean(2, c.isCorrect());
            ps.setInt(3, c.getQuestion_id());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) c.setId_choix(keys.getInt(1));
            }
        }
    }

    /* ====== Helpers ====== */

    private Quiz mapQuiz(ResultSet rs) throws SQLException {
        Quiz q = new Quiz(rs.getInt("id_quiz"), rs.getString("titre_quiz"),
                rs.getString("description_quiz"), rs.getInt("duree_minutes"),
                rs.getInt("cours_id"), rs.getInt("teacher_id"));
        Timestamp ts = rs.getTimestamp("date_creation");
        if (ts != null) q.setDate_creation(ts.toLocalDateTime());
        q.setCours_titre(rs.getString("cours_titre"));
        q.setTeacher_nom(rs.getString("teacher_nom"));
        return q;
    }
}
