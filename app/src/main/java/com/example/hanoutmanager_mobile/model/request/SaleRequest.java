package com.example.hanoutmanager_mobile.model.request;

import java.util.List;

/**
 * Corps de POST /api/ventes.
 * clientId est un Integer : s'il vaut null, Gson ne l'envoie pas
 * et le backend enregistre une vente sans client.
 */
public class SaleRequest {
    private final Integer clientId;
    private final int utilisateurId;
    private final double montantPayeCash;
    private final String typePaiement;
    private final List<SaleLineRequest> lignes;

    public SaleRequest(Integer clientId, int utilisateurId, double montantPayeCash,
                       String typePaiement, List<SaleLineRequest> lignes) {
        this.clientId = clientId;
        this.utilisateurId = utilisateurId;
        this.montantPayeCash = montantPayeCash;
        this.typePaiement = typePaiement;
        this.lignes = lignes;
    }
}
