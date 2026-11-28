package dao;

import config.DatabaseConfig;
import entity.Product;
import exception.DataBaseException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO implements IProductDAO {

    @Override
    public void save(Product produit) {
        String sql = "insert into produits (code_barre, nom, categorie_id, prix_achat, prix_vente, stock_actuel, seuil_alerte) values (?,?,?,?,?,?,?)";

        try (
                Connection cnx = DatabaseConfig.getInstance().getConnection();
                PreparedStatement stmt = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
        ) {
            stmt.setString(1, produit.getCode_barre());
            stmt.setString(2, produit.getNom());
            stmt.setInt(3, produit.getCategorie_id());
            stmt.setFloat(4, produit.getPrixAchat());
            stmt.setFloat(5, produit.getPrixVente());
            stmt.setInt(6, produit.getStockActuel());
            stmt.setInt(7, produit.getSeuilAlerte());

            int lignes = stmt.executeUpdate();
            if (lignes <= 0) {
                throw new DataBaseException("Impossible de creer le produit");
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    produit.setProduct_id(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException | ClassNotFoundException ex) {
            throw new DataBaseException(ex.getMessage(), ex);
        }
    }

    @Override
    public Product findById(int id) {
        String sql = "select * from produits where id=?";

        try (
                Connection cnx = DatabaseConfig.getInstance().getConnection();
                PreparedStatement stmt = cnx.prepareStatement(sql)
        ) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapToProduct(rs);
                }
            }
        } catch (SQLException | ClassNotFoundException ex) {
            throw new DataBaseException(ex.getMessage(), ex);
        }
        return null;
    }

    @Override
    public List<Product> findAll() {
        List<Product> produits = new ArrayList<>();
        String sql = "select * from produits order by nom asc";

        try (
                Connection cnx = DatabaseConfig.getInstance().getConnection();
                PreparedStatement stmt = cnx.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()
        ) {
            while (rs.next()) {
                produits.add(mapToProduct(rs));
            }
        } catch (SQLException | ClassNotFoundException ex) {
            throw new DataBaseException(ex.getMessage(), ex);
        }
        return produits;
    }

    @Override
    public List<Product> findByCategorie(int id) {
        List<Product> produits = new ArrayList<>();
        String sql = "select * from produits where categorie_id = ? order by nom asc";

        try (
                Connection cnx = DatabaseConfig.getInstance().getConnection();
                PreparedStatement stmt = cnx.prepareStatement(sql)
        ) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    produits.add(mapToProduct(rs));
                }
            }
        } catch (SQLException | ClassNotFoundException ex) {
            throw new DataBaseException(ex.getMessage(), ex);
        }
        return produits;
    }

    @Override
    public List<Product> findEnAlerte() {
        List<Product> produits = new ArrayList<>();
        String sql = "select * from produits where stock_actuel <= seuil_alerte order by stock_actuel asc, nom asc";

        try (
                Connection conn = DatabaseConfig.getInstance().getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()
        ) {
            while (rs.next()) {
                produits.add(mapToProduct(rs));
            }
        } catch (SQLException | ClassNotFoundException ex) {
            throw new DataBaseException(ex.getMessage(), ex);
        }

        return produits;
    }

    @Override
    public void update(Product produit) {
        String sql = "update produits set code_barre=?, nom=?, categorie_id=?, prix_achat=?, prix_vente=?, stock_actuel=?, seuil_alerte=?, updated_at=NOW() where id=?";

        try (
                Connection cnx = DatabaseConfig.getInstance().getConnection();
                PreparedStatement stmt = cnx.prepareStatement(sql)
        ) {
            stmt.setString(1, produit.getCode_barre());
            stmt.setString(2, produit.getNom());
            stmt.setInt(3, produit.getCategorie_id());
            stmt.setFloat(4, produit.getPrixAchat());
            stmt.setFloat(5, produit.getPrixVente());
            stmt.setInt(6, produit.getStockActuel());
            stmt.setInt(7, produit.getSeuilAlerte());
            stmt.setInt(8, produit.getProduct_id());

            int lignes = stmt.executeUpdate();
            if (lignes <= 0) {
                throw new DataBaseException("Aucun produit modifie");
            }
        } catch (SQLException | ClassNotFoundException ex) {
            throw new DataBaseException(ex.getMessage(), ex);
        }
    }

    @Override
    public void delete(int id) {
        String sql = "delete from produits where id=?";

        try (
                Connection cnx = DatabaseConfig.getInstance().getConnection();
                PreparedStatement stmt = cnx.prepareStatement(sql)
        ) {
            stmt.setInt(1, id);

            int lignes = stmt.executeUpdate();
            if (lignes <= 0) {
                throw new DataBaseException("Aucun produit supprime");
            }
        } catch (SQLException | ClassNotFoundException ex) {
            throw new DataBaseException(ex.getMessage(), ex);
        }
    }

    @Override
    public void updateStock(int id, int quantite) {
        String sql = "update produits set stock_actuel = stock_actuel - ?, updated_at=NOW() where id = ?";

        try (
                Connection cnx = DatabaseConfig.getInstance().getConnection();
                PreparedStatement stmt = cnx.prepareStatement(sql)
        ) {
            stmt.setInt(1, quantite);
            stmt.setInt(2, id);

            int lignes = stmt.executeUpdate();
            if (lignes <= 0) {
                throw new DataBaseException("Stock du produit non modifie");
            }
        } catch (SQLException | ClassNotFoundException ex) {
            throw new DataBaseException(ex.getMessage(), ex);
        }
    }

    @Override
    public void reStock(int id, int quantite) {
        updateStock(id, -quantite);
    }

    private Product mapToProduct(ResultSet rs) throws SQLException {
        Product produit = new Product();
        produit.setProduct_id(rs.getInt("id"));
        produit.setNom(rs.getString("nom"));
        produit.setCode_barre(rs.getString("code_barre"));
        produit.setCategorie_id(rs.getInt("categorie_id"));
        produit.setPrixAchat(rs.getFloat("prix_achat"));
        produit.setPrixVente(rs.getFloat("prix_vente"));
        produit.setStockActuel(rs.getInt("stock_actuel"));
        produit.setSeuilAlerte(rs.getInt("seuil_alerte"));
        return produit;
    }
}
