package Edunova.Utils.Cours;

/**
 * Utilitaire de couleurs et libellés pour les différents statuts du module Cours.
 */
public class StatusUtils {

    // ═══════════ Type de cours (séance) ═══════════
    public static String colorTypeCours(String type) {
        if (type == null) return "#6b6b85";
        return switch (type.toUpperCase()) {
            case "PRESENTIEL" -> "#34d399";
            case "ONLINE"     -> "#60a5fa";
            case "HYBRIDE"    -> "#fbbf24";
            default           -> "#6b6b85";
        };
    }

    // ═══════════ Statut Cours (enseignant) ═══════════
    public static String libelleStatutCours(String statut) {
        if (statut == null) return "Inconnu";
        return switch (statut.toUpperCase()) {
            case "ACTIF", "ACTIVE"       -> "Actif";
            case "ARCHIVE", "ARCHIVED"   -> "Archivé";
            case "BROUILLON", "DRAFT"    -> "Brouillon";
            case "TERMINE", "COMPLETED"  -> "Terminé";
            default                      -> statut;
        };
    }

    public static String colorStatutCours(String statut) {
        if (statut == null) return "#6b6b85";
        return switch (statut.toUpperCase()) {
            case "ACTIF", "ACTIVE"       -> "#34d399";
            case "ARCHIVE", "ARCHIVED"   -> "#fbbf24";
            case "BROUILLON", "DRAFT"    -> "#94a3b8";
            case "TERMINE", "COMPLETED"  -> "#60a5fa";
            default                      -> "#6b6b85";
        };
    }

    // ═══════════ Statut Cours (étudiant) ═══════════
    public static String libelleStatutCoursStudent(String statut) {
        if (statut == null) return "—";
        return switch (statut.toUpperCase()) {
            case "EN_COURS", "IN_PROGRESS" -> "En cours";
            case "TERMINE", "COMPLETED"    -> "Terminé";
            case "NON_COMMENCE", "NOT_STARTED" -> "Non commencé";
            default                        -> statut;
        };
    }

    public static String colorStatutCoursStudent(String statut) {
        if (statut == null) return "#6b6b85";
        return switch (statut.toUpperCase()) {
            case "EN_COURS", "IN_PROGRESS" -> "#fbbf24";
            case "TERMINE", "COMPLETED"    -> "#34d399";
            case "NON_COMMENCE", "NOT_STARTED" -> "#f87171";
            default                        -> "#6b6b85";
        };
    }

    // ═══════════ Statut LiveSession ═══════════
    public static String libelleStatutLive(String statut) {
        if (statut == null) return "—";
        return switch (statut.toUpperCase()) {
            case "EN_COURS", "STARTED", "LIVE" -> "En direct";
            case "PLANIFIE", "PLANNED", "SCHEDULED" -> "Planifié";
            case "TERMINE", "ENDED", "COMPLETED"    -> "Terminé";
            case "ANNULE", "CANCELLED"              -> "Annulé";
            default                                 -> statut;
        };
    }

    public static String colorStatutLive(String statut) {
        if (statut == null) return "#6b6b85";
        return switch (statut.toUpperCase()) {
            case "EN_COURS", "STARTED", "LIVE"      -> "#34d399";
            case "PLANIFIE", "PLANNED", "SCHEDULED"  -> "#60a5fa";
            case "TERMINE", "ENDED", "COMPLETED"     -> "#94a3b8";
            case "ANNULE", "CANCELLED"               -> "#f87171";
            default                                  -> "#6b6b85";
        };
    }

    // ═══════════ Statut Présence ═══════════
    public static String libelleStatutPresence(String statut) {
        if (statut == null) return "—";
        return switch (statut.toUpperCase()) {
            case "PRESENT"   -> "Présent";
            case "ABSENT"    -> "Absent";
            case "RETARD"    -> "Retard";
            case "EXCUSE"    -> "Excusé";
            case "EN_ATTENTE", "PENDING" -> "En attente";
            default          -> statut;
        };
    }

    public static String colorStatutPresence(String statut) {
        if (statut == null) return "#6b6b85";
        return switch (statut.toUpperCase()) {
            case "PRESENT"   -> "#34d399";
            case "ABSENT"    -> "#f87171";
            case "RETARD"    -> "#fbbf24";
            case "EXCUSE"    -> "#60a5fa";
            case "EN_ATTENTE", "PENDING" -> "#94a3b8";
            default          -> "#6b6b85";
        };
    }

    public static String noteFromStatut(String statut) {
        if (statut == null) return "—";
        return switch (statut.toUpperCase()) {
            case "PRESENT"   -> "✓";
            case "ABSENT"    -> "✗";
            case "RETARD"    -> "⏰";
            case "EXCUSE"    -> "📝";
            default          -> "—";
        };
    }

    public static String colorForNote(String note) {
        if (note == null) return "#6b6b85";
        return switch (note) {
            case "✓" -> "#34d399";
            case "✗" -> "#f87171";
            case "⏰" -> "#fbbf24";
            case "📝" -> "#60a5fa";
            default  -> "#6b6b85";
        };
    }

    // ═══════════ Couleur par matière ═══════════
    public static String colorByMatiere(String matiere) {
        if (matiere == null) return "#7c3aed";
        int hash = Math.abs(matiere.hashCode());
        String[] palette = {
                "#7c3aed", "#3b82f6", "#ef4444", "#10b981",
                "#f59e0b", "#ec4899", "#06b6d4", "#8b5cf6",
                "#14b8a6", "#f97316"
        };
        return palette[hash % palette.length];
    }
}
