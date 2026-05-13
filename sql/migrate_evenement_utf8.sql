-- Migration evenement avec encodage UTF-8 correct
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

DROP TABLE IF EXISTS evenement;

CREATE TABLE evenement (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    type          VARCHAR(50)  NOT NULL,
    statut        VARCHAR(30)  NOT NULL DEFAULT 'Planifie',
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO evenement (type, statut, date_debut, heure_debut, date_fin, heure_fin, pays, region, description, payant, prix, capacite) VALUES
('Reunion',    'Planifie', '2026-06-10', '09:00:00', '2026-06-10', '11:00:00', 'Tunisie', 'Tunis',   'Reunion pedagogique de fin annee', 0, 0,    50),
('Examen',     'Planifie', '2026-06-15', '08:00:00', '2026-06-15', '10:00:00', 'Tunisie', 'Sfax',    'Examen final semestre 2',          0, 0,   100),
('Sortie',     'Planifie', '2026-06-20', '07:30:00', '2026-06-20', '18:00:00', 'Tunisie', 'Sousse',  'Sortie culturelle au musee',       1, 15.0,  30),
('Conference', 'Planifie', '2026-07-05', '10:00:00', '2026-07-05', '17:00:00', 'Tunisie', 'Tunis',   'Conference nationale sur IA',      1, 25.0, 200),
('Reunion',    'Annule',   '2026-05-01', '14:00:00', NULL,         NULL,        'Tunisie', 'Bizerte', 'Reunion annulee - report',         0, 0,    20);
