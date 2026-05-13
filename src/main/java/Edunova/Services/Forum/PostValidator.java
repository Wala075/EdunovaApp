package Edunova.Services.Forum;

/**
 * Validateur de post forum (titre + contenu).
 */
public class PostValidator {

    public static class ResultatValidation {
        public final boolean valide;
        public final String  message;

        public ResultatValidation(boolean valide, String message) {
            this.valide  = valide;
            this.message = message;
        }
    }

    public ResultatValidation valider(String titre, String contenu) {
        if (titre == null || titre.trim().isEmpty())
            return new ResultatValidation(false, "Le titre est obligatoire.");

        if (titre.trim().length() < 3)
            return new ResultatValidation(false, "Le titre doit contenir au moins 3 caractères.");

        if (titre.trim().length() > 200)
            return new ResultatValidation(false, "Le titre ne peut pas dépasser 200 caractères.");

        if (contenu == null || contenu.trim().isEmpty())
            return new ResultatValidation(false, "Le contenu est obligatoire.");

        if (contenu.trim().length() < 10)
            return new ResultatValidation(false, "Le contenu doit contenir au moins 10 caractères.");

        if (contenu.trim().length() > 5000)
            return new ResultatValidation(false, "Le contenu ne peut pas dépasser 5000 caractères.");

        return new ResultatValidation(true, "Post valide.");
    }
}
