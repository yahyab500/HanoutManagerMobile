package dao;

import entity.User;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public interface IUserDAO {

    User mapToUser(ResultSet rs) throws SQLException;
    void save(User u);
    User findById(int id);
    List<User> findAll();
    User findByLogin(String login);
    void update(User u);
    void delete(int id);

}
