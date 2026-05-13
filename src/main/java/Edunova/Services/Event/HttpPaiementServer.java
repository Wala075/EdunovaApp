package Edunova.Services.Event;

/** Serveur HTTP local pour les callbacks de paiement (stub). */
public class HttpPaiementServer {
    private boolean running = false;

    public void demarrer(int port) {
        running = true;
        System.out.println("[HttpPaiementServer] Démarré sur le port " + port);
    }

    public void arreter() {
        running = false;
        System.out.println("[HttpPaiementServer] Arrêté.");
    }

    public boolean isRunning() { return running; }
}
