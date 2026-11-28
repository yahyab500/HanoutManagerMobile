package dao;

import config.DatabaseConfig;
import entity.ProductCategory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAO implements ICategoryDAO{
    @Override
    public void save(ProductCategory category) {
        String sql = "INSERT INTO categories (libelle) VALUES (?)";

        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql,
                     Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, category.getLibelle());
            pstmt.executeUpdate();

            ResultSet generatedKeys = pstmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                category.setCategorie_id(generatedKeys.getInt(1));
            }

        } catch (SQLException | ClassNotFoundException e) {
            System.out.println(e.getMessage());
        }

    }

    @Override
    public ProductCategory findById(int id) {
        String sql = "SELECT * FROM categories WHERE id = ?";

        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapToCategory(rs);
            }

        } catch (SQLException | ClassNotFoundException e) {
            System.out.println(e.getMessage());
        }

        return null;
    }

    @Override
    public List<ProductCategory> findAll() {
        List<ProductCategory> categories = new ArrayList<>();
        String sql = "SELECT * FROM categories ORDER BY libelle ASC";

        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                categories.add(mapToCategory(rs));
            }

        } catch (SQLException | ClassNotFoundException e) {
            System.out.println(e.getMessage());
        }

        return categories;
    }

    @Override
    public void update(ProductCategory category) {
        String sql = "UPDATE categories SET libelle = ? WHERE id = ?";

        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, category.getLibelle());
            pstmt.setLong(2, category.getCategorie_id());

            pstmt.executeUpdate();

        } catch (SQLException | ClassNotFoundException e) {
            System.out.println(e.getMessage());
        }

    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM categories WHERE id = ?";

        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            pstmt.executeUpdate();

        } catch (SQLException | ClassNotFoundException e) {
            System.out.println(e.getMessage());
        }

    }

    // MAP TO CATEGORY (méthode privée)
    // ============================================
    private ProductCategory mapToCategory(ResultSet rs) throws SQLException {
        ProductCategory category = new ProductCategory();
        category.setCategorie_id(rs.getInt("id"));
        category.setLibelle(rs.getString("libelle"));
        return category;
    }
}
