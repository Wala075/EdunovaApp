package Edunova.Services.Event;

import Edunova.Entities.Evenement;
import Edunova.Utils.MyConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Service CRUD pour la table `evenement`.
 *
 * Robustesse encodage : les valeurs de statut stockées en base peuvent être
 * "Planifie" ou "Planifié" selon l'encodage du client MySQL utilisé lors de
 * l'insertion. On normalise à la lecture via normaliserStatut() et on stocke
 * toujours sans accent pour éviter tout problème de collation.
 */
public class EvenementService {

    // Valeurs normalisées stockées en base (sans accents → pas de pb d'encodage)
    public static final String STATUT_PLANIFIE = "Planifie";
    public static final String STATUT_ANNULE   = "Annule";

    static {
        try (Connection c = MyConnection.getConnection(); Statement s = c.createStatement()) {
            s.executeUpdate(
                "CREATE TABLE IF NOT EXISTS evenement (" +
                "    id            INT AUTO_INCREMENT PRIMARY KEY," +
                "    type          VARCHAR(50)  NOT NULL," +
                "    statut        VARCHAR(30)  NOT NULL DEFAULT 'Planifie'," +
                "    date_debut    DATE         NOT NULL," +
                "    heure_debut   TIME," +
                "    date_fin      DATE," +
                "    heure_fin     TIME," +
                "    pays          VARCHAR(100)," +
                "    region        VARCHAR(100)," +
                "    telephone     VARCHAR(30)," +
                "    description   TEXT," +
                "    payant        TINYINT(1)   NOT NULL DEFAULT 0," +
                "    prix          DOUBLE       NOT NULL DEFAULT 0," +
                "    capacite      INT          NOT NULL DEFAULT 0," +
                "    date_creation DATETIME     DEFAULT CURRENT_TIMESTAMP" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci"
            );
        } catch (Exception e) {
            System.err.println("EvenementService init: " + e.getMessage());
        }
    }

    // ── CREATE ────────────────────────────────────────────────
    public void ajouter(Evenement ev) throws Exception {
        String sql = "INSERT INTO evenement (type,statut,date_debut,heure_debut,date_fin,heure_fin," +
                     "pays,region,telephone,description,payant,prix,capacite) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, ev);
            ps.executeUpdate();
        }
    }

    // ── READ ALL ──────────────────────────────────────────────
    public List<Evenement> getTous() throws Exception {
        return query("SELECT * FROM evenement ORDER BY date_debut ASC");
    }

    public List<Evenement> getPlanifies() throws Exception {
        return query("SELECT * FROM evenement WHERE statut LIKE 'Planifi%' ORDER BY date_debut ASC");
    }

    public List<Evenement> getAnnules() throws Exception {
        return query("SELECT * FROM evenement WHERE statut LIKE 'Annul%' ORDER BY date_debut ASC");
    }

    public List<Evenement> getPayants() throws Exception {
        return query("SELECT * FROM evenement WHERE payant=1 AND statut LIKE 'Planifi%' ORDER BY date_debut ASC");
    }

    public List<Evenement> getParType(String type) throws Exception {
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT * FROM evenement WHERE type=? ORDER BY date_debut ASC")) {
            ps.setString(1, type);
            return map(ps.executeQuery());
        }
    }

    public List<Evenement> getParPays(String pays) throws Exception {
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT * FROM evenement WHERE pays=? ORDER BY date_debut ASC")) {
            ps.setString(1, pays);
            return map(ps.executeQuery());
        }
    }

    public List<Evenement> getParMois(int annee, int mois) throws Exception {
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT * FROM evenement WHERE YEAR(date_debut)=? AND MONTH(date_debut)=? ORDER BY date_debut ASC")) {
            ps.setInt(1, annee);
            ps.setInt(2, mois);
            return map(ps.executeQuery());
        }
    }

    public Evenement getById(int id) throws Exception {
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM evenement WHERE id=?")) {
            ps.setInt(1, id);
            List<Evenement> list = map(ps.executeQuery());
            return list.isEmpty() ? null : list.get(0);
        }
    }

    // ── UPDATE ────────────────────────────────────────────────
    public void modifier(Evenement ev) throws Exception {
        String sql = "UPDATE evenement SET type=?,statut=?,date_debut=?,heure_debut=?,date_fin=?,heure_fin=?," +
                     "pays=?,region=?,telephone=?,description=?,payant=?,prix=?,capacite=? WHERE id=?";
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, ev);
            ps.setInt(14, ev.getId());
            ps.executeUpdate();
        }
    }

    // ── DELETE ────────────────────────────────────────────────
    public void supprimer(int id) throws Exception {
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM evenement WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // ── STATS ─────────────────────────────────────────────────
    public int compterTous() throws Exception {
        return count("SELECT COUNT(*) FROM evenement");
    }

    public int compterPlanifies() throws Exception {
        return count("SELECT COUNT(*) FROM evenement WHERE statut LIKE 'Planifi%'");
    }

    public int compterAnnules() throws Exception {
        return count("SELECT COUNT(*) FROM evenement WHERE statut LIKE 'Annul%'");
    }

    public int compterParType(String type) throws Exception {
        // Normalise le type pour matcher avec ou sans accents
        String typeNorm = normaliserType(type);
        try (Connection c = MyConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COUNT(*) FROM evenement WHERE type=? OR type=?")) {
            ps.setString(1, type);
            ps.setString(2, typeNorm);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /** Nombre d'événements par mois sur les 7 derniers mois */
    public int[] compterParMois7() {
        int[] counts = new int[7];
        LocalDate now = LocalDate.now();
        for (int i = 6; i >= 0; i--) {
            LocalDate m = now.minusMonths(i);
            try {
                counts[6 - i] = count("SELECT COUNT(*) FROM evenement WHERE YEAR(date_debut)="
                        + m.getYear() + " AND MONTH(date_debut)=" + m.getMonthValue());
            } catch (Exception ignored) {}
        }
        return counts;
    }

    /** Liste des pays distincts */
    public List<String> getPaysDisponibles() throws Exception {
        List<String> list = new ArrayList<>();
        try (Connection c = MyConnection.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(
                     "SELECT DISTINCT pays FROM evenement WHERE pays IS NOT NULL AND pays<>'' ORDER BY pays")) {
            while (rs.next()) list.add(rs.getString(1));
        }
        return list;
    }

    // ── Helpers ───────────────────────────────────────────────

    /**
     * Normalise le statut pour le stockage en base (sans accents).
     * "Planifié" → "Planifie", "Annulé" → "Annule"
     */
    public static String normaliserStatut(String statut) {
        if (statut == null) return STATUT_PLANIFIE;
        if (statut.startsWith("Planifi")) return STATUT_PLANIFIE;
        if (statut.startsWith("Annul"))   return STATUT_ANNULE;
        return statut;
    }

    /**
     * Convertit le statut stocké en base vers l'affichage avec accents.
     * "Planifie" → "Planifié", "Annule" → "Annulé"
     */
    public static String afficherStatut(String statut) {
        if (statut == null) return "Planifié";
        if (statut.startsWith("Planifi")) return "Planifié";
        if (statut.startsWith("Annul"))   return "Annulé";
        return statut;
    }

    /**
     * Normalise le type pour le stockage (sans accents).
     */
    public static String normaliserType(String type) {
        if (type == null) return "Autre";
        return switch (type) {
            case "Réunion"    -> "Reunion";
            case "Conférence" -> "Conference";
            default           -> type;
        };
    }

    /**
     * Convertit le type stocké vers l'affichage avec accents.
     */
    public static String afficherType(String type) {
        if (type == null) return "Autre";
        return switch (type) {
            case "Reunion"    -> "Réunion";
            case "Conference" -> "Conférence";
            default           -> type;
        };
    }

    private void bind(PreparedStatement ps, Evenement ev) throws SQLException {
        ps.setString(1, normaliserType(ev.getType()));
        ps.setString(2, normaliserStatut(ev.getStatut()));
        ps.setDate(3, ev.getDateDebut() != null ? Date.valueOf(ev.getDateDebut()) : null);
        ps.setTime(4, ev.getHeureDebut() != null ? Time.valueOf(ev.getHeureDebut()) : null);
        ps.setDate(5, ev.getDateFin() != null ? Date.valueOf(ev.getDateFin()) : null);
        ps.setTime(6, ev.getHeureFin() != null ? Time.valueOf(ev.getHeureFin()) : null);
        ps.setString(7, ev.getPays());
        ps.setString(8, ev.getRegion());
        ps.setString(9, ev.getTelephone());
        ps.setString(10, ev.getDescription());
        ps.setBoolean(11, ev.isPayant());
        ps.setDouble(12, ev.getPrix());
        ps.setInt(13, ev.getCapacite());
    }

    private List<Evenement> query(String sql) throws Exception {
        try (Connection c = MyConnection.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            return map(rs);
        }
    }

    private List<Evenement> map(ResultSet rs) throws Exception {
        List<Evenement> list = new ArrayList<>();
        while (rs.next()) {
            Evenement ev = new Evenement();
            ev.setId(rs.getInt("id"));
            // Afficher avec accents côté Java
            ev.setType(afficherType(rs.getString("type")));
            ev.setStatut(afficherStatut(rs.getString("statut")));
            Date dd = rs.getDate("date_debut");
            if (dd != null) ev.setDateDebut(dd.toLocalDate());
            Time hd = rs.getTime("heure_debut");
            if (hd != null) ev.setHeureDebut(hd.toLocalTime());
            Date df = rs.getDate("date_fin");
            if (df != null) ev.setDateFin(df.toLocalDate());
            Time hf = rs.getTime("heure_fin");
            if (hf != null) ev.setHeureFin(hf.toLocalTime());
            ev.setPays(rs.getString("pays"));
            ev.setRegion(rs.getString("region"));
            ev.setTelephone(rs.getString("telephone"));
            ev.setDescription(rs.getString("description"));
            ev.setPayant(rs.getBoolean("payant"));
            ev.setPrix(rs.getDouble("prix"));
            ev.setCapacite(rs.getInt("capacite"));
            list.add(ev);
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
}
