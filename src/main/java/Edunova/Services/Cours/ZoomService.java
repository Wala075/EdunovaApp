package Edunova.Services.Cours;
import Edunova.Config.AppConfig;
import org.json.JSONArray;
import org.json.JSONObject;
import Edunova.Entities.*;

import okhttp3.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class ZoomService {
    private static final String TOKEN_URL = "https://zoom.us/oauth/token";
    private static final String API_BASE  = "https://api.zoom.us/v2";

    private final OkHttpClient http = new OkHttpClient();

    // ── Résultat de la création d'un meeting ──────────────────────────
    public static class MeetingResult {
        public final String meetingId;
        public final String joinUrl;
        public final String startUrl;

        public MeetingResult(String meetingId, String joinUrl, String startUrl) {
            this.meetingId = meetingId;
            this.joinUrl   = joinUrl;
            this.startUrl  = startUrl;
        }
    }

    // ── Participant récupéré depuis le rapport Zoom ───────────────────
    public static class ZoomParticipant {
        public final String name;
        public final String email;
        public final String joinTime;

        public ZoomParticipant(String name, String email, String joinTime) {
            this.name     = name;
            this.email    = email;
            this.joinTime = joinTime;
        }

        @Override
        public String toString() {
            return name + (email != null && !email.isEmpty() ? " <" + email + ">" : "");
        }
    }

    /* ================================================================
       1. CRÉER UNE RÉUNION ZOOM
       ================================================================ */

    /**
     * Crée une réunion Zoom planifiée.
     *
     * @param titre      Titre de la réunion
     * @param date       Date de la session
     * @param heureDebut Heure de début
     * @param dureeMins  Durée en minutes
     * @return MeetingResult avec meetingId, joinUrl, startUrl
     */
    public MeetingResult createMeeting(String titre, LocalDate date,
                                       LocalTime heureDebut, int dureeMins) throws Exception {
        String token = getAccessToken();

        // Format ISO 8601 attendu par Zoom : 2025-05-06T14:00:00
        String startTime = date.toString() + "T"
                + heureDebut.format(DateTimeFormatter.ofPattern("HH:mm:ss"));

        JSONObject body = new JSONObject();
        body.put("topic",      titre);
        body.put("type",       2);          // 2 = réunion planifiée
        body.put("start_time", startTime);
        body.put("duration",   dureeMins);
        body.put("timezone",   "Africa/Tunis");

        JSONObject settings = new JSONObject();
        settings.put("host_video",        true);
        settings.put("participant_video",  true);
        settings.put("join_before_host",   true);
        settings.put("waiting_room",       false);
        settings.put("auto_recording",     "none");
        body.put("settings", settings);

        Request request = new Request.Builder()
                .url(API_BASE + "/users/me/meetings")
                .addHeader("Authorization", "Bearer " + token)
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(body.toString(),
                        MediaType.parse("application/json")))
                .build();

        try (Response response = http.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : "";
            if (!response.isSuccessful()) {
                throw new Exception("Zoom API erreur " + response.code() + " : " + responseBody);
            }
            JSONObject json = new JSONObject(responseBody);
            return new MeetingResult(
                    String.valueOf(json.getLong("id")),
                    json.getString("join_url"),
                    json.getString("start_url")
            );
        }
    }

    /* ================================================================
       2. RÉCUPÉRER LES PARTICIPANTS D'UNE RÉUNION
       ================================================================ */

    /**
     * Récupère la liste des participants d'une réunion terminée.
     * Utilise le rapport "Past Meeting Participants" de l'API Zoom.
     *
     * @param meetingId  L'ID numérique de la réunion Zoom
     * @return Liste des participants
     */
    public List<ZoomParticipant> getParticipants(String meetingId) throws Exception {
        String token = getAccessToken();
        List<ZoomParticipant> participants = new ArrayList<>();
        String nextPageToken = "";

        do {
            String url = API_BASE + "/report/meetings/" + meetingId + "/participants"
                    + "?page_size=300"
                    + (nextPageToken.isEmpty() ? "" : "&next_page_token=" + nextPageToken);

            Request request = new Request.Builder()
                    .url(url)
                    .addHeader("Authorization", "Bearer " + token)
                    .get()
                    .build();

            try (Response response = http.newCall(request).execute()) {
                String responseBody = response.body() != null ? response.body().string() : "";
                if (!response.isSuccessful()) {
                    throw new Exception("Zoom API erreur " + response.code() + " : " + responseBody);
                }
                JSONObject json = new JSONObject(responseBody);
                JSONArray list = json.optJSONArray("participants");
                if (list != null) {
                    for (int i = 0; i < list.length(); i++) {
                        JSONObject p = list.getJSONObject(i);
                        participants.add(new ZoomParticipant(
                                p.optString("name", ""),
                                p.optString("user_email", ""),
                                p.optString("join_time", "")
                        ));
                    }
                }
                nextPageToken = json.optString("next_page_token", "");
            }
        } while (!nextPageToken.isEmpty());

        return participants;
    }

    /* ================================================================
       3. SUPPRIMER UNE RÉUNION ZOOM
       ================================================================ */

    public void deleteMeeting(String meetingId) throws Exception {
        String token = getAccessToken();
        Request request = new Request.Builder()
                .url(API_BASE + "/meetings/" + meetingId)
                .addHeader("Authorization", "Bearer " + token)
                .delete()
                .build();
        try (Response response = http.newCall(request).execute()) {
            if (!response.isSuccessful() && response.code() != 404) {
                String body = response.body() != null ? response.body().string() : "";
                throw new Exception("Zoom delete erreur " + response.code() + " : " + body);
            }
        }
    }

    /* ================================================================
       AUTHENTIFICATION — Server-to-Server OAuth
       ================================================================ */

    private String getAccessToken() throws Exception {
        String accountId    = AppConfig.get("zoom.account.id",    "");
        String clientId     = AppConfig.get("zoom.client.id",     "");
        String clientSecret = AppConfig.get("zoom.client.secret", "");

        if (accountId.isBlank() || clientId.isBlank() || clientSecret.isBlank()) {
            throw new Exception(
                    "Clés Zoom non configurées.\n" +
                            "Renseignez zoom.account.id, zoom.client.id et zoom.client.secret\n" +
                            "dans src/main/resources/config.properties"
            );
        }

        String credentials = Base64.getEncoder()
                .encodeToString((clientId + ":" + clientSecret).getBytes());

        RequestBody body = new FormBody.Builder()
                .add("grant_type", "account_credentials")
                .add("account_id", accountId)
                .build();

        Request request = new Request.Builder()
                .url(TOKEN_URL)
                .addHeader("Authorization", "Basic " + credentials)
                .post(body)
                .build();

        try (Response response = http.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : "";
            if (!response.isSuccessful()) {
                throw new Exception("Zoom auth erreur " + response.code() + " : " + responseBody);
            }
            JSONObject json = new JSONObject(responseBody);
            return json.getString("access_token");
        }
    }
}
