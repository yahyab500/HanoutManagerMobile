package com.example.hanoutmanager_mobile.model;

/**
 * Valeurs de l'enum PaymentMethod du backend.
 * ⚠ Les textes doivent être identiques à ceux du backend (ESPECE, PARCARTE, CREDIT).
 */
public final class PaymentMethod {
    public static final String ESPECE = "ESPECE";
    public static final String PARCARTE = "PARCARTE";
    public static final String CREDIT = "CREDIT";

    private PaymentMethod() { }

    public static String label(String method) {
        if (ESPECE.equals(method)) return "Espèces";
        if (PARCARTE.equals(method)) return "Carte";
        if (CREDIT.equals(method)) return "Crédit";
        return method != null ? method : "";
    }
}
