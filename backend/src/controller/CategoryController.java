
// ============================================
// CategoryController.java
// ============================================
package controller;

import dto.ResponseDTO;
import entity.ProductCategory;
import exception.HanoutException;
import service.CategoryService;
import service.ICategoryService;
import util.Constants;
import util.JsonParser;
import util.JsonSerializer;

public class CategoryController {

    private final ICategoryService categoryService;

    public CategoryController() {
        this.categoryService = new CategoryService();
    }

    // GET /api/categories
    public String getAll() {
        try {
            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_200,
                    "Succès",
                    categoryService.getToutesCategories()
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_500, e.getMessage());
        }
    }

    // GET /api/categories/:id
    public String getById(int id) {
        try {
            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_200,
                    "Succès",
                    categoryService.getCategorie( id)
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_404, e.getMessage());
        }
    }

    // POST /api/categories
    public String create(String body) {
        try {
            ProductCategory category = JsonParser.parseCategory(body);
            categoryService.ajouterCategorie(category);
            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_201,
                    "Catégorie créée avec succès",
                    category
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_400, e.getMessage());
        }
    }

    // PUT /api/categories/:id
    public String update(int id, String body) {
        try {
            ProductCategory category = JsonParser.parseCategory(body);
            category.setCategorie_id( id);
            categoryService.modifierCategorie(category);
            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_200,
                    "Catégorie modifiée avec succès",
                    category
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_400, e.getMessage());
        }
    }

    // DELETE /api/categories/:id
    public String delete(int id) {
        try {
            categoryService.supprimerCategorie(id);
            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_200,
                    "Catégorie supprimée avec succès"
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_400, e.getMessage());
        }
    }

    private String error(int status, String message) {
        return JsonSerializer.toJson(new ResponseDTO(status, message));
    }
}