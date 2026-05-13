package Edunova.Services.Cours;
import Edunova.Config.AppConfig;
import Edunova.Entities.*;
import Edunova.Utils.MyConnection;

import java.security.SecureRandom;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Base64;

public class AttendanceTokenService {
    private final Connection cnx = MyConnection.getInstance().getCnx();
    private final SecureRandom random = new SecureRandom();

    /** Génère et persiste un token associé à une Seance. */
    public AttendanceToken generateForSeance(int seanceId) throws SQLException {
        return generate(seanceId, null);
    }

    /** Génère et persiste un token associé à une LiveSession. */
    public AttendanceToken generateForLiveSession(int liveSessionId) throws SQLException {
        return generate(null, liveSessionId);
    }

    private AttendanceToken generate(Integer seanceId, Integer liveSessionId) throws SQLException {
        String tokenValue = randomToken();
        int durationMin   = AppConfig.getInt("attendance.token.duration", 10);

        LocalDateTime now    = LocalDateTime.now();
        LocalDateTime expiry = now.plusMinutes(durationMin);

        String sql = "INSERT INTO attendance_token (token, seance_id, live_session_id, " +
                "created_at, expires_at) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, tokenValue);
            if (seanceId != null) ps.setInt(2, seanceId); else ps.setNull(2, Types.INTEGER);
            if (liveSessionId != null) ps.setInt(3, liveSessionId); else ps.setNull(3, Types.INTEGER);
            ps.setTimestamp(4, Timestamp.valueOf(now));
            ps.setTimestamp(5, Timestamp.valueOf(expiry));
            ps.executeUpdate();

            AttendanceToken t = new AttendanceToken(tokenValue, seanceId, liveSessionId, now, expiry);
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) t.setId(keys.getInt(1));
            }
            return t;
        }
    }

    /** Recherche un token actif (non expiré). Retourne null sinon. */
    public AttendanceToken findActiveByValue(String tokenValue) throws SQLException {
        String sql = "SELECT id, token, seance_id, live_session_id, created_at, expires_at " +
                "FROM attendance_token WHERE token = ? AND expires_at > NOW()";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, tokenValue);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                AttendanceToken t = new AttendanceToken();
                t.setId(rs.getInt("id"));
                t.setToken(rs.getString("token"));
                int sId = rs.getInt("seance_id");
                t.setSeance_id(rs.wasNull() ? null : sId);
                int lsId = rs.getInt("live_session_id");
                t.setLive_session_id(rs.wasNull() ? null : lsId);
                t.setCreated_at(rs.getTimestamp("created_at").toLocalDateTime());
                t.setExpires_at(rs.getTimestamp("expires_at").toLocalDateTime());
                return t;
            }
        }
    }

    /**
     * Enregistre la présence d'un élève suite au scan du QR.
     * @param tokenValue token contenu dans l'URL scannée
     * @param studentId  matricule (id_s) de l'élève
     * @return un message lisible pour la page de confirmation côté navigateur
     */
    public String registerPresence(String tokenValue, int studentId) {
        try {
            AttendanceToken t = findActiveByValue(tokenValue);
            if (t == null) return "❌ QR Code invalide ou expiré.";

            // Anti-doublon : si l'élève a déjà pointé pour ce token, on ne ré-insère pas.
            if (alreadyMarked(studentId, t)) {
                return "ℹ️ Vous avez déjà été pointé pour cette séance.";
            }

            // Récupère heure_debut de la séance/live pour décider PRESENT vs RETARD
            LocalTime heureDebut = fetchStartTime(t);
            String statut = decideStatut(heureDebut);

            // INSERT directement — on ne passe pas par PresenceService pour éviter l'event email
            String sql = "INSERT INTO presence (statut_pr, date_presence_pr, heure_arrivee_pr, " +
                    "student_id, seance_id, live_session_id) VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = cnx.prepareStatement(sql)) {
                ps.setString(1, statut);
                ps.setDate(2, Date.valueOf(LocalDate.now()));
                ps.setTime(3, Time.valueOf(LocalTime.now()));
                ps.setInt(4, studentId);
                if (t.getSeance_id() != null) ps.setInt(5, t.getSeance_id());
                else ps.setNull(5, Types.INTEGER);
                if (t.getLive_session_id() != null) ps.setInt(6, t.getLive_session_id());
                else ps.setNull(6, Types.INTEGER);
                ps.executeUpdate();
            }

            return "✅ Pointage enregistré : " + statut;
        } catch (SQLException e) {
            e.printStackTrace();
            return "❌ Erreur serveur : " + e.getMessage();
        }
    }

    /** Supprime tous les tokens expirés (à appeler de temps en temps). */
    public void cleanExpired() {
        try (Statement st = cnx.createStatement()) {
            st.executeUpdate("DELETE FROM attendance_token WHERE expires_at < NOW()");
        } catch (SQLException e) { e.printStackTrace(); }
    }

    /* ====================== Helpers privés ====================== */

    private boolean alreadyMarked(int studentId, AttendanceToken t) throws SQLException {
        String sql;
        if (t.getSeance_id() != null) {
            sql = "SELECT 1 FROM presence WHERE student_id=? AND seance_id=? " +
                    "AND date_presence_pr = CURDATE() LIMIT 1";
        } else {
            sql = "SELECT 1 FROM presence WHERE student_id=? AND live_session_id=? " +
                    "AND date_presence_pr = CURDATE() LIMIT 1";
        }
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, t.getSeance_id() != null ? t.getSeance_id() : t.getLive_session_id());
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    private LocalTime fetchStartTime(AttendanceToken t) throws SQLException {
        String sql = (t.getSeance_id() != null)
                ? "SELECT heure_debut_se AS h FROM seance WHERE id_se = ?"
                : "SELECT heure_debut_ls AS h FROM live_session WHERE id_ls = ?";
        int id = (t.getSeance_id() != null) ? t.getSeance_id() : t.getLive_session_id();
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Time h = rs.getTime("h");
                    return h != null ? h.toLocalTime() : LocalTime.now();
                }
            }
        }
        return LocalTime.now();
    }

    /**
     * Règle simple : PRESENT si arrivée <= heure_debut + 5 min, sinon RETARD.
     */
    private String decideStatut(LocalTime heureDebut) {
        LocalTime now    = LocalTime.now();
        LocalTime limite = heureDebut.plusMinutes(5);
        return now.isAfter(limite) ? "RETARD" : "PRESENT";
    }

    private String randomToken() {
        byte[] buf = new byte[24];
        random.nextBytes(buf);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(buf);
    }
}
