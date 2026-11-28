package com.example.hanoutmanager_mobile.model;

public class Customer {
    private int id;
    private String nomComplet;
    private String telephone;
    private String email;
    private String adresse;
    private double detteTotale;
    private double limiteCredit;
    private double creditDisponible;
    private int nombreTransactions;

    public int getId() { return id; }
    public String getNomComplet() { return nomComplet; }
    public String getTelephone() { return telephone; }
    public String getEmail() { return email; }
    public String getAdresse() { return adresse; }
    public double getDetteTotale() { return detteTotale; }
    public double getLimiteCredit() { return limiteCredit; }
    public double getCreditDisponible() { return creditDisponible; }
    public int getNombreTransactions() { return nombreTransactions; }

    public void setId(int id) { this.id = id; }
    public void setNomComplet(String nomComplet) { this.nomComplet = nomComplet; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public void setEmail(String email) { this.email = email; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
    public void setLimiteCredit(double limiteCredit) { this.limiteCredit = limiteCredit; }

    /** Affiché dans les Spinner (choix du client à la caisse). */
    @Override
    public String toString() { return nomComplet; }
}
