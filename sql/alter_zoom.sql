-- Ajouter la colonne zoom_meeting_id à la table live_session
-- Exécuter une seule fois dans MySQL Workbench sur la base "edunova"

ALTER TABLE live_session
    ADD COLUMN zoom_meeting_id VARCHAR(50) NULL DEFAULT NULL
        COMMENT 'ID numérique de la réunion Zoom (pour récupérer les participants)';
