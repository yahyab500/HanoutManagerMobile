package com.example.hanoutmanager_mobile.model;

/** Règlement de dette d'un client. */
public class DebtSettlement {
    private int id;
    private int clientId;
    private double montantVerse;
    private String dateReglement;
    private double reste;

    public int getId() { return id; }
    public int getClientId() { return clientId; }
    public double getMontantVerse() { return montantVerse; }
    public String getDateReglement() { return dateReglement; }
    public double getReste() { return reste; }
}
