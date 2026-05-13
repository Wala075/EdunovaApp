package Edunova.Services.Event;

/** Service de génération de QR codes pour les billets. */
public class QrCodeService {
    public String genererToken() {
        return java.util.UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
