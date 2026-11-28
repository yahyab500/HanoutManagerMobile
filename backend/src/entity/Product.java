package entity;

public class Product {
    private int product_id;
    private int categorie_id;
    private String nom;
    private String code_barre;
    private float prixAchat;
    private float prixVente;
    private int stockActuel;
    private int seuilAlerte;

    public Product(int product_id, String nom, String code_barre, float prixAchat, float prixVente, int stockActuel, int seuilAlerte) {
        this.product_id = product_id;
        this.nom = nom;
        this.code_barre = code_barre;
        this.prixAchat = prixAchat;
        this.prixVente = prixVente;
        this.stockActuel = stockActuel;
        this.seuilAlerte = seuilAlerte;
    }

    public Product(){};

    public int getProduct_id() {
        return product_id;
    }

    public int getCategorie_id() {
        return categorie_id;
    }

    public void setCategorie_id(int categorie_id) {
        this.categorie_id = categorie_id;
    }

    public void setProduct_id(int product_id) {
        this.product_id = product_id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getCode_barre() {
        return code_barre;
    }

    public void setCode_barre(String code_barre) {
        this.code_barre = code_barre;
    }

    public float getPrixAchat() {
        return prixAchat;
    }

    public void setPrixAchat(float prixAchat) {
        this.prixAchat = prixAchat;
    }

    public float getPrixVente() {
        return prixVente;
    }

    public void setPrixVente(float prixVente) {
        this.prixVente = prixVente;
    }

    public int getStockActuel() {
        return stockActuel;
    }

    public void setStockActuel(int stockActuel) {
        this.stockActuel = stockActuel;
    }

    public int getSeuilAlerte() {
        return seuilAlerte;
    }

    public void setSeuilAlerte(int seuilAlerte) {
        this.seuilAlerte = seuilAlerte;
    }

    public boolean estEnAlerte(){
        return stockActuel<=seuilAlerte;
    }
    public float calculerMargeUnitaire(){
        float margeUnitaire;
        margeUnitaire=prixVente-prixAchat;
        return margeUnitaire;
    }
}
