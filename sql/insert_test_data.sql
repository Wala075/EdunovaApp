-- =====================================================================
-- Données de test — EduNova
-- Exécuter dans MySQL Workbench ou phpMyAdmin sur la base "edunova"
-- =====================================================================

-- ── Enseignants ──────────────────────────────────────────────────────
INSERT INTO teacher (nom_t, prenom_t, email_t, telephone_t, specialite_t, diplome_t, date_embauche_t, actif_t)
VALUES
  ('Benali',    'Karim',   'k.benali@edunova.tn',   '0612345678', 'Mathématiques',       'Master 2 Maths',        '2020-09-01', 1),
  ('Trabelsi',  'Sonia',   's.trabelsi@edunova.tn', '0623456789', 'Informatique',        'Ingénieur Informatique','2019-09-01', 1),
  ('Mansouri',  'Yassine', 'y.mansouri@edunova.tn', '0634567890', 'Physique',            'Doctorat Physique',     '2021-01-15', 1),
  ('Chaabane',  'Leila',   'l.chaabane@edunova.tn', '0645678901', 'Anglais',             'Master LEA',            '2022-09-01', 1),
  ('Hamdi',     'Nabil',   'n.hamdi@edunova.tn',    '0656789012', 'Génie Civil',         'Master Génie Civil',    '2018-03-01', 1);

-- ── Classes ───────────────────────────────────────────────────────────
INSERT INTO classe (nom, niveau, capacite)
VALUES
  ('3ème Info A',  'Licence 3', 30),
  ('2ème Info B',  'Licence 2', 28),
  ('1ère Maths',   'Licence 1', 35),
  ('Master 1 IA',  'Master 1',  20);

-- ── Matières ──────────────────────────────────────────────────────────
INSERT INTO matiere (nom_m, coefficient_m)
VALUES
  ('Algorithmique',        4),
  ('Base de données',      3),
  ('Mathématiques discrètes', 3),
  ('Physique générale',    2),
  ('Anglais technique',    2),
  ('Développement Web',    4);
