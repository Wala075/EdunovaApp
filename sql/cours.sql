-- =====================================================================
-- Module Cours / Leçon
-- =====================================================================
-- Un Cours est une unité pédagogique gérée par un enseignant pour une
-- classe précise. L'étudiant le consulte et ouvre le support (PDF/PPT).
-- =====================================================================

CREATE TABLE IF NOT EXISTS cours (
    id_cours          INT PRIMARY KEY AUTO_INCREMENT,
    code_cours        VARCHAR(50)  NOT NULL,
    titre_cours       VARCHAR(200) NOT NULL,
    description_cours TEXT,
    image_path        VARCHAR(500),
    fichier_path      VARCHAR(500),
    statut_cours      ENUM('OUVERT','FERME','ARCHIVE') DEFAULT 'OUVERT',
    classe_id         INT NOT NULL,
    matiere_id        INT NULL,
    teacher_id        INT NOT NULL,
    date_creation     DATETIME DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_cours_classe  FOREIGN KEY (classe_id)  REFERENCES classe(id),
    CONSTRAINT fk_cours_matiere FOREIGN KEY (matiere_id) REFERENCES matiere(id_m),
    CONSTRAINT fk_cours_teacher FOREIGN KEY (teacher_id) REFERENCES teacher(id_t)
);

CREATE INDEX idx_cours_classe  ON cours (classe_id);
CREATE INDEX idx_cours_teacher ON cours (teacher_id);
