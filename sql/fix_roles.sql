-- =====================================================================
-- MIGRATION ROLES — EduNova
-- Objectif : 4 rôles propres avec IDs fixes
--   1 = Administrateur
--   2 = Enseignant
--   3 = Etudiant
--   4 = Parent
-- =====================================================================

SET FOREIGN_KEY_CHECKS = 0;

-- ── ÉTAPE 1 : Migrer les users vers les bons role_id ─────────────────

-- role_id=0 (sans rôle) → Etudiant (3)
UPDATE user SET role_id = 3 WHERE role_id = 0;

-- role_id=1 (ADMIN) → Administrateur (1) — déjà bon, juste renommer
-- role_id=2 (TEACHER) → Enseignant (2) — déjà bon, juste renommer
-- role_id=5 (Etudiant) → 3
UPDATE user SET role_id = 3 WHERE role_id = 5;
-- role_id=6 (Administrateur) → 1
UPDATE user SET role_id = 1 WHERE role_id = 6;
-- role_id=7 (Enseignant) → 2
UPDATE user SET role_id = 2 WHERE role_id = 7;

-- ── ÉTAPE 2 : Nettoyer la table role ─────────────────────────────────

-- Supprimer les doublons (IDs 5, 6, 7)
DELETE FROM role WHERE id_r IN (5, 6, 7);

-- Renommer les rôles 1-4 avec les bons noms français
UPDATE role SET nom_r = 'Administrateur', description_r = 'Administrateur de la plateforme' WHERE id_r = 1;
UPDATE role SET nom_r = 'Enseignant',     description_r = 'Enseignant'                       WHERE id_r = 2;
UPDATE role SET nom_r = 'Etudiant',       description_r = 'Eleve'                            WHERE id_r = 3;
UPDATE role SET nom_r = 'Parent',         description_r = 'Parent d eleve'                   WHERE id_r = 4;

SET FOREIGN_KEY_CHECKS = 1;

-- ── VÉRIFICATION ─────────────────────────────────────────────────────
SELECT '=== TABLE ROLE ===' as info;
SELECT * FROM role ORDER BY id_r;

SELECT '=== USERS PAR ROLE ===' as info;
SELECT r.id_r, r.nom_r, COUNT(u.id_u) as nb_users
FROM role r
LEFT JOIN user u ON u.role_id = r.id_r
GROUP BY r.id_r, r.nom_r
ORDER BY r.id_r;

SELECT '=== USERS SANS ROLE VALIDE ===' as info;
SELECT id_u, email_u, role_id FROM user
WHERE role_id NOT IN (SELECT id_r FROM role);
