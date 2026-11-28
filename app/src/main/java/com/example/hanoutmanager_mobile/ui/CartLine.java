package com.example.hanoutmanager_mobile.ui;

import com.example.hanoutmanager_mobile.model.Product;

/** Une ligne du panier de la caisse (côté mobile uniquement). */
public class CartLine {
    public final Product product;
    public int quantite;
    public double remise;

    public CartLine(Product product, int quantite) {
        this.product = product;
        this.quantite = quantite;
        this.remise = 0;
    }

    /** Même calcul que SalesLineItem.calculerSousTotal() côté backend. */
    public double getSousTotal() {
        return quantite * product.getPrixVente() - remise;
    }
}
