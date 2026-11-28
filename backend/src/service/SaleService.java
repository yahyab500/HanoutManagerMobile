package service;

import dao.*;
import entity.*;
import exception.*;

import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class SaleService implements ISaleService {

    private final ISaleDAO saleDAO;
    private final IProductDAO productDAO;
    private final ICustomerDAO customerDAO;
    private final ISalesLineItemsDAO salesLineItemsDAO;
    private final CustomerService customerService;
    private final ProductService productService;

    public SaleService() {
        this.saleDAO = new SaleDAO();
        this.productDAO = new ProductDAO();
        this.customerDAO = new CustomerDAO();
        this.salesLineItemsDAO = new SalesLineItemsDAO();
        this.customerService = new CustomerService();
        this.productService = new ProductService();
    }

    // ============================================
    // CREER VENTE
    // ============================================
    @Override
    public void creerVente(Sale vente, List<SalesLineItem> lignes) {

        // Validation de base
        if (lignes == null || lignes.isEmpty()) {
            throw new ValidationException("La vente doit contenir au moins un article");
        }
        if (vente.getUserId() <= 0) {
            throw new ValidationException("L'utilisateur de la vente est obligatoire");
        }
        if (vente.getTypePaiement() == null) {
            throw new ValidationException("Le type de paiement est obligatoire");
        }
        if (vente.getMontantPayeCash() < 0) {
            throw new ValidationException("Le montant paye ne peut pas etre negatif");
        }

        // ── ÉTAPE 1: Vérifier chaque produit + stock ──
        for (SalesLineItem ligne : lignes) {

            Product product = productDAO.findById(ligne.getProductId());

            if (product == null) {
                throw new ProductNotFoundException(
                        "Produit introuvable avec l'ID : " + ligne.getProductId()
                );
            }
            if (product.getStockActuel() < ligne.getQuantite()) {
                throw new InsufficientStockException(
                        product.getNom(),
                        ligne.getQuantite(),
                        product.getStockActuel()
                );
            }

            // Validation remise
            if (ligne.getRemise() < 0) {
                throw new ValidationException("La remise ne peut pas être négative");
            }
            if (ligne.getRemise() > (ligne.getQuantite() * product.getPrixVente())) {
                throw new ValidationException(
                        "La remise ne peut pas dépasser le sous-total de la ligne"
                );
            }

            // Fixer le prix unitaire depuis la BD (pas depuis le client)
            ligne.setPrixUnitaire(product.getPrixVente());
        }

        // ── ÉTAPE 2: Calculer le montant total ──
        float montantTotal = 0;
        for (SalesLineItem ligne : lignes) {
            montantTotal += ligne.calculerSousTotal();
        }
        vente.setMontantTotal(montantTotal);

        // ── ÉTAPE 3: Vérifier crédit si paiement CREDIT ──
        if (vente.getTypePaiement() == PaymentMethod.CREDIT) {

            if (vente.getClientId() == 0) {
                throw new ValidationException("Un client est obligatoire pour un paiement à crédit");
            }

            Customer customer = customerDAO.findById(vente.getClientId());
            if (customer == null) {
                throw new CustomerNotFoundException(
                        "Client introuvable avec l'ID : " + vente.getClientId()
                );
            }

            float creditDisponible = customer.getLimiteCredit() - customer.getDetteTotale();
            float montantCredit = montantTotal - vente.getMontantPayeCash();

            if (montantCredit < 0) {
                throw new ValidationException("Le montant paye ne peut pas depasser le total de la vente");
            }

            if (creditDisponible < montantCredit) {
                throw new InsufficientCreditException(
                        customer.getNomComplet(),
                        montantCredit,
                        creditDisponible
                );
            }

            vente.setResteACredit(montantCredit);
        } else {
            vente.setMontantPayeCash(montantTotal);
            vente.setResteACredit(0);
        }

        // ── ÉTAPE 4: Fixer date et statut ──
        vente.setDateVente(LocalDate.from(LocalDateTime.now()));
        vente.setStatusVente(SaleStatus.CONFIRME);

        // ── ÉTAPE 5: Sauvegarder la vente ──
        saleDAO.save(vente);

        // ── ÉTAPE 6: Sauvegarder les lignes ──
        for (SalesLineItem ligne : lignes) {
            ligne.setSaleId(vente.getSale_id());
            salesLineItemsDAO.save(ligne);
        }

        // ── ÉTAPE 7: Décrémenter stock de chaque produit ──
        for (SalesLineItem ligne : lignes) {
            productService.decrementerStock(
                    ligne.getProductId(),
                    ligne.getQuantite()
            );
        }

        // ── ÉTAPE 8: Ajouter dette si CREDIT ──
        if (vente.getTypePaiement() == PaymentMethod.CREDIT) {
            customerService.ajouterDette(
                    vente.getClientId(),
                    vente.getResteACredit()
            );
        }
    }

    @Override
    public Sale getVente(int id) {

        Sale sale = saleDAO.findById(id);

        if (sale == null) {
            throw new SaleNotFoundException("Vente introuvable avec l'ID : " + id);
        }

        return sale;
    }

    @Override
    public List<Sale> getToutesVentes() {
        return saleDAO.findAll();
    }

    @Override
    public List<Sale> getVentesByClient(int clientId) {

        // Vérifier existence client
        Customer customer = customerDAO.findById(clientId);
        if (customer == null) {
            throw new CustomerNotFoundException(
                    "Client introuvable avec l'ID : " + clientId
            );
        }

        return saleDAO.findByClient(clientId);
    }

    @Override
    public List<Sale> getVentesJour(Date date) {
        return saleDAO.findByDate(date);
    }

    @Override
    public void annulerVente(int id) {

        Sale sale = getVente(id);

        if (sale.getStatusVente() == SaleStatus.ANNULE) {
            throw new ValidationException("La vente est déjà annulée");
        }

        // Remettre le stock de chaque produit
        List<SalesLineItem> lignes = salesLineItemsDAO.findByVente(id);
        for (SalesLineItem ligne : lignes) {
            productService.incrementerStock(
                    ligne.getProductId(),
                    ligne.getQuantite()
            );
        }

        // Si crédit → rembourser la dette
        if (sale.getTypePaiement() == PaymentMethod.CREDIT) {
            customerService.reglerDette(
                    sale.getClientId(),
                    sale.getResteACredit()
            );
        }

        // Changer statut → ANNULE
        sale.setStatusVente(SaleStatus.ANNULE);
        saleDAO.update(sale);
    }

    @Override
    public float getTotalJour(Date date) {
        return  saleDAO.getTotalJour(date);
    }
}
