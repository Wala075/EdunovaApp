package Edunova.Entities;

import java.time.LocalDateTime;

public class AttendanceToken {
    private int id;
    private String token;
    private Integer seance_id;        // nullable
    private Integer live_session_id;  // nullable
    private LocalDateTime created_at;
    private LocalDateTime expires_at;

    public AttendanceToken() {}

    public AttendanceToken(String token, Integer seance_id, Integer live_session_id,
                           LocalDateTime created_at, LocalDateTime expires_at) {
        this.token           = token;
        this.seance_id       = seance_id;
        this.live_session_id = live_session_id;
        this.created_at      = created_at;
        this.expires_at      = expires_at;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public Integer getSeance_id() { return seance_id; }
    public void setSeance_id(Integer seance_id) { this.seance_id = seance_id; }

    public Integer getLive_session_id() { return live_session_id; }
    public void setLive_session_id(Integer live_session_id) { this.live_session_id = live_session_id; }

    public LocalDateTime getCreated_at() { return created_at; }
    public void setCreated_at(LocalDateTime created_at) { this.created_at = created_at; }

    public LocalDateTime getExpires_at() { return expires_at; }
    public void setExpires_at(LocalDateTime expires_at) { this.expires_at = expires_at; }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expires_at);
    }
}
