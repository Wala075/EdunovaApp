-- =====================================================================
-- Table : attendance_token
-- Stocke un token éphémère utilisé par le QR Code de pointage.
-- Quand un élève scanne le QR, l'URL contient ce token : le serveur
-- vérifie qu'il existe et n'est pas expiré avant de créer la Presence.
-- =====================================================================

CREATE TABLE IF NOT EXISTS attendance_token (
    id              INT PRIMARY KEY AUTO_INCREMENT,
    token           VARCHAR(64)  NOT NULL UNIQUE,
    seance_id       INT          NULL,
    live_session_id INT          NULL,
    created_at      DATETIME     NOT NULL,
    expires_at      DATETIME     NOT NULL,

    CONSTRAINT fk_token_seance
        FOREIGN KEY (seance_id) REFERENCES seance(id_se)
        ON DELETE CASCADE,
    CONSTRAINT fk_token_live
        FOREIGN KEY (live_session_id) REFERENCES live_session(id_ls)
        ON DELETE CASCADE,

    -- Au moins une des deux références doit être renseignée
    CONSTRAINT chk_token_target
        CHECK ( (seance_id IS NOT NULL) OR (live_session_id IS NOT NULL) )
);

-- MySQL ne supporte pas CREATE INDEX IF NOT EXISTS
-- Ces index sont créés uniquement si la table vient d'être créée
CREATE INDEX idx_token_value   ON attendance_token (token);
CREATE INDEX idx_token_expires ON attendance_token (expires_at);
