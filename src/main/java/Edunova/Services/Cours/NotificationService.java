package Edunova.Services.Cours;
import Edunova.Entities.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class NotificationService {
    private final StudentService   studentService = new StudentService();
    private final TwilioSmsService twilioService  = new TwilioSmsService();

    /**
     * Envoie un SMS au parent de l'étudiant si :
     *  - l'étudiant a un numéro de téléphone parent renseigné
     *  - Twilio est configuré
     */
    public void notifierParentAbsence(int presenceId, int studentId,
                                      Integer seanceId, Integer liveId,
                                      LocalDate date) {
        try {
            Student s = studentService.findById(studentId);
            if (s == null) return;
            if (s.getTel_parent() == null || s.getTel_parent().isBlank()) {
                System.out.println("[Notif] Pas de tel_parent pour étudiant #" + studentId);
                return;
            }

            String dateStr = date != null
                    ? date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                    : "aujourd'hui";

            String nomParent = s.getNom_parent() != null && !s.getNom_parent().isBlank()
                    ? s.getNom_parent() : "Parent";

            String message = "Bonjour " + nomParent + ",\n"
                    + "Votre enfant " + s.getPrenom_s() + " " + s.getNom_s()
                    + " a été marqué ABSENT le " + dateStr + ".\n"
                    + "Veuillez contacter l'établissement si nécessaire.\n"
                    + "— EduNova";

            TwilioSmsService.SmsResult result =
                    twilioService.sendSms(s.getTel_parent(), message);

            if (result.success) {
                System.out.println("[Notif] SMS envoyé au parent de "
                        + s.getNomComplet() + " → " + s.getTel_parent());
            } else {
                System.err.println("[Notif] Échec SMS : " + result.errorMsg);
            }
        } catch (Exception e) {
            System.err.println("[Notif] Erreur notification : " + e.getMessage());
        }
    }
}
