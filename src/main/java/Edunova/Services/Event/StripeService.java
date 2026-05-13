package Edunova.Services.Event;

/** Service Stripe — simulation pour les tests. */
public class StripeService {
    public boolean charger(String carte, double montant, String description) {
        return new PaiementService().traiterPaiement(carte, montant);
    }
}
