package Edunova.Services.Event;

/** Service de notifications pour les événements. */
public class NotificationService {
    public void notifier(String email, String sujet, String message) {
        System.out.println("[Event Notif] To: " + email + " | " + sujet);
    }
}
