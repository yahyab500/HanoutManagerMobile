package entity;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

public class Sale {
    private int sale_id;
    private int UserId;
    private int ClientId;
    private LocalDate dateVente;
    private float montantTotal;
    private float montantPayeCash;
    private float resteACredit;
    private PaymentMethod typePaiement;
    private Date DateCreation;
    private String roleCaissier;
    private SaleStatus statusVente;
    private List<SalesLineItem> lignes;

    public Sale(int sale_id, int userId, int clientId, LocalDate dateVente, float montantTotal, float montantPayeCash, float resteACredit, PaymentMethod typePaiement, Date dateCreation, String roleCaissier, SaleStatus statusVente, List<SalesLineItem> lignes) {
        this.sale_id = sale_id;
        UserId = userId;
        ClientId = clientId;
        this.dateVente = dateVente;
        this.montantTotal = montantTotal;
        this.montantPayeCash = montantPayeCash;
        this.resteACredit = resteACredit;
        this.typePaiement = typePaiement;
        DateCreation = dateCreation;
        this.roleCaissier = roleCaissier;
        this.statusVente = statusVente;
        this.lignes = lignes;
    }

    public Sale(List<SalesLineItem> lignes){
        this.lignes = lignes;
    };

    public Sale() {

    }

    public int getSale_id() {
        return sale_id;
    }

    public void setSale_id(int sale_id) {
        this.sale_id = sale_id;
    }

    public LocalDate getDateVente() {
        return dateVente;
    }

    public void setDateVente(LocalDate dateVente) {
        this.dateVente = dateVente;
    }

    public float getMontantTotal() {
        return montantTotal;
    }

    public void setMontantTotal(float montantTotal) {
        this.montantTotal = montantTotal;
    }

    public int getUserId() {
        return UserId;
    }

    public void setUserId(int userId) {
        UserId = userId;
    }

    public int getClientId() {
        return ClientId;
    }

    public void setClientId(int clientId) {
        ClientId = clientId;
    }

    public PaymentMethod getTypePaiement() {
        return typePaiement;
    }

    public void setTypePaiement(PaymentMethod typePaiement) {
        this.typePaiement = typePaiement;
    }

    public Date getDateCreation() {
        return DateCreation;
    }

    public void setDateCreation(Date dateCreation) {
        DateCreation = dateCreation;
    }

    public List<SalesLineItem> getLignes() {
        return lignes;
    }

    public void setLignes(List<SalesLineItem> lignes) {
        this.lignes = lignes;
    }

    public float getMontantPayeCash() {
        return montantPayeCash;
    }

    public void setMontantPayeCash(float montantPayeCash) {
        this.montantPayeCash = montantPayeCash;
    }

    public float getResteACredit() {
        return resteACredit;
    }

    public void setResteACredit(float resteACredit) {
        this.resteACredit = resteACredit;
    }

    public String getRoleCaissier() {
        return roleCaissier;
    }

    public void setRoleCaissier(String roleCaissier) {
        this.roleCaissier = roleCaissier;
    }

    public SaleStatus getStatusVente() {
        return statusVente;
    }

    public void setStatusVente(SaleStatus statusVente) {
        this.statusVente = statusVente;
    }
    public float calculerTotalACrediter(){
        return montantTotal-montantPayeCash;
    }

    public float calculerTotalVente() {
        float total = 0;
        for (SalesLineItem ligne : lignes) {
            total += ligne.calculerSousTotal();
        }
        return total;
    }

}
