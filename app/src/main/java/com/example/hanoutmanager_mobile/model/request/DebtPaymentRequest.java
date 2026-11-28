package com.example.hanoutmanager_mobile.model.request;

/** Corps de POST /api/clients/{id}/regler-dette : {"montant":100.0} */
public class DebtPaymentRequest {
    private final double montant;

    public DebtPaymentRequest(double montant) {
        this.montant = montant;
    }
}
