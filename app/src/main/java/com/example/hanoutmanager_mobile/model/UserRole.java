package com.example.hanoutmanager_mobile.model;

/** Valeurs de l'enum UserRole du backend (envoyées sous forme de texte). */
public final class UserRole {
    public static final String VENDEUR_PRINCIPAL = "VENDEUR_PRINCIPAL";
    public static final String AIDE_VENDEUR = "AIDE_VENDEUR";

    public static final String[] VALUES = {VENDEUR_PRINCIPAL, AIDE_VENDEUR};

    private UserRole() { }

    public static String label(String role) {
        if (VENDEUR_PRINCIPAL.equals(role)) return "Vendeur principal";
        if (AIDE_VENDEUR.equals(role)) return "Aide vendeur";
        return role != null ? role : "";
    }
}
