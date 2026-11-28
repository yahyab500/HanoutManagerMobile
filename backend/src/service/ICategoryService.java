package service;

import entity.ProductCategory;

import java.util.List;

public interface ICategoryService {
    void ajouterCategorie(ProductCategory c);
    ProductCategory getCategorie(int id);
    List<ProductCategory> getToutesCategories();
    void modifierCategorie(ProductCategory c);
    void supprimerCategorie(int id);
}
