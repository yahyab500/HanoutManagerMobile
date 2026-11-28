package dao;

import config.DatabaseConfig;
import entity.Customer;
import exception.DataBaseException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO implements ICustomerDAO {

    @Override
    public void save(Customer client) {
        String sql = "insert into clients (nom_complet, telephone, email, adresse, limite_credit) values (?,?,?,?,?)";

        try (
                Connection cnx = DatabaseConfig.getInstance().getConnection();
                PreparedStatement stmt = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
        ) {
            stmt.setString(1, client.getNomComplet());
            stmt.setString(2, client.getTelephone());
            stmt.setString(3, client.getEmail());
            stmt.setString(4, client.getAdresse());
            stmt.setFloat(5, client.getLimiteCredit());

            int lignes = stmt.executeUpdate();
            if (lignes <= 0) {
                throw new DataBaseException("Impossible de creer le client");
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    client.setClient_id(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException | ClassNotFoundException ex) {
            throw new DataBaseException(ex.getMessage(), ex);
        }
    }

    @Override
    public Customer findById(int id) {
        String sql = "select * from clients where id=?";

        try (
                Connection cnx = DatabaseConfig.getInstance().getConnection();
                PreparedStatement stmt = cnx.prepareStatement(sql)
        ) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapToClient(rs);
                }
            }
        } catch (SQLException | ClassNotFoundException ex) {
            throw new DataBaseException(ex.getMessage(), ex);
        }
        return null;
    }

    @Override
    public List<Customer> findAll() {
        List<Customer> clients = new ArrayList<>();
        String sql = "select * from clients order by nom_complet asc";

        try (
                Connection cnx = DatabaseConfig.getInstance().getConnection();
                PreparedStatement stmt = cnx.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()
        ) {
            while (rs.next()) {
                clients.add(mapToClient(rs));
            }
        } catch (SQLException | ClassNotFoundException ex) {
            throw new DataBaseException(ex.getMessage(), ex);
        }
        return clients;
    }

    @Override
    public List<Customer> findByNom(String nom) {
        List<Customer> clients = new ArrayList<>();
        String sql = "select * from clients where nom_complet like ? order by nom_complet asc";

        try (
                Connection cnx = DatabaseConfig.getInstance().getConnection();
                PreparedStatement stmt = cnx.prepareStatement(sql)
        ) {
            stmt.setString(1, "%" + nom + "%");

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    clients.add(mapToClient(rs));
                }
            }
        } catch (SQLException | ClassNotFoundException ex) {
            throw new DataBaseException(ex.getMessage(), ex);
        }
        return clients;
    }

    @Override
    public void update(Customer client) {
        String sql = "update clients set nom_complet=?, telephone=?, email=?, adresse=?, limite_credit=? where id=?";

        try (
                Connection cnx = DatabaseConfig.getInstance().getConnection();
                PreparedStatement stmt = cnx.prepareStatement(sql)
        ) {
            stmt.setString(1, client.getNomComplet());
            stmt.setString(2, client.getTelephone());
            stmt.setString(3, client.getEmail());
            stmt.setString(4, client.getAdresse());
            stmt.setFloat(5, client.getLimiteCredit());
            stmt.setInt(6, client.getClient_id());

            int lignes = stmt.executeUpdate();
            if (lignes <= 0) {
                throw new DataBaseException("Aucun client modifie");
            }
        } catch (SQLException | ClassNotFoundException ex) {
            throw new DataBaseException(ex.getMessage(), ex);
        }
    }

    @Override
    public void delete(int id) {
        String sql = "delete from clients where id=?";

        try (
                Connection cnx = DatabaseConfig.getInstance().getConnection();
                PreparedStatement stmt = cnx.prepareStatement(sql)
        ) {
            stmt.setInt(1, id);

            int lignes = stmt.executeUpdate();
            if (lignes <= 0) {
                throw new DataBaseException("Aucun client supprime");
            }
        } catch (SQLException | ClassNotFoundException ex) {
            throw new DataBaseException(ex.getMessage(), ex);
        }
    }

    @Override
    public void updateDette(int id, float montant) {
        String sql = "update clients set dette_totale = dette_totale + ? where id = ?";

        try (
                Connection cnx = DatabaseConfig.getInstance().getConnection();
                PreparedStatement stmt = cnx.prepareStatement(sql)
        ) {
            stmt.setFloat(1, montant);
            stmt.setInt(2, id);

            int lignes = stmt.executeUpdate();
            if (lignes <= 0) {
                throw new DataBaseException("Dette du client non modifiee");
            }
        } catch (SQLException | ClassNotFoundException ex) {
            throw new DataBaseException(ex.getMessage(), ex);
        }
    }

    private Customer mapToClient(ResultSet rs) throws SQLException {
        Customer client = new Customer();
        client.setClient_id(rs.getInt("id"));
        client.setNomComplet(rs.getString("nom_complet"));
        client.setTelephone(rs.getString("telephone"));
        client.setEmail(rs.getString("email"));
        client.setAdresse(rs.getString("adresse"));
        client.setDetteTotale(rs.getFloat("dette_totale"));
        client.setLimiteCredit(rs.getFloat("limite_credit"));
        client.setNombreTransactions(rs.getInt("nombre_transactions"));
        client.setDateCreation(rs.getDate("created_at"));
        client.setDernierAchat(rs.getDate("last_purchase"));
        return client;
    }
}
