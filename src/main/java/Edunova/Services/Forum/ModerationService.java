package Edunova.Services.Forum;

/**
 * Service de modération de contenu pour le forum.
 * Validation locale simple (pas d'appel API externe requis).
 */
public class ModerationService {

    /** Résultat de la modération automatique avant soumission. */
    public static class ResultatModeration {
        public final boolean ok;
        public final String  explication;

        public ResultatModeration(boolean ok, String explication) {
            this.ok          = ok;
            this.explication = explication;
        }

        public boolean isOk()     { return ok; }
        public String  getIcone() { return ok ? "✅" : "⚠"; }
    }

    /** Résultat de l'analyse IA pour l'admin. */
    public static class AnalyseAdmin {
        private final boolean accepte;
        private final String  resume;

        public AnalyseAdmin(boolean accepte, String resume) {
            this.accepte = accepte;
            this.resume  = resume;
        }

        public boolean isAccepte() { return accepte; }
        public String  getResume() { return resume; }
    }

    private static final String[] MOTS_INTERDITS = {
            "spam", "arnaque", "scam", "xxx", "insulte", "connard", "merde",
            "putain", "fuck", "shit", "idiot", "stupide"
    };

    /**
     * Modère le contenu d'un post avant sa soumission.
     */
    public ResultatModeration moderer(String titre, String contenu) {
        String texte = (titre + " " + contenu).toLowerCase();

        for (String mot : MOTS_INTERDITS) {
            if (texte.contains(mot)) {
                return new ResultatModeration(false,
                        "Contenu inapproprié détecté (mot interdit : '" + mot + "').");
            }
        }

        if (contenu.length() < 10) {
            return new ResultatModeration(false,
                    "Le contenu est trop court (minimum 10 caractères).");
        }

        if (titre.length() < 3) {
            return new ResultatModeration(false,
                    "Le titre est trop court (minimum 3 caractères).");
        }

        return new ResultatModeration(true, "Contenu conforme aux règles du forum.");
    }

    /**
     * Analyse approfondie pour l'admin.
     */
    public AnalyseAdmin analyserPourAdmin(String titre, String contenu) {
        String texte = (titre + " " + contenu).toLowerCase();

        for (String mot : MOTS_INTERDITS) {
            if (texte.contains(mot)) {
                return new AnalyseAdmin(false,
                        "⚠ Contenu potentiellement inapproprié. Mot détecté : '" + mot
                                + "'. Recommandation : refuser le post.");
            }
        }

        if (contenu.length() < 20) {
            return new AnalyseAdmin(true,
                    "ℹ Contenu court mais conforme. Le post peut être accepté.");
        }

        return new AnalyseAdmin(true,
                "✅ Contenu conforme aux règles du forum. Aucun problème détecté. "
                        + "Le post peut être accepté en toute sécurité.");
    }
}
