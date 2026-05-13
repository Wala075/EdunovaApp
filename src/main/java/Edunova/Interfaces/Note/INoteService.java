package Edunova.Interfaces.Note;

import Edunova.Entities.Note;

import java.util.List;

public interface INoteService {
    // Méthodes spécifiques aux notes
    List<Note> getNotesByStudent(int studentId);
    double calculerMoyenne(int studentId);

    double calculerMoyenneClasse(int matiereId, String annee);
}
