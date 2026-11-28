package com.example.hanoutmanager_mobile.model;

/** Réponse de GET /api/dashboard/mois?mois=..&annee=.. */
public class MonthRevenue {
    private int mois;
    private int annee;
    private double caMois;

    public int getMois() { return mois; }
    public int getAnnee() { return annee; }
    public double getCaMois() { return caMois; }
}
