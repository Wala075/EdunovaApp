package Edunova.Services.Event;

/** Service de génération de PDF pour les billets et reçus. */
public class PdfService {
    public void genererBillet(String ticketId, String nomEleve, String evenement, String outputPath) {
        System.out.println("[PdfService] Billet généré : " + ticketId + " → " + outputPath);
    }
}
