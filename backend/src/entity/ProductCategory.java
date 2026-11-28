package entity;

public class ProductCategory {
    private int Categorie_id;
    private String libelle;

    public ProductCategory(int categorie_id, String libelle) {
        Categorie_id = categorie_id;
        this.libelle = libelle;
    }

    public ProductCategory(){};

    public int getCategorie_id() {
        return Categorie_id;
    }

    public void setCategorie_id(int categorie_id) {
        Categorie_id = categorie_id;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

}
