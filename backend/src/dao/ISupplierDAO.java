package dao;

import entity.Supplier;
import java.util.List;

public interface ISupplierDAO {
    void save(Supplier supplier);
    Supplier findById(int id);
    List<Supplier> findAll();
    void update(Supplier supplier);
    void delete(int id);
}
