package dao;

import entity.SalesLineItem;
import java.util.List;

public interface ISalesLineItemsDAO {
    void save(SalesLineItem ligne);
    List<SalesLineItem> findByVente(int venteId);
    void deleteByVente(int venteId);
    List<SalesLineItem> findAll();
}
