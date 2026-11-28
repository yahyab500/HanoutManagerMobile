package com.example.hanoutmanager_mobile.model;

public class Category {
    private int id;
    private String libelle;

    public Category() { }

    public Category(int id, String libelle) {
        this.id = id;
        this.libelle = libelle;
    }

    public int getId() { return id; }
    public String getLibelle() { return libelle; }
    public void setId(int id) { this.id = id; }
    public void setLibelle(String libelle) { this.libelle = libelle; }

    /** Utilisé par les Spinner (liste déroulante) pour afficher le nom. */
    @Override
    public String toString() { return libelle; }
}
