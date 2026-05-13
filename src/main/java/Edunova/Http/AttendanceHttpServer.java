package Edunova.Http;
import Edunova.Config.AppConfig;
import Edunova.Services.Cours.AttendanceTokenService;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class AttendanceHttpServer {
    private static AttendanceHttpServer instance;

    private HttpServer server;
    private boolean running = false;
    private int actualPort = 8080; // port réellement utilisé après démarrage

    /** Callback optionnel pour notifier l'UI qu'un nouveau pointage est arrivé. */
    private Consumer<String> onPresenceMarked;

    private final AttendanceTokenService tokenService = new AttendanceTokenService();

    private AttendanceHttpServer() {}

    public static synchronized AttendanceHttpServer getInstance() {
        if (instance == null) instance = new AttendanceHttpServer();
        return instance;
    }

    public int getActualPort() {
        return actualPort;
    }

    public void setOnPresenceMarked(Consumer<String> callback) {
        this.onPresenceMarked = callback;
    }

    public synchronized void start() {
        if (running) return;
        int port = AppConfig.getInt("attendance.server.port", 8080);
        // Essaie jusqu'à 5 ports consécutifs si le premier est occupé
        for (int tentative = 0; tentative < 5; tentative++) {
            int portTente = port + tentative;
            try {
                server = HttpServer.create(new InetSocketAddress("0.0.0.0", portTente), 10);
                server.createContext("/attend", this::handleAttend);
                server.createContext("/submit", this::handleSubmit);
                server.setExecutor(java.util.concurrent.Executors.newFixedThreadPool(4));
                server.start();
                running = true;
                // Mémorise le port réellement utilisé
                actualPort = portTente;
                System.out.println("[HttpServer] démarré sur http://0.0.0.0:" + portTente);
                System.out.println("[HttpServer] accessible via http://"
                        + AppConfig.getLocalIp() + ":" + portTente);
                return;
            } catch (IOException e) {
                System.err.println("[HttpServer] port " + portTente + " occupé, essai suivant...");
            }
        }
        System.err.println("[HttpServer] Impossible de démarrer : tous les ports sont occupés.");
    }

    public synchronized void stop() {
        if (server != null) {
            server.stop(0);
            running = false;
            System.out.println("[HttpServer] arrêté");
        }
    }

    /* ============== Handlers ============== */

    private void handleAttend(HttpExchange ex) throws IOException {
        System.out.println("[HttpServer] GET /attend depuis " + ex.getRemoteAddress());
        Map<String, String> q = parseQuery(ex.getRequestURI().getQuery());
        String token = q.getOrDefault("token", "");
        respondHtml(ex, 200, formPage(token, null));
    }

    private void handleSubmit(HttpExchange ex) throws IOException {
        System.out.println("[HttpServer] POST /submit depuis " + ex.getRemoteAddress());
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            respondHtml(ex, 405, errorPage("Méthode non autorisée"));
            return;
        }
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> form = parseQuery(body);
        String token = form.getOrDefault("token", "");
        String matriculeStr = form.getOrDefault("matricule", "").trim();

        int matricule;
        try { matricule = Integer.parseInt(matriculeStr); }
        catch (NumberFormatException nfe) {
            respondHtml(ex, 200, formPage(token, "❌ Matricule invalide."));
            return;
        }

        String message = tokenService.registerPresence(token, matricule);

        // Notifier l'UI JavaFX du pointage en direct
        if (onPresenceMarked != null) {
            onPresenceMarked.accept("Matricule " + matricule + " → " + message);
        }

        respondHtml(ex, 200, resultPage(message));
    }

    /* ============== Pages HTML ============== */

    private String formPage(String token, String error) {
        String errorBlock = error == null ? "" :
                "<p style='color:#dc2626;font-weight:bold;'>" + error + "</p>";
        return """
            <!DOCTYPE html><html lang="fr"><head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width,initial-scale=1">
            <title>Pointage EduNova</title>
            <style>
              body{font-family:system-ui,sans-serif;background:#0f0f1f;color:white;
                   margin:0;padding:30px;display:flex;flex-direction:column;align-items:center;}
              .card{background:#1a1a2e;padding:30px;border-radius:12px;max-width:380px;width:100%%;
                    box-shadow:0 10px 30px rgba(0,0,0,.4);}
              h1{color:#7c3aed;margin:0 0 20px;}
              input{width:100%%;padding:12px;font-size:18px;border-radius:8px;border:1px solid #2d2d4e;
                    background:#0f0f1f;color:white;box-sizing:border-box;margin-bottom:15px;}
              button{width:100%%;padding:14px;font-size:16px;font-weight:bold;border:0;
                     border-radius:8px;background:#7c3aed;color:white;cursor:pointer;}
              button:hover{background:#6d28d9;}
            </style></head>
            <body>
              <div class="card">
                <h1>📚 EduNova — Pointage</h1>
                %s
                <form method="POST" action="/submit">
                  <input type="hidden" name="token" value="%s"/>
                  <label>Matricule étudiant</label>
                  <input type="number" name="matricule" required autofocus />
                  <button type="submit">✓ Confirmer ma présence</button>
                </form>
              </div>
            </body></html>
            """.formatted(errorBlock, escape(token));
    }

    private String resultPage(String msg) {
        return """
            <!DOCTYPE html><html lang="fr"><head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width,initial-scale=1">
            <title>Pointage EduNova</title>
            <style>
              body{font-family:system-ui,sans-serif;background:#0f0f1f;color:white;
                   margin:0;padding:60px 30px;text-align:center;}
              .msg{background:#1a1a2e;padding:40px;border-radius:12px;max-width:400px;
                   margin:0 auto;font-size:20px;line-height:1.5;}
            </style></head>
            <body><div class="msg">%s</div></body></html>
            """.formatted(escape(msg));
    }

    private String errorPage(String msg) {
        return "<html><body><h2>" + escape(msg) + "</h2></body></html>";
    }

    /* ============== Utils ============== */

    private void respondHtml(HttpExchange ex, int code, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        ex.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }

    private Map<String, String> parseQuery(String raw) {
        Map<String, String> map = new HashMap<>();
        if (raw == null || raw.isEmpty()) return map;
        for (String pair : raw.split("&")) {
            int idx = pair.indexOf('=');
            if (idx < 0) continue;
            String k = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8);
            String v = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);
            map.put(k, v);
        }
        return map;
    }

    private String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
