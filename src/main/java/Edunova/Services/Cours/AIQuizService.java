package Edunova.Services.Cours;
import Edunova.Config.AppConfig;
import org.json.JSONArray;
import org.json.JSONObject;
import Edunova.Entities.*;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class AIQuizService {
    private static final String API_URL = "https://api.anthropic.com/v1/messages";
    private static final String API_VERSION = "2023-06-01";

    /** Résultat structuré (questions + erreur éventuelle). */
    public static class GenerationResult {
        public final boolean success;
        public final List<Question> questions;
        public final String errorMsg;

        public GenerationResult(boolean ok, List<Question> qs, String err) {
            this.success = ok;
            this.questions = qs;
            this.errorMsg = err;
        }
    }

    /**
     * Génère N questions QCM sur un sujet et niveau donnés.
     * Appel SYNCHRONE — à wrapper dans un Thread côté contrôleur.
     */
    public GenerationResult generateQuestions(String sujet, String niveau, int nbQuestions) {
        String apiKey = AppConfig.get("anthropic.api.key", "").trim();
        String model  = AppConfig.get("anthropic.model", "claude-haiku-4-5-20251001").trim();
        int maxTokens = AppConfig.getInt("anthropic.max.tokens", 2048);

        if (apiKey.isBlank()) {
            return new GenerationResult(false, null,
                    "Clé API Anthropic non configurée.\n"
                            + "Ajoutez anthropic.api.key=sk-ant-... dans config.properties");
        }

        // Prompt — on demande explicitement du JSON structuré
        String prompt = buildPrompt(sujet, niveau, nbQuestions);

        try {
            String response = callClaude(apiKey, model, maxTokens, prompt);
            String jsonText = extractJson(response);
            List<Question> questions = parseQuestions(jsonText);
            if (questions.isEmpty()) {
                return new GenerationResult(false, null,
                        "L'IA n'a renvoyé aucune question valide. Réponse brute :\n"
                                + jsonText.substring(0, Math.min(jsonText.length(), 200)));
            }
            return new GenerationResult(true, questions, null);
        } catch (Exception e) {
            e.printStackTrace();
            return new GenerationResult(false, null, "Erreur IA : " + e.getMessage());
        }
    }

    /* ============== Construction du prompt ============== */

    private String buildPrompt(String sujet, String niveau, int nbQuestions) {
        return "Tu es un enseignant qui crée un quiz QCM pour des élèves.\n\n"
                + "Génère EXACTEMENT " + nbQuestions + " question(s) à choix multiples en français,\n"
                + "sur le sujet : " + sujet + "\n"
                + "Niveau scolaire : " + niveau + "\n\n"
                + "Chaque question doit avoir EXACTEMENT 4 choix de réponse, dont 1 SEULE bonne réponse.\n"
                + "Les questions doivent être claires, pertinentes et au bon niveau.\n\n"
                + "Réponds UNIQUEMENT avec un objet JSON strict au format suivant, sans aucun texte avant ou après :\n\n"
                + "{\n"
                + "  \"questions\": [\n"
                + "    {\n"
                + "      \"enonce\": \"Texte de la question ?\",\n"
                + "      \"choix\": [\n"
                + "        {\"texte\": \"Choix A\", \"correct\": false},\n"
                + "        {\"texte\": \"Choix B\", \"correct\": true},\n"
                + "        {\"texte\": \"Choix C\", \"correct\": false},\n"
                + "        {\"texte\": \"Choix D\", \"correct\": false}\n"
                + "      ]\n"
                + "    }\n"
                + "  ]\n"
                + "}\n\n"
                + "Important : la position de la bonne réponse doit varier, ne mets pas toujours la bonne en premier ou en deuxième.";
    }

    /* ============== Appel HTTP ============== */

    private String callClaude(String apiKey, String model, int maxTokens, String prompt) throws Exception {
        // Body JSON
        JSONObject body = new JSONObject();
        body.put("model", model);
        body.put("max_tokens", maxTokens);
        // On pré-fill l'assistant avec "{" pour forcer Claude à commencer par JSON
        JSONArray messages = new JSONArray();
        JSONObject userMsg = new JSONObject();
        userMsg.put("role", "user");
        userMsg.put("content", prompt);
        messages.put(userMsg);
        JSONObject assistantPrefill = new JSONObject();
        assistantPrefill.put("role", "assistant");
        assistantPrefill.put("content", "{");
        messages.put(assistantPrefill);
        body.put("messages", messages);

        // Connexion HTTP
        HttpURLConnection conn = (HttpURLConnection) new URL(API_URL).openConnection();
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(60000); // L'IA peut prendre du temps
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("x-api-key", apiKey);
        conn.setRequestProperty("anthropic-version", API_VERSION);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(body.toString().getBytes(StandardCharsets.UTF_8));
        }

        int code = conn.getResponseCode();
        String responseBody = new String(
                (code < 400 ? conn.getInputStream() : conn.getErrorStream())
                        .readAllBytes(), StandardCharsets.UTF_8);

        if (code >= 400) {
            String msg = "HTTP " + code;
            try {
                JSONObject err = new JSONObject(responseBody);
                if (err.has("error")) {
                    JSONObject e = err.getJSONObject("error");
                    msg = e.optString("type", "error") + " : " + e.optString("message", "");
                }
            } catch (Exception ignored) {}
            throw new Exception(msg);
        }

        // La réponse Anthropic est : { "content": [{"type":"text","text":"..."}], ... }
        JSONObject json = new JSONObject(responseBody);
        JSONArray content = json.getJSONArray("content");
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < content.length(); i++) {
            JSONObject part = content.getJSONObject(i);
            if ("text".equals(part.optString("type"))) {
                text.append(part.optString("text", ""));
            }
        }
        return text.toString();
    }

    /* ============== Parsing du JSON renvoyé ============== */

    /** Comme on a pré-fillé "{", Claude renvoie le reste de l'objet sans le "{" initial. */
    private String extractJson(String response) {
        if (response == null) return "";
        String s = response.trim();
        // Si commence déjà par {, on garde tel quel
        if (s.startsWith("{")) return s;
        // Sinon on ajoute le { manquant (cas du pre-fill)
        return "{" + s;
    }

    private List<Question> parseQuestions(String jsonText) {
        List<Question> result = new ArrayList<>();
        try {
            JSONObject root = new JSONObject(jsonText);
            JSONArray arr = root.getJSONArray("questions");
            for (int i = 0; i < arr.length(); i++) {
                JSONObject qJson = arr.getJSONObject(i);
                String enonce = qJson.optString("enonce", "").trim();
                if (enonce.isEmpty()) continue;

                Question q = new Question(0, enonce, 0, i + 1);
                JSONArray choixArr = qJson.optJSONArray("choix");
                if (choixArr == null) continue;
                List<Choix> choix = new ArrayList<>();
                for (int j = 0; j < choixArr.length(); j++) {
                    JSONObject cJson = choixArr.getJSONObject(j);
                    String texte = cJson.optString("texte", "").trim();
                    boolean correct = cJson.optBoolean("correct", false);
                    if (!texte.isEmpty()) {
                        choix.add(new Choix(0, texte, correct, 0));
                    }
                }
                if (choix.size() >= 2) {
                    q.setChoix(choix);
                    result.add(q);
                }
            }
        } catch (Exception e) {
            System.err.println("[AIQuizService] Erreur parsing JSON : " + e.getMessage());
            System.err.println("[AIQuizService] Réponse brute : "
                    + (jsonText != null ? jsonText.substring(0, Math.min(jsonText.length(), 300)) : "null"));
        }
        return result;
    }
}
