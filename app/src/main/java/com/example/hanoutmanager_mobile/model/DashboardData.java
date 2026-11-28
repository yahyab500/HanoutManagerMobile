package com.example.hanoutmanager_mobile.model;

import java.util.List;

/** Réponse de GET /api/dashboard */
public class DashboardData {
    private double caJour;
    private int nbVentesJour;
    private int nbProduitsEnAlerte;
    private double totalDettesClients;
    private List<Product> topProduits;

    public double getCaJour() { return caJour; }
    public int getNbVentesJour() { return nbVentesJour; }
    public int getNbProduitsEnAlerte() { return nbProduitsEnAlerte; }
    public double getTotalDettesClients() { return totalDettesClients; }
    public List<Product> getTopProduits() { return topProduits; }
}
