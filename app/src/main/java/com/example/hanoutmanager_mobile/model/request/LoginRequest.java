package com.example.hanoutmanager_mobile.model.request;

/** Corps de POST /api/auth/login : {"login":"...","motDePasse":"..."} */
public class LoginRequest {
    private final String login;
    private final String motDePasse;

    public LoginRequest(String login, String motDePasse) {
        this.login = login;
        this.motDePasse = motDePasse;
    }
}
