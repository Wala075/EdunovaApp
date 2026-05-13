package Edunova.Services.Cours;
import Edunova.Entities.*;
import Edunova.Utils.MyConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AttendanceStatsService {
    private final Connection cnx = MyConnection.getInstance().getCnx();

    public static class Stats {
        public int totalPresent;
        public int totalAbsent;
        public int totalRetard;
        public int totalJustifie;
        public int total;

        /** Vrai taux de présence : (présents + justifiés) / total × 100 */
        public int scoreOver100() {
            if (total == 0) return 100;
            double score = (double)(totalPresent + totalJustifie) / total * 100;
            return (int) Math.round(score);
        }

        /** Taux d'absence réel : absents / total × 100 */
        public int absenceRate() {
            if (total == 0) return 0;
            return (int) Math.round((double) totalAbsent / total * 100);
        }

        /** GOOD ≥ 75%, WARN ≥ 50%, BAD < 50% */
        public String level() {
            int s = scoreOver100();
            if (s >= 75) return "GOOD";
            if (s >= 50) return "WARN";
            return "BAD";
        }
    }

    /**
     * Stats GLOBALES pour une date donnée — alimente les 4 cards en haut
     * de l'écran Présences (Présents / Absents / Retards / Total).
     * Si seanceId / liveSessionId fournis, filtre dessus.
     */
    public Stats forDate(java.time.LocalDate date,
                         Integer seanceId, Integer liveSessionId) throws SQLException {
        StringBuilder sb = new StringBuilder(
                "SELECT " +
                        "SUM(CASE WHEN statut_pr='PRESENT'  THEN 1 ELSE 0 END) AS nb_present, " +
                        "SUM(CASE WHEN statut_pr='ABSENT'   THEN 1 ELSE 0 END) AS nb_absent, " +
                        "SUM(CASE WHEN statut_pr='RETARD'   THEN 1 ELSE 0 END) AS nb_retard, " +
                        "SUM(CASE WHEN statut_pr='JUSTIFIE' THEN 1 ELSE 0 END) AS nb_justifie, " +
                        "COUNT(*) AS total " +
                        "FROM presence WHERE date_presence_pr = ? ");
        if (seanceId      != null) sb.append("AND seance_id = ? ");
        if (liveSessionId != null) sb.append("AND live_session_id = ? ");

        try (PreparedStatement ps = cnx.prepareStatement(sb.toString())) {
            int idx = 1;
            ps.setDate(idx++, java.sql.Date.valueOf(date));
            if (seanceId      != null) ps.setInt(idx++, seanceId);
            if (liveSessionId != null) ps.setInt(idx++, liveSessionId);
            try (ResultSet rs = ps.executeQuery()) {
                Stats st = new Stats();
                if (rs.next()) {
                    st.totalPresent  = rs.getInt("nb_present");
                    st.totalAbsent   = rs.getInt("nb_absent");
                    st.totalRetard   = rs.getInt("nb_retard");
                    st.totalJustifie = rs.getInt("nb_justifie");
                    st.total         = rs.getInt("total");
                }
                return st;
            }
        }
    }

    public Stats forStudent(int studentId) throws SQLException {
        String sql = "SELECT " +
                "SUM(CASE WHEN statut_pr='PRESENT'  THEN 1 ELSE 0 END) AS nb_present, " +
                "SUM(CASE WHEN statut_pr='ABSENT'   THEN 1 ELSE 0 END) AS nb_absent, " +
                "SUM(CASE WHEN statut_pr='RETARD'   THEN 1 ELSE 0 END) AS nb_retard, " +
                "SUM(CASE WHEN statut_pr='JUSTIFIE' THEN 1 ELSE 0 END) AS nb_justifie, " +
                "COUNT(*) AS total " +
                "FROM presence WHERE student_id = ?";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                Stats st = new Stats();
                if (rs.next()) {
                    st.totalPresent  = rs.getInt("nb_present");
                    st.totalAbsent   = rs.getInt("nb_absent");
                    st.totalRetard   = rs.getInt("nb_retard");
                    st.totalJustifie = rs.getInt("nb_justifie");
                    st.total         = rs.getInt("total");
                }
                return st;
            }
        }
    }
}
