package Edunova.Entities;

import java.util.ArrayList;
import java.util.List;

public class Question {
    private int id_question;
    private String enonce_q;
    private int quiz_id;
    private int ordre_q;
    private List<Choix> choix = new ArrayList<>();

    public Question() {}
    public Question(int id, String enonce, int quizId, int ordre) {
        this.id_question=id; this.enonce_q=enonce; this.quiz_id=quizId; this.ordre_q=ordre;
    }

    public int getId_question()       { return id_question; }
    public void setId_question(int v) { this.id_question=v; }
    public String getEnonce_q()       { return enonce_q; }
    public void setEnonce_q(String v) { this.enonce_q=v; }
    public int getQuiz_id()           { return quiz_id; }
    public void setQuiz_id(int v)     { this.quiz_id=v; }
    public int getOrdre_q()           { return ordre_q; }
    public void setOrdre_q(int v)     { this.ordre_q=v; }
    public List<Choix> getChoix()     { return choix; }
    public void setChoix(List<Choix> v){ this.choix=v; }

    @Override public String toString() { return enonce_q; }
}
