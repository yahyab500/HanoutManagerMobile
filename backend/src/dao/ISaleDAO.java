package dao;

import entity.Sale;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

public interface ISaleDAO {
    void save(Sale vente);
    Sale findById(int id);
    List<Sale> findAll();
    List<Sale> findByClient(int id);
    float getTotalJour(Date date);
    void update(Sale vente);
    void delete(int id);
    List<Sale> findByDate(Date date);
    List<Sale> findByDateRange(Date debut, Date fin);
}
