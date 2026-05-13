package Edunova.Services.Event;

/** Service de paiement — simulation Stripe test. */
public class PaiementService {
    /** Retourne true si la carte est acceptée (simulation). */
    public boolean traiterPaiement(String numeroCarte, double montant) {
        if (numeroCarte == null) return false;
        String clean = numeroCarte.replaceAll("\\s", "");
        return clean.startsWith("4242"); // Visa test card
    }
}
