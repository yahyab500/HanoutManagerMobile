package service;

import dao.CategoryDAO;
import dao.ICategoryDAO;
import entity.ProductCategory;

import java.util.List;

import exception.HanoutException;
import exception.ValidationException;
public class CategoryService implements ICategoryService{

    private final ICategoryDAO categoryDAO;

    public CategoryService() {
        this.categoryDAO = new CategoryDAO();
    }

    @Override
    public void ajouterCategorie(ProductCategory c) {
        // Validation
        if (c.getLibelle() == null || c.getLibelle().trim().isEmpty()) {
            throw new ValidationException("Le libelle ne peut pas être vide");
        }

        categoryDAO.save(c);
    }

    @Override
    public ProductCategory getCategorie(int id) {
        ProductCategory category = categoryDAO.findById(id);

        if (category == null) {
            throw new HanoutException("Catégorie introuvable avec l'ID : " + id);
        }

        return category;
    }

    @Override
    public List<ProductCategory> getToutesCategories() {

        return categoryDAO.findAll();
    }

    @Override
    public void modifierCategorie(ProductCategory c) {
        // Vérifier que la catégorie existe
        getCategorie(c.getCategorie_id());
        if (c.getLibelle() == null || c.getLibelle().trim().isEmpty()) {
            throw new ValidationException("Le libelle ne peut pas être vide");
        }

        categoryDAO.update(c);

    }

    @Override
    public void supprimerCategorie(int id) {
        // Vérifier que la catégorie existe
        getCategorie(id);

        categoryDAO.delete(id);

    }
}
