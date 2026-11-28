package com.example.hanoutmanager_mobile.model.request;

/** Corps de POST /api/users et PUT /api/users/{id} */
public class UserRequest {
    private final String nom;
    private final String prenom;
    private final String login;
    private final String motDePasse; // vide en modification = mot de passe inchangé
    private final String fonction;

    public UserRequest(String nom, String prenom, String login, String motDePasse, String fonction) {
        this.nom = nom;
        this.prenom = prenom;
        this.login = login;
        this.motDePasse = motDePasse;
        this.fonction = fonction;
    }
}
