-- =====================================================================
-- Migration table evenement
-- Remplace l'ancienne structure par la nouvelle compatible avec
-- EvenementService.java et Evenement.java
-- =====================================================================

-- Sauvegarde des données existantes (optionnel)
-- CREATE TABLE evenement_backup AS SELECT * FROM evenement;

-- Suppression de l'ancienne table
DROP TABLE IF EXISTS evenement;

-- Création de la nouvelle table
CREATE TABLE evenement (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    type          VARCHAR(50)  NOT NULL,
    statut        VARCHAR(30)  NOT NULL DEFAULT 'Planifié',
    date_debut    DATE         NOT NULL,
    heure_debut   TIME,
    date_fin      DATE,
    heure_fin     TIME,
    pays          VARCHAR(100),
    region        VARCHAR(100),
    telephone     VARCHAR(30),
    description   TEXT,
    payant        TINYINT(1)   NOT NULL DEFAULT 0,
    prix          DOUBLE       NOT NULL DEFAULT 0,
    capacite      INT          NOT NULL DEFAULT 0,
    date_creation DATETIME     DEFAULT CURRENT_TIMESTAMP
);

-- Données de test
INSERT INTO evenement (type, statut, date_debut, heure_debut, date_fin, heure_fin, pays, region, description, payant, prix, capacite)
VALUES
  ('Réunion',    'Planifié', '2026-06-10', '09:00:00', '2026-06-10', '11:00:00', 'Tunisie', 'Tunis',    'Réunion pédagogique de fin d''année',   0, 0,    50),
  ('Examen',     'Planifié', '2026-06-15', '08:00:00', '2026-06-15', '10:00:00', 'Tunisie', 'Sfax',     'Examen final semestre 2',               0, 0,   100),
  ('Sortie',     'Planifié', '2026-06-20', '07:30:00', '2026-06-20', '18:00:00', 'Tunisie', 'Sousse',   'Sortie culturelle au musée',            1, 15.0,  30),
  ('Conférence', 'Planifié', '2026-07-05', '10:00:00', '2026-07-05', '17:00:00', 'Tunisie', 'Tunis',    'Conférence nationale sur l''IA',        1, 25.0, 200),
  ('Réunion',    'Annulé',   '2026-05-01', '14:00:00', NULL,         NULL,        'Tunisie', 'Bizerte',  'Réunion annulée - report à confirmer',  0, 0,    20);
