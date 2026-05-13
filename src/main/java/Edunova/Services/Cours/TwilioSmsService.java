package Edunova.Services.Cours;
import Edunova.Config.AppConfig;
import Edunova.Entities.*;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class TwilioSmsService {
    public static class SmsResult {
        public final boolean success;
        public final String  sid;
        public final String  status;
        public final String  errorMsg;

        public SmsResult(boolean success, String sid, String status, String errorMsg) {
            this.success  = success;
            this.sid      = sid;
            this.status   = status;
            this.errorMsg = errorMsg;
        }
    }

    public SmsResult sendSms(String to, String body) {
        String accountSid = AppConfig.get("twilio.account.sid", "");
        String authToken  = AppConfig.get("twilio.auth.token",  "");
        // Supporte twilio.from et twilio.from.number
        String from = AppConfig.get("twilio.from", "");
        if (from.isBlank()) from = AppConfig.get("twilio.from.number", "");

        if (accountSid.isBlank() || authToken.isBlank() || from.isBlank()) {
            return new SmsResult(false, null, null,
                    "Twilio non configuré — renseignez twilio.account.sid, " +
                            "twilio.auth.token et twilio.from dans config.properties");
        }

        try {
            String urlStr = "https://api.twilio.com/2010-04-01/Accounts/"
                    + accountSid + "/Messages.json";

            String payload = "To="   + encode(to)
                    + "&From=" + encode(from)
                    + "&Body=" + encode(body);

            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);

            String creds = Base64.getEncoder()
                    .encodeToString((accountSid + ":" + authToken)
                            .getBytes(StandardCharsets.UTF_8));
            conn.setRequestProperty("Authorization", "Basic " + creds);
            conn.setRequestProperty("Content-Type",
                    "application/x-www-form-urlencoded");

            try (OutputStream os = conn.getOutputStream()) {
                os.write(payload.getBytes(StandardCharsets.UTF_8));
            }

            int code = conn.getResponseCode();
            String response = new String(
                    (code < 400 ? conn.getInputStream() : conn.getErrorStream())
                            .readAllBytes(), StandardCharsets.UTF_8);

            if (code == 201) {
                String sid    = extractJson(response, "sid");
                String status = extractJson(response, "status");
                System.out.println("[Twilio] SMS envoyé → sid=" + sid + " status=" + status);
                return new SmsResult(true, sid, status, null);
            } else {
                String msg = extractJson(response, "message");
                System.err.println("[Twilio] Erreur " + code + " : " + msg);
                return new SmsResult(false, null, null, "HTTP " + code + " : " + msg);
            }
        } catch (Exception e) {
            System.err.println("[Twilio] Exception : " + e.getMessage());
            return new SmsResult(false, null, null, e.getMessage());
        }
    }

    private String encode(String s) {
        try { return java.net.URLEncoder.encode(s, "UTF-8"); }
        catch (Exception e) { return s; }
    }

    /** Extraction JSON minimaliste sans dépendance. */
    private String extractJson(String json, String key) {
        String search = "\"" + key + "\":\"";
        int idx = json.indexOf(search);
        if (idx < 0) return "";
        int start = idx + search.length();
        int end   = json.indexOf("\"", start);
        return end > start ? json.substring(start, end) : "";
    }
}
