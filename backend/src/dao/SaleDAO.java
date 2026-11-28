package dao;

import config.DatabaseConfig;
import entity.PaymentMethod;
import entity.Sale;
import entity.SaleStatus;
import exception.DataBaseException;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class SaleDAO implements ISaleDAO {

    @Override
    public void save(Sale vente) {
        String sql = "insert into ventes (utilisateur_id, client_id, date_vente, montant_total, montant_paye_cash, reste_a_credit, type_paiement, statut, role_caissier) values (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (
                Connection conn = DatabaseConfig.getInstance().getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
        ) {
            pstmt.setInt(1, vente.getUserId());

            if (vente.getClientId() > 0) {
                pstmt.setInt(2, vente.getClientId());
            } else {
                pstmt.setNull(2, java.sql.Types.INTEGER);
            }

            pstmt.setTimestamp(3, Timestamp.valueOf(vente.getDateVente().atStartOfDay()));
            pstmt.setFloat(4, vente.getMontantTotal());
            pstmt.setFloat(5, vente.getMontantPayeCash());
            pstmt.setFloat(6, vente.getResteACredit());
            pstmt.setString(7, vente.getTypePaiement().name());
            pstmt.setString(8, vente.getStatusVente().name());
            pstmt.setString(9, vente.getRoleCaissier());

            int lignes = pstmt.executeUpdate();
            if (lignes <= 0) {
                throw new DataBaseException("Impossible de creer la vente");
            }

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    vente.setSale_id(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new DataBaseException(e.getMessage(), e);
        }
    }

    @Override
    public Sale findById(int id) {
        String sql = "select * from ventes where id = ?";

        try (
                Connection conn = DatabaseConfig.getInstance().getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setLong(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapToVente(rs);
                }
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new DataBaseException(e.getMessage(), e);
        }

        return null;
    }

    @Override
    public List<Sale> findAll() {
        List<Sale> ventes = new ArrayList<>();
        String sql = "select * from ventes order by date_vente desc";

        try (
                Connection conn = DatabaseConfig.getInstance().getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()
        ) {
            while (rs.next()) {
                ventes.add(mapToVente(rs));
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new DataBaseException(e.getMessage(), e);
        }

        return ventes;
    }

    @Override
    public List<Sale> findByClient(int clientId) {
        List<Sale> ventes = new ArrayList<>();
        String sql = "select * from ventes where client_id = ? order by date_vente desc";

        try (
                Connection conn = DatabaseConfig.getInstance().getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setLong(1, clientId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    ventes.add(mapToVente(rs));
                }
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new DataBaseException(e.getMessage(), e);
        }

        return ventes;
    }

    @Override
    public List<Sale> findByDate(Date date) {
        List<Sale> ventes = new ArrayList<>();
        String sql = "select * from ventes where cast(date_vente as date) = ? order by date_vente desc";

        try (
                Connection conn = DatabaseConfig.getInstance().getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setDate(1, date);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    ventes.add(mapToVente(rs));
                }
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new DataBaseException(e.getMessage(), e);
        }

        return ventes;
    }

    @Override
    public List<Sale> findByDateRange(Date debut, Date fin) {
        List<Sale> ventes = new ArrayList<>();
        String sql = "select * from ventes where cast(date_vente as date) between ? and ? order by date_vente desc";

        try (
                Connection conn = DatabaseConfig.getInstance().getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setDate(1, debut);
            pstmt.setDate(2, fin);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    ventes.add(mapToVente(rs));
                }
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new DataBaseException(e.getMessage(), e);
        }

        return ventes;
    }

    @Override
    public float getTotalJour(Date date) {
        String sql = "select sum(montant_total) as total from ventes where cast(date_vente as date) = ? and statut = 'CONFIRME'";

        try (
                Connection conn = DatabaseConfig.getInstance().getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setDate(1, date);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getFloat("total");
                }
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new DataBaseException(e.getMessage(), e);
        }

        return 0;
    }

    @Override
    public void update(Sale vente) {
        String sql = "update ventes set montant_total = ?, montant_paye_cash = ?, reste_a_credit = ?, type_paiement = ?, statut = ?, role_caissier = ? where id = ?";

        try (
                Connection conn = DatabaseConfig.getInstance().getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setFloat(1, vente.getMontantTotal());
            pstmt.setFloat(2, vente.getMontantPayeCash());
            pstmt.setFloat(3, vente.getResteACredit());
            pstmt.setString(4, vente.getTypePaiement().name());
            pstmt.setString(5, vente.getStatusVente().name());
            pstmt.setString(6, vente.getRoleCaissier());
            pstmt.setLong(7, vente.getSale_id());

            int lignes = pstmt.executeUpdate();
            if (lignes <= 0) {
                throw new DataBaseException("Aucune vente modifiee");
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new DataBaseException(e.getMessage(), e);
        }
    }

    @Override
    public void delete(int id) {
        String sql = "delete from ventes where id = ?";

        try (
                Connection conn = DatabaseConfig.getInstance().getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setLong(1, id);
            pstmt.executeUpdate();
        } catch (SQLException | ClassNotFoundException e) {
            throw new DataBaseException(e.getMessage(), e);
        }
    }

    private Sale mapToVente(ResultSet rs) throws SQLException {
        Sale vente = new Sale();
        vente.setSale_id(rs.getInt("id"));
        vente.setUserId(rs.getInt("utilisateur_id"));
        vente.setClientId(rs.getInt("client_id"));
        Timestamp ts = rs.getTimestamp("date_vente");
        if (ts != null) {
            vente.setDateVente(ts.toLocalDateTime().toLocalDate());
        }
        vente.setMontantTotal(rs.getFloat("montant_total"));
        vente.setMontantPayeCash(rs.getFloat("montant_paye_cash"));
        vente.setResteACredit(rs.getFloat("reste_a_credit"));

        String typePaiement = rs.getString("type_paiement");
        if (typePaiement != null) {
            String cleanPaiement = typePaiement.trim().replace("PAR_CARTE", "PARCARTE");
            try {
                vente.setTypePaiement(PaymentMethod.valueOf(cleanPaiement));
            } catch (Exception e) {
                vente.setTypePaiement(PaymentMethod.ESPECE);
            }
        }

        String statut = rs.getString("statut");
        if (statut != null) {
            try {
                vente.setStatusVente(SaleStatus.valueOf(statut.trim()));
            } catch (Exception e) {
                vente.setStatusVente(SaleStatus.CONFIRME);
            }
        }

        vente.setRoleCaissier(rs.getString("role_caissier"));
        return vente;
    }
}
