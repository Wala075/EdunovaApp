-- ============================================================
--  PATCH : Remplacez les emails et téléphones de test
--  par les vraies coordonnées des parents
-- ============================================================
--  ⚠ IMPORTANT : Les emails "example.com" ne sont pas réels !
--  Exécutez ce script APRÈS avoir importé edunova_v2.sql
--  et remplacez par les vraies adresses email des parents.
-- ============================================================

-- Option 1 : Mettre votre propre email pour tester
UPDATE parent SET email_par = 'VOTRE_EMAIL_TEST@gmail.com' WHERE id_par = 1;
UPDATE parent SET email_par = 'VOTRE_EMAIL_TEST@gmail.com' WHERE id_par = 2;
UPDATE parent SET email_par = 'VOTRE_EMAIL_TEST@gmail.com' WHERE id_par = 3;
UPDATE parent SET email_par = 'VOTRE_EMAIL_TEST@gmail.com' WHERE id_par = 4;
UPDATE parent SET email_par = 'VOTRE_EMAIL_TEST@gmail.com' WHERE id_par = 5;

-- Option 2 : Mettre les vrais numéros Tunisiens (format E.164 obligatoire)
-- UPDATE parent SET telephone_par = '+21698XXXXXX' WHERE id_par = 1;
-- UPDATE parent SET telephone_par = '+21698XXXXXX' WHERE id_par = 2;

-- Vérification
SELECT id_par, nom_par, email_par, telephone_par FROM parent;
