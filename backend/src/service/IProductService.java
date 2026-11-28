package service;

import entity.Product;

import java.util.List;

public interface IProductService {
    void ajouterProduit(Product p);
    Product getProduit(int id);
    List<Product> getTousProduits();
    List<Product> getProduitsByCategorie(int categorieId);
    List<Product> getProduitsEnAlerte();
    void modifierProduit(Product p);
    void supprimerProduit(int id);
    void decrementerStock(int id, int quantite);
    void incrementerStock(int id, int quantite);
}
