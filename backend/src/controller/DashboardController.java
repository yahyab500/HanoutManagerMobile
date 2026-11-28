// ============================================
// DashboardController.java
// ============================================
package controller;

import dao.ISalesLineItemsDAO;
import dto.ResponseDTO;
import exception.HanoutException;
import service.IStatistiqueService;
import service.StatistiqueService;
import util.Constants;
import util.JsonSerializer;

import java.sql.Date;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class DashboardController {

    private final IStatistiqueService statistiqueService;

    public DashboardController() {
        this.statistiqueService = new StatistiqueService();
    }

    // GET /api/dashboard
    public String getDashboard() {
        try {
            Date aujourdhui = Date.valueOf(LocalDate.now());

            Map<String, Object> data = new HashMap<>();
            data.put("caJour",             statistiqueService.getChiffreAffaireJour(aujourdhui));
            data.put("nbVentesJour",        statistiqueService.getNombreVentesJour(aujourdhui));
            data.put("nbProduitsEnAlerte",  statistiqueService.getNombreProduitsEnAlerte());
            data.put("totalDettesClients",  statistiqueService.getTotalDettesClients());
            data.put("topProduits",         statistiqueService.getTopProduits());

            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_200,
                    "Succès",
                    data
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_500, e.getMessage());
        }
    }

    // GET /api/dashboard/mois?mois=4&annee=2024
    public String getCaMois(int mois, int annee) {
        try {
            if (mois < 1 || mois > 12) {
                return error(Constants.HTTP_400, "Mois invalide");
            }
            if (annee < 2000 || annee > 2100) {
                return error(Constants.HTTP_400, "Année invalide");
            }
            float caMois = statistiqueService.getChiffreAffaireMois(mois, annee);

            Map<String, Object> data = new HashMap<>();
            data.put("mois",   mois);
            data.put("annee",  annee);
            data.put("caMois", caMois);

            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_200,
                    "Succès",
                    data
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_500, e.getMessage());
        }
    }

    // GET /api/dashboard/graphique
    public String getGraphiqueVentes() {
        try {
            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_200,
                    "Succès",
                    statistiqueService.getVentesDerniersJours(7)
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_500, e.getMessage());
        }
    }

    private String error(int status, String message) {
        return JsonSerializer.toJson(new ResponseDTO(status, message));
    }
}