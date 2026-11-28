package entity;

import java.util.Date;

public class Customer {

    private int client_id;
    private String nomComplet;
    private String telephone;
    private String email;
    private String adresse;
    private float detteTotale;
    private float limiteCredit;
    private int nombreTransactions;
    private java.sql.Date dateCreation;
    private java.sql.Date dernierAchat;

    public Customer(int client_id, String nomComplet, String telephone, String email, String adresse, float detteTotale, float limiteCredit, int nombreTransactions, java.sql.Date dateCreation, java.sql.Date dernierAchat) {
        this.client_id = client_id;
        this.nomComplet = nomComplet;
        this.telephone = telephone;
        this.email = email;
        this.adresse = adresse;
        this.detteTotale = detteTotale;
        this.limiteCredit = limiteCredit;
        this.nombreTransactions = nombreTransactions;
        this.dateCreation = dateCreation;
        this.dernierAchat = dernierAchat;
    }

    public Customer(){};

    public int getClient_id() {
        return client_id;
    }

    public void setClient_id(int client_id) {
        this.client_id = client_id;
    }

    public String getNomComplet() {
        return nomComplet;
    }

    public void setNomComplet(String nomComplet) {
        this.nomComplet = nomComplet;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public float getDetteTotale() {
        return detteTotale;
    }

    public void setDetteTotale(float detteTotale) {
        this.detteTotale = detteTotale;
    }

    public float getLimiteCredit() {
        return limiteCredit;
    }

    public void setLimiteCredit(float limiteCredit) {
        this.limiteCredit = limiteCredit;
    }

    public boolean verifierSolvabilite(float montant){
        return (limiteCredit-detteTotale)>=montant;
    }

    public int getNombreTransactions() {
        return nombreTransactions;
    }

    public void setNombreTransactions(int nombreTransactions) {
        this.nombreTransactions = nombreTransactions;
    }

    public Date getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(java.sql.Date dateCreation) {
        this.dateCreation = dateCreation;
    }

    public Date getDernierAchat() {
        return dernierAchat;
    }

    public void setDernierAchat(java.sql.Date dernierAchat) {
        this.dernierAchat = dernierAchat;
    }
}
