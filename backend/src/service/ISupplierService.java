package service;

import entity.Supplier;
import java.util.List;

public interface ISupplierService {
    void creerFournisseur(Supplier supplier);
    Supplier getFournisseur(int id);
    List<Supplier> getTousFournisseurs();
    void modifierFournisseur(Supplier supplier);
    void supprimerFournisseur(int id);
}
