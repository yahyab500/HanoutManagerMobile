package service;

import dao.ISupplierDAO;
import dao.SupplierDAO;
import entity.Supplier;
import exception.ValidationException;

import java.util.List;

public class SupplierService implements ISupplierService {

    private final ISupplierDAO supplierDAO;

    public SupplierService() {
        this.supplierDAO = new SupplierDAO();
    }

    @Override
    public void creerFournisseur(Supplier supplier) {
        validerSupplier(supplier);
        supplierDAO.save(supplier);
    }

    @Override
    public Supplier getFournisseur(int id) {
        return supplierDAO.findById(id);
    }

    @Override
    public List<Supplier> getTousFournisseurs() {
        return supplierDAO.findAll();
    }

    @Override
    public void modifierFournisseur(Supplier supplier) {
        validerSupplier(supplier);
        if (supplier.getId() <= 0) {
            throw new ValidationException("ID du fournisseur invalide pour la modification");
        }
        supplierDAO.update(supplier);
    }

    @Override
    public void supprimerFournisseur(int id) {
        supplierDAO.delete(id);
    }

    private void validerSupplier(Supplier supplier) {
        if (supplier.getNom() == null || supplier.getNom().trim().isEmpty()) {
            throw new ValidationException("Le nom du fournisseur est obligatoire");
        }
    }
}
