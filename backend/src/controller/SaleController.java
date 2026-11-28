// ============================================
// SaleController.java
// ============================================
package controller;

import dto.ResponseDTO;
import entity.Sale;
import entity.SalesLineItem;
import exception.HanoutException;
import service.ISaleService;
import service.SaleService;
import util.Constants;
import util.JsonParser;
import util.JsonSerializer;

import java.sql.Date;
import java.util.List;

public class SaleController {

    private final ISaleService saleService;

    public SaleController() {
        this.saleService = new SaleService();
    }

    // GET /api/ventes
    public String getAll() {
        try {
            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_200,
                    "Succès",
                    saleService.getToutesVentes()
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_500, e.getMessage());
        }
    }

    // GET /api/ventes/:id
    public String getById(int id) {
        try {
            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_200,
                    "Succès",
                    saleService.getVente(id)
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_404, e.getMessage());
        }
    }

    // GET /api/ventes/client/:id
    public String getByClient(int clientId) {
        try {
            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_200,
                    "Succès",
                    saleService.getVentesByClient(clientId)
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_404, e.getMessage());
        }
    }

    // GET /api/ventes/jour?date=
    public String getVentesJour(String dateStr) {
        try {
            Date date = Date.valueOf(dateStr);
            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_200,
                    "Succès",
                    saleService.getVentesJour(date)
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_400, e.getMessage());
        }
    }

    // POST /api/ventes
    public String create(String body) {
        try {
            Sale sale = JsonParser.parseSale(body);
            List<SalesLineItem> lignes = JsonParser.parseLignes(body);
            saleService.creerVente(sale, lignes);
            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_201,
                    "Vente créée avec succès",
                    sale
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_400, e.getMessage());
        }
    }

    // PUT /api/ventes/:id/annuler
    public String annuler(int id) {
        try {
            saleService.annulerVente(id);
            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_200,
                    "Vente annulée avec succès"
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_400, e.getMessage());
        }
    }

    private String error(int status, String message) {
        return JsonSerializer.toJson(new ResponseDTO(status, message));
    }
}