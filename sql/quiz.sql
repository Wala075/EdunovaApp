-- =====================================================================
-- Module Quiz (QCM avec timer, lié à un cours)
-- =====================================================================

CREATE TABLE IF NOT EXISTS quiz (
    id_quiz       INT PRIMARY KEY AUTO_INCREMENT,
    titre_quiz    VARCHAR(200) NOT NULL,
    description_quiz TEXT,
    duree_minutes INT NOT NULL DEFAULT 10,
    cours_id      INT NOT NULL,
    teacher_id    INT NOT NULL,
    date_creation DATETIME DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_quiz_cours   FOREIGN KEY (cours_id)   REFERENCES cours(id_cours)   ON DELETE CASCADE,
    CONSTRAINT fk_quiz_teacher FOREIGN KEY (teacher_id) REFERENCES teacher(id_t)
);

CREATE TABLE IF NOT EXISTS question (
    id_question  INT PRIMARY KEY AUTO_INCREMENT,
    enonce_q     VARCHAR(500) NOT NULL,
    quiz_id      INT NOT NULL,
    ordre_q      INT DEFAULT 0,

    CONSTRAINT fk_q_quiz FOREIGN KEY (quiz_id) REFERENCES quiz(id_quiz) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS choix (
    id_choix    INT PRIMARY KEY AUTO_INCREMENT,
    texte_choix VARCHAR(300) NOT NULL,
    correct     BOOLEAN DEFAULT FALSE,
    question_id INT NOT NULL,

    CONSTRAINT fk_c_question FOREIGN KEY (question_id) REFERENCES question(id_question) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS quiz_attempt (
    id_attempt    INT PRIMARY KEY AUTO_INCREMENT,
    quiz_id       INT NOT NULL,
    student_id    INT NOT NULL,
    score         INT,
    total         INT,
    date_attempt  DATETIME DEFAULT CURRENT_TIMESTAMP,
    duree_seconds INT,

    CONSTRAINT fk_att_quiz    FOREIGN KEY (quiz_id)    REFERENCES quiz(id_quiz)    ON DELETE CASCADE,
    CONSTRAINT fk_att_student FOREIGN KEY (student_id) REFERENCES student(id_s)
);

CREATE INDEX idx_quiz_cours    ON quiz (cours_id);
CREATE INDEX idx_question_quiz ON question (quiz_id);
CREATE INDEX idx_choix_q       ON choix (question_id);
CREATE INDEX idx_att_quiz      ON quiz_attempt (quiz_id);
CREATE INDEX idx_att_student   ON quiz_attempt (student_id);
