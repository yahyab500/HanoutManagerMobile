package controller;

import dto.ResponseDTO;
import entity.Supplier;
import exception.HanoutException;
import service.ISupplierService;
import service.SupplierService;
import util.Constants;
import util.JsonParser;
import util.JsonSerializer;

public class SupplierController {

    private final ISupplierService supplierService;

    public SupplierController() {
        this.supplierService = new SupplierService();
    }

    // GET /api/fournisseurs
    public String getAll() {
        try {
            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_200,
                    "Succès",
                    supplierService.getTousFournisseurs()
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_500, e.getMessage());
        }
    }

    // GET /api/fournisseurs/:id
    public String getById(int id) {
        try {
            Supplier s = supplierService.getFournisseur(id);
            if (s == null) {
                return error(Constants.HTTP_404, "Fournisseur introuvable");
            }
            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_200,
                    "Succès",
                    s
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_500, e.getMessage());
        }
    }

    // POST /api/fournisseurs
    public String create(String body) {
        try {
            Supplier s = JsonParser.parseSupplier(body);
            supplierService.creerFournisseur(s);
            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_201,
                    "Fournisseur créé avec succès",
                    s
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_400, e.getMessage());
        }
    }

    // PUT /api/fournisseurs/:id
    public String update(int id, String body) {
        try {
            Supplier s = JsonParser.parseSupplier(body);
            s.setId(id);
            supplierService.modifierFournisseur(s);
            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_200,
                    "Fournisseur mis à jour avec succès",
                    s
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_400, e.getMessage());
        }
    }

    // DELETE /api/fournisseurs/:id
    public String delete(int id) {
        try {
            supplierService.supprimerFournisseur(id);
            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_200,
                    "Fournisseur supprimé avec succès"
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_400, e.getMessage());
        }
    }

    private String error(int status, String message) {
        return JsonSerializer.toJson(new ResponseDTO(status, message));
    }
}
