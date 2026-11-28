package com.example.hanoutmanager_mobile.model;

public class Sale {
    private int id;
    private int clientId;          // 0 = vente sans client
    private int utilisateurId;
    private double montantTotal;
    private double montantPayeCash;
    private double resteACredit;
    private String typePaiement;   // ESPECE, PARCARTE, CREDIT
    private String statut;         // CONFIRME, ANNULE
    private String dateVente;      // "2026-11-15"

    public static final String STATUT_CONFIRME = "CONFIRME";
    public static final String STATUT_ANNULE = "ANNULE";

    public int getId() { return id; }
    public int getClientId() { return clientId; }
    public int getUtilisateurId() { return utilisateurId; }
    public double getMontantTotal() { return montantTotal; }
    public double getMontantPayeCash() { return montantPayeCash; }
    public double getResteACredit() { return resteACredit; }
    public String getTypePaiement() { return typePaiement; }
    public String getStatut() { return statut; }
    public String getDateVente() { return dateVente; }

    public boolean isAnnulee() { return STATUT_ANNULE.equals(statut); }
}
