package Edunova.Entities;

public class Choix {
    private int id_choix;
    private String texte_choix;
    private boolean correct;
    private int question_id;

    public Choix() {}
    public Choix(int id, String texte, boolean correct, int questionId) {
        this.id_choix=id; this.texte_choix=texte;
        this.correct=correct; this.question_id=questionId;
    }

    public int getId_choix()         { return id_choix; }
    public void setId_choix(int v)   { this.id_choix=v; }
    public String getTexte_choix()   { return texte_choix; }
    public void setTexte_choix(String v){ this.texte_choix=v; }
    public boolean isCorrect()       { return correct; }
    public void setCorrect(boolean v){ this.correct=v; }
    public int getQuestion_id()      { return question_id; }
    public void setQuestion_id(int v){ this.question_id=v; }

    @Override public String toString() { return texte_choix; }
}
