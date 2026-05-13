package Edunova.Entities;

import java.time.LocalDateTime;

public class QuizAttempt {
    private int id_attempt;
    private int quiz_id;
    private int student_id;
    private int score;
    private int total;
    private LocalDateTime date_attempt;
    private int duree_seconds;

    private String quiz_titre;
    private String student_nom;

    public QuizAttempt() {}
    public QuizAttempt(int quizId, int studentId, int score, int total, int dureeSec) {
        this.quiz_id=quizId; this.student_id=studentId;
        this.score=score; this.total=total; this.duree_seconds=dureeSec;
    }

    public int getId_attempt()        { return id_attempt; }
    public void setId_attempt(int v)  { this.id_attempt=v; }
    public int getQuiz_id()           { return quiz_id; }
    public void setQuiz_id(int v)     { this.quiz_id=v; }
    public int getStudent_id()        { return student_id; }
    public void setStudent_id(int v)  { this.student_id=v; }
    public int getScore()             { return score; }
    public void setScore(int v)       { this.score=v; }
    public int getTotal()             { return total; }
    public void setTotal(int v)       { this.total=v; }
    public LocalDateTime getDate_attempt()       { return date_attempt; }
    public void setDate_attempt(LocalDateTime v) { this.date_attempt=v; }
    public int getDuree_seconds()     { return duree_seconds; }
    public void setDuree_seconds(int v){this.duree_seconds=v; }
    public String getQuiz_titre()     { return quiz_titre; }
    public void setQuiz_titre(String v){this.quiz_titre=v; }
    public String getStudent_nom()    { return student_nom; }
    public void setStudent_nom(String v){this.student_nom=v; }

    public int percent() { return total == 0 ? 0 : (score * 100) / total; }
}
