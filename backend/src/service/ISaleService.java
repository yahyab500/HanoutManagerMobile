package service;

import entity.Sale;
import entity.SalesLineItem;

import java.sql.Date;
import java.util.List;

public interface ISaleService {
    void creerVente(Sale vente, List<SalesLineItem> lignes);
    Sale getVente(int id);
    List<Sale> getToutesVentes();
    List<Sale> getVentesByClient(int clientId);
    List<Sale> getVentesJour(Date date);
    void annulerVente(int id);
    float getTotalJour(Date date);
}
