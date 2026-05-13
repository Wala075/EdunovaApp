-- Ajouter les colonnes contact parent dans la table student
-- Exécuter dans MySQL Workbench sur la base "edunova"

ALTER TABLE student
    ADD COLUMN IF NOT EXISTS tel_parent  VARCHAR(20)  NULL DEFAULT NULL
        COMMENT 'Téléphone parent format E.164 ex: +21698765432',
    ADD COLUMN IF NOT EXISTS nom_parent  VARCHAR(100) NULL DEFAULT NULL
        COMMENT 'Nom complet du parent';

-- Exemple de mise à jour pour les étudiants de test :
UPDATE student SET tel_parent = '+21698765432', nom_parent = 'Parent Ben Ali'   WHERE id_s = 1;
UPDATE student SET tel_parent = '+21699876543', nom_parent = 'Parent Trabelsi'  WHERE id_s = 2;
UPDATE student SET tel_parent = '+21697654321', nom_parent = 'Parent Mansouri'  WHERE id_s = 3;
