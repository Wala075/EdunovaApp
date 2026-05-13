package Edunova.Services.Forum;

import Edunova.ai.DeepLService;

/**
 * Service de traduction pour le forum.
 * Délègue à DeepLService (MyMemory API — gratuit, sans clé requise).
 */
public class TranslationService {

    public enum Langue { FRANCAIS, ARABE, ANGLAIS }

    public static class ResultatTraduction {
        public final String texteTraduit;
        public ResultatTraduction(String texteTraduit) {
            this.texteTraduit = texteTraduit;
        }
    }

    private final DeepLService deepL = new DeepLService();

    /**
     * Traduit le texte vers la langue cible.
     * Détecte automatiquement la langue source comme français (langue principale de l'app).
     * Synchrone — à appeler dans un Thread dédié côté contrôleur.
     */
    public ResultatTraduction traduire(String texte, Langue langue) throws Exception {
        if (texte == null || texte.isBlank())
            return new ResultatTraduction("");

        String sourceLang = DeepLService.LANG_FR; // l'app est en français par défaut
        String targetLang = switch (langue) {
            case ARABE   -> DeepLService.LANG_AR;
            case ANGLAIS -> DeepLService.LANG_EN;
            case FRANCAIS -> DeepLService.LANG_FR;
        };

        // Si même langue, retourner tel quel
        if (sourceLang.equals(targetLang))
            return new ResultatTraduction(texte);

        String traduit = deepL.translate(texte, sourceLang, targetLang);
        return new ResultatTraduction(traduit);
    }
}
