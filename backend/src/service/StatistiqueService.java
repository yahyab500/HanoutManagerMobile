package service;

import dao.*;
import entity.Customer;
import entity.Product;
import entity.Sale;
import entity.SalesLineItem;

import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StatistiqueService implements IStatistiqueService {

    private final ISaleDAO saleDAO;
    private final IProductDAO productDAO;
    private final ICustomerDAO customerDAO;
    private final ISalesLineItemsDAO salesLineItemsDAO;

    public StatistiqueService() {
        this.saleDAO = new SaleDAO();
        this.productDAO = new ProductDAO();
        this.customerDAO = new CustomerDAO();
        this.salesLineItemsDAO = new SalesLineItemsDAO();  // instantiation du DAO a l'interieur du constructeur
    }

    // ============================================
    // CHIFFRE D'AFFAIRE DU JOUR
    // ============================================
    @Override
    public float getChiffreAffaireJour(Date date) {
        return (float) saleDAO.getTotalJour(date);
    }

    // ============================================
    // CHIFFRE D'AFFAIRE DU MOIS
    // ============================================
    @Override
    public float getChiffreAffaireMois(int mois, int annee) {
        java.time.YearMonth ym = java.time.YearMonth.of(annee, mois);
        Date debut = Date.valueOf(ym.atDay(1));
        Date fin = Date.valueOf(ym.atEndOfMonth());

        List<Sale> ventes = saleDAO.findByDateRange(debut, fin);

        float total = 0;
        for (Sale vente : ventes) {
            if (vente.getStatusVente() == entity.SaleStatus.CONFIRME) {
                total += vente.getMontantTotal();
            }
        }

        return total;
    }

    // ============================================
    // NOMBRE DE VENTES DU JOUR
    // ============================================
    @Override
    public int getNombreVentesJour(Date date) {
        return saleDAO.findByDate(date).size();
    }

    // ============================================
    // TOP PRODUITS (les plus vendus)
    // ============================================
    @Override
    public List<Product> getTopProduits() {

        // Récupère toutes les lignes de vente
        List<SalesLineItem> toutesLignes = salesLineItemsDAO.findAll();

        // Compte la quantité vendue par produit
        // Map: clé = produitId, valeur = quantité totale vendue
        java.util.Map<Integer, Integer> quantitesVendues = new java.util.HashMap<>();

        for (SalesLineItem ligne : toutesLignes) {
            int produitId = ligne.getProductId();
            int quantite  = ligne.getQuantite();

            if (quantitesVendues.containsKey(produitId)) {
                quantitesVendues.put(produitId, quantitesVendues.get(produitId) + quantite);
            } else {
                quantitesVendues.put(produitId, quantite);
            }
        }

        // Récupère tous les produits
        List<Product> tousProduits = productDAO.findAll();

        // Trie par quantité vendue décroissante
        tousProduits.sort((p1, p2) -> {
            int qte1 = quantitesVendues.getOrDefault(p1.getProduct_id(), 0);
            int qte2 = quantitesVendues.getOrDefault(p2.getProduct_id(), 0);
            return Integer.compare(qte2, qte1);  // décroissant
        });

        // Retourne les 5 premiers
        List<Product> topProduits = new ArrayList<>();
        int limite = Math.min(5, tousProduits.size());
        for (int i = 0; i < limite; i++) {
            topProduits.add(tousProduits.get(i));
        }

        return topProduits;
    }

    @Override
    public float getTotalDettesClients() {

        List<Customer> clients = customerDAO.findAll();

        float totalDettes = 0;
        for (Customer client : clients) {
            totalDettes += client.getDetteTotale();
        }

        return totalDettes;
    }

    @Override
    public int getNombreProduitsEnAlerte() {
        return productDAO.findEnAlerte().size();
    }

    @Override
    public Map<String, Float> getVentesDerniersJours(int nbJours) {
        Map<String, Float> stats = new LinkedHashMap<>();
        LocalDate today = LocalDate.now();

        for (int i = nbJours - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            Date sqlDate = Date.valueOf(date);
            float total = (float) saleDAO.getTotalJour(sqlDate);
            stats.put(date.toString(), total);
        }

        return stats;
    }


}