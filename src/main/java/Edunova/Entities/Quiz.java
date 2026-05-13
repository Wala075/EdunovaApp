package Edunova.Entities;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Quiz {
    private int id_quiz;
    private String titre_quiz;
    private String description_quiz;
    private int duree_minutes;
    private int cours_id;
    private int teacher_id;
    private LocalDateTime date_creation;

    // joints
    private String cours_titre;
    private String teacher_nom;

    // chargé séparément
    private List<Question> questions = new ArrayList<>();

    public Quiz() {}
    public Quiz(int id, String titre, String desc, int duree, int coursId, int teacherId) {
        this.id_quiz=id; this.titre_quiz=titre; this.description_quiz=desc;
        this.duree_minutes=duree; this.cours_id=coursId; this.teacher_id=teacherId;
    }

    public int getId_quiz()                  { return id_quiz; }
    public void setId_quiz(int v)            { this.id_quiz=v; }
    public String getTitre_quiz()            { return titre_quiz; }
    public void setTitre_quiz(String v)      { this.titre_quiz=v; }
    public String getDescription_quiz()      { return description_quiz; }
    public void setDescription_quiz(String v){ this.description_quiz=v; }
    public int getDuree_minutes()            { return duree_minutes; }
    public void setDuree_minutes(int v)      { this.duree_minutes=v; }
    public int getCours_id()                 { return cours_id; }
    public void setCours_id(int v)           { this.cours_id=v; }
    public int getTeacher_id()               { return teacher_id; }
    public void setTeacher_id(int v)         { this.teacher_id=v; }
    public LocalDateTime getDate_creation()  { return date_creation; }
    public void setDate_creation(LocalDateTime v) { this.date_creation=v; }
    public String getCours_titre()           { return cours_titre; }
    public void setCours_titre(String v)     { this.cours_titre=v; }
    public String getTeacher_nom()           { return teacher_nom; }
    public void setTeacher_nom(String v)     { this.teacher_nom=v; }
    public List<Question> getQuestions()     { return questions; }
    public void setQuestions(List<Question> v){ this.questions=v; }

    @Override public String toString() { return titre_quiz; }
}
