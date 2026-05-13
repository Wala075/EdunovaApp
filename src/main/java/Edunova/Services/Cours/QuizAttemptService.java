package Edunova.Services.Cours;
import Edunova.Entities.*;
import Edunova.Utils.MyConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class QuizAttemptService {
    private final Connection cnx = MyConnection.getInstance().getCnx();

    public void ajouter(QuizAttempt a) throws SQLException {
        String sql = "INSERT INTO quiz_attempt (quiz_id, student_id, score, total, duree_seconds) " +
                "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, a.getQuiz_id());
            ps.setInt(2, a.getStudent_id());
            ps.setInt(3, a.getScore());
            ps.setInt(4, a.getTotal());
            ps.setInt(5, a.getDuree_seconds());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) a.setId_attempt(keys.getInt(1));
            }
        }
    }

    public List<QuizAttempt> findByStudent(int studentId) throws SQLException {
        String sql = "SELECT a.id_attempt, a.quiz_id, a.student_id, a.score, a.total, " +
                "a.date_attempt, a.duree_seconds, q.titre_quiz, " +
                "CONCAT(st.prenom_s,' ',st.nom_s) AS student_nom " +
                "FROM quiz_attempt a " +
                "LEFT JOIN quiz q ON a.quiz_id = q.id_quiz " +
                "LEFT JOIN student st ON a.student_id = st.id_s " +
                "WHERE a.student_id = ? ORDER BY a.date_attempt DESC";
        return query(sql, studentId);
    }

    public List<QuizAttempt> findByQuiz(int quizId) throws SQLException {
        String sql = "SELECT a.id_attempt, a.quiz_id, a.student_id, a.score, a.total, " +
                "a.date_attempt, a.duree_seconds, q.titre_quiz, " +
                "CONCAT(st.prenom_s,' ',st.nom_s) AS student_nom " +
                "FROM quiz_attempt a " +
                "LEFT JOIN quiz q ON a.quiz_id = q.id_quiz " +
                "LEFT JOIN student st ON a.student_id = st.id_s " +
                "WHERE a.quiz_id = ? ORDER BY a.score DESC";
        return query(sql, quizId);
    }

    private List<QuizAttempt> query(String sql, int param) throws SQLException {
        List<QuizAttempt> list = new ArrayList<>();
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    QuizAttempt a = new QuizAttempt();
                    a.setId_attempt(rs.getInt("id_attempt"));
                    a.setQuiz_id(rs.getInt("quiz_id"));
                    a.setStudent_id(rs.getInt("student_id"));
                    a.setScore(rs.getInt("score"));
                    a.setTotal(rs.getInt("total"));
                    Timestamp ts = rs.getTimestamp("date_attempt");
                    if (ts != null) a.setDate_attempt(ts.toLocalDateTime());
                    a.setDuree_seconds(rs.getInt("duree_seconds"));
                    a.setQuiz_titre(rs.getString("titre_quiz"));
                    a.setStudent_nom(rs.getString("student_nom"));
                    list.add(a);
                }
            }
        }
        return list;
    }
}
