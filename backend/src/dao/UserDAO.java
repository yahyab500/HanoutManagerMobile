package dao;

import config.DatabaseConfig;
import entity.User;
import entity.UserRole;
import exception.DataBaseException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class UserDAO implements IUserDAO {

    @Override
    public User mapToUser(ResultSet rs) throws SQLException {
        User utilisateur = new User();
        utilisateur.setUser_id(rs.getInt("id"));
        utilisateur.setNom(rs.getString("nom"));
        utilisateur.setPrenom(rs.getString("prenom"));
        utilisateur.setRaisonSociale(rs.getString("raison_sociale"));
        utilisateur.setTelephone(rs.getString("telephone"));
        utilisateur.setAgentContact(rs.getString("agent_contact"));
        utilisateur.setDateCreation(rs.getDate("created_at"));
        utilisateur.setLogin(rs.getString("login"));
        utilisateur.setMdp(rs.getString("mot_de_passe"));
        String fonctionStr = rs.getString("fonction");
        if (fonctionStr != null) {
            try {
                utilisateur.setRole(UserRole.valueOf(fonctionStr.trim()).name());
            } catch (Exception e) {
                utilisateur.setRole(fonctionStr.trim());
            }
        }
        return utilisateur;
    }

    @Override
    public void save(User user) {
        String sql = "insert into utilisateurs (nom, prenom, raison_sociale, telephone, agent_contact, login, mot_de_passe, fonction) values (?,?,?,?,?,?,?,?)";

        try (
                Connection cnx = DatabaseConfig.getInstance().getConnection();
                PreparedStatement stmt = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
        ) {
            stmt.setString(1, user.getNom());
            stmt.setString(2, user.getPrenom());
            stmt.setString(3, user.getRaisonSociale());
            stmt.setString(4, user.getTelephone());
            stmt.setString(5, user.getAgentContact());
            stmt.setString(6, user.getLogin());
            stmt.setString(7, user.getMdp());
            stmt.setString(8, user.getRole());

            int lignes = stmt.executeUpdate();
            if (lignes <= 0) {
                throw new DataBaseException("Impossible de créer l'utilisateur");
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    user.setUser_id(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException | ClassNotFoundException ex) {
            throw translateSqlException(ex);
        }
    }

    @Override
    public User findById(int id) {
        String sql = "select * from utilisateurs where id=?";

        try (
                Connection cnx = DatabaseConfig.getInstance().getConnection();
                PreparedStatement stmt = cnx.prepareStatement(sql)
        ) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapToUser(rs);
                }
            }
        } catch (SQLException | ClassNotFoundException ex) {
            throw translateSqlException(ex);
        }

        return null;
    }

    @Override
    public List<User> findAll() {
        List<User> users = new ArrayList<>();
        String sql = "select * from utilisateurs";

        try (
                Connection cnx = DatabaseConfig.getInstance().getConnection();
                PreparedStatement stmt = cnx.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()
        ) {
            while (rs.next()) {
                users.add(mapToUser(rs));
            }
        } catch (SQLException | ClassNotFoundException ex) {
            throw translateSqlException(ex);
        }

        return users;
    }

    @Override
    public User findByLogin(String login) {
        String sql = "select * from utilisateurs where login = ?";

        try (
                Connection cnx = DatabaseConfig.getInstance().getConnection();
                PreparedStatement stmt = cnx.prepareStatement(sql)
        ) {
            stmt.setString(1, login);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapToUser(rs);
                }
            }
        } catch (SQLException | ClassNotFoundException ex) {
            throw translateSqlException(ex);
        }

        return null;
    }

    @Override
    public void update(User user) {
        String sql = "update utilisateurs set nom=?, prenom=?, raison_sociale=?, telephone=?, agent_contact=?, fonction=?, login=COALESCE(?, login), mot_de_passe=COALESCE(?, mot_de_passe) where id=?";

        try (
                Connection cnx = DatabaseConfig.getInstance().getConnection();
                PreparedStatement stmt = cnx.prepareStatement(sql)
        ) {
            stmt.setString(1, user.getNom());
            stmt.setString(2, user.getPrenom());
            stmt.setString(3, user.getRaisonSociale());
            stmt.setString(4, user.getTelephone());
            stmt.setString(5, user.getAgentContact());
            stmt.setString(6, user.getRole());
            stmt.setString(7, emptyToNull(user.getLogin()));
            stmt.setString(8, emptyToNull(user.getMdp()));
            stmt.setInt(9, user.getUser_id());

            int lignes = stmt.executeUpdate();
            if (lignes <= 0) {
                throw new DataBaseException("Aucun utilisateur modifié");
            }
        } catch (SQLException | ClassNotFoundException ex) {
            throw translateSqlException(ex);
        }
    }

    @Override
    public void delete(int id) {
        String sql = "delete from utilisateurs where id=?";

        try (
                Connection cnx = DatabaseConfig.getInstance().getConnection();
                PreparedStatement stmt = cnx.prepareStatement(sql)
        ) {
            stmt.setInt(1, id);

            int lignes = stmt.executeUpdate();
            if (lignes <= 0) {
                throw new DataBaseException("Aucun utilisateur supprimé");
            }
        } catch (SQLException | ClassNotFoundException ex) {
            throw translateSqlException(ex);
        }
    }

    private String emptyToNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value;
    }

    private DataBaseException translateSqlException(Exception ex) {
        String message = ex.getMessage() == null ? "" : ex.getMessage().toLowerCase();

        if (message.contains("login") && (message.contains("duplicate") || message.contains("unique"))) {
            return new DataBaseException("Le login existe déjà", ex);
        }

        return new DataBaseException(ex.getMessage(), ex);
    }
}
