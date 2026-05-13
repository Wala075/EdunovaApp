package Edunova.Tests;

import Edunova.Entities.Note;
import Edunova.Services.Cours.*;
import Edunova.Services.Note.NoteService;

import java.sql.Date;
import java.util.List;

public class MainClass {
    public static void main(String[] args) {
        NoteService ns = new NoteService();

        // 1. Création d'un objet Note pour le test
        // Attention : student_id 1 et matiere_id 1 doivent exister dans ta base !
        Date dateActuelle = new Date(System.currentTimeMillis());
        Note nouvelleNote = new Note(16.5, 2, "Controle", 1, dateActuelle, 1, 1, "2025-2026");

        // 2. Test de l'ajout
        System.out.println("--- Test Ajout ---");
        ns.addEntity(nouvelleNote);

        // 3. Test de la récupération
        System.out.println("--- Liste des notes en base ---");
        List<Note> liste = ns.getData();
        for (Note n : liste) {
            System.out.println(n);
        }

        try {
            SeanceService ss = new SeanceService();
            System.out.println("--- Séances en base ---");
            ss.afficher().forEach(System.out::println);

            LiveSessionService ls = new LiveSessionService();
            System.out.println("--- Live sessions: " + ls.afficher().size() + " ---");

            PresenceService ps = new PresenceService();
            System.out.println("--- Présences: " + ps.afficher().size() + " ---");

            System.out.println("OK : services et connexion fonctionnent.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
