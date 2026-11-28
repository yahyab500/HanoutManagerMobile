package service;

import entity.Product;

import java.sql.Date;
import java.util.List;
import java.util.Map;

public interface IStatistiqueService {
    float getChiffreAffaireJour(Date date);
    float getChiffreAffaireMois(int mois, int annee);
    List<Product> getTopProduits();
    int getNombreVentesJour(Date date);
    float getTotalDettesClients();
    int getNombreProduitsEnAlerte();
    Map<String, Float> getVentesDerniersJours(int nbJours);
}
