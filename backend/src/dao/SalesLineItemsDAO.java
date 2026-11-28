package dao;

import config.DatabaseConfig;
import entity.SalesLineItem;
import exception.HanoutException;


import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SalesLineItemsDAO implements ISalesLineItemsDAO {

    @Override
    public void save(SalesLineItem ligne) {
        String sql = "INSERT INTO lignes_vente (vente_id, produit_id, quantite, " +
                "prix_unitaire, sous_total, remise) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, ligne.getSaleId());
            pstmt.setInt(2, ligne.getProductId());
            pstmt.setInt(3, ligne.getQuantite());
            pstmt.setDouble(4, ligne.getPrixUnitaire());
            pstmt.setDouble(5, ligne.calculerSousTotal());
            pstmt.setDouble(6, ligne.getRemise());

            pstmt.executeUpdate();

        } catch (SQLException | ClassNotFoundException e) {
            System.out.println(e.getMessage());
        }
    }

    // ============================================
    // FIND BY VENTE
    // ============================================
    @Override
    public List<SalesLineItem> findByVente(int venteId) {
        List<SalesLineItem> lignes = new ArrayList<>();
        String sql = "SELECT * FROM lignes_vente WHERE vente_id = ?";

        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, venteId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                lignes.add(mapToSalesLineItem(rs));
            }

        } catch (SQLException | ClassNotFoundException e) {
            System.out.println(e.getMessage());
        }

        return lignes;
    }


    @Override
    public void deleteByVente(int venteId) {
        String sql = "DELETE FROM lignes_vente WHERE vente_id = ?";

        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, venteId);
            pstmt.executeUpdate();

        } catch (SQLException | ClassNotFoundException e) {
            System.out.println(e.getMessage());}
    }

    @Override
    public List<SalesLineItem> findAll() {
        List<SalesLineItem> lignes = new ArrayList<>();
        String sql = "SELECT * FROM lignes_vente";

        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                lignes.add(mapToSalesLineItem(rs));
            }

        } catch (SQLException | ClassNotFoundException e) {
            throw new HanoutException("Erreur findAll lignes : " + e.getMessage());
        }

        return lignes;
    }

    // ============================================
    // MAP TO SALESLINEITEM (méthode privée)

    private SalesLineItem mapToSalesLineItem(ResultSet rs) throws SQLException {
        SalesLineItem ligne = new SalesLineItem();
        ligne.setSalesLineItem_id(rs.getInt("id"));
        ligne.setSaleId(rs.getInt("vente_id"));
        ligne.setProductId(rs.getInt("produit_id"));
        ligne.setQuantite(rs.getInt("quantite"));
        ligne.setPrixUnitaire(rs.getFloat("prix_unitaire"));
        ligne.setSousTotal(rs.getFloat("sous_total"));
        ligne.setRemise(rs.getFloat("remise"));
        return ligne;
    }
}
