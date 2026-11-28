package entity;

public class SalesLineItem {
    private int salesLineItem_id;
    private int productId;
    private int SaleId;
    private int quantite;
    private float prixUnitaire;
    private float sousTotal;
    private float remise;

    public SalesLineItem(int salesLineItem_id, int productId, int saleId, int quantite, float prixUnitaire, float sousTotal, float remise) {
        this.salesLineItem_id = salesLineItem_id;
        this.productId = productId;
        SaleId = saleId;
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
        this.sousTotal = sousTotal;
        this.remise = remise;
    }

    public SalesLineItem(){};

    public int getSalesLineItem_id() {
        return salesLineItem_id;
    }

    public void setSalesLineItem_id(int salesLineItem_id) {
        this.salesLineItem_id = salesLineItem_id;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }

    public float getPrixUnitaire() {
        return prixUnitaire;
    }

    public void setPrixUnitaire(float prixUnitaire) {
        this.prixUnitaire = prixUnitaire;
    }

    public int getSaleId() {
        return SaleId;
    }

    public void setSaleId(int saleId) {
        SaleId = saleId;
    }

    public float getSousTotal() {
        return sousTotal;
    }

    public void setSousTotal(float sousTotal) {
        this.sousTotal = sousTotal;
    }

    public float getRemise() {
        return remise;
    }

    public void setRemise(float remise) {
        this.remise = remise;
    }

    public float calculerSousTotal(){
        return quantite*prixUnitaire-remise;
    }
}
