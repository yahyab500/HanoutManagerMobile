package service;

import dao.CategoryDAO;
import dao.ICategoryDAO;
import dao.IProductDAO;
import dao.ProductDAO;
import entity.Product;
import entity.ProductCategory;
import exception.CategoryNotFoundException;
import exception.InsufficientStockException;
import exception.ProductNotFoundException;
import exception.ValidationException;

import java.util.List;

public class ProductService implements IProductService {

    private final IProductDAO productDAO;
    private final ICategoryDAO categoryDAO;

    public ProductService() {
        this.categoryDAO = new CategoryDAO();
        this.productDAO = new ProductDAO();
    }

    @Override
    public void ajouterProduit(Product product) {
        validateProduct(product);

        ProductCategory category = categoryDAO.findById(product.getCategorie_id());
        if (category == null) {
            throw new CategoryNotFoundException(product.getCategorie_id());
        }

        productDAO.save(product);
    }

    @Override
    public Product getProduit(int id) {
        Product product = productDAO.findById(id);

        if (product == null) {
            throw new ProductNotFoundException("Produit introuvable avec l'ID : " + id);
        }

        return product;
    }

    @Override
    public List<Product> getTousProduits() {
        return productDAO.findAll();
    }

    @Override
    public List<Product> getProduitsByCategorie(int categorieId) {
        ProductCategory category = categoryDAO.findById(categorieId);
        if (category == null) {
            throw new CategoryNotFoundException(categorieId);
        }

        return productDAO.findByCategorie(categorieId);
    }

    @Override
    public List<Product> getProduitsEnAlerte() {
        return productDAO.findEnAlerte();
    }

    @Override
    public void modifierProduit(Product product) {
        getProduit(product.getProduct_id());
        validateProduct(product);

        ProductCategory category = categoryDAO.findById(product.getCategorie_id());
        if (category == null) {
            throw new CategoryNotFoundException(product.getCategorie_id());
        }

        productDAO.update(product);
    }

    @Override
    public void supprimerProduit(int id) {
        getProduit(id);
        productDAO.delete(id);
    }

    @Override
    public void decrementerStock(int id, int quantite) {
        Product product = getProduit(id);

        if (quantite <= 0) {
            throw new ValidationException("La quantite doit etre positive");
        }
        if (product.getStockActuel() < quantite) {
            throw new InsufficientStockException(product.getNom(), quantite, product.getStockActuel());
        }
        productDAO.updateStock(id, quantite);
    }

    @Override
    public void incrementerStock(int id, int quantite) {
        getProduit(id);

        if (quantite <= 0) {
            throw new ValidationException("La quantite doit etre positive");
        }
        productDAO.reStock(id, quantite);
    }

    private void validateProduct(Product product) {
        if (product.getNom() == null || product.getNom().trim().isEmpty()) {
            throw new ValidationException("Le nom du produit ne peut pas etre vide");
        }
        if (product.getCode_barre() == null || product.getCode_barre().trim().isEmpty()) {
            throw new ValidationException("Le code barre du produit ne peut pas etre vide");
        }
        if (product.getPrixVente() < 0) {
            throw new ValidationException("Le prix de vente ne peut pas etre negatif");
        }
        if (product.getPrixAchat() < 0) {
            throw new ValidationException("Le prix d'achat ne peut pas etre negatif");
        }
        if (product.getStockActuel() < 0) {
            throw new ValidationException("Le stock ne peut pas etre negatif");
        }
        if (product.getSeuilAlerte() < 0) {
            throw new ValidationException("Le seuil d'alerte ne peut pas etre negatif");
        }
        if (product.getCategorie_id() <= 0) {
            throw new ValidationException("La categorie du produit est obligatoire");
        }
    }
}
