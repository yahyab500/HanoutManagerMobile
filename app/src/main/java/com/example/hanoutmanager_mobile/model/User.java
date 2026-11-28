package com.example.hanoutmanager_mobile.model;

/**
 * Utilisateur (vendeur). Les noms des champs correspondent EXACTEMENT
 * aux clés JSON renvoyées par le backend (JsonSerializer.userToJson).
 */
public class User {
    private int id;
    private String nom;
    private String prenom;
    private String login;
    private String fonction; // VENDEUR_PRINCIPAL ou AIDE_VENDEUR

    public int getId() { return id; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getLogin() { return login; }
    public String getFonction() { return fonction; }

    public String getNomComplet() {
        String p = prenom != null ? prenom : "";
        String n = nom != null ? nom : "";
        return (p + " " + n).trim();
    }

    public boolean isVendeurPrincipal() {
        return UserRole.VENDEUR_PRINCIPAL.equals(fonction);
    }
}
