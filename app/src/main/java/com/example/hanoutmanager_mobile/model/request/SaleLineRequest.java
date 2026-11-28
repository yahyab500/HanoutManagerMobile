package com.example.hanoutmanager_mobile.model.request;

/** Une ligne de vente : {"produitId":1,"quantite":2,"remise":0.0} */
public class SaleLineRequest {
    private final int produitId;
    private final int quantite;
    private final double remise;

    public SaleLineRequest(int produitId, int quantite, double remise) {
        this.produitId = produitId;
        this.quantite = quantite;
        this.remise = remise;
    }
}
