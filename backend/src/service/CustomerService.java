package service;

import dao.CustomerDAO;
import dao.DebtSettlementDAO;
import dao.ICustomerDAO;
import dao.IDebtSettlementDAO;
import entity.Customer;
import entity.DebtSettlement;
import exception.CustomerNotFoundException;
import exception.InsufficientCreditException;
import exception.ValidationException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class CustomerService implements ICustomerService {

    private final ICustomerDAO customerDAO;
    private final IDebtSettlementDAO debtSettlementDAO;

    public CustomerService() {
        this.customerDAO = new CustomerDAO();
        this.debtSettlementDAO = new DebtSettlementDAO();
    }

    @Override
    public void ajouterClient(Customer customer) {

        if (customer.getNomComplet() == null || customer.getNomComplet().trim().isEmpty()) {
            throw new ValidationException("Le nom du client ne peut pas être vide");
        }
        if (customer.getLimiteCredit() < 0) {
            throw new ValidationException("La limite de crédit ne peut pas être négative");
        }

        customerDAO.save(customer);
    }

    @Override
    public Customer getClient(int id) {

        Customer customer = customerDAO.findById(id);

        if (customer == null) {
            throw new CustomerNotFoundException("Client introuvable avec l'ID : " + id);
        }

        return customer;
    }

    @Override
    public List<Customer> getTousClients() {
        return customerDAO.findAll();
    }

    @Override
    public List<Customer> getClientsByNom(String nom) {

        if (nom == null || nom.trim().isEmpty()) {
            throw new ValidationException("Le nom de recherche ne peut pas être vide");
        }

        return customerDAO.findByNom(nom);
    }

    @Override
    public void modifierClient(Customer customer) {

        // Vérifier existence
        getClient(customer.getClient_id());

        if (customer.getNomComplet() == null || customer.getNomComplet().trim().isEmpty()) {
            throw new ValidationException("Le nom du client ne peut pas être vide");
        }
        if (customer.getLimiteCredit() < 0) {
            throw new ValidationException("La limite de crédit ne peut pas être négative");
        }

        customerDAO.update(customer);
    }

    @Override
    public void supprimerClient(int id) {

        // Vérifier existence
        getClient(id);

        customerDAO.delete(id);
    }

    @Override
    public boolean verifierSolvabilite(int id, float montant) {

        Customer customer = getClient(id);
        float disponible = customer.getLimiteCredit() - customer.getDetteTotale();
        return disponible >= montant;
    }

    @Override
    public void ajouterDette(int id, float montant) {

        Customer customer = getClient(id);
        // Vérifier solvabilité avant d'ajouter
        if (!verifierSolvabilite(id, montant)) {
            float disponible = customer.getLimiteCredit() - customer.getDetteTotale();
            throw new InsufficientCreditException(
                    customer.getNomComplet(), montant, disponible
            );
        }
        customerDAO.updateDette(id, montant);
    }

    @Override
    public void reglerDette(int id, float montant) {

        Customer customer = getClient(id);

        if (montant <= 0) {
            throw new ValidationException("Le montant du règlement doit être positif");
        }
        if (montant > customer.getDetteTotale()) {
            throw new ValidationException("Le montant dépasse la dette totale : "
                    + customer.getDetteTotale() + " DH");
        }

        // Calculer le reste après règlement
        float reste = customer.getDetteTotale() - montant;

        // Enregistrer le règlement
        DebtSettlement reglement = new DebtSettlement();
        reglement.setClientId(id);
        reglement.setMontantVerse(montant);
        reglement.setReste(reste);
        reglement.setDateReglement(LocalDateTime.now());
        debtSettlementDAO.save(reglement);

        // Décrémenter la dette du client
        customerDAO.updateDette(id, -montant);
    }

    // ============================================
    // HISTORIQUE REGLEMENTS

    @Override
    public List<DebtSettlement> getHistoriqueReglements(int clientId) {

        // Vérifier existence client
        getClient(clientId);

        return debtSettlementDAO.findByClient(clientId);
    }
}