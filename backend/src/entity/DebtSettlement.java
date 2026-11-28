package entity;

import java.sql.Date;
import java.time.LocalDateTime;

public class DebtSettlement {
    private int debtSettlement_id;
    private int clientId;
    private float montantVerse;
    private LocalDateTime dateReglement;
    private float reste;

    public DebtSettlement(int debtSettlement_id, int clientId, float montantVerse, LocalDateTime dateReglement, float reste) {
        this.debtSettlement_id = debtSettlement_id;
        this.clientId = clientId;
        this.montantVerse = montantVerse;
        this.dateReglement = dateReglement;
        this.reste = reste;
    }

    public int getClientId() {
        return clientId;
    }

    public void setClientId(int clientId) {
        this.clientId = clientId;
    }

    public DebtSettlement(){};

    public int getDebtSettlement_id() {
        return debtSettlement_id;
    }

    public void setDebtSettlement_id(int debtSettlement_id) {
        this.debtSettlement_id = debtSettlement_id;
    }

    public float getMontantVerse() {
        return montantVerse;
    }

    public void setMontantVerse(float montantVerse) {
        this.montantVerse = montantVerse;
    }

    public LocalDateTime getDateReglement() {
        return dateReglement;
    }

    public void setDateReglement(LocalDateTime dateReglement) {
        this.dateReglement = dateReglement;
    }

    public float getReste() {
        return reste;
    }

    public void setReste(float reste) {
        this.reste = reste;
    }

}
