package Edunova.Entities;

import java.time.LocalDateTime;

public class Cours {
    private int id_cours;
    private String code_cours;
    private String titre_cours;
    private String description_cours;
    private String image_path;
    private String fichier_path;
    private String statut_cours;
    private int classe_id;
    private Integer matiere_id;
    private int teacher_id;
    private LocalDateTime date_creation;

    // Champs transients (JOINs)
    private String classe_nom;
    private String matiere_nom;
    private String teacher_nom;

    public Cours() {}

    public Cours(int id_cours, String code_cours, String titre_cours,
                 String description_cours, String image_path, String fichier_path,
                 String statut_cours, int classe_id, Integer matiere_id, int teacher_id) {
        this.id_cours = id_cours;
        this.code_cours = code_cours;
        this.titre_cours = titre_cours;
        this.description_cours = description_cours;
        this.image_path = image_path;
        this.fichier_path = fichier_path;
        this.statut_cours = statut_cours;
        this.classe_id = classe_id;
        this.matiere_id = matiere_id;
        this.teacher_id = teacher_id;
    }

    // ===== Getters & Setters =====
    public int getId_cours() { return id_cours; }
    public void setId_cours(int id_cours) { this.id_cours = id_cours; }

    public String getCode_cours() { return code_cours; }
    public void setCode_cours(String code_cours) { this.code_cours = code_cours; }

    public String getTitre_cours() { return titre_cours; }
    public void setTitre_cours(String titre_cours) { this.titre_cours = titre_cours; }

    public String getDescription_cours() { return description_cours; }
    public void setDescription_cours(String description_cours) { this.description_cours = description_cours; }

    public String getImage_path() { return image_path; }
    public void setImage_path(String image_path) { this.image_path = image_path; }

    public String getFichier_path() { return fichier_path; }
    public void setFichier_path(String fichier_path) { this.fichier_path = fichier_path; }

    public String getStatut_cours() { return statut_cours; }
    public void setStatut_cours(String statut_cours) { this.statut_cours = statut_cours; }

    public int getClasse_id() { return classe_id; }
    public void setClasse_id(int classe_id) { this.classe_id = classe_id; }

    public Integer getMatiere_id() { return matiere_id; }
    public void setMatiere_id(Integer matiere_id) { this.matiere_id = matiere_id; }

    public int getTeacher_id() { return teacher_id; }
    public void setTeacher_id(int teacher_id) { this.teacher_id = teacher_id; }

    public LocalDateTime getDate_creation() { return date_creation; }
    public void setDate_creation(LocalDateTime date_creation) { this.date_creation = date_creation; }

    public String getClasse_nom() { return classe_nom; }
    public void setClasse_nom(String classe_nom) { this.classe_nom = classe_nom; }

    public String getMatiere_nom() { return matiere_nom; }
    public void setMatiere_nom(String matiere_nom) { this.matiere_nom = matiere_nom; }

    public String getTeacher_nom() { return teacher_nom; }
    public void setTeacher_nom(String teacher_nom) { this.teacher_nom = teacher_nom; }

    @Override
    public String toString() {
        return titre_cours != null ? titre_cours : "Cours #" + id_cours;
    }
}
