package entity;

import java.time.LocalDate;
import java.util.List;

public class PurchaseOrder {
    private int bonDeCommande_id;
    private LocalDate dateCommande;
    private PurchaseOrderStatus bonDeCommandeStatus;
    private float coutTotal;
    private Long fournisseur_id;
    private List<OrderLineItem> lignes;

    public PurchaseOrder(int bonDeCommande_id, LocalDate dateCommande, PurchaseOrderStatus bonDeCommandeStatus, float coutTotal) {
        this.bonDeCommande_id = bonDeCommande_id;
        this.dateCommande = dateCommande;
        this.bonDeCommandeStatus = bonDeCommandeStatus;
        this.coutTotal = coutTotal;
    }

    public PurchaseOrder(){};

    public int getBonDeCommande_id() {
        return bonDeCommande_id;
    }

    public void setBonDeCommande_id(int bonDeCommande_id) {
        this.bonDeCommande_id = bonDeCommande_id;
    }

    public LocalDate getDateCommande() {
        return dateCommande;
    }

    public void setDateCommande(LocalDate dateCommande) {
        this.dateCommande = dateCommande;
    }

    public PurchaseOrderStatus getBonDeCommandeStatus() {
        return bonDeCommandeStatus;
    }

    public void setBonDeCommandeStatus(PurchaseOrderStatus bonDeCommandeStatus) {
        this.bonDeCommandeStatus = bonDeCommandeStatus;
    }

    public float getCoutTotal() {
        return coutTotal;
    }

    public void setCoutTotal(float coutTotal) {
        this.coutTotal = coutTotal;
    }

    public float calculerCoutTotal() {
        float total = 0;
        for (OrderLineItem ligne : lignes) {
            total += ligne.calculerMontantLigne();
        }
        return total;
    }


}
