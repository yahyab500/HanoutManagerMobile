package dao;
// les methodes abstraite lié au produit, save(),delete(),update(),create(),findById(),findAll()

import entity.Product;

import java.util.List;

public interface IProductDAO {
    void save(Product produit);
    Product findById(int id);
    List<Product> findAll();
    List<Product> findByCategorie(int id);
    List<Product> findEnAlerte();
    void update(Product produit);
    void delete(int id);
    void updateStock(int id, int quantite);
    void reStock(int id, int quantite);

}
