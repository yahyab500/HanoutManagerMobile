-- ============================================
-- SCRIPT CREATION BD HANOUTMANAGER (MySQL 8+)
-- Exécution : mysql -u root -p < 01_schema.sql
-- ============================================
CREATE DATABASE IF NOT EXISTS hanoutmanager
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE hanoutmanager;

DROP VIEW IF EXISTS ca_journalier;
DROP VIEW IF EXISTS clients_avec_solde;
DROP VIEW IF EXISTS produits_en_alerte;
DROP TABLE IF EXISTS lignes_vente;
DROP TABLE IF EXISTS reglements_dette;
DROP TABLE IF EXISTS ventes;
DROP TABLE IF EXISTS produits;
DROP TABLE IF EXISTS clients;
DROP TABLE IF EXISTS fournisseurs;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS utilisateurs;

CREATE TABLE utilisateurs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nom VARCHAR(50) NOT NULL,
    prenom VARCHAR(50) NOT NULL,
    raison_sociale VARCHAR(100) NULL,
    telephone VARCHAR(20) NULL,
    agent_contact VARCHAR(100) NULL,
    login VARCHAR(50) NOT NULL UNIQUE,
    mot_de_passe VARCHAR(255) NOT NULL,
    fonction VARCHAR(50) NOT NULL COMMENT 'VENDEUR_PRINCIPAL, AIDE_VENDEUR',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE categories (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    libelle VARCHAR(100) NOT NULL UNIQUE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE produits (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code_barre VARCHAR(50) NOT NULL UNIQUE,
    nom VARCHAR(100) NOT NULL,
    categorie_id BIGINT NOT NULL,
    prix_achat DECIMAL(10,2) NOT NULL,
    prix_vente DECIMAL(10,2) NOT NULL,
    stock_actuel INT NOT NULL DEFAULT 0,
    seuil_alerte INT NOT NULL DEFAULT 10,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (categorie_id) REFERENCES categories(id)
) ENGINE=InnoDB;

CREATE TABLE clients (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nom_complet VARCHAR(100) NOT NULL,
    telephone VARCHAR(20) NULL,
    email VARCHAR(100) NULL,
    adresse VARCHAR(200) NULL,
    dette_totale DECIMAL(10,2) NOT NULL DEFAULT 0,
    limite_credit DECIMAL(10,2) NOT NULL DEFAULT 500,
    nombre_transactions INT NOT NULL DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    last_purchase DATETIME NULL
) ENGINE=InnoDB;

CREATE TABLE reglements_dette (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    client_id BIGINT NOT NULL,
    montant_verse DECIMAL(10,2) NOT NULL,
    date_reglement DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reste DECIMAL(10,2) NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (client_id) REFERENCES clients(id)
) ENGINE=InnoDB;

CREATE TABLE ventes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    utilisateur_id BIGINT NOT NULL,
    client_id BIGINT NULL,
    date_vente DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    montant_total DECIMAL(10,2) NOT NULL,
    montant_paye_cash DECIMAL(10,2) NOT NULL DEFAULT 0,
    reste_a_credit DECIMAL(10,2) NOT NULL DEFAULT 0,
    type_paiement VARCHAR(50) NOT NULL COMMENT 'ESPECE, PARCARTE, CREDIT',
    statut VARCHAR(50) NOT NULL DEFAULT 'CONFIRME' COMMENT 'CONFIRME, ANNULE',
    role_caissier VARCHAR(50) NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (utilisateur_id) REFERENCES utilisateurs(id),
    FOREIGN KEY (client_id) REFERENCES clients(id)
) ENGINE=InnoDB;

CREATE TABLE lignes_vente (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    vente_id BIGINT NOT NULL,
    produit_id BIGINT NOT NULL,
    quantite INT NOT NULL,
    prix_unitaire DECIMAL(10,2) NOT NULL,
    sous_total DECIMAL(10,2) NOT NULL,
    remise DECIMAL(10,2) NOT NULL DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (vente_id) REFERENCES ventes(id),
    FOREIGN KEY (produit_id) REFERENCES produits(id)
) ENGINE=InnoDB;

CREATE TABLE fournisseurs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nom VARCHAR(100) NOT NULL UNIQUE,
    contact VARCHAR(100) NULL,
    telephone VARCHAR(20) NULL,
    email VARCHAR(100) NULL,
    adresse VARCHAR(200) NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE INDEX idx_produits_categorie ON produits(categorie_id);
CREATE INDEX idx_ventes_client ON ventes(client_id);
CREATE INDEX idx_ventes_utilisateur ON ventes(utilisateur_id);
CREATE INDEX idx_ventes_date ON ventes(date_vente);
CREATE INDEX idx_lignes_vente_produit ON lignes_vente(produit_id);
CREATE INDEX idx_reglements_client ON reglements_dette(client_id);

CREATE VIEW produits_en_alerte AS
SELECT id, nom, code_barre, stock_actuel, seuil_alerte,
    CASE WHEN stock_actuel <= 0 THEN 'RUPTURE'
         WHEN stock_actuel <= seuil_alerte THEN 'ALERTE'
         ELSE 'OK' END AS statut_stock
FROM produits
WHERE stock_actuel <= seuil_alerte;

CREATE VIEW clients_avec_solde AS
SELECT id, nom_complet, telephone, dette_totale, limite_credit,
    (limite_credit - dette_totale) AS solde_disponible,
    CASE WHEN dette_totale >= limite_credit THEN 'MAXE'
         WHEN dette_totale >= (limite_credit * 0.8) THEN 'PRUDENCE'
         ELSE 'OK' END AS statut_credit
FROM clients;

CREATE VIEW ca_journalier AS
SELECT DATE(date_vente) AS jour,
    COUNT(*) AS nombre_ventes,
    SUM(montant_total) AS total_jour,
    SUM(montant_paye_cash) AS total_cash,
    SUM(reste_a_credit) AS total_credit
FROM ventes
WHERE statut = 'CONFIRME'
GROUP BY DATE(date_vente);

-- Utilisateur applicatif (adapter le mot de passe)
CREATE USER IF NOT EXISTS 'hanout'@'%' IDENTIFIED BY 'hanout123';
GRANT ALL PRIVILEGES ON hanoutmanager.* TO 'hanout'@'%';
FLUSH PRIVILEGES;
