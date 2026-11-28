package service;

import entity.Customer;
import entity.DebtSettlement;

import java.util.List;

public interface ICustomerService {
    void ajouterClient(Customer c);
    Customer getClient(int id);
    List<Customer> getTousClients();
    List<Customer> getClientsByNom(String nom);
    void modifierClient(Customer c);
    void supprimerClient(int id);
    boolean verifierSolvabilite(int id, float montant);
    void ajouterDette(int id, float montant);
    void reglerDette(int id, float montant);
    List<DebtSettlement> getHistoriqueReglements(int clientId);
}
