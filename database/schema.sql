-- ============================================================
-- Schema de reference pour "Gestion des affectations des employes"
-- NB : avec spring.jpa.hibernate.ddl-auto=update, Hibernate cree/maj
-- automatiquement ces tables au demarrage du backend. Ce script sert
-- de documentation et peut etre execute manuellement si besoin.
-- ============================================================

CREATE DATABASE IF NOT EXISTS gestion_affectations
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE gestion_affectations;

CREATE TABLE IF NOT EXISTS employe (
    codeemp  VARCHAR(10)  NOT NULL,
    nom      VARCHAR(50)  NOT NULL,
    prenom   VARCHAR(50),
    poste    VARCHAR(50),
    PRIMARY KEY (codeemp)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS lieu (
    codelieu     VARCHAR(10)  NOT NULL,
    designation  VARCHAR(100) NOT NULL,
    province     VARCHAR(50),
    PRIMARY KEY (codelieu)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS affecter (
    codeemp          VARCHAR(10) NOT NULL,
    codelieu         VARCHAR(10) NOT NULL,
    date_affectation DATE        NOT NULL,
    PRIMARY KEY (codeemp, codelieu, date_affectation),
    CONSTRAINT fk_affecter_employe
        FOREIGN KEY (codeemp) REFERENCES employe(codeemp)
        ON DELETE CASCADE,
    CONSTRAINT fk_affecter_lieu
        FOREIGN KEY (codelieu) REFERENCES lieu(codelieu)
        ON DELETE CASCADE
) ENGINE=InnoDB;

-- Quelques donnees d'exemple
INSERT INTO employe (codeemp, nom, prenom, poste) VALUES
  ('E001', 'Rakoto', 'Jean', 'Developpeur'),
  ('E002', 'Rasoa',  'Marie', 'Comptable'),
  ('E003', 'Andria', 'Paul', 'Chef de projet');

INSERT INTO lieu (codelieu, designation, province) VALUES
  ('L001', 'Siege Antananarivo', 'Antananarivo'),
  ('L002', 'Agence Fianarantsoa', 'Fianarantsoa'),
  ('L003', 'Agence Toamasina', 'Toamasina');

INSERT INTO affecter (codeemp, codelieu, date_affectation) VALUES
  ('E001', 'L001', '2026-01-15'),
  ('E002', 'L002', '2026-02-01'),
  ('E001', 'L003', '2026-03-10');
