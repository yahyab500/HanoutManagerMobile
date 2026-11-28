package dao;

import config.DatabaseConfig;
import entity.Supplier;
import exception.DataBaseException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SupplierDAO implements ISupplierDAO {

    @Override
    public void save(Supplier supplier) {
        String sql = "INSERT INTO fournisseurs (nom, contact, telephone, email, adresse) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, supplier.getNom());
            pstmt.setString(2, supplier.getContact());
            pstmt.setString(3, supplier.getTelephone());
            pstmt.setString(4, supplier.getEmail());
            pstmt.setString(5, supplier.getAdresse());
            
            pstmt.executeUpdate();
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    supplier.setId(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new DataBaseException("Erreur lors de la sauvegarde du fournisseur", e);
        }
    }

    @Override
    public Supplier findById(int id) {
        String sql = "SELECT * FROM fournisseurs WHERE id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapToSupplier(rs);
                }
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new DataBaseException("Erreur lors de la recherche du fournisseur", e);
        }
        return null;
    }

    @Override
    public List<Supplier> findAll() {
        List<Supplier> suppliers = new ArrayList<>();
        String sql = "SELECT * FROM fournisseurs ORDER BY nom";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                suppliers.add(mapToSupplier(rs));
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new DataBaseException("Erreur lors de la récupération des fournisseurs", e);
        }
        return suppliers;
    }

    @Override
    public void update(Supplier supplier) {
        String sql = "UPDATE fournisseurs SET nom = ?, contact = ?, telephone = ?, email = ?, adresse = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, supplier.getNom());
            pstmt.setString(2, supplier.getContact());
            pstmt.setString(3, supplier.getTelephone());
            pstmt.setString(4, supplier.getEmail());
            pstmt.setString(5, supplier.getAdresse());
            pstmt.setInt(6, supplier.getId());
            
            pstmt.executeUpdate();
        } catch (SQLException | ClassNotFoundException e) {
            throw new DataBaseException("Erreur lors de la mise à jour du fournisseur", e);
        }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM fournisseurs WHERE id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException | ClassNotFoundException e) {
            throw new DataBaseException("Erreur lors de la suppression du fournisseur", e);
        }
    }

    private Supplier mapToSupplier(ResultSet rs) throws SQLException {
        Supplier s = new Supplier();
        s.setId(rs.getInt("id"));
        s.setNom(rs.getString("nom"));
        s.setContact(rs.getString("contact"));
        s.setTelephone(rs.getString("telephone"));
        s.setEmail(rs.getString("email"));
        s.setAdresse(rs.getString("adresse"));
        s.setCreatedAt(rs.getTimestamp("created_at"));
        return s;
    }
}
