package com.example.hanoutmanager_mobile.model;

public class Supplier {
    private int id;
    private String nom;
    private String contact;
    private String telephone;
    private String email;
    private String adresse;
    private String createdAt;

    public int getId() { return id; }
    public String getNom() { return nom; }
    public String getContact() { return contact; }
    public String getTelephone() { return telephone; }
    public String getEmail() { return email; }
    public String getAdresse() { return adresse; }
    public String getCreatedAt() { return createdAt; }

    public void setId(int id) { this.id = id; }
    public void setNom(String nom) { this.nom = nom; }
    public void setContact(String contact) { this.contact = contact; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public void setEmail(String email) { this.email = email; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
}
