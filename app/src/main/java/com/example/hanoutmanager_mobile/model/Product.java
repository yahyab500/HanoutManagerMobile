package com.example.hanoutmanager_mobile.model;

public class Product {
    private int id;
    private String nom;
    private String codeBarre;
    private double prixAchat;
    private double prixVente;
    private int stockActuel;
    private int seuilAlerte;
    private boolean enAlerte;
    private int categorieId;

    public int getId() { return id; }
    public String getNom() { return nom; }
    public String getCodeBarre() { return codeBarre; }
    public double getPrixAchat() { return prixAchat; }
    public double getPrixVente() { return prixVente; }
    public int getStockActuel() { return stockActuel; }
    public int getSeuilAlerte() { return seuilAlerte; }
    public boolean isEnAlerte() { return enAlerte; }
    public int getCategorieId() { return categorieId; }

    public void setId(int id) { this.id = id; }
    public void setNom(String nom) { this.nom = nom; }
    public void setCodeBarre(String codeBarre) { this.codeBarre = codeBarre; }
    public void setPrixAchat(double prixAchat) { this.prixAchat = prixAchat; }
    public void setPrixVente(double prixVente) { this.prixVente = prixVente; }
    public void setStockActuel(int stockActuel) { this.stockActuel = stockActuel; }
    public void setSeuilAlerte(int seuilAlerte) { this.seuilAlerte = seuilAlerte; }
    public void setCategorieId(int categorieId) { this.categorieId = categorieId; }

    @Override
    public String toString() { return nom; }
}
