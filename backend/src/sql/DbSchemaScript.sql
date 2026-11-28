-- ============================================
-- SCRIPT CREATION BD HANOUTMANAGER
-- SQL Server Express
-- ============================================

USE HanoutManager;
GO

-- ============================================
-- TABLE: UTILISATEURS (Vendeurs)
-- ============================================
CREATE TABLE utilisateurs (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    nom NVARCHAR(50) NOT NULL,
    prenom NVARCHAR(50) NOT NULL,
    raison_sociale NVARCHAR(100) NULL,
    telephone NVARCHAR(20) NULL,
    agent_contact NVARCHAR(100) NULL,
    login NVARCHAR(50) NOT NULL UNIQUE,
    mot_de_passe NVARCHAR(255) NOT NULL,
    fonction NVARCHAR(50) NOT NULL, -- VENDEUR_PRINCIPAL, AIDE_VENDEUR
    created_at DATETIME2 DEFAULT GETDATE()
);
GO

-- ============================================
-- TABLE: CATEGORIES (Produits)
-- ============================================
CREATE TABLE categories (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    libelle NVARCHAR(100) NOT NULL UNIQUE,
    created_at DATETIME2 DEFAULT GETDATE()
);
GO

-- ============================================
-- TABLE: PRODUITS
-- ============================================
CREATE TABLE produits (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    code_barre NVARCHAR(50) UNIQUE NOT NULL,
    nom NVARCHAR(100) NOT NULL,
    categorie_id BIGINT NOT NULL,
    prix_achat DECIMAL(10, 2) NOT NULL,
    prix_vente DECIMAL(10, 2) NOT NULL,
    stock_actuel INT NOT NULL DEFAULT 0,
    seuil_alerte INT NOT NULL DEFAULT 10,
    created_at DATETIME2 DEFAULT GETDATE(),
    updated_at DATETIME2 DEFAULT GETDATE(),
    FOREIGN KEY (categorie_id) REFERENCES categories(id)
);
GO

-- ============================================
-- TABLE: CLIENTS
-- ============================================
CREATE TABLE clients (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    nom_complet NVARCHAR(100) NOT NULL,
    telephone NVARCHAR(20) NULL,
    email NVARCHAR(100) NULL,
    adresse NVARCHAR(200) NULL,
    dette_totale DECIMAL(10, 2) NOT NULL DEFAULT 0,
    limite_credit DECIMAL(10, 2) NOT NULL DEFAULT 500,
    nombre_transactions INT NOT NULL DEFAULT 0,
    created_at DATETIME2 DEFAULT GETDATE(),
    last_purchase DATETIME2 NULL
);
GO

-- ============================================
-- TABLE: REGLEMENTS_DETTE
-- ============================================
CREATE TABLE reglements_dette (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    client_id BIGINT NOT NULL,
    montant_verse DECIMAL(10, 2) NOT NULL,
    date_reglement DATETIME2 NOT NULL DEFAULT GETDATE(),
    reste DECIMAL(10, 2) NOT NULL,
    created_at DATETIME2 DEFAULT GETDATE(),
    FOREIGN KEY (client_id) REFERENCES clients(id)
);
GO

-- ============================================
-- TABLE: VENTES
-- ============================================
CREATE TABLE ventes (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    utilisateur_id BIGINT NOT NULL,
    client_id BIGINT NULL,
    date_vente DATETIME2 NOT NULL DEFAULT GETDATE(),
    montant_total DECIMAL(10, 2) NOT NULL,
    montant_paye_cash DECIMAL(10, 2) NOT NULL DEFAULT 0,
    reste_a_credit DECIMAL(10, 2) NOT NULL DEFAULT 0,
    type_paiement NVARCHAR(50) NOT NULL, -- ESPECE, PAR_CARTE, CREDIT
    statut NVARCHAR(50) NOT NULL DEFAULT 'CONFIRME', -- CONFIRME, ANNULE
    role_caissier NVARCHAR(50) NULL,
    created_at DATETIME2 DEFAULT GETDATE(),
    FOREIGN KEY (utilisateur_id) REFERENCES utilisateurs(id),
    FOREIGN KEY (client_id) REFERENCES clients(id)
);
GO

-- ============================================
-- TABLE: LIGNES_VENTE
-- ============================================
CREATE TABLE lignes_vente (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    vente_id BIGINT NOT NULL,
    produit_id BIGINT NOT NULL,
    quantite INT NOT NULL,
    prix_unitaire DECIMAL(10, 2) NOT NULL,
    sous_total DECIMAL(10, 2) NOT NULL,
    remise DECIMAL(10, 2) NOT NULL DEFAULT 0,
    created_at DATETIME2 DEFAULT GETDATE(),
    FOREIGN KEY (vente_id) REFERENCES ventes(id),
    FOREIGN KEY (produit_id) REFERENCES produits(id)
);
GO

-- ============================================
-- TABLE: FOURNISSEURS (Optionnel)
-- ============================================
CREATE TABLE fournisseurs (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    nom NVARCHAR(100) NOT NULL UNIQUE,
    contact NVARCHAR(100) NULL,
    telephone NVARCHAR(20) NULL,
    email NVARCHAR(100) NULL,
    adresse NVARCHAR(200) NULL,
    created_at DATETIME2 DEFAULT GETDATE()
);
GO

-- ============================================
-- INDEXES
-- ============================================
CREATE INDEX idx_produits_categorie ON produits(categorie_id);
GO

CREATE INDEX idx_ventes_client ON ventes(client_id);
GO

CREATE INDEX idx_ventes_utilisateur ON ventes(utilisateur_id);
GO

CREATE INDEX idx_ventes_date ON ventes(date_vente);
GO

CREATE INDEX idx_lignes_vente_produit ON lignes_vente(produit_id);
GO

CREATE INDEX idx_reglements_client ON reglements_dette(client_id);
GO

-- ============================================
-- VUE: PRODUITS_EN_ALERTE
-- ============================================
CREATE VIEW produits_en_alerte AS
SELECT
    id,
    nom,
    code_barre,
    stock_actuel,
    seuil_alerte,
    CASE
        WHEN stock_actuel <= 0 THEN 'RUPTURE'
        WHEN stock_actuel <= seuil_alerte THEN 'ALERTE'
        ELSE 'OK'
    END AS statut_stock
FROM produits
WHERE stock_actuel <= seuil_alerte;
GO

-- ============================================
-- VUE: CLIENTS_AVEC_SOLDE
-- ============================================
CREATE VIEW clients_avec_solde AS
SELECT
    id,
    nom_complet,
    telephone,
    dette_totale,
    limite_credit,
    (limite_credit - dette_totale) AS solde_disponible,
    CASE
        WHEN dette_totale >= limite_credit THEN 'MAXE'
        WHEN dette_totale >= (limite_credit * 0.8) THEN 'PRUDENCE'
        ELSE 'OK'
    END AS statut_credit
FROM clients;
GO

-- ============================================
-- VUE: CA_JOURNALIER
-- ============================================
CREATE VIEW ca_journalier AS
SELECT
    CAST(date_vente AS DATE) AS jour,
    COUNT(*) AS nombre_ventes,
    SUM(montant_total) AS total_jour,
    SUM(montant_paye_cash) AS total_cash,
    SUM(reste_a_credit) AS total_credit
FROM ventes
WHERE statut = 'CONFIRME'
GROUP BY CAST(date_vente AS DATE);
GO

-- ============================================
-- DONNEES D'EXEMPLE
-- ============================================
INSERT INTO categories (libelle) VALUES
    ('Huiles et graisses'),
    ('Farines et feculents'),
    ('Condiments et epices'),
    ('Boissons'),
    ('Produits laitiers');
GO

INSERT INTO utilisateurs (nom, prenom, raison_sociale, login, mot_de_passe, fonction) VALUES
    ('Alami', 'Ahmed', 'Epicerie Alami', 'admin', '240be518fabd2724ddb6f04030113c5a0c20e5880c883e46c768997a06488d0d', 'VENDEUR_PRINCIPAL');
GO

INSERT INTO produits (code_barre, nom, categorie_id, prix_achat, prix_vente, stock_actuel, seuil_alerte) VALUES
    ('P001', 'Huile d''olive 1L', 1, 45.00, 89.99, 50, 10),
    ('P002', 'Farine de ble 2kg', 2, 8.00, 15.75, 5, 10),
    ('P003', 'Sel fin 1kg', 3, 2.50, 5.99, 12, 5),
    ('P004', 'Sucre blanc 1kg', 3, 5.00, 9.99, 8, 10),
    ('P005', 'Eau minerale 1.5L', 4, 1.20, 3.50, 100, 20);
GO

INSERT INTO clients (nom_complet, telephone, adresse, limite_credit) VALUES
    ('Fatima Bennani', '0612345678', 'Rue Mohamed V, Casablanca', 500),
    ('Hassan Benachir', '0698765432', 'Rue de la Paix, Fes', 300),
    ('Leila Bennani', '0687654321', 'Rue Zerktouni, Rabat', 400);
GO

-- ============================================
-- VERIFICATION
-- ============================================
PRINT 'Base de donnees HanoutManager creee avec succes';
PRINT 'Tables creees: utilisateurs, categories, produits, clients, reglements_dette, ventes, lignes_vente, fournisseurs';
PRINT 'Vues creees: produits_en_alerte, clients_avec_solde, ca_journalier';
PRINT 'Donnees d''exemple inserees';
GO
