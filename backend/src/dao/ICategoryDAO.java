package dao;

import entity.ProductCategory;

import java.util.List;

public interface ICategoryDAO {
    void save(ProductCategory category);
    ProductCategory findById(int id);
    List<ProductCategory> findAll();
    void update(ProductCategory category);
    void delete(int id);
}
