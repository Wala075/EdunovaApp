-- =====================================================================
-- Migration : ajout du contact parent pour les notifications SMS
-- =====================================================================
-- Ces colonnes permettent d'envoyer un SMS au parent
-- via l'API Twilio quand l'enfant est marqué ABSENT.
-- =====================================================================

ALTER TABLE student
    ADD COLUMN IF NOT EXISTS tel_parent VARCHAR(20)  NULL,
    ADD COLUMN IF NOT EXISTS nom_parent VARCHAR(100) NULL;

-- Optionnel : déduplication des notifications déjà envoyées
ALTER TABLE presence
    ADD COLUMN IF NOT EXISTS notification_sent_at_pr DATETIME NULL;
