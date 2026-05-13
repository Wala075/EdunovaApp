package Edunova.Utils.Forum;

/**
 * Modèle utilisateur simplifié pour le module Forum.
 * Fait le pont entre la session principale et les contrôleurs Forum.
 */
public class User {
    private int    id;
    private String username;
    private String nomComplet;
    private String role;

    public User(int id, String username, String nomComplet, String role) {
        this.id          = id;
        this.username    = username;
        this.nomComplet  = nomComplet;
        this.role        = role;
    }

    public int    getId()          { return id; }
    public String getUsername()    { return username; }
    public String getNomComplet() { return nomComplet; }
    public String getRole()       { return role; }

    public String getInitiales() {
        if (nomComplet == null || nomComplet.isBlank()) return "?";
        String[] parts = nomComplet.trim().split("\\s+");
        if (parts.length >= 2)
            return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase();
        return nomComplet.substring(0, Math.min(2, nomComplet.length())).toUpperCase();
    }
}
