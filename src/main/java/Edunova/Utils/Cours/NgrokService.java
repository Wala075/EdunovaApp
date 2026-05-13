package Edunova.Utils.Cours;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class NgrokService {
    private static Process ngrokProcess;
    private static String  publicUrl;

    /* ── Cherche ngrok dans le PATH puis dans les emplacements courants ── */
    private static String findNgrok() {
        try {
            Process p = new ProcessBuilder("ngrok", "version").start();
            p.waitFor();
            return "ngrok";
        } catch (Exception ignored) {}

        String[] candidates = {
                System.getProperty("user.home") + "\\Downloads\\ngrok.exe",
                System.getProperty("user.home") + "\\Desktop\\ngrok.exe",
                System.getProperty("user.home") + "\\ngrok.exe",
                "C:\\Windows\\System32\\ngrok.exe",
                "C:\\ngrok\\ngrok.exe",
                "C:\\tools\\ngrok.exe",
        };
        for (String path : candidates) {
            if (new java.io.File(path).exists()) {
                System.out.println("[Ngrok] Trouvé : " + path);
                return path;
            }
        }
        return null;
    }

    /* ── Démarre ngrok et retourne l'URL publique ── */
    public static String start(int port) {
        if (publicUrl != null && !publicUrl.isEmpty()) return publicUrl;

        // Tunnel déjà actif (lancé manuellement) ?
        publicUrl = fetchPublicUrl();
        if (publicUrl != null) {
            System.out.println("[Ngrok] Tunnel existant : " + publicUrl);
            return publicUrl;
        }

        String ngrokCmd = findNgrok();
        if (ngrokCmd == null) {
            System.err.println("[Ngrok] ngrok.exe introuvable — téléchargez sur https://ngrok.com/download");
            return null;
        }

        try {
            ProcessBuilder pb = new ProcessBuilder(ngrokCmd, "http", String.valueOf(port));
            pb.redirectErrorStream(true);
            ngrokProcess = pb.start();
            System.out.println("[Ngrok] Démarrage tunnel port " + port + "...");

            // Attend max 10 secondes
            for (int i = 0; i < 20; i++) {
                Thread.sleep(500);
                publicUrl = fetchPublicUrl();
                if (publicUrl != null && !publicUrl.isEmpty()) {
                    System.out.println("[Ngrok] Tunnel actif : " + publicUrl);
                    return publicUrl;
                }
            }
            System.err.println("[Ngrok] Timeout — vérifiez que le token est configuré :");
            System.err.println("[Ngrok]   ngrok config add-authtoken VOTRE_TOKEN");
        } catch (Exception e) {
            System.err.println("[Ngrok] Erreur : " + e.getMessage());
        }
        return null;
    }

    public static void stop() {
        if (ngrokProcess != null && ngrokProcess.isAlive()) {
            ngrokProcess.destroy();
            System.out.println("[Ngrok] Tunnel arrêté.");
        }
        publicUrl = null;
    }

    public static String getPublicUrl() { return publicUrl; }

    /* ── Lit l'URL depuis l'API locale ngrok (port 4040) ── */
    private static String fetchPublicUrl() {
        try {
            URL url = new URL("http://localhost:4040/api/tunnels");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(1500);
            conn.setReadTimeout(1500);
            conn.setRequestMethod("GET");

            if (conn.getResponseCode() != 200) return null;

            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream()))) {
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
            }

            String json = sb.toString();
            System.out.println("[Ngrok] API réponse : " + json.substring(0, Math.min(200, json.length())));

            // Cherche d'abord une URL HTTPS
            String found = extractUrl(json, "https://");
            if (found == null) {
                // Fallback HTTP
                found = extractUrl(json, "http://");
            }
            return found;

        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Extrait la première occurrence de "public_url":"<prefix>..."
     * depuis le JSON brut de l'API ngrok.
     */
    private static String extractUrl(String json, String prefix) {
        // Le JSON ressemble à : "public_url":"https://abc.ngrok-free.app"
        String key = "\"public_url\":\"" + prefix;
        int idx = json.indexOf(key);
        if (idx < 0) return null;

        int start = idx + key.length();          // début de l'URL (après le guillemet ouvrant)
        int end   = json.indexOf("\"", start);   // guillemet fermant
        if (end <= start) return null;

        return prefix + json.substring(start, end);
    }
}
