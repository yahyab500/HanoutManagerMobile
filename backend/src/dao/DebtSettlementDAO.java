package dao;

import config.DatabaseConfig;
import entity.DebtSettlement;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DebtSettlementDAO implements IDebtSettlementDAO {

    @Override
    public void save(DebtSettlement r) {
        String sql = "INSERT INTO reglements_dette (client_id, montant_verse, " +
                "date_reglement, reste) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql,
                     Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, r.getClientId());
            pstmt.setFloat(2, r.getMontantVerse());
            pstmt.setTimestamp(3, Timestamp.valueOf(r.getDateReglement()));
            pstmt.setFloat(4, r.getReste());

            pstmt.executeUpdate();

            // Récupère l'ID généré
            ResultSet generatedKeys = pstmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                r.setDebtSettlement_id(generatedKeys.getInt(1));
            }

        } catch (SQLException | ClassNotFoundException e) {
            System.out.println(e.getMessage());
        }
    }

    @Override
    public List<DebtSettlement> findByClient(int clientId) {
        List<DebtSettlement> reglements = new ArrayList<>();
        String sql = "SELECT * FROM reglements_dette " +
                "WHERE client_id = ? " +
                "ORDER BY date_reglement DESC";

        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, clientId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                reglements.add(mapToDebtSettlement(rs));
            }

        } catch (SQLException | ClassNotFoundException e) {
            System.out.println(e.getMessage());
        }

        return reglements;
    }

    @Override
    public DebtSettlement findById(int id) {
        String sql = "SELECT * FROM reglements_dette WHERE id = ?";

        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapToDebtSettlement(rs);
            }

        } catch (SQLException | ClassNotFoundException e) {
            System.out.println(e.getMessage());
        }

        return null;
    }

    // ============================================
    // MAP TO DEBTSETTLEMENT (méthode privée)

    private DebtSettlement mapToDebtSettlement(ResultSet rs) throws SQLException {
        DebtSettlement r = new DebtSettlement();
        r.setDebtSettlement_id(rs.getInt("id"));
        r.setClientId(rs.getInt("client_id"));
        r.setMontantVerse(rs.getFloat("montant_verse"));
        r.setDateReglement(rs.getTimestamp("date_reglement").toLocalDateTime());
        r.setReste(rs.getFloat("reste"));
        return r;
    }
}
