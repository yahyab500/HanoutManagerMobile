package entity;

import java.time.LocalDate;

public class OrderLineItem {
    private int ligneCommande_id;
    private int ProductID;
    private float prixAchatUnitaire;
    private int qteCommande;
    private LocalDate datePeremption;
    private int qteRecue;

    public OrderLineItem(int ligneCommande_id, int productID, float prixAchatUnitaire, int qteCommande, LocalDate datePeremption) {
        this.ligneCommande_id = ligneCommande_id;
        ProductID = productID;
        this.prixAchatUnitaire = prixAchatUnitaire;
        this.qteCommande = qteCommande;
        this.datePeremption = datePeremption;
    }

    public OrderLineItem(){};

    public int getLigneCommande_id() {
        return ligneCommande_id;
    }

    public void setLigneCommande_id(int ligneCommande_id) {
        this.ligneCommande_id = ligneCommande_id;
    }

    public int getProductID() {
        return ProductID;
    }

    public void setProductID(int productID) {
        ProductID = productID;
    }

    public float getPrixAchatUnitaire() {
        return prixAchatUnitaire;
    }

    public void setPrixAchatUnitaire(float prixAchatUnitaire) {
        this.prixAchatUnitaire = prixAchatUnitaire;
    }

    public int getQteCommande() {
        return qteCommande;
    }

    public void setQteCommande(int qteCommande) {
        this.qteCommande = qteCommande;
    }

    public LocalDate getDatePeremption() {
        return datePeremption;
    }

    public void setDatePeremption(LocalDate datePeremption) {
        this.datePeremption = datePeremption;
    }

    public float calculerMontantLigne() {
        return qteCommande * prixAchatUnitaire;
    }

    public float calculerEcart() {
        return qteRecue - qteCommande;
    }


}
