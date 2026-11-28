
package controller;

import dto.ResponseDTO;
import entity.Product;
import exception.HanoutException;
import service.IProductService;
import service.ProductService;
import util.Constants;
import util.JsonParser;
import util.JsonSerializer;

public class ProductController {

    private final IProductService productService;

    public ProductController() {
        this.productService = new ProductService();
    }

    // GET /api/produits
    public String getAll() {
        try {
            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_200,
                    "Succès",
                    productService.getTousProduits()
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_500, e.getMessage());
        }
    }

    // GET /api/produits/:id
    public String getById(int id) {
        try {
            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_200,
                    "Succès",
                    productService.getProduit(id)
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_404, e.getMessage());
        }
    }

    // GET /api/produits/categorie/:id
    public String getByCategorie(int categorieId) {
        try {
            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_200,
                    "Succès",
                    productService.getProduitsByCategorie(categorieId)
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_404, e.getMessage());
        }
    }

    // GET /api/produits/alertes
    public String getEnAlerte() {
        try {
            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_200,
                    "Succès",
                    productService.getProduitsEnAlerte()
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_500, e.getMessage());
        }
    }

    // POST /api/produits
    public String create(String body) {
        try {
            Product product = JsonParser.parseProduct(body);
            productService.ajouterProduit(product);
            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_201,
                    "Produit créé avec succès",
                    product
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_400, e.getMessage());
        }
    }

    // PUT /api/produits/:id
    public String update(int id, String body) {
        try {
            Product product = JsonParser.parseProduct(body);
            product.setProduct_id(id);
            productService.modifierProduit(product);
            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_200,
                    "Produit modifié avec succès",
                    product
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_400, e.getMessage());
        }
    }

    // DELETE /api/produits/:id
    public String delete(int id) {
        try {
            productService.supprimerProduit(id);
            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_200,
                    "Produit supprimé avec succès"
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_400, e.getMessage());
        }
    }

    private String error(int status, String message) {
        return JsonSerializer.toJson(new ResponseDTO(status, message));
    }
}