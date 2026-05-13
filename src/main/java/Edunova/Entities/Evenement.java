package Edunova.Entities;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Evenement {

    private int       id;
    private String    type;        // Réunion, Sortie, Examen, Conférence, Autre
    private String    statut;      // Planifié, Annulé
    private LocalDate dateDebut;
    private LocalTime heureDebut;
    private LocalDate dateFin;
    private LocalTime heureFin;
    private String    pays;
    private String    region;
    private String    telephone;
    private String    description;
    private boolean   payant;
    private double    prix;
    private int       capacite;    // 0 = illimité

    public Evenement() {}

    // ── Getters / Setters ──────────────────────────────────────
    public int       getId()          { return id; }
    public void      setId(int v)     { this.id = v; }

    public String    getType()        { return type; }
    public void      setType(String v){ this.type = v; }

    public String    getStatut()      { return statut != null ? statut : "Planifié"; }
    public void      setStatut(String v){ this.statut = v; }

    public LocalDate getDateDebut()   { return dateDebut; }
    public void      setDateDebut(LocalDate v){ this.dateDebut = v; }

    public LocalTime getHeureDebut()  { return heureDebut; }
    public void      setHeureDebut(LocalTime v){ this.heureDebut = v; }

    public LocalDate getDateFin()     { return dateFin; }
    public void      setDateFin(LocalDate v){ this.dateFin = v; }

    public LocalTime getHeureFin()    { return heureFin; }
    public void      setHeureFin(LocalTime v){ this.heureFin = v; }

    public String    getPays()        { return pays; }
    public void      setPays(String v){ this.pays = v; }

    public String    getRegion()      { return region; }
    public void      setRegion(String v){ this.region = v; }

    public String    getTelephone()   { return telephone; }
    public void      setTelephone(String v){ this.telephone = v; }

    public String    getDescription() { return description; }
    public void      setDescription(String v){ this.description = v; }

    public boolean   isPayant()       { return payant; }
    public void      setPayant(boolean v){ this.payant = v; }

    public double    getPrix()        { return prix; }
    public void      setPrix(double v){ this.prix = v; }

    public int       getCapacite()    { return capacite; }
    public void      setCapacite(int v){ this.capacite = v; }

    // ── Helpers ───────────────────────────────────────────────
    public String getDateDebutFormatee() {
        if (dateDebut == null) return "—";
        return dateDebut.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                + (heureDebut != null ? " " + heureDebut.format(DateTimeFormatter.ofPattern("HH:mm")) : "");
    }

    public String getDateFinFormatee() {
        if (dateFin == null) return "—";
        return dateFin.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                + (heureFin != null ? " " + heureFin.format(DateTimeFormatter.ofPattern("HH:mm")) : "");
    }

    public String getLieu() {
        if (region != null && pays != null) return region + ", " + pays;
        if (pays != null) return pays;
        if (region != null) return region;
        return "—";
    }

    public String getPrixFormate() {
        if (!payant) return "Gratuit";
        return String.format("%.2f TND", prix);
    }

    /** Emoji couleur selon le type */
    public String getTypeColor() {
        if (type == null) return "#6B7280";
        return switch (type) {
            case "Réunion"    -> "#7C3AED";
            case "Sortie"     -> "#2563EB";
            case "Examen"     -> "#B45309";
            case "Conférence" -> "#D97706";
            default           -> "#0EA5E9";
        };
    }

    public String getTypeBg() {
        if (type == null) return "#F3F4F6";
        return switch (type) {
            case "Réunion"    -> "#F3E8FF";
            case "Sortie"     -> "#DBEAFE";
            case "Examen"     -> "#FEF3C7";
            case "Conférence" -> "#FFFBEB";
            default           -> "#F0F9FF";
        };
    }

    public String getTypeEmoji() {
        if (type == null) return "📅";
        return switch (type) {
            case "Réunion"    -> "🤝";
            case "Sortie"     -> "🚌";
            case "Examen"     -> "📝";
            case "Conférence" -> "🎤";
            default           -> "📅";
        };
    }
}
